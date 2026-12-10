package br.com.makecard

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import br.com.makecard.ui.components.MakecardTopBar
import br.com.makecard.ui.components.rememberMakecardDrawablePainter
import br.com.makecard.ui.theme.MakecardDarkGreen
import br.com.makecard.ui.theme.MakecardTheme
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class MostraCuponActivity : AppCompatActivity() {

    private var loadedBitmapState by mutableStateOf<Bitmap?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val uriCupon = intent.getStringExtra("uri_cupon").orEmpty()
        val razaoSocial = intent.getStringExtra("razaosocial").orEmpty()
        val nomeFantasia = intent.getStringExtra("nomefantasia").orEmpty()
        val cnpj = intent.getStringExtra("cnpj").orEmpty()
        val data = intent.getStringExtra("data").orEmpty()
        val hora = intent.getStringExtra("hora").orEmpty()
        val valor = "R$ ${intent.getStringExtra("valor").orEmpty()}"

        setContent {
            MakecardTheme {
                MostraCuponScreen(
                    uriCupon = uriCupon,
                    razaoSocial = razaoSocial,
                    nomeFantasia = nomeFantasia,
                    cnpj = cnpj,
                    data = data,
                    hora = hora,
                    valor = valor,
                    onBitmapLoaded = { loadedBitmapState = it },
                    onBackClick = { finish() },
                    onShareClick = { checarPermissao() }
                )
            }
        }
    }

    private fun compartilhar() {
        val bitmap = loadedBitmapState
        if (bitmap != null) {
            val imageFile = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Comprovante digital.jpg")
            try {
                FileOutputStream(imageFile).use { fos ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos)
                    fos.flush()
                }
            } catch (e: IOException) {
                e.printStackTrace()
                return
            }

            val uri = FileProvider.getUriForFile(this, "${applicationContext.packageName}.provider", imageFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                putExtra(Intent.EXTRA_STREAM, uri)
            }
            startActivity(Intent.createChooser(shareIntent, "Compartilhar comprovante"))
        } else {
            Toast.makeText(baseContext, "Não possui imagem ainda para compartilhar", Toast.LENGTH_LONG).show()
        }
    }

    private fun checarPermissao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            compartilhar()
            return
        }
        val permissionCheck = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
        if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), SOLICITAR_PERMISSAO)
        } else {
            compartilhar()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == SOLICITAR_PERMISSAO &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            compartilhar()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        private const val SOLICITAR_PERMISSAO = 1
    }
}

@Composable
fun MostraCuponScreen(
    uriCupon: String,
    razaoSocial: String,
    nomeFantasia: String,
    cnpj: String,
    data: String,
    hora: String,
    valor: String,
    onBitmapLoaded: (Bitmap?) -> Unit,
    onBackClick: () -> Unit,
    onShareClick: () -> Unit
) {
    val context = LocalContext.current
    var bitmap by remember(uriCupon) { mutableStateOf<Bitmap?>(null) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    DisposableEffect(uriCupon) {
        var target: CustomTarget<Bitmap>? = null
        if (uriCupon.isNotBlank()) {
            target = object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    bitmap = resource
                    onBitmapLoaded(resource)
                }

                override fun onLoadCleared(placeholder: Drawable?) {
                    bitmap = null
                    onBitmapLoaded(null)
                }
            }
            Glide.with(context)
                .asBitmap()
                .load(uriCupon)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(target)
        }
        onDispose {
            target?.let { Glide.with(context).clear(it) }
        }
    }

    Scaffold(
        topBar = {
            MakecardTopBar(
                title = "Comprovante digital",
                onBackClick = onBackClick,
                actions = {
                    IconButton(onClick = onShareClick) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Compartilhar",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ComprovanteLine("Razão Social:", razaoSocial)
                    ComprovanteLine("Nome Fantasia:", nomeFantasia)
                    if (cnpj.isNotBlank()) {
                        ComprovanteLine("CNPJ:", cnpj)
                    }
                    HorizontalDivider()
                    ComprovanteLine("Data:", data)
                    ComprovanteLine("Hora:", hora)
                    ComprovanteLine("Valor:", valor, highlight = true)
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                val transformState = rememberTransformableState { zoomChange, panChange, _ ->
                    scale = (scale * zoomChange).coerceIn(1f, 4f)
                    offset = if (scale > 1f) offset + panChange else Offset.Zero
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                        .transformable(state = transformState),
                    contentAlignment = Alignment.Center
                ) {
                    val currentBitmap = bitmap
                    if (currentBitmap != null) {
                        Image(
                            bitmap = currentBitmap.asImageBitmap(),
                            contentDescription = "Comprovante digital",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offset.x
                                    translationY = offset.y
                                },
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painter = rememberMakecardDrawablePainter(id = R.drawable.ic_menu_camera),
                                contentDescription = "Sem imagem",
                                modifier = Modifier.size(72.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (uriCupon.isBlank()) "Comprovante sem imagem anexa" else "Carregando imagem...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComprovanteLine(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = if (highlight) 18.sp else 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (highlight) MakecardDarkGreen else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MostraCuponScreenPreview() {
    MakecardTheme {
        MostraCuponScreen(
            uriCupon = "",
            razaoSocial = "SUPERMERCADO CENTRAL LTDA",
            nomeFantasia = "SUPERMERCADO CENTRAL",
            cnpj = "12.345.678/0001-90",
            data = "09/12/2026",
            hora = "14:20",
            valor = "R$ 150,00",
            onBitmapLoaded = {},
            onBackClick = {},
            onShareClick = {}
        )
    }
}
