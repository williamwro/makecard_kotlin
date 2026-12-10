package br.com.makecard

import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import br.com.makecard.convenio.model.CEP
import br.com.makecard.convenio.model.SimpleCallback
import br.com.makecard.convenio.service.CEPService
import br.com.makecard.ui.components.MakecardPrimaryButton
import br.com.makecard.ui.components.MakecardWaveBackground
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
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.onurkaganaldemir.ktoastlib.KToast
import com.thecode.aestheticdialogs.AestheticDialog
import com.thecode.aestheticdialogs.DialogAnimation
import com.thecode.aestheticdialogs.DialogStyle
import com.thecode.aestheticdialogs.DialogType
import com.thecode.aestheticdialogs.OnDialogClickListener
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.util.regex.Pattern

class Meus_dados : Fragment() {

    var matricula: String = ""
    var matriculaS: String = ""
    var nomeS: String = ""
    var cartaoS: String = ""
    var limiteS: String = ""
    var cartao: String = ""
    var senha: String = ""
    var empregador: String = ""
    var email: String = ""

    private var requestQueue: RequestQueue? = null
    private val geraCpfCnpj = GeraCpfCnpj()
    var mAuth: FirebaseAuth? = null

    private var cepState by mutableStateOf("")
    private var enderecoState by mutableStateOf("")
    private var bairroState by mutableStateOf("")
    private var numeroState by mutableStateOf("")
    private var emailState by mutableStateOf("")
    private var celularState by mutableStateOf("")
    private var isWhatsappState by mutableStateOf(false)
    private var cpfState by mutableStateOf("")
    private var cpfEnabledState by mutableStateOf(true)
    private var estadosListState by mutableStateOf<List<String>>(emptyList())
    private var cidadesListState by mutableStateOf<List<String>>(emptyList())
    private var estadoSelecionadoState by mutableStateOf("MG")
    private var cidadeSelecionadaState by mutableStateOf("")
    private var isBuscandoCepState by mutableStateOf(false)
    private var isSavingState by mutableStateOf(false)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        estadosListState = getEstados("cidades.json")
        if (estadosListState.isNotEmpty() && !estadosListState.contains(estadoSelecionadoState)) {
            estadoSelecionadoState = estadosListState.first()
        }
        val initialIdx = estadosListState.indexOf(estadoSelecionadoState).coerceAtLeast(0)
        cidadesListState = getCidades("cidades.json", initialIdx)

        val intent = requireActivity().intent
        if (intent != null) {
            cartao = intent.getStringExtra("cartao").orEmpty()
            senha = intent.getStringExtra("senha").orEmpty()
            email = intent.getStringExtra("email").orEmpty()
            empregador = intent.getStringExtra("empregador").orEmpty()
            matricula = intent.getStringExtra("matricula").orEmpty()
            matriculaS = matricula
        }

        val act = activity
        if (act is Home2ActivityMenu) {
            if (cartao.isBlank()) cartao = act.cartao.orEmpty()
            if (senha.isBlank()) senha = act.senha.orEmpty()
            if (email.isBlank()) email = act.email.orEmpty()
            if (empregador.isBlank()) empregador = act.empregador.orEmpty()
            if (matricula.isBlank()) {
                matricula = act.matricula.orEmpty()
                matriculaS = matricula
            }
        }

        if (cartao.isBlank() || senha.isBlank()) {
            try {
                val db = RoomDB.getInstance(requireContext())
                val list = db.usuario_localDao().all
                for (u in list) {
                    if (cartao.isBlank()) cartao = u.cartao.orEmpty()
                    if (senha.isBlank()) senha = u.senhaassoc.orEmpty()
                    if (cartao.isNotBlank() && senha.isNotBlank()) break
                }
            } catch (e: Exception) {
                Log.e("Meus_dados", "Erro ao carregar do RoomDB", e)
            }
        }

        mAuth = FirebaseAuth.getInstance()
        if (email.isNotBlank() && !email.equals("null", ignoreCase = true) &&
            senha.isNotBlank() && !senha.equals("null", ignoreCase = true)
        ) {
            entrarPorEmailSenha(email, senha)
            try {
                EmailAuthProvider.getCredential(email, senha)
            } catch (e: Exception) {
                Log.e(TAG, "Erro ao obter credencial", e)
            }
        }

