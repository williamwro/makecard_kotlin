package br.com.makecard

import android.graphics.BitmapFactory
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Preview(showBackground = true)
@Composable
fun TelaLoginUserScreenPreview() {
    MaterialTheme {
        TelaLoginUserScreen(
            cartaoInicial = "1234567890",
            nomeSalvo = "USUÁRIO EXEMPLO",
            isCartaoSalvo = true,
            isLoading = false,
            onEntrarClick = { _, _ -> },
            onExcluirCartaoClick = {},
            onEsqueciSenhaClick = {},
            onTrocarCartaoClick = {},
            onBackClick = {}
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaLoginUserScreen(
    cartaoInicial: String = "",
    nomeSalvo: String? = null,
    isCartaoSalvo: Boolean = false,
    isLoading: Boolean = false,
    onEntrarClick: (cartao: String, senha: String) -> Unit,
    onExcluirCartaoClick: () -> Unit,
    onEsqueciSenhaClick: (cartao: String) -> Unit,
    onTrocarCartaoClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var cartaoText by remember(cartaoInicial) { mutableStateOf(cartaoInicial) }
    var senhaText by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Background Wave
        Image(
            painter = rememberDrawablePainter(id = R.drawable.fundo_dasboard_associado),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Bar
            TopAppBar(
                title = {
                    Text(
                        text = "Login usuário",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0B3C24)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color(0xFF0B3C24)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo
                Image(
                    painter = rememberDrawablePainter(id = R.drawable.logo),
                    contentDescription = "MakeCard Logo",
                    modifier = Modifier
                        .width(180.dp)
                        .height(75.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Title & Subtitle
                Text(
                    text = "Acesse sua conta",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B3C24),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Entre para consultar seu saldo, extrato e rede conveniada.",
                    fontSize = 14.sp,
                    color = Color(0xFF2D5A42),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Form Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        // User Title + Delete Icon
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isCartaoSalvo && !nomeSalvo.isNullOrBlank()) nomeSalvo else "Login usuário",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0B3C24),
                                modifier = Modifier.weight(1f)
                            )

                            if (isCartaoSalvo) {
                                IconButton(onClick = onExcluirCartaoClick) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Excluir cartão da memória",
                                        tint = Color(0xFFD32F2F)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Input Cartao
                        OutlinedTextField(
                            value = cartaoText,
                            onValueChange = { cartaoText = it },
                            label = { Text("Número do Cartão") },
                            enabled = !isCartaoSalvo,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Input Senha
                        OutlinedTextField(
                            value = senhaText,
                            onValueChange = { senhaText = it },
                            label = { Text("Senha") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Esqueci senha link
                        Text(
                            text = "Esqueci minha senha",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0B3C24),
                            modifier = Modifier
                                .align(Alignment.End)
                                .clickable { onEsqueciSenhaClick(cartaoText) }
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Button Entrar
                        Button(
                            onClick = { onEntrarClick(cartaoText, senhaText) },
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B3C24)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            } else {
                                Text(
                                    text = "ENTRAR",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Trocar de cartão link
                Text(
                    text = "Trocar de cartão / Selecionar outra conta",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B3C24),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.clickable { onTrocarCartaoClick() }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

fun iniciarCompose(
    view: ComposeView,
    cartaoInicial: String,
    nomeSalvo: String?,
    isCartaoSalvo: Boolean,
    onEntrarClick: (cartao: String, senha: String) -> Unit,
    onExcluirCartaoClick: () -> Unit,
    onEsqueciSenhaClick: (cartao: String) -> Unit,
    onTrocarCartaoClick: () -> Unit,
    onBackClick: () -> Unit
) {
    view.setContent {
        TelaLoginUserScreen(
            cartaoInicial = cartaoInicial,
            nomeSalvo = nomeSalvo,
            isCartaoSalvo = isCartaoSalvo,
            onEntrarClick = onEntrarClick,
            onExcluirCartaoClick = onExcluirCartaoClick,
            onEsqueciSenhaClick = onEsqueciSenhaClick,
            onTrocarCartaoClick = onTrocarCartaoClick,
            onBackClick = onBackClick
        )
    }
}

@Composable
private fun rememberDrawablePainter(@DrawableRes id: Int): Painter {
    val context = LocalContext.current
    val imageBitmap = remember(id, context) {
        try {
            context.resources.openRawResource(id).use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        } catch (_: Exception) {
            null
        }
    }
    if (imageBitmap != null) {
        return remember(imageBitmap) { BitmapPainter(imageBitmap) }
    }
    val drawable: Drawable? = remember(id, context) {
        try {
            context.getDrawable(id)
        } catch (_: Exception) {
            null
        }
    }
    return remember(drawable) {
        object : Painter() {
            override val intrinsicSize: Size
                get() {
                    val w = drawable?.intrinsicWidth ?: -1
                    val h = drawable?.intrinsicHeight ?: -1
                    return Size(
                        if (w > 0) w.toFloat() else 1080f,
                        if (h > 0) h.toFloat() else 1920f
                    )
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
