package br.com.makecard

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentContainerView
import androidx.fragment.app.FragmentManager
import br.com.makecard.convenio.ActivityLoginConvenio
import br.com.makecard.convenio.Coodenada_gps_Activity
import br.com.makecard.convenio.HomeConvenioActivity
import br.com.makecard.ui.components.MakecardTopBar
import br.com.makecard.ui.theme.MakecardDarkGreen
import br.com.makecard.ui.theme.MakecardOrange
import br.com.makecard.ui.theme.MakecardTheme
import br.com.makecard.util.ThemeHelper
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TelaContainerConvenio : AppCompatActivity() {

    @JvmField var cod_convenio: String? = ""
    @JvmField var razaosocial: String? = ""
    @JvmField var nome_fantasia: String? = ""
    @JvmField var cnpj: String? = ""
    @JvmField var cpf: String? = ""
    @JvmField var email: String? = ""
    @JvmField var senha: String? = ""
    @JvmField var cartao: String? = ""
    @JvmField var categoria: String? = ""

    private lateinit var mAuth: FirebaseAuth
    private lateinit var firebaseFirestore: FirebaseFirestore
    private var newToken: String? = null
    var requestQueue: RequestQueue? = null

    private var selectedTabIndex by mutableIntStateOf(0)
    private val fragmentContainerId by lazy { View.generateViewId() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState != null) {
            cod_convenio = savedInstanceState.getString("cod_convenio", "")
            razaosocial = savedInstanceState.getString("razaosocial", "")
            nome_fantasia = savedInstanceState.getString("nome_fantasia", "")
            cnpj = savedInstanceState.getString("cnpj", "")
            cpf = savedInstanceState.getString("cpf", "")
            email = savedInstanceState.getString("email", "")
            senha = savedInstanceState.getString("senha", "")
            cartao = savedInstanceState.getString("cartao", "")
            categoria = savedInstanceState.getString("id_categoria", "")
        } else {
            intent?.let { i ->
                cod_convenio = i.getStringExtra("cod_convenio") ?: ""
                razaosocial = i.getStringExtra("razaosocial") ?: ""
                nome_fantasia = i.getStringExtra("nome_fantasia") ?: ""
                cnpj = i.getStringExtra("cnpj") ?: ""
                cpf = i.getStringExtra("cpf") ?: ""
                email = i.getStringExtra("email") ?: ""
                senha = i.getStringExtra("senha") ?: ""
                cartao = i.getStringExtra("cartao") ?: ""
                categoria = i.getStringExtra("id_categoria") ?: ""
            }
        }

        firebaseFirestore = FirebaseFirestore.getInstance()
        mAuth = FirebaseAuth.getInstance()
        getToken()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (selectedTabIndex != 0) {
                    selectedTabIndex = 0
                } else {
                    finish()
                }
            }
        })

        val docIdentificador = if (!cnpj.isNullOrBlank()) "CNPJ: $cnpj" else if (!cpf.isNullOrBlank()) "CPF: $cpf" else ""

        setContent {
            MakecardTheme {
                ConvenioContainerScreen(
                    selectedTabIndex = selectedTabIndex,
                    headerTitle = razaosocial.orEmpty().ifBlank { "Conveniado" },
                    headerSubtitle = docIdentificador,
                    onTabSelected = { selectedTabIndex = it },
                    onThemeClick = { ThemeHelper.showThemeChooserDialog(this) },
                    onLogoutClick = {
                        AlertDialog.Builder(this)
                            .setMessage("Deseja sair?")
                            .setCancelable(false)
                            .setPositiveButton(R.string.ok) { _, _ ->
                                val intent = Intent(applicationContext, ActivityLoginConvenio::class.java)
                                startActivity(intent)
                                finish()
                            }
                            .setNegativeButton(R.string.cancel, null)
                            .show()
                    },
                    fragmentContent = { modifier ->
                        ConvenioFragmentHost(
                            modifier = modifier,
                            containerId = fragmentContainerId,
                            fragmentManager = supportFragmentManager,
                            selectedIndex = selectedTabIndex
                        )
                    }
                )
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("cod_convenio", cod_convenio)
        outState.putString("razaosocial", razaosocial)
        outState.putString("nome_fantasia", nome_fantasia)
        outState.putString("cnpj", cnpj)
        outState.putString("cpf", cpf)
        outState.putString("email", email)
        outState.putString("senha", senha)
        outState.putString("cartao", cartao)
        outState.putString("id_categoria", categoria)
    }

    private fun getToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) return@addOnCompleteListener
            newToken = task.result
            val currentUser = mAuth.currentUser
            if (currentUser != null) {
                val em = email.orEmpty().trim()
                val sn = senha.orEmpty().trim()
                if (em.isNotEmpty() && em != "null" && sn.isNotEmpty() && sn != "null") {
                    entrarPorEmailSenha(em, sn)
                } else {
                    updateUI(currentUser)
                }
                val brazil = Locale.forLanguageTag("pt-BR")
                val dateFormat = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", brazil)
                val dataCompleta = dateFormat.format(Date())

                val docData = hashMapOf<String, Any?>(
                    "cartao" to cartao,
                    "cpf" to cpf,
                    "email" to email,
                    "data_criado" to dataCompleta,
                    "token" to newToken
                )
                val fbUser = FirebaseAuth.getInstance().currentUser
                if (fbUser != null) {
                    firebaseFirestore.collection("usuario_convenio")
                        .document(fbUser.uid)
                        .set(docData)
                        .addOnSuccessListener { Log.d(TAG, "DocumentSnapshot successfully written!") }
                        .addOnFailureListener { e -> Log.w(TAG, "Error writing document", e) }
                }
                atualizaTokenConvenio(cod_convenio.orEmpty(), newToken.orEmpty())
            }
        }
    }

    private fun updateUI(user: FirebaseUser?) {
        if (user == null) {
            mAuth.signInAnonymously().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    updateUI(mAuth.currentUser)
                }
            }
        }
    }

    private fun entrarPorEmailSenha(email: String, password: String) {
        try {
            mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (!task.isSuccessful) {
                        updateUI(null)
                    }
                }
        } catch (e: Exception) {
            Log.e(TAG, "Erro signInWithEmailAndPassword", e)
        }
    }

    private fun atualizaTokenConvenio(codConvenio: String, token: String) {
        val urlm = getString(R.string.HOST) + "convenio_atualiza_token.php"
        requestQueue = Volley.newRequestQueue(this)
        val stringRequest = object : StringRequest(
            Request.Method.POST, urlm,
            { _ -> },
            { _ -> }
        ) {
            override fun getParams(): Map<String, String> = hashMapOf(
                "token" to token,
                "codigo" to codConvenio
            )
        }
        requestQueue?.add(stringRequest)
    }

    companion object {
        private const val TAG = "TelaContainerConvenio"
    }
}

