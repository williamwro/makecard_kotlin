package br.com.makecard

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.com.makecard.util.ThemeHelper
import com.android.volley.AuthFailureError
import com.android.volley.NetworkError
import com.android.volley.ParseError
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.ServerError
import com.android.volley.TimeoutError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.thecode.aestheticdialogs.AestheticDialog
import com.thecode.aestheticdialogs.DialogAnimation
import com.thecode.aestheticdialogs.DialogStyle
import com.thecode.aestheticdialogs.DialogType
import com.thecode.aestheticdialogs.OnDialogClickListener
import org.json.JSONArray
import org.json.JSONObject
import java.util.HashMap

class MainActivity : AppCompatActivity() {

    private var composeView: ComposeView? = null
    var cartao: String? = null
    var senha: String? = null
    var email: String = ""
    var emailAux: String = ""
    var cpf: String? = null
    var matricula: String? = null
    var empregador: String? = null

    private var requestQueue: RequestQueue? = null
    private var firebaseFirestore: FirebaseFirestore? = null

    var idCartao: Int = 0
    var nCartao: String? = ""
    var rotuloAssociadoText: String? = ""
    var mesCorrente: String? = ""
    var eUsuario: Boolean = false
    var user: FirebaseUser? = null
    var novo: String? = "false"
    var isCartaoSalvo: Boolean = false
    var isLoading: Boolean = false

    private fun inicializarFirebase() {
        FirebaseApp.initializeApp(this@MainActivity)
        firebaseFirestore = FirebaseFirestore.getInstance()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val root = findViewById<View>(R.id.container_main_login)
        root?.let { v ->
            ViewCompat.setOnApplyWindowInsetsListener(v) { view, insets ->
                val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
                val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
                val navBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
                val bottomPadding = maxOf(imeInsets.bottom, navBarInsets.bottom)
                view.setPadding(view.paddingLeft, statusBarInsets.top, view.paddingRight, bottomPadding)
                insets
            }
        }

        capturaMesCorrente()
        inicializarFirebase()
        mAuth = FirebaseAuth.getInstance()

        val intent2 = intent
        rotuloAssociadoText = intent2.getStringExtra("user")
        nCartao = intent2.getStringExtra("cartao")
        novo = intent2.getStringExtra("novo")

        myAppDatabase = RoomDB.getInstance(applicationContext)
        val usuarioLocals = myAppDatabase?.usuario_localDao()?.all ?: emptyList()

        val sourceList = if (usuarioLocals.size > 1 && !nCartao.isNullOrEmpty() && !rotuloAssociadoText.isNullOrEmpty()) {
            myAppDatabase?.usuario_localDao()?.getUser(nCartao, rotuloAssociadoText) ?: emptyList()
        } else {
            usuarioLocals
        }

        for (usr in sourceList) {
            idCartao = usr.id
            nCartao = usr.cartao
            rotuloAssociadoText = usr.nomeassociado
            mesCorrente = usr.mescorrente
        }

        isCartaoSalvo = !("true".equals(novo, ignoreCase = true) || usuarioLocals.isEmpty() || nCartao.isNullOrEmpty())
        if (!isCartaoSalvo) {
            nCartao = ""
            rotuloAssociadoText = ""
        }

        composeView = findViewById(R.id.compose_view)
        renderCompose()

        user = mAuth?.currentUser
    }

    private fun renderCompose() {
        val view = composeView ?: return
        iniciarCompose(
            view = view,
            cartaoInicial = nCartao ?: "",
            nomeSalvo = rotuloAssociadoText,
            isCartaoSalvo = isCartaoSalvo,
            onEntrarClick = { inputCartao, inputSenha ->
                executarLogin(inputCartao, inputSenha)
            },
            onExcluirCartaoClick = {
                confirmarExclusaoCartao()
            },
            onEsqueciSenhaClick = { inputCartao ->
                esqueciSenha(inputCartao)
            },
            onTrocarCartaoClick = {
                val intent = Intent(applicationContext, Activity_tela_User::class.java)
                startActivity(intent)
            },
            onBackClick = {
                onBackPressedDispatcher.onBackPressed()
            }
        )
    }

