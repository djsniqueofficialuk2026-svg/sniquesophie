package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

class LoveRepository(private val database: AppDatabase) {
    private val smsDao = database.smsDao()
    private val poemDao = database.poemDao()
    private val storyDao = database.storyDao()
    private val quoteDao = database.quoteDao()
    private val riddleDao = database.riddleDao()
    private val proverbDao = database.proverbDao()
    private val tipDao = database.tipDao()

    // --- SMS ---
    fun getSmsByCategory(category: String, language: String): Flow<List<SmsMessage>> =
        smsDao.getByCategoryAndLanguage(category, language)

    fun getSmsFavorites(): Flow<List<SmsMessage>> = smsDao.getFavorites()

    suspend fun toggleSmsFavorite(id: Int, isFavorite: Boolean) =
        smsDao.updateFavorite(id, isFavorite)

    suspend fun incrementSmsView(id: Int) = smsDao.incrementViewCount(id)

    suspend fun updateSmsRating(id: Int, rating: Float) = smsDao.updateRating(id, rating)

    suspend fun getRandomSms(): SmsMessage? = smsDao.getRandom()

    // --- Poems ---
    fun getPoemsByCategory(category: String, language: String): Flow<List<LovePoem>> =
        poemDao.getByCategoryAndLanguage(category, language)

    fun getPoemFavorites(): Flow<List<LovePoem>> = poemDao.getFavorites()

    suspend fun togglePoemFavorite(id: Int, isFavorite: Boolean) =
        poemDao.updateFavorite(id, isFavorite)

    suspend fun incrementPoemView(id: Int) = poemDao.incrementViewCount(id)

    // --- Stories ---
    fun getStories(): Flow<List<LoveStory>> = storyDao.getAll()

    fun getStoriesSeriesNames(): Flow<List<String>> = storyDao.getSeriesNames()

    fun getStoryChapters(series: String): Flow<List<LoveStory>> = storyDao.getChaptersBySeries(series)

    fun getStoryFavorites(): Flow<List<LoveStory>> = storyDao.getFavorites()

    suspend fun toggleStoryFavorite(id: Int, isFavorite: Boolean) =
        storyDao.updateFavorite(id, isFavorite)

    suspend fun updateStoryProgress(id: Int, progress: Float) =
        storyDao.updateReadingProgress(id, progress)

    suspend fun incrementStoryView(id: Int) = storyDao.incrementViewCount(id)

    // --- Quotes ---
    fun getQuotesByCategory(category: String): Flow<List<LoveQuote>> = quoteDao.getByCategory(category)

    fun getQuoteFavorites(): Flow<List<LoveQuote>> = quoteDao.getFavorites()

    suspend fun toggleQuoteFavorite(id: Int, isFavorite: Boolean) =
        quoteDao.updateFavorite(id, isFavorite)

    suspend fun incrementQuoteView(id: Int) = quoteDao.incrementViewCount(id)

    // --- Riddles ---
    fun getRiddles(): Flow<List<LoveRiddle>> = riddleDao.getAll()

    fun getRiddleFavorites(): Flow<List<LoveRiddle>> = riddleDao.getFavorites()

    suspend fun toggleRiddleFavorite(id: Int, isFavorite: Boolean) =
        riddleDao.updateFavorite(id, isFavorite)

    suspend fun incrementRiddleView(id: Int) = riddleDao.incrementViewCount(id)

    // --- Proverbs ---
    fun getProverbs(): Flow<List<LoveProverb>> = proverbDao.getAll()

    fun getProverbFavorites(): Flow<List<LoveProverb>> = proverbDao.getFavorites()

    suspend fun toggleProverbFavorite(id: Int, isFavorite: Boolean) =
        proverbDao.updateFavorite(id, isFavorite)

    suspend fun incrementProverbView(id: Int) = proverbDao.incrementViewCount(id)

    // --- Tips ---
    fun getTips(): Flow<List<RelationshipTip>> = tipDao.getAll()

    fun getTipFavorites(): Flow<List<RelationshipTip>> = tipDao.getFavorites()

    suspend fun toggleTipFavorite(id: Int, isFavorite: Boolean) =
        tipDao.updateFavorite(id, isFavorite)

    suspend fun incrementTipView(id: Int) = tipDao.incrementViewCount(id)

    // --- Search Everything ---
    fun searchAll(query: String): Flow<SearchResults> {
        if (query.isBlank()) {
            return flowOf(SearchResults())
        }
        return combine(
            listOf(
                smsDao.search(query),
                poemDao.search(query),
                storyDao.search(query),
                quoteDao.search(query),
                riddleDao.search(query),
                proverbDao.search(query),
                tipDao.search(query)
            )
        ) { array ->
            @Suppress("UNCHECKED_CAST")
            SearchResults(
                sms = array[0] as List<SmsMessage>,
                poems = array[1] as List<LovePoem>,
                stories = array[2] as List<LoveStory>,
                quotes = array[3] as List<LoveQuote>,
                riddles = array[4] as List<LoveRiddle>,
                proverbs = array[5] as List<LoveProverb>,
                tips = array[6] as List<RelationshipTip>
            )
        }
    }
}

data class SearchResults(
    val sms: List<SmsMessage> = emptyList(),
    val poems: List<LovePoem> = emptyList(),
    val stories: List<LoveStory> = emptyList(),
    val quotes: List<LoveQuote> = emptyList(),
    val riddles: List<LoveRiddle> = emptyList(),
    val proverbs: List<LoveProverb> = emptyList(),
    val tips: List<RelationshipTip> = emptyList()
)