private data class ConvenioNavItem(
    val title: String,
    val icon: ImageVector
)

private val convenioNavItems = listOf(
    ConvenioNavItem("Lançamento", Icons.Default.PointOfSale),
    ConvenioNavItem("Meus Dados", Icons.Default.Person),
    ConvenioNavItem("Minhas Vendas", Icons.AutoMirrored.Filled.List),
    ConvenioNavItem("Localização", Icons.Default.LocationOn),
    ConvenioNavItem("Recebimentos", Icons.Default.Receipt),
    ConvenioNavItem("Endereço", Icons.Default.AttachMoney)
)

@Composable
fun ConvenioContainerScreen(
    selectedTabIndex: Int,
    headerTitle: String,
    headerSubtitle: String,
    onTabSelected: (Int) -> Unit,
    onThemeClick: () -> Unit,
    onLogoutClick: () -> Unit,
    fragmentContent: @Composable (Modifier) -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var menuExpanded by remember { mutableStateOf(false) }

    val currentTitle = convenioNavItems.getOrNull(selectedTabIndex)?.title ?: "Conveniado"

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MakecardDarkGreen)
                        .padding(20.dp)
                ) {
                    Text(
                        text = headerTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (headerSubtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = headerSubtitle,
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                convenioNavItems.forEachIndexed { index, item ->
                    NavigationDrawerItem(
                        label = { Text(item.title) },
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        selected = selectedTabIndex == index,
                        onClick = {
                            onTabSelected(index)
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider()

                NavigationDrawerItem(
                    label = { Text("Tema do App") },
                    icon = { Icon(Icons.Default.MoreVert, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onThemeClick()
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.menu_sair)) },
                    icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onLogoutClick()
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                MakecardTopBar(
                    title = currentTitle,
                    subtitle = headerTitle.takeIf { it.isNotBlank() },
                    onBackClick = null,
                    actions = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu Lateral",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = onLogoutClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = stringResource(R.string.menu_sair),
                                tint = Color.White
                            )
                        }
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Mais opções",
                                    tint = Color.White
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Tema do App") },
                                    onClick = {
                                        menuExpanded = false
                                        onThemeClick()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_sair)) },
                                    onClick = {
                                        menuExpanded = false
                                        onLogoutClick()
                                    }
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MakecardDarkGreen,
                    contentColor = Color.White
                ) {
                    convenioNavItems.take(4).forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedTabIndex == index,
                            onClick = { onTabSelected(index) },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title
                                )
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color.White,
                                indicatorColor = MakecardOrange,
                                unselectedIconColor = Color.White.copy(alpha = 0.72f),
                                unselectedTextColor = Color.White.copy(alpha = 0.72f)
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            fragmentContent(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

@Composable
private fun ConvenioFragmentHost(
    modifier: Modifier,
    containerId: Int,
    fragmentManager: FragmentManager,
    selectedIndex: Int
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            FragmentContainerView(context).apply {
                id = containerId
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        update = { container ->
            val tag = "conv_tab_$selectedIndex"
            val current = fragmentManager.findFragmentById(container.id)
            if (current?.tag != tag) {
                val fragment: Fragment = fragmentManager.findFragmentByTag(tag) ?: when (selectedIndex) {
                    0 -> HomeConvenioActivity()
                    1 -> Meus_dados_convenioActivity()
                    2 -> ExtratoFragment_tab_blank_conv()
                    3 -> Coodenada_gps_Activity()
                    4 -> TabelaReceberActivity()
                    else -> EnderecoRecebimentoMainActivity()
                }
                fragmentManager.beginTransaction()
                    .replace(container.id, fragment, tag)
                    .commitAllowingStateLoss()
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun ConvenioContainerScreenPreview() {
    MakecardTheme {
        ConvenioContainerScreen(
            selectedTabIndex = 0,
            headerTitle = "FARMÁCIA CENTRAL LTDA",
            headerSubtitle = "CNPJ: 12.345.678/0001-90",
            onTabSelected = {},
            onThemeClick = {},
            onLogoutClick = {},
            fragmentContent = { modifier ->
                Box(modifier = modifier)
            }
        )
    }
}
