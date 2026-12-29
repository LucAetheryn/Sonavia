package com.maxrave.simpmusic.ui.component
import androidx.compose.foundation.Image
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
    val uri = uid?.let(::profileAvatarUri)
    val painter = rememberAsyncImagePainter(uri)
    val painterState by painter.state.collectAsState()
    if (uri != null && painterState is AsyncImagePainter.State.Success) {
        Image(painter, contentDescription = "Foto profil", modifier = modifier.size(size).clip(CircleShape), contentScale = ContentScale.Crop)
    } else {
        SonaviaGeneratedAvatar(username, displayName, style.coerceIn(0, 5), modifier = modifier, size = size)
    }
}
