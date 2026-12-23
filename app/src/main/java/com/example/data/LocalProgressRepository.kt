package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CategoryStats
import com.example.model.CrisisCategory
import com.example.model.UserProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.UUID

private val Context.localPulseStore: DataStore<Preferences> by preferencesDataStore(name = "world_pulse_local_v2")

data class LocalMissionRecord(
    val id: String,
    val sessionType: String,
    val title: String,
    val outcome: String,
    val score: Int,
    val detailSummary: String,
    val timestampMillis: Long,
)

class LocalProgressRepository(private val context: Context) {

    private object Keys {
        val BEST_SCORE = intPreferencesKey("best_score")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val TOTAL_GAMES = intPreferencesKey("total_games")
        val TOTAL_ANSWERED = intPreferencesKey("total_answered")
        val TOTAL_CORRECT = intPreferencesKey("total_correct")
        val TIMER_ENABLED = booleanPreferencesKey("timer_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val UNLOCKED_ENDINGS = stringSetPreferencesKey("unlocked_endings")
        val CAMPAIGNS_COMPLETED = intPreferencesKey("campaigns_completed")
        val MISSION_HISTORY_JSON = stringPreferencesKey("mission_history_json")

        fun catAnswered(category: CrisisCategory) = intPreferencesKey("cat_ans_${category.name}")
        fun catCorrect(category: CrisisCategory) = intPreferencesKey("cat_cor_${category.name}")
    }

    val progressFlow: Flow<UserProgress> = context.localPulseStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            val stats = CrisisCategory.entries.associateWith { category ->
                CategoryStats(
                    answered = prefs[Keys.catAnswered(category)] ?: 0,
                    correct = prefs[Keys.catCorrect(category)] ?: 0,
                )
            }
            UserProgress(
                bestScore = prefs[Keys.BEST_SCORE] ?: 0,
                bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
                totalGames = prefs[Keys.TOTAL_GAMES] ?: 0,
                totalAnswered = prefs[Keys.TOTAL_ANSWERED] ?: 0,
                totalCorrect = prefs[Keys.TOTAL_CORRECT] ?: 0,
                timerEnabled = prefs[Keys.TIMER_ENABLED] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                darkTheme = prefs[Keys.DARK_THEME] ?: true,
                categoryStats = stats,
                unlockedEndings = prefs[Keys.UNLOCKED_ENDINGS] ?: emptySet(),
                campaignsCompleted = prefs[Keys.CAMPAIGNS_COMPLETED] ?: 0,
            )
        }

    val historyFlow: Flow<List<LocalMissionRecord>> = context.localPulseStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            parseHistory(prefs[Keys.MISSION_HISTORY_JSON].orEmpty())
        }

    suspend fun recordQuizSession(
        title: String,
        outcome: String,
        score: Int,
        bestStreak: Int,
        answered: Int,
        correct: Int,
        detailSummary: String,
        perCategory: Map<CrisisCategory, CategoryStats>,
    ) {
        context.localPulseStore.edit { prefs ->
            prefs[Keys.BEST_SCORE] = maxOf(prefs[Keys.BEST_SCORE] ?: 0, score.coerceAtLeast(0))
            prefs[Keys.BEST_STREAK] = maxOf(prefs[Keys.BEST_STREAK] ?: 0, bestStreak.coerceAtLeast(0))
            prefs[Keys.TOTAL_GAMES] = (prefs[Keys.TOTAL_GAMES] ?: 0) + 1
            prefs[Keys.TOTAL_ANSWERED] = (prefs[Keys.TOTAL_ANSWERED] ?: 0) + answered.coerceAtLeast(0)
            prefs[Keys.TOTAL_CORRECT] = (prefs[Keys.TOTAL_CORRECT] ?: 0) + correct.coerceIn(0, answered.coerceAtLeast(0))

            perCategory.forEach { (category, delta) ->
                if (delta.answered <= 0) return@forEach
                val aKey = Keys.catAnswered(category)
                val cKey = Keys.catCorrect(category)
                prefs[aKey] = (prefs[aKey] ?: 0) + delta.answered
                prefs[cKey] = (prefs[cKey] ?: 0) + delta.correct.coerceIn(0, delta.answered)
            }

            val updated = listOf(
                LocalMissionRecord(
                    id = UUID.randomUUID().toString(),
                    sessionType = "QUIZ",
                    title = title,
                    outcome = outcome,
                    score = score.coerceAtLeast(0),
                    detailSummary = detailSummary,
                    timestampMillis = System.currentTimeMillis(),
                )
            ) + parseHistory(prefs[Keys.MISSION_HISTORY_JSON].orEmpty())
            prefs[Keys.MISSION_HISTORY_JSON] = encodeHistory(updated.take(25))
        }
    }

    suspend fun recordCampaignEnding(
        campaignTitle: String,
        endingId: String,
        endingTitle: String,
        score: Int,
        pathwaySummary: String,
    ) {
        context.localPulseStore.edit { prefs ->
            val currentSet = prefs[Keys.UNLOCKED_ENDINGS] ?: emptySet()
            prefs[Keys.UNLOCKED_ENDINGS] = currentSet + endingId
            prefs[Keys.CAMPAIGNS_COMPLETED] = (prefs[Keys.CAMPAIGNS_COMPLETED] ?: 0) + 1
            prefs[Keys.BEST_SCORE] = maxOf(prefs[Keys.BEST_SCORE] ?: 0, score.coerceAtLeast(0))

            val updated = listOf(
                LocalMissionRecord(
                    id = UUID.randomUUID().toString(),
                    sessionType = "CAMPAIGN",
                    title = campaignTitle,
                    outcome = endingTitle,
                    score = score.coerceAtLeast(0),
                    detailSummary = pathwaySummary,
                    timestampMillis = System.currentTimeMillis(),
                )
            ) + parseHistory(prefs[Keys.MISSION_HISTORY_JSON].orEmpty())
            prefs[Keys.MISSION_HISTORY_JSON] = encodeHistory(updated.take(25))
        }
    }

    suspend fun setTimerEnabled(enabled: Boolean) {
        context.localPulseStore.edit { it[Keys.TIMER_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.localPulseStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.localPulseStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun resetAllProgress() {
        context.localPulseStore.edit { prefs ->
            val darkTheme = prefs[Keys.DARK_THEME] ?: true
            val timerEnabled = prefs[Keys.TIMER_ENABLED] ?: true
            val hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true
            prefs.clear()
            prefs[Keys.DARK_THEME] = darkTheme
            prefs[Keys.TIMER_ENABLED] = timerEnabled
            prefs[Keys.HAPTICS_ENABLED] = hapticsEnabled
        }
    }

    private fun parseHistory(raw: String): List<LocalMissionRecord> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        LocalMissionRecord(
                            id = obj.optString("id"),
                            sessionType = obj.optString("sessionType", "QUIZ"),
                            title = obj.optString("title"),
                            outcome = obj.optString("outcome"),
                            score = obj.optInt("score", 0),
                            detailSummary = obj.optString("detailSummary"),
                            timestampMillis = obj.optLong("timestampMillis", 0L),
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeHistory(items: List<LocalMissionRecord>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("sessionType", item.sessionType)
                    put("title", item.title)
                    put("outcome", item.outcome)
                    put("score", item.score)
                    put("detailSummary", item.detailSummary)
                    put("timestampMillis", item.timestampMillis)
                }
            )
        }
        return arr.toString()
    }
}
