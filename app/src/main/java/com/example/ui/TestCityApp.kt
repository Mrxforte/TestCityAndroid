package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import com.example.ui.screens.AiTeacherScreen
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ImmersiveGameSystemUiEffect
import com.example.ui.components.LocalFirstInspectorCard
import com.example.ui.components.TestCityBottomNavBar
import com.example.ui.components.TestCityTopControlBar
import com.example.ui.games.BubbleWordSkyGame
import com.example.ui.games.Crossword2026AlpineGame
import com.example.ui.games.LottieGameTransitionOverlay
import com.example.ui.games.MatchingPairsFullScreenGame
import com.example.ui.games.MemoryMatchFullScreenGame
import com.example.ui.games.SequenceOrderFullScreenGame
import com.example.ui.games.TrueFalseRushFullScreenGame
import com.example.ui.games.WordConnectAutumnGame
import com.example.ui.screens.ApiAuditAndCacheBottomSheet
import com.example.ui.screens.RenderGamesAndProfileScreens
import com.example.ui.screens.RenderOnboardingAndHomeScreens
import com.example.ui.screens.RenderQuizAndExamScreens
import com.example.ui.screens.ScreenCatalogBottomSheet
import com.example.ui.theme.TestCityTheme
import com.example.ui.viewmodel.TestCityViewModel

@Composable
fun TestCityApp(
    viewModel: TestCityViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val dimens = TestCityTheme.dimens
    var teacherOpen by remember { mutableStateOf(false) }
    if (teacherOpen) {
        BackHandler { teacherOpen = false }
        // The classroom owns its own scroll container. A second verticalScroll
        // would give infinite height constraints and crash Compose at runtime.
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            AiTeacherScreen(
                onBack = { teacherOpen = false },
                onNavigate = { kind ->
                    teacherOpen = false
                    viewModel.navigateToKind(kind)
                }
            )
        }
        return
    }

    // Hide status & navigation bars in true immersive mode whenever playing any game screen
    ImmersiveGameSystemUiEffect(isImmersive = state.isFullScreenGame)

    BackHandler(
        enabled = state.currentScreenId != 13 ||
            state.backStack.isNotEmpty() ||
            state.isScreenCatalogOpen ||
            state.isAuditDialogOpen
    ) {
        viewModel.navigateBack()
    }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    if (state.isFullScreenGame) {
        // Pure Full-Bleed Edge-to-Edge Game Mode: NO outer topBar, NO game switcher, NO bottomBar, NO inspector card
        Box(modifier = modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = state.currentScreenId,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(150))
                },
                label = "fullscreen_game_transition"
            ) { screenId ->
                val activeKind = state.allScreens.firstOrNull { it.id == screenId }?.kind
                    ?: state.currentScreen.kind

                when (activeKind) {
                    "speed" -> BubbleWordSkyGame(
                        onPauseOrBack = { viewModel.navigateBack() },
                        onWinXp = { pts -> viewModel.awardGameXp(pts, "bubble_sky") },
                        onShowMessage = { msg -> viewModel.showToast(msg) }
                    )
                    "word" -> WordConnectAutumnGame(
                        onBack = { viewModel.navigateBack() },
                        onWinXp = { pts -> viewModel.awardGameXp(pts, "word_connect") },
                        onShowMessage = { msg -> viewModel.showToast(msg) }
                    )
                    "crossword" -> Crossword2026AlpineGame(
                        onBack = { viewModel.navigateBack() },
                        onScoreEarned = { pts -> viewModel.awardGameXp(pts / 5, "crossword_2026") }
                    )
                    "matching" -> MatchingPairsFullScreenGame(
                        onBack = { viewModel.navigateBack() },
                        onWinXp = { pts -> viewModel.awardGameXp(pts, "matching") }
                    )
                    "memory" -> MemoryMatchFullScreenGame(
                        onBack = { viewModel.navigateBack() },
                        onWinXp = { pts -> viewModel.awardGameXp(pts, "memory") }
                    )
                    "sequence" -> SequenceOrderFullScreenGame(
                        onBack = { viewModel.navigateBack() },
                        onWinXp = { pts -> viewModel.awardGameXp(pts, "sequence") }
                    )
                    else -> TrueFalseRushFullScreenGame(
                        onBack = { viewModel.navigateBack() },
                        onWinXp = { pts -> viewModel.awardGameXp(pts, "truefalse") }
                    )
                }
            }

            LottieGameTransitionOverlay(
                triggerKey = state.currentScreenId,
                label = state.currentScreen.title.uppercase()
            )

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    } else {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (state.currentScreen.kind == "profile" && com.example.BuildConfig.DEBUG) {
                    TestCityTopControlBar(
                    currentScreen = state.currentScreen,
                    dirtyCacheCount = state.dirtyCacheCount,
                    onPrevScreen = { viewModel.stepScreen(-1) },
                    onNextScreen = { viewModel.stepScreen(1) },
                    onOpenCatalog = { viewModel.toggleScreenCatalog(true) },
                    onOpenAudit = { viewModel.toggleAuditDialog(true) }
                )
                }
            },
            bottomBar = {
                if (state.shouldShowBottomNav) {
                    TestCityBottomNavBar(
                        currentKind = state.currentScreen.kind,
                        onSelectKind = { kind -> viewModel.navigateToKind(kind) }
                    )
                }
            },
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState)
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                AnimatedContent(
                    targetState = state.currentScreenId,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(150))
                    },
                    label = "testcity_screen_transition"
                ) { screenId ->
                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = dimens.maxContentWidth)
                            .verticalScroll(scrollState)
                            .padding(horizontal = dimens.spaceXl, vertical = dimens.spaceLg)
                    ) {
                        if (screenId == 13) {
                            Button(onClick = { teacherOpen = true }) { Text("AI Ustoz") }
                        }
                        when {
                            screenId in 1..23 -> RenderOnboardingAndHomeScreens(
                                state = state,
                                viewModel = viewModel
                            )
                            screenId in 24..72 -> RenderQuizAndExamScreens(
                                state = state,
                                viewModel = viewModel
                            )
                            else -> RenderGamesAndProfileScreens(
                                state = state,
                                viewModel = viewModel
                            )
                        }

                        if (state.currentScreen.kind == "profile" && com.example.BuildConfig.DEBUG) LocalFirstInspectorCard(
                            state = state,
                            onToggleExpanded = { viewModel.toggleInspectorExpanded() },
                            onEvictExpiredCache = { viewModel.triggerCacheMaintenance() },
                            onSyncDirty = { viewModel.triggerLocalFirstSync() }
                        )
                        Spacer(modifier = Modifier.height(dimens.spaceXxl))
                    }
                }
            }

            if (state.isScreenCatalogOpen) {
                ScreenCatalogBottomSheet(
                    state = state,
                    viewModel = viewModel
                )
            }

            if (state.isAuditDialogOpen) {
                ApiAuditAndCacheBottomSheet(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }
}
