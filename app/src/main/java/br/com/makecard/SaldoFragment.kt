package br.com.makecard

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.android.volley.AuthFailureError
import com.android.volley.NetworkError
import com.android.volley.ParseError
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.ServerError
import com.android.volley.TimeoutError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.thecode.aestheticdialogs.AestheticDialog
import com.thecode.aestheticdialogs.DialogAnimation
import com.thecode.aestheticdialogs.DialogStyle
import com.thecode.aestheticdialogs.DialogType
import org.json.JSONArray
import org.json.JSONException
import java.text.NumberFormat
import java.util.HashMap
import java.util.Locale

class SaldoFragment : Fragment() {

    private var mParam1: String? = null
    private var mParam2: String? = null

    var mesCorrente: String? = ""
    var nomeAssociadoString: String? = null
    var numCartao: String? = null
    var limite: String? = null
    var limitex: Double = 0.0
    var saldo: Double = 0.0
    var total: Double = 0.0
    var valorExibir: String = "R$ 0,00"
    var totalGastos: String = "R$ 0,00"

    var requestQueue: RequestQueue? = null
    var requestQueue2: RequestQueue? = null

    var email: String? = null
    var cel: String? = null
    var cpf: String? = null
    var matricula: String? = null
    var empregador: String? = null
    var cep: String? = null
    var endereco: String? = null
    var numero: String? = null
    var bairro: String? = null
    var cidade: String? = null
    var estado: String? = null
    var celzap: String? = null
    var senha: String? = null
    var cartao: String? = null
    var codSituacao2: String? = null
    var gps: String? = null

    var latitude: Double? = null
    var longitude: Double? = null
    var client: FusedLocationProviderClient? = null

