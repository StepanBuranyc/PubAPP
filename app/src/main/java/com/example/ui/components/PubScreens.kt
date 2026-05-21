package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.Comment
import com.example.data.GeminiClient
import com.example.data.Message
import com.example.data.Patron
import com.example.data.Post
import com.example.data.Topic
import com.example.ui.theme.*
import com.example.ui.viewmodel.PubTab
import com.example.ui.viewmodel.PubUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Presets representing gorgeous Unsplash background pictures for newly shared posts to make mock photo uploads amazing!
val PHOTO_PRESETS = listOf(
    "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=600" to "Cozy Pub Lights",
    "https://images.unsplash.com/photo-1485827404703-89b55fcc595e?w=600" to "Robot Friend AI",
    "https://images.unsplash.com/photo-1507679799987-c73779587ccf?w=600" to "Jazz Retro Sax",
    "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=600" to "Vibrant Star Nebula",
    "https://images.unsplash.com/photo-1529156069898-49953e39b3ac?w=600" to "Friends Laughing Together",
    "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?w=600" to "Quiet Midnight Yoga"
)

@Composable
fun PubHeader(uiState: PubUiState) {
    val isGeminiAvailable = remember { GeminiClient.isApiKeyAvailable() }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        colors = CardDefaults.cardColors(containerColor = PubDarkWood),
        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "PubApp",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = PubGlowAmber,
                            letterSpacing = 1.sp
                        )
                    )
                    Text(
                        text = "Alone in the mass, together at the bar ☕🍻",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = PubTextMuted,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
                
                // Status Beacon
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PubCharcoal,
                    border = BorderStroke(1.dp, if (isGeminiAvailable) PubSageTeal else PubSoftBronze),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isGeminiAvailable) PubSageTeal else PubSoftBronze)
                        )
                        Text(
                            text = if (isGeminiAvailable) "AI Bar Active" else "Offline Bar",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isGeminiAvailable) PubSageTeal else PubTextMuted,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}

