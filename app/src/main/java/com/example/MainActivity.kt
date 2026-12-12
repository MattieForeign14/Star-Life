package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.TopCareerHeader
import com.example.ui.screens.BitLifeDilemmaDialog
import com.example.ui.screens.CareerFinaleDialog
import com.example.ui.screens.CareerTab
import com.example.ui.screens.ChartsTab
import com.example.ui.screens.FeedTab
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PreCareerTutorialDialog
import com.example.ui.screens.ReleaseBreakdownDialog
import com.example.ui.screens.StudioTab
import com.example.ui.theme.AlabasterBg
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PureWhiteSurface
import com.example.ui.theme.ResonanceTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResonanceTheme {
                ResonanceRootApp()
            }
        }
    }
}

@Composable
fun ResonanceRootApp(
    viewModel: GameViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = CobaltPrimary)
        }
        return
    }

    val activeCareer = uiState.activeCareer

    if (activeCareer == null && uiState.completedCareerSummary == null) {
        OnboardingScreen(
            hallOfFame = uiState.hallOfFame,
            onStartCareer = viewModel::startNewCareer,
            onOpenTutorial = viewModel::openTutorial
        )
        AnimatedVisibility(
            visible = uiState.showTutorial,
            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.94f),
            exit = fadeOut(tween(150))
        ) {
            PreCareerTutorialDialog(
                onComplete = viewModel::completeTutorial
            )
        }
    } else if (activeCareer != null) {
        // Return to Feed tab on hardware Back press when viewing secondary tabs
        BackHandler(enabled = uiState.currentTab != AppTab.FEED) {
            viewModel.selectTab(AppTab.FEED)
        }

        Scaffold(
            containerColor = AlabasterBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopCareerHeader(
                    career = activeCareer,
                    isPlaying = uiState.isPlaying,
                    clockSpeed = uiState.clockSpeed,
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onCycleSpeed = viewModel::cycleSpeed,
                    onAdvanceWeek = viewModel::advanceOneWeek
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = PureWhiteSurface,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = uiState.currentTab == tab
                        val (label, filledIcon, outlinedIcon) = when (tab) {
                            AppTab.FEED -> Triple("Feed", Icons.Filled.DynamicFeed, Icons.Outlined.DynamicFeed)
                            AppTab.STUDIO -> Triple("Studio", Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq)
                            AppTab.CHARTS -> Triple("Charts", Icons.Filled.BarChart, Icons.Outlined.BarChart)
                            AppTab.CAREER -> Triple("Career", Icons.Filled.Person, Icons.Outlined.Person)
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) filledIcon else outlinedIcon,
                                    contentDescription = label
                                )
                            },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CobaltPrimary,
                                selectedTextColor = CobaltPrimary,
                                indicatorColor = CobaltContainer,
                                unselectedIconColor = InkMuted,
                                unselectedTextColor = InkMuted
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = uiState.currentTab,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 28 })
                            .togetherWith(fadeOut(tween(150)))
                    },
                    label = "tab_transition"
                ) { tab ->
                    when (tab) {
                        AppTab.FEED -> FeedTab(
                            career = activeCareer,
                            releases = uiState.releases,
                            feedEvents = uiState.feedEvents,
                            onLifeAction = viewModel::performLifeAction,
                            onGoToStudio = { viewModel.selectTab(AppTab.STUDIO) }
                        )
                        AppTab.STUDIO -> StudioTab(
                            career = activeCareer,
                            releases = uiState.releases,
                            onProduceRelease = viewModel::produceAndRelease
                        )
                        AppTab.CHARTS -> ChartsTab(
                            career = activeCareer,
                            releases = uiState.releases
                        )
                        AppTab.CAREER -> CareerTab(
                            career = activeCareer,
                            hallOfFame = uiState.hallOfFame,
                            labelOffers = uiState.labelOffers,
                            onSignLabelDeal = viewModel::signLabelDeal,
                            onRefreshLabelOffers = viewModel::refreshLabelOffers,
                            onUpgradeStudio = viewModel::upgradeStudio,
                            onRetireEarly = viewModel::retireEarlyToHallOfFame
                        )
                    }
                }
            }
        }
    }

    // Post-Release Breakdown Modal (after every Single & Album)
    AnimatedVisibility(
        visible = uiState.releaseBreakdown != null,
        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.94f),
        exit = fadeOut(tween(150))
    ) {
        uiState.releaseBreakdown?.let { breakdown ->
            ReleaseBreakdownDialog(
                breakdown = breakdown,
                onDismiss = viewModel::dismissReleaseBreakdown
            )
        }
    }

    // BitLife Dilemma Modal
    AnimatedVisibility(
        visible = uiState.activeDilemma != null,
        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.94f),
        exit = fadeOut(tween(150))
    ) {
        uiState.activeDilemma?.let { dilemma ->
            BitLifeDilemmaDialog(
                dilemma = dilemma,
                onSelectChoice = viewModel::resolveDilemmaChoice
            )
        }
    }

    // 2030 Career Finale / Retirement Modal
    AnimatedVisibility(
        visible = uiState.completedCareerSummary != null,
        enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.94f),
        exit = fadeOut(tween(150))
    ) {
        uiState.completedCareerSummary?.let { summary ->
            CareerFinaleDialog(
                summary = summary,
                hallOfFame = uiState.hallOfFame,
                onStartNewCareer = viewModel::dismissCompletedSummary
            )
        }
    }
}
