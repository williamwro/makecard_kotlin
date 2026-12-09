package br.com.makecard

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView

class TelaInicioActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_telainicio)

        val composeView = findViewById<ComposeView>(R.id.compose_view)
        composeView?.let {
            iniciarCompose(it)
        }

        Handler(Looper.getMainLooper()).postDelayed({
            if (!isFinishing) {
                val intent = Intent(applicationContext, TelaMenuActivity::class.java)
                startActivity(intent)
                finish()
            }
        }, 3000)
    }
}
