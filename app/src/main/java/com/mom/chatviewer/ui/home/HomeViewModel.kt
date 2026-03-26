package com.mom.chatviewer.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mom.chatviewer.data.model.ChatFolder
import com.mom.chatviewer.data.repository.ChatRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val _folders = MutableStateFlow<List<ChatFolder>>(emptyList())
    val folders: StateFlow<List<ChatFolder>> = _folders

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadFolders() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _folders.value = ChatRepository.loadFolders()
            _isLoading.value = false
        }
    }
}
