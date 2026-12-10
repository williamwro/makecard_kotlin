package br.com.makecard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import br.com.makecard.ui.theme.MakecardBrandGreen
import br.com.makecard.ui.theme.MakecardDarkGreen
import br.com.makecard.ui.theme.MakecardTheme
import com.android.volley.AuthFailureError
import com.android.volley.NetworkError
import com.android.volley.ParseError
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.ServerError
import com.android.volley.TimeoutError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import kotlinx.coroutines.launch
import org.json.JSONArray

data class MesTabUi(
    val abreviacao: String,
    val periodo: String
)

class ExtratoFragment : Fragment() {

    var mesCorrente: String = ""
    var matricula: String = ""
    var empregador: String = ""
    var mListener: OnFragmentInteractionListener? = null
    private var requestQueue: RequestQueue? = null

    private var mesesState by mutableStateOf<List<MesTabUi>>(emptyList())
    private var initialPageState by mutableIntStateOf(0)
    private var isLoadingState by mutableStateOf(true)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val intent = requireActivity().intent
        matricula = intent.getStringExtra("matricula") ?: ""
        empregador = intent.getStringExtra("empregador") ?: ""

        myAppDatabase = RoomDB.getInstance(context)
        val usuarioLocals = myAppDatabase?.usuario_localDao()?.all.orEmpty()
        for (usr in usuarioLocals) {
            mesCorrente = usr.mescorrente.orEmpty()
        }

        buscaMeses()

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MakecardTheme {
                    ExtratoScreen(
                        meses = mesesState,
                        initialPage = initialPageState,
                        isLoading = isLoadingState,
                        matricula = matricula,
                        empregador = empregador,
                        onItemClick = { item ->
                            val intentx = Intent(requireContext(), MostraCuponActivity::class.java).apply {
                                putExtra("uri_cupon", item.uri_cupom)
                                putExtra("razaosocial", item.razaoSocial)
                                putExtra("nomefantasia", item.nomeFantasia)
                                putExtra("data", item.dia)
                                putExtra("hora", item.hora)
                                putExtra("valor", item.valor)
                            }
                            startActivity(intentx)
                        }
                    )
                }
            }
        }
    }

    private fun buscaMeses() {
        isLoadingState = true
        val urlm = resources.getString(R.string.HOST) + "meses_conta_app.php"
        requestQueue = Volley.newRequestQueue(requireContext().applicationContext)
        val stringRequest = StringRequest(
            Request.Method.POST,
            urlm,
            { response ->
                isLoadingState = false
                try {
                    val jsonarraymeses = JSONArray(response)
                    val loaded = mutableListOf<MesTabUi>()
                    var selectedIndex = 0
                    for (i in 0 until jsonarraymeses.length()) {
                        val obj = jsonarraymeses.getJSONObject(i)
                        val abrev = obj.getString("abreviacao")
                        val periodo = obj.getString("periodo")
                        loaded.add(MesTabUi(abreviacao = abrev, periodo = periodo))
                        if (mesCorrente == abrev) {
                            selectedIndex = i
                        }
                    }
                    initialPageState = selectedIndex
                    mesesState = loaded
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            { volleyError ->
                isLoadingState = false
                val message = when (volleyError) {
                    is NetworkError, is AuthFailureError, is TimeoutError ->
                        "Sua internet pode estar lenta ou não está conectado a Internet"
                    is ServerError -> "Servidor indisponivel. por favor tente dentro de alguns minutos"
                    is ParseError -> "Erro gerado! por favor, tente mais tarde"
                    else -> null
                }
                if (!message.isNullOrBlank()) {
                    Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
                }
            }
        )
        requestQueue?.add(stringRequest)
    }

    override fun onDetach() {
        super.onDetach()
        mListener = null
    }

    interface OnFragmentInteractionListener {
        fun onFragmentInteraction(uri: Uri)
    }

    companion object {
        @JvmField
        var myAppDatabase: RoomDB? = null
    }
}

@Composable
fun ExtratoScreen(
    meses: List<MesTabUi>,
    initialPage: Int,
    isLoading: Boolean,
    matricula: String,
    empregador: String,
    onItemClick: (conta) -> Unit,
    previewItems: List<conta>? = null
) {
    if (isLoading && meses.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MakecardBrandGreen)
        }
        return
    }

    if (meses.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Nenhum mês disponível",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val safeInitial = initialPage.coerceIn(0, meses.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { meses.size })
    val scope = rememberCoroutineScope()

    LaunchedEffect(safeInitial, meses.size) {
        if (pagerState.currentPage != safeInitial) {
            pagerState.scrollToPage(safeInitial)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = MakecardDarkGreen,
            contentColor = Color.White,
            edgePadding = 12.dp,
            indicator = { tabPositions ->
                if (pagerState.currentPage < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                        color = Color.White
                    )
                }
            }
        ) {
            meses.forEachIndexed { index, mes ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                    text = {
                        Text(
                            text = "${mes.abreviacao} ${mes.periodo}".trim(),
                            fontSize = 13.sp,
                            fontWeight = if (pagerState.currentPage == index) FontWeight.Bold else FontWeight.Normal,
                            color = Color.White
                        )
                    }
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            val mesAtual = meses[page]
            if (previewItems != null) {
                ExtratoTabContent(
                    items = previewItems,
                    total = previewItems.sumOf { it.valor.toDoubleOrNull() ?: 0.0 },
                    isLoading = false,
                    onItemClick = onItemClick
                )
            } else {
                ExtratoAssociadoTabLoader(
                    mes = mesAtual.abreviacao,
                    matricula = matricula,
                    empregador = empregador,
                    onItemClick = onItemClick
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExtratoScreenPreview() {
    MakecardTheme {
        ExtratoScreen(
            meses = listOf(MesTabUi("NOV", "2026"), MesTabUi("DEZ", "2026")),
            initialPage = 1,
            isLoading = false,
            matricula = "123",
            empregador = "1",
            onItemClick = {},
            previewItems = listOf(
                conta(
                    "123",
                    "JOÃO",
                    "FARMÁCIA POPULAR",
                    "85.50",
                    "DEZ",
                    "1/1",
                    "2026-12-08",
                    "09:15",
                    "",
                    "FARMÁCIA POPULAR",
                    ""
                )
            )
        )
    }
}
