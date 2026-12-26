package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppSettings
import com.example.data.model.CanvasBackground
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.components.JsmdDrawableImage
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    settings: AppSettings,
    totalStars: Int,
    savedArtCount: Int,
    unlockedBadges: Int,
    onToggleSfx: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onMusicVolumeChange: (Float) -> Unit = {},
    onSfxVolumeChange: (Float) -> Unit = {},
    onTestSfx: () -> Unit = {},
    onToggleAnimations: (Boolean) -> Unit = {},
    onToggleReducedMotion: (Boolean) -> Unit = {},
    onLanguageChange: (String) -> Unit = {},
    onDrawingSensitivityChange: (Float) -> Unit = {},
    onClearUniverseData: () -> Unit = {},
    onOpenOwnerAdmin: () -> Unit = {},
    onDefaultBgChange: (CanvasBackground) -> Unit,
    onReplayTutorial: () -> Unit,
    onReplayIntro: () -> Unit = {},
    onOpenChannel: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var showClearConfirm by remember { mutableStateOf(false) }

    CosmicBackdrop(
        accentPrimary = ElectricBlue,
        accentSecondary = ShadowPurple,
        animate = settings.animationsEnabled && !settings.reducedMotion,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                }
                Text("SETTINGS & ACCESSIBILITY", style = MaterialTheme.typography.titleLarge, color = Color.White)
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Brand Card
                item {
                    GlowingCard(accentColor = MechaCyan) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            JsmdDrawableImage(
                                resId = R.drawable.img_jsmd_icon,
                                contentDescription = "JSMD icon",
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("JNSP MYSTERIOUS UNIVERSE", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                Text("JSMD • JNSP GAMES & ADVENTURES", style = MaterialTheme.typography.labelSmall, color = MechaCyan)
                                Text("$totalStars Stars  •  $savedArtCount Artworks  •  $unlockedBadges Badges", style = MaterialTheme.typography.bodyMedium, color = RadiantGold)
                            }
                        }
                    }
                }

                // Audio Settings
                item {
                    GlowingCard(accentColor = ElectricBlue) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Sound & Music", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                    Icon(
                                        if (settings.soundEffectsEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                                        contentDescription = null,
                                        tint = if (settings.soundEffectsEnabled) MechaCyan else TextSecondary
                                    )
                                    Column {
                                        Text("Sound Effects", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                                        Text("Button clicks, drawing, fill & rewards", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    }
                                }
                                Switch(
                                    checked = settings.soundEffectsEnabled,
                                    onCheckedChange = onToggleSfx,
                                    modifier = Modifier.testTag("switch_sfx")
                                )
                            }
                            if (settings.soundEffectsEnabled) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("SFX Vol", style = MaterialTheme.typography.labelSmall, color = MechaCyan, modifier = Modifier.width(56.dp))
                                    Slider(
                                        value = settings.sfxVolume,
                                        onValueChange = onSfxVolumeChange,
                                        onValueChangeFinished = onTestSfx,
                                        valueRange = 0f..1f,
                                        colors = SliderDefaults.colors(thumbColor = MechaCyan, activeTrackColor = MechaCyan),
                                        modifier = Modifier.weight(1f).testTag("slider_sfx_volume")
                                    )
                                    Text("${(settings.sfxVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.width(38.dp))
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                    Icon(
                                        if (settings.backgroundMusicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                                        contentDescription = null,
                                        tint = if (settings.backgroundMusicEnabled) RadiantGold else TextSecondary
                                    )
                                    Column {
                                        Text("Background Music", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                                        Text("Home, adventure, studio & secret themes", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    }
                                }
                                Switch(
                                    checked = settings.backgroundMusicEnabled,
                                    onCheckedChange = onToggleMusic,
                                    modifier = Modifier.testTag("switch_music")
                                )
                            }
                            if (settings.backgroundMusicEnabled) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("Music Vol", style = MaterialTheme.typography.labelSmall, color = RadiantGold, modifier = Modifier.width(56.dp))
                                    Slider(
                                        value = settings.musicVolume,
                                        onValueChange = onMusicVolumeChange,
                                        valueRange = 0f..1f,
                                        colors = SliderDefaults.colors(thumbColor = RadiantGold, activeTrackColor = RadiantGold),
                                        modifier = Modifier.weight(1f).testTag("slider_music_volume")
                                    )
                                    Text("${(settings.musicVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.width(38.dp))
                                }
                            }
                            Text(
                                "Settings are saved automatically and music pauses cleanly whenever a video plays.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                // Accessibility, Animations, Language & Drawing Sensitivity
                item {
                    GlowingCard(accentColor = MechaCyan) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Accessibility & Controls", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Animations", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                                    Text("Floating cards, arena bursts & cosmic stars", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Switch(checked = settings.animationsEnabled, onCheckedChange = onToggleAnimations)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Reduced Motion", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                                    Text("Calmer transitions for comfortable viewing", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Switch(checked = settings.reducedMotion, onCheckedChange = onToggleReducedMotion)
                            }
                            Text("Language Preference", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("en" to "English", "ur" to "Roman Urdu").forEach { (code, label) ->
                                    FilterChip(
                                        selected = settings.languageCode == code,
                                        onClick = { onLanguageChange(code) },
                                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Brush Feel", style = MaterialTheme.typography.labelSmall, color = MechaCyan, modifier = Modifier.width(64.dp))
                                Slider(
                                    value = settings.drawingSensitivity,
                                    onValueChange = onDrawingSensitivityChange,
                                    valueRange = 0.6f..1.8f,
                                    modifier = Modifier.weight(1f)
                                )
                                Text("${String.format(java.util.Locale.US, "%.1f", settings.drawingSensitivity)}x", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.width(34.dp))
                            }
                        }
                    }
                }

                // Default Canvas Background
                item {
                    GlowingCard(accentColor = ShadowPurple) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Palette, contentDescription = null, tint = ShadowPurple)
                                Text("Default Drawing Background", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CanvasBackground.entries.forEach { bg ->
                                    FilterChip(
                                        selected = settings.defaultBackground == bg,
                                        onClick = { onDefaultBgChange(bg) },
                                        label = { Text(bg.label, style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Guide, Owner Panel & Data Management
                item {
                    GlowingCard(accentColor = RadiantGold) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Guide, Owner Panel & Safety", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                "All drawings, fusions, hero customizations, and stars stay privately on this device.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Button(
                                onClick = onOpenOwnerAdmin,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_owner_panel")
                            ) {
                                Text("OPEN OWNER / ADMIN PANEL", style = MaterialTheme.typography.labelLarge)
                            }
                            Button(
                                onClick = onReplayTutorial,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_replay_tutorial")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("OPEN FIRST-TIME GUIDE", style = MaterialTheme.typography.labelLarge)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = onReplayIntro,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("settings_replay_intro")
                                ) {
                                    Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("INTRO", style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = onOpenChannel,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("settings_open_channel")
                                ) {
                                    Icon(Icons.Filled.SmartDisplay, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("CHANNEL", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            OutlinedButton(
                                onClick = { showClearConfirm = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_clear_data")
                            ) {
                                Text("RESET FUSIONS & MINI-GAME PROGRESS", color = Color(0xFFFF5A70), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = com.example.ui.theme.CosmicSurface,
            title = { Text("Reset Universe Progress?", color = Color.White) },
            text = { Text("This clears saved fusions, arena test count, daily challenge checks, and mini-game stats. Your saved artworks, custom heroes, and Secret Hero unlock will be preserved!", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        onClearUniverseData()
                        showClearConfirm = false
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFFFF2A4B))
                ) { Text("RESET") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showClearConfirm = false }) { Text("Cancel", color = Color.White) }
            }
        )
    }
}
