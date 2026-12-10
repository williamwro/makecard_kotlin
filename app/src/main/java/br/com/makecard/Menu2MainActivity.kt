package br.com.makecard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.makecard.convenio.ActivityLoginConvenio
import br.com.makecard.convenio.CadConveniosActivity
import br.com.makecard.ui.components.MakecardTopBar
import br.com.makecard.ui.components.MakecardWaveBackground
import br.com.makecard.ui.components.rememberMakecardDrawablePainter
import br.com.makecard.ui.theme.MakecardBrandGreen
import br.com.makecard.ui.theme.MakecardDarkGreen
import br.com.makecard.ui.theme.MakecardTheme

class Menu2MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MakecardTheme {
                Menu2MainScreen(
                    onBackClick = {
                        val intent2 = Intent(this@Menu2MainActivity, TelaMenuActivity::class.java)
                        startActivity(intent2)
                    },
                    onSouCadastradoClick = {
                        val intent = Intent(this@Menu2MainActivity, ActivityLoginConvenio::class.java)
                        startActivity(intent)
                    },
                    onNaoSouCadastradoClick = {
                        val intent2 = Intent(this@Menu2MainActivity, CadConveniosActivity::class.java)
                        startActivity(intent2)
                    },
                    onManualClick = {
                        val webIntent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://youtu.be/JtI0TiB7ATU")
                        )
                        startActivity(webIntent)
                    }
                )
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val intent2 = Intent(this@Menu2MainActivity, TelaMenuActivity::class.java)
        startActivity(intent2)
        return true
    }
}

@Composable
fun Menu2MainScreen(
    onBackClick: () -> Unit,
    onSouCadastradoClick: () -> Unit,
    onNaoSouCadastradoClick: () -> Unit,
    onManualClick: () -> Unit
) {
    Scaffold(
        topBar = {
            MakecardTopBar(
                title = "Menu estabelecimento",
                onBackClick = onBackClick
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
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = rememberMakecardDrawablePainter(id = R.mipmap.ic_launcher_round),
                    contentDescription = "MakeCard",
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .alpha(0.85f),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(28.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Button(
                            onClick = onSouCadastradoClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MakecardBrandGreen,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.j_sou_cadastrado),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = onNaoSouCadastradoClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MakecardDarkGreen,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.n_o_sou_cadastrado),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        OutlinedButton(
                            onClick = onManualClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Manual do convenio",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MakecardDarkGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Menu2MainScreenPreview() {
    MakecardTheme {
        Menu2MainScreen(
            onBackClick = {},
            onSouCadastradoClick = {},
            onNaoSouCadastradoClick = {},
            onManualClick = {}
        )
    }
}
