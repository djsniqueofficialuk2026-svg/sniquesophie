package com.example.ui

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class LoveViewModel(
    application: Application,
    private val repository: LoveRepository
) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    // --- Preferences / Settings State ---
    private val _language = MutableStateFlow("English") // "English" or "Luganda"
    val language: StateFlow<String> = _language.asStateFlow()

    private val _fontSizeMultiplier = MutableStateFlow(1f) // 0.8f to 1.5f
    val fontSizeMultiplier: StateFlow<Float> = _fontSizeMultiplier.asStateFlow()

    private val _isDarkMode = MutableStateFlow(true) // Default to beautiful romantic dark theme
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // --- Search ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<SearchResults> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(SearchResults())
            } else {
                repository.searchAll(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchResults())

    // --- Content Lists & Dynamic Selection Flows ---
    private val _selectedSmsCategory = MutableStateFlow("For Her")
    val selectedSmsCategory: StateFlow<String> = _selectedSmsCategory.asStateFlow()

    val smsList: StateFlow<List<SmsMessage>> = combine(
        _selectedSmsCategory,
        _language
    ) { category, lang ->
        category to lang
    }.flatMapLatest { (category, lang) ->
        repository.getSmsByCategory(category, lang)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedPoemCategory = MutableStateFlow("Deep Love Poems")
    val selectedPoemCategory: StateFlow<String> = _selectedPoemCategory.asStateFlow()

    val poemsList: StateFlow<List<LovePoem>> = combine(
        _selectedPoemCategory,
        _language
    ) { category, lang ->
        // Map category properly based on language
        val resolvedCategory = if (lang == "Luganda") {
            when (category) {
                "Short Poems" -> "Short Poems"
                "Deep Love Poems" -> "Deep Poems"
                "Wedding Poems" -> "Wedding Poems"
                else -> "Long Poems"
            }
        } else {
            category
        }
        resolvedCategory to lang
    }.flatMapLatest { (category, lang) ->
        repository.getPoemsByCategory(category, lang)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Stories ---
    val storiesSeriesNames: StateFlow<List<String>> = repository.getStoriesSeriesNames()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedSeries = MutableStateFlow("Snique & Sophie")
    val selectedSeries: StateFlow<String> = _selectedSeries.asStateFlow()

    val storyChapters: StateFlow<List<LoveStory>> = _selectedSeries
        .flatMapLatest { series ->
            repository.getStoryChapters(series)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Quotes ---
    private val _selectedQuoteCategory = MutableStateFlow("Love Quotes")
    val selectedQuoteCategory: StateFlow<String> = _selectedQuoteCategory.asStateFlow()

    val quotesList: StateFlow<List<LoveQuote>> = _selectedQuoteCategory
        .flatMapLatest { category ->
            // Map Luganda quotes if selected lang is Luganda
            val resolvedCategory = if (_language.value == "Luganda" && category == "Love Quotes") {
                "Luganda Love Quotes"
            } else {
                category
            }
            repository.getQuotesByCategory(resolvedCategory)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Riddles, Proverbs, Relationship Tips ---
    val riddlesList: StateFlow<List<LoveRiddle>> = repository.getRiddles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val proverbsList: StateFlow<List<LoveProverb>> = repository.getProverbs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val relationshipTips: StateFlow<List<RelationshipTip>> = repository.getTips()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Unified Favorites State ---
    val smsFavorites = repository.getSmsFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val poemFavorites = repository.getPoemFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val storyFavorites = repository.getStoryFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quoteFavorites = repository.getQuoteFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val riddleFavorites = repository.getRiddleFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val proverbFavorites = repository.getProverbFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tipFavorites = repository.getTipFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Daily Seed / Notifications Dashboard State ---
    private val _dailySms = MutableStateFlow<SmsMessage?>(null)
    val dailySms: StateFlow<SmsMessage?> = _dailySms.asStateFlow()

    private val _dailyPoem = MutableStateFlow<LovePoem?>(null)
    val dailyPoem: StateFlow<LovePoem?> = _dailyPoem.asStateFlow()

    private val _dailyQuote = MutableStateFlow<LoveQuote?>(null)
    val dailyQuote: StateFlow<LoveQuote?> = _dailyQuote.asStateFlow()

    private val _dailyStory = MutableStateFlow<LoveStory?>(null)
    val dailyStory: StateFlow<LoveStory?> = _dailyStory.asStateFlow()

    // --- Text To Speech (TTS) ---
    private var tts: TextToSpeech? = null
    private val _isTtsReady = MutableStateFlow(false)
    val isTtsReady: StateFlow<Boolean> = _isTtsReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    // --- AI Writer State ---
    private val _aiResult = MutableStateFlow<String?>(null)
    val aiResult: StateFlow<String?> = _aiResult.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    init {
        // Initialize TTS
        tts = TextToSpeech(application, this)
        loadDailySeed()
    }

    // --- Initialize and Select Daily Highlights ---
    private fun loadDailySeed() {
        viewModelScope.launch(Dispatchers.IO) {
            // Seed a consistent daily message based on the day of year
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

            // Select Daily SMS
            repository.getSmsByCategory("For Her", "English").collectLatest { list ->
                if (list.isNotEmpty()) {
                    _dailySms.value = list[dayOfYear % list.size]
                }
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            repository.getPoemsByCategory("Deep Love Poems", "English").collectLatest { list ->
                if (list.isNotEmpty()) {
                    _dailyPoem.value = list[dayOfYear % list.size]
                }
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            repository.getQuotesByCategory("Love Quotes").collectLatest { list ->
                if (list.isNotEmpty()) {
                    _dailyQuote.value = list[dayOfYear % list.size]
                }
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            repository.getStories().collectLatest { list ->
                if (list.isNotEmpty()) {
                    _dailyStory.value = list[dayOfYear % list.size]
                }
            }
        }
    }

    // --- Toggles & Operations ---
    fun setLanguage(lang: String) {
        _language.value = lang
    }

    fun setFontSizeMultiplier(multiplier: Float) {
        _fontSizeMultiplier.value = multiplier
    }

    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectSmsCategory(category: String) {
        _selectedSmsCategory.value = category
    }

    fun selectPoemCategory(category: String) {
        _selectedPoemCategory.value = category
    }

    fun selectQuoteCategory(category: String) {
        _selectedQuoteCategory.value = category
    }

    fun selectSeries(series: String) {
        _selectedSeries.value = series
    }

    // --- Action Handlers ---
    fun toggleSmsFavorite(id: Int, isFavorite: Boolean) {
        viewModelScope.launch { repository.toggleSmsFavorite(id, !isFavorite) }
    }

    fun togglePoemFavorite(id: Int, isFavorite: Boolean) {
        viewModelScope.launch { repository.togglePoemFavorite(id, !isFavorite) }
    }

    fun toggleStoryFavorite(id: Int, isFavorite: Boolean) {
        viewModelScope.launch { repository.toggleStoryFavorite(id, !isFavorite) }
    }

    fun toggleQuoteFavorite(id: Int, isFavorite: Boolean) {
        viewModelScope.launch { repository.toggleQuoteFavorite(id, !isFavorite) }
    }

    fun toggleRiddleFavorite(id: Int, isFavorite: Boolean) {
        viewModelScope.launch { repository.toggleRiddleFavorite(id, !isFavorite) }
    }

    fun toggleProverbFavorite(id: Int, isFavorite: Boolean) {
        viewModelScope.launch { repository.toggleProverbFavorite(id, !isFavorite) }
    }

    fun toggleTipFavorite(id: Int, isFavorite: Boolean) {
        viewModelScope.launch { repository.toggleTipFavorite(id, !isFavorite) }
    }

    fun updateStoryReadingProgress(id: Int, progress: Float) {
        viewModelScope.launch { repository.updateStoryProgress(id, progress) }
    }

    fun incrementSmsViewCount(id: Int) {
        viewModelScope.launch { repository.incrementSmsView(id) }
    }

    fun incrementPoemViewCount(id: Int) {
        viewModelScope.launch { repository.incrementPoemView(id) }
    }

    fun incrementStoryViewCount(id: Int) {
        viewModelScope.launch { repository.incrementStoryView(id) }
    }

    fun incrementQuoteViewCount(id: Int) {
        viewModelScope.launch { repository.incrementQuoteView(id) }
    }

    fun incrementRiddleViewCount(id: Int) {
        viewModelScope.launch { repository.incrementRiddleView(id) }
    }

    fun incrementProverbViewCount(id: Int) {
        viewModelScope.launch { repository.incrementProverbView(id) }
    }

    fun incrementTipViewCount(id: Int) {
        viewModelScope.launch { repository.incrementTipView(id) }
    }

    fun rateSms(id: Int, rating: Float) {
        viewModelScope.launch { repository.updateSmsRating(id, rating) }
    }

    // --- Text-to-Speech (TTS) ---
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                _isTtsReady.value = true
            }
        }
    }

    fun speak(text: String) {
        if (_isTtsReady.value) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "love_speech")
            _isSpeaking.value = true
        }
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
    }

    // --- AI Romantic Writer ---
    fun generateAiContent(topic: String, style: String, targetLanguage: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiResult.value = null
            _aiError.value = null

            val systemInstruction = "You are SniqueSophie AI, a premium romantic writing assistant. " +
                    "Generate a unique, highly emotional, and beautiful love text, poem, or message in $targetLanguage " +
                    "matching the requested style ($style) and topic ($topic)."

            val prompt = "Write a beautiful romantic message. " +
                    "Topic: $topic. Style: $style. Language: $targetLanguage. " +
                    "Keep it highly descriptive and evocative. Avoid any introductory or conversational text, " +
                    "output ONLY the written romantic content itself."

            val result = GeminiRomanticHelper.generateLoveContent("$systemInstruction\n\n$prompt")

            if (result == "API_KEY_MISSING") {
                _aiError.value = "API_KEY_MISSING"
            } else if (result.startsWith("Error:") || result.startsWith("Network connection error:")) {
                _aiError.value = result
            } else {
                _aiResult.value = result
            }
            _isAiLoading.value = false
        }
    }

    fun clearAiState() {
        _aiResult.value = null
        _aiError.value = null
        _isAiLoading.value = false
    }

    override fun onCleared() {
        super.onCleared()
        tts?.shutdown()
    }
}

class LoveViewModelFactory(
    private val application: Application,
    private val repository: LoveRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoveViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoveViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
