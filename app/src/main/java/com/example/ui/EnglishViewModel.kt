package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.TtsManager
import com.example.data.AlphabetCatalog
import com.example.data.EnglishRepository
import com.example.data.GeminiApiClient
import com.example.data.SettingsDataStore
import com.example.data.UserSettings
import com.example.model.AlphabetItem
import com.example.model.AppTab
import com.example.model.ChatMessage
import com.example.model.Flashcard
import com.example.model.HelperLanguage
import com.example.model.LessonTopic
import com.example.model.QuizQuestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class LessonsUiState(
    val selectedTopic: LessonTopic = LessonTopic.ANIMALS,
    val flashcards: List<Flashcard> = emptyList(),
    val isLoading: Boolean = false,
    val isOfflineOrCached: Boolean = false,
    val errorMessage: String? = null
)

data class QuizUiState(
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isCorrectSelection: Boolean? = null,
    val wrongAttempts: Set<Int> = emptySet(),
    val correctFirstTryCount: Int = 0,
    val showCelebration: Boolean = false,
    val isCompleted: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class BuddyUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isTyping: Boolean = false,
    val errorMessage: String? = null
)

class EnglishViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = SettingsDataStore(application)
    private val geminiClient = GeminiApiClient()
    private val repository = EnglishRepository(dataStore, geminiClient)
    val ttsManager = TtsManager(application)

    private val _selectedTab = MutableStateFlow(AppTab.ALPHABET)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _settings = MutableStateFlow(
        UserSettings(
            userApiKey = "",
            helperLanguage = HelperLanguage.UZBEK,
            hasCompletedSetup = true,
            dailyStars = 0,
            lastTopicId = null
        )
    )
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private val _showSetupDialog = MutableStateFlow(false)
    val showSetupDialog: StateFlow<Boolean> = _showSetupDialog.asStateFlow()

    private val _activeAlphabetChar = MutableStateFlow<Char?>(null)
    val activeAlphabetChar: StateFlow<Char?> = _activeAlphabetChar.asStateFlow()

    private val _lessonsState = MutableStateFlow(LessonsUiState())
    val lessonsState: StateFlow<LessonsUiState> = _lessonsState.asStateFlow()

    private val _quizState = MutableStateFlow(QuizUiState())
    val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

    private val _buddyState = MutableStateFlow(BuddyUiState())
    val buddyState: StateFlow<BuddyUiState> = _buddyState.asStateFlow()

    val alphabetItems: List<AlphabetItem> = AlphabetCatalog.items

    private var didCheckFirstLaunch = false

    init {
        viewModelScope.launch {
            repository.settingsFlow.collectLatest { userSettings ->
                val previousLanguage = _settings.value.helperLanguage
                _settings.value = userSettings

                if (!didCheckFirstLaunch) {
                    didCheckFirstLaunch = true
                    if (!userSettings.hasCompletedSetup && !userSettings.hasApiKey) {
                        _showSetupDialog.value = true
                    }
                    seedWelcomeChat(userSettings.helperLanguage)
                    bootstrapLessons(userSettings)
                } else if (previousLanguage != userSettings.helperLanguage) {
                    seedWelcomeChat(userSettings.helperLanguage)
                    selectLessonTopic(_lessonsState.value.selectedTopic, forceRefresh = false)
                }
            }
        }
    }

    private suspend fun bootstrapLessons(userSettings: UserSettings) {
        val cachedPair = repository.loadInitialCachedLesson(userSettings.helperLanguage)
        if (cachedPair != null) {
            _lessonsState.update {
                it.copy(
                    selectedTopic = cachedPair.first,
                    flashcards = cachedPair.second,
                    isOfflineOrCached = true,
                    errorMessage = null
                )
            }
        } else {
            val starter = AlphabetCatalog.starterCardsForOffline(
                LessonTopic.ANIMALS,
                userSettings.helperLanguage
            )
            _lessonsState.update {
                it.copy(
                    selectedTopic = LessonTopic.ANIMALS,
                    flashcards = starter,
                    isOfflineOrCached = true,
                    errorMessage = null
                )
            }
        }
        if (_quizState.value.questions.isEmpty()) {
            loadQuiz(useGeminiIfAvailable = false)
        }
    }

    private fun seedWelcomeChat(language: HelperLanguage) {
        val greeting = when (language) {
            HelperLanguage.UZBEK ->
                "Hi! I am Buddy! 🦉 Hello (Salom)! Let's learn English together! 🌟 What is your name?"
            HelperLanguage.RUSSIAN ->
                "Hi! I am Buddy! 🦉 Hello (Привет)! Let's learn English together! 🌟 What is your name?"
            HelperLanguage.SPANISH ->
                "Hi! I am Buddy! 🦉 Hello (Hola)! Let's learn English together! 🌟 What is your name?"
            HelperLanguage.ENGLISH_ONLY ->
                "Hi! I am Buddy! 🦉 Let's learn English together! 🌟 What is your favorite color?"
        }
        _buddyState.update { current ->
            if (current.messages.isEmpty()) {
                current.copy(
                    messages = listOf(
                        ChatMessage(
                            id = "welcome",
                            text = greeting,
                            isFromUser = false
                        )
                    )
                )
            } else {
                current
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
        if (tab == AppTab.QUIZ && _quizState.value.questions.isEmpty() && !_quizState.value.isLoading) {
            loadQuiz(useGeminiIfAvailable = _settings.value.hasApiKey)
        }
    }

    fun openSetupDialog() {
        _showSetupDialog.value = true
    }

    fun dismissSetupDialog() {
        _showSetupDialog.value = false
        viewModelScope.launch {
            repository.markSetupSeen()
        }
    }

    fun saveSetup(apiKey: String, language: HelperLanguage) {
        _showSetupDialog.value = false
        viewModelScope.launch {
            repository.saveSetup(apiKey, language)
            val updated = repository.settingsFlow.first()
            if (updated.hasApiKey) {
                selectLessonTopic(_lessonsState.value.selectedTopic, forceRefresh = true)
            }
        }
    }

    fun speakAlphabet(item: AlphabetItem, slow: Boolean) {
        _activeAlphabetChar.value = item.uppercase
        val speechRate = if (slow) 0.60f else 0.85f
        val text = "${item.uppercase}. ${item.word}"
        ttsManager.speak(text, speechRate = speechRate, tagId = "alpha_${item.uppercase}")
    }

    fun speakFlashcard(card: Flashcard) {
        val text = "${card.word}. ${card.example}"
        ttsManager.speak(text, speechRate = 0.85f, tagId = "card_${card.word}")
    }

    fun speakText(text: String, tagId: String) {
        ttsManager.speak(text, speechRate = 0.85f, tagId = tagId)
    }

    fun selectLessonTopic(topic: LessonTopic, forceRefresh: Boolean = true) {
        viewModelScope.launch {
            _lessonsState.update {
                it.copy(
                    selectedTopic = topic,
                    isLoading = true,
                    errorMessage = null
                )
            }
            val currentSettings = _settings.value
            val result = repository.loadLessonFlashcards(
                apiKey = currentSettings.effectiveApiKey,
                topic = topic,
                language = currentSettings.helperLanguage,
                forceRefresh = forceRefresh
            )
            _lessonsState.update {
                it.copy(
                    selectedTopic = topic,
                    flashcards = result.cards,
                    isLoading = false,
                    isOfflineOrCached = result.isFromCacheOrOffline,
                    errorMessage = result.errorMessage
                )
            }
        }
    }

    fun loadQuiz(useGeminiIfAvailable: Boolean = true) {
        viewModelScope.launch {
            _quizState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    isCompleted = false,
                    currentIndex = 0,
                    selectedOptionIndex = null,
                    isCorrectSelection = null,
                    wrongAttempts = emptySet(),
                    correctFirstTryCount = 0,
                    showCelebration = false
                )
            }
            val currentSettings = _settings.value
            val topic = _lessonsState.value.selectedTopic
            val cards = _lessonsState.value.flashcards
            val keyToUse = if (useGeminiIfAvailable) currentSettings.effectiveApiKey else ""
            val result = repository.loadQuizQuestions(
                apiKey = keyToUse,
                topic = topic,
                currentFlashcards = cards,
                language = currentSettings.helperLanguage
            )
            _quizState.update {
                it.copy(
                    questions = result.questions,
                    isLoading = false,
                    errorMessage = if (useGeminiIfAvailable) result.errorMessage else null
                )
            }
        }
    }

    fun submitQuizAnswer(optionIndex: Int) {
        val state = _quizState.value
        val question = state.questions.getOrNull(state.currentIndex) ?: return
        if (state.isCorrectSelection == true) return

        val isCorrect = optionIndex == question.correctIndex
        if (isCorrect) {
            val earnedFirstTry = state.wrongAttempts.isEmpty()
            _quizState.update {
                it.copy(
                    selectedOptionIndex = optionIndex,
                    isCorrectSelection = true,
                    showCelebration = true,
                    correctFirstTryCount = it.correctFirstTryCount + if (earnedFirstTry) 1 else 0
                )
            }
            ttsManager.speak("Awesome! ${question.options[optionIndex]}!", speechRate = 0.9f, tagId = "quiz_win")
            viewModelScope.launch {
                repository.addDailyStars(1)
            }
        } else {
            _quizState.update {
                it.copy(
                    selectedOptionIndex = optionIndex,
                    isCorrectSelection = false,
                    wrongAttempts = it.wrongAttempts + optionIndex
                )
            }
        }
    }

    fun nextQuizQuestion() {
        val state = _quizState.value
        val nextIdx = state.currentIndex + 1
        if (nextIdx >= state.questions.size) {
            _quizState.update {
                it.copy(
                    isCompleted = true,
                    showCelebration = true
                )
            }
            ttsManager.speak("Great job! You finished the quiz!", speechRate = 0.85f, tagId = "quiz_done")
        } else {
            _quizState.update {
                it.copy(
                    currentIndex = nextIdx,
                    selectedOptionIndex = null,
                    isCorrectSelection = null,
                    wrongAttempts = emptySet(),
                    showCelebration = false
                )
            }
        }
    }

    fun sendBuddyMessage(rawText: String) {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty() || _buddyState.value.isTyping) return

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            text = trimmed,
            isFromUser = true
        )
        val historyBefore = _buddyState.value.messages

        _buddyState.update {
            it.copy(
                messages = it.messages + userMsg,
                isTyping = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val currentSettings = _settings.value
            val result = repository.askBuddy(
                apiKey = currentSettings.effectiveApiKey,
                history = historyBefore,
                userMessage = trimmed,
                language = currentSettings.helperLanguage
            )
            if (result.isSuccess) {
                val replyText = result.getOrThrow()
                val aiMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    text = replyText,
                    isFromUser = false
                )
                _buddyState.update {
                    it.copy(
                        messages = it.messages + aiMsg,
                        isTyping = false,
                        errorMessage = null
                    )
                }
            } else {
                _buddyState.update {
                    it.copy(
                        isTyping = false,
                        errorMessage = result.exceptionOrNull()?.message ?: GeminiApiClient.FRIENDLY_ERROR
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
