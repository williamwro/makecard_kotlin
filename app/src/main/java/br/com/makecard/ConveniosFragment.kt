package br.com.makecard

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.SearchView
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import br.com.makecard.ui.theme.MakecardBrandGreen
import br.com.makecard.ui.theme.MakecardDarkGreen
import br.com.makecard.ui.theme.MakecardTheme
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONException

class ConveniosFragment : Fragment() {

    var mListener: OnFragmentInteractionListener? = null
    private var mContext: Context? = null
    private var searchView: SearchView? = null
    private var requestQueue: RequestQueue? = null

    private var categoriasState by mutableStateOf<List<Categorias>>(emptyList())
    private var searchQueryState by mutableStateOf("")
    private var isLoadingState by mutableStateOf(true)

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mContext = context
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        requisicaoVolley()

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, inflater: MenuInflater) {
                inflater.inflate(R.menu.search_menu, menu)
                val searchItem = menu.findItem(R.id.busca_convenio)
                val searchManager = requireActivity().getSystemService(Context.SEARCH_SERVICE) as SearchManager
                searchView = searchItem?.actionView as? SearchView
                searchView?.apply {
                    setSearchableInfo(searchManager.getSearchableInfo(requireActivity().componentName))
                    setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                        override fun onQueryTextChange(newText: String?): Boolean {
                            searchQueryState = newText.orEmpty()
                            return false
                        }

                        override fun onQueryTextSubmit(query: String?): Boolean {
                            searchQueryState = query.orEmpty()
                            return false
                        }
                    })
                }
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean = false
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MakecardTheme {
                    ConveniosScreen(
                        categorias = categoriasState,
                        searchQuery = searchQueryState,
                        onSearchQueryChange = { searchQueryState = it },
                        isLoading = isLoadingState,
                        onConvenioClick = { categoria, convenio ->
                            val ctx = mContext ?: requireContext()
                            val intent = Intent(ctx, Convenios_detalhes::class.java).apply {
                                putExtra("nome_c", convenio.nomefantasia)
                                putExtra("endereco_c", convenio.endereco)
                                putExtra("numero_c", convenio.numero)
                                putExtra("bairro_c", convenio.bairro)
                                putExtra("telefone_c", convenio.telefone)
                                putExtra("celular_c", convenio.celular)
                                putExtra("categoria_c", categoria.nome)
                                putExtra("latitude_c", convenio.latitude)
                                putExtra("longitude_c", convenio.longitude)
                            }
                            startActivity(intent)
                        }
                    )
                }
            }
        }
    }

    override fun onDetach() {
        super.onDetach()
        mListener = null
    }

    interface OnFragmentInteractionListener {
        fun onFragmentInteraction(uri: Uri)
    }

    private fun requisicaoVolley() {
        isLoadingState = true
        val urlm = resources.getString(R.string.HOST) + "convenio_categorias_app.php"
        requestQueue = Volley.newRequestQueue(requireContext().applicationContext)

        val stringRequest = StringRequest(
            Request.Method.GET,
            urlm,
            { response ->
                isLoadingState = false
                try {
                    val arr = JSONArray(response)
                    if (arr.length() == 0) {
                        categoriasState = emptyList()
                        return@StringRequest
                    }
                    val grouped = linkedMapOf<String, ArrayList<Convenios_categorias>>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val categoria = obj.optString("nome_categoria", "")
                        val item = Convenios_categorias(
                            obj.optString("nomefantasia", ""),
                            obj.optString("endereco", ""),
                            obj.optString("bairro", ""),
                            obj.optString("telefone", ""),
                            obj.optString("cel", ""),
                            obj.optInt("codigo", 0),
                            obj.optString("latitude", ""),
                            obj.optString("longitude", ""),
                            obj.optString("numero", "")
                        )
                        grouped.getOrPut(categoria) { ArrayList() }.add(item)
                    }
                    categoriasState = grouped.map { (nome, lista) -> Categorias(nome, lista) }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            },
            { _ ->
                isLoadingState = false
            }
        )
        requestQueue?.add(stringRequest)
    }

    companion object {
        private const val ARG_PARAM1 = "param1"
        private const val ARG_PARAM2 = "param2"

        @JvmStatic
        fun newInstance(param1: String, param2: String): ConveniosFragment {
            return ConveniosFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
        }
    }
}

@Composable
fun ConveniosScreen(
    categorias: List<Categorias>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isLoading: Boolean,
    onConvenioClick: (Categorias, Convenios_categorias) -> Unit
) {
    val expandedState = remember { mutableStateMapOf<String, Boolean>() }
    val filteredCategorias = remember(categorias, searchQuery) {
        val query = searchQuery.trim().uppercase()
        if (query.isEmpty()) {
            categorias
        } else {
            categorias.mapNotNull { cat ->
                val matches = cat.convenios.filter { conv ->
                    conv.nomefantasia.orEmpty().uppercase().contains(query) ||
                        cat.nome.orEmpty().uppercase().contains(query)
                }
                if (matches.isNotEmpty()) {
                    Categorias(cat.nome, ArrayList(matches))
                } else {
                    null
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Buscar convênio...") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = "Buscar")
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Limpar")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (!isLoading && filteredCategorias.isEmpty()) {
                Text(
                    text = "Nenhum convênio encontrado",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 15.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = filteredCategorias,
                        key = { it.nome.orEmpty().ifBlank { "cat_${it.hashCode()}" } },
                        contentType = { "CategoriaItem" }
                    ) { categoria ->
                        val catKey = categoria.nome.orEmpty().trim()
                        val isExpanded = if (searchQuery.isNotBlank()) {
                            true
                        } else {
                            expandedState[catKey] ?: false
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    color = MakecardDarkGreen,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedState[catKey] = !isExpanded
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "$catKey (${categoria.convenios.size})",
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = if (isExpanded) "Recolher" else "Expandir",
                                            tint = Color.White
                                        )
                                    }
                                }

                                AnimatedVisibility(visible = isExpanded) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        categoria.convenios.forEachIndexed { index, conv ->
                                            if (index > 0) {
                                                HorizontalDivider()
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { onConvenioClick(categoria, conv) }
                                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = conv.nomefantasia.orEmpty(),
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = "${conv.endereco.orEmpty()}, ${conv.numero.orEmpty()}",
                                                        fontSize = 13.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (!conv.bairro.isNullOrBlank()) {
                                                        Text(
                                                            text = conv.bairro.orEmpty(),
                                                            fontSize = 13.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                    contentDescription = "Ver detalhes",
                                                    tint = MakecardBrandGreen,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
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
    }
}

@Preview(showBackground = true)
@Composable
fun ConveniosScreenPreview() {
    MakecardTheme {
        val sample = listOf(
            Categorias(
                "SUPERMERCADOS",
                arrayListOf(
                    Convenios_categorias(
                        "MERCADO BOM PREÇO",
                        "Rua Principal",
                        "Centro",
                        "(35) 3221-1000",
                        "(35) 99999-0000",
                        1,
                        "-21.55",
                        "-45.43",
                        "120"
                    )
                )
            )
        )
        ConveniosScreen(
            categorias = sample,
            searchQuery = "BOM",
            onSearchQueryChange = {},
            isLoading = false,
            onConvenioClick = { _, _ -> }
        )
    }
}
