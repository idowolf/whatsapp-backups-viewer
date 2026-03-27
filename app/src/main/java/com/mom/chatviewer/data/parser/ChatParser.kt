package com.mom.chatviewer.data.parser

import com.mom.chatviewer.data.model.ChatMessage
import com.mom.chatviewer.data.model.MediaReference
import com.mom.chatviewer.data.model.MediaType
import java.io.BufferedReader
import java.io.File
import java.io.FileInputStream
import java.io.InputStreamReader
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object ChatParser {

    private val MESSAGE_REGEX = Regex("""^(\d{1,2}[./]\d{1,2}[./]\d{2,4}), (\d{2}:\d{2}) - (.+?): (.*)$""")
    private val SYSTEM_REGEX = Regex("""^(\d{1,2}[./]\d{1,2}[./]\d{2,4}), (\d{2}:\d{2}) - (.+)$""")
    private val FILE_ATTACHED_REGEX = Regex("""^(.+) \(file attached\)$""")
    private val VIEWER_NAME_REGEX = Regex("""(?:WhatsApp Chat with|צ'אט WhatsApp עם)\s+(.+)\.txt""")

    fun extractViewerName(chatFileName: String): String? {
        return VIEWER_NAME_REGEX.find(chatFileName)?.groupValues?.get(1)
    }

    fun parse(
        chatFile: File,
        viewerName: String,
        folderFiles: Set<String>,
        folderPath: String
    ): List<ChatMessage> {
        val messages = mutableListOf<ChatMessage>()
        var currentSender: String? = null
        var currentContent: StringBuilder? = null
        var currentTimestamp: LocalDateTime? = null
        var currentIsSystem = false
        var currentMediaRef: MediaReference? = null
        var messageIndex = 0

        fun finalizeCurrentMessage() {
            if (currentTimestamp != null && currentContent != null) {
                val sender = currentSender ?: ""
                messages.add(
                    ChatMessage(
                        index = messageIndex++,
                        timestamp = currentTimestamp!!,
                        sender = sender,
                        content = currentContent.toString(),
                        mediaRef = currentMediaRef,
                        isFromViewer = sender.equals(viewerName, ignoreCase = true),
                        isSystemMessage = currentIsSystem
                    )
                )
            }
        }

        BufferedReader(InputStreamReader(FileInputStream(chatFile), Charsets.UTF_8)).use { reader ->
            reader.forEachLine { line ->
                val msgMatch = MESSAGE_REGEX.find(line)
                if (msgMatch != null) {
                    finalizeCurrentMessage()

                    val datePart = msgMatch.groupValues[1]
                    val timePart = msgMatch.groupValues[2]
                    currentSender = msgMatch.groupValues[3]
                    val content = msgMatch.groupValues[4]
                    currentTimestamp = parseDateTime(datePart, timePart)
                    currentIsSystem = false

                    currentMediaRef = resolveMedia(content, folderFiles, folderPath)
                    currentContent = StringBuilder(
                        if (currentMediaRef != null && currentMediaRef!!.mediaType != MediaType.OMITTED) {
                            "" // Media message — don't show filename as text
                        } else {
                            content
                        }
                    )
                } else {
                    val sysMatch = SYSTEM_REGEX.find(line)
                    if (sysMatch != null) {
                        finalizeCurrentMessage()

                        val datePart = sysMatch.groupValues[1]
                        val timePart = sysMatch.groupValues[2]
                        val content = sysMatch.groupValues[3]
                        currentTimestamp = parseDateTime(datePart, timePart)
                        currentSender = null
                        currentContent = StringBuilder(content)
                        currentIsSystem = true
                        currentMediaRef = null
                    } else if (currentContent != null) {
                        currentContent!!.append("\n").append(line)
                    }
                }
            }
        }
        finalizeCurrentMessage()

        return messages
    }

    private fun resolveMedia(
        content: String,
        folderFiles: Set<String>,
        folderPath: String
    ): MediaReference? {
        if (content == "<Media omitted>") {
            return MediaReference("<Media omitted>", MediaType.OMITTED, null, false)
        }

        val attachMatch = FILE_ATTACHED_REGEX.find(content)
        if (attachMatch != null) {
            val filename = attachMatch.groupValues[1].trim()
            return MediaResolver.resolve(filename, folderFiles, folderPath)
        }

        return null
    }

    private fun parseDateTime(datePart: String, timePart: String): LocalDateTime {
        val parts = datePart.split("/", ".")
        val isHebrew = datePart.contains(".")
        val day: Int
        val month: Int
        if (isHebrew) {
            day = parts[0].toInt()
            month = parts[1].toInt()
        } else {
            month = parts[0].toInt()
            day = parts[1].toInt()
        }
        val yearRaw = parts[2].toInt()
        val year = when {
            yearRaw >= 2000 -> yearRaw
            yearRaw >= 70 -> 1900 + yearRaw
            else -> 2000 + yearRaw
        }

        val timeParts = timePart.split(":")
        val hour = timeParts[0].toInt()
        val minute = timeParts[1].toInt()

        return LocalDateTime.of(year, month, day, hour, minute)
    }
}