// MAIN CONTENT SPLITTER
@Composable
fun PubMainContent(
    uiState: PubUiState,
    onTabSelected: (PubTab) -> Unit,
    onCategorySelected: (String) -> Unit,
    onPatronSelected: (Patron) -> Unit,
    onJoinRoom: (Topic) -> Unit,
    onViewPost: (Post) -> Unit,
    onLikePost: (Int) -> Unit,
    onAddPost: (topicId: String?, type: String, title: String, content: String, mediaUrl: String?, linkUrl: String?) -> Unit,
    onAddTopic: (title: String, description: String, category: String) -> Unit
) {
    var showCreatePostDialog by remember { mutableStateOf(false) }
    var showCreateTopicDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = PubCharcoal,
        bottomBar = {
            NavigationBar(
                containerColor = PubDarkWood,
                tonalElevation = 8.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                NavigationBarItem(
                    selected = uiState.activeTab == PubTab.BOARD,
                    onClick = { onTabSelected(PubTab.BOARD) },
                    icon = { Icon(Icons.Default.List, contentDescription = "Noticeboard") },
                    label = { Text("Noticeboard") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PubCharcoal,
                        selectedTextColor = PubGlowAmber,
                        indicatorColor = PubGlowAmber,
                        unselectedIconColor = PubTextMuted,
                        unselectedTextColor = PubTextMuted
                    )
                )
                NavigationBarItem(
                    selected = uiState.activeTab == PubTab.COUNTER,
                    onClick = { onTabSelected(PubTab.COUNTER) },
                    icon = { Icon(Icons.Default.Person, contentDescription = "The Counter") },
                    label = { Text("Counter") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PubCharcoal,
                        selectedTextColor = PubGlowAmber,
                        indicatorColor = PubGlowAmber,
                        unselectedIconColor = PubTextMuted,
                        unselectedTextColor = PubTextMuted
                    )
                )
                NavigationBarItem(
                    selected = uiState.activeTab == PubTab.ROOMS,
                    onClick = { onTabSelected(PubTab.ROOMS) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Active Tables") },
                    label = { Text("Tables") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PubCharcoal,
                        selectedTextColor = PubGlowAmber,
                        indicatorColor = PubGlowAmber,
                        unselectedIconColor = PubTextMuted,
                        unselectedTextColor = PubTextMuted
                    )
                )
            }
        },
        floatingActionButton = {
            if (uiState.activeTab == PubTab.BOARD) {
                FloatingActionButton(
                    onClick = { showCreatePostDialog = true },
                    containerColor = PubGlowAmber,
                    contentColor = PubCharcoal,
                    modifier = Modifier.testTag("floating_add_post")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Publish Post")
                }
            } else if (uiState.activeTab == PubTab.ROOMS) {
                FloatingActionButton(
                    onClick = { showCreateTopicDialog = true },
                    containerColor = PubGlowAmber,
                    contentColor = PubCharcoal,
                    modifier = Modifier.testTag("floating_add_topic")
                ) {
                    Icon(Icons.Default.Create, contentDescription = "Start Table")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.activeTab) {
                PubTab.BOARD -> {
                    BoardScreen(
                        uiState = uiState,
                        onCategorySelected = onCategorySelected,
                        onViewPost = onViewPost,
                        onLikePost = onLikePost
                    )
                }
                PubTab.COUNTER -> {
                    CounterScreen(
                        uiState = uiState,
                        onPatronSelected = onPatronSelected
                    )
                }
                PubTab.ROOMS -> {
                    RoomsScreen(
                        uiState = uiState,
                        onJoinRoom = onJoinRoom
                    )
                }
            }
        }
    }

    // CREATE DIALOGS
    if (showCreatePostDialog) {
        CreatePostDialog(
            topics = uiState.topics,
            onDismiss = { showCreatePostDialog = false },
            onSubmit = { topicId, type, title, content, mediaUrl, linkUrl ->
                onAddPost(topicId, type, title, content, mediaUrl, linkUrl)
                showCreatePostDialog = false
            }
        )
    }

    if (showCreateTopicDialog) {
        CreateTopicDialog(
            onDismiss = { showCreateTopicDialog = false },
            onSubmit = { title, desc, cat ->
                onAddTopic(title, desc, cat)
                showCreateTopicDialog = false
            }
        )
    }
}

// NOTICEBOARD SCREEN (FEED OF POSTS)
@Composable
fun BoardScreen(
    uiState: PubUiState,
    onCategorySelected: (String) -> Unit,
    onViewPost: (Post) -> Unit,
    onLikePost: (Int) -> Unit
) {
    val categories = listOf("All", "Life", "Science", "Society", "Sex", "Banter")

    Column(modifier = Modifier.fillMaxSize()) {
        // Horizontal Topic Categories Filter
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 16.dp)
        ) {
            items(categories) { category ->
                val isSelected = uiState.activeCategoryFilter == category
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) PubGlowAmber else PubCardBackground,
                    border = BorderStroke(1.dp, if (isSelected) PubGlowAmber else PubMediumWood),
                    modifier = Modifier.clickable { onCategorySelected(category) },
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (isSelected) PubCharcoal else PubTextLight,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Filtering posts
        val filteredPosts = remember(uiState.posts, uiState.activeCategoryFilter, uiState.topics) {
            if (uiState.activeCategoryFilter == "All") {
                uiState.posts
            } else {
                uiState.posts.filter { post ->
                    val matchedTopic = uiState.topics.firstOrNull { it.id == post.topicId }
                    matchedTopic?.category == uiState.activeCategoryFilter
                }
            }
        }

        if (filteredPosts.isEmpty()) {
            EmptyStatePlaceholder(
                title = "Board is Quiet Tonight",
                subtitle = "Be the first to share a warm prompt, a nice photo, or an interesting URL link!"
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("board_posts_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredPosts, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        topics = uiState.topics,
                        onViewClicked = { onViewPost(post) },
                        onLikeClicked = { onLikePost(post.id) }
                    )
                }
            }
        }
    }
}

