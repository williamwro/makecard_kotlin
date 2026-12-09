package br.com.makecard

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.AuthFailureError
import com.android.volley.NetworkError
import com.android.volley.ParseError
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.ServerError
import com.android.volley.TimeoutError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.thecode.aestheticdialogs.AestheticDialog
import com.thecode.aestheticdialogs.DialogAnimation
import com.thecode.aestheticdialogs.DialogStyle
import com.thecode.aestheticdialogs.DialogType
import com.thecode.aestheticdialogs.OnDialogClickListener
import org.json.JSONException
import org.json.JSONObject
import java.util.HashMap
import java.util.Properties
import java.util.Random
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.MessagingException
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

class MainActivityRedefinirSenha : AppCompatActivity() {

    var mensagemEmail: String? = null
    private lateinit var btnRedefinir: Button
    private lateinit var btnConfirmarEmail: Button
    private lateinit var btnAutenticar: Button
    private lateinit var editEmailRedefinir: EditText
    private lateinit var editTitular: EditText

    private var requestQueue: RequestQueue? = null
    var senhaApp: String? = null
    var emailApp: String? = null

    var matricula: String? = null
    var empregador: String? = null
    var nomeTitular: String? = null
    var emailDigitado: String? = null
    var mUser: FirebaseUser? = null
    var usuarioLocals: List<Usuario_local>? = null
    var senhaAssoc: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_redefinir_senha)

        val root = findViewById<android.view.View>(R.id.scrollRedefiniSenha)
        root?.let { v ->
            ViewCompat.setOnApplyWindowInsetsListener(v) { view, insets ->
                val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
                val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
                val bottomPadding = maxOf(imeInsets.bottom, insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom)
                view.setPadding(view.paddingLeft, statusBarInsets.top, view.paddingRight, bottomPadding)
                insets
            }
        }

        btnRedefinir = findViewById(R.id.btnRedefinir)
        editEmailRedefinir = findViewById(R.id.editEmailRedefinir)
        btnConfirmarEmail = findViewById(R.id.btnConfirmarEmail)
        btnAutenticar = findViewById(R.id.btnAutenticar)
        editTitular = findViewById(R.id.editTitular)

        val intent = intent
        val toolbar = findViewById<Toolbar>(R.id.toolbar_menu)
        setSupportActionBar(toolbar)

        btnAutenticar.isEnabled = false
        btnRedefinir.isEnabled = false
        editTitular.isEnabled = false

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            val drawable = ResourcesCompat.getDrawable(resources, R.drawable.ic_arrow_back_black_24dp, null)
            setHomeAsUpIndicator(drawable)
            setDisplayShowHomeEnabled(true)
            title = "MAKECARD"
        }

        mAuth = FirebaseAuth.getInstance()
        mUser = mAuth?.currentUser

        btnConfirmarEmail.setOnClickListener {
            buscaSenha(intent.getStringExtra("cartao"))
        }

        btnAutenticar.setOnClickListener {
            val emailStr = emailApp
            val senhaStr = senhaApp
            if (emailStr != null && senhaStr != null) {
                mAuth?.signInWithEmailAndPassword(emailStr, senhaStr)?.addOnCompleteListener { task ->
                    mUser = mAuth?.currentUser
                    if (task.isSuccessful && mUser != null) {
                        reautenticar(mUser, emailStr)
                        btnAutenticar.isEnabled = false
                        btnRedefinir.isEnabled = true
                    } else {
                        val error = task.exception?.message ?: "Erro na autenticação"
                        Toast.makeText(this@MainActivityRedefinirSenha, error, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        btnRedefinir.setOnClickListener {
            val random = Random()
            val randomNum = random.nextInt((999999 - 111111) + 1) + 111111
            val novasenha = randomNum.toString()
            val emailDestino = editEmailRedefinir.text.toString().trim()

            mUser?.let { currentUser ->
                redefinirSenha(currentUser, novasenha, emailDestino, matricula, empregador)
            }
        }

        myAppDatabase = RoomDB.getInstance(applicationContext)
        usuarioLocals = myAppDatabase?.usuario_localDao()?.all
        usuarioLocals?.let { list ->
            for (usr in list) {
                senhaAssoc = usr.senhaassoc
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return if (isTaskRoot) {
            finish()
            false
        } else {
            val intent = Intent(this@MainActivityRedefinirSenha, Activity_tela_User::class.java)
            startActivity(intent)
            true
        }
    }

    private fun buscaSenha(cartao: String?) {
        val urlm = getString(R.string.HOST) + "localiza_senha_associado_app.php"
        requestQueue = Volley.newRequestQueue(applicationContext)

        val stringRequest = object : StringRequest(
            Method.POST, urlm,
            { response ->
                try {
                    val campos = JSONObject(response)
                    val existeCartao = campos.optString("existe_cartao", "false")
                    if ("true" == existeCartao) {
                        emailApp = campos.optString("email", "")
                        senhaApp = campos.optString("senha", "")
                        matricula = campos.optString("cod_associado", "")
                        empregador = campos.optString("empregador", "")
                        nomeTitular = campos.optString("nome", "")

                        if (editEmailRedefinir.text.toString().trim() == emailApp?.trim()) {
                            editTitular.setText(nomeTitular)
                            btnConfirmarEmail.isEnabled = false
                            btnAutenticar.isEnabled = true
                            editEmailRedefinir.isEnabled = false

                            AestheticDialog.Builder(this@MainActivityRedefinirSenha, DialogStyle.FLAT, DialogType.SUCCESS).apply {
                                setTitle("Atenção!")
                                setMessage("E-mail confirmado com sucesso!")
                                setCancelable(false)
                                setDarkMode(true)
                                setGravity(android.view.Gravity.CENTER)
                                setAnimation(DialogAnimation.SHRINK)
                                setOnClickListener(object : OnDialogClickListener {
                                    override fun onClick(builder: AestheticDialog.Builder) {
                                        AestheticDialog.Builder(this@MainActivityRedefinirSenha, DialogStyle.RAINBOW, DialogType.INFO).apply {
                                            setTitle("Atenção!")
                                            setMessage("Click no botão Confirmar o nome do titular!")
                                            setCancelable(false)
                                            setDarkMode(true)
                                            setGravity(android.view.Gravity.CENTER)
                                            setAnimation(DialogAnimation.SHRINK)
                                            show()
                                        }
                                        builder.dismiss()
                                    }
                                })
                                show()
                            }
                        } else {
                            AestheticDialog.Builder(this@MainActivityRedefinirSenha, DialogStyle.RAINBOW, DialogType.ERROR).apply {
                                setTitle("Atenção!")
                                setMessage("O e-mail digitado não é igual ao e-mail cadastrado!")
                                setCancelable(false)
                                setDarkMode(true)
                                setGravity(android.view.Gravity.CENTER)
                                setAnimation(DialogAnimation.SHRINK)
                                show()
                            }
                        }
                    } else {
                        AestheticDialog.Builder(this@MainActivityRedefinirSenha, DialogStyle.FLAT, DialogType.ERROR).apply {
                            setTitle("Atenção!")
                            setMessage("O cartão está incorreto !!!")
                            setCancelable(false)
                            setDarkMode(true)
                            setGravity(android.view.Gravity.CENTER)
                            setAnimation(DialogAnimation.SHRINK)
                            setOnClickListener(object : OnDialogClickListener {
                                override fun onClick(builder: AestheticDialog.Builder) {
                                    val intent = Intent(this@MainActivityRedefinirSenha, MainActivity::class.java)
                                    startActivity(intent)
                                }
                            })
                            show()
                        }
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            },
            { volleyError ->
                val message = when (volleyError) {
                    is NetworkError, is AuthFailureError, is TimeoutError -> "Não está conectado a Internet"
                    is ServerError -> "Servidor indisponivel. por favor tente dentro de alguns minutos"
                    is ParseError -> "Erro gerado! por favor, tente mais tarde"
                    else -> "Erro na conexão"
                }
                Toast.makeText(this@MainActivityRedefinirSenha, message, Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): Map<String, String> {
                val map = HashMap<String, String>()
                map["cartao"] = cartao ?: ""
                return map
            }
        }
        requestQueue?.add(stringRequest)
    }

    private fun reautenticar(firebaseUser: FirebaseUser?, emailApp: String) {
        if (firebaseUser == null) {
            Toast.makeText(this, "Usuário não autenticado.", Toast.LENGTH_SHORT).show()
            return
        }
        val currentSenhaApp = senhaApp
        if (senhaAssoc != null && currentSenhaApp != null) {
            val credential = EmailAuthProvider.getCredential(emailApp, currentSenhaApp)
            firebaseUser.reauthenticate(credential).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    AestheticDialog.Builder(this@MainActivityRedefinirSenha, DialogStyle.FLAT, DialogType.SUCCESS).apply {
                        setTitle("Atenção!")
                        setMessage("O nome do titular foi comfirmado com sucesso!")
                        setCancelable(false)
                        setDarkMode(true)
                        setGravity(android.view.Gravity.CENTER)
                        setAnimation(DialogAnimation.SHRINK)
                        setOnClickListener(object : OnDialogClickListener {
                            override fun onClick(builder: AestheticDialog.Builder) {
                                AestheticDialog.Builder(this@MainActivityRedefinirSenha, DialogStyle.RAINBOW, DialogType.INFO).apply {
                                    setTitle("Atenção!")
                                    setMessage("Click no botão Redefinir a senha!")
                                    setCancelable(false)
                                    setDarkMode(true)
                                    setGravity(android.view.Gravity.CENTER)
                                    setAnimation(DialogAnimation.SHRINK)
                                    show()
                                }
                                builder.dismiss()
                            }
                        })
                        show()
                    }
                }
            }
        } else {
            AestheticDialog.Builder(this@MainActivityRedefinirSenha, DialogStyle.FLAT, DialogType.ERROR).apply {
                setTitle("Atenção!")
                setMessage("Identificanos que voce nunca fez login do app Makecard neste celular, é necessário que se faça o primeiro login, antes de redefinir a senha.")
                setCancelable(false)
                setDarkMode(true)
                setGravity(android.view.Gravity.CENTER)
                setAnimation(DialogAnimation.SHRINK)
                setOnClickListener(object : OnDialogClickListener {
                    override fun onClick(builder: AestheticDialog.Builder) {
                        val intent = Intent(this@MainActivityRedefinirSenha, MainActivity::class.java)
                        startActivity(intent)
                    }
                })
                show()
            }
        }
    }

    private fun redefinirSenha(firebaseUser: FirebaseUser, novasenha: String, emaildestino: String, matricula: String?, empregador: String?) {
        firebaseUser.updatePassword(novasenha).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                atualizaSenhaAssociado(matricula, empregador, novasenha)

                AestheticDialog.Builder(this@MainActivityRedefinirSenha, DialogStyle.FLAT, DialogType.SUCCESS).apply {
                    setTitle("Parabens!")
                    setMessage("A nova senha foi encaminhada no e-mail cadastrado: $emaildestino !!!")
                    setCancelable(false)
                    setDarkMode(true)
                    setGravity(android.view.Gravity.CENTER)
                    setAnimation(DialogAnimation.SHRINK)
                    setOnClickListener(object : OnDialogClickListener {
                        override fun onClick(builder: AestheticDialog.Builder) {
                            val intent = Intent(this@MainActivityRedefinirSenha, MainActivity::class.java)
                            startActivity(intent)
                        }
                    })
                    show()
                }

                sendEmail(novasenha, emaildestino)
            } else {
                Toast.makeText(this@MainActivityRedefinirSenha, task.exception?.message ?: "Erro ao atualizar senha", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun atualizaSenhaAssociado(matricula: String?, empregador: String?, senha: String?) {
        val urlm = getString(R.string.HOST) + "atualiza_senha_app.php"
        requestQueue = Volley.newRequestQueue(this@MainActivityRedefinirSenha)
        val stringRequest = object : StringRequest(
            Method.POST, urlm,
            { response -> },
            { error -> }
        ) {
            override fun getParams(): Map<String, String> {
                val map = HashMap<String, String>()
                map["senha"] = senha ?: ""
                map["matricula"] = matricula ?: ""
                map["empregador"] = empregador ?: ""
                return map
            }
        }
        requestQueue?.add(stringRequest)
    }

    fun sendEmail(senhaX: String, emailDestino: String) {
        try {
            emailHtml(senhaX)
            val stringSenderEmail = "suporte.makecard@gmail.com"
            val stringPasswordSenderEmail = "xutr lknx abux kgwa"
            val stringHost = "smtp.gmail.com"

            val properties = System.getProperties()
            properties["mail.smtp.host"] = stringHost
            properties["mail.smtp.port"] = "465"
            properties["mail.smtp.ssl.enable"] = "true"
            properties["mail.smtp.auth"] = "true"

            val session = Session.getInstance(properties, object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication {
                    return PasswordAuthentication(stringSenderEmail, stringPasswordSenderEmail)
                }
            })

            val mimeMessage = MimeMessage(session).apply {
                addRecipient(Message.RecipientType.TO, InternetAddress(emailDestino))
                subject = "Nova senha login App Makecard"
                setContent(mensagemEmail, "text/html")
            }

            Thread {
                try {
                    Transport.send(mimeMessage)
                } catch (e: MessagingException) {
                    e.printStackTrace()
                }
            }.start()
        } catch (e: MessagingException) {
            e.printStackTrace()
        }
    }

    private fun emailHtml(senhaX: String) {
        mensagemEmail = "<!DOCTYPE html PUBLIC '-//W3C//DTD XHTML 1.0 Transitional//EN' 'http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd'>" +
                "<html xmlns='http://www.w3.org/1999/xhtml' xmlns:o='urn:schemas-microsoft-com:office:office'>" +
                "<head><meta charset='UTF-8'><meta content='width=device-width, initial-scale=1' name='viewport'></head>" +
                "<body><p>Segue a nova senha para acesso ao App e site Makecard.</p><h2>$senhaX</h2><p>Atenciosamente,<br>Makecard Tecnologia</p></body></html>"
    }

    companion object {
        @JvmStatic
        var mAuth: FirebaseAuth? = null

        @JvmStatic
        var myAppDatabase: RoomDB? = null
    }
}
