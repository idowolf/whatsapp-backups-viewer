package com.mom.chatviewer.data.model

data class MediaReference(
    val filename: String,
    val mediaType: MediaType,
    val filePath: String?,
    val fileExists: Boolean
)
