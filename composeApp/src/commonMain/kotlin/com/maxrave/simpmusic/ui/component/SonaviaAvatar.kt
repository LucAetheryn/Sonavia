package com.maxrave.simpmusic.ui.component
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import com.maxrave.simpmusic.expect.ui.profileAvatarUri
@Composable
fun SonaviaAvatar(uid: String?, username: String, displayName: String, style: Int, size: Dp = 96.dp, modifier: Modifier = Modifier) {
    val ring = MaterialTheme.colorScheme.primary
    val ringWidth = if (size >= 80.dp) 2.dp else 1.dp
    val framed = modifier
    val uri = uid?.let(::profileAvatarUri)
    val painter = rememberAsyncImagePainter(uri)
    val painterState by painter.state.collectAsState()
    if (uri != null && painterState is AsyncImagePainter.State.Success) {
        Image(painter, contentDescription = "Foto profil", modifier = framed.size(size).clip(CircleShape).border(ringWidth, ring.copy(alpha = .85f), CircleShape), contentScale = ContentScale.Crop)
    } else {
        SonaviaGeneratedAvatar(username, displayName, style.coerceIn(0, 5), modifier = modifier.border(ringWidth, ring.copy(alpha = .85f), CircleShape), size = size)
    }
}