// SINGLE POST CARD COMPONENT
@Composable
fun PostCard(
    post: Post,
    topics: List<Topic>,
    onViewClicked: () -> Unit,
    onLikeClicked: () -> Unit
) {
    val localContext = LocalContext.current
    val topic = remember(topics, post.topicId) { topics.firstOrNull { it.id == post.topicId } }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewClicked() }
            .testTag("post_card_${post.id}"),
        colors = CardDefaults.cardColors(containerColor = PubCardBackground),
        border = BorderStroke(1.dp, PubMediumWood),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header information
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = post.authorAvatarUrl,
                    contentDescription = "Avatar of ${post.authorName}",
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .border(1.dp, PubSoftBronze, CircleShape),
                    contentScale = ContentScale.Crop
                )
                
                Spacer(modifier = Modifier.width(10.dp))
                
                Column {
                    Text(
                        post.authorName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = PubTextLight
                        )
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (post.authorId == "you") "User (You)" else "Patron Friend",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PubSoftBronze,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        if (topic != null) {
                            Text(
                                text = "•  ${topic.title}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall.copy(color = PubSageTeal)
                            )
                        }
                    }
                }
            }

            // Post content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
            ) {
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = PubGlowAmber
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.bodyMedium.copy(color = PubTextLight),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Photo Preview if type is PHOTO
            if (post.type == "PHOTO" && !post.mediaUrl.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                AsyncImage(
                    model = post.mediaUrl,
                    contentDescription = "Post photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 0.dp, bottomEnd = 0.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            // URL resources attachments if type is LINK
            if (post.type == "LINK" && !post.linkUrl.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = PubDarkWood,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, PubMediumWood)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(post.linkUrl))
                                    localContext.startActivity(intent)
                                } catch (e: Exception) {
                                    // Fail gracefully
                                }
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share, 
                            contentDescription = "Link Attachment",
                            tint = PubGlowAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "External Reference Link",
                                style = MaterialTheme.typography.labelSmall.copy(color = PubTextMuted)
                            )
                            Text(
                                post.linkUrl,
                                style = MaterialTheme.typography.bodySmall.copy(color = PubSoftBronze, fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action counts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Like / Support
                Row(
                    modifier = Modifier
                        .clickable { onLikeClicked() }
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (post.hasLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like Post",
                        tint = if (post.hasLiked) PubWarmRose else PubTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = post.likesCount.toString(),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (post.hasLiked) PubWarmRose else PubTextMuted,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // Comment list
                Row(
                    modifier = Modifier
                        .clickable { onViewClicked() }
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Comments",
                        tint = PubTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = post.commentCount.toString(),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = PubTextMuted,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

// DIRECT CHAT & PATRONS DIRECTORY SCREEN
@Composable
fun CounterScreen(
    uiState: PubUiState,
    onPatronSelected: (Patron) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        
        // Horizontal Patron List (Online shelter patrons)
        Text(
            text = "Active Patrons at the Bar Counter",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                color = PubSoftBronze
            ),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(uiState.patrons) { patron ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onPatronSelected(patron) }
                        .width(68.dp)
                        .testTag("bar_patron_avatar_${patron.id}")
                ) {
                    Box(modifier = Modifier.size(56.dp)) {
                        AsyncImage(
                            model = patron.avatarUrl,
                            contentDescription = patron.name,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .border(2.dp, Color(patron.tableColor), CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        // Online indicator dot
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(PubSageTeal)
                                .border(2.dp, PubCharcoal, CircleShape)
                                .align(Alignment.BottomEnd)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = patron.name.substringAfter("Dr. "),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PubTextLight,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = patron.interestCategory,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PubTextMuted,
                            fontSize = 8.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        HorizontalDivider(
            color = PubMediumWood,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
        )

        // General Patron Bio Directory list
        Text(
            text = "Pull Up a Chair & Discuss With Someone",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = PubGlowAmber
            ),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.patrons) { patron ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPatronSelected(patron) }
                        .testTag("patron_directory_card_${patron.id}"),
                    colors = CardDefaults.cardColors(containerColor = PubCardBackground),
                    border = BorderStroke(1.dp, PubMediumWood)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = patron.avatarUrl,
                            contentDescription = patron.name,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, Color(patron.tableColor), CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                patron.name,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = PubTextLight
                                )
                            )
                            Text(
                                patron.bio,
                                style = MaterialTheme.typography.bodySmall.copy(color = PubTextMuted),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(patron.tableColor).copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = patron.interestCategory.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color(patron.tableColor),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// TABLES / ACTIVE ROOMS SCREEN
@Composable
fun RoomsScreen(
    uiState: PubUiState,
    onJoinRoom: (Topic) -> Unit
) {
    if (uiState.topics.isEmpty()) {
        EmptyStatePlaceholder(
            title = "No Tables are Busy",
            subtitle = "Start a fresh table topic and let other patrons sit down!"
        )
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Active Group Discussion Tables",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = PubGlowAmber
                ),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
            )
            Text(
                text = "Select a table to discuss science, society, intimacy, or banter with everyone.",
                style = MaterialTheme.typography.bodySmall.copy(color = PubTextMuted),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(uiState.topics) { topic ->
                    val creator = remember(uiState.patrons, topic.creatorId) {
                        uiState.patrons.firstOrNull { it.id == topic.creatorId }
                    }
                    val tableColor = creator?.tableColor ?: 0xFFB18956

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onJoinRoom(topic) }
                            .testTag("topic_table_${topic.id}"),
                        colors = CardDefaults.cardColors(containerColor = PubCardBackground),
                        border = BorderStroke(1.5.dp, Color(tableColor).copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(tableColor).copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = topic.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color(tableColor),
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                
                                if (creator != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Created by ${creator.name.substringAfter("Dr. ")}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = PubTextMuted)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        AsyncImage(
                                            model = creator.avatarUrl,
                                            contentDescription = creator.name,
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = topic.title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = PubTextLight
                                )
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = topic.description,
                                style = MaterialTheme.typography.bodyMedium.copy(color = PubTextMuted)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = { onJoinRoom(topic) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(tableColor),
                                    contentColor = PubCharcoal
                                )
                            ) {
                                Icon(Icons.Default.Home, contentDescription = "Pull Up Stool")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Pull Up a Stool",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// CHAT SCREEN COMPONENT (For both DM and Group Chats)
@Composable
fun InteractiveChatScreen(
    title: String,
    avatarUrl: String?,
    accentColor: Long,
    messages: List<Message>,
    typingIndicatorActive: Boolean,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    var textState by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Scroll to the latest messages
    LaunchedEffect(messages.size, typingIndicatorActive) {
        if (messages.isNotEmpty()) {
            delay(100)
            listState.animateScrollToItem(messages.size)
        }
    }

    Scaffold(
        containerColor = PubCharcoal,
        topBar = {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PubDarkWood),
                shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = "Back",
                            tint = PubTextLight
                        )
                    }
                    
                    if (!avatarUrl.isNullOrEmpty()) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = title,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, Color(accentColor), CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = PubTextLight
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (typingIndicatorActive) "patron is thinking..." else "online at the bar",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (typingIndicatorActive) PubSageTeal else PubTextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(messages) { msg ->
                    val isYou = msg.senderId == "you"
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isYou) Arrangement.End else Arrangement.Start
                    ) {
                        if (!isYou) {
                            AsyncImage(
                                model = msg.senderAvatarUrl,
                                contentDescription = msg.senderName,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        
                        Column(
                            horizontalAlignment = if (isYou) Alignment.End else Alignment.Start
                        ) {
                            if (!isYou) {
                                Text(
                                    text = msg.senderName.substringAfter("Dr. "),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = PubTextMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                            }
                            
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = if (isYou) 12.dp else 4.dp,
                                    topEnd = if (isYou) 4.dp else 12.dp,
                                    bottomStart = 12.dp,
                                    bottomEnd = 12.dp
                                ),
                                color = if (isYou) Color(accentColor) else PubCardBackground,
                                border = if (isYou) null else BorderStroke(1.dp, PubMediumWood)
                            ) {
                                Text(
                                    text = msg.text,
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (isYou) PubCharcoal else PubTextLight
                                    )
                                )
                            }
                        }
                    }
                }

                // Patron typing indicators
                if (typingIndicatorActive) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 40.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(PubSageTeal)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Patron typing a cozy response...",
                                style = MaterialTheme.typography.bodySmall.copy(color = PubSageTeal)
                            )
                        }
                    }
                }
            }

            // Message box input row
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PubDarkWood,
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = textState,
                        onValueChange = { textState = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_text_field"),
                        placeholder = { Text("Draft your message...", color = PubTextMuted) },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            if (textState.isNotBlank()) {
                                onSendMessage(textState)
                                textState = ""
                            }
                        }),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = PubCharcoal,
                            unfocusedContainerColor = PubCharcoal,
                            focusedTextColor = PubTextLight,
                            unfocusedTextColor = PubTextLight,
                            focusedIndicatorColor = PubGlowAmber,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    IconButton(
                        onClick = {
                            if (textState.isNotBlank()) {
                                onSendMessage(textState)
                                textState = ""
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color(accentColor),
                            contentColor = PubCharcoal
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                    }
                }
            }
        }
    }
}

