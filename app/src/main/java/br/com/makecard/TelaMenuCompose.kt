package br.com.makecard

import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Preview(showBackground = true)
@Composable
fun TelaMenuScreenPreview() {
    MaterialTheme {
        TelaMenuScreen(
            onUsuarioClick = {},
            onConvenioClick = {},
            onPrivacidadeClick = {},
            versaoText = "versão : 66"
        )
    }
}

@Composable
fun TelaMenuScreen(
    onUsuarioClick: () -> Unit,
    onConvenioClick: () -> Unit,
    onPrivacidadeClick: () -> Unit,
    versaoText: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Background Wave Image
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
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Logo
            Image(
                painter = rememberDrawablePainter(id = R.drawable.logo),
                contentDescription = "MakeCard Logo",
                modifier = Modifier
                    .width(180.dp)
                    .height(80.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Title & Subtitle
            Text(
                text = "Escolha seu perfil",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0B3C24),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Selecione como deseja acessar o aplicativo",
                fontSize = 14.sp,
                color = Color(0xFF2D5A42),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Card 1: Usuario
            ProfileCard(
                title = "Usuário",
                subtitle = "Portador do cartão",
                iconRes = R.drawable.ic_person_black_24dp,
                onClick = onUsuarioClick
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Card 2: Estabelecimento
            ProfileCard(
                title = "Estabelecimento",
                subtitle = "Rede conveniada",
                iconRes = R.drawable.ic_store_black_24dp,
                onClick = onConvenioClick
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Versao
            Text(
                text = versaoText,
                fontSize = 14.sp,
                color = Color(0xFF555555),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Politica de Privacidade
            Text(
                text = "Politica de Privacidade",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0B3C24),
                textAlign = TextAlign.Center,
                modifier = Modifier.clickable { onPrivacidadeClick() }
            )
        }
    }
}

@Composable
private fun ProfileCard(
    title: String,
    subtitle: String,
    iconRes: Int,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Using rememberDrawablePainter to support XML layer-list/shape drawables (like bg_credit_card)
            // which painterResource doesn't natively support (only supports VectorDrawable, PNG, JPG, WEBP).
            Image(
                painter = rememberDrawablePainter(id = R.drawable.bg_credit_card),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = rememberDrawablePainter(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    colorFilter = ColorFilter.tint(Color.White)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(36.dp)
                        .background(Color(0x4DFFFFFF))
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = subtitle,
                        fontSize = 13.sp,
                        color = Color(0xD0FFFFFF)
                    )
                }

                Image(
                    painter = rememberDrawablePainter(id = R.drawable.ic_baseline_arrow_forward_24),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    colorFilter = ColorFilter.tint(Color.White)
                )
            }
        }
    }
}

fun iniciarCompose(
    view: ComposeView,
    onUsuarioClick: Runnable,
    onConvenioClick: Runnable,
    onPrivacidadeClick: Runnable,
    versaoText: String
) {
    view.setContent {
        TelaMenuScreen(
            onUsuarioClick = { onUsuarioClick.run() },
            onConvenioClick = { onConvenioClick.run() },
            onPrivacidadeClick = { onPrivacidadeClick.run() },
            versaoText = versaoText
        )
    }
}

// Helper Composable to render arbitrary Android Drawable XML resources (such as layer-list or shape drawables)
// within Jetpack Compose Image components without throwing IllegalArgumentException.
@Composable
private fun rememberDrawablePainter(@DrawableRes id: Int): Painter {
    val context = LocalContext.current
    val drawable: Drawable? = remember(id, context) {
        try {
            context.getDrawable(id)
        } catch (e: Exception) {
            null
        }
    }
    return remember(drawable) {
        object : Painter() {
            override val intrinsicSize: Size
                get() = if (drawable != null && drawable.intrinsicWidth > 0 && drawable.intrinsicHeight > 0) {
                    Size(drawable.intrinsicWidth.toFloat(), drawable.intrinsicHeight.toFloat())
                } else {
                    Size.Unspecified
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
