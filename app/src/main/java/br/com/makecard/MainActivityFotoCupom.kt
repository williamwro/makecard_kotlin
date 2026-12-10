package br.com.makecard

import android.Manifest
import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import br.com.makecard.ui.theme.MakecardBrandGreen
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
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MainActivityFotoCupom : AppCompatActivity() {

    lateinit var mStorage: FirebaseStorage
    lateinit var mDevicePolicyManager: DevicePolicyManager
    private var mCurrentPhotoPath: String? = null
    var photoURI_AUX: Uri? = null

    var Obj_nome: String? = null
    var cod_convenio: String? = null
    var nome_fantasia: String? = null
    var razaosocial: String? = null
    var celular: String? = null
    var Obj_valorpedido: String? = null
    var endereco: String? = null
    var bairro: String? = null
    var cidade: String? = null
    var cnpj: String? = null
    var cpf: String? = null
    var parcelas: String? = null
    var nparcelas: String? = null
    var token_associado: String? = null
    var email: String? = null
    var senha: String? = null
    var cartao: String? = null
    var mes_corrente: String? = null
    var primeiro_mes: String? = null
    var categoria: String? = null
    var matricula: String? = null
    var pass: String? = null
    var empregador: String? = null
    var Val_parcela_float: String? = null
    var nparcelas_selecionada: String? = null
    var uri_retornado: String = ""

    private var requestQueue2: RequestQueue? = null
    private lateinit var firebaseFirestore: FirebaseFirestore

    private var capturedBitmapState by mutableStateOf<Bitmap?>(null)
    private var uploadProgressState by mutableFloatStateOf(0f)
    private var isSavingState by mutableStateOf(false)

    private val cameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                dispatchTakePictureIntent()
            } else {
                Toast.makeText(
                    this,
                    "Permissão de câmera é necessária para tirar a foto do comprovante.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    private val someActivityResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val path = mCurrentPhotoPath
                if (path != null) {
                    val imgFile = File(path)
                    if (imgFile.exists()) {
                        capturedBitmapState = BitmapFactory.decodeFile(imgFile.absolutePath)
                    }
                }
            } else {
                photoURI_AUX = null
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        matricula = intent.getStringExtra("matricula")
        Obj_nome = intent.getStringExtra("nome")
        cod_convenio = intent.getStringExtra("cod_convenio")
        nome_fantasia = intent.getStringExtra("nome_fantasia")
        razaosocial = intent.getStringExtra("razaosocial")
        celular = intent.getStringExtra("celular")
        Obj_valorpedido = intent.getStringExtra("valor_pedido")
        endereco = intent.getStringExtra("endereco")
        bairro = intent.getStringExtra("bairro")
        cidade = intent.getStringExtra("cidade")
        cnpj = intent.getStringExtra("cnpj")
        cpf = intent.getStringExtra("cpf")
        parcelas = intent.getStringExtra("parcelas")
        nparcelas = intent.getStringExtra("nparcelas")
        token_associado = intent.getStringExtra("token_associado")
        email = intent.getStringExtra("email")
        senha = intent.getStringExtra("senha")
        cartao = intent.getStringExtra("codcarteira")
        mes_corrente = intent.getStringExtra("mes_corrente")
        primeiro_mes = intent.getStringExtra("primeiro_mes") ?: ""
        categoria = intent.getStringExtra("id_categoria")
        pass = intent.getStringExtra("pass")
        empregador = intent.getStringExtra("empregador")
        Val_parcela_float = intent.getStringExtra("Val_parcela_float")
        nparcelas_selecionada = intent.getStringExtra("nparcelas_selecionada")

        mStorage = FirebaseStorage.getInstance()
        mDevicePolicyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        requestQueue2 = Volley.newRequestQueue(this)
        firebaseFirestore = FirebaseFirestore.getInstance()

        setContent {
            MakecardTheme {
                FotoCupomScreen(
                    capturedBitmap = capturedBitmapState,
                    uploadProgress = uploadProgressState,
                    isSaving = isSavingState,
                    onTirarFotoClick = { getPermissions() },
                    onSalvarClick = { salvarEGravar() },
                    onRetornarHomeClick = { retornaTela() }
                )
            }
        }
    }

    private fun salvarEGravar() {
        isSavingState = true
        val ref = mStorage.reference.child("cumpons/${UUID.randomUUID()}")
        val uriAux = photoURI_AUX

        if (uriAux != null) {
            ref.putFile(uriAux)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        ref.downloadUrl.addOnSuccessListener { uri ->
                            uri_retornado = uri.toString()
                            grava()
                        }
                    }
                }
                .addOnFailureListener {
                    isSavingState = false
                    Toast.makeText(
                        this@MainActivityFotoCupom,
                        "Não enviou,não achou a pasta storage no firebase, conctact o administrador",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnProgressListener { snapshot ->
                    val progress = snapshot.bytesTransferred.toFloat() / snapshot.totalByteCount.coerceAtLeast(1L).toFloat()
                    uploadProgressState = progress.coerceIn(0f, 1f)
                }
        } else {
            grava()
        }
    }

    private fun grava() {
        val urlm = resources.getString(R.string.HOST) + "grava_venda_app.php"
        requestQueue2 = Volley.newRequestQueue(applicationContext)
        val stringRequest = object : StringRequest(
            Request.Method.POST,
            urlm,
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    val contaApp = Conta_app()
                    val objSituacao = jsonResponse.optString("situacao", "")
                    if ("senha_errada".equals(objSituacao, ignoreCase = true) ||
                        "erro".equals(objSituacao, ignoreCase = true) ||
                        !jsonResponse.has("registrolan")
                    ) {
                        isSavingState = false
                        val msg = jsonResponse.optString("mensagem", "A senha do cartão está incorreta!")
                        Toast.makeText(this@MainActivityFotoCupom, msg, Toast.LENGTH_LONG).show()
                    } else {
                        val objRegistrolan = jsonResponse.getString("registrolan")
                        val objMatricula = jsonResponse.getString("matricula")
                        val objNome = jsonResponse.getString("nome")
                        val objNparcelas = jsonResponse.getString("nparcelas")
                        val objMesSeq = jsonResponse.getString("mes_seq")
                        primeiro_mes = jsonResponse.getString("primeiro_mes")
                        val objRazaosocial = jsonResponse.getString("razaosocial")
                        val objCodcarteira = jsonResponse.getString("codcarteira")
                        val objValorpedido = jsonResponse.getString("valorpedido")
                        val objDatacad = jsonResponse.getString("datacad")
                        val objHora = jsonResponse.getString("hora")
                        val objCodConvenio = jsonResponse.getString("cod_convenio")
                        val objIdCategoria = jsonResponse.getString("id_categoria")

                        if (objNparcelas.isNotEmpty() && objNparcelas != "1") {
                            val jsonResponsepar = jsonResponse.getJSONArray("parcelas")
                            val qtdeParc = jsonResponsepar.length() - 1
                            for (i in 1 until qtdeParc) {
                                val post = jsonResponsepar.optJSONObject(i) ?: continue
                                val valorParcela = post.getString("valor_parcela")
                                val registrolan = post.getString("registrolan")
                                val mesSeq = post.getString("mes_seq")

                                contaApp.setuid(UUID.randomUUID().toString())
                                contaApp.setcodcarteira(objCodcarteira)
                                contaApp.setcodconvenio(objCodConvenio)
                                contaApp.setdatacad(objDatacad)
                                contaApp.sethora(objHora)
                                contaApp.setmatricula(objMatricula)
                                contaApp.setmes_seq(mesSeq)
                                contaApp.setnome(objNome)
                                contaApp.setnumeroparcelas(objNparcelas)
                                contaApp.setrazaosocial(objRazaosocial)
                                contaApp.setregistrolan(registrolan)
                                contaApp.setvalor_pedido(valorParcela)
                                contaApp.setnparcela(i.toString())

                                firebaseFirestore.collection("conta")
                                    .add(contaApp)
                                    .addOnSuccessListener { docRef -> Log.w("TAG", "Adcionado com ID: ${docRef.id}") }
                                    .addOnFailureListener { e -> Log.w("TAG", "Error adding documet", e) }
                            }
                        } else {
                            contaApp.setuid(UUID.randomUUID().toString())
                            contaApp.setcodcarteira(objCodcarteira)
                            contaApp.setcodconvenio(objCodConvenio)
                            contaApp.setdatacad(objDatacad)
                            contaApp.sethora(objHora)
                            contaApp.setmatricula(objMatricula)
                            contaApp.setmes_seq(objMesSeq)
                            contaApp.setnome(objNome)
                            contaApp.setnumeroparcelas(objNparcelas)
                            contaApp.setrazaosocial(objRazaosocial)
                            contaApp.setregistrolan(objRegistrolan)
                            contaApp.setvalor_pedido(objValorpedido)

                            firebaseFirestore.collection("conta")
                                .add(contaApp)
                                .addOnSuccessListener { docRef -> Log.w("TAG", "Adcionado com ID: ${docRef.id}") }
                                .addOnFailureListener { e -> Log.w("TAG", "Error adding documet", e) }
                        }

                        isSavingState = false
                        val intent2 = Intent(applicationContext, MainActivityConfirma_venda::class.java).apply {
                            putExtra("nome", objNome)
                            putExtra("cod_convenio", cod_convenio)
                            putExtra("nome_fantasia", nome_fantasia)
                            putExtra("razaosocial", razaosocial)
                            putExtra("celular", celular)
                            putExtra("valor_pedido", objValorpedido)
                            putExtra("endereco", endereco)
                            putExtra("bairro", bairro)
                            putExtra("cidade", cidade)
                            putExtra("cnpj", cnpj)
                            putExtra("cpf", cpf)
                            putExtra("mes", objMesSeq)
                            putExtra("primeiro_mes", primeiro_mes)
                            putExtra("parcelas", parcelas)
                            putExtra("lancamento", objRegistrolan)
                            putExtra("uid", contaApp.getuid())
                            putExtra("token_associado", token_associado)
                            putExtra("email", email)
                            putExtra("senha", senha)
                            putExtra("datacad", objDatacad)
                            putExtra("hora", objHora)
                            putExtra("nparcelas", objNparcelas)
                            putExtra("codcarteira", objCodcarteira)
                            putExtra("id_categoria", objIdCategoria)
                        }
                        startActivity(intent2)
                    }
                } catch (e: JSONException) {
                    isSavingState = false
                    e.printStackTrace()
                }
            },
            { volleyError ->
                isSavingState = false
                val message = when (volleyError) {
                    is NetworkError, is AuthFailureError, is TimeoutError ->
                        "O sinal da internet pode estar fraco ou não está conectado a Internet, tente novamente"
                    is ServerError -> "Servidor indisponivel. tente dentro de alguns minutos"
                    is ParseError -> "Erro gerado! por favor, tente mais tarde"
                    else -> null
                }
                if (!message.isNullOrBlank()) {
                    Toast.makeText(applicationContext, message, Toast.LENGTH_LONG).show()
                }
            }
        ) {
            override fun getParams(): Map<String, String> = hashMapOf(
                "cod_convenio" to (cod_convenio ?: ""),
                "matricula" to (matricula ?: ""),
                "pass" to (pass ?: ""),
                "nome" to (Obj_nome ?: ""),
                "cartao" to (cartao ?: ""),
                "empregador" to (empregador ?: ""),
                "valor_pedido" to (Obj_valorpedido?.replace(",", ".") ?: "0.0"),
                "valor_parcela" to (Val_parcela_float?.replace(",", ".") ?: "0.0"),
                "mes_corrente" to (mes_corrente ?: ""),
                "primeiro_mes" to (primeiro_mes ?: ""),
                "qtde_parcelas" to (nparcelas_selecionada ?: "1"),
                "uri_cupom" to uri_retornado
            )
        }
        requestQueue2?.add(stringRequest)
    }

    private fun retornaTela() {
        val intent12 = Intent(this, TelaContainerConvenio::class.java).apply {
            putExtra("cod_convenio", cod_convenio)
            putExtra("nome_fantasia", nome_fantasia)
            putExtra("razaosocial", razaosocial)
            putExtra("endereco", endereco)
            putExtra("bairro", bairro)
            putExtra("cidade", cidade)
            putExtra("cnpj", cnpj)
            putExtra("cpf", cpf)
            putExtra("parcelas", parcelas)
            putExtra("token_associado", token_associado)
            putExtra("email", email)
            putExtra("celular", celular)
            putExtra("senha", senha)
        }
        startActivity(intent12)
    }

    @Throws(IOException::class)
    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val imageFileName = "JPEG_${timeStamp}_"
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val image = File.createTempFile(imageFileName, ".jpg", storageDir)
        mCurrentPhotoPath = image.absolutePath
        return image
    }

    private fun getPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            dispatchTakePictureIntent()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun dispatchTakePictureIntent() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        val photoFile = try {
            createImageFile()
        } catch (ex: IOException) {
            ex.printStackTrace()
            Toast.makeText(this, "Erro ao criar arquivo de imagem.", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val photoURI = FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.provider",
                photoFile
            )
            photoURI_AUX = photoURI
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
            takePictureIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            someActivityResultLauncher.launch(takePictureIntent)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Erro ao iniciar a câmera: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun FotoCupomScreen(
    capturedBitmap: Bitmap?,
    uploadProgress: Float,
    isSaving: Boolean,
    onTirarFotoClick: () -> Unit,
    onSalvarClick: () -> Unit,
    onRetornarHomeClick: () -> Unit
) {
    Scaffold(
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onTirarFotoClick,
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, MakecardBrandGreen)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = MakecardBrandGreen
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tirar foto do comprovante (Opcional)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MakecardBrandGreen
                        )
                    }

                    Button(
                        onClick = onSalvarClick,
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MakecardBrandGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Finalizar e Gravar",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    TextButton(
                        onClick = onRetornarHomeClick,
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.retorna_home),
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uploadProgress > 0f) {
                LinearProgressIndicator(
                    progress = { uploadProgress },
                    modifier = Modifier.fillMaxWidth(),
                    color = MakecardBrandGreen
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (capturedBitmap != null) {
                            Image(
                                bitmap = capturedBitmap.asImageBitmap(),
                                contentDescription = stringResource(R.string.foto_cupom_2),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(64.dp)
                                )
                                Text(
                                    text = "Nenhuma foto capturada",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }

                if (isSaving) {
                    CircularProgressIndicator(
                        color = MakecardBrandGreen,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FotoCupomScreenPreview() {
    MakecardTheme {
        FotoCupomScreen(
            capturedBitmap = null,
            uploadProgress = 0.4f,
            isSaving = false,
            onTirarFotoClick = {},
            onSalvarClick = {},
            onRetornarHomeClick = {}
        )
    }
}
