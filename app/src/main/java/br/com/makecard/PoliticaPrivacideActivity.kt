package br.com.makecard

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class PoliticaPrivacideActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_politica_privacide)

        val root = findViewById<View>(R.id.container_politica_privacidade)
        root?.let { v ->
            ViewCompat.setOnApplyWindowInsetsListener(v) { view, insets ->
                val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
                val navBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
                view.setPadding(view.paddingLeft, statusBarInsets.top, view.paddingRight, navBarInsets.bottom)
                insets
            }
        }

        val webView = findViewById<WebView>(R.id.wv_content)
        webView?.apply {
            settings.javaScriptEnabled = true
            loadUrl("file:///android_asset/politica_privacidade.html")
            settings.builtInZoomControls = true
            settings.useWideViewPort = true
            webViewClient = WebViewClient()
        }

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            val drawable = ResourcesCompat.getDrawable(resources, R.drawable.ic_arrow_back_black_24dp, null)
            setHomeAsUpIndicator(drawable)
            setDisplayShowHomeEnabled(true)
            title = "Política de privacidade"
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
