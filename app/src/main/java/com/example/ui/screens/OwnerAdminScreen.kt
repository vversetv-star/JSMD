package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppSettings
import com.example.data.model.CustomVideoLesson
import com.example.data.model.LessonCategory
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.TextSecondary

/**
 * Centralized Owner / Admin Control Panel (passcode-gated locally; configurable passcode, default "admin").
 * Lets the owner manage secret hero code, YouTube channel URL, custom real video lessons
 * (HTTPS URL or Android document picker video URI — zero fake links), and quick navigation
 * to Hero Creation / Worlds management.
 *
 * Security note: A client-side passcode provides convenient family/owner separation on device,
 * NOT production online backend security.
 */
@Composable
fun OwnerAdminScreen(
    settings: AppSettings,
    customLessons: List<CustomVideoLesson>,
    onUpdatePasscode: (String) -> Unit,
    onSaveSecretCode: (String) -> Unit,
    onSaveYoutubeUrl: (String) -> Unit,
    onResetWeeklyLock: () -> Unit,
    onResetSecretUnlock: () -> Unit,
    onAddCustomLesson: (CustomVideoLesson) -> Unit,
    onDeleteCustomLesson: (String) -> Unit,
    onOpenCreateHero: () -> Unit,
    onOpenHeroesManager: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var unlocked by remember { mutableStateOf(false) }
    var passInput by remember { mutableStateOf("") }
    var passError by remember { mutableStateOf(false) }

    var newSecretCode by remember(settings.secretCode) { mutableStateOf(settings.secretCode) }
    var newYtUrl by remember(settings.youtubeChannelUrl) { mutableStateOf(settings.youtubeChannelUrl) }
    var newOwnerPass by remember { mutableStateOf("") }

    // Custom video lesson form
    var lessonTitle by remember { mutableStateOf("") }
    var lessonUrl by remember { mutableStateOf("") }
    var lessonSteps by remember { mutableStateOf("") }
    var lessonCat by remember { mutableStateOf(LessonCategory.SUPERHERO_DRAWING) }
    var lessonDiff by remember { mutableStateOf("Beginner") }

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            lessonUrl = uri.toString()
        }
    }

    CosmicBackdrop(accentPrimary = ShadowPurple, accentSecondary = ElectricBlue, modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("owner_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back), tint = Color.White)
                }
                Column {
                    Text("OWNER / ADMIN PANEL", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    Text("Manage heroes, lessons, secret codes & links", style = MaterialTheme.typography.labelSmall, color = MechaCyan)
                }
            }

            if (!unlocked) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GlowingCard(accentColor = RadiantGold) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Lock, null, tint = RadiantGold, modifier = Modifier.padding(top = 4.dp))
                            Text("Enter Owner Passcode", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Default passcode is \"admin\" until you change it.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            OutlinedTextField(
                                value = passInput,
                                onValueChange = { passInput = it; passError = false },
                                label = { Text("Passcode") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                isError = passError,
                                modifier = Modifier.fillMaxWidth().testTag("owner_passcode_input")
                            )
                            if (passError) {
                                Text("Incorrect passcode.", color = CrimsonRed, style = MaterialTheme.typography.labelSmall)
                            }
                            Button(
                                onClick = {
                                    if (passInput.trim() == settings.ownerPasscode) {
                                        unlocked = true
                                    } else {
                                        passError = true
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("owner_unlock_btn")
                            ) {
                                Text("UNLOCK PANEL")
                            }
                            Text(
                                "Note: Local device passcode is for convenient owner/parent controls, not online server security.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        GlowingCard(accentColor = MechaCyan) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.AdminPanelSettings, null, tint = MechaCyan)
                                    Text("Quick Hero & Content Tools", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(onClick = onOpenCreateHero, modifier = Modifier.weight(1f).height(48.dp)) {
                                        Text("ADD HERO", style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(onClick = onOpenHeroesManager, modifier = Modifier.weight(1f).height(48.dp)) {
                                        Text("EDIT HEROES", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    // Secret Hero Controls
                    item {
                        GlowingCard(accentColor = ShadowPurple) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Secret Hero Unlock System", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = newSecretCode,
                                    onValueChange = { newSecretCode = it },
                                    label = { Text("Secret Unlock Code") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(onClick = { onSaveSecretCode(newSecretCode) }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                    Text("SAVE SECRET CODE")
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(onClick = onResetWeeklyLock, modifier = Modifier.weight(1f).height(48.dp)) {
                                        Text("RESET WEEK", style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(onClick = onResetSecretUnlock, modifier = Modifier.weight(1f).height(48.dp)) {
                                        Text("LOCK HERO", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    // Add Real Video Lesson (Local URI or HTTPS URL)
                    item {
                        GlowingCard(accentColor = NeonGreen) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Add Video Drawing Lesson", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Attach a real local video file or HTTPS MP4 link. No placeholder videos are added.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                OutlinedTextField(value = lessonTitle, onValueChange = { lessonTitle = it }, label = { Text("Lesson Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = lessonUrl, onValueChange = { lessonUrl = it }, label = { Text("Video URL (https://...) or Local URI") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedButton(
                                    onClick = { videoPicker.launch(arrayOf("video/*")) },
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.Filled.VideoFile, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("PICK VIDEO FILE FROM DEVICE")
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    listOf("Beginner", "Medium", "Advanced").forEach { d ->
                                        FilterChip(
                                            selected = lessonDiff == d,
                                            onClick = { lessonDiff = d },
                                            label = { Text(d, style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        )
                                    }
                                }
                                OutlinedTextField(value = lessonSteps, onValueChange = { lessonSteps = it }, label = { Text("Step-by-Step Instructions") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        if (lessonTitle.isNotBlank() && lessonUrl.isNotBlank()) {
                                            onAddCustomLesson(
                                                CustomVideoLesson(
                                                    id = "cl_${System.currentTimeMillis()}",
                                                    title = lessonTitle.trim(),
                                                    category = lessonCat.label,
                                                    difficulty = lessonDiff,
                                                    videoUrlOrUri = lessonUrl.trim(),
                                                    stepsText = lessonSteps.trim().ifEmpty { "Follow along with the video step by step!" }
                                                )
                                            )
                                            lessonTitle = ""; lessonUrl = ""; lessonSteps = ""
                                        }
                                    },
                                    enabled = lessonTitle.isNotBlank() && lessonUrl.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color(0xFF042614)),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.Filled.AddCircle, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("PUBLISH LESSON")
                                }
                            }
                        }
                    }

                    if (customLessons.isNotEmpty()) {
                        items(customLessons, key = { it.id }) { cl ->
                            GlowingCard(accentColor = ElectricBlue) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cl.title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("${cl.category} • ${cl.difficulty}", style = MaterialTheme.typography.labelSmall, color = MechaCyan)
                                    }
                                    IconButton(onClick = { onDeleteCustomLesson(cl.id) }) {
                                        Icon(Icons.Filled.Delete, "Delete lesson", tint = CrimsonRed)
                                    }
                                }
                            }
                        }
                    }

                    // Channel & Passcode
                    item {
                        GlowingCard(accentColor = RadiantGold) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("YouTube Channel & Security", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                OutlinedTextField(value = newYtUrl, onValueChange = { newYtUrl = it }, label = { Text("YouTube Channel URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Button(onClick = { onSaveYoutubeUrl(newYtUrl) }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("SAVE CHANNEL LINK") }
                                Spacer(Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = newOwnerPass,
                                    onValueChange = { newOwnerPass = it },
                                    label = { Text("New Owner Passcode (min 4 chars)") },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        if (newOwnerPass.trim().length >= 4) {
                                            onUpdatePasscode(newOwnerPass.trim())
                                            newOwnerPass = ""
                                        }
                                    },
                                    enabled = newOwnerPass.trim().length >= 4,
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) { Text("UPDATE PASSCODE") }
                            }
                        }
                    }
                }
            }
        }
    }
}
