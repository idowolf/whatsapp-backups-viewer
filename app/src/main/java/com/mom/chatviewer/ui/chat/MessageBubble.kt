package com.mom.chatviewer.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mom.chatviewer.data.model.ChatMessage
import com.mom.chatviewer.data.model.MediaType
import com.mom.chatviewer.ui.theme.*
import com.mom.chatviewer.util.detectLayoutDirection
import com.mom.chatviewer.util.detectTextDirection
import java.time.format.DateTimeFormatter

private val TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun MessageBubble(
    message: ChatMessage,
    showTail: Boolean,
    isHighlighted: Boolean,
    onImageClick: (String) -> Unit,
    onVideoClick: (String) -> Unit,
    onFileClick: (String, String) -> Unit
) {
    if (message.isSystemMessage) {
        SystemMessage(message)
        return
    }

    val isFromViewer = message.isFromViewer
    val bubbleColor = if (isFromViewer) SentBubble else ReceivedBubble
    val highlightColor = if (isHighlighted) SearchHighlight.copy(alpha = 0.5f) else Color.Transparent
    val alignment = if (isFromViewer) Arrangement.End else Arrangement.Start

    val shape = if (isFromViewer) {
        RoundedCornerShape(
            topStart = 8.dp,
            topEnd = if (showTail) 0.dp else 8.dp,
            bottomStart = 8.dp,
            bottomEnd = 8.dp
        )
    } else {
        RoundedCornerShape(
            topStart = if (showTail) 0.dp else 8.dp,
            topEnd = 8.dp,
            bottomStart = 8.dp,
            bottomEnd = 8.dp
        )
    }

    val textDirection = remember(message.content) {
        if (message.content.isNotBlank()) detectTextDirection(message.content) else TextDirection.Ltr
    }
    val layoutDirection = remember(message.content) {
        if (message.content.isNotBlank()) detectLayoutDirection(message.content) else androidx.compose.ui.unit.LayoutDirection.Ltr
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = if (isFromViewer) 60.dp else 4.dp,
                end = if (isFromViewer) 4.dp else 60.dp,
                top = if (showTail) 4.dp else 1.dp,
                bottom = 1.dp
            ),
        horizontalArrangement = alignment
    ) {
        Surface(
            shape = shape,
            color = bubbleColor,
            shadowElevation = 0.5.dp
        ) {
            Column(
                modifier = Modifier
                    .background(highlightColor)
                    .padding(
                        start = 8.dp,
                        end = 8.dp,
                        top = 4.dp,
                        bottom = 4.dp
                    )
                    .widthIn(min = 80.dp)
            ) {
                // Media content
                val mediaRef = message.mediaRef
                if (mediaRef != null) {
                    MediaThumbnail(
                        mediaRef = mediaRef,
                        onImageClick = onImageClick,
                        onVideoClick = onVideoClick,
                        onFileClick = onFileClick
                    )
                }

                // Text content with per-message RTL/LTR detection
                if (message.content.isNotBlank()) {
                    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                        Text(
                            text = buildAnnotatedString {
                                pushStyle(ParagraphStyle(textDirection = textDirection))
                                append(message.content)
                                pop()
                            },
                            fontSize = 15.sp,
                            color = Color.Black,
                            modifier = Modifier.padding(top = if (mediaRef != null) 4.dp else 0.dp)
                        )
                    }
                }

                // Timestamp
                Text(
                    text = message.timestamp.format(TIME_FORMATTER),
                    fontSize = 11.sp,
                    color = MessageTimestamp,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
private fun SystemMessage(message: ChatMessage) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = DatePillBackground
        ) {
            Text(
                text = message.content,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                color = SystemMessageColor,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
