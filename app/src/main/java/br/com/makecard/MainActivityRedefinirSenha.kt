package br.com.makecard

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.makecard.ui.components.MakecardPrimaryButton
import br.com.makecard.ui.components.MakecardTopBar
import br.com.makecard.ui.components.MakecardWaveBackground
import br.com.makecard.ui.components.rememberMakecardDrawablePainter
import br.com.makecard.ui.theme.MakecardDarkGreen
import br.com.makecard.ui.theme.MakecardTheme
import com.android.volley.AuthFailureError
import com.android.volley.NetworkError
import com.android.volley.ParseError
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

    private var emailState by mutableStateOf("")
    private var titularState by mutableStateOf("")
    private var isEmailEnabled by mutableStateOf(true)
    private var isConfirmarEmailEnabled by mutableStateOf(true)
    private var isAutenticarEnabled by mutableStateOf(false)
    private var isRedefinirEnabled by mutableStateOf(false)
    private var isLoading by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mAuth = FirebaseAuth.getInstance()
        mUser = mAuth?.currentUser

        myAppDatabase = RoomDB.getInstance(applicationContext)
        usuarioLocals = myAppDatabase?.usuario_localDao()?.all
        usuarioLocals?.let { list ->
            for (usr in list) {
                senhaAssoc = usr.senhaassoc
            }
        }

        val cartaoExtra = intent.getStringExtra("cartao")

        setContent {
            MakecardTheme {
                RedefinirSenhaScreen(
                    email = emailState,
                    onEmailChange = { emailState = it },
                    titular = titularState,
                    isEmailEnabled = isEmailEnabled,
                    isConfirmarEmailEnabled = isConfirmarEmailEnabled,
                    isAutenticarEnabled = isAutenticarEnabled,
                    isRedefinirEnabled = isRedefinirEnabled,
                    isLoading = isLoading,
                    onBackClick = { onSupportNavigateUp() },
                    onConfirmarEmailClick = { buscaSenha(cartaoExtra) },
                    onAutenticarClick = {
                        val emailStr = emailApp
                        val senhaStr = senhaApp
                        if (emailStr != null && senhaStr != null) {
                            isLoading = true
                            mAuth?.signInWithEmailAndPassword(emailStr, senhaStr)
                                ?.addOnCompleteListener { task ->
                                    isLoading = false
                                    mUser = mAuth?.currentUser
                                    if (task.isSuccessful && mUser != null) {
                                        reautenticar(mUser, emailStr)
                                        isAutenticarEnabled = false
                                        isRedefinirEnabled = true
                                    } else {
                                        val error = task.exception?.message ?: "Erro na autenticação"
                                        Toast.makeText(
                                            this@MainActivityRedefinirSenha,
                                            error,
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                        }
                    },
                    onRedefinirClick = {
                        val random = Random()
                        val randomNum = random.nextInt((999999 - 111111) + 1) + 111111
                        val novasenha = randomNum.toString()
                        val emailDestino = emailState.trim()

                        mUser?.let { currentUser ->
                            redefinirSenha(currentUser, novasenha, emailDestino, matricula, empregador)
                        }
                    }
                )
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
        isLoading = true
        val urlm = getString(R.string.HOST) + "localiza_senha_associado_app.php"
        requestQueue = Volley.newRequestQueue(applicationContext)

        val stringRequest = object : StringRequest(
            Method.POST, urlm,
            { response ->
                isLoading = false
                try {
                    val campos = JSONObject(response)
                    val existeCartao = campos.optString("existe_cartao", "false")
                    if ("true" == existeCartao) {
                        emailApp = campos.optString("email", "")
                        senhaApp = campos.optString("senha", "")
                        matricula = campos.optString("cod_associado", "")
                        empregador = campos.optString("empregador", "")
                        nomeTitular = campos.optString("nome", "")

                        if (emailState.trim() == emailApp?.trim()) {
                            titularState = nomeTitular.orEmpty()
                            isConfirmarEmailEnabled = false
                            isAutenticarEnabled = true
                            isEmailEnabled = false

                            AestheticDialog.Builder(
                                this@MainActivityRedefinirSenha,
                                DialogStyle.FLAT,
                                DialogType.SUCCESS
                            ).apply {
                                setTitle("Atenção!")
                                setMessage("E-mail confirmado com sucesso!")
                                setCancelable(false)
                                setDarkMode(true)
                                setGravity(Gravity.CENTER)
                                setAnimation(DialogAnimation.SHRINK)
                                setOnClickListener(object : OnDialogClickListener {
                                    override fun onClick(builder: AestheticDialog.Builder) {
                                        AestheticDialog.Builder(
                                            this@MainActivityRedefinirSenha,
                                            DialogStyle.RAINBOW,
                                            DialogType.INFO
                                        ).apply {
                                            setTitle("Atenção!")
                                            setMessage("Click no botão Confirmar o nome do titular!")
                                            setCancelable(false)
                                            setDarkMode(true)
                                            setGravity(Gravity.CENTER)
                                            setAnimation(DialogAnimation.SHRINK)
                                            show()
                                        }
                                        builder.dismiss()
                                    }
                                })
                                show()
                            }
                        } else {
                            AestheticDialog.Builder(
                                this@MainActivityRedefinirSenha,
                                DialogStyle.RAINBOW,
                                DialogType.ERROR
                            ).apply {
                                setTitle("Atenção!")
                                setMessage("O e-mail digitado não é igual ao e-mail cadastrado!")
                                setCancelable(false)
                                setDarkMode(true)
                                setGravity(Gravity.CENTER)
                                setAnimation(DialogAnimation.SHRINK)
                                show()
                            }
                        }
                    } else {
                        AestheticDialog.Builder(
                            this@MainActivityRedefinirSenha,
                            DialogStyle.FLAT,
                            DialogType.ERROR
                        ).apply {
                            setTitle("Atenção!")
                            setMessage("O cartão está incorreto !!!")
                            setCancelable(false)
                            setDarkMode(true)
                            setGravity(Gravity.CENTER)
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
                isLoading = false
                val message = when (volleyError) {
                    is NetworkError, is AuthFailureError, is TimeoutError -> "Não está conectado a Internet"
                    is ServerError -> "Servidor indisivel. por favor tente dentro de alguns minutos"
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
                    AestheticDialog.Builder(
                        this@MainActivityRedefinirSenha,
                        DialogStyle.FLAT,
                        DialogType.SUCCESS
                    ).apply {
                        setTitle("Atenção!")
                        setMessage("O nome do titular foi comfirmado com sucesso!")
                        setCancelable(false)
                        setDarkMode(true)
                        setGravity(Gravity.CENTER)
                        setAnimation(DialogAnimation.SHRINK)
                        setOnClickListener(object : OnDialogClickListener {
                            override fun onClick(builder: AestheticDialog.Builder) {
                                AestheticDialog.Builder(
                                    this@MainActivityRedefinirSenha,
                                    DialogStyle.RAINBOW,
                                    DialogType.INFO
                                ).apply {
                                    setTitle("Atenção!")
                                    setMessage("Click no botão Redefinir a senha!")
                                    setCancelable(false)
                                    setDarkMode(true)
                                    setGravity(Gravity.CENTER)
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
            AestheticDialog.Builder(
                this@MainActivityRedefinirSenha,
                DialogStyle.FLAT,
                DialogType.ERROR
            ).apply {
                setTitle("Atenção!")
                setMessage("Identificanos que voce nunca fez login do app Makecard neste celular, é necessário que se faça o primeiro login, antes de redefinir a senha.")
                setCancelable(false)
                setDarkMode(true)
                setGravity(Gravity.CENTER)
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

    private fun redefinirSenha(
        firebaseUser: FirebaseUser,
        novasenha: String,
        emaildestino: String,
        matricula: String?,
        empregador: String?
    ) {
        isLoading = true
        firebaseUser.updatePassword(novasenha).addOnCompleteListener { task ->
            isLoading = false
            if (task.isSuccessful) {
                atualizaSenhaAssociado(matricula, empregador, novasenha)

                AestheticDialog.Builder(
                    this@MainActivityRedefinirSenha,
                    DialogStyle.FLAT,
                    DialogType.SUCCESS
                ).apply {
                    setTitle("Parabens!")
                    setMessage("A nova senha foi encaminhada no e-mail cadastrado: $emaildestino !!!")
                    setCancelable(false)
                    setDarkMode(true)
                    setGravity(Gravity.CENTER)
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
                Toast.makeText(
                    this@MainActivityRedefinirSenha,
                    task.exception?.message ?: "Erro ao atualizar senha",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun atualizaSenhaAssociado(matricula: String?, empregador: String?, senha: String?) {
        val urlm = getString(R.string.HOST) + "atualiza_senha_app.php"
        requestQueue = Volley.newRequestQueue(this@MainActivityRedefinirSenha)
        val stringRequest = object : StringRequest(
            Method.POST, urlm,
            { _ -> },
            { _ -> }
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
        mensagemEmail =
            "<!DOCTYPE html PUBLIC '-//W3C//DTD XHTML 1.0 Transitional//EN' 'http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd'>" +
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

@Composable
fun RedefinirSenhaScreen(
    email: String,
    onEmailChange: (String) -> Unit,
    titular: String,
    isEmailEnabled: Boolean,
    isConfirmarEmailEnabled: Boolean,
    isAutenticarEnabled: Boolean,
    isRedefinirEnabled: Boolean,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    onConfirmarEmailClick: () -> Unit,
    onAutenticarClick: () -> Unit,
    onRedefinirClick: () -> Unit
) {
    Scaffold(
        topBar = {
            MakecardTopBar(
                title = "MAKECARD",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        MakecardWaveBackground(
            modifier = Modifier.padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = rememberMakecardDrawablePainter(id = R.mipmap.ic_launcher_round),
                    contentDescription = "MakeCard",
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Text(
                    text = "Informe o e-mail cadastrado para receber a nova senha",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MakecardDarkGreen,
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    enabled = isEmailEnabled && !isLoading,
                    label = { Text(text = stringResource(R.string.e_mail)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                MakecardPrimaryButton(
                    text = stringResource(R.string.confirmar_o_email_digitado),
                    onClick = onConfirmarEmailClick,
                    enabled = isConfirmarEmailEnabled,
                    isLoading = isLoading && isConfirmarEmailEnabled
                )

                OutlinedTextField(
                    value = titular,
                    onValueChange = {},
                    enabled = false,
                    label = { Text(text = stringResource(R.string.titular)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                MakecardPrimaryButton(
                    text = stringResource(R.string.confirma_o_nome_do_tilular),
                    onClick = onAutenticarClick,
                    enabled = isAutenticarEnabled,
                    isLoading = isLoading && isAutenticarEnabled
                )

                Spacer(modifier = Modifier.height(12.dp))

                MakecardPrimaryButton(
                    text = stringResource(R.string.redefinir),
                    onClick = onRedefinirClick,
                    enabled = isRedefinirEnabled,
                    isLoading = isLoading && isRedefinirEnabled
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RedefinirSenhaScreenPreview() {
    MakecardTheme {
        RedefinirSenhaScreen(
            email = "usuario@makecard.com.br",
            onEmailChange = {},
            titular = "JOÃO DA SILVA",
            isEmailEnabled = true,
            isConfirmarEmailEnabled = true,
            isAutenticarEnabled = false,
            isRedefinirEnabled = false,
            isLoading = false,
            onBackClick = {},
            onConfirmarEmailClick = {},
            onAutenticarClick = {},
            onRedefinirClick = {}
        )
    }
}
