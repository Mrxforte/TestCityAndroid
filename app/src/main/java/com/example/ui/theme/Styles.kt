package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val TestCityShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Immutable
data class TestCityComponentStyles(
    val cardShape: RoundedCornerShape = RoundedCornerShape(20.dp),
    val rowShape: RoundedCornerShape = RoundedCornerShape(16.dp),
    val buttonShape: RoundedCornerShape = RoundedCornerShape(15.dp),
    val chipShape: RoundedCornerShape = RoundedCornerShape(12.dp),
    val heroShape: RoundedCornerShape = RoundedCornerShape(24.dp),
    val iconContainerShape: RoundedCornerShape = RoundedCornerShape(14.dp),
    val pillShape: RoundedCornerShape = RoundedCornerShape(20.dp),
    val defaultBorder: BorderStroke = BorderStroke(1.dp, TestCityColors.Border),
    val selectedBorder: BorderStroke = BorderStroke(2.dp, TestCityColors.Blue),
    val successBorder: BorderStroke = BorderStroke(2.dp, TestCityColors.Success),
    val adDashedBorder: BorderStroke = BorderStroke(1.dp, TestCityColors.AdBorder),
    val heroGradient: Brush = Brush.linearGradient(
        colors = listOf(TestCityColors.Navy, TestCityColors.NavyElevated)
    ),
    val splashGradient: Brush = Brush.verticalGradient(
        colors = listOf(TestCityColors.Navy, Color(0xFF0A1426))
    )
)

val LocalTestCityStyles = staticCompositionLocalOf { TestCityComponentStyles() }
