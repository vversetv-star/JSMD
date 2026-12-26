package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.RawVideoPlayer
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.RadiantGold

/**
 * Startup sequence playing the user's two uploaded JNSP cinematic intro clips in order.
 * Plays only once per app launch session and includes an instant Skip Intro button.
 */
@Composable
fun IntroSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clips = remember { listOf(R.raw.vid_intro_1, R.raw.vid_intro_2) }
    var clipIndex by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        RawVideoPlayer(
            videoRes = clips[clipIndex],
            autoPlay = true,
            showControls = false,
            isFullscreen = true,
            onCompleted = {
                if (clipIndex < clips.lastIndex) {
                    clipIndex++
                } else {
                    onFinished()
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Subtle bottom vignette + welcome copy
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                    )
                )
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = CosmicSurface.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = if (clipIndex == 0) "JNSP GAMES & ADVENTURES • SCENE 1/2" else "JNSP MYSTERIOUS DRAWING • SCENE 2/2",
                        style = MaterialTheme.typography.labelSmall,
                        color = RadiantGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                AnimatedVisibility(visible = clipIndex == clips.lastIndex, enter = fadeIn(), exit = fadeOut()) {
                    Text(
                        text = "WELCOME TO THE WORLD OF SUPERHERO DRAWING!",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (clipIndex == 0) {
                        Button(
                            onClick = { clipIndex = 1 },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicSurface.copy(alpha = 0.85f), contentColor = MechaCyan),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("NEXT SCENE")
                        }
                    }
                    Button(
                        onClick = onFinished,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp).testTag("skip_intro_btn")
                    ) {
                        Text("ENTER JSMD", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Filled.SkipNext, contentDescription = "Skip intro")
                    }
                }
            }
        }
    }
}
