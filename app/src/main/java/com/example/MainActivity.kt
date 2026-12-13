package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.Abc
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppTab
import com.example.ui.EnglishViewModel
import com.example.ui.components.EnglishAiHeader
import com.example.ui.screens.AlphabetScreen
import com.example.ui.screens.BuddyScreen
import com.example.ui.screens.LessonsScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SetupDialog
import com.example.ui.theme.EnglishAiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EnglishAiTheme {
                EnglishAiApp()
            }
        }
    }
}

@Composable
fun EnglishAiApp(viewModel: EnglishViewModel = viewModel()) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val showSetupDialog by viewModel.showSetupDialog.collectAsStateWithLifecycle()
    val activeAlphaChar by viewModel.activeAlphabetChar.collectAsStateWithLifecycle()
    val lessonsState by viewModel.lessonsState.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val buddyState by viewModel.buddyState.collectAsStateWithLifecycle()

    if (selectedTab != AppTab.ALPHABET) {
        BackHandler {
            viewModel.selectTab(AppTab.ALPHABET)
        }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.18f),
            MaterialTheme.colorScheme.background
        )
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0f),
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = tab == selectedTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { TabIcon(tab = tab, selected = selected) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = tab == selectedTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { TabIcon(tab = tab, selected = selected) },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    EnglishAiHeader(
                        dailyStars = settings.dailyStars,
                        hasApiKey = settings.hasApiKey,
                        onSettingsClick = { viewModel.openSetupDialog() }
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        Crossfade(targetState = selectedTab, label = "tab_crossfade") { tab ->
                            when (tab) {
                                AppTab.ALPHABET -> AlphabetScreen(
                                    items = viewModel.alphabetItems,
                                    activeChar = activeAlphaChar,
                                    onSpeakItem = { item, slow ->
                                        viewModel.speakAlphabet(item, slow)
                                    }
                                )

                                AppTab.LESSONS -> LessonsScreen(
                                    state = lessonsState,
                                    helperLanguage = settings.helperLanguage,
                                    onSelectTopic = { topic ->
                                        viewModel.selectLessonTopic(topic, forceRefresh = true)
                                    },
                                    onRefreshTopic = {
                                        viewModel.selectLessonTopic(lessonsState.selectedTopic, forceRefresh = true)
                                    },
                                    onSpeakCard = { card ->
                                        viewModel.speakFlashcard(card)
                                    },
                                    onOpenQuiz = {
                                        viewModel.selectTab(AppTab.QUIZ)
                                        viewModel.loadQuiz(useGeminiIfAvailable = settings.hasApiKey)
                                    },
                                    onOpenSetup = { viewModel.openSetupDialog() }
                                )

                                AppTab.QUIZ -> QuizScreen(
                                    state = quizState,
                                    dailyStars = settings.dailyStars,
                                    currentTopic = lessonsState.selectedTopic,
                                    onSelectOption = { index -> viewModel.submitQuizAnswer(index) },
                                    onNextQuestion = { viewModel.nextQuizQuestion() },
                                    onPlayAgain = {
                                        viewModel.loadQuiz(useGeminiIfAvailable = settings.hasApiKey)
                                    },
                                    onSpeakPrompt = { text ->
                                        viewModel.speakText(text, "quiz_opt_$text")
                                    },
                                    onOpenSetup = { viewModel.openSetupDialog() }
                                )

                                AppTab.BUDDY -> BuddyScreen(
                                    state = buddyState,
                                    helperLanguage = settings.helperLanguage,
                                    onSendMessage = { text -> viewModel.sendBuddyMessage(text) },
                                    onSpeakMessage = { text, id -> viewModel.speakText(text, id) },
                                    onOpenSetup = { viewModel.openSetupDialog() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSetupDialog) {
        SetupDialog(
            currentSettings = settings,
            onSave = { apiKey, lang -> viewModel.saveSetup(apiKey, lang) },
            onDismiss = { viewModel.dismissSetupDialog() }
        )
    }
}

@Composable
private fun TabIcon(tab: AppTab, selected: Boolean) {
    val icon = when (tab) {
        AppTab.ALPHABET -> if (selected) Icons.Filled.Abc else Icons.Outlined.Abc
        AppTab.LESSONS -> if (selected) Icons.Filled.AutoStories else Icons.Outlined.AutoStories
        AppTab.QUIZ -> if (selected) Icons.Filled.Quiz else Icons.Outlined.Quiz
        AppTab.BUDDY -> if (selected) Icons.Filled.Psychology else Icons.Outlined.Psychology
    }
    Icon(imageVector = icon, contentDescription = tab.label)
}
