package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.annotation.RawRes
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class MusicTrack(@RawRes val rawRes: Int?) {
    NONE(null),
    HOME(R.raw.bgm_home),
    ADVENTURE(R.raw.bgm_adventure),
    SECRET(R.raw.bgm_secret),
    STUDIO(R.raw.bgm_studio)
}

/**
 * Full JSMD audio engine combining:
 * - Seamless looping stereo MediaPlayer background music per universe zone with smooth fade crossfades.
 * - Low-latency polyphonic SoundPool sound effects for UI, drawing, coloring, saving, quiz, and secret unlocks.
 * - Automatic video-playback ducking/pausing so intro, lesson, and reveal videos never clash with music.
 * - Smart rate-limiting and subtle pitch variation so drawing/tapping stays pleasant and never repetitive.
 */
class SoundEngine(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaPlayer: MediaPlayer? = null
    private var activeTrack: MusicTrack = MusicTrack.NONE
    private var desiredTrack: MusicTrack = MusicTrack.NONE
    private var fadeJob: Job? = null
    private var isAppInForeground: Boolean = true
    private var activeVideoCount: Int = 0
    private var currentPlayerVolume: Float = 0f

    @Volatile
    var sfxEnabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            if (field == value) return
            field = value
            syncMusicPlayback()
        }

    @Volatile
    var musicVolume: Float = 0.55f
        set(value) {
            field = value.coerceIn(0f, 1f)
            applyLiveMusicVolume()
        }

    @Volatile
    var sfxVolume: Float = 0.70f
        set(value) {
            field = value.coerceIn(0f, 1f)
        }

    // Throttling timestamps to prevent repetitive / overlapping sounds
    private var lastClickMs = 0L
    private var lastTransitionMs = 0L
    private var lastBrushMs = 0L
    private var lastFillMs = 0L

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(8)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val loadedSounds = mutableSetOf<Int>()
    private val sfxClickId: Int
    private val sfxTransitionId: Int
    private val sfxHeroSelectId: Int
    private val sfxDrawBrushId: Int
    private val sfxColorFillId: Int
    private val sfxSaveArtId: Int
    private val sfxQuizCorrectId: Int
    private val sfxQuizWrongId: Int
    private val sfxQuizCompleteId: Int
    private val sfxSecretDeniedId: Int
    private val sfxSecretUnlockId: Int
    private val sfxMissionRewardId: Int

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedSounds.add(sampleId)
            }
        }
        sfxClickId = soundPool.load(appContext, R.raw.sfx_click, 1)
        sfxTransitionId = soundPool.load(appContext, R.raw.sfx_transition, 1)
        sfxHeroSelectId = soundPool.load(appContext, R.raw.sfx_hero_select, 1)
        sfxDrawBrushId = soundPool.load(appContext, R.raw.sfx_draw_brush, 1)
        sfxColorFillId = soundPool.load(appContext, R.raw.sfx_color_fill, 1)
        sfxSaveArtId = soundPool.load(appContext, R.raw.sfx_save_art, 1)
        sfxQuizCorrectId = soundPool.load(appContext, R.raw.sfx_quiz_correct, 1)
        sfxQuizWrongId = soundPool.load(appContext, R.raw.sfx_quiz_wrong, 1)
        sfxQuizCompleteId = soundPool.load(appContext, R.raw.sfx_quiz_complete, 1)
        sfxSecretDeniedId = soundPool.load(appContext, R.raw.sfx_secret_denied, 1)
        sfxSecretUnlockId = soundPool.load(appContext, R.raw.sfx_secret_unlock, 2)
        sfxMissionRewardId = soundPool.load(appContext, R.raw.sfx_mission_reward, 2)
    }

    // --- SOUND SETTINGS & LIFECYCLE ---

    fun applySettings(
        musicEnabled: Boolean,
        sfxEnabled: Boolean,
        musicVolume: Float,
        sfxVolume: Float
    ) {
        this.sfxEnabled = sfxEnabled
        this.sfxVolume = sfxVolume.coerceIn(0f, 1f)
        this.musicVolume = musicVolume.coerceIn(0f, 1f)
        this.musicEnabled = musicEnabled
        syncMusicPlayback()
    }

    fun setMusicTrack(track: MusicTrack) {
        desiredTrack = track
        syncMusicPlayback()
    }

    fun onVideoPlaybackStarted() {
        activeVideoCount++
        syncMusicPlayback()
    }

    fun onVideoPlaybackStopped() {
        activeVideoCount = (activeVideoCount - 1).coerceAtLeast(0)
        syncMusicPlayback()
    }

    fun onAppPause() {
        isAppInForeground = false
        pausePlayerImmediate()
    }

    fun onAppResume() {
        isAppInForeground = true
        syncMusicPlayback()
    }

    // --- SOUND EFFECTS ---

    fun playClick() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        val now = System.currentTimeMillis()
        if (now - lastClickMs < 55L) return
        lastClickMs = now
        playSfx(sfxClickId, gain = 0.50f, rate = Random.nextFloat() * 0.08f + 0.96f)
    }

    fun playTransition() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        val now = System.currentTimeMillis()
        if (now - lastTransitionMs < 240L) return
        lastTransitionMs = now
        playSfx(sfxTransitionId, gain = 0.42f, rate = 1.0f)
    }

    fun playSelectHero() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playSfx(sfxHeroSelectId, gain = 0.65f, rate = 1.0f)
    }

    fun playBrushTick() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        val now = System.currentTimeMillis()
        if (now - lastBrushMs < 220L) return
        lastBrushMs = now
        playSfx(sfxDrawBrushId, gain = 0.34f, rate = Random.nextFloat() * 0.18f + 0.91f)
    }

    fun playColorFill() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        val now = System.currentTimeMillis()
        if (now - lastFillMs < 130L) return
        lastFillMs = now
        playSfx(sfxColorFillId, gain = 0.60f, rate = Random.nextFloat() * 0.14f + 0.94f)
    }

    fun playSaveArtwork() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playSfx(sfxSaveArtId, gain = 0.72f, rate = 1.0f)
    }

    fun playQuizCorrect() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playSfx(sfxQuizCorrectId, gain = 0.72f, rate = 1.0f)
    }

    fun playQuizWrong() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playSfx(sfxQuizWrongId, gain = 0.56f, rate = 1.0f)
    }

    fun playQuizComplete() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playSfx(sfxQuizCompleteId, gain = 0.78f, rate = 1.0f)
    }

    fun playSecretDenied() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playSfx(sfxSecretDeniedId, gain = 0.68f, rate = 1.0f)
    }

    fun playSecretUnlock() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playSfx(sfxSecretUnlockId, gain = 0.95f, rate = 1.0f)
    }

    fun playMissionReward() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playSfx(sfxMissionRewardId, gain = 0.80f, rate = 1.0f)
    }

    fun playPowerEffect() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        val rate = Random.nextFloat() * 0.24f + 0.92f
        playSfx(sfxHeroSelectId, gain = 0.72f, rate = rate)
        playSfx(sfxTransitionId, gain = 0.48f, rate = (rate * 1.15f).coerceAtMost(1.45f))
    }

    fun playArenaHit() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        val rate = Random.nextFloat() * 0.22f + 1.05f
        playSfx(sfxColorFillId, gain = 0.70f, rate = rate)
    }

    fun playFusionActivate() {
        if (!sfxEnabled || sfxVolume <= 0.01f) return
        playSfx(sfxSecretUnlockId, gain = 0.88f, rate = 1.04f)
    }

    fun playSuccess() {
        playMissionReward()
    }

    private fun playSfx(soundId: Int, gain: Float, rate: Float) {
        if (soundId == 0 || !loadedSounds.contains(soundId)) return
        val vol = (gain * sfxVolume).coerceIn(0f, 1f)
        runCatching {
            soundPool.play(soundId, vol, vol, 1, 0, rate)
        }
    }

    // --- BACKGROUND MUSIC ORCHESTRATION ---

    private fun syncMusicPlayback() {
        val shouldPlay = isAppInForeground &&
            musicEnabled &&
            musicVolume > 0.01f &&
            activeVideoCount == 0 &&
            desiredTrack != MusicTrack.NONE

        if (!shouldPlay) {
            fadeOutAndPause()
            return
        }

        if (activeTrack == desiredTrack && mediaPlayer != null) {
            fadeTo(targetVolume())
            return
        }

        crossfadeTo(desiredTrack)
    }

    private fun targetVolume(): Float {
        // Gentle ceiling so BGM stays child-friendly and never overpowers effects or voice
        return (musicVolume * 0.42f).coerceIn(0f, 0.48f)
    }

    private fun applyLiveMusicVolume() {
        if (activeVideoCount > 0 || !musicEnabled || !isAppInForeground) {
            syncMusicPlayback()
            return
        }
        val target = targetVolume()
        currentPlayerVolume = target
        runCatching { mediaPlayer?.setVolume(target, target) }
    }

    private fun crossfadeTo(nextTrack: MusicTrack) {
        val resId = nextTrack.rawRes ?: return
        fadeJob?.cancel()
        fadeJob = scope.launch {
            // Smooth fade-out of existing track
            val existing = mediaPlayer
            if (existing != null) {
                val startVol = currentPlayerVolume
                val steps = 8
                for (i in steps downTo 1) {
                    val v = startVol * (i.toFloat() / steps)
                    runCatching { existing.setVolume(v, v) }
                    delay(28L)
                }
                releasePlayerOnly()
            }

            if (!isAppInForeground || !musicEnabled || activeVideoCount > 0 || desiredTrack != nextTrack) {
                return@launch
            }

            val player = runCatching {
                MediaPlayer.create(appContext, resId)?.apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    isLooping = true
                    setVolume(0f, 0f)
                    start()
                }
            }.getOrNull() ?: return@launch

            mediaPlayer = player
            activeTrack = nextTrack
            currentPlayerVolume = 0f

            // Smooth fade-in
            val target = targetVolume()
            val stepsIn = 12
            for (i in 1..stepsIn) {
                if (mediaPlayer !== player || !musicEnabled || activeVideoCount > 0) break
                val v = target * (i.toFloat() / stepsIn)
                currentPlayerVolume = v
                runCatching { player.setVolume(v, v) }
                delay(35L)
            }
        }
    }

    private fun fadeTo(target: Float) {
        val player = mediaPlayer ?: return
        fadeJob?.cancel()
        fadeJob = scope.launch {
            runCatching {
                if (!player.isPlaying) {
                    player.start()
                }
            }
            val start = currentPlayerVolume
            val steps = 8
            for (i in 1..steps) {
                val v = start + (target - start) * (i.toFloat() / steps)
                currentPlayerVolume = v
                runCatching { player.setVolume(v, v) }
                delay(28L)
            }
        }
    }

    private fun fadeOutAndPause() {
        val player = mediaPlayer ?: return
        fadeJob?.cancel()
        fadeJob = scope.launch {
            val start = currentPlayerVolume
            val steps = 6
            for (i in steps downTo 1) {
                val v = start * (i.toFloat() / steps)
                runCatching { player.setVolume(v, v) }
                delay(22L)
            }
            currentPlayerVolume = 0f
            runCatching {
                if (player.isPlaying) player.pause()
            }
        }
    }

    private fun pausePlayerImmediate() {
        fadeJob?.cancel()
        currentPlayerVolume = 0f
        runCatching {
            if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
        }
    }

    private fun releasePlayerOnly() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
        activeTrack = MusicTrack.NONE
        currentPlayerVolume = 0f
    }

    fun release() {
        fadeJob?.cancel()
        releasePlayerOnly()
        runCatching { soundPool.release() }
    }
}