    private fun confirmarExclusaoCartao() {
        val nomeMsg = if (!rotuloAssociadoText.isNullOrEmpty()) rotuloAssociadoText else "este associado"
        AlertDialog.Builder(this@MainActivity)
            .setTitle("Excluir cartão registrado?")
            .setMessage("Deseja realmente remover o cartão de $nomeMsg da memória do aplicativo?")
            .setPositiveButton("Excluir") { _, _ ->
                if (idCartao > 0) {
                    myAppDatabase?.usuario_localDao()?.deleteById(idCartao)
                } else {
                    myAppDatabase?.usuario_localDao()?.deleteAll()
                }
                nCartao = ""
                rotuloAssociadoText = ""
                isCartaoSalvo = false
                renderCompose()
                Toast.makeText(this@MainActivity, "Cartão removido da memória com sucesso!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun esqueciSenha(inputCartao: String) {
        if (inputCartao.isNotBlank()) {
            val intent = Intent(this@MainActivity, MainActivityRedefinirSenha::class.java).apply {
                putExtra("cartao", inputCartao)
            }
            startActivity(intent)
        } else {
            AestheticDialog.Builder(this@MainActivity, DialogStyle.FLAT, DialogType.ERROR).apply {
                setTitle("Atenção!")
                setMessage("Para recuperar a senha tem que informar o numero do cartão!")
                setCancelable(false)
                setDarkMode(true)
                setGravity(Gravity.CENTER)
                setAnimation(DialogAnimation.SHRINK)
                setOnClickListener(object : OnDialogClickListener {
                    override fun onClick(builder: AestheticDialog.Builder) {
                        builder.dismiss()
                    }
                })
                show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return if (isTaskRoot) {
            finish()
            false
        } else {
            val intent = Intent(this@MainActivity, TelaMenuActivity::class.java)
            startActivity(intent)
            true
        }
    }

    private fun executarLogin(inputCartao: String, inputSenha: String) {
        cartao = inputCartao
        senha = inputSenha

        if (inputCartao.isEmpty() || inputSenha.isEmpty()) {
            AestheticDialog.Builder(this@MainActivity, DialogStyle.FLAT, DialogType.ERROR)
                .setTitle("Atenção!")
                .setMessage("O CARTÃO E A SENHA É OBRIGATÓRIO!")
                .setCancelable(false)
                .setGravity(Gravity.CENTER)
                .setAnimation(DialogAnimation.SHRINK)
                .show()
            return
        }

        isLoading = true

        val urlm = getString(R.string.HOST) + "localiza_associado_app_2.php"
        requestQueue = Volley.newRequestQueue(applicationContext)

        val stringRequest = object : StringRequest(
            Method.POST, urlm,
            { response ->
                isLoading = false
                if (!isFinishing && !isDestroyed) {
                    try {
                        val campos = JSONObject(response)
                        val resultado = campos.optString("situacao", "")

                        when (resultado) {
                            "1" -> {
                                val cartaoRes = campos.optString("cod_cart", "")
                                val emailRes = campos.optString("email", "")
                                val senhaRes = campos.optString("senha", "")
                                matricula = campos.optString("matricula", "")
                                empregador = campos.optString("empregador", "")
                                emailAux = emailRes

                                var cartaoFinal = if (cartaoRes.trim().isNotEmpty()) cartaoRes else inputCartao
                                if (cartaoFinal.trim().isEmpty()) {
                                    cartaoFinal = inputCartao
                                }

                                var senhaFinal = if (senhaRes.trim().isNotEmpty()) senhaRes else inputSenha
                                if (senhaFinal.trim().isEmpty()) {
                                    senhaFinal = inputSenha
                                }

                                val usuarioLocal = Usuario_local().apply {
                                    setCartao(cartaoFinal)
                                    nomeassociado = campos.optString("nome", "")
                                    mescorrente = mesCorrente ?: ""
                                    senhaassoc = senhaFinal
                                }

                                try {
                                    if (nCartao.isNullOrBlank() || idCartao <= 0) {
                                        myAppDatabase?.usuario_localDao()?.insert(usuarioLocal)
                                    } else {
                                        myAppDatabase?.usuario_localDao()?.update(
                                            idCartao,
                                            cartaoFinal,
                                            campos.optString("nome", ""),
                                            mesCorrente ?: "",
                                            senhaFinal
                                        )
                                    }
                                } catch (e: Exception) {
                                    Log.e("MainActivity", "Erro ao salvar no Room", e)
                                }

                                if (emailRes.isNotEmpty()) {
                                    try {
                                        mAuth?.createUserWithEmailAndPassword(emailRes, senhaFinal)
                                            ?.addOnCompleteListener { task ->
                                                if (task.isSuccessful) {
                                                    user = mAuth?.currentUser
                                                    updateUI(user)
                                                    entrarPorEmailSenha(emailRes, senhaFinal)
                                                }
                                            }
                                    } catch (e: Exception) {
                                        Log.e("MainActivity", "Erro mAuth", e)
                                    }
                                }

                                val intent = Intent(this@MainActivity, Home2ActivityMenu::class.java).apply {
                                    putExtra("matricula", campos.optString("matricula", ""))
                                    putExtra("nome", campos.optString("nome", ""))
                                    putExtra("empregador", campos.optString("empregador", ""))
                                    putExtra("limite", campos.optString("limite", ""))
                                    putExtra("cpf", campos.optString("cpf", ""))
                                    putExtra("email", campos.optString("email", ""))
                                    putExtra("cel", campos.optString("cel", ""))
                                    putExtra("cep", campos.optString("cep", ""))
                                    putExtra("endereco", campos.optString("endereco", ""))
                                    putExtra("numero", campos.optString("numero", ""))
                                    putExtra("bairro", campos.optString("bairro", ""))
                                    putExtra("cidade", campos.optString("cidade", ""))
                                    putExtra("estado", campos.optString("uf", ""))
                                    putExtra("celzap", campos.optString("celwatzap", ""))
                                    putExtra("cod_situacao2", campos.optString("situacao", ""))
                                    putExtra("nome_divisao", campos.optString("nome_divisao", ""))
                                    putExtra("gps", campos.optString("gps", ""))
                                    putExtra("Mes_Corrente", mesCorrente ?: "")
                                    putExtra("cartao", cartaoFinal)
                                    putExtra("senha", senhaFinal)
                                }
                                startActivity(intent)
                                finish()
                            }
                            "6" -> {
                                AestheticDialog.Builder(this@MainActivity, DialogStyle.FLAT, DialogType.ERROR)
                                    .setTitle("Atenção!")
                                    .setMessage("Senha errada!")
                                    .setCancelable(false)
                                    .setGravity(Gravity.CENTER)
                                    .setAnimation(DialogAnimation.SHRINK)
                                    .show()
                            }
                            "2", "3" -> {
                                AestheticDialog.Builder(this@MainActivity, DialogStyle.FLAT, DialogType.ERROR)
                                    .setTitle("Atenção!")
                                    .setMessage("Cartão não encontrado!")
                                    .setCancelable(false)
                                    .setGravity(Gravity.CENTER)
                                    .setAnimation(DialogAnimation.SHRINK)
                                    .show()
                            }
                            "0" -> {
                                AestheticDialog.Builder(this@MainActivity, DialogStyle.FLAT, DialogType.ERROR)
                                    .setTitle("Atenção!")
                                    .setMessage("Cartão bloqueado!")
                                    .setCancelable(false)
                                    .setGravity(Gravity.CENTER)
                                    .setAnimation(DialogAnimation.SHRINK)
                                    .show()
                            }
                            else -> {
                                AestheticDialog.Builder(this@MainActivity, DialogStyle.FLAT, DialogType.ERROR)
                                    .setTitle("Atenção!")
                                    .setMessage("Não foi possível autenticar o cartão.")
                                    .setCancelable(false)
                                    .setGravity(Gravity.CENTER)
                                    .setAnimation(DialogAnimation.SHRINK)
                                    .show()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("MainActivity", "Erro no login", e)
                        Toast.makeText(this@MainActivity, "Erro ao processar dados de login", Toast.LENGTH_LONG).show()
                    }
                }
            },
            { volleyError ->
                isLoading = false
                if (!isFinishing && !isDestroyed) {
                    if (volleyError is NetworkError || volleyError is AuthFailureError || volleyError is TimeoutError) {
                        AestheticDialog.Builder(this@MainActivity, DialogStyle.CONNECTIFY, DialogType.ERROR)
                            .setTitle("Atenção!")
                            .setMessage("Não está conectado a Internet!")
                            .setCancelable(false)
                            .setGravity(Gravity.CENTER)
                            .setAnimation(DialogAnimation.SHRINK)
                            .show()
                    } else {
                        val errorMsg = when (volleyError) {
                            is ServerError -> "Servidor indisponivel. por favor tente dentro de alguns minutos"
                            is ParseError -> "Erro gerado! por favor, tente mais tarde"
                            else -> "Erro desconhecido"
                        }
                        Log.e("MainActivity", errorMsg)
                        Toast.makeText(this@MainActivity, errorMsg, Toast.LENGTH_LONG).show()
                    }
                }
            }
        ) {
            override fun getParams(): Map<String, String> {
                val map = HashMap<String, String>()
                map["cartao"] = inputCartao
                map["senha"] = inputSenha
                return map
            }
        }
        requestQueue?.add(stringRequest)
    }

    override fun onStart() {
        super.onStart()
        val currentUser = mAuth?.currentUser
        eUsuario = currentUser != null
    }

    private fun entrarPorEmailSenha(email: String, password: String) {
        if ("null" != email && "null" != password) {
            mAuth?.signInWithEmailAndPassword(email, password)
                ?.addOnCompleteListener(this) { task ->
                    if (!task.isSuccessful) {
                        updateUI(mAuth?.currentUser)
                    }
                }
        }
    }

    private fun updateUI(user: FirebaseUser?) {
        if (user == null) {
            mAuth?.signInAnonymously()?.addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    val error = task.exception?.message ?: "Unknown error"
                    Log.e("MainActivity", "Erro na autenticação anônima: $error")
                }
            }
        }
    }

    fun capturaMesCorrente() {
        val urlm = getString(R.string.HOST) + "meses_corrente_app.php"
        requestQueue = Volley.newRequestQueue(applicationContext)

        val stringRequest = StringRequest(
            Request.Method.POST, urlm,
            { response ->
                try {
                    val arr = JSONArray(response)
                    for (j in 0 until arr.length()) {
                        mesCorrente = arr.getJSONObject(j).getString("abreviacao")
                    }
                } catch (e: Exception) {
                    Log.e("MainActivity", "JSON error in captura_mescorrente", e)
                }
            },
            { volleyError ->
                if (volleyError is NetworkError || volleyError is AuthFailureError || volleyError is TimeoutError) {
                    Log.e("MainActivity", "Sua internet pode estar lenta ou não está conectado a Internet")
                } else if (volleyError is ServerError) {
                    Log.e("MainActivity", "Servidor indisponivel. por favor tente dentro de alguns minutos")
                } else if (volleyError is ParseError) {
                    Log.e("MainActivity", "Erro gerado! por favor, tente mais tarde")
                }
            }
        )
        requestQueue?.add(stringRequest)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_option_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_change_theme) {
            ThemeHelper.showThemeChooserDialog(this)
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        @JvmStatic
        var mAuth: FirebaseAuth? = null

        @JvmStatic
        var myAppDatabase: RoomDB? = null
    }
}
