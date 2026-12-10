package br.com.makecard.convenio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.makecard.ui.components.MakecardPrimaryButton
import br.com.makecard.ui.components.MakecardWaveBackground
import br.com.makecard.ui.theme.MakecardBrandGreen
import br.com.makecard.ui.theme.MakecardDarkGreen
import br.com.makecard.ui.theme.MakecardSoftGreen
import br.com.makecard.ui.theme.MakecardTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaHomeConvenioScreen(
    razaoSocial: String = "",
    nomeFantasia: String = "",
    cnpjCpf: String = "",
    enderecoCompleto: String = "",
    cartaoInput: String = "",
    onCartaoChange: (String) -> Unit = {},
    nomeAssociado: String = "",
    saldoFormatado: String = "",
    isAssociadoEncontrado: Boolean = false,
    valorTotalInput: String = "",
    onValorTotalChange: (String) -> Unit = {},
    maxParcelas: Int = 1,
    parcelaSelecionada: Int = 1,
    onParcelaSelected: (Int) -> Unit = {},
    valorParcelaCalculado: String = "R$ 0,00",
    senhaInput: String = "",
    onSenhaChange: (String) -> Unit = {},
    isLoading: Boolean = false,
    onBuscarAssociadoClick: () -> Unit = {},
    onScanQrCodeClick: () -> Unit = {},
    onConfirmarVendaClick: () -> Unit = {}
) {
    var dropdownExpanded by remember { mutableStateOf(false) }

    MakecardWaveBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card Estabelecimento
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MakecardSoftGreen,
                        modifier = Modifier.size(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            tint = MakecardDarkGreen,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = razaoSocial.ifBlank { nomeFantasia.ifBlank { "Estabelecimento Conveniado" } },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MakecardDarkGreen
                        )
                        if (cnpjCpf.isNotBlank()) {
                            Text(
                                text = cnpjCpf,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (enderecoCompleto.isNotBlank()) {
                            Text(
                                text = enderecoCompleto,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Card Leitura do Cartão
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Identificação do Associado",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MakecardDarkGreen
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = cartaoInput,
                            onValueChange = onCartaoChange,
                            label = { Text("Número do Cartão") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CreditCard,
                                    contentDescription = null,
                                    tint = MakecardDarkGreen
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                            enabled = !isLoading
                        )

                        IconButton(
                            onClick = onScanQrCodeClick,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Escanear QR Code",
                                tint = MakecardBrandGreen,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        IconButton(
                            onClick = onBuscarAssociadoClick,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Buscar Associado",
                                tint = MakecardDarkGreen,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = isAssociadoEncontrado) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Associado:",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = nomeAssociado,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MakecardDarkGreen
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Saldo Disponível:",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = saldoFormatado,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MakecardBrandGreen
                                )
                            }
                        }
                    }
                }
            }

            // Card Lançamento de Venda
            AnimatedVisibility(visible = isAssociadoEncontrado) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Dados da Venda",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MakecardDarkGreen
                        )

                        OutlinedTextField(
                            value = valorTotalInput,
                            onValueChange = onValorTotalChange,
                            label = { Text("Valor Total (R$)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isLoading
                        )

                        ExposedDropdownMenuBox(
                            expanded = dropdownExpanded,
                            onExpandedChange = { dropdownExpanded = it },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = "$parcelaSelecionada x ($valorParcelaCalculado)",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Parcelas") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                                enabled = !isLoading
                            )

                            ExposedDropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false }
                            ) {
                                for (p in 1..maxOf(1, maxParcelas)) {
                                    DropdownMenuItem(
                                        text = { Text("$p x") },
                                        onClick = {
                                            onParcelaSelected(p)
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = senhaInput,
                            onValueChange = onSenhaChange,
                            label = { Text("Senha do Associado") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MakecardDarkGreen
                                )
                            },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isLoading
                        )

                        MakecardPrimaryButton(
                            text = "CONFIRMAR VENDA",
                            onClick = onConfirmarVendaClick,
                            isLoading = isLoading,
                            enabled = !isLoading
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TelaHomeConvenioScreenPreview() {
    MakecardTheme {
        TelaHomeConvenioScreen(
            razaoSocial = "FARMÁCIA CENTRAL LTDA",
            cnpjCpf = "CNPJ: 12.345.678/0001-90",
            enderecoCompleto = "Rua Principal, 100 - Centro",
            cartaoInput = "3558896445",
            nomeAssociado = "JOÃO DA SILVA",
            saldoFormatado = "R$ 850,00",
            isAssociadoEncontrado = true,
            valorTotalInput = "150.00",
            maxParcelas = 3,
            parcelaSelecionada = 1,
            valorParcelaCalculado = "R$ 150,00",
            isLoading = false
        )
    }
}
