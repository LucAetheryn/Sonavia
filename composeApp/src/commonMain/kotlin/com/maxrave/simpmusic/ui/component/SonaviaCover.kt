package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import com.maxrave.simpmusic.expect.ui.profileCoverUri

@Composable
fun SonaviaGeneratedCover(style: Int, modifier: Modifier = Modifier, height: Dp = 160.dp) {
    val palettes = listOf(
        listOf(Color(0xFF725426), Color(0xFFE2C27C)),
        listOf(Color(0xFF653D2D), Color(0xFFC18A5B)),
        listOf(Color(0xFF8A7657), Color(0xFFE9D9B8)),
        listOf(Color(0xFF6F592F), Color(0xFFD8B66B)),
        listOf(Color(0xFF80503B), Color(0xFFD7A36E)),
        listOf(Color(0xFF807052), Color(0xFFE7D2A5)),
    )
    val palette = palettes[style.coerceIn(0, 5)]
    Canvas(modifier.fillMaxWidth().height(height)) {
        drawRect(Brush.linearGradient(palette))
        repeat(6) { index ->
            val y = size.height * (0.24f + index * 0.14f)
            val wave = Path().apply {
                moveTo(0f, y)
                cubicTo(size.width * .24f, y - size.height * .20f, size.width * .62f, y + size.height * .19f, size.width, y - size.height * .04f)
            }
            drawPath(wave, Color.White.copy(alpha = .16f), style = Stroke(width = 1.15.dp.toPx()))
        }
    }
}

@Composable
fun SonaviaCover(uid: String?, style: Int, height: Dp = 160.dp, modifier: Modifier = Modifier, revision: Long = 0L) {
    val uri = uid?.let(::profileCoverUri)
    val imageModel = remember(uri, revision) { uri }
    val painter = rememberAsyncImagePainter(model = imageModel)
    val painterState by painter.state.collectAsState()
    Box(modifier.fillMaxWidth().height(height)) {
        if (uri != null && painterState is AsyncImagePainter.State.Success) {
            Image(painter, contentDescription = "Sampul profil", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            SonaviaGeneratedCover(style, Modifier.fillMaxSize(), height)
        }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = .58f)))))
    }
}
