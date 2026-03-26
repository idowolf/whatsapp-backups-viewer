package com.mom.chatviewer.ui.chat

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mom.chatviewer.data.model.ChatFolder
import com.mom.chatviewer.data.model.ChatListItem
import com.mom.chatviewer.ui.fullscreen.FullscreenImageViewer
import com.mom.chatviewer.ui.theme.ChatBackground
import com.mom.chatviewer.ui.theme.DatePillBackground
import com.mom.chatviewer.ui.theme.DatePillText
import com.mom.chatviewer.ui.theme.WhatsAppGreen
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    folder: ChatFolder,
    onBack: () -> Unit,
    viewModel: ChatViewModel = viewModel()
) {
    val chatItems by viewModel.chatItems.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSearchActive by viewModel.isSearchActive.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val currentSearchIndex by viewModel.currentSearchIndex.collectAsState()
    val highlightedMessageIndex by viewModel.highlightedMessageIndex.collectAsState()

    val listState = rememberLazyListState()
    val context = LocalContext.current

    var showDatePicker by remember { mutableStateOf(false) }
    var fullscreenImagePath by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadChat(folder)
    }

    // Scroll to bottom when chat first loads
    LaunchedEffect(chatItems) {
        if (chatItems.isNotEmpty() && isLoading.not()) {
            listState.scrollToItem(chatItems.lastIndex)
        }
    }

    // Scroll to search result or jump-to-date target
    LaunchedEffect(Unit) {
        viewModel.scrollToItem.collect { index ->
            listState.animateScrollToItem(index)
        }
    }

    // Date picker dialog
    if (showDatePicker) {
        val dateRange = viewModel.getAvailableDates()
        if (dateRange != null) {
            JumpToDateDialog(
                minDate = dateRange.first,
                maxDate = dateRange.second,
                onDateSelected = { date -> viewModel.jumpToDate(date) },
                onDismiss = { showDatePicker = false }
            )
        }
    }

    Scaffold(
        topBar = {
            if (isSearchActive) {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { viewModel.setSearchQuery(it) },
                    resultCount = searchResults.size,
                    currentIndex = currentSearchIndex,
                    onPrevious = { viewModel.searchPrevious() },
                    onNext = { viewModel.searchNext() },
                    onClose = { viewModel.toggleSearch() }
                )
            } else {
                TopAppBar(
                    title = {
                        Text(
                            text = folder.displayName,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.toggleSearch() }) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Jump to date",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = WhatsAppGreen,
                        titleContentColor = Color.White
                    )
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(ChatBackground)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    itemsIndexed(
                        items = chatItems,
                        key = { _, item ->
                            when (item) {
                                is ChatListItem.DateHeaderItem -> "date-${item.date}"
                                is ChatListItem.MessageItem -> "msg-${item.message.index}"
                            }
                        },
                        contentType = { _, item ->
                            when (item) {
                                is ChatListItem.DateHeaderItem -> 0
                                is ChatListItem.MessageItem -> {
                                    val media = item.message.mediaRef?.mediaType
                                    when (media) {
                                        null, com.mom.chatviewer.data.model.MediaType.NONE -> 1 // text-only
                                        com.mom.chatviewer.data.model.MediaType.OMITTED -> 1
                                        com.mom.chatviewer.data.model.MediaType.IMAGE -> 2
                                        com.mom.chatviewer.data.model.MediaType.VIDEO -> 3
                                        else -> 4 // audio/file/sticker
                                    }
                                }
                            }
                        }
                    ) { _, item ->
                        when (item) {
                            is ChatListItem.DateHeaderItem -> {
                                DateHeader(formattedDate = item.formattedDate)
                            }
                            is ChatListItem.MessageItem -> {
                                MessageBubble(
                                    message = item.message,
                                    showTail = item.showTail,
                                    isHighlighted = item.message.index == highlightedMessageIndex,
                                    onImageClick = { path -> fullscreenImagePath = path },
                                    onVideoClick = { path -> openFile(context, path, "video/*") },
                                    onFileClick = { path, mime -> openFile(context, path, mime) }
                                )
                            }
                        }
                    }
                }

                // Floating date header
                FloatingDateHeader(listState = listState, chatItems = chatItems)
            }
        }
    }

    // Fullscreen image overlay on top of everything
    if (fullscreenImagePath != null) {
        BackHandler { fullscreenImagePath = null }
        FullscreenImageViewer(
            filePath = fullscreenImagePath!!,
            onDismiss = { fullscreenImagePath = null }
        )
    }
}

@Composable
private fun FloatingDateHeader(
    listState: androidx.compose.foundation.lazy.LazyListState,
    chatItems: List<ChatListItem>
) {
    val currentDate by remember {
        derivedStateOf {
            if (chatItems.isEmpty()) return@derivedStateOf null
            val firstVisible = listState.firstVisibleItemIndex
            // Walk backwards to find the nearest date header
            for (i in firstVisible downTo 0) {
                val item = chatItems.getOrNull(i)
                if (item is ChatListItem.DateHeaderItem) {
                    return@derivedStateOf item.formattedDate
                }
            }
            null
        }
    }

    val isScrolling by remember {
        derivedStateOf { listState.isScrollInProgress }
    }

    AnimatedVisibility(
        visible = isScrolling && currentDate != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = DatePillBackground.copy(alpha = 0.95f),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = currentDate ?: "",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    color = DatePillText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

private fun openFile(context: Context, filePath: String, mimeType: String) {
    try {
        val file = File(filePath)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, null))
    } catch (_: Exception) {
        // No app available to handle this file type
    }
}
