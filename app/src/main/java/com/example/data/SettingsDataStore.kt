package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import com.example.model.Flashcard
import com.example.model.HelperLanguage
import com.example.model.LessonTopic
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.englishAiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "english_ai_prefs"
)

data class UserSettings(
    val userApiKey: String,
    val helperLanguage: HelperLanguage,
    val hasCompletedSetup: Boolean,
    val dailyStars: Int,
    val lastTopicId: String?
) {
    val effectiveApiKey: String
        get() {
            val userKey = userApiKey.trim()
            if (userKey.isNotEmpty()) return userKey
            val buildKey = BuildConfig.GEMINI_API_KEY.trim()
            return if (buildKey.isNotEmpty() && buildKey != "MY_GEMINI_API_KEY") buildKey else ""
        }

    val hasApiKey: Boolean
        get() = effectiveApiKey.isNotEmpty()
}

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val USER_API_KEY = stringPreferencesKey("gemini_api_key")
        val HELPER_LANGUAGE = stringPreferencesKey("helper_language")
        val SETUP_COMPLETED = booleanPreferencesKey("setup_completed")
        val DAILY_STARS = intPreferencesKey("daily_stars")
        val STARS_DATE = stringPreferencesKey("stars_date")
        val LAST_TOPIC_ID = stringPreferencesKey("last_topic_id")
        val CACHED_LESSONS_MAP = stringPreferencesKey("cached_lessons_map")
    }

    val settingsFlow: Flow<UserSettings> = context.englishAiDataStore.data.map { prefs ->
        val today = todayString()
        val storedDate = prefs[Keys.STARS_DATE]
        val stars = if (storedDate == today) (prefs[Keys.DAILY_STARS] ?: 0) else 0
        UserSettings(
            userApiKey = prefs[Keys.USER_API_KEY] ?: "",
            helperLanguage = HelperLanguage.fromCode(prefs[Keys.HELPER_LANGUAGE]),
            hasCompletedSetup = prefs[Keys.SETUP_COMPLETED] ?: false,
            dailyStars = stars,
            lastTopicId = prefs[Keys.LAST_TOPIC_ID]
        )
    }

    suspend fun saveSetup(apiKey: String, language: HelperLanguage) {
        context.englishAiDataStore.edit { prefs ->
            prefs[Keys.USER_API_KEY] = apiKey.trim()
            prefs[Keys.HELPER_LANGUAGE] = language.code
            prefs[Keys.SETUP_COMPLETED] = true
        }
    }

    suspend fun markSetupSeen() {
        context.englishAiDataStore.edit { prefs ->
            prefs[Keys.SETUP_COMPLETED] = true
        }
    }

    suspend fun addDailyStars(count: Int) {
        val today = todayString()
        context.englishAiDataStore.edit { prefs ->
            val current = if (prefs[Keys.STARS_DATE] == today) (prefs[Keys.DAILY_STARS] ?: 0) else 0
            prefs[Keys.STARS_DATE] = today
            prefs[Keys.DAILY_STARS] = current + count
        }
    }

    suspend fun cacheLesson(
        topic: LessonTopic,
        language: HelperLanguage,
        cards: List<Flashcard>
    ) {
        val cacheKey = "${topic.id}_${language.code}"
        val jsonArray = JSONArray().apply {
            cards.forEach { card ->
                put(JSONObject().apply {
                    put("word", card.word)
                    put("translation", card.translation)
                    put("emoji", card.emoji)
                    put("phonetic", card.phonetic)
                    put("example", card.example)
                })
            }
        }
        context.englishAiDataStore.edit { prefs ->
            val root = runCatching {
                JSONObject(prefs[Keys.CACHED_LESSONS_MAP] ?: "{}")
            }.getOrDefault(JSONObject())
            root.put(cacheKey, jsonArray)
            prefs[Keys.CACHED_LESSONS_MAP] = root.toString()
            prefs[Keys.LAST_TOPIC_ID] = topic.id
        }
    }

    suspend fun getCachedLesson(topic: LessonTopic, language: HelperLanguage): List<Flashcard>? {
        val prefs = context.englishAiDataStore.data.first()
        val rawMap = prefs[Keys.CACHED_LESSONS_MAP] ?: return null
        return runCatching {
            val root = JSONObject(rawMap)
            val cacheKey = "${topic.id}_${language.code}"
            val array = root.optJSONArray(cacheKey) ?: return@runCatching null
            parseFlashcardArray(array)
        }.getOrNull()
    }

    suspend fun getAnyLastCachedLesson(): Pair<LessonTopic, List<Flashcard>>? {
        val prefs = context.englishAiDataStore.data.first()
        val rawMap = prefs[Keys.CACHED_LESSONS_MAP] ?: return null
        val lastTopicId = prefs[Keys.LAST_TOPIC_ID]
        return runCatching {
            val root = JSONObject(rawMap)
            val keys = root.keys()
            var fallbackPair: Pair<LessonTopic, List<Flashcard>>? = null
            while (keys.hasNext()) {
                val key = keys.next()
                val topicId = key.substringBefore("_")
                val topic = LessonTopic.entries.firstOrNull { it.id == topicId } ?: continue
                val array = root.optJSONArray(key) ?: continue
                val cards = parseFlashcardArray(array)
                if (cards.isNotEmpty()) {
                    if (topic.id == lastTopicId) return@runCatching topic to cards
                    if (fallbackPair == null) fallbackPair = topic to cards
                }
            }
            fallbackPair
        }.getOrNull()
    }

    private fun parseFlashcardArray(array: JSONArray): List<Flashcard> {
        val result = mutableListOf<Flashcard>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val word = obj.optString("word").trim()
            if (word.isNotEmpty()) {
                result.add(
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
        return result
    }

    private fun todayString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
