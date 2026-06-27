package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SmsDao {
    @Query("SELECT * FROM sms_messages ORDER BY timestamp DESC")
    fun getAll(): Flow<List<SmsMessage>>

    @Query("SELECT * FROM sms_messages WHERE language = :language ORDER BY timestamp DESC")
    fun getAllByLanguage(language: String): Flow<List<SmsMessage>>

    @Query("SELECT * FROM sms_messages WHERE category = :category AND language = :language ORDER BY id ASC")
    fun getByCategoryAndLanguage(category: String, language: String): Flow<List<SmsMessage>>

    @Query("SELECT * FROM sms_messages WHERE isFavorite = 1")
    fun getFavorites(): Flow<List<SmsMessage>>

    @Query("SELECT * FROM sms_messages WHERE content LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%'")
    fun search(query: String): Flow<List<SmsMessage>>

    @Query("SELECT * FROM sms_messages ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandom(): SmsMessage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<SmsMessage>)

    @Update
    suspend fun update(message: SmsMessage)

    @Query("UPDATE sms_messages SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)

    @Query("UPDATE sms_messages SET viewCount = viewCount + 1 WHERE id = :id")
    suspend fun incrementViewCount(id: Int)

    @Query("UPDATE sms_messages SET rating = :rating WHERE id = :id")
    suspend fun updateRating(id: Int, rating: Float)
}

@Dao
interface PoemDao {
    @Query("SELECT * FROM love_poems ORDER BY timestamp DESC")
    fun getAll(): Flow<List<LovePoem>>

    @Query("SELECT * FROM love_poems WHERE language = :language ORDER BY timestamp DESC")
    fun getAllByLanguage(language: String): Flow<List<LovePoem>>

    @Query("SELECT * FROM love_poems WHERE category = :category AND language = :language ORDER BY id ASC")
    fun getByCategoryAndLanguage(category: String, language: String): Flow<List<LovePoem>>

    @Query("SELECT * FROM love_poems WHERE isFavorite = 1")
    fun getFavorites(): Flow<List<LovePoem>>

    @Query("SELECT * FROM love_poems WHERE title LIKE '%' || :query || '%' OR body LIKE '%' || :query || '%'")
    fun search(query: String): Flow<List<LovePoem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(poems: List<LovePoem>)

    @Update
    suspend fun update(poem: LovePoem)

    @Query("UPDATE love_poems SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)

    @Query("UPDATE love_poems SET viewCount = viewCount + 1 WHERE id = :id")
    suspend fun incrementViewCount(id: Int)
}

@Dao
interface StoryDao {
    @Query("SELECT * FROM love_stories ORDER BY series ASC, chapterNumber ASC")
    fun getAll(): Flow<List<LoveStory>>

    @Query("SELECT DISTINCT series FROM love_stories")
    fun getSeriesNames(): Flow<List<String>>

    @Query("SELECT * FROM love_stories WHERE series = :series ORDER BY chapterNumber ASC")
    fun getChaptersBySeries(series: String): Flow<List<LoveStory>>

    @Query("SELECT * FROM love_stories WHERE isFavorite = 1")
    fun getFavorites(): Flow<List<LoveStory>>

    @Query("SELECT * FROM love_stories WHERE chapterTitle LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR series LIKE '%' || :query || '%'")
    fun search(query: String): Flow<List<LoveStory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stories: List<LoveStory>)

    @Update
    suspend fun update(story: LoveStory)

    @Query("UPDATE love_stories SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)

    @Query("UPDATE love_stories SET readingProgress = :progress WHERE id = :id")
    suspend fun updateReadingProgress(id: Int, progress: Float)

    @Query("UPDATE love_stories SET viewCount = viewCount + 1 WHERE id = :id")
    suspend fun incrementViewCount(id: Int)
}

@Dao
interface QuoteDao {
    @Query("SELECT * FROM love_quotes ORDER BY timestamp DESC")
    fun getAll(): Flow<List<LoveQuote>>

    @Query("SELECT * FROM love_quotes WHERE category = :category ORDER BY timestamp DESC")
    fun getByCategory(category: String): Flow<List<LoveQuote>>

    @Query("SELECT * FROM love_quotes WHERE isFavorite = 1")
    fun getFavorites(): Flow<List<LoveQuote>>

    @Query("SELECT * FROM love_quotes WHERE text LIKE '%' || :query || '%'")
    fun search(query: String): Flow<List<LoveQuote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(quotes: List<LoveQuote>)

    @Update
    suspend fun update(quote: LoveQuote)

    @Query("UPDATE love_quotes SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)

    @Query("UPDATE love_quotes SET viewCount = viewCount + 1 WHERE id = :id")
    suspend fun incrementViewCount(id: Int)
}

@Dao
interface RiddleDao {
    @Query("SELECT * FROM love_riddles ORDER BY timestamp DESC")
    fun getAll(): Flow<List<LoveRiddle>>

    @Query("SELECT * FROM love_riddles WHERE isFavorite = 1")
    fun getFavorites(): Flow<List<LoveRiddle>>

    @Query("SELECT * FROM love_riddles WHERE question LIKE '%' || :query || '%' OR answer LIKE '%' || :query || '%'")
    fun search(query: String): Flow<List<LoveRiddle>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(riddles: List<LoveRiddle>)

    @Update
    suspend fun update(riddle: LoveRiddle)

    @Query("UPDATE love_riddles SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)

    @Query("UPDATE love_riddles SET viewCount = viewCount + 1 WHERE id = :id")
    suspend fun incrementViewCount(id: Int)
}

@Dao
interface ProverbDao {
    @Query("SELECT * FROM love_proverbs ORDER BY timestamp DESC")
    fun getAll(): Flow<List<LoveProverb>>

    @Query("SELECT * FROM love_proverbs WHERE isFavorite = 1")
    fun getFavorites(): Flow<List<LoveProverb>>

    @Query("SELECT * FROM love_proverbs WHERE proverb LIKE '%' || :query || '%' OR translation LIKE '%' || :query || '%' OR explanation LIKE '%' || :query || '%'")
    fun search(query: String): Flow<List<LoveProverb>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(proverbs: List<LoveProverb>)

    @Update
    suspend fun update(proverb: LoveProverb)

    @Query("UPDATE love_proverbs SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)

    @Query("UPDATE love_proverbs SET viewCount = viewCount + 1 WHERE id = :id")
    suspend fun incrementViewCount(id: Int)
}

@Dao
interface TipDao {
    @Query("SELECT * FROM relationship_tips ORDER BY timestamp DESC")
    fun getAll(): Flow<List<RelationshipTip>>

    @Query("SELECT * FROM relationship_tips WHERE isFavorite = 1")
    fun getFavorites(): Flow<List<RelationshipTip>>

    @Query("SELECT * FROM relationship_tips WHERE topic LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%'")
    fun search(query: String): Flow<List<RelationshipTip>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tips: List<RelationshipTip>)

    @Update
    suspend fun update(tip: RelationshipTip)

    @Query("UPDATE relationship_tips SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)

    @Query("UPDATE relationship_tips SET viewCount = viewCount + 1 WHERE id = :id")
    suspend fun incrementViewCount(id: Int)
}
