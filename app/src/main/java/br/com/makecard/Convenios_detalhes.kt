package br.com.makecard

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import br.com.makecard.ui.components.MakecardTopBar
import br.com.makecard.ui.components.MakecardWaveBackground
import br.com.makecard.ui.components.rememberMakecardDrawablePainter
import br.com.makecard.ui.theme.MakecardBrandGreen
import br.com.makecard.ui.theme.MakecardDarkGreen
import br.com.makecard.ui.theme.MakecardSoftGreen
import br.com.makecard.ui.theme.MakecardTheme
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class Convenios_detalhes : AppCompatActivity() {

    private var nomeC: String = ""
    private var enderecoC: String = ""
    private var numeroC: String = ""
    private var bairroC: String = ""
    private var telefoneC: String = ""
    private var celularC: String = ""
    private var categoriaC: String = ""
    private var latitudeC: String = ""
    private var longitudeC: String = ""

    private var fusedLocationProviderClient: FusedLocationProviderClient? = null
    private val myPermissionsRequestReadContacts = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        nomeC = intent.getStringExtra("nome_c").orEmpty()
        enderecoC = intent.getStringExtra("endereco_c").orEmpty()
        numeroC = intent.getStringExtra("numero_c").orEmpty()
        bairroC = intent.getStringExtra("bairro_c").orEmpty()
        telefoneC = intent.getStringExtra("telefone_c").orEmpty()
        celularC = intent.getStringExtra("celular_c").orEmpty()
        categoriaC = intent.getStringExtra("categoria_c").orEmpty()
        latitudeC = intent.getStringExtra("latitude_c").orEmpty()
        longitudeC = intent.getStringExtra("longitude_c").orEmpty()

        val enderecoCompleto = if (numeroC.isNotBlank()) "$enderecoC, $numeroC" else enderecoC

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)
        localizaCliente()

        setContent {
            MakecardTheme {
                ConvenioDetalhesScreen(
                    categoria = categoriaC,
                    nome = nomeC,
                    endereco = enderecoCompleto,
                    bairro = bairroC,
                    telefone = telefoneC,
                    celular = celularC,
                    onBackClick = { finish() },
                    onCallTelefone = { ligarTelefone(telefoneC, isCelular = false) },
                    onCallCelular = { ligarTelefone(celularC, isCelular = true) },
                    onVerMapa = {
                        val intent1 = Intent(baseContext, MapsActivity::class.java).apply {
                            putExtra("nome_c", nomeC)
                            putExtra("categoria_c", categoriaC)
                            putExtra("latitude_c", latitudeC)
                            putExtra("longitude_c", longitudeC)
                        }
                        startActivity(intent1)
                    }
                )
            }
        }
    }

    private fun ligarTelefone(numeroBruto: String, isCelular: Boolean) {
        if (numeroBruto.isBlank()) return
        var numero = if (numeroBruto.length >= 13) numeroBruto.substring(4, 13) else numeroBruto
        if (isCelular && numero.length == 9) {
            numero = "9$numero"
        }
        val uri = Uri.parse("tel:$numero")
        val callIntent = Intent(Intent.ACTION_CALL, uri)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CALL_PHONE), 1)
            return
        }
        startActivity(callIntent)
    }

    private fun localizaCliente() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                myPermissionsRequestReadContacts
            )
            return
        }
        fusedLocationProviderClient?.lastLocation?.addOnSuccessListener(this) { }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

@Composable
fun ConvenioDetalhesScreen(
    categoria: String,
    nome: String,
    endereco: String,
    bairro: String,
    telefone: String,
    celular: String,
    onBackClick: () -> Unit,
    onCallTelefone: () -> Unit,
    onCallCelular: () -> Unit,
    onVerMapa: () -> Unit
) {
    Scaffold(
        topBar = {
            MakecardTopBar(
                title = "MAKECARD",
                subtitle = "Informação do convenio",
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
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MakecardSoftGreen
                ) {
                    Text(
                        text = categoria,
                        color = MakecardDarkGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }

                Surface(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape),
                    color = MakecardSoftGreen
                ) {
                    Icon(
                        imageVector = Icons.Default.Store,
                        contentDescription = nome,
                        tint = MakecardDarkGreen,
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxSize()
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DetailRow(label = "Nome", value = nome)
                        HorizontalDivider()
                        DetailRow(label = "Endereço", value = endereco)
                        HorizontalDivider()
                        DetailRow(label = "Bairro", value = bairro)
                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Telefone",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = telefone.ifBlank { "-" },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (telefone.isNotBlank()) {
                                IconButton(onClick = onCallTelefone) {
                                    Icon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = "Ligar telefone",
                                        tint = MakecardBrandGreen
                                    )
                                }
                            }
                        }

                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Celular",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = celular.ifBlank { "-" },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (celular.isNotBlank()) {
                                IconButton(onClick = onCallCelular) {
                                    Icon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = "Ligar celular",
                                        tint = MakecardBrandGreen
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onVerMapa,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MakecardBrandGreen,
                        contentColor = Color.White
                    )
                ) {
                    Image(
                        painter = rememberMakecardDrawablePainter(id = R.drawable.icons8googlemaps48),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ver localização no mapa",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.ifBlank { "-" },
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ConvenioDetalhesScreenPreview() {
    MakecardTheme {
        ConvenioDetalhesScreen(
            categoria = "SUPERMERCADOS",
            nome = "SUPERMERCADO EXEMPLO",
            endereco = "Av. Rio Branco, 417",
            bairro = "Centro",
            telefone = "(35) 3221-0000",
            celular = "(35) 99999-0000",
            onBackClick = {},
            onCallTelefone = {},
            onCallCelular = {},
            onVerMapa = {}
        )
    }
}
