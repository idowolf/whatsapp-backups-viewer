package com.mom.chatviewer.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mom.chatviewer.data.model.ChatFolder
import com.mom.chatviewer.data.model.ChatListItem
import com.mom.chatviewer.data.model.ChatMessage
import com.mom.chatviewer.data.repository.ChatRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(FlowPreview::class)
class ChatViewModel : ViewModel() {

    private val _chatItems = MutableStateFlow<List<ChatListItem>>(emptyList())
    val chatItems: StateFlow<List<ChatListItem>> = _chatItems

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private var allMessages: List<ChatMessage> = emptyList()
    private var dateIndex: Map<LocalDate, Int> = emptyMap()
    private var messageToItemIndex: Map<Int, Int> = emptyMap()

    // Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _searchResults = MutableStateFlow<List<Int>>(emptyList()) // message indices
    val searchResults: StateFlow<List<Int>> = _searchResults

    private val _currentSearchIndex = MutableStateFlow(-1)
    val currentSearchIndex: StateFlow<Int> = _currentSearchIndex

    private val _isSearchActive = MutableStateFlow(false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive

    private val _highlightedMessageIndex = MutableStateFlow(-1)
    val highlightedMessageIndex: StateFlow<Int> = _highlightedMessageIndex

    // Scroll target
    private val _scrollToItem = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val scrollToItem: SharedFlow<Int> = _scrollToItem

    init {
        viewModelScope.launch(Dispatchers.Default) {
            _searchQuery
                .debounce(300)
                .collect { query ->
                    if (query.length >= 2) {
                        val results = allMessages
                            .filter { it.content.contains(query, ignoreCase = true) }
                            .map { it.index }
                        _searchResults.value = results
                        if (results.isNotEmpty()) {
                            _currentSearchIndex.value = results.size - 1 // Start from latest
                            navigateToCurrentMatch()
                        } else {
                            _currentSearchIndex.value = -1
                            _highlightedMessageIndex.value = -1
                        }
                    } else {
                        _searchResults.value = emptyList()
                        _currentSearchIndex.value = -1
                        _highlightedMessageIndex.value = -1
                    }
                }
        }
    }

    fun loadChat(folder: ChatFolder) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            allMessages = ChatRepository.loadChat(folder)
            val items = ChatRepository.buildChatListItems(allMessages)
            dateIndex = ChatRepository.buildDateIndex(items)
            messageToItemIndex = ChatRepository.buildMessageToItemIndex(items)
            _chatItems.value = items
            _isLoading.value = false
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSearch() {
        _isSearchActive.value = !_isSearchActive.value
        if (!_isSearchActive.value) {
            _searchQuery.value = ""
            _searchResults.value = emptyList()
            _currentSearchIndex.value = -1
            _highlightedMessageIndex.value = -1
        }
    }

    fun searchNext() {
        val results = _searchResults.value
        if (results.isEmpty()) return
        val current = _currentSearchIndex.value
        _currentSearchIndex.value = if (current < results.size - 1) current + 1 else 0
        navigateToCurrentMatch()
    }

    fun searchPrevious() {
        val results = _searchResults.value
        if (results.isEmpty()) return
        val current = _currentSearchIndex.value
        _currentSearchIndex.value = if (current > 0) current - 1 else results.size - 1
        navigateToCurrentMatch()
    }

    private fun navigateToCurrentMatch() {
        val results = _searchResults.value
        val idx = _currentSearchIndex.value
        if (idx < 0 || idx >= results.size) return
        val msgIndex = results[idx]
        _highlightedMessageIndex.value = msgIndex
        val itemIndex = messageToItemIndex[msgIndex] ?: return
        _scrollToItem.tryEmit(itemIndex)
    }

    fun jumpToDate(date: LocalDate) {
        val targetIndex = dateIndex[date]
            ?: dateIndex.keys.filter { it <= date }.maxOrNull()?.let { dateIndex[it] }
            ?: dateIndex.keys.filter { it >= date }.minOrNull()?.let { dateIndex[it] }
            ?: return
        _scrollToItem.tryEmit(targetIndex)
    }

    fun getAvailableDates(): Pair<LocalDate, LocalDate>? {
        val dates = dateIndex.keys
        if (dates.isEmpty()) return null
        return dates.min() to dates.max()
    }
}
