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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentContainerView
import androidx.fragment.app.FragmentManager
import br.com.makecard.ui.components.MakecardTopBar
import br.com.makecard.ui.theme.MakecardDarkGreen
import br.com.makecard.ui.theme.MakecardOrange
import br.com.makecard.ui.theme.MakecardTheme
import br.com.makecard.util.ThemeHelper
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class Home2ActivityMenu : AppCompatActivity() {

    @JvmField var senha: String? = ""
    @JvmField var cartao: String? = ""
    @JvmField var nome_divisao: String? = ""
    @JvmField var nome_associado_string: String? = ""
    @JvmField var Mes_Corrente: String? = ""
    @JvmField var email: String? = ""
    @JvmField var matricula: String? = ""
    @JvmField var cpf: String? = ""
    @JvmField var empregador: String? = ""
    @JvmField var limite: String? = ""

    private lateinit var mAuth: FirebaseAuth
    private lateinit var firebaseFirestore: FirebaseFirestore
    private var newToken: String? = null
    private var uid: String? = null
    var requestQueue: RequestQueue? = null

    private var selectedTabIndex by mutableIntStateOf(0)

    private val fragmentContainerId by lazy { View.generateViewId() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState != null) {
            nome_associado_string = savedInstanceState.getString("nome", "")
            cartao = savedInstanceState.getString("cartao", "")
            nome_divisao = savedInstanceState.getString("nome_divisao", "")
            Mes_Corrente = savedInstanceState.getString("Mes_Corrente", "")
            email = savedInstanceState.getString("email", "")
            matricula = savedInstanceState.getString("matricula", "")
            cpf = savedInstanceState.getString("cpf", "")
            empregador = savedInstanceState.getString("empregador", "")
            senha = savedInstanceState.getString("senha", "")
            limite = savedInstanceState.getString("limite", "")
            selectedTabIndex = savedInstanceState.getInt("selected_tab", 0)
        } else {
            intent?.let { i ->
                nome_associado_string = i.getStringExtra("nome") ?: ""
                cartao = i.getStringExtra("cartao") ?: ""
                nome_divisao = i.getStringExtra("nome_divisao") ?: ""
                Mes_Corrente = i.getStringExtra("Mes_Corrente") ?: ""
                email = i.getStringExtra("email") ?: ""
                matricula = i.getStringExtra("matricula") ?: ""
                cpf = i.getStringExtra("cpf") ?: ""
                empregador = i.getStringExtra("empregador") ?: ""
                senha = i.getStringExtra("senha") ?: ""
                limite = i.getStringExtra("limite") ?: ""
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

        setContent {
            MakecardTheme {
                Home2MenuScreen(
                    selectedTabIndex = selectedTabIndex,
                    subtitle = nome_associado_string.orEmpty(),
                    onTabSelected = { selectedTabIndex = it },
                    onThemeClick = { ThemeHelper.showThemeChooserDialog(this) },
                    onLogoutClick = {
                        AlertDialog.Builder(this)
                            .setTitle("Sair do aplicativo?")
                            .setMessage("Deseja encerrar a sessão?")
                            .setPositiveButton(R.string.ok) { _, _ ->
                                val intent = Intent(applicationContext, Activity_tela_User::class.java)
                                startActivity(intent)
                                finish()
                            }
                            .setNegativeButton(R.string.cancel, null)
                            .show()
                    },
                    fragmentContent = { modifier ->
                        AssociadoFragmentHost(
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
        outState.putString("nome", nome_associado_string)
        outState.putString("cartao", cartao)
        outState.putString("nome_divisao", nome_divisao)
        outState.putString("Mes_Corrente", Mes_Corrente)
        outState.putString("email", email)
        outState.putString("matricula", matricula)
        outState.putString("cpf", cpf)
        outState.putString("empregador", empregador)
        outState.putString("senha", senha)
        outState.putString("limite", limite)
        outState.putInt("selected_tab", selectedTabIndex)
    }

    fun getToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                return@addOnCompleteListener
            }
            newToken = task.result
            val currentUser = mAuth.currentUser
            if (currentUser != null) {
                val em = email.orEmpty().trim()
                val sn = senha.orEmpty().trim()
                if (em.isNotEmpty() && !em.equals("null", ignoreCase = true) &&
                    sn.isNotEmpty() && !sn.equals("null", ignoreCase = true)
                ) {
                    entrarPorEmailSenha(em, sn)
                } else {
                    updateUI(currentUser)
                }
                val brazil = Locale.forLanguageTag("pt-BR")
                val dateFormat = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", brazil)
                val cal = Calendar.getInstance().apply { time = Date() }
                val dataCompleta = dateFormat.format(cal.time)
                val docData = hashMapOf<String, Any?>(
                    "cartao" to cartao,
                    "cpf" to cpf,
                    "email" to email,
                    "data_criado" to dataCompleta,
                    "token" to newToken
                )
                val fbUser = FirebaseAuth.getInstance().currentUser
                if (fbUser != null) {
                    uid = fbUser.uid
                    firebaseFirestore.collection("usuario_cartao")
                        .document(fbUser.uid)
                        .set(docData)
                        .addOnSuccessListener { Log.d(TAG, "DocumentSnapshot successfully written!") }
                        .addOnFailureListener { e -> Log.w(TAG, "Error writing document", e) }
                }
                atualizaTokenAssociado(matricula.orEmpty(), empregador.orEmpty(), newToken.orEmpty())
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
                    if (task.isSuccessful) {
                        updateUI(mAuth.currentUser)
                    } else {
                        updateUI(null)
                    }
                }
        } catch (e: Exception) {
            Log.e(TAG, "Erro signInWithEmailAndPassword", e)
        }
    }

    fun atualizaTokenAssociado(matricula: String, empregador: String, token: String) {
        val urlm = resources.getString(R.string.HOST) + "associado_atualiza_token.php"
        requestQueue = Volley.newRequestQueue(this@Home2ActivityMenu)
        val stringRequest = object : StringRequest(
            Request.Method.POST,
            urlm,
            { _ -> },
            { _ -> }
        ) {
            override fun getParams(): Map<String, String> = hashMapOf(
                "token" to token,
                "matricula" to matricula,
                "empregador" to empregador
            )
        }
        requestQueue?.add(stringRequest)
    }

    companion object {
        private const val TAG = "Home2ActivityMenu"
    }
}

private data class AssociadoNavItem(
    val titleRes: Int,
    val icon: ImageVector
)

private val associadoNavItems = listOf(
    AssociadoNavItem(R.string.menu_saldo, Icons.Default.AttachMoney),
    AssociadoNavItem(R.string.menu_extrato, Icons.AutoMirrored.Filled.List),
    AssociadoNavItem(R.string.menu_convenios, Icons.Default.ShoppingCart),
    AssociadoNavItem(R.string.menu_qrcode, Icons.Default.QrCode2),
    AssociadoNavItem(R.string.meusdados, Icons.Default.PersonOutline)
)

@Composable
fun Home2MenuScreen(
    selectedTabIndex: Int,
    subtitle: String,
    onTabSelected: (Int) -> Unit,
    onThemeClick: () -> Unit,
    onLogoutClick: () -> Unit,
    fragmentContent: @Composable (Modifier) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val isInspection = androidx.compose.ui.platform.LocalInspectionMode.current
    val navTitles = listOf("Saldo", "Extrato", "Convênios", "QR Code", "Meus Dados")
    val currentTitle = if (isInspection) {
        navTitles.getOrElse(selectedTabIndex) { "Saldo" }
    } else {
        stringResource(associadoNavItems[selectedTabIndex.coerceIn(0, associadoNavItems.lastIndex)].titleRes)
    }

    Scaffold(
        topBar = {
            MakecardTopBar(
                title = currentTitle,
                subtitle = subtitle.takeIf { it.isNotBlank() },
                actions = {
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
                associadoNavItems.forEachIndexed { index, item ->
                    val label = if (isInspection) {
                        navTitles.getOrElse(index) { "Tab" }
                    } else {
                        stringResource(item.titleRes)
                    }
                    NavigationBarItem(
                        selected = selectedTabIndex == index,
                        onClick = { onTabSelected(index) },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = label
                            )
                        },
                        label = {
                            Text(
                                text = label,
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

@Composable
private fun AssociadoFragmentHost(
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
            val tag = "assoc_tab_$selectedIndex"
            val current = fragmentManager.findFragmentById(container.id)
            if (current?.tag != tag) {
                val fragment: Fragment = fragmentManager.findFragmentByTag(tag) ?: when (selectedIndex) {
                    0 -> SaldoFragment()
                    1 -> ExtratoFragment()
                    2 -> ConveniosFragment()
                    3 -> QrcodeFragment()
                    else -> Meus_dados()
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
fun Home2MenuScreenPreview() {
    MakecardTheme {
        Home2MenuScreen(
            selectedTabIndex = 0,
            subtitle = "JOÃO DA SILVA",
            onTabSelected = {},
            onThemeClick = {},
            onLogoutClick = {},
            fragmentContent = { modifier ->
                Box(modifier = modifier) {
                    TelaSaldoScreen(
                        nomeAssociado = "João da Silva",
                        numCartao = "3558 8964 45",
                        saldoFormatado = "R$ 1.250,00",
                        gastosFormatado = "R$ 350,00"
                    )
                }
            }
        )
    }
}
