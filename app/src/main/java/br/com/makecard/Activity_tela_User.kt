package br.com.makecard

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView

class Activity_tela_User : AppCompatActivity() {

    private var usuarioLocals: MutableList<Usuario_local>? = null
    private var composeView: ComposeView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tela_user)

        myAppDatabase = RoomDB.getInstance(applicationContext)
        usuarioLocals = myAppDatabase?.usuario_localDao()?.all?.toMutableList()

        if (usuarioLocals.isNullOrEmpty()) {
            navNovoCartao()
            finish()
            return
        }

        composeView = findViewById(R.id.compose_view)
        renderCompose()
    }

    private fun renderCompose() {
        val view = composeView ?: return
        val list = usuarioLocals ?: return

        iniciarCompose(
            view = view,
            usuarioList = list,
            onSelectUser = { user ->
                val intent = Intent(this@Activity_tela_User, MainActivity::class.java).apply {
                    putExtra("cartao", user.cartao)
                    putExtra("user", user.nomeassociado)
                    putExtra("novo", "false")
                }
                startActivity(intent)
            },
            onDeleteUser = { user ->
                confirmarExclusao(user)
            },
            onNovoCartaoClick = { navNovoCartao() },
            onBackClick = { onBackPressedDispatcher.onBackPressed() }
        )
    }

    private fun navNovoCartao() {
        val intent = Intent(this@Activity_tela_User, MainActivity::class.java).apply {
            putExtra("cartao", "")
            putExtra("novo", "true")
        }
        startActivity(intent)
    }

    private fun confirmarExclusao(user: Usuario_local) {
        AlertDialog.Builder(this@Activity_tela_User)
            .setTitle("Excluir conta salva?")
            .setMessage("Deseja realmente remover o cartão de ${user.nomeassociado} da memória do aplicativo?")
            .setPositiveButton("Excluir") { _, _ ->
                myAppDatabase?.usuario_localDao()?.deleteById(user.id)
                usuarioLocals?.remove(user)
                Toast.makeText(this@Activity_tela_User, "Cartão removido com sucesso!", Toast.LENGTH_SHORT).show()

                if (usuarioLocals.isNullOrEmpty()) {
                    navNovoCartao()
                    finish()
                } else {
                    renderCompose()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        return if (isTaskRoot) {
            finish()
            false
        } else {
            val intent = Intent(this@Activity_tela_User, TelaMenuActivity::class.java)
            startActivity(intent)
            true
        }
    }

    companion object {
        @JvmStatic
        var myAppDatabase: RoomDB? = null
    }
}
