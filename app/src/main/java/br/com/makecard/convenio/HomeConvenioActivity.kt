package br.com.makecard.convenio

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import br.com.makecard.MainActivityConfirma_venda
import br.com.makecard.R
import br.com.makecard.ui.theme.MakecardTheme
import com.android.volley.AuthFailureError
import com.android.volley.NetworkError
import com.android.volley.ParseError
import com.android.volley.RequestQueue
import com.android.volley.ServerError
import com.android.volley.TimeoutError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.thecode.aestheticdialogs.AestheticDialog
import com.thecode.aestheticdialogs.DialogAnimation
import com.thecode.aestheticdialogs.DialogStyle
import com.thecode.aestheticdialogs.DialogType
import org.json.JSONException
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

class HomeConvenioActivity : Fragment() {

    var codConvenio: String = ""
    var razaoSocial: String = ""
    var nomeFantasia: String = ""
    var endereco: String = ""
    var numero: String = ""
    var bairro: String = ""
    var cidade: String = ""
    var estado: String = ""
    var cnpj: String = ""
    var cpf: String = ""
    var parcelasMax: Int = 1
    var pedeSenha: String = ""

    private var requestQueue: RequestQueue? = null

    // State for Compose
    private var cartaoState by mutableStateOf("")
    private var nomeAssociadoState by mutableStateOf("")
    private var saldoFormatadoState by mutableStateOf("R$ 0,00")
    private var saldoDoubleState by mutableStateOf(0.0)
    private var isAssociadoEncontradoState by mutableStateOf(false)
    private var valorTotalState by mutableStateOf("")
    private var maxParcelasState by mutableIntStateOf(1)
    private var parcelaSelecionadaState by mutableIntStateOf(1)
    private var valorParcelaState by mutableStateOf("R$ 0,00")
    private var senhaState by mutableStateOf("")
    private var isLoadingState by mutableStateOf(false)

    private var matriculaAssociado: String = ""
    private var empregadorAssociado: String = ""

