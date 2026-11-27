package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val LightColorScheme = lightColorScheme(
    primary = TestCityColors.Blue,
    onPrimary = TestCityColors.CardWhite,
    primaryContainer = TestCityColors.Sky,
    onPrimaryContainer = TestCityColors.BlueDeep,
    secondary = TestCityColors.Navy,
    onSecondary = TestCityColors.CardWhite,
    secondaryContainer = TestCityColors.SecondaryFill,
    onSecondaryContainer = TestCityColors.Ink,
    tertiary = TestCityColors.Lime,
    onTertiary = TestCityColors.Navy,
    tertiaryContainer = TestCityColors.WarmPeach,
    onTertiaryContainer = TestCityColors.Ink,
    background = TestCityColors.Paper,
    onBackground = TestCityColors.Ink,
    surface = TestCityColors.CardWhite,
    onSurface = TestCityColors.Ink,
    surfaceVariant = TestCityColors.SkySoft,
    onSurfaceVariant = TestCityColors.Muted,
    outline = TestCityColors.Border,
    error = TestCityColors.Failure,
    onError = TestCityColors.CardWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = TestCityColors.Blue,
    onPrimary = TestCityColors.CardWhite,
    primaryContainer = TestCityColors.NavyElevated,
    onPrimaryContainer = TestCityColors.Sky,
    secondary = TestCityColors.Lime,
    onSecondary = TestCityColors.Navy,
    secondaryContainer = TestCityColors.DarkCard,
    onSecondaryContainer = TestCityColors.DarkText,
    tertiary = TestCityColors.Lime,
    onTertiary = TestCityColors.Navy,
    tertiaryContainer = TestCityColors.NavyElevated,
    onTertiaryContainer = TestCityColors.DarkText,
    background = TestCityColors.DarkBackground,
    onBackground = TestCityColors.DarkText,
    surface = TestCityColors.DarkSurface,
    onSurface = TestCityColors.DarkText,
    surfaceVariant = TestCityColors.DarkCard,
    onSurfaceVariant = TestCityColors.DarkMuted,
    outline = TestCityColors.DarkBorder,
    error = TestCityColors.Failure,
    onError = TestCityColors.CardWhite
)

object TestCityTheme {
    val dimens: TestCityDimensions
        @Composable
        @ReadOnlyComposable
        get() = LocalTestCityDimens.current

    val styles: TestCityComponentStyles
        @Composable
        @ReadOnlyComposable
        get() = LocalTestCityStyles.current
}

@Composable
fun TestCityAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val dimens = TestCityDimensions()
    val styles = TestCityComponentStyles()

    CompositionLocalProvider(
        LocalTestCityDimens provides dimens,
        LocalTestCityStyles provides styles
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TestCityTypography,
            shapes = TestCityShapes,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    TestCityAppTheme(darkTheme = darkTheme, content = content)
}
