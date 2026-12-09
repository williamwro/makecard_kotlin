package br.com.makecard

import android.graphics.BitmapFactory
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Preview(showBackground = true)
@Composable
fun TelaUserScreenPreview() {
    MaterialTheme {
        val sampleUser = Usuario_local().apply {
            nomeassociado = "USUÁRIO EXEMPLO"
        }
        TelaUserScreen(
            usuarioList = listOf(sampleUser),
            onSelectUser = {},
            onDeleteUser = {},
            onNovoCartaoClick = {},
            onBackClick = {}
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaUserScreen(
    usuarioList: List<Usuario_local>,
    onSelectUser: (Usuario_local) -> Unit,
    onDeleteUser: (Usuario_local) -> Unit,
    onNovoCartaoClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Wave Background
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
                    .padding(horizontal = 24.dp),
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
                    text = "Escolha a conta para entrar",
                    fontSize = 15.sp,
                    color = Color(0xFF2D5A42),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Accounts Card Container
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = usuarioList,
                            key = { it.cartao ?: it.id },
                            contentType = { "UserAccountItem" }
                        ) { user ->
                            UserAccountItem(
                                user = user,
                                onSelect = { onSelectUser(user) },
                                onDelete = { onDeleteUser(user) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Combined Dark Green Bar + Orange Plus Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFF0B3C24))
                        .clickable { onNovoCartaoClick() }
                        .padding(start = 24.dp, end = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Entrar com um novo cartão",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )

                        // Orange Plus Box
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(Color(0xFFF26522), shape = RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Novo cartão",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun UserAccountItem(
    user: Usuario_local,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF4F8F5))
            .border(1.dp, Color(0xFFD8E4DD), shape = RoundedCornerShape(16.dp))
            .clickable { onSelect() }
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color(0xFF0B3C24),
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(36.dp)
                    .background(Color(0xFFD0DCD5))
            )

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = user.nomeassociado ?: "",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0B3C24),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Excluir conta",
                    tint = Color(0xFFF26522),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

fun iniciarCompose(
    view: ComposeView,
    usuarioList: List<Usuario_local>,
    onSelectUser: (Usuario_local) -> Unit,
    onDeleteUser: (Usuario_local) -> Unit,
    onNovoCartaoClick: Runnable,
    onBackClick: Runnable
) {
    view.setContent {
        TelaUserScreen(
            usuarioList = usuarioList,
            onSelectUser = onSelectUser,
            onDeleteUser = onDeleteUser,
            onNovoCartaoClick = { onNovoCartaoClick.run() },
            onBackClick = { onBackClick.run() }
        )
    }
}

@Composable
private fun rememberDrawablePainter(@DrawableRes id: Int): Painter {
    val context = LocalContext.current
    val imageBitmap = remember(id, context) {
        try {
            BitmapFactory.decodeResource(context.resources, id)?.asImageBitmap()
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
