package br.com.makecard

import android.graphics.BitmapFactory
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Preview(showBackground = true)
@Composable
fun TelaSaldoScreenPreview() {
    MaterialTheme {
        TelaSaldoScreen(
            nomeAssociado = "Ana Paula",
            numCartao = "3558 8964 45",
            saldoFormatado = "R$ 16.648,14",
            gastosFormatado = "R$ 3.248,90",
            timestamp = "Atualizado hoje às 11:53",
            isLoading = false,
            onAtualizarClick = {},
            onVerGastosDetalhesClick = {},
            onVerTodasTransacoesClick = {}
        )
    }
}

@Composable
fun TelaSaldoScreen(
    nomeAssociado: String = "Usuário",
    numCartao: String = "",
    saldoFormatado: String = "R$ 0,00",
    gastosFormatado: String = "R$ 0,00",
    timestamp: String = "Atualizado recentemente",
    isLoading: Boolean = false,
    onAtualizarClick: () -> Unit = {},
    onVerGastosDetalhesClick: () -> Unit = {},
    onVerTodasTransacoesClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Wave Background
        Image(
            painter = rememberDrawablePainter(id = R.drawable.fundo_dasboard_associado),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            // Greeting Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8F5E9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Meus Dados",
                        tint = Color(0xFF0B3C24),
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Olá, $nomeAssociado",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0B3C24),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Bem-vinda à sua conta MakeCard",
                        fontSize = 13.sp,
                        color = Color(0xFF2D5A42)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Saldo Card
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painter = rememberDrawablePainter(id = R.drawable.bg_credit_card),
                        contentDescription = null,
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Column (Saldo)
                        Column(
                            modifier = Modifier.weight(6.5f)
                        ) {
                            Text(
                                text = "SALDO ATUAL",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE0FFFFFF),
                                letterSpacing = 0.05.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = saldoFormatado,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = timestamp,
                                fontSize = 11.sp,
                                color = Color(0xC0FFFFFF)
                            )
                        }

                        // Divider
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(64.dp)
                                .background(Color(0x33FFFFFF))
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Right Column (Cartão)
                        Column(
                            modifier = Modifier.weight(3.5f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Cartão",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "CARTÃO",
                                fontSize = 10.sp,
                                color = Color(0xC0FFFFFF)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = numCartao,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Seus Gastos Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = rememberDrawablePainter(id = R.drawable.ic_view_list_black_24dp),
                            contentDescription = "Extrato",
                            colorFilter = ColorFilter.tint(Color(0xFF0B3C24)),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Seus gastos (últimos 30 dias)",
                            fontSize = 13.sp,
                            color = Color(0xFF555555),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = gastosFormatado,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0B3C24),
                            modifier = Modifier.weight(1f)
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFE8F5E9))
                                .clickable { onVerGastosDetalhesClick() }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Ver detalhes >",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0B3C24)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Últimas Transações Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Últimas transações",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B3C24),
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "Ver todas >",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B3C24),
                    modifier = Modifier.clickable { onVerTodasTransacoesClick() }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Transações Container Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    // Item 1
                    TransacaoItem(
                        titulo = "ALLSEU SUPERMERCADOS LTDA",
                        subtitulo = "Compra no convênio",
                        valor = "- R$ 436,94",
                        dataHora = "Hoje, 10:24",
                        iconRes = R.drawable.ic_baseline_shopping_cart_24
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = Color(0xFFEEEEEE)
                    )

                    // Item 2
                    TransacaoItem(
                        titulo = "CLÍNICA SAÚDE MAIS",
                        subtitulo = "Serviço médico",
                        valor = "- R$ 150,00",
                        dataHora = "Ontem, 16:47",
                        iconRes = R.drawable.ic_attach_money_black_24dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Refresh FAB / Button
            ExtendedFloatingActionButton(
                onClick = onAtualizarClick,
                icon = { Icon(Icons.Default.Refresh, contentDescription = "Atualizar") },
                text = { Text("Atualizar") },
                containerColor = Color(0xFF0B3C24),
                contentColor = Color.White,
                modifier = Modifier.align(Alignment.End)
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        if (isLoading) {
            CircularProgressIndicator(
                color = Color(0xFF0B3C24),
                modifier = Modifier
                    .size(50.dp)
                    .align(Alignment.Center)
            )
        }
    }
}

@Composable
private fun TransacaoItem(
    titulo: String,
    subtitulo: String,
    valor: String,
    dataHora: String,
    iconRes: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFFE8F5E9)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = rememberDrawablePainter(id = iconRes),
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color(0xFF0B3C24)),
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = titulo,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0B3C24),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitulo,
                fontSize = 11.sp,
                color = Color(0xFF757575)
            )
        }

        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = valor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0B3C24)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = dataHora,
                fontSize = 10.sp,
                color = Color(0xFF757575)
            )
        }
    }
}

fun iniciarCompose(
    view: ComposeView,
    nomeAssociado: String,
    numCartao: String,
    saldoFormatado: String,
    gastosFormatado: String,
    timestamp: String,
    isLoading: Boolean,
    onAtualizarClick: Runnable
) {
    view.setContent {
        TelaSaldoScreen(
            nomeAssociado = nomeAssociado,
            numCartao = numCartao,
            saldoFormatado = saldoFormatado,
            gastosFormatado = gastosFormatado,
            timestamp = timestamp,
            isLoading = isLoading,
            onAtualizarClick = { onAtualizarClick.run() }
        )
    }
}

@Composable
private fun rememberDrawablePainter(@DrawableRes id: Int): Painter {
    val context = LocalContext.current
    val imageBitmap = remember(id, context) {
        try {
            context.resources.openRawResource(id).use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        } catch (_: Exception) {
            null
        }
    }
    if (imageBitmap != null) {
        return remember(imageBitmap) { BitmapPainter(imageBitmap) }
    }
    val drawable: Drawable? = remember(id, context) {
        try {
            context.getDrawable(id)
        } catch (_: Exception) {
            null
        }
    }
    return remember(drawable) {
        object : Painter() {
            override val intrinsicSize: Size
                get() {
                    val w = drawable?.intrinsicWidth ?: -1
                    val h = drawable?.intrinsicHeight ?: -1
                    return Size(
                        if (w > 0) w.toFloat() else 1080f,
                        if (h > 0) h.toFloat() else 1920f
                    )
                }

            override fun DrawScope.onDraw() {
                drawable?.let {
                    it.setBounds(0, 0, size.width.toInt(), size.height.toInt())
                    drawIntoCanvas { canvas ->
                        it.draw(canvas.nativeCanvas)
                    }
                }
            }
        }
    }
}
