package com.example.model

enum class AppTab(
    val label: String,
    val emoji: String
) {
    ALPHABET("Alphabet", "🔤"),
    LESSONS("Lessons", "📚"),
    QUIZ("Quiz", "⭐"),
    BUDDY("Buddy AI", "🦉")
}

enum class HelperLanguage(
    val code: String,
    val displayName: String,
    val flagEmoji: String,
    val nativePromptName: String
) {
    UZBEK("uz", "O'zbekcha (Uzbek)", "🇺🇿", "Uzbek"),
    RUSSIAN("ru", "Русский (Russian)", "🇷🇺", "Russian"),
    SPANISH("es", "Español (Spanish)", "🇪🇸", "Spanish"),
    ENGLISH_ONLY("en", "English Only", "🇬🇧", "simple English");

    companion object {
        fun fromCode(code: String?): HelperLanguage =
            entries.firstOrNull { it.code == code } ?: UZBEK
    }
}

data class AlphabetItem(
    val uppercase: Char,
    val lowercase: Char,
    val phonicSound: String,
    val word: String,
    val emoji: String,
    val colorIndex: Int
)

enum class LessonTopic(
    val id: String,
    val title: String,
    val emoji: String,
    val colorIndex: Int
) {
    ANIMALS("animals", "Animals", "🐶", 0),
    COLORS("colors", "Colors", "🎨", 1),
    NUMBERS("numbers", "Numbers 123", "🔢", 2),
    FOOD("food", "Food", "🍕", 3),
    FAMILY("family", "Family", "👨‍👩‍👧", 4),
    GREETINGS("greetings", "Greetings", "👋", 5)
}

data class Flashcard(
    val word: String,
    val translation: String,
    val emoji: String,
    val phonetic: String,
    val example: String
)

data class QuizQuestion(
    val promptWord: String,
    val promptEmoji: String,
    val promptHint: String,
    val options: List<String>,
    val correctIndex: Int,
    val encouragementHint: String
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val timestampMillis: Long = System.currentTimeMillis()
)
