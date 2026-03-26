package com.mom.chatviewer.data.model

import java.time.LocalDateTime

data class ChatMessage(
    val index: Int,
    val timestamp: LocalDateTime,
    val sender: String,
    val content: String,
    val mediaRef: MediaReference?,
    val isFromViewer: Boolean,
    val isSystemMessage: Boolean
)
