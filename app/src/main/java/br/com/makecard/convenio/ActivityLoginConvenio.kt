package br.com.makecard.convenio

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import br.com.makecard.Convenio_local
import br.com.makecard.Menu2MainActivity
import br.com.makecard.R
import br.com.makecard.RoomDBConvenio
import br.com.makecard.TelaContainerConvenio
import br.com.makecard.ui.theme.MakecardTheme
import br.com.makecard.util.ThemeHelper
import com.android.volley.AuthFailureError
import com.android.volley.NetworkError
import com.android.volley.ParseError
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
import org.json.JSONException
import org.json.JSONObject

class ActivityLoginConvenio : AppCompatActivity() {

    private var requestQueue: RequestQueue? = null
    private var firebaseFirestore: FirebaseFirestore? = null
    private var mAuth: FirebaseAuth? = null

    var idcLogconv: Int = 0
    var nLogconv: String = ""
    var rotuloConvenioStr: String = ""

    private var usuarioInicialState by mutableStateOf("")
    private var rotuloConvenioState by mutableStateOf("Login do Convenio")
    private var isLoadingState by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        inicializarFirebase()

        myAppDatabase = RoomDBConvenio.getInstance(applicationContext)
        val convenioLocals = myAppDatabase?.convenio_localDao()?.all.orEmpty()

        for (usrc in convenioLocals) {
            idcLogconv = usrc.id
            nLogconv = usrc.logconv.orEmpty()
            rotuloConvenioStr = usrc.nomeconvenio.orEmpty()
        }

        usuarioInicialState = nLogconv
        rotuloConvenioState = if (rotuloConvenioStr.isBlank()) "Login do Convenio" else rotuloConvenioStr

