package com.mom.chatviewer.data.model

import java.time.LocalDate

sealed class ChatListItem {
    data class DateHeaderItem(val date: LocalDate, val formattedDate: String) : ChatListItem()
    data class MessageItem(val message: ChatMessage, val showTail: Boolean) : ChatListItem()
}
