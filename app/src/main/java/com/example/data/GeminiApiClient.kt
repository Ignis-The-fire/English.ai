package com.example.data

import com.example.model.ChatMessage
import com.example.model.Flashcard
import com.example.model.HelperLanguage
import com.example.model.LessonTopic
import com.example.model.QuizQuestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class GeminiApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    companion object {
        private const val ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
        const val FRIENDLY_ERROR = "Oops! Check your internet or API key 🔑"
    }

    suspend fun generateFlashcards(
        apiKey: String,
        topic: LessonTopic,
        language: HelperLanguage
    ): Result<List<Flashcard>> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(IllegalStateException(FRIENDLY_ERROR))
        }

        val translationInstruction = if (language == HelperLanguage.ENGLISH_ONLY) {
            "a 2-3 word super simple English meaning for a child"
        } else {
            "the exact ${language.nativePromptName} translation for a child"
        }

        val prompt = """
            Create 5 super easy A1 beginner English vocabulary flashcards for a young child learning English from zero.
            Topic: ${topic.title}
            Return ONLY a valid JSON array with 5 objects, each containing:
            - "word": short beginner English word
            - "translation": $translationInstruction
            - "emoji": 1 cheerful emoji matching the word
            - "phonetic": IPA or simple phonetic hint like "/dɒɡ/"
            - "example": 1 very short 4-6 word A1 English sentence using the word
        """.trimIndent()

        val bodyJson = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().put("text", prompt))
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.6)
                put("responseMimeType", "application/json")
            })
        }

        executeGeminiRequest(apiKey, bodyJson).mapCatching { rawText ->
            val cleaned = stripCodeFences(rawText)
            val array = JSONArray(cleaned)
            val cards = mutableListOf<Flashcard>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val word = obj.optString("word").trim()
                if (word.isNotEmpty()) {
                    cards.add(
                        Flashcard(
                            word = word,
                            translation = obj.optString("translation").trim(),
                            emoji = obj.optString("emoji", "✨").ifBlank { "✨" },
                            phonetic = obj.optString("phonetic", "").trim(),
                            example = obj.optString("example", "").trim()
                        )
                    )
                }
            }
            if (cards.isEmpty()) throw IllegalStateException(FRIENDLY_ERROR)
            cards.take(5)
        }
    }

    suspend fun generateQuiz(
        apiKey: String,
        topic: LessonTopic,
        flashcards: List<Flashcard>,
        language: HelperLanguage
    ): Result<List<QuizQuestion>> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(IllegalStateException(FRIENDLY_ERROR))
        }

        val wordsSummary = flashcards.joinToString(", ") { "${it.word} (${it.emoji} - ${it.translation})" }
        val nativeLang = language.nativePromptName

        val prompt = """
            Create a playful 5-question multiple-choice English quiz for a young child learning from zero.
            Topic: ${topic.title}
            Lesson words: $wordsSummary
            Return ONLY a valid JSON array with 5 objects. Each object must have:
            - "promptWord": the native word or simple clue (e.g. "${flashcards.firstOrNull()?.translation ?: "Dog"}")
            - "promptEmoji": 1 big visual emoji matching the answer
            - "promptHint": short kid-friendly question in English + ($nativeLang) if helpful, e.g. "Which English word matches this?"
            - "options": array of exactly 3 distinct English word choices
            - "correctIndex": integer 0, 1, or 2 pointing to the right option in "options"
            - "encouragementHint": gentle 1-sentence retry hint with an emoji if they pick wrong
        """.trimIndent()

        val bodyJson = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().put("text", prompt))
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.7)
                put("responseMimeType", "application/json")
            })
        }

        executeGeminiRequest(apiKey, bodyJson).mapCatching { rawText ->
            val cleaned = stripCodeFences(rawText)
            val array = JSONArray(cleaned)
            val questions = mutableListOf<QuizQuestion>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val optsJson = obj.optJSONArray("options") ?: continue
                val options = mutableListOf<String>()
                for (j in 0 until optsJson.length()) {
                    val opt = optsJson.optString(j).trim()
                    if (opt.isNotEmpty()) options.add(opt)
                }
                val correctIndex = obj.optInt("correctIndex", 0)
                if (options.size == 3 && correctIndex in 0..2) {
                    questions.add(
                        QuizQuestion(
                            promptWord = obj.optString("promptWord", "").trim(),
                            promptEmoji = obj.optString("promptEmoji", "🌟").ifBlank { "🌟" },
                            promptHint = obj.optString("promptHint", "Pick the right English word!").trim(),
                            options = options,
                            correctIndex = correctIndex,
                            encouragementHint = obj.optString("encouragementHint", "Almost! Try one more time 🌟").trim()
                        )
                    )
                }
            }
            if (questions.isEmpty()) throw IllegalStateException(FRIENDLY_ERROR)
            questions.take(5)
        }
    }

    suspend fun sendBuddyMessage(
        apiKey: String,
        history: List<ChatMessage>,
        userMessage: String,
        language: HelperLanguage
    ): Result<String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(IllegalStateException(FRIENDLY_ERROR))
        }

        val systemPrompt =
            "You are Buddy, a warm, super patient English teacher for a young child learning English from zero. " +
                "Always use very simple A1 beginner words, keep replies under 3 short sentences, use encouraging emojis, " +
                "include phonetic pronunciation hints for new words, and translate key words into ${language.nativePromptName} in parentheses. " +
                "End every reply with one super easy question."

        val contentsArray = JSONArray().apply {
            history.takeLast(10).forEach { msg ->
                put(JSONObject().apply {
                    put("role", if (msg.isFromUser) "user" else "model")
                    put("parts", JSONArray().apply {
                        put(JSONObject().put("text", msg.text))
                    })
                })
            }
            put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().apply {
                    put(JSONObject().put("text", userMessage))
                })
            })
        }

        val bodyJson = JSONObject().apply {
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().put("text", systemPrompt))
                })
            })
            put("contents", contentsArray)
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.75)
                put("maxOutputTokens", 220)
            })
        }

        executeGeminiRequest(apiKey, bodyJson).map { it.trim() }
    }

    private fun executeGeminiRequest(apiKey: String, payload: JSONObject): Result<String> {
        return try {
            val request = Request.Builder()
                .url(ENDPOINT)
                .addHeader("x-goog-api-key", apiKey.trim())
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return Result.failure(IOException(FRIENDLY_ERROR))
                }
                val json = JSONObject(rawBody)
                val candidates = json.optJSONArray("candidates")
                    ?: return Result.failure(IllegalStateException(FRIENDLY_ERROR))
                val firstCandidate = candidates.optJSONObject(0)
                    ?: return Result.failure(IllegalStateException(FRIENDLY_ERROR))
                val content = firstCandidate.optJSONObject("content")
                    ?: return Result.failure(IllegalStateException(FRIENDLY_ERROR))
                val parts = content.optJSONArray("parts")
                    ?: return Result.failure(IllegalStateException(FRIENDLY_ERROR))
                val text = parts.optJSONObject(0)?.optString("text").orEmpty()
                if (text.isBlank()) {
                    Result.failure(IllegalStateException(FRIENDLY_ERROR))
                } else {
                    Result.success(text)
                }
            }
        } catch (_: Exception) {
            Result.failure(IOException(FRIENDLY_ERROR))
        }
    }

    private fun stripCodeFences(raw: String): String {
        val trimmed = raw.trim()
        return if (trimmed.startsWith("```")) {
            trimmed
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
        } else {
            trimmed
        }
    }
}
