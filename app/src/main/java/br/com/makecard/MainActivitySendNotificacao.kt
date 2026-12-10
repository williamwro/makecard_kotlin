package br.com.makecard

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.makecard.ui.components.MakecardPrimaryButton
import br.com.makecard.ui.components.MakecardTopBar
import br.com.makecard.ui.theme.MakecardTheme
import com.deeplabstudio.fcmsend.FCMSend
import com.google.firebase.messaging.FirebaseMessaging

class MainActivitySendNotificacao : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FCMSend.SetServerKey(SERVER_KEY)

        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                return@addOnCompleteListener
            }
            @Suppress("UNUSED_VARIABLE")
            val token = task.result
        }

        FirebaseMessaging.getInstance().subscribeToTopic("<Topic Name>")
            .addOnSuccessListener {
                println("Subscription successful")
            }

        val data = hashMapOf(
            "key1" to "data 1",
            "key2" to "data 2",
            "key3" to "data 3"
        )

        FCMSend.Builder("<To Device Token>")
            .setTitle("<Title>")
            .setBody("<Message>")
            .setImage("<Image Url>")
            .setData(data)
            .send()

        FCMSend.Builder("<To Device Token>")
            .setTitle("<Title>")
            .setBody("<Message>")
            .setImage("<Image Url>")
            .send()
            .Result()

        FCMSend.Builder("<Topic Name>", true)
            .setTitle("<Title>")
            .setBody("<Message>")
            .setImage("<Image Url>")
            .send()

        FCMSend.Builder("<Topic Name>", true)
            .setTitle("<Title>")
            .setBody("<Message>")
            .setImage("<Image Url>")
            .send()
            .Result()

        @Suppress("UNUSED_VARIABLE")
        val url = intent.extras?.getString("url")

        setContent {
            MakecardTheme {
                SendNotificacaoScreen(
                    onBackClick = { finish() },
                    onSendClick = { title, message ->
                        if (title.isNotBlank() || message.isNotBlank()) {
                            FCMSend.Builder("<Topic Name>", true)
                                .setTitle(title)
                                .setBody(message)
                                .send()
                        }
                    }
                )
            }
        }
    }

    companion object {
        private const val SERVER_KEY = ""
    }
}

@Composable
fun SendNotificacaoScreen(
    onBackClick: () -> Unit,
    onSendClick: (title: String, message: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            MakecardTopBar(
                title = "Notificação",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Message") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            MakecardPrimaryButton(
                text = "SEND",
                onClick = { onSendClick(title, message) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SendNotificacaoScreenPreview() {
    MakecardTheme {
        SendNotificacaoScreen(
            onBackClick = {},
            onSendClick = { _, _ -> }
        )
    }
}