    // Compose State
    private var nomeAssociadoState by mutableStateOf("Usuário")
    private var numCartaoState by mutableStateOf("")
    private var saldoFormatadoState by mutableStateOf("R$ 0,00")
    private var gastosFormatadoState by mutableStateOf("R$ 0,00")
    private var timestampState by mutableStateOf("Atualizado recentemente")
    private var isLoadingState by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            mParam1 = it.getString(ARG_PARAM1)
            mParam2 = it.getString(ARG_PARAM2)
        }

        carregarDadosIntent()
    }

    private fun carregarDadosIntent() {
        val activityMenu = activity as? Home2ActivityMenu
        if (activityMenu != null) {
            matricula = activityMenu.matricula
            empregador = activityMenu.empregador
            limite = activityMenu.limite
            nomeAssociadoString = activityMenu.nome_associado_string
            cartao = activityMenu.cartao
            mesCorrente = activityMenu.Mes_Corrente
            email = activityMenu.email
            cpf = activityMenu.cpf
            senha = activityMenu.senha
        }

        val intent = activity?.intent
        if (intent != null) {
            if (matricula.isNullOrEmpty()) matricula = intent.getStringExtra("matricula")
            if (nomeAssociadoString.isNullOrEmpty()) nomeAssociadoString = intent.getStringExtra("nome")
            if (cep.isNullOrEmpty()) cep = intent.getStringExtra("cep")
            if (endereco.isNullOrEmpty()) endereco = intent.getStringExtra("endereco")
            if (numero.isNullOrEmpty()) numero = intent.getStringExtra("numero")
            if (bairro.isNullOrEmpty()) bairro = intent.getStringExtra("bairro")
            if (cidade.isNullOrEmpty()) cidade = intent.getStringExtra("cidade")
            if (estado.isNullOrEmpty()) estado = intent.getStringExtra("estado")
            if (celzap.isNullOrEmpty()) celzap = intent.getStringExtra("celzap")
            if (email.isNullOrEmpty()) email = intent.getStringExtra("email")
            if (cpf.isNullOrEmpty()) cpf = intent.getStringExtra("cpf")
            if (cel.isNullOrEmpty()) cel = intent.getStringExtra("cel")
            if (empregador.isNullOrEmpty()) empregador = intent.getStringExtra("empregador")
            if (senha.isNullOrEmpty()) senha = intent.getStringExtra("senha")
            if (cartao.isNullOrEmpty()) cartao = intent.getStringExtra("cartao")
            if (codSituacao2.isNullOrEmpty()) codSituacao2 = intent.getStringExtra("cod_situacao2")
            if (mesCorrente.isNullOrEmpty()) mesCorrente = intent.getStringExtra("Mes_Corrente")
            if (gps.isNullOrEmpty()) gps = intent.getStringExtra("gps")
            if (limite.isNullOrEmpty()) limite = intent.getStringExtra("limite")
        }

        if (!nomeAssociadoString.isNullOrBlank()) {
            nomeAssociadoState = nomeAssociadoString!!
        }
        if (!cartao.isNullOrBlank()) {
            numCartaoState = formatCardNumber(cartao)
        }

        if (email != null && email == "") {
            AestheticDialog.Builder(requireActivity(), DialogStyle.FLAT, DialogType.ERROR)
                .setTitle("Atenção!")
                .setMessage("O seu E-mail não está cadastrado, favor atualizar seus dados no meu -> Meus Dados, deste App!")
                .setCancelable(false)
                .setGravity(Gravity.CENTER)
                .setAnimation(DialogAnimation.SHRINK)
                .show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val v = inflater.inflate(R.layout.fragment_saldo, container, false)
        val composeView = v.findViewById<ComposeView>(R.id.compose_view)

        carregarDadosIntent()

        composeView?.setContent {
            TelaSaldoScreen(
                nomeAssociado = nomeAssociadoState,
                numCartao = numCartaoState,
                saldoFormatado = saldoFormatadoState,
                gastosFormatado = gastosFormatadoState,
                timestamp = timestampState,
                isLoading = isLoadingState,
                onAtualizarClick = {
                    capturaMesCorrente()
                }
            )
        }

        capturaMesCorrente()

        if ("true" == gps) {
            client = LocationServices.getFusedLocationProviderClient(requireContext())
            fethLocation()
        }
        return v
    }

    fun capturaMesCorrente() {
        if (!isAdded || activity == null) return
        carregarDadosIntent()

        isLoadingState = true

        val urlm = getString(R.string.HOST) + "meses_corrente_app.php"
        val stringRequest = StringRequest(
            Request.Method.POST, urlm,
            { response ->
                if (isAdded && context != null) {
                    try {
                        val arr = JSONArray(response)
                        for (i in 0 until arr.length()) {
                            mesCorrente = arr.getJSONObject(i).getString("abreviacao")
                            requestQueue2 = Volley.newRequestQueue(context)
                            val url = getString(R.string.HOST) + "conta_app.php"
                            val stringRequest2 = object : StringRequest(
                                Method.POST, url,
                                { resposta -> calculaTotal(resposta) },
                                { volleyError ->
                                    isLoadingState = false
                                    if (isAdded && context != null) {
                                        val message = when (volleyError) {
                                            is NetworkError, is AuthFailureError, is TimeoutError ->
                                                "O sinal do celular pode estar fraco ou não está conectado a Internet, tente novamente"
                                            is ServerError -> "Servidor indisponivel. tente dentro de alguns minutos"
                                            is ParseError -> "Erro gerado! por favor, tente mais tarde"
                                            else -> "Erro ao carregar dados"
                                        }
                                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                    }
                                }
                            ) {
                                override fun getParams(): Map<String, String> {
                                    val params = HashMap<String, String>()
                                    params["matricula"] = matricula ?: ""
                                    params["empregador"] = empregador ?: ""
                                    params["mes"] = mesCorrente ?: ""
                                    return params
                                }
                            }
                            requestQueue2?.add(stringRequest2)
                        }
                    } catch (e: JSONException) {
                        e.printStackTrace()
                        isLoadingState = false
                    }
                }
            },
            { error ->
                isLoadingState = false
                if (isAdded && context != null) {
                    Toast.makeText(context, error.message, Toast.LENGTH_LONG).show()
                }
            }
        )
        requestQueue = Volley.newRequestQueue(context)
        requestQueue?.add(stringRequest)
    }

    fun calculaTotal(resposta: String) {
        if (!isAdded || activity == null) return
        try {
            total = 0.0
            val jsonarrayconta = JSONArray(resposta)
            for (i in 0 until jsonarrayconta.length()) {
                val totalx = jsonarrayconta.getJSONObject(i).getString("valor")
                total += totalx.replace(",", ".").toDoubleOrNull() ?: 0.0
            }
            val currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
            val valorGastos = currency.format(total)
            totalGastos = valorGastos
            gastosFormatadoState = valorGastos

            limitex = limite?.replace(",", ".")?.toDoubleOrNull() ?: 0.0
            saldo = limitex - total
            valorExibir = currency.format(saldo)
            saldoFormatadoState = valorExibir

            if (!nomeAssociadoString.isNullOrBlank()) {
                nomeAssociadoState = nomeAssociadoString!!
            }
            if (!cartao.isNullOrBlank()) {
                numCartaoState = formatCardNumber(cartao)
            }

            isLoadingState = false

        } catch (e: Exception) {
            e.printStackTrace()
            isLoadingState = false
        }
    }

    private fun fethLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(requireActivity(), Manifest.permission.ACCESS_FINE_LOCATION)) {
                AlertDialog.Builder(requireContext())
                    .setTitle("Requer permissão de localização")
                    .setMessage("Voce permite acesso de localização futura")
                    .setPositiveButton("OK") { _, _ ->
                        ActivityCompat.requestPermissions(
                            requireActivity(),
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                            MY_PERMISSIONS_REQUEST_READ_CONTACTS
                        )
                    }
                    .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
                    .create()
                    .show()
            } else {
                ActivityCompat.requestPermissions(
                    requireActivity(),
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                    MY_PERMISSIONS_REQUEST_READ_CONTACTS
                )
            }
        } else {
            client?.lastLocation?.addOnSuccessListener(requireActivity()) { location ->
                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude
                    atualizaGps()
                }
            }
        }
    }

    fun atualizaGps() {
        val urlm = getString(R.string.HOST) + "atualiza_gps_assoc.php"
        val stringRequest = object : StringRequest(
            Method.POST, urlm,
            { response -> },
            { error ->
                context?.let {
                    Toast.makeText(it, "Error: " + error.message, Toast.LENGTH_LONG).show()
                }
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["matricula"] = matricula ?: ""
                params["latitude"] = latitude?.toString() ?: "0.0"
                params["longitude"] = longitude?.toString() ?: "0.0"
                return params
            }
        }
        requestQueue = Volley.newRequestQueue(requireContext())
        requestQueue?.add(stringRequest)
    }

    private fun formatCardNumber(number: String?): String {
        if (number.isNullOrEmpty()) return ""
        val cleanNumber = number.replace(" ", "")
        val formatted = StringBuilder()
        val len = cleanNumber.length
        for (i in 0 until len) {
            if (i > 0 && i % 4 == 0) {
                formatted.append(" ")
            }
            formatted.append(cleanNumber[i])
        }
        return formatted.toString()
    }

    companion object {
        private const val ARG_PARAM1 = "param1"
        private const val ARG_PARAM2 = "param2"
        private const val MY_PERMISSIONS_REQUEST_READ_CONTACTS = 1

        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            SaldoFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}
