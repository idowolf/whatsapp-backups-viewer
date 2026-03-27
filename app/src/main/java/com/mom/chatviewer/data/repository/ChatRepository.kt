package com.mom.chatviewer.data.repository

import android.os.Environment
import com.mom.chatviewer.data.model.ChatFolder
import com.mom.chatviewer.data.model.ChatListItem
import com.mom.chatviewer.data.model.ChatMessage
import com.mom.chatviewer.data.parser.ChatParser
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object ChatRepository {

    private val BASE_PATH = File(
        Environment.getExternalStorageDirectory(),
        "WhatsappBackups"
    )

    private val DATE_FORMATTER = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.getDefault())

    fun loadFolders(): List<ChatFolder> {
        if (!BASE_PATH.exists() || !BASE_PATH.isDirectory) return emptyList()

        return BASE_PATH.listFiles()
            ?.filter { it.isDirectory }
            ?.mapNotNull { folder ->
                val chatFile = folder.listFiles()?.firstOrNull {
                    it.name.endsWith(".txt") && (
                        it.name.startsWith("WhatsApp Chat with") ||
                        it.name.contains("צ'אט WhatsApp עם")
                    )
                } ?: return@mapNotNull null

                val contactName = ChatParser.extractViewerName(chatFile.name) ?: folder.name

                ChatFolder(
                    displayName = folder.name,
                    path = folder.absolutePath,
                    chatFileName = chatFile.name,
                    contactName = contactName
                )
            }
            ?.sortedBy { it.displayName }
            ?: emptyList()
    }

    fun loadChat(folder: ChatFolder): List<ChatMessage> {
        val folderDir = File(folder.path)
        val chatFile = File(folderDir, folder.chatFileName)
        if (!chatFile.exists()) return emptyList()

        val folderFiles = folderDir.listFiles()
            ?.map { it.name }
            ?.filter { !it.endsWith(".Zone.Identifier") }
            ?.toSet()
            ?: emptySet()

        return ChatParser.parse(chatFile, folder.contactName, folderFiles, folder.path)
    }

    fun buildChatListItems(messages: List<ChatMessage>): List<ChatListItem> {
        if (messages.isEmpty()) return emptyList()

        val items = mutableListOf<ChatListItem>()
        var lastDate: LocalDate? = null

        for (i in messages.indices) {
            val msg = messages[i]
            val msgDate = msg.timestamp.toLocalDate()

            if (msgDate != lastDate) {
                items.add(
                    ChatListItem.DateHeaderItem(
                        date = msgDate,
                        formattedDate = msgDate.format(DATE_FORMATTER)
                    )
                )
                lastDate = msgDate
            }

            val showTail = if (i == 0) true else {
                val prev = messages[i - 1]
                prev.sender != msg.sender || prev.timestamp.toLocalDate() != msgDate
            }

            items.add(ChatListItem.MessageItem(msg, showTail))
        }

        return items
    }

    fun buildDateIndex(items: List<ChatListItem>): Map<LocalDate, Int> {
        return items.mapIndexedNotNull { index, item ->
            if (item is ChatListItem.DateHeaderItem) item.date to index else null
        }.toMap()
    }

    fun buildMessageToItemIndex(items: List<ChatListItem>): Map<Int, Int> {
        return items.mapIndexedNotNull { index, item ->
            if (item is ChatListItem.MessageItem) item.message.index to index else null
        }.toMap()
    }
}
