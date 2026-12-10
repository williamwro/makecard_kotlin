package br.com.makecard

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import br.com.makecard.ui.theme.MakecardTheme
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(showBackground = true)
@Composable
fun TelaInicioScreenPreview() {
    MakecardTheme {
        TelaInicioScreen()
    }
}

@Composable
fun TelaInicioScreen() {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Background Wave Image
        Image(
            painter = rememberDrawablePainter(id = R.drawable.fundo_dasboard_associado),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // MakeCard Logo
            Image(
                painter = rememberDrawablePainter(id = R.drawable.logo),
                contentDescription = "MakeCard Logo",
                modifier = Modifier
                    .width(220.dp)
                    .wrapContentHeight(),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Loading Progress Bar
            CircularProgressIndicator(
                color = Color(0xFF0B3C24),
                strokeWidth = 3.dp,
                modifier = Modifier.size(44.dp)
            )
        }
    }
}

fun iniciarCompose(view: ComposeView) {
    view.setContent {
        TelaInicioScreen()
    }
}

@Composable
private fun rememberDrawablePainter(@DrawableRes id: Int): Painter = br.com.makecard.ui.components.rememberMakecardDrawablePainter(id = id)
