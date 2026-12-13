package com.example.data

import com.example.model.ChatMessage
import com.example.model.Flashcard
import com.example.model.HelperLanguage
import com.example.model.LessonTopic
import com.example.model.QuizQuestion
import kotlinx.coroutines.flow.Flow

data class LessonLoadResult(
    val cards: List<Flashcard>,
    val isFromCacheOrOffline: Boolean,
    val errorMessage: String? = null
)

data class QuizLoadResult(
    val questions: List<QuizQuestion>,
    val isFromOfflineFallback: Boolean,
    val errorMessage: String? = null
)

class EnglishRepository(
    private val settingsDataStore: SettingsDataStore,
    private val geminiApiClient: GeminiApiClient
) {
    val settingsFlow: Flow<UserSettings> = settingsDataStore.settingsFlow

    suspend fun saveSetup(apiKey: String, language: HelperLanguage) {
        settingsDataStore.saveSetup(apiKey, language)
    }

    suspend fun markSetupSeen() {
        settingsDataStore.markSetupSeen()
    }

    suspend fun addDailyStars(count: Int) {
        settingsDataStore.addDailyStars(count)
    }

    suspend fun loadInitialCachedLesson(language: HelperLanguage): Pair<LessonTopic, List<Flashcard>>? {
        return settingsDataStore.getAnyLastCachedLesson()
    }

    suspend fun loadLessonFlashcards(
        apiKey: String,
        topic: LessonTopic,
        language: HelperLanguage,
        forceRefresh: Boolean = false
    ): LessonLoadResult {
        if (!forceRefresh) {
            val cached = settingsDataStore.getCachedLesson(topic, language)
            if (!cached.isNullOrEmpty() && apiKey.isBlank()) {
                return LessonLoadResult(
                    cards = cached,
                    isFromCacheOrOffline = true,
                    errorMessage = GeminiApiClient.FRIENDLY_ERROR
                )
            }
        }

        val remoteResult = geminiApiClient.generateFlashcards(apiKey, topic, language)
        if (remoteResult.isSuccess) {
            val cards = remoteResult.getOrThrow()
            settingsDataStore.cacheLesson(topic, language, cards)
            return LessonLoadResult(
                cards = cards,
                isFromCacheOrOffline = false,
                errorMessage = null
            )
        }

        val cached = settingsDataStore.getCachedLesson(topic, language)
        if (!cached.isNullOrEmpty()) {
            return LessonLoadResult(
                cards = cached,
                isFromCacheOrOffline = true,
                errorMessage = GeminiApiClient.FRIENDLY_ERROR
            )
        }

        val lastCached = settingsDataStore.getAnyLastCachedLesson()
        if (lastCached != null && !forceRefresh) {
            return LessonLoadResult(
                cards = AlphabetCatalog.starterCardsForOffline(topic, language),
                isFromCacheOrOffline = true,
                errorMessage = GeminiApiClient.FRIENDLY_ERROR
            )
        }

        return LessonLoadResult(
            cards = AlphabetCatalog.starterCardsForOffline(topic, language),
            isFromCacheOrOffline = true,
            errorMessage = GeminiApiClient.FRIENDLY_ERROR
        )
    }

    suspend fun loadQuizQuestions(
        apiKey: String,
        topic: LessonTopic,
        currentFlashcards: List<Flashcard>,
        language: HelperLanguage
    ): QuizLoadResult {
        val sourceCards = currentFlashcards.ifEmpty {
            settingsDataStore.getCachedLesson(topic, language)
                ?: AlphabetCatalog.starterCardsForOffline(topic, language)
        }

        if (apiKey.isNotBlank()) {
            val remote = geminiApiClient.generateQuiz(apiKey, topic, sourceCards, language)
            if (remote.isSuccess) {
                return QuizLoadResult(
                    questions = remote.getOrThrow(),
                    isFromOfflineFallback = false,
                    errorMessage = null
                )
            }
        }

        val fallbackQuestions = buildLocalQuizFromFlashcards(sourceCards, language)
        return QuizLoadResult(
            questions = fallbackQuestions,
            isFromOfflineFallback = true,
            errorMessage = if (apiKey.isBlank()) {
                "Playing offline quiz! Add your API key 🔑 for brand-new AI questions."
            } else {
                GeminiApiClient.FRIENDLY_ERROR
            }
        )
    }

    suspend fun askBuddy(
        apiKey: String,
        history: List<ChatMessage>,
        userMessage: String,
        language: HelperLanguage
    ): Result<String> {
        return geminiApiClient.sendBuddyMessage(apiKey, history, userMessage, language)
    }

    private fun buildLocalQuizFromFlashcards(
        cards: List<Flashcard>,
        language: HelperLanguage
    ): List<QuizQuestion> {
        if (cards.size < 3) return emptyList()
        return cards.take(5).mapIndexed { index, target ->
            val distractors = cards
                .filter { it.word != target.word }
                .shuffled()
                .take(2)
                .map { it.word }
            val allOptions = (distractors + target.word).shuffled()
            val correctIdx = allOptions.indexOf(target.word)
            val promptLabel = if (language == HelperLanguage.ENGLISH_ONLY || target.translation.isBlank()) {
                "Pick the matching word!"
            } else {
                target.translation
            }
            QuizQuestion(
                promptWord = promptLabel,
                promptEmoji = target.emoji,
                promptHint = "Question ${index + 1}: Tap the English word!",
                options = allOptions,
                correctIndex = correctIdx,
                encouragementHint = "Hint: Look at ${target.emoji} — starts with '${target.word.first()}'!"
            )
        }
    }
}
