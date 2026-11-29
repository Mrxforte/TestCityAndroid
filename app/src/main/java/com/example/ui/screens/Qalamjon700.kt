package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Seven expressions × ten gestures × ten movement rhythms = 700 deterministic presets.
 * This controller animates classroom overlays on the existing flattened illustration.
 * It does NOT turn the single WebP pencil into a bone-rigged character.
 */
internal object Qalamjon700 {
    const val COUNT = 700
    enum class Emotion { HAPPY, CURIOUS, THINKING, PROUD, SURPRISED, CALM, ENCOURAGING }
    enum class Gesture { GREET, EXPLAIN, POINT, WRITE, COUNT, ASK, PRAISE, LISTEN, CELEBRATE, ERASE }
    enum class Rhythm { IDLE, SWAY, BOUNCE, NOD, LEAN, TURN, QUICK, SLOW, DOUBLE, HOLD }

    data class Preset(val id: Int, val emotion: Emotion, val gesture: Gesture, val rhythm: Rhythm) {
        init { require(id in 0 until COUNT) }
    }

    val presets: List<Preset> = List(COUNT) { id ->
        Preset(id, Emotion.entries[id / 100], Gesture.entries[(id / 10) % 10], Rhythm.entries[id % 10])
    }

    fun forSpeech(speech: String, fallback: QalamjonMotion): Preset {
        val lower = speech.lowercase()
        val gesture = when {
            listOf("salom", "assalom").any { lower.contains(it) } -> Gesture.GREET
            listOf("yozamiz", "yozing", "doskaga").any { lower.contains(it) } -> Gesture.WRITE
            listOf("ayiramiz", "bo'lamiz", "bo‘lamiz", "hisob").any { lower.contains(it) } -> Gesture.COUNT
            listOf("tekshiramiz", "ko'ring", "ko‘ring", "savol").any { lower.contains(it) } -> Gesture.ASK
            listOf("ajoyib", "barakalla", "to'g'ri", "to‘g‘ri").any { lower.contains(it) } -> Gesture.CELEBRATE
            fallback == QalamjonMotion.WRITE -> Gesture.WRITE
            fallback == QalamjonMotion.POINT -> Gesture.POINT
            fallback == QalamjonMotion.LISTEN -> Gesture.LISTEN
            fallback == QalamjonMotion.CELEBRATE -> Gesture.CELEBRATE
            else -> Gesture.EXPLAIN
        }
        val emotion = when (gesture) {
            Gesture.GREET, Gesture.CELEBRATE -> Emotion.HAPPY
            Gesture.ASK -> Emotion.CURIOUS
            Gesture.PRAISE -> Emotion.PROUD
            Gesture.LISTEN -> Emotion.CALM
            else -> Emotion.ENCOURAGING
        }
        val rhythm = when (gesture) {
            Gesture.GREET -> Rhythm.SWAY
            Gesture.WRITE -> Rhythm.SLOW
            Gesture.CELEBRATE -> Rhythm.BOUNCE
            Gesture.ASK -> Rhythm.HOLD
            else -> Rhythm.NOD
        }
        return presets[emotion.ordinal * 100 + gesture.ordinal * 10 + rhythm.ordinal]
    }
}

/**
 * Motion cues animate on top of the classroom WITHOUT moving/changing its artwork.
 * More sophisticated eye/arm/viseme articulation needs independent rig layers.
 */
@Composable
internal fun QalamjonMotionOverlay(
    preset: Qalamjon700.Preset,
    playing: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "qalamjon-700")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = when (preset.rhythm) {
                Qalamjon700.Rhythm.QUICK -> 900
                Qalamjon700.Rhythm.SLOW -> 3100
                Qalamjon700.Rhythm.HOLD -> 3900
                else -> 1900
            }, easing = LinearEasing)
        ),
        label = "motion-phase"
    )
    val progress = if (playing) phase else 0f
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val accent = when (preset.emotion) {
            Qalamjon700.Emotion.HAPPY -> Color(0xFFFFE65A)
            Qalamjon700.Emotion.CURIOUS -> Color(0xFFFAF3FF)
            Qalamjon700.Emotion.THINKING -> Color(0xFFB7EAFF)
            Qalamjon700.Emotion.PROUD -> Color(0xFFFFD267)
            Qalamjon700.Emotion.SURPRISED -> Color(0xFFFFFA8A)
            Qalamjon700.Emotion.CALM -> Color(0xFFD6F5FF)
            Qalamjon700.Emotion.ENCOURAGING -> Color(0xFFFFED9B)
        }
        val bounce = (sin(progress.toDouble()).toFloat() + 1f) / 2f
        val count = 2 + preset.id % 4
        // Sparkles follow the character, leaving the chalkboard readable.
        for (i in 0 until count) {
            val angle = progress + (i * 2f * PI.toFloat() / count)
            val x = w * (0.26f + 0.19f * cos(angle.toDouble()).toFloat())
            val y = h * (0.39f + 0.24f * sin(angle.toDouble()).toFloat())
            val radius = (2.4f + 2.6f * bounce) * w / 380f
            drawCircle(accent.copy(alpha = .55f + .35f * bounce), radius, Offset(x, y))
        }
        if (preset.gesture == Qalamjon700.Gesture.POINT ||
            preset.gesture == Qalamjon700.Gesture.WRITE ||
            preset.gesture == Qalamjon700.Gesture.COUNT) {
            val start = Offset(w * .41f, h * .45f)
            val end = Offset(w * (.56f + .07f * bounce), h * (.37f + .1f * bounce))
            val path = Path().apply {
                moveTo(start.x, start.y)
                quadraticTo(w * .5f, h * .3f, end.x, end.y)
            }
            drawPath(path, accent.copy(alpha = .75f), style = Stroke(width = w * .007f))
            drawCircle(accent, w * .010f, end)
        }
        if (preset.gesture == Qalamjon700.Gesture.ASK ||
            preset.gesture == Qalamjon700.Gesture.LISTEN) {
            drawCircle(Color.White.copy(alpha = .25f + bounce * .3f),
                w * (.024f + bounce * .012f), Offset(w * .38f, h * .20f),
                style = Stroke(width = w * .005f))
        }
        if (preset.gesture == Qalamjon700.Gesture.CELEBRATE ||
            preset.gesture == Qalamjon700.Gesture.PRAISE) {
            repeat(6) { i ->
                val x = w * (.13f + i * .055f)
                val y = h * (.12f + .1f * sin((progress + i).toDouble()).toFloat())
                drawCircle(if (i % 2 == 0) accent else Color.White, w * .006f, Offset(x, y))
            }
        }
    }
}
