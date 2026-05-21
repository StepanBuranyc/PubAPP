package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.PubViewModel
import com.example.ui.viewmodel.PubViewModelFactory

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: PubViewModel = viewModel(
          factory = PubViewModelFactory(application)
        )
        val uiState by viewModel.uiState.collectAsState()

        if (uiState.isDbInitializing) {
          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              CircularProgressIndicator()
              Text(
                text = "Opening the virtual pub doors...",
                modifier = Modifier.padding(top = 12.dp)
              )
            }
          }
        } else {
          // Adaptive State Router
          when {
            uiState.activeDmPatron != null -> {
              val patron = uiState.activeDmPatron!!
              InteractiveChatScreen(
                title = patron.name,
                avatarUrl = patron.avatarUrl,
                accentColor = patron.tableColor,
                messages = uiState.dmMessages,
                typingIndicatorActive = uiState.typingPatrons["dm_${patron.id}"] == true,
                onBack = { viewModel.closeDm() },
                onSendMessage = { text -> viewModel.sendDirectMessage(text) }
              )
            }
            uiState.activeGroupTopic != null -> {
              val topic = uiState.activeGroupTopic!!
              InteractiveChatScreen(
                title = "Table: ${topic.title}",
                avatarUrl = null,
                accentColor = 0xFF5D6B5A, // PubGlowAmber (Sage Green)
                messages = uiState.groupMessages,
                typingIndicatorActive = uiState.typingPatrons["group_${topic.id}"] == true,
                onBack = { viewModel.leaveGroupTopicRoom() },
                onSendMessage = { text -> viewModel.sendGroupRoomMessage(text) }
              )
            }
            else -> {
              Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = { PubHeader(uiState = uiState) }
              ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                  PubMainContent(
                    uiState = uiState,
                    onTabSelected = { tab -> viewModel.selectTab(tab) },
                    onCategorySelected = { cat -> viewModel.setCategoryFilter(cat) },
                    onPatronSelected = { patron -> viewModel.openDmWithPatron(patron) },
                    onJoinRoom = { topic -> viewModel.joinGroupTopicRoom(topic) },
                    onViewPost = { post -> viewModel.viewPostDetails(post) },
                    onLikePost = { postId -> viewModel.supportPost(postId) },
                    onAddPost = { topicId, type, title, content, mediaUrl, linkUrl ->
                      viewModel.sharePublishPost(topicId, type, title, content, mediaUrl, linkUrl)
                    },
                    onAddTopic = { title, desc, cat -> viewModel.startCustomTopic(title, desc, cat) }
                  )
                }
              }

              // Comments Layer Overlay Sheet
              if (uiState.selectedPost != null) {
                PostDetailsDialog(
                  post = uiState.selectedPost!!,
                  comments = uiState.selectedPostComments,
                  onDismiss = { viewModel.closePostDetails() },
                  onLike = { viewModel.supportPost(uiState.selectedPost!!.id) },
                  onAddComment = { content -> viewModel.addCommentToPost(content) }
                )
              }
            }
          }
        }
      }
    }
  }
}
