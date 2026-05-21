package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patrons")
data class Patron(
    @PrimaryKey val id: String,
    val name: String,
    val avatarUrl: String,
    val bio: String,
    val interestCategory: String,
    val isOnline: Boolean = true,
    val isFavorite: Boolean = false,
    val tableColor: Long = 0xFFE5A93C // Cosy yellow
)

@Entity(tableName = "topics")
data class Topic(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String, // "Science", "Society", "Life", "Banter", "Relationships", "Trivia"
    val creatorId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topicId: String?, // Optional room link
    val authorId: String,
    val authorName: String,
    val authorAvatarUrl: String,
    val type: String, // "TEXT", "PHOTO", "LINK"
    val title: String,
    val content: String,
    val mediaUrl: String?, // Image path or image url
    val linkUrl: String?,  // Resource / reference URL
    val createdAt: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val commentCount: Int = 0,
    val hasLiked: Boolean = false
)

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val postId: Int,
    val authorId: String,
    val authorName: String,
    val authorAvatarUrl: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chatRoomId: String, // Can be "dm_patronId" for private DMs, or "group_topicId" for room threads
    val senderId: String,
    val senderName: String,
    val senderAvatarUrl: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
