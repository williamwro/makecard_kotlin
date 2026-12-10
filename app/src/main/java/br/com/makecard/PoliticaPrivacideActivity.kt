package br.com.makecard

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import br.com.makecard.ui.components.MakecardTopBar
import br.com.makecard.ui.theme.MakecardTheme

class PoliticaPrivacideActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MakecardTheme {
                PoliticaPrivacidadeScreen(
                    onBackClick = { handleBackNavigation() }
                )
            }
        }
    }

    private fun handleBackNavigation() {
        if (isTaskRoot) {
            finish()
        } else {
            val intent = Intent(this@PoliticaPrivacideActivity, TelaMenuActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return if (isTaskRoot) {
            finish()
            false
        } else {
            val intent = Intent(this@PoliticaPrivacideActivity, TelaMenuActivity::class.java)
            startActivity(intent)
            true
        }
    }
}

@Composable
fun PoliticaPrivacidadeScreen(
    onBackClick: () -> Unit,
    previewMode: Boolean = false
) {
    Scaffold(
        topBar = {
            MakecardTopBar(
                title = "Política de privacidade",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        if (!previewMode) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                factory = { context ->
                    WebView(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.javaScriptEnabled = true
                        settings.builtInZoomControls = true
                        settings.useWideViewPort = true
                        webViewClient = WebViewClient()
                        loadUrl("file:///android_asset/politica_privacidade.html")
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PoliticaPrivacidadeScreenPreview() {
    MakecardTheme {
        PoliticaPrivacidadeScreen(onBackClick = {}, previewMode = true)
    }
}