        consultaDados()

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MakecardTheme {
                    MeusDadosScreen(
                        cep = cepState,
                        onCepChange = { cepState = formatCepInput(it) },
                        endereco = enderecoState,
                        onEnderecoChange = { if (it.length <= 50) enderecoState = it },
                        bairro = bairroState,
                        onBairroChange = { if (it.length <= 60) bairroState = it },
                        numero = numeroState,
                        onNumeroChange = { numeroState = it },
                        estados = estadosListState,
                        estadoSelecionado = estadoSelecionadoState,
                        onEstadoSelected = { uf ->
                            estadoSelecionadoState = uf
                            val idx = estadosListState.indexOf(uf).coerceAtLeast(0)
                            cidadesListState = getCidades("cidades.json", idx)
                            if (cidadesListState.isNotEmpty() && !cidadesListState.contains(cidadeSelecionadaState)) {
                                cidadeSelecionadaState = cidadesListState.first()
                            }
                        },
                        cidades = cidadesListState,
                        cidadeSelecionada = cidadeSelecionadaState,
                        onCidadeSelected = { cidadeSelecionadaState = it },
                        email = emailState,
                        onEmailChange = { emailState = it },
                        celular = celularState,
                        onCelularChange = { celularState = formatCelularInput(it) },
                        isWhatsapp = isWhatsappState,
                        onWhatsappChange = { isWhatsappState = it },
                        cpf = cpfState,
                        cpfEnabled = cpfEnabledState,
                        onCpfChange = { newCpf ->
                            val formatted = formatCpfInput(newCpf)
                            val digits = formatted.filter { it.isDigit() }
                            if (digits.length == 11 && !geraCpfCnpj.isCPF(digits)) {
                                cpfState = ""
                                Toast.makeText(context, "CPF INVÁLIDO!", Toast.LENGTH_LONG).show()
                            } else {
                                cpfState = formatted
                            }
                        },
                        isBuscandoCep = isBuscandoCepState,
                        isSaving = isSavingState,
                        onBuscarCepClick = { buscarCep() },
                        onAtualizarClick = {
                            grava()
                            val novoEmail = emailState.trim()
                            if (novoEmail.isNotEmpty()) {
                                val fbUser = FirebaseAuth.getInstance().currentUser
                                fbUser?.verifyBeforeUpdateEmail(novoEmail)
                                    ?.addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            Log.d(TAG, "User email address updated.")
                                        }
                                    }
                                    ?.addOnFailureListener { e ->
                                        Log.e("Erro e-mail verificação", e.message ?: "")
                                    }
                            }
                        }
                    )
                }
            }
        }
    }

    private fun buscarCep() {
        isBuscandoCepState = true
        bairroState = ""
        enderecoState = ""
        val cep = cepState.replace(".", "")
        val pattern = Pattern.compile("^[0-9]{5}-[0-9]{3}$")
        val matcher = pattern.matcher(cep)
        if (matcher.find()) {
            val service = CEPService(context)
            service.getCEP(cep, object : SimpleCallback<CEP> {
                override fun onResponse(response: CEP?) {
                    isBuscandoCepState = false
                    if (response != null && response.logradouro != null) {
                        enderecoState = response.logradouro.orEmpty()
                        bairroState = response.bairro.orEmpty()
                        val uf = response.uf.orEmpty()
                        val loc = response.localidade.orEmpty()
                        if (uf.isNotBlank()) {
                            estadoSelecionadoState = uf
                            val idx = estadosListState.indexOf(uf).coerceAtLeast(0)
                            cidadesListState = getCidades("cidades.json", idx)
                        }
                        if (loc.isNotBlank()) {
                            cidadeSelecionadaState = loc
                        }
                    } else {
                        AestheticDialog.Builder(requireActivity(), DialogStyle.FLAT, DialogType.INFO)
                            .setTitle("Atenção!")
                            .setMessage("Endereço não encontrado, verifique se o CEP está correto!")
                            .setCancelable(false)
                            .setGravity(Gravity.CENTER)
                            .setAnimation(DialogAnimation.SHRINK)
                            .setOnClickListener(object : OnDialogClickListener {
                                override fun onClick(builder: AestheticDialog.Builder) {
                                    builder.dismiss()
                                }
                            })
                            .show()
                    }
                }

                override fun onError(error: String?) {
                    isBuscandoCepState = false
                }
            })
        } else {
            isBuscandoCepState = false
            AestheticDialog.Builder(requireActivity(), DialogStyle.FLAT, DialogType.ERROR)
                .setTitle("Atenção!")
                .setMessage("Favor informar um CEP válido!")
                .setCancelable(false)
                .setGravity(Gravity.CENTER)
                .setAnimation(DialogAnimation.SHRINK)
                .show()
        }
    }

    private fun grava() {
        isSavingState = true
        val urlm = resources.getString(R.string.HOST) + "atualiza_associado_app.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST,
            urlm,
            { response ->
                isSavingState = false
                Log.i("Script", "SUCESS: $response")
                if (response != null && (response.lowercase().contains("nao gravou") ||
                        response.lowercase().contains("erro") ||
                        response.lowercase().contains("error"))
                ) {
                    AestheticDialog.Builder(requireActivity(), DialogStyle.FLAT, DialogType.ERROR)
                        .setTitle("Atenção!")
                        .setMessage("Não foi possível atualizar os dados. Resposta: $response")
                        .setCancelable(false)
                        .setGravity(Gravity.CENTER)
                        .setAnimation(DialogAnimation.SHRINK)
                        .show()
                } else {
                    AestheticDialog.Builder(requireActivity(), DialogStyle.FLAT, DialogType.SUCCESS)
                        .setTitle("Parabéns!")
                        .setMessage("Dados atualizados com sucesso!")
                        .setCancelable(false)
                        .setGravity(Gravity.CENTER)
                        .setAnimation(DialogAnimation.SHRINK)
                        .setOnClickListener(object : OnDialogClickListener {
                            override fun onClick(builder: AestheticDialog.Builder) {
                                builder.dismiss()
                                consultaDados()
                            }
                        })
                        .show()
                }
            },
            { error ->
                isSavingState = false
                Toast.makeText(context, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): Map<String, String> {
                val codigoParam = if (matriculaS.isNotBlank()) matriculaS else matricula
                return hashMapOf(
                    "cartao" to cartao,
                    "senha" to senha,
                    "codigo" to codigoParam,
                    "empregador" to empregador,
                    "email" to emailState,
                    "cel" to celularState.replace(" ", "").replace("-", "").replace("(", "").replace(")", ""),
                    "cep" to cepState.replace(".", "").replace("-", ""),
                    "endereco" to enderecoState,
                    "numero" to numeroState,
                    "bairro" to bairroState,
                    "cidade" to cidadeSelecionadaState,
                    "estado" to estadoSelecionadoState,
                    "uf" to estadoSelecionadoState,
                    "cpf" to cpfState.replace(".", "").replace("-", ""),
                    "celzap" to if (isWhatsappState) "true" else "false"
                )
            }
        }
        requestQueue = Volley.newRequestQueue(requireActivity())
        requestQueue?.add(stringRequest)
    }

    private fun consultaDados() {
        val urlm = resources.getString(R.string.HOST) + "localiza_associado_app_2.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST,
            urlm,
            { response ->
                try {
                    val campos = JSONObject(response)
                    val resultado = campos.getString("situacao")
                    when (resultado) {
                        "1" -> {
                            nomeS = campos.optString("nome", "")
                            val emailResp = campos.optString("email", "")
                            emailState = if (emailResp != "null" && emailResp.isNotBlank()) emailResp else ""
                            matricula = campos.optString("matricula", "")
                            matriculaS = matricula
                            empregador = campos.optString("empregador", "")
                            celularState = formatCelularInput(campos.optString("cel", ""))
                            val cpfResp = campos.optString("cpf", "")
                            cpfState = formatCpfInput(cpfResp)
                            cpfEnabledState = cpfResp.isBlank()
                            cepState = formatCepInput(campos.optString("cep", ""))
                            enderecoState = campos.optString("endereco", "")
                            numeroState = campos.optString("numero", "")
                            bairroState = campos.optString("bairro", "")
                            val cidadeResp = campos.optString("cidade", "")
                            val ufResp = campos.optString("uf", "")
                            cartaoS = campos.optString("cod_cart", "")
                            senha = campos.optString("senha", "")

                            val targetUf = if (ufResp != "null" && ufResp.isNotBlank()) ufResp else "MG"
                            estadoSelecionadoState = targetUf
                            val idx = estadosListState.indexOf(targetUf).coerceAtLeast(0)
                            cidadesListState = getCidades("cidades.json", idx)
                            cidadeSelecionadaState = if (cidadeResp != "null" && cidadeResp.isNotBlank()) {
                                cidadeResp
                            } else {
                                cidadesListState.firstOrNull().orEmpty()
                            }

                            isWhatsappState = campos.optString("celwatzap", "false").equals("true", ignoreCase = true)
                            limiteS = campos.optString("limite", "")
                        }
                        "6" -> KToast.warningToast(requireActivity(), "Senha errada.", Gravity.BOTTOM, KToast.LENGTH_AUTO)
                        "2", "3" -> KToast.warningToast(requireActivity(), "Cartão não encontrado.", Gravity.BOTTOM, KToast.LENGTH_AUTO)
                        "0" -> KToast.errorToast(requireActivity(), "Cartão bloqueado.", Gravity.BOTTOM, KToast.LENGTH_AUTO)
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
                    else -> null
                }
                if (!message.isNullOrBlank()) {
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                }
            }
        ) {
            override fun getParams(): Map<String, String> = hashMapOf(
                "cartao" to cartao,
                "senha" to senha
            )
        }
        requestQueue = Volley.newRequestQueue(requireContext())
        requestQueue?.add(stringRequest)
    }

    private fun getCidades(nomeArquivo: String, estadoIndex: Int): List<String> {
        val list = mutableListOf<String>()
        try {
            resources.assets.open(nomeArquivo).use { stream ->
                val data = ByteArray(stream.available())
                stream.read(data)
                val json = String(data, StandardCharsets.UTF_8)
                val estados = JSONObject(json).getJSONArray("estados")
                val jb1 = estados.getJSONObject(estadoIndex.coerceIn(0, (estados.length() - 1).coerceAtLeast(0)))
                val jsonArray = jb1.getJSONArray("cidades")
                for (s in 0 until jsonArray.length()) {
                    list.add(jsonArray.getString(s))
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
        } catch (je: JSONException) {
            je.printStackTrace()
        }
        return list
    }

    private fun getEstados(nomeArquivo: String): List<String> {
        val list = mutableListOf<String>()
        try {
            resources.assets.open(nomeArquivo).use { stream ->
                val data = ByteArray(stream.available())
                stream.read(data)
                val json = String(data, StandardCharsets.UTF_8)
                val estados = JSONObject(json).getJSONArray("estados")
                for (i in 0 until estados.length()) {
                    list.add(estados.getJSONObject(i).getString("sigla"))
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
        } catch (je: JSONException) {
            je.printStackTrace()
        }
        return list
    }

    private fun entrarPorEmailSenha(email: String, password: String) {
        try {
            mAuth?.signInWithEmailAndPassword(email, password)
                ?.addOnCompleteListener(requireActivity()) { task ->
                    if (task.isSuccessful) {
                        updateUI(mAuth?.currentUser)
                    } else {
                        updateUI(null)
                    }
                }
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao autenticar com e-mail/senha", e)
        }
    }

    private fun updateUI(user: FirebaseUser?) {
        if (user == null) {
            mAuth?.signInAnonymously()?.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    updateUI(mAuth?.currentUser)
                }
            }
        }
    }

    companion object {
        private val TAG = MainActivity::class.java.simpleName
        private const val ARG_PARAM1 = "param1"
        private const val ARG_PARAM2 = "param2"

        @JvmStatic
        fun newInstance(param1: String, param2: String): Meus_dados {
            return Meus_dados().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
        }
    }
}

private fun formatCepInput(raw: String): String {
    val d = raw.filter { it.isDigit() }.take(8)
    return buildString {
        d.forEachIndexed { index, c ->
            if (index == 2) append('.')
            if (index == 5) append('-')
            append(c)
        }
    }
}

private fun formatCelularInput(raw: String): String {
    val d = raw.filter { it.isDigit() }.take(11)
    return buildString {
        d.forEachIndexed { index, c ->
            when (index) {
                0 -> append('(')
                2 -> append(')')
                3 -> append(' ')
                7 -> append('-')
            }
            append(c)
        }
    }
}

private fun formatCpfInput(raw: String): String {
    val d = raw.filter { it.isDigit() }.take(11)
    return buildString {
        d.forEachIndexed { index, c ->
            if (index == 3 || index == 6) append('.')
            if (index == 9) append('-')
            append(c)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeusDadosScreen(
    cep: String,
    onCepChange: (String) -> Unit,
    endereco: String,
    onEnderecoChange: (String) -> Unit,
    bairro: String,
    onBairroChange: (String) -> Unit,
    numero: String,
    onNumeroChange: (String) -> Unit,
    estados: List<String>,
    estadoSelecionado: String,
    onEstadoSelected: (String) -> Unit,
    cidades: List<String>,
    cidadeSelecionada: String,
    onCidadeSelected: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    celular: String,
    onCelularChange: (String) -> Unit,
    isWhatsapp: Boolean,
    onWhatsappChange: (Boolean) -> Unit,
    cpf: String,
    cpfEnabled: Boolean,
    onCpfChange: (String) -> Unit,
    isBuscandoCep: Boolean,
    isSaving: Boolean,
    onBuscarCepClick: () -> Unit,
    onAtualizarClick: () -> Unit
) {
    var estadoExpanded by remember { mutableStateOf(false) }
    var cidadeExpanded by remember { mutableStateOf(false) }

    MakecardWaveBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = cep,
                    onValueChange = onCepChange,
                    label = { Text(stringResource(R.string.cep)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = onBuscarCepClick,
                    enabled = !isBuscandoCep,
                    modifier = Modifier.height(52.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MakecardBrandGreen,
                        contentColor = Color.White
                    )
                ) {
                    if (isBuscandoCep) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(text = stringResource(R.string.consulta_cep), fontSize = 13.sp)
                    }
                }
            }

            OutlinedTextField(
                value = endereco,
                onValueChange = onEnderecoChange,
                label = { Text(stringResource(R.string.endere_o__)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = bairro,
                onValueChange = onBairroChange,
                label = { Text(stringResource(R.string.bairro__)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = numero,
                onValueChange = onNumeroChange,
                label = { Text("Número") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = estadoExpanded,
                    onExpandedChange = { estadoExpanded = !estadoExpanded },
                    modifier = Modifier.width(120.dp)
                ) {
                    OutlinedTextField(
                        value = estadoSelecionado,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("UF") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = estadoExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = estadoExpanded,
                        onDismissRequest = { estadoExpanded = false }
                    ) {
                        estados.forEach { uf ->
                            DropdownMenuItem(
                                text = { Text(uf) },
                                onClick = {
                                    onEstadoSelected(uf)
                                    estadoExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = cidadeExpanded,
                    onExpandedChange = { cidadeExpanded = !cidadeExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = cidadeSelecionada,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Cidade") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cidadeExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = cidadeExpanded,
                        onDismissRequest = { cidadeExpanded = false }
                    ) {
                        cidades.forEach { cidade ->
                            DropdownMenuItem(
                                text = { Text(cidade) },
                                onClick = {
                                    onCidadeSelected(cidade)
                                    cidadeExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text(stringResource(R.string.e_mail)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = celular,
                    onValueChange = onCelularChange,
                    label = { Text(stringResource(R.string.celular_)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "WhatsApp",
                        fontSize = 12.sp,
                        color = MakecardDarkGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    Switch(
                        checked = isWhatsapp,
                        onCheckedChange = onWhatsappChange
                    )
                }
            }

            OutlinedTextField(
                value = cpf,
                onValueChange = onCpfChange,
                enabled = cpfEnabled,
                label = { Text("CPF") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            MakecardPrimaryButton(
                text = "Atualizar dados",
                onClick = onAtualizarClick,
                isLoading = isSaving
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MeusDadosScreenPreview() {
    MakecardTheme {
        MeusDadosScreen(
            cep = "37.002-000",
            onCepChange = {},
            endereco = "Av. Rio Branco",
            onEnderecoChange = {},
            bairro = "Centro",
            onBairroChange = {},
            numero = "417",
            onNumeroChange = {},
            estados = listOf("MG", "SP", "RJ"),
            estadoSelecionado = "MG",
            onEstadoSelected = {},
            cidades = listOf("Varginha", "Três Corações"),
            cidadeSelecionada = "Varginha",
            onCidadeSelected = {},
            email = "usuario@makecard.com.br",
            onEmailChange = {},
            celular = "(35)9 9999-0000",
            onCelularChange = {},
            isWhatsapp = true,
            onWhatsappChange = {},
            cpf = "123.456.789-00",
            cpfEnabled = false,
            onCpfChange = {},
            isBuscandoCep = false,
            isSaving = false,
            onBuscarCepClick = {},
            onAtualizarClick = {}
        )
    }
}
