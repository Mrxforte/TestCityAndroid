package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class TestCityDimensions(
    val spaceXxs: Dp = 4.dp,
    val spaceXs: Dp = 6.dp,
    val spaceSm: Dp = 8.dp,
    val spaceMd: Dp = 12.dp,
    val spaceLg: Dp = 16.dp,
    val spaceXl: Dp = 20.dp,
    val spaceXxl: Dp = 24.dp,
    val spaceXxxl: Dp = 32.dp,
    val radiusSm: Dp = 8.dp,
    val radiusMd: Dp = 12.dp,
    val radiusLg: Dp = 16.dp,
    val radiusXl: Dp = 20.dp,
    val radiusHero: Dp = 24.dp,
    val radiusPill: Dp = 999.dp,
    val minTouchTarget: Dp = 48.dp,
    val primaryButtonHeight: Dp = 52.dp,
    val secondaryButtonHeight: Dp = 48.dp,
    val rowMinHeight: Dp = 60.dp,
    val iconBoxSize: Dp = 46.dp,
    val avatarSmallSize: Dp = 48.dp,
    val avatarLargeSize: Dp = 80.dp,
    val progressBarHeight: Dp = 8.dp,
    val scoreRingSize: Dp = 150.dp,
    val scoreRingStroke: Dp = 12.dp,
    val maxContentWidth: Dp = 600.dp,
    val borderStrokeThin: Dp = 1.dp,
    val borderStrokeSelected: Dp = 2.dp
)

val LocalTestCityDimens = staticCompositionLocalOf { TestCityDimensions() }
