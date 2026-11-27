package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Tail-recursive helper that safely resolves the hosting [Activity] through Hilt/theme context wrappers.
 */
tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Enforces sticky immersive full-screen mode (hiding both status and navigation bars with
 * transient swipe-to-reveal behavior) while [isImmersive] is true, and cleanly restores system bars
 * when exiting back to standard screens or disposing the effect.
 */
@Composable
fun ImmersiveGameSystemUiEffect(isImmersive: Boolean) {
    if (LocalInspectionMode.current) return

    val view = LocalView.current
    val activity = view.context.findActivity()

    DisposableEffect(view, activity, isImmersive) {
        val window = activity?.window
        val controller = if (window != null) {
            WindowCompat.getInsetsController(window, view)
        } else {
            null
        }

        if (controller != null) {
            if (isImmersive) {
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }

        onDispose {
            if (isImmersive && controller != null) {
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
}
