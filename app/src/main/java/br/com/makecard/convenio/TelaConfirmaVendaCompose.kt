package br.com.makecard.convenio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.makecard.ui.components.MakecardPrimaryButton
import br.com.makecard.ui.components.MakecardTopBar
import br.com.makecard.ui.components.MakecardWaveBackground
import br.com.makecard.ui.theme.MakecardBrandGreen
import br.com.makecard.ui.theme.MakecardDarkGreen
import br.com.makecard.ui.theme.MakecardTheme

@Composable
fun TelaConfirmaVendaScreen(
    associado: String,
    razaoSocial: String,
    cnpjCpf: String,
    enderecoCompleto: String,
    registroLancamento: String,
    data: String,
    hora: String,
    parcelas: String,
    mesDesconto: String,
    valorParcela: String,
    valorTotal: String,
    onConcluirClick: () -> Unit,
    onCompartilharClick: () -> Unit
) {
    Scaffold(
        topBar = {
            MakecardTopBar(
                title = "Venda Confirmada",
                actions = {
                    IconButton(onClick = onCompartilharClick) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Compartilhar",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        MakecardWaveBackground(
            modifier = Modifier.padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Sucesso",
                    tint = MakecardBrandGreen,
                    modifier = Modifier.size(72.dp)
                )

                Text(
                    text = "Venda realizada com sucesso!",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MakecardDarkGreen,
                    textAlign = TextAlign.Center
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ReceiptRow(label = "Associado:", value = associado, highlight = true)
                        HorizontalDivider()
                        ReceiptRow(label = "Estabelecimento:", value = razaoSocial)
                        if (cnpjCpf.isNotBlank()) {
                            ReceiptRow(label = "CNPJ/CPF:", value = cnpjCpf)
                        }
                        if (enderecoCompleto.isNotBlank()) {
                            ReceiptRow(label = "Endereço:", value = enderecoCompleto)
                        }
                        HorizontalDivider()
                        ReceiptRow(label = "Registro:", value = registroLancamento)
                        ReceiptRow(label = "Data / Hora:", value = "$data $hora")
                        ReceiptRow(label = "Parcelas:", value = "$parcelas x")
                        if (mesDesconto.isNotBlank()) {
                            ReceiptRow(label = "Mês Desconto:", value = mesDesconto)
                        }
                        if (valorParcela.isNotBlank()) {
                            ReceiptRow(label = "Valor Parcela:", value = valorParcela)
                        }
                        HorizontalDivider()
                        ReceiptRow(label = "Valor Total:", value = valorTotal, highlight = true)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                MakecardPrimaryButton(
                    text = "CONCLUIR",
                    onClick = onConcluirClick
                )
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = if (highlight) 17.sp else 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (highlight) MakecardDarkGreen else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TelaConfirmaVendaScreenPreview() {
    MakecardTheme {
        TelaConfirmaVendaScreen(
            associado = "JOÃO DA SILVA",
            razaoSocial = "FARMÁCIA CENTRAL LTDA",
            cnpjCpf = "CNPJ: 12.345.678/0001-90",
            enderecoCompleto = "Av. Rio Branco, 100 - Centro",
            registroLancamento = "987654",
            data = "09/12/2026",
            hora = "15:30",
            parcelas = "2",
            mesDesconto = "DEZ",
            valorParcela = "R$ 75,00",
            valorTotal = "R$ 150,00",
            onConcluirClick = {},
            onCompartilharClick = {}
        )
    }
}
