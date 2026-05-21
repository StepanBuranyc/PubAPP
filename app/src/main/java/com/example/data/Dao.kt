package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PatronDao {
    @Query("SELECT * FROM patrons ORDER BY name ASC")
    fun getAllPatrons(): Flow<List<Patron>>

    @Query("SELECT * FROM patrons WHERE id = :id LIMIT 1")
    suspend fun getPatronById(id: String): Patron?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatron(patron: Patron)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatrons(patrons: List<Patron>)

    @Update
    suspend fun updatePatron(patron: Patron)
}

@Dao
interface TopicDao {
    @Query("SELECT * FROM topics ORDER BY title ASC")
    fun getAllTopics(): Flow<List<Topic>>

    @Query("SELECT * FROM topics WHERE id = :id LIMIT 1")
    suspend fun getTopicById(id: String): Topic?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopic(topic: Topic)

    @Query("DELETE FROM topics WHERE id = :id")
    suspend fun deleteTopicById(id: String)
}

@Dao
interface PostDao {
    @Query("SELECT * FROM posts ORDER BY createdAt DESC")
    fun getAllPosts(): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE topicId = :topicId ORDER BY createdAt DESC")
    fun getPostsByTopic(topicId: String): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE id = :id LIMIT 1")
    suspend fun getPostById(id: Int): Post?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: Post): Long

    @Update
    suspend fun updatePost(post: Post)

    @Query("DELETE FROM posts WHERE id = :id")
    suspend fun deletePostById(id: Int)
}

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY createdAt ASC")
    fun getCommentsForPost(postId: Int): Flow<List<Comment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment)

    @Query("DELETE FROM comments WHERE id = :id")
    suspend fun deleteComment(id: Int)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE chatRoomId = :chatRoomId ORDER BY createdAt ASC")
    fun getMessagesForRoom(chatRoomId: String): Flow<List<Message>>

    @Query("SELECT * FROM messages ORDER BY createdAt DESC")
    fun getAllMessages(): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)

    @Query("UPDATE messages SET isRead = 1 WHERE chatRoomId = :chatRoomId AND senderId != :currentUserId")
    suspend fun markRoomAsRead(chatRoomId: String, currentUserId: String)
}
