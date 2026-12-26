package com.example.ui.components

import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import androidx.annotation.RawRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.audio.SoundEngine
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan

/**
 * Provides the shared SoundEngine to any embedded RawVideoPlayer so background music
 * cleanly pauses during video playback and video volume respects the user's audio settings.
 */
val LocalSoundEngine = staticCompositionLocalOf<SoundEngine?> { null }

/**
 * Reliable lifecycle-aware local raw MP4 video player with Play/Pause, Replay, fullscreen support,
 * and automatic background-music coordination so video audio never clashes with BGM.
 */
@Composable
fun RawVideoPlayer(
    @RawRes videoRes: Int? = null,
    customVideoUri: String? = null,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = true,
    showControls: Boolean = true,
    isFullscreen: Boolean = false,
    onToggleFullscreen: (() -> Unit)? = null,
    onCompleted: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val soundEngine = LocalSoundEngine.current
    val currentEngine by rememberUpdatedState(soundEngine)

    val sourceKey = customVideoUri ?: videoRes?.toString() ?: ""
    val videoUri = remember(videoRes, customVideoUri, context.packageName) {
        when {
            !customVideoUri.isNullOrBlank() -> Uri.parse(customVideoUri)
            videoRes != null -> Uri.parse("android.resource://${context.packageName}/$videoRes")
            else -> Uri.EMPTY
        }
    }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(autoPlay) }
    var hasEnded by remember { mutableStateOf(false) }
    var reportedPlaying by remember { mutableStateOf(false) }
    var progressFraction by remember { mutableStateOf(0f) }

    fun syncEngineState(playing: Boolean) {
        if (playing && !reportedPlaying) {
            reportedPlaying = true
            currentEngine?.onVideoPlaybackStarted()
        } else if (!playing && reportedPlaying) {
            reportedPlaying = false
            currentEngine?.onVideoPlaybackStopped()
        }
    }

    fun applyVideoVolume(mp: MediaPlayer?) {
        val engine = currentEngine ?: return
        val vol = if (!engine.musicEnabled) 0f else (0.35f + engine.musicVolume * 0.65f).coerceIn(0f, 1f)
        runCatching { mp?.setVolume(vol, vol) }
    }

    LaunchedEffect(isPlaying, videoViewRef) {
        syncEngineState(isPlaying)
        applyVideoVolume(mediaPlayerRef)
        while (isPlaying) {
            val v = videoViewRef
            if (v != null && v.duration > 0) {
                progressFraction = (v.currentPosition.toFloat() / v.duration.toFloat()).coerceIn(0f, 1f)
            }
            kotlinx.coroutines.delay(250L)
        }
    }

    DisposableEffect(sourceKey) {
        onDispose {
            syncEngineState(false)
            runCatching { videoViewRef?.stopPlayback() }
            mediaPlayerRef = null
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (isFullscreen) 0.dp else 16.dp))
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    tag = sourceKey
                    setOnPreparedListener { mp ->
                        mediaPlayerRef = mp
                        mp.isLooping = false
                        applyVideoVolume(mp)
                        if (autoPlay) {
                            start()
                            isPlaying = true
                        }
                    }
                    setOnCompletionListener {
                        isPlaying = false
                        hasEnded = true
                        progressFraction = 1f
                        onCompleted?.invoke()
                    }
                    setOnErrorListener { _, _, _ ->
                        isPlaying = false
                        hasEnded = true
                        onCompleted?.invoke()
                        true
                    }
                    if (videoUri != Uri.EMPTY) setVideoURI(videoUri)
                    videoViewRef = this
                }
            },
            update = { view ->
                applyVideoVolume(mediaPlayerRef)
                if (view.tag != sourceKey) {
                    view.tag = sourceKey
                    hasEnded = false
                    progressFraction = 0f
                    if (videoUri != Uri.EMPTY) {
                        view.setVideoURI(videoUri)
                        if (autoPlay) {
                            view.start()
                            isPlaying = true
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = showControls) {
                    val v = videoViewRef ?: return@clickable
                    if (v.isPlaying) {
                        v.pause()
                        isPlaying = false
                    } else {
                        if (hasEnded) {
                            v.seekTo(0)
                            hasEnded = false
                            progressFraction = 0f
                        }
                        v.start()
                        isPlaying = true
                    }
                }
        )

        if (showControls) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.62f))
            ) {
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { progressFraction },
                    color = MechaCyan,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(shape = CircleShape, color = ElectricBlue.copy(alpha = 0.9f)) {
                            IconButton(
                                onClick = {
                                    val v = videoViewRef ?: return@IconButton
                                    if (v.isPlaying) {
                                        v.pause()
                                        isPlaying = false
                                    } else {
                                        if (hasEnded) {
                                            v.seekTo(0)
                                            hasEnded = false
                                            progressFraction = 0f
                                        }
                                        v.start()
                                        isPlaying = true
                                    }
                                },
                                modifier = Modifier.testTag("video_play_pause_btn")
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause video" else "Play video",
                                    tint = Color.White
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = CosmicSurface.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, MechaCyan.copy(alpha = 0.6f))
                        ) {
                            IconButton(
                                onClick = {
                                    val v = videoViewRef ?: return@IconButton
                                    hasEnded = false
                                    progressFraction = 0f
                                    v.seekTo(0)
                                    v.start()
                                    isPlaying = true
                                },
                                modifier = Modifier.testTag("video_replay_btn")
                            ) {
                                Icon(Icons.Filled.Replay, contentDescription = "Replay video", tint = MechaCyan)
                            }
                        }
                    }
                    if (onToggleFullscreen != null) {
                        IconButton(
                            onClick = onToggleFullscreen,
                            modifier = Modifier.testTag("video_fullscreen_btn")
                        ) {
                            Icon(
                                imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                contentDescription = if (isFullscreen) "Exit fullscreen" else "Fullscreen",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