    private val scanQrCodeLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val qrText = result.data?.getStringExtra("SCAN_RESULT").orEmpty()
            if (qrText.isNotBlank()) {
                cartaoState = qrText
                consultaAssociado(qrText)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        carregarExtras()

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MakecardTheme {
                    TelaHomeConvenioScreen(
                        razaoSocial = razaoSocial,
                        nomeFantasia = nomeFantasia,
                        cnpjCpf = if (cnpj.isNotBlank()) "CNPJ: $cnpj" else if (cpf.isNotBlank()) "CPF: $cpf" else "",
                        enderecoCompleto = listOfNotNull(endereco.takeIf { it.isNotBlank() }, numero.takeIf { it.isNotBlank() }).joinToString(", "),
                        cartaoInput = cartaoState,
                        onCartaoChange = { newCartao ->
                            cartaoState = newCartao
                            if (newCartao.length == 10) {
                                consultaAssociado(newCartao)
                            } else if (newCartao.length < 10 && isAssociadoEncontradoState) {
                                isAssociadoEncontradoState = false
                                nomeAssociadoState = ""
                                saldoFormatadoState = "R$ 0,00"
                            }
                        },
                        nomeAssociado = nomeAssociadoState,
                        saldoFormatado = saldoFormatadoState,
                        isAssociadoEncontrado = isAssociadoEncontradoState,
                        valorTotalInput = valorTotalState,
                        onValorTotalChange = { newValor ->
                            valorTotalState = newValor
                            recalcularParcela(newValor, parcelaSelecionadaState)
                        },
                        maxParcelas = maxParcelasState,
                        parcelaSelecionada = parcelaSelecionadaState,
                        onParcelaSelected = { p ->
                            parcelaSelecionadaState = p
                            recalcularParcela(valorTotalState, p)
                        },
                        valorParcelaCalculado = valorParcelaState,
                        senhaInput = senhaState,
                        onSenhaChange = { senhaState = it },
                        isLoading = isLoadingState,
                        onBuscarAssociadoClick = {
                            if (cartaoState.isNotBlank()) {
                                consultaAssociado(cartaoState)
                            } else {
                                Toast.makeText(requireContext(), "Informe o número do cartão", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onScanQrCodeClick = {
                            try {
                                val intent = Intent(requireContext(), Scanner::class.java)
                                scanQrCodeLauncher.launch(intent)
                            } catch (e: Exception) {
                                Log.e(TAG, "Erro ao abrir Scanner", e)
                            }
                        },
                        onConfirmarVendaClick = {
                            confirmarVenda()
                        }
                    )
                }
            }
        }
    }

    private fun carregarExtras() {
        val intent = activity?.intent ?: return
        codConvenio = intent.getStringExtra("cod_convenio").orEmpty()
        razaoSocial = intent.getStringExtra("razaosocial").orEmpty()
        nomeFantasia = intent.getStringExtra("nome_fantasia").orEmpty()
        endereco = intent.getStringExtra("endereco").orEmpty()
        numero = intent.getStringExtra("numero").orEmpty()
        bairro = intent.getStringExtra("bairro").orEmpty()
        cidade = intent.getStringExtra("cidade").orEmpty()
        estado = intent.getStringExtra("estado").orEmpty()
        cnpj = intent.getStringExtra("cnpj").orEmpty()
        cpf = intent.getStringExtra("cpf").orEmpty()
        pedeSenha = intent.getStringExtra("pede_senha").orEmpty()
        val pStr = intent.getStringExtra("parcelas").orEmpty()
        parcelasMax = pStr.toIntOrNull() ?: 1
        maxParcelasState = parcelasMax
    }

    private fun recalcularParcela(valorStr: String, parcelas: Int) {
        val valDouble = valorStr.replace(",", ".").toDoubleOrNull() ?: 0.0
        val pSafe = maxOf(1, parcelas)
        val valParc = valDouble / pSafe
        val currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
        valorParcelaState = currency.format(valParc)
    }

    private fun consultaAssociado(numCartao: String) {
        if (!isAdded || context == null) return
        isLoadingState = true

        val urlm = getString(R.string.HOST) + "convenio_localiza_associado_app.php"
        requestQueue = Volley.newRequestQueue(requireContext().applicationContext)

        val stringRequest = object : StringRequest(
            Method.POST, urlm,
            { response ->
                isLoadingState = false
                if (isAdded) {
                    try {
                        val json = JSONObject(response)
                        val situacao = json.optString("situacao", "")

                        if (situacao == "1") {
                            nomeAssociadoState = json.optString("nome", "")
                            matriculaAssociado = json.optString("matricula", "")
                            empregadorAssociado = json.optString("empregador", "")

                            val limiteD = json.optString("limite", "0").replace(",", ".").toDoubleOrNull() ?: 0.0
                            val gastosD = json.optString("total_gastos", "0").replace(",", ".").toDoubleOrNull() ?: 0.0
                            saldoDoubleState = limiteD - gastosD

                            val currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
                            saldoFormatadoState = currency.format(saldoDoubleState)
                            isAssociadoEncontradoState = true

                            val parcMaxRes = json.optString("parcelas", "$parcelasMax").toIntOrNull() ?: parcelasMax
                            maxParcelasState = maxOf(1, parcMaxRes)

                        } else {
                            isAssociadoEncontradoState = false
                            val msg = when (situacao) {
                                "0" -> "Cartão bloqueado!"
                                "2", "3" -> "Cartão não encontrado!"
                                else -> "Não foi possível localizar o associado"
                            }
                            AestheticDialog.Builder(requireActivity(), DialogStyle.FLAT, DialogType.ERROR)
                                .setTitle("Atenção!")
                                .setMessage(msg)
                                .setCancelable(false)
                                .setGravity(Gravity.CENTER)
                                .setAnimation(DialogAnimation.SHRINK)
                                .show()
                        }
                    } catch (e: JSONException) {
                        Log.e(TAG, "Erro JSON consulta associado", e)
                        isAssociadoEncontradoState = false
                    }
                }
            },
            { error ->
                isLoadingState = false
                if (isAdded && context != null) {
                    val msg = when (error) {
                        is NetworkError, is AuthFailureError, is TimeoutError -> "Não está conectado a Internet"
                        is ServerError -> "Servidor indisponivel"
                        is ParseError -> "Erro ao processar dados"
                        else -> "Erro na consulta"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["cartao"] = numCartao
                params["cod_convenio"] = codConvenio
                return params
            }
        }
        requestQueue?.add(stringRequest)
    }

    private fun confirmarVenda() {
        val totalDouble = valorTotalState.replace(",", ".").toDoubleOrNull() ?: 0.0
        if (totalDouble <= 0.0) {
            Toast.makeText(context, "Informe um valor de venda válido!", Toast.LENGTH_SHORT).show()
            return
        }
        if (totalDouble > saldoDoubleState) {
            AestheticDialog.Builder(requireActivity(), DialogStyle.FLAT, DialogType.ERROR)
                .setTitle("Atenção!")
                .setMessage("Valor da venda é superior ao saldo disponível do associado!")
                .setCancelable(false)
                .setGravity(Gravity.CENTER)
                .setAnimation(DialogAnimation.SHRINK)
                .show()
            return
        }
        if (pedeSenha.equals("Sim", ignoreCase = true) && senhaState.isBlank()) {
            Toast.makeText(context, "Informe a senha do associado!", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(requireContext(), MainActivityConfirma_venda::class.java).apply {
            putExtra("cartao", cartaoState)
            putExtra("valor", valorTotalState)
            putExtra("parcela", parcelaSelecionadaState.toString())
            putExtra("senha", senhaState)
            putExtra("matricula", matriculaAssociado)
            putExtra("empregador", empregadorAssociado)
            putExtra("cod_convenio", codConvenio)
            putExtra("nome_associado", nomeAssociadoState)
        }
        startActivity(intent)
    }

    companion object {
        private const val TAG = "HomeConvenioActivity"
    }
}
