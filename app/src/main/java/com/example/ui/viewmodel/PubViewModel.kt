package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Comment
import com.example.data.Message
import com.example.data.Patron
import com.example.data.Post
import com.example.data.PubRepository
import com.example.data.Topic
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class PubTab {
    COUNTER,   // Direct 1-on-1 chats and patrons directory
    BOARD,     // Public Post Sharing Board (text, photos, URLs, links)
    ROOMS      // Tables/Rooms (public group discussions)
}

data class PubUiState(
    val activeTab: PubTab = PubTab.BOARD,
    val patrons: List<Patron> = emptyList(),
    val topics: List<Topic> = emptyList(),
    val posts: List<Post> = emptyList(),
    val activeCategoryFilter: String = "All", // "All", "Science", "Society", "Life", "Sex", "Banter"
    
    // Direct DM Details
    val activeDmPatron: Patron? = null,
    val dmMessages: List<Message> = emptyList(),
    
    // Board Post Detail (Comments dialog/screen)
    val selectedPost: Post? = null,
    val selectedPostComments: List<Comment> = emptyList(),
    
    // Group Chat Details
    val activeGroupTopic: Topic? = null,
    val groupMessages: List<Message> = emptyList(),
    
    // Indicators
    val isDbInitializing: Boolean = true,
    val typingPatrons: Map<String, Boolean> = emptyMap() // Map of [chatRoomId -> IsTyping]
)

class PubViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = PubRepository(database)

    private val _uiState = MutableStateFlow(PubUiState())
    val uiState: StateFlow<PubUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(isDbInitializing = true) }
            repository.initDatabase()
            _uiState.update { it.copy(isDbInitializing = false) }

            // Launch observations
            launch {
                repository.allPatrons.collect { list ->
                    _uiState.update { it.copy(patrons = list) }
                }
            }
            launch {
                repository.allTopics.collect { list ->
                    _uiState.update { it.copy(topics = list) }
                }
            }
            launch {
                repository.allPosts.collect { list ->
                    _uiState.update { it.copy(posts = list) }
                }
            }
        }
    }

    fun selectTab(tab: PubTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setCategoryFilter(category: String) {
        _uiState.update { it.copy(activeCategoryFilter = category) }
    }

    // DIRECT MESSAGING (DM) METHODS

    fun openDmWithPatron(patron: Patron) {
        val roomId = "dm_${patron.id}"
        _uiState.update { it.copy(activeDmPatron = patron) }
        
        viewModelScope.launch {
            repository.markRoomAsRead(roomId)
            repository.getMessagesForRoom(roomId).collect { msgs ->
                // Ensure the collected messages are still relevant to the currently opened DM
                if (_uiState.value.activeDmPatron?.id == patron.id) {
                    _uiState.update { it.copy(dmMessages = msgs) }
                }
            }
        }
    }

    fun closeDm() {
        _uiState.update { it.copy(activeDmPatron = null, dmMessages = emptyList()) }
    }

    fun sendDirectMessage(text: String) {
        val patron = _uiState.value.activeDmPatron ?: return
        if (text.isBlank()) return
        
        val roomId = "dm_${patron.id}"
        viewModelScope.launch {
            // Optimistic typing indicator setup
            _uiState.update { state ->
                state.copy(typingPatrons = state.typingPatrons + (roomId to true))
            }
            
            repository.sendMessage(roomId, text, isGroupChat = false)
            
            // Turn off typing indicator after response is delivered
            launch {
                delayAndStopTyping(roomId, 1600)
            }
        }
    }

    // PUBLIC BOARDS (POST & COMMENTS) METHODS

    fun viewPostDetails(post: Post) {
        _uiState.update { it.copy(selectedPost = post) }
        
        viewModelScope.launch {
            repository.getCommentsForPost(post.id).collect { comments ->
                if (_uiState.value.selectedPost?.id == post.id) {
                    _uiState.update { it.copy(selectedPostComments = comments) }
                }
            }
        }
    }

    fun closePostDetails() {
        _uiState.update { it.copy(selectedPost = null, selectedPostComments = emptyList()) }
    }

    fun supportPost(postId: Int) {
        viewModelScope.launch {
            repository.likePost(postId)
            // Sync current detail card
            val currentSelect = _uiState.value.selectedPost
            if (currentSelect != null && currentSelect.id == postId) {
                val updated = database.postDao().getPostById(postId)
                if (updated != null) {
                    _uiState.update { it.copy(selectedPost = updated) }
                }
            }
        }
    }

    fun sharePublishPost(topicId: String?, type: String, title: String, content: String, mediaUrl: String?, linkUrl: String?) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            repository.insertNewPost(topicId, type, title, content, mediaUrl, linkUrl)
        }
    }

    fun addCommentToPost(content: String) {
        val post = _uiState.value.selectedPost ?: return
        if (content.isBlank()) return
        
        viewModelScope.launch {
            repository.addCommentToPost(post.id, content)
        }
    }

    // TOPIC ROOMS (GROUP CHATS) METHODS

    fun joinGroupTopicRoom(topic: Topic) {
        val roomId = "group_${topic.id}"
        _uiState.update { it.copy(activeGroupTopic = topic) }

        viewModelScope.launch {
            repository.markRoomAsRead(roomId)
            repository.getMessagesForRoom(roomId).collect { msgs ->
                if (_uiState.value.activeGroupTopic?.id == topic.id) {
                    _uiState.update { it.copy(groupMessages = msgs) }
                }
            }
        }
    }

    fun leaveGroupTopicRoom() {
        _uiState.update { it.copy(activeGroupTopic = null, groupMessages = emptyList()) }
    }

    fun sendGroupRoomMessage(text: String) {
        val topic = _uiState.value.activeGroupTopic ?: return
        if (text.isBlank()) return
        
        val roomId = "group_${topic.id}"
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(typingPatrons = state.typingPatrons + (roomId to true))
            }
            
            repository.sendMessage(roomId, text, isGroupChat = true)
            
            launch {
                delayAndStopTyping(roomId, 2600)
            }
        }
    }

    fun startCustomTopic(title: String, description: String, category: String) {
        if (title.isBlank() || description.isBlank()) return
        viewModelScope.launch {
            repository.createNewTopic(title, description, category)
        }
    }

    // HELPER DELAYS FOR EMULATING PATRON ENGAGEMENT

    private suspend fun delayAndStopTyping(roomId: String, ms: Long) {
        kotlinx.coroutines.delay(ms)
        _uiState.update { state ->
            state.copy(typingPatrons = state.typingPatrons + (roomId to false))
        }
    }
}

class PubViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PubViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PubViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
