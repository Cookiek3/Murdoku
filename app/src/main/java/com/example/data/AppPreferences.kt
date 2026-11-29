package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "murdoku_preferences")

data class UserSettings(
    val darkTheme: Boolean = false,
    val followSystemTheme: Boolean = true,
    val offlineTravelMode: Boolean = false,
    val autoCrossOnPlace: Boolean = true,
    val includeSolutionInPdf: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val detectiveName: String = "Inspecteur",
    val detectiveAvatarId: Int = 50,
    val lastDailySolvedDay: Long = -1L,
    val dailyStreakCount: Int = 0,
    val bestDailyStreak: Int = 0,
    val githubRepository: String = "",
    val hasCompletedIntro: Boolean = false,
    val hasCompletedTutorial: Boolean = false
)

class AppPreferences(private val context: Context) {
    private val keyDarkTheme = booleanPreferencesKey("dark_theme")
    private val keyFollowSystem = booleanPreferencesKey("follow_system")
    private val keyOfflineTravel = booleanPreferencesKey("offline_travel_mode")
    private val keyAutoCross = booleanPreferencesKey("auto_cross_on_place")
    private val keyPdfSolution = booleanPreferencesKey("include_pdf_solution")
    private val keySoundEffects = booleanPreferencesKey("sound_effects_enabled")
    private val keyDetectiveName = stringPreferencesKey("detective_name")
    private val keyDetectiveAvatarId = intPreferencesKey("detective_avatar_id")
    private val keyLastDailyDay = longPreferencesKey("last_daily_solved_day")
    private val keyDailyStreak = intPreferencesKey("daily_streak_count")
    private val keyBestDailyStreak = intPreferencesKey("best_daily_streak")
    private val keyGithubRepository = stringPreferencesKey("github_repository")
    private val keyHasCompletedIntro = booleanPreferencesKey("has_completed_intro")
    private val keyHasCompletedTutorial = booleanPreferencesKey("has_completed_tutorial")

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            darkTheme = prefs[keyDarkTheme] ?: false,
            followSystemTheme = prefs[keyFollowSystem] ?: true,
            offlineTravelMode = prefs[keyOfflineTravel] ?: false,
            autoCrossOnPlace = prefs[keyAutoCross] ?: true,
            includeSolutionInPdf = prefs[keyPdfSolution] ?: true,
            soundEffectsEnabled = prefs[keySoundEffects] ?: true,
            detectiveName = prefs[keyDetectiveName] ?: "Inspecteur",
            detectiveAvatarId = prefs[keyDetectiveAvatarId] ?: 50,
            lastDailySolvedDay = prefs[keyLastDailyDay] ?: -1L,
            dailyStreakCount = prefs[keyDailyStreak] ?: 0,
            bestDailyStreak = prefs[keyBestDailyStreak] ?: 0,
            githubRepository = prefs[keyGithubRepository] ?: "",
            hasCompletedIntro = prefs[keyHasCompletedIntro] ?: false,
            hasCompletedTutorial = prefs[keyHasCompletedTutorial] ?: false
        )
    }

    suspend fun setThemeMode(followSystem: Boolean, darkTheme: Boolean) {
        context.dataStore.edit {
            it[keyFollowSystem] = followSystem
            it[keyDarkTheme] = darkTheme
        }
    }

    suspend fun setOfflineTravelMode(enabled: Boolean) {
        context.dataStore.edit { it[keyOfflineTravel] = enabled }
    }

    suspend fun setAutoCrossOnPlace(enabled: Boolean) {
        context.dataStore.edit { it[keyAutoCross] = enabled }
    }

    suspend fun setIncludeSolutionInPdf(enabled: Boolean) {
        context.dataStore.edit { it[keyPdfSolution] = enabled }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[keySoundEffects] = enabled }
    }

    suspend fun setGithubRepository(repoSlug: String) {
        context.dataStore.edit { it[keyGithubRepository] = normalizeGithubRepoSlug(repoSlug) }
    }

    suspend fun setDetectiveProfile(name: String, avatarId: Int) {
        val cleanName = name.trim().ifEmpty { "Inspecteur" }
        context.dataStore.edit {
            it[keyDetectiveName] = cleanName
            it[keyDetectiveAvatarId] = avatarId
        }
    }

    suspend fun completeIntro(name: String, avatarId: Int) {
        val cleanName = name.trim().ifEmpty { "Inspecteur" }
        context.dataStore.edit {
            it[keyDetectiveName] = cleanName
            it[keyDetectiveAvatarId] = avatarId
            it[keyHasCompletedIntro] = true
        }
    }

    suspend fun resetIntro() {
        context.dataStore.edit {
            it[keyHasCompletedIntro] = false
        }
    }

    suspend fun completeTutorial() {
        context.dataStore.edit {
            it[keyHasCompletedTutorial] = true
        }
    }

    suspend fun resetTutorial() {
        context.dataStore.edit {
            it[keyHasCompletedTutorial] = false
        }
    }

    suspend fun recordDailyPuzzleSolved(todayDay: Long) {
        context.dataStore.edit { prefs ->
            val lastDay = prefs[keyLastDailyDay] ?: -1L
            if (lastDay == todayDay) return@edit
            val currentStreak = prefs[keyDailyStreak] ?: 0
            val newStreak = if (lastDay == todayDay - 1L) currentStreak + 1 else 1
            val best = maxOf(prefs[keyBestDailyStreak] ?: 0, newStreak)
            prefs[keyLastDailyDay] = todayDay
            prefs[keyDailyStreak] = newStreak
            prefs[keyBestDailyStreak] = best
        }
    }

    companion object {
        private val GITHUB_SLUG_REGEX = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")

        fun normalizeGithubRepoSlug(raw: String): String {
            val trimmed = raw.trim()
                .removePrefix("https://github.com/")
                .removePrefix("http://github.com/")
                .removePrefix("github.com/")
                .removeSuffix(".git")
                .trim('/')
            return if (GITHUB_SLUG_REGEX.matches(trimmed)) trimmed else ""
        }
    }
}
