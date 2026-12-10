package br.com.makecard

import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import br.com.makecard.convenio.TelaConfirmaVendaScreen
import br.com.makecard.ui.theme.MakecardTheme
import java.text.NumberFormat
import java.util.Locale

class MainActivityConfirma_venda : AppCompatActivity() {

    private var associado: String = ""
    private var razaoSocial: String = ""
    private var cnpjCpf: String = ""
    private var endereco: String = ""
    private var registroLancamento: String = ""
    private var data: String = ""
    private var hora: String = ""
    private var parcelas: String = "1"
    private var mesDesconto: String = ""
    private var valorParcelaFormatado: String = ""
    private var valorTotalFormatado: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            val toneG = ToneGenerator(AudioManager.STREAM_ALARM, 200)
            toneG.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 1200)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        carregarExtras()

        setContent {
            MakecardTheme {
                TelaConfirmaVendaScreen(
                    associado = associado,
                    razaoSocial = razaoSocial,
                    cnpjCpf = cnpjCpf,
                    enderecoCompleto = endereco,
                    registroLancamento = registroLancamento,
                    data = data,
                    hora = hora,
                    parcelas = parcelas,
                    mesDesconto = mesDesconto,
                    valorParcela = valorParcelaFormatado,
                    valorTotal = valorTotalFormatado,
                    onConcluirClick = {
                        finish()
                    },
                    onCompartilharClick = {
                        compartilharComprovante()
                    }
                )
            }
        }
    }

    private fun carregarExtras() {
        val i = intent ?: return
        associado = i.getStringExtra("nome").orEmpty()
        razaoSocial = i.getStringExtra("razaosocial").orEmpty()
        val cnpj = i.getStringExtra("cnpj").orEmpty()
        val cpf = i.getStringExtra("cpf").orEmpty()
        cnpjCpf = if (cnpj.isNotBlank()) "CNPJ: $cnpj" else if (cpf.isNotBlank()) "CPF: $cpf" else ""
        endereco = listOfNotNull(
            i.getStringExtra("endereco")?.takeIf { it.isNotBlank() },
            i.getStringExtra("bairro")?.takeIf { it.isNotBlank() },
            i.getStringExtra("cidade")?.takeIf { it.isNotBlank() }
        ).joinToString(" - ")

        registroLancamento = i.getStringExtra("lancamento").orEmpty()
        data = i.getStringExtra("datacad").orEmpty()
        if (data.length >= 10 && data.contains("-")) {
            val parts = data.split("-")
            if (parts.size == 3) {
                data = "${parts[2]}/${parts[1]}/${parts[0]}"
            }
        }
        hora = i.getStringExtra("hora").orEmpty()
        parcelas = i.getStringExtra("nparcelas").orEmpty().ifBlank { "1" }
        mesDesconto = i.getStringExtra("mes").orEmpty().ifBlank { i.getStringExtra("primeiro_mes").orEmpty() }

        val valPedidoStr = i.getStringExtra("valor_pedido").orEmpty().replace(",", ".")
        val valDouble = valPedidoStr.toDoubleOrNull() ?: 0.0
        val pSafe = parcelas.toIntOrNull()?.coerceAtLeast(1) ?: 1

        val currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
        valorTotalFormatado = currency.format(valDouble)
        valorParcelaFormatado = currency.format(valDouble / pSafe)
    }

    private fun compartilharComprovante() {
        val texto = """
            *COMPROVANTE DE VENDA - MAKECARD*
            Associado: $associado
            Estabelecimento: $razaoSocial
            $cnpjCpf
            Registro: $registroLancamento
            Data: $data $hora
            Parcelas: $parcelas x ($valorParcelaFormatado)
            Valor Total: $valorTotalFormatado
        """.trimIndent()

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, texto)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Compartilhar comprovante")
        startActivity(shareIntent)
    }
}
