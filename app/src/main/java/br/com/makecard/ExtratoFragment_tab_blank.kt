package br.com.makecard

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import br.com.makecard.ui.components.rememberMakecardDrawablePainter
import br.com.makecard.ui.theme.MakecardBrandGreen
import br.com.makecard.ui.theme.MakecardDarkGreen
import br.com.makecard.ui.theme.MakecardTheme
import com.android.volley.AuthFailureError
import com.android.volley.NetworkError
import com.android.volley.NoConnectionError
import com.android.volley.ParseError
import com.android.volley.ServerError
import com.android.volley.TimeoutError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import org.json.JSONArray
import java.text.NumberFormat
import java.util.Locale

class ExtratoFragment_tab_blank : Fragment() {

    var matricula: String = ""
    var empregador: String = ""
    var mes: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let { bundle ->
            mes = bundle.getString("position", "") ?: ""
            matricula = bundle.getString("matricula", "") ?: ""
            empregador = bundle.getString("empregador", "") ?: ""
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MakecardTheme {
                    ExtratoAssociadoTabLoader(
                        mes = mes,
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
}

@Composable
fun ExtratoAssociadoTabLoader(
    mes: String,
    matricula: String,
    empregador: String,
    onItemClick: (conta) -> Unit
) {
    val context = LocalContext.current
    var items by remember(mes, matricula, empregador) { mutableStateOf<List<conta>>(emptyList()) }
    var total by remember(mes, matricula, empregador) { mutableDoubleStateOf(0.0) }
    var isLoading by remember(mes, matricula, empregador) { mutableStateOf(true) }

    LaunchedEffect(mes, matricula, empregador) {
        isLoading = true
        val url2 = context.getString(R.string.HOST) + "conta_app.php"
        val queue = Volley.newRequestQueue(context.applicationContext)
        val request = object : StringRequest(
            Method.POST,
            url2,
            { response ->
                val loaded = mutableListOf<conta>()
                var sum = 0.0
                try {
                    val jsonArray = JSONArray(response)
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val valorStr = obj.optString("valor", "0")
                        sum += valorStr.toDoubleOrNull() ?: 0.0
                        val rawHora = obj.optString("hora", "")
                        val horaFmt = if (rawHora.length >= 5) rawHora.substring(0, 5) else rawHora
                        loaded.add(
                            conta(
                                obj.optString("associado", ""),
                                obj.optString("nome", ""),
                                obj.optString("razaosocial", ""),
                                valorStr,
                                obj.optString("mes", ""),
                                obj.optString("parcela", ""),
                                obj.optString("dia", ""),
                                horaFmt,
                                obj.optString("uri_cupom", ""),
                                obj.optString("nomefantasia", ""),
                                obj.optString("cnpj", "")
                            )
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                items = loaded
                total = sum
                isLoading = false
            },
            { volleyError ->
                isLoading = false
                val message = when (volleyError) {
                    is NetworkError, is AuthFailureError, is NoConnectionError, is TimeoutError ->
                        "Sua internet pode estar lenta ou não está conectado a Internet"
                    is ServerError -> "Servidor indisponivel. por favor tente dentro de alguns minutos"
                    is ParseError -> "Erro gerado! por favor, tente mais tarde"
                    else -> null
                }
                if (!message.isNullOrBlank()) {
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                }
            }
        ) {
            override fun getParams(): Map<String, String> = hashMapOf(
                "matricula" to matricula,
                "empregador" to empregador,
                "mes" to mes
            )
        }
        queue.add(request)
    }

    ExtratoTabContent(
        items = items,
        total = total,
        isLoading = isLoading,
        onItemClick = onItemClick
    )
}

@Composable
fun ExtratoTabContent(
    items: List<conta>,
    total: Double,
    isLoading: Boolean,
    onItemClick: (conta) -> Unit,
    useAssociadoNome: Boolean = false
) {
    val currency = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }
    val totalFormatted = remember(total) { "Total : ${currency.format(total)}" }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (!isLoading && items.isEmpty()) {
                Text(
                    text = "Nenhum lançamento encontrado",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 15.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = items,
                        key = { "${it.nome}_${it.razaoSocial}_${it.dia}_${it.hora}_${it.valor}_${it.parcela}" },
                        contentType = { "ContaLancamentoCard" }
                    ) { item ->
                        ContaLancamentoCard(
                            title = if (useAssociadoNome) item.nome.orEmpty() else item.razaoSocial.orEmpty(),
                            dia = item.dia.orEmpty(),
                            hora = item.hora.orEmpty(),
                            parcela = item.parcela.orEmpty(),
                            valor = item.valor.orEmpty(),
                            uriCupom = item.uri_cupom.orEmpty(),
                            onClick = { onItemClick(item) }
                        )
                    }
                }
            }

            if (isLoading) {
                CircularProgressIndicator(
                    color = MakecardBrandGreen,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        HorizontalDivider()
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Text(
                text = totalFormatted,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = MakecardDarkGreen,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
fun ContaLancamentoCard(
    title: String,
    dia: String,
    hora: String,
    parcela: String,
    valor: String,
    uriCupom: String,
    onClick: () -> Unit
) {
    val formattedDate = remember(dia) {
        val parts = dia.split("-")
        if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else dia
    }
    val formattedValor = remember(valor) {
        val dbl = valor.toDoubleOrNull() ?: 0.0
        String.format(Locale.forLanguageTag("pt-BR"), "R$ %.2f", dbl)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CupomThumbnail(
                uriCupom = uriCupom,
                modifier = Modifier.size(56.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formattedDate,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (hora.isNotBlank()) {
                        Text(
                            text = hora,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (parcela.isNotBlank()) {
                        Text(
                            text = parcela,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = formattedValor,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MakecardDarkGreen
            )
        }
    }
}

@Composable
fun CupomThumbnail(
    uriCupom: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var bitmap by remember(uriCupom) { mutableStateOf<Bitmap?>(null) }

    DisposableEffect(uriCupom) {
        var target: CustomTarget<Bitmap>? = null
        if (uriCupom.isNotBlank()) {
            target = object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    bitmap = resource
                }

                override fun onLoadCleared(placeholder: Drawable?) {
                    bitmap = null
                }
            }
            Glide.with(context).asBitmap().load(uriCupom).into(target)
        }
        onDispose {
            target?.let { Glide.with(context).clear(it) }
        }
    }

    val currentBitmap = bitmap
    if (currentBitmap != null) {
        Image(
            bitmap = currentBitmap.asImageBitmap(),
            contentDescription = stringResource(R.string.cupom),
            modifier = modifier.clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    } else {
        Image(
            painter = rememberMakecardDrawablePainter(id = R.drawable.ic_foto_foreground),
            contentDescription = stringResource(R.string.cupom),
            modifier = modifier.clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExtratoTabContentPreview() {
    MakecardTheme {
        val sample = listOf(
            conta(
                "123",
                "JOÃO SILVA",
                "SUPERMERCADO CENTRAL LTDA",
                "149.90",
                "DEZ",
                "1/1",
                "2026-12-05",
                "14:32",
                "",
                "SUPERMERCADO CENTRAL",
                "00.000.000/0001-00"
            )
        )
        ExtratoTabContent(
            items = sample,
            total = 149.90,
            isLoading = false,
            onItemClick = {}
        )
    }
}
