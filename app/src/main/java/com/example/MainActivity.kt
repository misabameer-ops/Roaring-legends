package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.LocalProgressRepository
import com.example.model.AppTab
import com.example.model.GameScreen
import com.example.ui.QuizViewModel
import com.example.ui.WorldPulseUiState
import com.example.ui.components.SituationGridBackdrop
import com.example.ui.screens.CampaignEndingScreen
import com.example.ui.screens.CampaignPlayScreen
import com.example.ui.screens.CampaignsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TheatersScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SignalAmber

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
        )
        setContent {
            val vm: QuizViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        QuizViewModel(LocalProgressRepository(app.applicationContext))
                    }
                },
            )
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            val haptics = LocalHapticFeedback.current

            LaunchedEffect(uiState.progress.darkTheme) {
                if (uiState.progress.darkTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
                        navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb()),
                        navigationBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb()),
                    )
                }
            }

            LaunchedEffect(uiState.feedbackPulseTrigger) {
                if (uiState.feedbackPulseTrigger > 0 && uiState.progress.hapticsEnabled) {
                    haptics.performHapticFeedback(
                        if (uiState.lastAnswerWasPositive) HapticFeedbackType.TextHandleMove
                        else HapticFeedbackType.LongPress,
                    )
                }
            }

            BackHandler(enabled = uiState.currentScreen != GameScreen.MAIN || uiState.activeTab != AppTab.HOME) {
                vm.handleBack()
            }

            MyApplicationTheme(darkTheme = uiState.progress.darkTheme) {
                WorldPulseApp(
                    vm = vm,
                    uiState = uiState,
                )
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val Destinations = listOf(
    NavDestination(AppTab.HOME, R.string.nav_home, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavDestination(AppTab.CAMPAIGNS, R.string.nav_campaigns, Icons.Rounded.AccountTree, Icons.Outlined.AccountTree),
    NavDestination(AppTab.THEATERS, R.string.nav_theaters, Icons.Rounded.Public, Icons.Outlined.Public),
    NavDestination(AppTab.STATS, R.string.nav_stats, Icons.Rounded.Assessment, Icons.Outlined.Assessment),
)

@Composable
private fun WorldPulseApp(
    vm: QuizViewModel,
    uiState: WorldPulseUiState,
) {
    val showChrome = uiState.currentScreen == GameScreen.MAIN

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        SituationGridBackdrop {
            Row(modifier = Modifier.fillMaxSize()) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                    ) {
                        Spacer(Modifier.weight(1f))
                        Destinations.forEach { dest ->
                            val selected = uiState.activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SignalAmber,
                                    selectedTextColor = SignalAmber,
                                    indicatorColor = SignalAmber.copy(alpha = 0.16f),
                                ),
                                modifier = Modifier.testTag("nav_rail_${dest.tab.name.lowercase()}"),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (showChrome && !useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp,
                            ) {
                                Destinations.forEach { dest ->
                                    val selected = uiState.activeTab == dest.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes),
                                            )
                                        },
                                        label = { Text(stringResource(dest.labelRes)) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = SignalAmber,
                                            selectedTextColor = SignalAmber,
                                            indicatorColor = SignalAmber.copy(alpha = 0.16f),
                                        ),
                                        modifier = Modifier.testTag("nav_bar_${dest.tab.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Crossfade(
                        targetState = Pair(uiState.currentScreen, uiState.activeTab),
                        label = "screenTransition",
                    ) { (screen, tab) ->
                        when (screen) {
                            GameScreen.MAIN -> when (tab) {
                                AppTab.HOME -> HomeScreen(
                                    progress = uiState.progress,
                                    onStartQuiz = { mode, category -> vm.startQuiz(mode, category) },
                                    onStartCampaign = { campaign -> vm.startCampaign(campaign) },
                                    onOpenCampaignsTab = { vm.selectTab(AppTab.CAMPAIGNS) },
                                    onOpenTheatersTab = { vm.selectTab(AppTab.THEATERS) },
                                    contentPadding = innerPadding,
                                )
                                AppTab.CAMPAIGNS -> CampaignsScreen(
                                    progress = uiState.progress,
                                    onStartCampaign = { campaign -> vm.startCampaign(campaign) },
                                    contentPadding = innerPadding,
                                )
                                AppTab.THEATERS -> TheatersScreen(
                                    progress = uiState.progress,
                                    difficultyFilter = uiState.selectedDifficultyFilter,
                                    onSelectDifficulty = { vm.setDifficultyFilter(it) },
                                    onStartTheater = { mode, category -> vm.startQuiz(mode, category) },
                                    contentPadding = innerPadding,
                                )
                                AppTab.STATS -> StatsScreen(
                                    progress = uiState.progress,
                                    missionHistory = uiState.missionHistory,
                                    onToggleTimer = { vm.toggleTimer(it) },
                                    onToggleHaptics = { vm.toggleHaptics(it) },
                                    onToggleDarkTheme = { vm.toggleDarkTheme(it) },
                                    onResetProgress = { vm.resetProgress() },
                                    contentPadding = innerPadding,
                                )
                            }
                            GameScreen.QUIZ -> QuizScreen(
                                quiz = uiState.quiz,
                                timerEnabled = uiState.progress.timerEnabled,
                                onSelectAnswer = { vm.selectAnswer(it) },
                                onUseLifeline = { vm.useLifeline(it) },
                                onNext = { vm.nextQuestion() },
                                onExit = { vm.exitActiveSession() },
                                contentPadding = innerPadding,
                            )
                            GameScreen.CAMPAIGN_PLAY -> CampaignPlayScreen(
                                session = uiState.campaignSession,
                                onSelectChoice = { vm.selectCampaignChoice(it) },
                                onAdvance = { vm.advanceCampaignNode() },
                                onExit = { vm.exitActiveSession() },
                                contentPadding = innerPadding,
                            )
                            GameScreen.RESULT -> uiState.quizResult?.let { result ->
                                ResultScreen(
                                    result = result,
                                    onPlayAgain = { vm.startQuiz(result.mode, result.category) },
                                    onBackHome = { vm.exitActiveSession() },
                                    contentPadding = innerPadding,
                                )
                            }
                            GameScreen.CAMPAIGN_ENDING -> uiState.campaignResult?.let { result ->
                                CampaignEndingScreen(
                                    result = result,
                                    onReplayCampaign = { vm.startCampaign(result.campaign) },
                                    onBackHome = { vm.exitActiveSession() },
                                    contentPadding = innerPadding,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
