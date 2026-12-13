package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LessonTopic
import com.example.ui.QuizUiState
import com.example.ui.components.BouncyActionButton
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.FriendlyErrorBanner
import com.example.ui.theme.MintLight
import com.example.ui.theme.MintTertiary
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowContainer
import com.example.ui.theme.SunnyYellowDark

@Composable
fun QuizScreen(
    state: QuizUiState,
    dailyStars: Int,
    currentTopic: LessonTopic,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onPlayAgain: () -> Unit,
    onSpeakPrompt: (String) -> Unit,
    onOpenSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Daily stars & topic header
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SunnyYellowContainer,
                border = BorderStroke(1.5.dp, SunnyYellow),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Stars earned today",
                            tint = SunnyYellowDark,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Today's Stars: $dailyStars ⭐",
                            style = MaterialTheme.typography.titleLarge,
                            color = SunnyYellowDark
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = "${currentTopic.title} ${currentTopic.emoji}",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                FriendlyErrorBanner(
                    message = state.errorMessage,
                    onSetupClick = onOpenSetup,
                    modifier = Modifier.widthIn(max = 560.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                state.isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Creating your fun quiz... 🌟",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }

                state.isCompleted -> {
                    QuizCompletedCard(
                        score = state.correctFirstTryCount,
                        total = state.questions.size,
                        onPlayAgain = onPlayAgain,
                        modifier = Modifier.widthIn(max = 560.dp)
                    )
                }

                state.questions.isNotEmpty() -> {
                    val question = state.questions[state.currentIndex]
                    val total = state.questions.size
                    val progress = (state.currentIndex + 1).toFloat() / total.toFloat()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Question ${state.currentIndex + 1} of $total",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            OutlinedButton(
                                onClick = onPlayAgain,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("quiz_new_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "New quiz",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Quiz")
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Question prompt card
                        Card(
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            ),
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = question.promptEmoji, fontSize = 72.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                if (question.promptWord.isNotBlank()) {
                                    Text(
                                        text = question.promptWord,
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                                Text(
                                    text = question.promptHint,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // 3 big tappable answer buttons
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            question.options.forEachIndexed { index, option ->
                                val isCorrectChosen = state.isCorrectSelection == true && index == question.correctIndex
                                val isWrongTried = state.wrongAttempts.contains(index)

                                val containerColor = when {
                                    isCorrectChosen -> MintTertiary
                                    isWrongTried -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                val contentColor = when {
                                    isCorrectChosen -> MaterialTheme.colorScheme.onTertiary
                                    isWrongTried -> MaterialTheme.colorScheme.onSecondaryContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                                val borderColor = when {
                                    isCorrectChosen -> MintTertiary
                                    isWrongTried -> MaterialTheme.colorScheme.secondary
                                    else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                }

                                Surface(
                                    onClick = { onSelectOption(index) },
                                    enabled = state.isCorrectSelection != true && !isWrongTried,
                                    shape = RoundedCornerShape(22.dp),
                                    color = containerColor,
                                    contentColor = contentColor,
                                    border = BorderStroke(2.dp, borderColor),
                                    tonalElevation = 2.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("quiz_option_$index")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { onSpeakPrompt(option) },
                                                colors = IconButtonDefaults.iconButtonColors(
                                                    contentColor = contentColor
                                                ),
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                    contentDescription = "Hear $option"
                                                )
                                            }
                                            if (isCorrectChosen) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "Correct answer",
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Positive feedback or gentle hint
                        AnimatedVisibility(
                            visible = state.isCorrectSelection == true,
                            enter = fadeIn() + scaleIn()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MintLight,
                                border = BorderStroke(2.dp, MintTertiary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Awesome! ⭐ +1 Star!",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MintTertiary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    BouncyActionButton(
                                        onClick = onNextQuestion,
                                        containerColor = MintTertiary,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("quiz_next_button")
                                    ) {
                                        Text(
                                            text = if (state.currentIndex + 1 >= total) "See My Score! 🏆" else "Next Question",
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = state.isCorrectSelection == false) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = question.encouragementHint,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        if (state.showCelebration) {
            ConfettiCelebrationOverlay(triggerKey = "${state.currentIndex}_${state.isCompleted}")
        }
    }
}

@Composable
private fun QuizCompletedCard(
    score: Int,
    total: Int,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = SunnyYellowContainer),
        border = BorderStroke(2.dp, SunnyYellow),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "🏆", fontSize = 72.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Superstar! ⭐",
                style = MaterialTheme.typography.displayMedium,
                color = SunnyYellowDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "You answered $score out of $total on your first try!",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(18.dp))
            BouncyActionButton(
                onClick = onPlayAgain,
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_play_again_button")
            ) {
                Text("Play Again! 🎮", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