        setContent {
            MakecardTheme {
                TelaLoginConvenioScreen(
                    usuarioInicial = usuarioInicialState,
                    rotuloConvenio = rotuloConvenioState,
                    isLoading = isLoadingState,
                    onEntrarClick = { usuarioInput, senhaInput ->
                        executarLogin(usuarioInput, senhaInput)
                    },
                    onEsqueciSenhaClick = { usuarioInput ->
                        esqueciSenha(usuarioInput)
                    },
                    onBackClick = {
                        onSupportNavigateUp()
                    },
                    onThemeClick = {
                        ThemeHelper.showThemeChooserDialog(this@ActivityLoginConvenio)
                    }
                )
            }
        }
    }

    private fun inicializarFirebase() {
        FirebaseApp.initializeApp(this)
        firebaseFirestore = FirebaseFirestore.getInstance()
        mAuth = FirebaseAuth.getInstance()
    }

    override fun onSupportNavigateUp(): Boolean {
        val intent = Intent(this@ActivityLoginConvenio, Menu2MainActivity::class.java)
        startActivity(intent)
        finish()
        return true
    }

    private fun esqueciSenha(usuarioInput: String) {
        if (usuarioInput.isNotBlank()) {
            val intent = Intent(this@ActivityLoginConvenio, MainActivityRedefinirSenhaConvenio::class.java).apply {
                putExtra("usuario", usuarioInput)
            }
            startActivity(intent)
        } else {
            AestheticDialog.Builder(this@ActivityLoginConvenio, DialogStyle.FLAT, DialogType.ERROR).apply {
                setTitle("Atenção!")
                setMessage("Para recuperar a senha tem que informar o usuário do convenio!")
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

    private fun executarLogin(usuarioInput: String, senhaInput: String) {
        if (usuarioInput.isBlank()) {
            AestheticDialog.Builder(this@ActivityLoginConvenio, DialogStyle.FLAT, DialogType.ERROR)
                .setTitle("Atenção!")
                .setMessage("Informe o usuário!")
                .setCancelable(false)
                .setGravity(Gravity.CENTER)
                .setAnimation(DialogAnimation.SHRINK)
                .show()
            return
        }
        if (senhaInput.isBlank()) {
            AestheticDialog.Builder(this@ActivityLoginConvenio, DialogStyle.FLAT, DialogType.ERROR)
                .setTitle("Atenção!")
                .setMessage("Informe a senha!")
                .setCancelable(false)
                .setGravity(Gravity.CENTER)
                .setAnimation(DialogAnimation.SHRINK)
                .show()
            return
        }

        isLoadingState = true

        val urlm = getString(R.string.HOST) + "convenio_autenticar_app.php"
        requestQueue = Volley.newRequestQueue(this)

        val stringRequest = object : StringRequest(
            Method.POST, urlm,
            { response ->
                isLoadingState = false
                try {
                    val campos = JSONObject(response)
                    val resultado = campos.optString("tipo_login", "")

                    if (resultado == "login sucesso") {
                        val convenioLocal = Convenio_local().apply {
                            logconv = usuarioInput
                            senha_convenio = senhaInput
                            nomeconvenio = campos.optString("razaosocial", "")
                        }

                        if (nLogconv.isBlank()) {
                            myAppDatabase?.convenio_localDao()?.insert(convenioLocal)
                        } else if (nLogconv != usuarioInput) {
                            myAppDatabase?.convenio_localDao()?.update(
                                idcLogconv,
                                usuarioInput,
                                campos.optString("razaosocial", "")
                            )
                        }

                        val emailRes = campos.optString("email", "")
                        val senhaRes = campos.optString("senha", "")

                        if (emailRes.isNotBlank()) {
                            try {
                                mAuth?.createUserWithEmailAndPassword(emailRes, senhaRes)
                                    ?.addOnCompleteListener(this@ActivityLoginConvenio) { task ->
                                        if (task.isSuccessful) {
                                            entrarPorEmailSenha(emailRes, senhaRes)
                                        }
                                    }
                            } catch (e: Exception) {
                                Log.e(TAG, "Erro Firebase auth: ${e.message}")
                            }
                        }

                        val intent = Intent(this@ActivityLoginConvenio, TelaContainerConvenio::class.java).apply {
                            putExtra("cod_convenio", campos.optString("cod_convenio", ""))
                            putExtra("razaosocial", campos.optString("razaosocial", ""))
                            putExtra("nome_fantasia", campos.optString("nomefantasia", ""))
                            putExtra("endereco", campos.optString("endereco", ""))
                            putExtra("bairro", campos.optString("bairro", ""))
                            putExtra("numero", campos.optString("numero", ""))
                            putExtra("cep", campos.optString("cep", ""))
                            putExtra("cidade", campos.optString("cidade", ""))
                            putExtra("estado", campos.optString("estado", ""))
                            putExtra("email", campos.optString("email", ""))
                            putExtra("cnpj", campos.optString("cnpj", ""))
                            putExtra("cpf", campos.optString("cpf", ""))
                            putExtra("cel", campos.optString("cel", ""))
                            putExtra("tel", campos.optString("tel", ""))
                            putExtra("parcelas", campos.optString("parcela_conv", ""))
                            putExtra("divulga", campos.optString("divulga", ""))
                            putExtra("pede_senha", campos.optString("pede_senha", ""))
                            putExtra("latitude", campos.optString("latitude", ""))
                            putExtra("longitude", campos.optString("longitude", ""))
                            putExtra("id_categoria", campos.optString("id_categoria", ""))
                            putExtra("contato", campos.optString("contato", ""))
                            putExtra("senha", campos.optString("senha", ""))
                            putExtra("aceito_termo", campos.optString("aceita_termo", ""))
                            putExtra("mes_corrente", campos.optString("mes_corrente", ""))
                        }
                        startActivity(intent)
                        finish()

                    } else if (resultado == "login incorreto") {
                        AestheticDialog.Builder(this@ActivityLoginConvenio, DialogStyle.FLAT, DialogType.ERROR)
                            .setTitle("Atenção!")
                            .setMessage("Usuário do estabelecimento ou senha incorretos!")
                            .setCancelable(false)
                            .setGravity(Gravity.CENTER)
                            .setAnimation(DialogAnimation.SHRINK)
                            .show()
                    } else if (resultado == "login vazio") {
                        AestheticDialog.Builder(this@ActivityLoginConvenio, DialogStyle.FLAT, DialogType.ERROR)
                            .setTitle("Atenção!")
                            .setMessage("Informe o Usuário do estabelecimento e a Senha!")
                            .setCancelable(false)
                            .setGravity(Gravity.CENTER)
                            .setAnimation(DialogAnimation.SHRINK)
                            .show()
                    }
                } catch (e: JSONException) {
                    Log.e(TAG, "Erro JSON: ${e.message}")
                    Toast.makeText(this@ActivityLoginConvenio, "Erro ao processar dados", Toast.LENGTH_LONG).show()
                }
            },
            { volleyError ->
                isLoadingState = false
                val message = when (volleyError) {
                    is NetworkError, is AuthFailureError, is TimeoutError -> "Não está conectado a Internet"
                    is ServerError -> "Servidor indisponivel. por favor tente dentro de alguns minutos"
                    is ParseError -> "Erro gerado! por favor, tente mais tarde"
                    else -> "Erro na autenticação"
                }
                Toast.makeText(this@ActivityLoginConvenio, message, Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): Map<String, String> {
                val map = HashMap<String, String>()
                map["userconv"] = usuarioInput
                map["passconv"] = senhaInput
                return map
            }
        }
        requestQueue?.add(stringRequest)
    }

    private fun entrarPorEmailSenha(email: String, password: String) {
        if (email.isNotBlank() && password.isNotBlank() && email != "null" && password != "null") {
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
                    Log.e(TAG, "Erro signInAnonymously: ${task.exception?.message}")
                }
            }
        }
    }

    companion object {
        private const val TAG = "ActivityLoginConvenio"

        @JvmStatic
        var myAppDatabase: RoomDBConvenio? = null
    }
}