// POST DETAIL DIALOG WITH COMMEN BOARD
@Composable
fun PostDetailsDialog(
    post: Post,
    comments: List<Comment>,
    onDismiss: () -> Unit,
    onLike: () -> Unit,
    onAddComment: (String) -> Unit
) {
    var descText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            color = PubCharcoal,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, PubMediumWood)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header of comment panel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PubDarkWood)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Sharing Deck",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = PubGlowAmber
                        )
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = PubTextLight)
                    }
                }

                // Post Body & Comment feed
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            colors = CardDefaults.cardColors(containerColor = PubDarkWood)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(
                                        model = post.authorAvatarUrl,
                                        contentDescription = post.authorName,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            post.authorName,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = PubTextLight)
                                        )
                                        Text(
                                            post.createdAt.toString(), // Simplified timestamp or label
                                            style = MaterialTheme.typography.labelSmall.copy(color = PubTextMuted)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    post.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PubGlowAmber)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    post.content,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = PubTextLight)
                                )
                                
                                if (post.type == "PHOTO" && !post.mediaUrl.isNullOrEmpty()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    AsyncImage(
                                        model = post.mediaUrl,
                                        contentDescription = "Post photo",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(160.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                        
                        Text(
                            "Comments & Discussion Thread",
                            style = MaterialTheme.typography.labelMedium.copy(color = PubSoftBronze, fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    if (comments.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No comments yet. Type some bar chatter below!",
                                    style = MaterialTheme.typography.bodySmall.copy(color = PubTextMuted)
                                )
                            }
                        }
                    } else {
                        items(comments) { comment ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(
                                        model = comment.authorAvatarUrl,
                                        contentDescription = comment.authorName,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        comment.authorName,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = PubSoftBronze)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (comment.authorId == "you") "(you)" else "friend",
                                        style = MaterialTheme.typography.labelSmall.copy(color = PubTextMuted, fontSize = 8.sp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    comment.content,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = PubTextLight),
                                    modifier = Modifier.padding(start = 30.dp)
                                )
                                HorizontalDivider(
                                    color = PubCardBackground,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Add comment input box
                Surface(
                    color = PubDarkWood,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = descText,
                            onValueChange = { descText = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reply_comment_input"),
                            placeholder = { Text("Add to the chat...", color = PubTextMuted) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = PubCharcoal,
                                unfocusedContainerColor = PubCharcoal,
                                focusedTextColor = PubTextLight,
                                unfocusedTextColor = PubTextLight,
                                focusedIndicatorColor = PubGlowAmber,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (descText.isNotBlank()) {
                                    onAddComment(descText)
                                    descText = ""
                                }
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = PubGlowAmber,
                                contentColor = PubCharcoal
                            ),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Publish Comment")
                        }
                    }
                }
            }
        }
    }
}

