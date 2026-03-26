package com.mom.chatviewer.data.parser

import com.mom.chatviewer.data.model.MediaReference
import com.mom.chatviewer.data.model.MediaType

object MediaResolver {

    fun resolve(filename: String, folderFiles: Set<String>, folderPath: String): MediaReference {
        val mediaType = classifyFile(filename)
        val exists = folderFiles.contains(filename)
        return MediaReference(
            filename = filename,
            mediaType = mediaType,
            filePath = if (exists) "$folderPath/$filename" else null,
            fileExists = exists
        )
    }

    fun classifyFile(filename: String): MediaType {
        val lower = filename.lowercase()
        return when {
            lower.startsWith("img-") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") -> MediaType.IMAGE
            lower.startsWith("vid-") || lower.endsWith(".mp4") || lower.endsWith(".3gp") -> MediaType.VIDEO
            lower.startsWith("ptt-") || lower.startsWith("aud-") || lower.endsWith(".opus") || lower.endsWith(".mp3") || lower.endsWith(".m4a") -> MediaType.AUDIO
            lower.startsWith("stk-") || lower.endsWith(".webp") -> MediaType.STICKER
            lower.endsWith(".pdf") -> MediaType.PDF
            lower.endsWith(".vcf") -> MediaType.VCARD
            else -> MediaType.NONE
        }
    }
}
