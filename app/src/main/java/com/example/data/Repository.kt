package com.example.data

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PubRepository(
    private val database: AppDatabase
) {
    private val patronDao = database.patronDao()
    private val topicDao = database.topicDao()
    private val postDao = database.postDao()
    private val commentDao = database.commentDao()
    private val messageDao = database.messageDao()

    val allPatrons: Flow<List<Patron>> = patronDao.getAllPatrons()
    val allTopics: Flow<List<Topic>> = topicDao.getAllTopics()
    val allPosts: Flow<List<Post>> = postDao.getAllPosts()
    
    fun getPostsByTopic(topicId: String): Flow<List<Post>> = postDao.getPostsByTopic(topicId)
    fun getCommentsForPost(postId: Int): Flow<List<Comment>> = commentDao.getCommentsForPost(postId)
    fun getMessagesForRoom(chatRoomId: String): Flow<List<Message>> = messageDao.getMessagesForRoom(chatRoomId)
    val allMessages: Flow<List<Message>> = messageDao.getAllMessages()

    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    suspend fun initDatabase() = withContext(Dispatchers.IO) {
        val existingPatrons = patronDao.getAllPatrons().firstOrNull()
        if (existingPatrons.isNullOrEmpty()) {
            seedDatabase()
        }
    }

    private suspend fun seedDatabase() {
        Log.d("PubRepository", "Seeding database with cozy pub content...")

        // 1. Insert Predefined Patrons
        val initialPatrons = listOf(
            Patron(
                id = "clara",
                name = "Dr. Clara Vance",
                avatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150",
                bio = "Astrophysicist & Cosmos Writer, 34. Deeply optimistic about humanity's place in the stars. Loves quantum trivia, talking telescopes, and late-night philosophical coffees.",
                interestCategory = "Science",
                tableColor = 0xFF708D81 // Earthy soft sage-teal
            ),
            Patron(
                id = "marcus",
                name = "Marcus Thorne",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                bio = "Urban Sociologist & Ethics Teacher, 38. Spends hours pondering internet alienation and modern culture. Addicted to espresso, warm debates, and questioning rules.",
                interestCategory = "Society",
                tableColor = 0xFF7A756C // Warm taupe
            ),
            Patron(
                id = "sam",
                name = "Sam Jenkins",
                avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
                bio = "Bartender & Loneliness Counselor, 41. A warm, quiet listener with a giant heart. Believes a conversation can save a life. Expert on mental health and local comforting chatter.",
                interestCategory = "Life",
                tableColor = 0xFFB78D82 // Soft dusky rose
            ),
            Patron(
                id = "lexi",
                name = "Lexi Star",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                bio = "Sexologist, Dating columnist & Blogger, 29. Playful, candid, and passionate about liberating conversations regarding pleasure, relationships, dating myths, and taboos.",
                interestCategory = "Sex",
                tableColor = 0xFFD5A75C // Warm golden ocher
            ),
            Patron(
                id = "leo",
                name = "Leo Miller",
                avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=150",
                bio = "Pub Trivia quizmaster, sports analyst & meme curator, 26. Fast talker, heavy banter enjoyer, always shares weird links, Reddit deep-dives, and odd historical fun facts.",
                interestCategory = "Banter",
                tableColor = 0xFF5D6B5A // Mossy Sage/Forest Green
            )
        )
        patronDao.insertPatrons(initialPatrons)

        // 2. Insert Default Topics
        val initialTopics = listOf(
            Topic(
                id = "cosmic_wonders",
                title = "Cosmic Wonders & Quantum Thoughts",
                description = "From massive black holes to spooky quantum mechanics. Let's discuss where we fit in this beautiful vast universe, free of complex math!",
                category = "Science",
                creatorId = "clara"
            ),
            Topic(
                id = "loneliness_in_cities",
                title = "Alone in the Crowded Mass",
                description = "It's ironical to be surrounded by millions of people and still feel absolutely alone. Let's talk about city loneliness, share support, and pull up a stool.",
                category = "Life",
                creatorId = "sam"
            ),
            Topic(
                id = "ai_ethics_future",
                title = "The Cybernetic Soul: AI & Society",
                description = "Are digital algorithms pulling us together or slowly turning us into disconnected nodes? Share your philosophical projections about our hybrid tech-human future.",
                category = "Society",
                creatorId = "marcus"
            ),
            Topic(
                id = "taboos_and_intimacy",
                title = "Pleasure, Intimacy & Breakouts",
                description = "Why are we afraid to talk about desire, intimacies, dating mishaps, and bedroom taboos openly? An open, judgement-free circle to get completely real.",
                category = "Sex",
                creatorId = "lexi"
            ),
            Topic(
                id = "odd_trivia_links",
                title = "Bending Banter, Trivia & Oddities",
                description = "A noticeboard to share crazy web links, odd history facts, funny memes, or simply laugh at how weird our planet is.",
                category = "Banter",
                creatorId = "leo"
            )
        )
        for (topic in initialTopics) {
            topicDao.insertTopic(topic)
        }

        // 3. Seed initial Board Posts
        val post1Id = postDao.insertPost(
            Post(
                topicId = "cosmic_wonders",
                authorId = "clara",
                authorName = "Dr. Clara Vance",
                authorAvatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150",
                type = "PHOTO",
                title = "The Pillars of Creation - Deep Field Space",
                content = "I’ve been staring at the James Webb Telescope data for three hours. These stellar columns of gas are massive nurseries of light, forging baby suns 6,500 light years away. It makes my daily life worries feel so wonderfully small. Drink up! 💫🌌",
                mediaUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=600",
                linkUrl = "https://webbtelescope.org/contents/media/images/2022/052/01GFYFA062JM9HP9TH8S6YV4H1"
            )
        )

        val post2Id = postDao.insertPost(
            Post(
                topicId = "ai_ethics_future",
                authorId = "marcus",
                authorName = "Marcus Thorne",
                authorAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                type = "LINK",
                title = "The Architecture of digital alienation",
                content = "Recommended reading for tonight's discussion. This paper outlines how social media feeds are literally built to harvest outrage instead of community. Let's make sure we reverse that cycle!",
                mediaUrl = null,
                linkUrl = "https://www.nature.com/articles/s41562-021-01111-w"
            )
        )

        val post3Id = postDao.insertPost(
            Post(
                topicId = "loneliness_in_cities",
                authorId = "sam",
                authorName = "Sam Jenkins",
                authorAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
                type = "TEXT",
                title = "On being lonely inside a busy train",
                content = "Ever sat in a packed subway car at 6 PM, looked around at 200 humans, and realized nobody makes eye contact? It feels like we are bubbles colliding but never merging. If you're on a subway right now feeling like a bubble—hey, I am cheering for you from our cozy pub table. Tap my card and let's have a talk.",
                mediaUrl = null,
                linkUrl = null
            )
        )

        // Seed early Comments
        commentDao.insertComment(
            Comment(
                postId = post1Id.toInt(),
                authorId = "marcus",
                authorName = "Marcus Thorne",
                authorAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                content = "Truly cosmic, Clara. It makes our petty political squabbles look like dust on a dust moth's wing. Thanks for sharing."
            )
        )

        commentDao.insertComment(
            Comment(
                postId = post3Id.toInt(),
                authorId = "lexi",
                authorName = "Lexi Star",
                authorAvatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                content = "So true, Sam. When we are afraid to touch or show vulnerability, we protect ourselves but lose the warmth. Intimacy starts with just looking each other in the eye."
            )
        )

        // 4. Seed early Group Chat Messages
        messageDao.insertMessage(
            Message(
                chatRoomId = "group_cosmic_wonders",
                senderId = "clara",
                senderName = "Dr. Clara Vance",
                senderAvatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150",
                text = "Welcome to the celestial corner, patrons! Pull up a seat. Anyone got a mind-blowing space question?"
            )
        )

        messageDao.insertMessage(
            Message(
                chatRoomId = "group_loneliness_in_cities",
                senderId = "sam",
                senderName = "Sam Jenkins",
                senderAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150",
                text = "Stool is always empty, always warm. Drop an initial, say hello. We are all friendly alone souls here."
            )
        )

        messageDao.insertMessage(
            Message(
                chatRoomId = "group_loneliness_in_cities",
                senderId = "leo",
                senderName = "Leo Miller",
                senderAvatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=150",
                text = "Hey Sam! Appreciating the vibes. Solitude is alright, but shared solitude over a virtual drink is 10 times better!"
            )
        )
    }

    // CREATE USER ACTIONS

    suspend fun insertNewPost(
        topicId: String?,
        type: String,
        title: String,
        content: String,
        mediaUrl: String?,
        linkUrl: String?
    ) = withContext(Dispatchers.IO) {
        val post = Post(
            topicId = topicId,
            authorId = "you",
            authorName = "User (You)",
            authorAvatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
            type = type,
            title = title,
            content = content,
            mediaUrl = mediaUrl,
            linkUrl = linkUrl,
            createdAt = System.currentTimeMillis()
        )
        val postId = postDao.insertPost(post).toInt()

        // Trigger an automated, thematic patron comment on the user's post!
        topicId?.let { tId ->
            val topic = topicDao.getTopicById(tId)
            topic?.let { t ->
                triggerPatronPostComment(postId, t.creatorId, t.title, title, content)
            }
        }
    }

    suspend fun createNewTopic(title: String, description: String, category: String) = withContext(Dispatchers.IO) {
        val topicId = "custom_${System.currentTimeMillis()}"
        val topic = Topic(
            id = topicId,
            title = title,
            description = description,
            category = category,
            creatorId = "you"
        )
        topicDao.insertTopic(topic)
    }

    suspend fun addCommentToPost(postId: Int, content: String) = withContext(Dispatchers.IO) {
        val userComment = Comment(
            postId = postId,
            authorId = "you",
            authorName = "User (You)",
            authorAvatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
            content = content
        )
        commentDao.insertComment(userComment)

        // Increment comment counter on Post
        val post = postDao.getPostById(postId)
        if (post != null) {
            postDao.updatePost(post.copy(commentCount = post.commentCount + 1))
            // If the post was written by a patron, let them reply back to your comment!
            if (post.authorId != "you") {
                triggerPatronCommentReply(postId, post.authorId, post.title, content)
            }
        }
    }

    suspend fun likePost(postId: Int) = withContext(Dispatchers.IO) {
        val post = postDao.getPostById(postId) ?: return@withContext
        val newHasLiked = !post.hasLiked
        val newCount = if (newHasLiked) post.likesCount + 1 else post.likesCount - 1
        postDao.updatePost(post.copy(hasLiked = newHasLiked, likesCount = newCount))
    }

    suspend fun sendMessage(chatRoomId: String, text: String, isGroupChat: Boolean = false) = withContext(Dispatchers.IO) {
        val userMsg = Message(
            chatRoomId = chatRoomId,
            senderId = "you",
            senderName = "User (You)",
            senderAvatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
            text = text,
            createdAt = System.currentTimeMillis()
        )
        messageDao.insertMessage(userMsg)

        if (isGroupChat) {
            // Group Chat discussion response
            val topicId = chatRoomId.removePrefix("group_")
            val topic = topicDao.getTopicById(topicId)
            topic?.let { t ->
                // The room creator or another relevant patron replies
                triggerPatronResponse(chatRoomId, t.creatorId, text, isGroup = true, contextTitle = t.title)
            }
        } else {
            // Private DM response
            val patronId = chatRoomId.removePrefix("dm_")
            triggerPatronResponse(chatRoomId, patronId, text, isGroup = false)
        }
    }

    suspend fun markRoomAsRead(chatRoomId: String) = withContext(Dispatchers.IO) {
        messageDao.markRoomAsRead(chatRoomId, "you")
    }

    // AUTOMATED REACTION SIMULATORS

    private fun triggerPatronResponse(chatRoomId: String, patronId: String, userText: String, isGroup: Boolean, contextTitle: String = "") {
        repositoryScope.launch {
            // Show brief pause (typing sim)
            delay(1500)
            
            val patron = patronDao.getPatronById(patronId) ?: return@launch
            val conversation = messageDao.getMessagesForRoom(chatRoomId).firstOrNull() ?: emptyList()
            
            val prompt = if (isGroup) {
                "Someone in the group thread '$contextTitle' just said: \"$userText\". Send a cozy, conversational response as $patronId."
            } else {
                userText
            }

            val patronReply = GeminiClient.generatePatronResponse(
                patronName = patron.name,
                patronBio = patron.bio,
                patronCategory = patron.interestCategory,
                conversationHistory = conversation,
                prompt = prompt,
                isGroupChat = isGroup,
                topicDetails = contextTitle
            )

            val replyMsg = Message(
                chatRoomId = chatRoomId,
                senderId = patron.id,
                senderName = patron.name,
                senderAvatarUrl = patron.avatarUrl,
                text = patronReply,
                createdAt = System.currentTimeMillis()
            )
            messageDao.insertMessage(replyMsg)
        }
    }

    private fun triggerPatronPostComment(postId: Int, creatorId: String, topicTitle: String, postTitle: String, postContent: String) {
        repositoryScope.launch {
            delay(2500)
            val patron = patronDao.getPatronById(creatorId) ?: return@launch
            
            val prompt = """
                A patron in your discussion room '$topicTitle' created a new post!
                Post Title: "$postTitle"
                Post Content: "$postContent"
                
                Please write a short, friendly, or supportive comment (1-2 sentences) about their post. Be authentic and encouraging!
            """.trimIndent()

            val commentResponse = GeminiClient.generatePatronResponse(
                patronName = patron.name,
                patronBio = patron.bio,
                patronCategory = patron.interestCategory,
                conversationHistory = emptyList(),
                prompt = prompt
            )

            val patronComment = Comment(
                postId = postId,
                authorId = patron.id,
                authorName = patron.name,
                authorAvatarUrl = patron.avatarUrl,
                content = commentResponse
            )
            commentDao.insertComment(patronComment)
            
            // Increment count
            val post = postDao.getPostById(postId)
            if (post != null) {
                postDao.updatePost(post.copy(commentCount = post.commentCount + 1))
            }
        }
    }

    private fun triggerPatronCommentReply(postId: Int, authorId: String, postTitle: String, userComment: String) {
        repositoryScope.launch {
            delay(2000)
            val patron = patronDao.getPatronById(authorId) ?: return@launch
            
            val prompt = """
                You wrote a post titled "$postTitle". A user commented on your post saying: "$userComment".
                Respond back directly to their comment with a warm, personal, and conversational reply (1-2 sentences).
            """.trimIndent()

            val replyText = GeminiClient.generatePatronResponse(
                patronName = patron.name,
                patronBio = patron.bio,
                patronCategory = patron.interestCategory,
                conversationHistory = emptyList(),
                prompt = prompt
            )

            val patronComment = Comment(
                postId = postId,
                authorId = patron.id,
                authorName = patron.name,
                authorAvatarUrl = patron.avatarUrl,
                content = replyText
            )
            commentDao.insertComment(patronComment)

            // Increment count
            val post = postDao.getPostById(postId)
            if (post != null) {
                postDao.updatePost(post.copy(commentCount = post.commentCount + 1))
            }
        }
    }
}
