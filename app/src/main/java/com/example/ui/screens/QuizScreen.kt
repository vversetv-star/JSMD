package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.LibraryHero
import com.example.data.model.QuizDifficulty
import com.example.data.model.QuizGenerator
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowingCard
import com.example.ui.components.JsmdDrawableImage
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MechaCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.TextSecondary
import java.io.File

@Composable
fun QuizScreen(
    heroes: List<LibraryHero>,
    onQuizFinished: (difficulty: QuizDifficulty, score: Int, total: Int) -> Unit,
    onPlayGoodSound: () -> Unit,
    onPlayWrongSound: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var difficulty by remember { mutableStateOf(QuizDifficulty.EASY) }
    var roundSeed by remember { mutableIntStateOf(1) }
    val questions = remember(heroes.size, difficulty, roundSeed) {
        QuizGenerator.generate(heroes, difficulty, roundSeed)
    }

    var currentIdx by remember(roundSeed, difficulty) { mutableIntStateOf(0) }
    var selectedOption by remember(currentIdx, roundSeed, difficulty) { mutableIntStateOf(-1) }
    var score by remember(roundSeed, difficulty) { mutableIntStateOf(0) }
    var answeredCorrectly by remember(currentIdx, roundSeed, difficulty) { mutableStateOf<Boolean?>(null) }
    var finished by remember(roundSeed, difficulty) { mutableStateOf(false) }

    CosmicBackdrop(
        accentPrimary = ElectricBlue,
        accentSecondary = ShadowPurple,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("quiz_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
                    }
                    Text("SUPERHERO QUIZ", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
                Surface(shape = RoundedCornerShape(12.dp), color = RadiantGold.copy(alpha = 0.2f), border = BorderStroke(1.dp, RadiantGold)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(16.dp))
                        Text("Score: $score", style = MaterialTheme.typography.labelLarge, color = RadiantGold)
                    }
                }
            }

            // Difficulty Selector
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuizDifficulty.entries.forEach { d ->
                    FilterChip(
                        selected = difficulty == d,
                        onClick = { difficulty = d; roundSeed++ },
                        label = { Text("${d.label} (${d.questionCount})") },
                        modifier = Modifier.weight(1f).height(48.dp)
                    )
                }
            }

            if (finished || questions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    GlowingCard(accentColor = RadiantGold) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(12.dp)
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(64.dp))
                            Text("GREAT JOB, HERO!", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            Text(
                                "You scored $score out of ${questions.size} on ${difficulty.label} mode!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MechaCyan,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                if (score == questions.size) "Perfect Superhero Genius!"
                                else "Keep exploring hero profiles and try again!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { roundSeed++ },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("quiz_play_again_btn")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("PLAY NEW QUIZ", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else {
                val q = questions[currentIdx]
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Question ${currentIdx + 1} of ${questions.size}", style = MaterialTheme.typography.labelLarge, color = MechaCyan)
                                Text(q.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = RadiantGold)
                            }
                            LinearProgressIndicator(
                                progress = { (currentIdx + 1).toFloat() / questions.size },
                                color = MechaCyan,
                                trackColor = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp))
                            )
                        }
                    }

                    item {
                        GlowingCard(accentColor = ElectricBlue) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (q.showImage) {
                                    Box(
                                        modifier = Modifier.size(180.dp).clip(RoundedCornerShape(18.dp))
                                    ) {
                                        when {
                                            !q.heroImagePath.isNullOrBlank() && File(q.heroImagePath).exists() ->
                                                AsyncImage(q.heroImagePath, "Mystery Hero", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                            q.heroImageRes != null ->
                                                JsmdDrawableImage(q.heroImageRes, "Mystery Hero", modifier = Modifier.fillMaxSize())
                                        }
                                    }
                                }
                                Text(
                                    text = q.prompt,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    val letters = listOf("A", "B", "C", "D")
                    items(q.options.size) { idx ->
                        val isChosen = selectedOption == idx
                        val isCorrectOption = idx == q.correctIndex
                        val borderColor = when {
                            answeredCorrectly != null && isCorrectOption -> NeonGreen
                            isChosen && answeredCorrectly == false -> Color(0xFFFF5A70)
                            isChosen -> MechaCyan
                            else -> Color.White.copy(alpha = 0.25f)
                        }
                        val bgColor = when {
                            answeredCorrectly != null && isCorrectOption -> NeonGreen.copy(alpha = 0.2f)
                            isChosen && answeredCorrectly == false -> Color(0xFFFF2A4B).copy(alpha = 0.2f)
                            else -> CosmicSurface
                        }
                        Surface(
                            onClick = {
                                if (answeredCorrectly == null) {
                                    selectedOption = idx
                                    val correct = idx == q.correctIndex
                                    answeredCorrectly = correct
                                    if (correct) {
                                        score++
                                        onPlayGoodSound()
                                    } else {
                                        onPlayWrongSound()
                                    }
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = BorderStroke(1.5.dp, borderColor),
                            modifier = Modifier.fillMaxWidth().testTag("quiz_opt_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    letters.getOrElse(idx) { "" },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = borderColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    q.options[idx],
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                                if (answeredCorrectly != null && isCorrectOption) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = NeonGreen)
                                }
                            }
                        }
                    }

                    if (answeredCorrectly != null) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (answeredCorrectly == true) "Awesome! That's right — ${q.heroName}!"
                                    else "Nice try! The right answer is ${q.options[q.correctIndex]}.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (answeredCorrectly == true) NeonGreen else RadiantGold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (answeredCorrectly == false) {
                                        OutlinedButton(
                                            onClick = {
                                                selectedOption = -1
                                                answeredCorrectly = null
                                            },
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        ) { Text("TRY AGAIN") }
                                    }
                                    Button(
                                        onClick = {
                                            if (currentIdx + 1 < questions.size) {
                                                currentIdx++
                                            } else {
                                                finished = true
                                                onQuizFinished(difficulty, score, questions.size)
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("quiz_next_btn")
                                    ) {
                                        Text(if (currentIdx + 1 < questions.size) "NEXT QUESTION" else "FINISH QUIZ")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
