package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CanvasBackground
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.Locale

private val Context.jsmdDataStore: DataStore<Preferences> by preferencesDataStore(name = "jsmd_settings")

const val DEFAULT_SECRET_CODE = "JNSP-HERO-2026"
const val DEFAULT_OWNER_PASSCODE = "admin"
const val DEFAULT_YOUTUBE_URL = "https://youtube.com/@superlokjnspvideos?si=--y9zBCXgQJvajNx"

data class AppSettings(
    val soundEffectsEnabled: Boolean = true,
    val backgroundMusicEnabled: Boolean = true,
    val musicVolume: Float = 0.55f,
    val sfxVolume: Float = 0.70f,
    val tutorialSeen: Boolean = false,
    val defaultBackground: CanvasBackground = CanvasBackground.WHITE,
    val secretHeroUnlocked: Boolean = false,
    val secretCode: String = DEFAULT_SECRET_CODE,
    val secretLastAttemptWeek: String = "",
    val secretLastAttemptTime: Long = 0L,
    val youtubeChannelUrl: String = DEFAULT_YOUTUBE_URL
)

object WeeklyAttemptPolicy {
    fun currentWeekKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            timeInMillis = nowMillis
        }
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        val month = cal.get(Calendar.MONTH)
        // Guard year-boundary ISO week numbering (e.g. Dec 31 in week 1)
        val adjustedYear = when {
            month == Calendar.DECEMBER && week == 1 -> year + 1
            month == Calendar.JANUARY && week >= 52 -> year - 1
            else -> year
        }
        return String.format(Locale.US, "%04d-W%02d", adjustedYear, week)
    }

    fun canAttemptThisWeek(lastAttemptWeek: String, nowMillis: Long = System.currentTimeMillis()): Boolean {
        return lastAttemptWeek.isBlank() || lastAttemptWeek != currentWeekKey(nowMillis)
    }

    fun millisUntilNextWeek(nowMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            timeInMillis = nowMillis
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis) {
                add(Calendar.WEEK_OF_YEAR, 1)
            }
        }
        return (cal.timeInMillis - nowMillis).coerceAtLeast(0L)
    }

    fun formatCountdown(millis: Long): String {
        val totalMinutes = (millis / 60_000L).coerceAtLeast(1L)
        val days = totalMinutes / (60L * 24L)
        val hours = (totalMinutes % (60L * 24L)) / 60L
        val mins = totalMinutes % 60L
        return when {
            days > 0 -> "${days}d ${hours}h remaining"
            hours > 0 -> "${hours}h ${mins}m remaining"
            else -> "${mins}m remaining"
        }
    }
}

class SettingsStore(private val context: Context) {
    private object Keys {
        val SFX = booleanPreferencesKey("sound_effects")
        val MUSIC = booleanPreferencesKey("bg_music")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume_v1")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume_v1")
        val TUTORIAL_SEEN = booleanPreferencesKey("tutorial_seen")
        val DEFAULT_BG = stringPreferencesKey("default_canvas_bg")
        val SECRET_UNLOCKED = booleanPreferencesKey("secret_hero_unlocked_v1")
        val SECRET_CODE = stringPreferencesKey("secret_code_v1")
        val SECRET_LAST_WEEK = stringPreferencesKey("secret_last_attempt_week_v1")
        val SECRET_LAST_TIME = longPreferencesKey("secret_last_attempt_time_v1")
        val YOUTUBE_URL = stringPreferencesKey("youtube_channel_url_v1")
    }

    val settingsFlow: Flow<AppSettings> = context.jsmdDataStore.data.map { prefs ->
        val bgName = prefs[Keys.DEFAULT_BG] ?: CanvasBackground.WHITE.name
        val bg = CanvasBackground.entries.firstOrNull { it.name == bgName } ?: CanvasBackground.WHITE
        AppSettings(
            soundEffectsEnabled = prefs[Keys.SFX] ?: true,
            backgroundMusicEnabled = prefs[Keys.MUSIC] ?: true,
            musicVolume = (prefs[Keys.MUSIC_VOLUME] ?: 0.55f).coerceIn(0f, 1f),
            sfxVolume = (prefs[Keys.SFX_VOLUME] ?: 0.70f).coerceIn(0f, 1f),
            tutorialSeen = prefs[Keys.TUTORIAL_SEEN] ?: false,
            defaultBackground = bg,
            secretHeroUnlocked = prefs[Keys.SECRET_UNLOCKED] ?: false,
            secretCode = prefs[Keys.SECRET_CODE]?.takeIf { it.isNotBlank() } ?: DEFAULT_SECRET_CODE,
            secretLastAttemptWeek = prefs[Keys.SECRET_LAST_WEEK] ?: "",
            secretLastAttemptTime = prefs[Keys.SECRET_LAST_TIME] ?: 0L,
            youtubeChannelUrl = prefs[Keys.YOUTUBE_URL]?.takeIf { it.isNotBlank() } ?: DEFAULT_YOUTUBE_URL
        )
    }

    suspend fun setSoundEffects(enabled: Boolean) {
        context.jsmdDataStore.edit { it[Keys.SFX] = enabled }
    }

    suspend fun setBackgroundMusic(enabled: Boolean) {
        context.jsmdDataStore.edit { it[Keys.MUSIC] = enabled }
    }

    suspend fun setMusicVolume(volume: Float) {
        context.jsmdDataStore.edit { it[Keys.MUSIC_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setSfxVolume(volume: Float) {
        context.jsmdDataStore.edit { it[Keys.SFX_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun markTutorialSeen() {
        context.jsmdDataStore.edit { it[Keys.TUTORIAL_SEEN] = true }
    }

    suspend fun resetTutorial() {
        context.jsmdDataStore.edit { it[Keys.TUTORIAL_SEEN] = false }
    }

    suspend fun setDefaultBackground(bg: CanvasBackground) {
        context.jsmdDataStore.edit { it[Keys.DEFAULT_BG] = bg.name }
    }

    suspend fun unlockSecretHero() {
        context.jsmdDataStore.edit { it[Keys.SECRET_UNLOCKED] = true }
    }

    suspend fun resetSecretHeroUnlock() {
        context.jsmdDataStore.edit {
            it[Keys.SECRET_UNLOCKED] = false
            it[Keys.SECRET_LAST_WEEK] = ""
            it[Keys.SECRET_LAST_TIME] = 0L
        }
    }

    suspend fun recordSecretAttempt(nowMillis: Long = System.currentTimeMillis()) {
        val wk = WeeklyAttemptPolicy.currentWeekKey(nowMillis)
        context.jsmdDataStore.edit {
            it[Keys.SECRET_LAST_WEEK] = wk
            it[Keys.SECRET_LAST_TIME] = nowMillis
        }
    }

    suspend fun clearWeeklyAttemptLock() {
        context.jsmdDataStore.edit {
            it[Keys.SECRET_LAST_WEEK] = ""
            it[Keys.SECRET_LAST_TIME] = 0L
        }
    }

    suspend fun setSecretCode(code: String) {
        val clean = code.trim().uppercase(Locale.US)
        if (clean.isNotEmpty()) {
            context.jsmdDataStore.edit { it[Keys.SECRET_CODE] = clean }
        }
    }

    suspend fun setYoutubeChannelUrl(url: String) {
        val clean = url.trim()
        if (clean.isNotEmpty()) {
            context.jsmdDataStore.edit { it[Keys.YOUTUBE_URL] = clean }
        }
    }
}