// PUBLISH POST DIALOG CREATION
@Composable
fun CreatePostDialog(
    topics: List<Topic>,
    onDismiss: () -> Unit,
    onSubmit: (topicId: String?, type: String, title: String, content: String, mediaUrl: String?, linkUrl: String?) -> Unit
) {
    var type by remember { mutableStateOf("TEXT") } // "TEXT", "PHOTO", "LINK"
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    
    // Pick topic
    var selectedTopicId by remember { mutableStateOf<String?>(topics.firstOrNull()?.id) }
    
    // Picture Picker model (Uses standard gorgeous template options we provide)
    var selectedPhotoUrl by remember { mutableStateOf<String?>(PHOTO_PRESETS.first().first) }
    
    // Link text
    var linkUrl by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            color = PubCharcoal,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, PubMediumWood)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    "Publish to noticeboard",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = PubGlowAmber
                    ),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Select post Type row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("TEXT" to Icons.Default.Menu, "PHOTO" to Icons.Default.Share, "LINK" to Icons.Default.Info).forEach { (t, icon) ->
                        val isSelected = type == t
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { type = t },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) PubGlowAmber else PubCardBackground,
                            border = BorderStroke(1.dp, if (isSelected) PubGlowAmber else PubMediumWood)
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon, 
                                    contentDescription = t, 
                                    tint = if (isSelected) PubCharcoal else PubTextLight,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    t, 
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (isSelected) PubCharcoal else PubTextLight,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable fields
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        // Title Input
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Title", color = PubTextMuted) },
                            modifier = Modifier.fillMaxWidth().testTag("post_title_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PubTextLight,
                                unfocusedTextColor = PubTextLight,
                                focusedBorderColor = PubGlowAmber,
                                unfocusedBorderColor = PubMediumWood
                            )
                        )
                    }

                    item {
                        // Content Input
                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            label = { Text("Tell us something...", color = PubTextMuted) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .testTag("post_content_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PubTextLight,
                                unfocusedTextColor = PubTextLight,
                                focusedBorderColor = PubGlowAmber,
                                unfocusedBorderColor = PubMediumWood
                            )
                        )
                    }

                    item {
                        // Select Table Room Group connection
                        Text(
                            "Pin to Table Room Topic",
                            style = MaterialTheme.typography.labelMedium.copy(color = PubSoftBronze, fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(topics) { topic ->
                                val isSelected = selectedTopicId == topic.id
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (isSelected) PubSoftBronze.copy(alpha = 0.2f) else PubCardBackground,
                                    border = BorderStroke(1.dp, if (isSelected) PubSoftBronze else Color.Transparent),
                                    modifier = Modifier.clickable { selectedTopicId = topic.id }
                                ) {
                                    Text(
                                        topic.title.substringBefore(" &"),
                                        style = MaterialTheme.typography.labelSmall.copy(color = if (isSelected) PubSoftBronze else PubTextLight),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (type == "PHOTO") {
                        item {
                            Text(
                                "Choose Photo to Share",
                                style = MaterialTheme.typography.labelMedium.copy(color = PubSoftBronze, fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PHOTO_PRESETS) { (url, label) ->
                                    val isSelected = selectedPhotoUrl == url
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(
                                                2.dp,
                                                if (isSelected) PubGlowAmber else Color.Transparent,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { selectedPhotoUrl = url }
                                    ) {
                                        AsyncImage(
                                            model = url,
                                            contentDescription = label,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                        Text(
                                            label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = PubTextLight,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier
                                                .background(Color.Black.copy(alpha = 0.5f))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                                .align(Alignment.BottomCenter),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (type == "LINK") {
                        item {
                            OutlinedTextField(
                                value = linkUrl,
                                onValueChange = { linkUrl = it },
                                label = { Text("Web Link URL (starting with http:// or https://)", color = PubTextMuted) },
                                modifier = Modifier.fillMaxWidth().testTag("post_link_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = PubTextLight,
                                    unfocusedTextColor = PubTextLight,
                                    focusedBorderColor = PubGlowAmber,
                                    unfocusedBorderColor = PubMediumWood
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Submission bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PubTextLight),
                        border = BorderStroke(1.dp, PubMediumWood)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank() && content.isNotBlank()) {
                                onSubmit(
                                    selectedTopicId,
                                    type,
                                    title,
                                    content,
                                    if (type == "PHOTO") selectedPhotoUrl else null,
                                    if (type == "LINK") linkUrl else null
                                )
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("pub_submit_post"),
                        colors = ButtonDefaults.buttonColors(containerColor = PubGlowAmber, contentColor = PubCharcoal)
                    ) {
                        Text("Share", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// CREATE TOPIC ROOM DIALOG
@Composable
fun CreateTopicDialog(
    onDismiss: () -> Unit,
    onSubmit: (title: String, description: String, category: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Life") } // "Science", "Society", "Life", "Sex", "Banter"
    val categoryList = listOf("Life", "Science", "Society", "Sex", "Banter")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            color = PubCharcoal,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, PubMediumWood)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Start a Discussion Table",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = PubGlowAmber
                    )
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Discussion Topic / Question", color = PubTextMuted) },
                    modifier = Modifier.fillMaxWidth().testTag("topic_title_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PubTextLight,
                        unfocusedTextColor = PubTextLight,
                        focusedBorderColor = PubGlowAmber,
                        unfocusedBorderColor = PubMediumWood
                    )
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Guidelines or starter question", color = PubTextMuted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("topic_desc_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PubTextLight,
                        unfocusedTextColor = PubTextLight,
                        focusedBorderColor = PubGlowAmber,
                        unfocusedBorderColor = PubMediumWood
                    )
                )

                // Category select
                Text(
                    "Table Topic Category",
                    style = MaterialTheme.typography.labelMedium.copy(color = PubSoftBronze, fontWeight = FontWeight.Bold)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categoryList.forEach { cat ->
                        val isSel = category == cat
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { category = cat },
                            shape = RoundedCornerShape(4.dp),
                            color = if (isSel) PubSoftBronze.copy(alpha = 0.2f) else PubCardBackground,
                            border = BorderStroke(1.dp, if (isSel) PubSoftBronze else Color.Transparent)
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSel) PubSoftBronze else PubTextMuted,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Submission
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PubTextLight),
                        border = BorderStroke(1.dp, PubMediumWood)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank() && desc.isNotBlank()) {
                                onSubmit(title, desc, category)
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("pub_submit_topic"),
                        colors = ButtonDefaults.buttonColors(containerColor = PubGlowAmber, contentColor = PubCharcoal)
                    ) {
                        Text("Add Table", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// EMPTY STATE DUST RECOVERY COMPONENT
@Composable
fun EmptyStatePlaceholder(
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = PubSoftBronze,
                modifier = Modifier.size(48.dp)
            )
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = PubTextLight
                ),
                textAlign = TextAlign.Center
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = PubTextMuted),
                textAlign = TextAlign.Center
            )
        }
    }
}
