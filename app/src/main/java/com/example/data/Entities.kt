package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sms_messages")
data class SmsMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val content: String,
    val language: String, // "English" or "Luganda"
    val isFavorite: Boolean = false,
    val rating: Float = 0f,
    val viewCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "love_poems")
data class LovePoem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val author: String = "Unknown",
    val body: String,
    val language: String, // "English" or "Luganda"
    val category: String, // e.g. "Short Poems", "Deep Love Poems", etc.
    val isFavorite: Boolean = false,
    val rating: Float = 0f,
    val viewCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "love_stories")
data class LoveStory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val series: String, // e.g. "Snique & Sophie Series", "James & Maria"
    val chapterNumber: Int,
    val chapterTitle: String,
    val content: String,
    val moralLesson: String,
    val isFavorite: Boolean = false,
    val readingProgress: Float = 0f, // 0.0 to 1.0
    val viewCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "love_quotes")
data class LoveQuote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val author: String = "Unknown",
    val category: String, // e.g. "Love Quotes", "Relationship Quotes", etc.
    val isFavorite: Boolean = false,
    val viewCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "love_riddles")
data class LoveRiddle(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val question: String, // Ekibuuzo
    val answer: String, // Ddamu
    val language: String = "Luganda",
    val isFavorite: Boolean = false,
    val viewCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "love_proverbs")
data class LoveProverb(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val proverb: String,
    val translation: String,
    val explanation: String,
    val language: String = "Luganda",
    val isFavorite: Boolean = false,
    val viewCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "relationship_tips")
data class RelationshipTip(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topic: String, // e.g. "Building Trust", "Communication"
    val content: String,
    val isFavorite: Boolean = false,
    val viewCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)
