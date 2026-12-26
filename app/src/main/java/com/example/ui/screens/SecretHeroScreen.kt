package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.AppSettings
import com.example.data.local.DEFAULT_OWNER_PASSCODE
import com.example.data.local.WeeklyAttemptPolicy
import com.example.data.model.ExtendedCatalog
import com.example.data.model.LibraryHero
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.components.RawVideoPlayer
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

/**
 * Full Kotlin/Compose implementation of the uploaded Secret Hero Unlock System
 * (`JNSP_Mysterious_Drawing_-_Secret_Hero_Unlock_System_e07c2183.html`) enhanced with
 * the strict once-per-calendar-week attempt limit and the real unlock reveal video.
 */
@Composable
fun SecretHeroScreen(
    settings: AppSettings,
    onSubmitSecretCode: (String, onResult: (Boolean) -> Unit) -> Unit,
    onDrawHero: (LibraryHero) -> Unit,
    onColorHero: (LibraryHero) -> Unit,
    onOwnerSaveCode: (String) -> Unit,
    onOwnerSaveYoutubeUrl: (String) -> Unit,
    onOwnerResetWeeklyAttempt: () -> Unit,
    onOwnerResetUnlock: () -> Unit,
    onPlaySuccessSound: () -> Unit,
    onPlayWrongSound: () -> Unit = {},
    onPlayQuizComplete: () -> Unit = onPlaySuccessSound,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val canAttempt = WeeklyAttemptPolicy.canAttemptThisWeek(settings.secretLastAttemptWeek)
    val countdownText = remember(settings.secretLastAttemptWeek, settings.secretLastAttemptTime) {
        WeeklyAttemptPolicy.formatCountdown(WeeklyAttemptPolicy.millisUntilNextWeek())
    }

    var showCodeDialog by remember { mutableStateOf(false) }
    var codeInput by remember { mutableStateOf("") }
    var codeFeedback by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    var showUnlockVideo by remember { mutableStateOf(false) }

    // Owner config modals
    var showOwnerAuth by remember { mutableStateOf(false) }
    var showOwnerPanel by remember { mutableStateOf(false) }
    var ownerPassInput by remember { mutableStateOf("") }
    var ownerAuthError by remember { mutableStateOf(false) }

    val secretHero = ExtendedCatalog.secretHero

    CosmicBackdrop(
        accentPrimary = ShadowPurple,
        accentSecondary = ElectricBlue,
        modifier = modifier
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("secret_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                        }
                        Column {
                            Text("SECRET HERO DISCOVERY", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text(
                                text = if (settings.secretHeroUnlocked) "Legendary Hero Unlocked!" else "Classified Transmission",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (settings.secretHeroUnlocked) NeonGreen else MechaCyan
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            ownerPassInput = ""
                            ownerAuthError = false
                            showOwnerAuth = true
                        },
                        modifier = Modifier.testTag("secret_owner_cfg_btn")
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = "Owner config", tint = RadiantGold)
                    }
                }
            }

            if (!settings.secretHeroUnlocked) {
                item {
                    LockedSecretHeroCard(
                        canAttempt = canAttempt,
                        countdownText = countdownText,
                        onOpenCodeDialog = {
                            codeInput = ""
                            codeFeedback = null
                            showCodeDialog = true
                        }
                    )
                }
            } else {
                item {
                    UnlockedShadowLegendSection(
                        hero = secretHero,
                        onDrawHero = { onDrawHero(secretHero) },
                        onColorHero = { onColorHero(secretHero) },
                        onReplayReveal = { showUnlockVideo = true },
                        onPlaySuccessSound = onPlaySuccessSound,
                        onPlayWrongSound = onPlayWrongSound,
                        onPlayQuizComplete = onPlayQuizComplete
                    )
                }
            }
        }
    }

    // Secret Code Entry Dialog
    if (showCodeDialog) {
        AlertDialog(
            onDismissRequest = { if (!isSubmitting) showCodeDialog = false },
            containerColor = CosmicSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Key, contentDescription = null, tint = RadiantGold)
                    Text("ENTER SECRET CODE", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "You get 1 secret code attempt per week. Enter carefully!",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = { if (!isSubmitting) codeInput = it.uppercase() },
                        label = { Text("Secret Code") },
                        singleLine = true,
                        enabled = canAttempt && !isSubmitting,
                        modifier = Modifier.fillMaxWidth().testTag("secret_code_input")
                    )
                    codeFeedback?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RadiantGold.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, RadiantGold)
                        ) {
                            Text(
                                text = msg,
                                color = RadiantGold,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(10.dp)
                            )
                        }
                    }
                    if (!canAttempt) {
                        Text(
                            "Next attempt available in: $countdownText",
                            style = MaterialTheme.typography.labelSmall,
                            color = MechaCyan
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isSubmitting || !canAttempt || codeInput.isBlank()) return@Button
                        isSubmitting = true
                        onSubmitSecretCode(codeInput) { success ->
                            isSubmitting = false
                            if (success) {
                                showCodeDialog = false
                                showUnlockVideo = true
                            } else {
                                codeFeedback = "NOT QUITE! YOUR NEXT CHANCE WILL ARRIVE NEXT WEEK."
                            }
                        }
                    },
                    enabled = canAttempt && !isSubmitting && codeInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = ShadowPurple, contentColor = Color.White),
                    modifier = Modifier.testTag("secret_submit_btn")
                ) {
                    Text("UNLOCK HERO")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCodeDialog = false }, enabled = !isSubmitting) { Text("Close") }
            }
        )
    }

    // Epic Unlock Reveal Video Overlay (uses real uploaded MP4!)
    if (showUnlockVideo) {
        Dialog(
            onDismissRequest = { showUnlockVideo = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                RawVideoPlayer(
                    videoRes = R.raw.vid_secret_unlock,
                    autoPlay = true,
                    showControls = true,
                    isFullscreen = true,
                    onCompleted = { showUnlockVideo = false },
                    modifier = Modifier.fillMaxSize()
                )
                Button(
                    onClick = { showUnlockVideo = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ShadowPurple, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .height(48.dp)
                ) {
                    Text("VIEW HERO")
                }
            }
        }
    }

    // Owner Passcode Auth Modal
    if (showOwnerAuth) {
        AlertDialog(
            onDismissRequest = { showOwnerAuth = false },
            containerColor = CosmicSurface,
            title = { Text("OWNER ACCESS", color = RadiantGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter the owner passcode to manage secret hero settings.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    OutlinedTextField(
                        value = ownerPassInput,
                        onValueChange = { ownerPassInput = it; ownerAuthError = false },
                        label = { Text("Passcode") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (ownerAuthError) {
                        Text("Incorrect owner passcode.", color = Color(0xFFFF6B6B), style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (ownerPassInput == DEFAULT_OWNER_PASSCODE) {
                        showOwnerAuth = false
                        showOwnerPanel = true
                    } else {
                        ownerAuthError = true
                    }
                }) { Text("Open Config") }
            },
            dismissButton = { TextButton(onClick = { showOwnerAuth = false }) { Text("Cancel") } }
        )
    }

    // Owner Config Panel
    if (showOwnerPanel) {
        var newCode by remember(settings.secretCode) { mutableStateOf(settings.secretCode) }
        var newUrl by remember(settings.youtubeChannelUrl) { mutableStateOf(settings.youtubeChannelUrl) }
        AlertDialog(
            onDismissRequest = { showOwnerPanel = false },
            containerColor = CosmicSurface,
            title = { Text("OWNER CONFIGURATION", color = MechaCyan, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newCode,
                        onValueChange = { newCode = it.uppercase() },
                        label = { Text("Secret Unlock Code") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newUrl,
                        onValueChange = { newUrl = it },
                        label = { Text("Official YouTube Channel URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { onOwnerResetWeeklyAttempt(); showOwnerPanel = false },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Reset Weekly Attempt Lock") }
                    OutlinedButton(
                        onClick = { onOwnerResetUnlock(); showOwnerPanel = false },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF6B6B)),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Reset Unlock Status (Lock Hero)") }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newCode.isNotBlank()) onOwnerSaveCode(newCode)
                    if (newUrl.trim().startsWith("http")) onOwnerSaveYoutubeUrl(newUrl)
                    showOwnerPanel = false
                }) { Text("Save Settings") }
            },
            dismissButton = { TextButton(onClick = { showOwnerPanel = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun LockedSecretHeroCard(
    canAttempt: Boolean,
    countdownText: String,
    onOpenCodeDialog: () -> Unit
) {
    val inf = rememberInfiniteTransition(label = "secret_q")
    val pulse by inf.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "q_pulse"
    )
    val floatY by inf.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sil_float"
    )

    GlowingCard(accentColor = ShadowPurple) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = ShadowPurple.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, ShadowPurple)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = MechaCyan, modifier = Modifier.size(16.dp))
                    Text("MYSTERIOUS LOCKED HERO", style = MaterialTheme.typography.labelSmall, color = MechaCyan)
                }
            }

            // Animated Silhouette + Glowing Question Mark
            Box(
                modifier = Modifier
                    .size(210.dp)
                    .offset { IntOffset(0, floatY.roundToInt()) },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(ShadowPurple.copy(alpha = 0.48f), ElectricBlue.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(w / 2f, h * 0.45f),
                            radius = w * 0.48f
                        )
                    )
                    // Cape silhouette
                    val cape = Path().apply {
                        moveTo(w * 0.28f, h * 0.34f)
                        lineTo(w * 0.10f, h * 0.90f)
                        lineTo(w * 0.36f, h * 0.85f)
                        lineTo(w * 0.50f, h * 0.92f)
                        lineTo(w * 0.64f, h * 0.85f)
                        lineTo(w * 0.90f, h * 0.90f)
                        lineTo(w * 0.72f, h * 0.34f)
                        close()
                    }
                    drawPath(cape, color = Color(0xFF070912))
                    drawPath(cape, brush = Brush.linearGradient(listOf(ShadowPurple, ElectricBlue)), style = Stroke(width = 3f))

                    // Torso & shoulders
                    val torso = Path().apply {
                        moveTo(w * 0.36f, h * 0.29f)
                        lineTo(w * 0.24f, h * 0.37f)
                        lineTo(w * 0.28f, h * 0.64f)
                        lineTo(w * 0.36f, h * 0.92f)
                        lineTo(w * 0.46f, h * 0.92f)
                        lineTo(w * 0.50f, h * 0.70f)
                        lineTo(w * 0.54f, h * 0.92f)
                        lineTo(w * 0.64f, h * 0.92f)
                        lineTo(w * 0.72f, h * 0.64f)
                        lineTo(w * 0.76f, h * 0.37f)
                        lineTo(w * 0.64f, h * 0.29f)
                        close()
                    }
                    drawPath(torso, color = Color(0xFF0B0E1D))
                    drawPath(torso, brush = Brush.linearGradient(listOf(ShadowPurple, MechaCyan)), style = Stroke(width = 4f))

                    // Enclosed helmet
                    val helm = Path().apply {
                        moveTo(w * 0.41f, h * 0.16f)
                        quadraticTo(w * 0.50f, h * 0.06f, w * 0.59f, h * 0.16f)
                        lineTo(w * 0.61f, h * 0.26f)
                        quadraticTo(w * 0.50f, h * 0.32f, w * 0.39f, h * 0.26f)
                        close()
                    }
                    drawPath(helm, color = Color(0xFF0B0E1D))
                    drawPath(helm, brush = Brush.linearGradient(listOf(ShadowPurple, MechaCyan)), style = Stroke(width = 4f))
                }
                Text(
                    text = "?",
                    fontSize = 84.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier.scale(pulse)
                )
            }

            Text(
                text = "CAN YOU DISCOVER THE SECRET HERO?",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "A SECRET SUPERHERO IS WAITING TO BE DISCOVERED!",
                style = MaterialTheme.typography.labelLarge,
                color = MechaCyan,
                textAlign = TextAlign.Center
            )

            // Hint Card (does NOT reveal the full secret code!)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.05f),
                border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "HINT: THE SECRET YOU ARE LOOKING FOR IS HIDDEN SOMEWHERE INSIDE THE MYSTERIOUS FILE. LOOK CAREFULLY!",
                    style = MaterialTheme.typography.bodySmall,
                    color = RadiantGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(12.dp)
                )
            }

            // Weekly Attempt Status
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (canAttempt) NeonGreen.copy(alpha = 0.15f) else Color(0xFFFF6B6B).copy(alpha = 0.14f),
                border = BorderStroke(1.dp, if (canAttempt) NeonGreen else Color(0xFFFF6B6B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = if (canAttempt) NeonGreen else Color(0xFFFF8787), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (canAttempt) "1 Attempt Available This Week!" else "NOT QUITE! Next chance in $countdownText",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (canAttempt) NeonGreen else Color(0xFFFF9E9E),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Button(
                onClick = onOpenCodeDialog,
                enabled = canAttempt,
                colors = ButtonDefaults.buttonColors(containerColor = ShadowPurple, contentColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("enter_secret_code_btn")
            ) {
                Icon(Icons.Filled.Key, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (canAttempt) "ENTER SECRET CODE" else "COME BACK NEXT WEEK", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun UnlockedShadowLegendSection(
    hero: LibraryHero,
    onDrawHero: () -> Unit,
    onColorHero: () -> Unit,
    onReplayReveal: () -> Unit,
    onPlaySuccessSound: () -> Unit,
    onPlayWrongSound: () -> Unit,
    onPlayQuizComplete: () -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0=Profile, 1=Sketch, 2=Quiz
    var selectedSwatchInfo by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Unlocked Banner
        GlowingCard(accentColor = NeonGreen) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = CircleShape, color = ShadowPurple.copy(alpha = 0.25f), border = BorderStroke(1.dp, MechaCyan)) {
                    Icon(Icons.Filled.LockOpen, contentDescription = null, tint = NeonGreen, modifier = Modifier.padding(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("LEGENDARY SECRET • UNLOCKED", style = MaterialTheme.typography.labelSmall, color = NeonGreen)
                    Text(hero.name.uppercase(), style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onReplayReveal) { Text("REVEAL", color = MechaCyan) }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onDrawHero,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.Draw, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("DRAW", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onColorHero,
                    colors = ButtonDefaults.buttonColors(containerColor = ShadowPurple, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.Brush, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("COLOR", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Sub-tabs matching the HTML system
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val labels = listOf("Hero Profile", "Sketch & Coloring", "Shadow Quiz")
            items(labels.size) { i ->
                FilterChip(
                    selected = subTab == i,
                    onClick = { subTab = i },
                    label = { Text(labels[i]) },
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        when (subTab) {
            0 -> {
                GlowingCard(accentColor = ShadowPurple) {
                    Image(
                        painter = painterResource(R.drawable.img_hero_shadow_legend),
                        contentDescription = hero.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.85f)
                            .clip(RoundedCornerShape(18.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("CHARACTER INFORMATION", style = MaterialTheme.typography.titleMedium, color = MechaCyan)
                    Text(
                        "Forged in the heart of a swirling nebula, JNSP SHADOW LEGEND protects young dreamers and creators across the galaxy with black armor, metallic silver plates, and a dual-color cosmic chest core.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        InfoMiniChip("ROLE", "Cosmic Guardian", Modifier.weight(1f))
                        InfoMiniChip("ARMOR", "Shadow-Silver MK-X", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("ABILITIES & POWERS", style = MaterialTheme.typography.titleMedium, color = RadiantGold)
                    Text("• Shadow Phase: Steps invisibly between starlight shadows.\n• Cosmic Pulse: Dazzling wave of violet and blue energy.\n• Starlight Shield: Metallic silver barrier against meteors.\n• Dual-Core Surge: Super-speed cosmic flight!", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(10.dp))
                    Text("COSTUME COLORS (tap to inspect)", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            Triple("Black", Color(0xFF0F172A), "Shadow Black Armor: Stealth base armor that absorbs cosmic shadows."),
                            Triple("Silver", Color(0xFFCBD5E1), "Metallic Silver Plates: Reinforced shoulder, chest & boot armor."),
                            Triple("Violet", Color(0xFFA855F7), "Cosmic Violet: Powers the left visor eye & Shadow Phase."),
                            Triple("Blue", Color(0xFF38BDF8), "Electric Blue: Powers the right visor eye & Cosmic Pulse.")
                        ).forEach { (label, col, desc) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = col.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, col),
                                modifier = Modifier.weight(1f).height(48.dp).clickable { selectedSwatchInfo = desc }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    selectedSwatchInfo?.let { info ->
                        Spacer(Modifier.height(8.dp))
                        Text(info, style = MaterialTheme.typography.bodySmall, color = MechaCyan)
                    }
                }
            }
            1 -> {
                GlowingCard(accentColor = ElectricBlue) {
                    Text("B&W PENCIL SKETCH & COLORING PAGE", style = MaterialTheme.typography.titleMedium, color = MechaCyan)
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.84f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_sketch_shadow_legend),
                            contentDescription = "JNSP Shadow Legend Sketch",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(8.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Use Draw Mode to trace beside the sketch, or Color Mode with the Fill Bucket!", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            2 -> ShadowLegendMiniQuiz(
                onPlaySuccessSound = onPlaySuccessSound,
                onPlayWrongSound = onPlayWrongSound,
                onPlayQuizComplete = onPlayQuizComplete
            )
        }
    }
}

@Composable
private fun InfoMiniChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, ShadowPurple.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MechaCyan)
            Text(value, style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ShadowLegendMiniQuiz(
    onPlaySuccessSound: () -> Unit,
    onPlayWrongSound: () -> Unit,
    onPlayQuizComplete: () -> Unit
) {
    val questions = ExtendedCatalog.shadowLegendQuizQuestions
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember(idx) { mutableIntStateOf(-1) }

    GlowingCard(accentColor = RadiantGold) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("SHADOW LEGEND QUIZ", style = MaterialTheme.typography.titleMedium, color = RadiantGold)
            Text("Score: $score / ${questions.size}", style = MaterialTheme.typography.labelLarge, color = MechaCyan)
        }
        Spacer(Modifier.height(10.dp))
        if (idx >= questions.size) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(48.dp))
                Text("AMAZING JOB, HERO!", style = MaterialTheme.typography.titleLarge, color = NeonGreen)
                Text("You scored $score out of ${questions.size}!", color = Color.White)
                Spacer(Modifier.height(10.dp))
                Button(onClick = { idx = 0; score = 0; picked = -1 }) { Text("PLAY QUIZ AGAIN") }
            }
        } else {
            val q = questions[idx]
            Text("Question ${idx + 1} of ${questions.size}", style = MaterialTheme.typography.labelSmall, color = MechaCyan)
            Spacer(Modifier.height(4.dp))
            Text(q.prompt, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Spacer(Modifier.height(10.dp))
            q.options.forEachIndexed { oi, opt ->
                val isSelected = picked == oi
                val isCorrect = oi == q.correctIndex
                val bg = when {
                    picked == -1 -> Color.White.copy(alpha = 0.06f)
                    isCorrect -> NeonGreen.copy(alpha = 0.25f)
                    isSelected -> Color(0xFFFF6B6B).copy(alpha = 0.25f)
                    else -> Color.White.copy(alpha = 0.04f)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bg,
                    border = BorderStroke(1.dp, if (picked != -1 && isCorrect) NeonGreen else ShadowPurple.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .height(48.dp)
                        .clickable(enabled = picked == -1) {
                            picked = oi
                            if (oi == q.correctIndex) {
                                score++
                                onPlaySuccessSound()
                            } else {
                                onPlayWrongSound()
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(opt, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        if (picked != -1 && isCorrect) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NeonGreen)
                        }
                    }
                }
            }
            if (picked != -1) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (idx == questions.lastIndex) onPlayQuizComplete()
                        idx++
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text(if (idx == questions.lastIndex) "FINISH QUIZ" else "NEXT QUESTION") }
            }
        }
    }
}
