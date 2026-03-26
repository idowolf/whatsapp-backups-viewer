package com.mom.chatviewer.ui.chat

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.size.Size
import com.mom.chatviewer.data.model.MediaReference
import com.mom.chatviewer.data.model.MediaType
import com.mom.chatviewer.ui.theme.SystemMessageColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun MediaThumbnail(
    mediaRef: MediaReference,
    onImageClick: (String) -> Unit,
    onVideoClick: (String) -> Unit,
    onFileClick: (String, String) -> Unit
) {
    when (mediaRef.mediaType) {
        MediaType.IMAGE -> ImageThumbnail(mediaRef, onImageClick)
        MediaType.VIDEO -> VideoThumbnail(mediaRef, onVideoClick)
        MediaType.STICKER -> StickerThumbnail(mediaRef)
        MediaType.AUDIO -> AudioItem(mediaRef, onFileClick)
        MediaType.PDF -> FileItem(mediaRef, Icons.Default.PictureAsPdf, onFileClick)
        MediaType.VCARD -> FileItem(mediaRef, Icons.Default.ContactPage, onFileClick)
        MediaType.OMITTED -> MediaOmitted()
        MediaType.NONE -> FileItem(mediaRef, Icons.Default.InsertDriveFile, onFileClick)
    }
}

@Composable
private fun ImageThumbnail(mediaRef: MediaReference, onImageClick: (String) -> Unit) {
    if (mediaRef.filePath == null) {
        MediaNotAvailable(mediaRef.filename)
        return
    }

    val context = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(File(mediaRef.filePath))
            .size(480, 480)
            .build(),
        contentDescription = null,
        contentScale = ContentScale.FillWidth,
        modifier = Modifier
            .widthIn(max = 240.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable { onImageClick(mediaRef.filePath) }
    )
}

@Composable
private fun VideoThumbnail(mediaRef: MediaReference, onVideoClick: (String) -> Unit) {
    if (mediaRef.filePath == null) {
        MediaNotAvailable(mediaRef.filename)
        return
    }

    var thumbnail by remember(mediaRef.filePath) { mutableStateOf<Bitmap?>(null) }
    var loadFailed by remember { mutableStateOf(false) }

    LaunchedEffect(mediaRef.filePath) {
        thumbnail = withContext(Dispatchers.IO) {
            try {
                val retriever = MediaMetadataRetriever()
                retriever.setDataSource(mediaRef.filePath)
                val frame = retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                retriever.release()
                frame
            } catch (e: Exception) {
                loadFailed = true
                null
            }
        }
    }

    Box(
        modifier = Modifier
            .widthIn(max = 240.dp)
            .heightIn(min = 120.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Black)
            .clickable { onVideoClick(mediaRef.filePath) },
        contentAlignment = Alignment.Center
    ) {
        if (thumbnail != null) {
            Image(
                bitmap = thumbnail!!.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.widthIn(max = 240.dp)
            )
        }

        // Play button overlay
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.5f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play video",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
private fun StickerThumbnail(mediaRef: MediaReference) {
    if (mediaRef.filePath == null) return
    AsyncImage(
        model = File(mediaRef.filePath),
        contentDescription = null,
        modifier = Modifier.size(120.dp)
    )
}

@Composable
private fun AudioItem(
    mediaRef: MediaReference,
    onFileClick: (String, String) -> Unit
) {
    val icon = if (mediaRef.filename.startsWith("PTT-", ignoreCase = true))
        Icons.Default.Mic else Icons.Default.Audiotrack

    Row(
        modifier = Modifier
            .widthIn(max = 240.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Black.copy(alpha = 0.05f))
            .clickable(enabled = mediaRef.filePath != null) {
                mediaRef.filePath?.let { onFileClick(it, "audio/*") }
            }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SystemMessageColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (mediaRef.filename.startsWith("PTT-", ignoreCase = true)) "Voice message" else "Audio",
            fontSize = 13.sp,
            color = SystemMessageColor
        )
    }
}

@Composable
private fun FileItem(
    mediaRef: MediaReference,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onFileClick: (String, String) -> Unit
) {
    val mimeType = when (mediaRef.mediaType) {
        MediaType.PDF -> "application/pdf"
        MediaType.VCARD -> "text/vcard"
        else -> "*/*"
    }

    Row(
        modifier = Modifier
            .widthIn(max = 240.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Black.copy(alpha = 0.05f))
            .clickable(enabled = mediaRef.filePath != null) {
                mediaRef.filePath?.let { onFileClick(it, mimeType) }
            }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SystemMessageColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = mediaRef.filename,
            fontSize = 13.sp,
            color = SystemMessageColor,
            maxLines = 1
        )
    }
}

@Composable
private fun MediaOmitted() {
    Row(
        modifier = Modifier
            .widthIn(max = 200.dp)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.ImageNotSupported,
            contentDescription = null,
            tint = SystemMessageColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Media not available",
            fontSize = 13.sp,
            color = SystemMessageColor,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
        )
    }
}

@Composable
private fun MediaNotAvailable(filename: String) {
    Row(
        modifier = Modifier.padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.BrokenImage,
            contentDescription = null,
            tint = SystemMessageColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = filename,
            fontSize = 12.sp,
            color = SystemMessageColor
        )
    }
}
