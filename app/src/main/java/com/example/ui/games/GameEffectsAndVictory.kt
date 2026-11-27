package com.example.ui.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.R
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Tactile Play Store game button press-bounce modifier.
 */
fun Modifier.gameBounceClick(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "game_bounce_scale"
    )
    this
        .scale(scale)
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

/**
 * Looping Lottie ambient background effect layer (twinkling sparkles, bokeh motes, rising light orbs).
 */
@Composable
fun LottieAmbientSparklesLayer(
    alpha: Float = 0.78f,
    modifier: Modifier = Modifier
) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.lottie_ambient_sparkles)
    )
    LottieAnimation(
        composition = composition,
        iterations = LottieConstants.IterateForever,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxSize()
            .alpha(alpha)
            .testTag("lottie_ambient_sparkles")
    )
}

/**
 * High-energy Lottie game & level transition burst overlay triggered on entering games or advancing levels.
 */
@Composable
fun LottieGameTransitionOverlay(
    triggerKey: Any?,
    label: String = "BOSHLANDI!",
    modifier: Modifier = Modifier
) {
    val showOverlay = remember { mutableStateOf(false) }
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.lottie_game_transition)
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = showOverlay.value,
        iterations = 1,
        speed = 1.25f,
        restartOnPlay = true
    )

    LaunchedEffect(triggerKey) {
        if (triggerKey != null) {
            showOverlay.value = true
            delay(880L)
            showOverlay.value = false
        }
    }

    AnimatedVisibility(
        visible = showOverlay.value,
        enter = fadeIn(tween(120)),
        exit = fadeOut(tween(240)),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x66091024))
                .testTag("lottie_game_transition_overlay"),
            contentAlignment = Alignment.Center
        ) {
            LottieAnimation(
                composition = composition,
                progress = { progress },
                modifier = Modifier.size(300.dp)
            )
            Text(
                text = label,
                style = TextStyle(
                    color = Color(0xFFD8FF38),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    shadow = Shadow(Color(0xCC000000), Offset(0f, 3f), 8f)
                )
            )
        }
    }
}

data class BurstEvent(
    val id: Long,
    val label: String,
    val accentColor: Color,
    val normX: Float = 0.5f,
    val normY: Float = 0.45f
)

/**
 * Renders exploding sparkle particles and a floating combo/score popup whenever [event] changes.
 */
@Composable
fun GameFeedbackBurstLayer(
    event: BurstEvent?,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    val visibleEvent = remember { mutableStateOf<BurstEvent?>(null) }

    LaunchedEffect(event?.id) {
        if (event != null) {
            visibleEvent.value = event
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
            )
            visibleEvent.value = null
        }
    }

    val active = visibleEvent.value ?: return
    val p = progress.value
    val particles = remember(active.id) {
        val rng = Random(active.id)
        List(18) { idx ->
            val angle = (idx / 18f) * (2f * PI.toFloat()) + rng.nextFloat() * 0.25f
            val speed = 0.65f + rng.nextFloat() * 0.75f
            val size = 6f + rng.nextFloat() * 9f
            val color = listOf(
                active.accentColor,
                Color(0xFFFFE14D),
                Color(0xFFFFFFFF),
                Color(0xFF4ADE80),
                Color(0xFFFF4EDB)
            )[idx % 5]
            Triple(Offset(cos(angle) * speed, sin(angle) * speed), size, color)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * active.normX
            val cy = size.height * active.normY
            val maxDist = size.minDimension * 0.26f
            val alpha = (1f - p).coerceIn(0f, 1f)

            drawCircle(
                color = active.accentColor.copy(alpha = alpha * 0.55f),
                radius = maxDist * p * 1.15f,
                center = Offset(cx, cy),
                style = Stroke(width = (8f * (1f - p)).coerceAtLeast(1f))
            )

            particles.forEach { (dir, baseSize, col) ->
                val px = cx + dir.x * maxDist * p
                val py = cy + dir.y * maxDist * p + (p * p * 46f)
                drawCircle(
                    color = col.copy(alpha = alpha),
                    radius = baseSize * (1f - p * 0.5f),
                    center = Offset(px, py)
                )
            }
        }

        val floatUpDp = (-54f * p).dp
        val labelAlpha = if (p < 0.7f) 1f else ((1f - p) / 0.3f).coerceIn(0f, 1f)
        val labelScale = if (p < 0.18f) 0.6f + (p / 0.18f) * 0.55f else 1.15f - p * 0.15f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 120.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .offset(y = floatUpDp)
                    .scale(labelScale)
                    .alpha(labelAlpha)
                    .shadow(8.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF1E293B), active.accentColor)
                        )
                    )
                    .border(2.dp, Color(0xFFFFE14D), RoundedCornerShape(50))
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = active.label,
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        shadow = Shadow(Color(0xAA000000), Offset(1f, 2f), 4f)
                    )
                )
            }
        }
    }
}

/**
 * Full-screen Play Store-style Victory Celebration Overlay powered by Lottie:
 * - Lottie Confetti Burst (`R.raw.lottie_confetti_burst`) across the entire viewport
 * - Lottie Animated Trophy & Sunburst (`R.raw.lottie_victory_trophy`)
 * - 3 staggered spring-bouncing golden stars
 * - Animated Score & XP count-up
 * - Glossy 3D "Keyingi bosqich", "Qayta o‘ynash", and "Chiqish" buttons
 */
@Composable
fun PlayStoreVictoryOverlay(
    visible: Boolean,
    title: String,
    subtitle: String,
    scoreEarned: Int,
    xpEarned: Int,
    stars: Int = 3,
    primaryButtonLabel: String = "KEYINGI BOSQICH",
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + scaleIn(
            initialScale = 0.85f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
        ),
        exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.9f),
        modifier = modifier.fillMaxSize()
    ) {
        val confettiComposition by rememberLottieComposition(
            LottieCompositionSpec.RawRes(R.raw.lottie_confetti_burst)
        )
        val trophyComposition by rememberLottieComposition(
            LottieCompositionSpec.RawRes(R.raw.lottie_victory_trophy)
        )

        val animatedScore by animateIntAsState(
            targetValue = if (visible) scoreEarned else 0,
            animationSpec = tween(950, easing = FastOutSlowInEasing),
            label = "victory_score"
        )
        val animatedXp by animateIntAsState(
            targetValue = if (visible) xpEarned else 0,
            animationSpec = tween(950, easing = FastOutSlowInEasing),
            label = "victory_xp"
        )

        val star1 = remember { Animatable(0f) }
        val star2 = remember { Animatable(0f) }
        val star3 = remember { Animatable(0f) }

        LaunchedEffect(visible) {
            if (visible) {
                star1.snapTo(0f)
                star2.snapTo(0f)
                star3.snapTo(0f)
                delay(120)
                if (stars >= 1) star1.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 280f))
                delay(110)
                if (stars >= 2) star2.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 280f))
                delay(110)
                if (stars >= 3) star3.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 280f))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCE091024))
                .testTag("playstore_victory_overlay"),
            contentAlignment = Alignment.Center
        ) {
            // 1. Lottie Confetti Rain & Burst across the whole screen
            LottieAnimation(
                composition = confettiComposition,
                iterations = LottieConstants.IterateForever,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("lottie_confetti_layer")
            )

            // 2. Center Play Store Victory Card
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 3 Popping Golden Stars
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    VictoryStarBadge(scale = star1.value, isCenter = false)
                    VictoryStarBadge(scale = star2.value, isCenter = true)
                    VictoryStarBadge(scale = star3.value, isCenter = false)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(22.dp, RoundedCornerShape(30.dp))
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF283768), Color(0xFF141D3B))
                            )
                        )
                        .border(3.dp, Color(0xFFFFD84D), RoundedCornerShape(30.dp))
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Lottie Animated Trophy + Sunburst + Orbiting Sparkles
                        LottieAnimation(
                            composition = trophyComposition,
                            iterations = LottieConstants.IterateForever,
                            modifier = Modifier
                                .size(118.dp)
                                .testTag("lottie_victory_trophy")
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = title,
                            style = TextStyle(
                                color = Color(0xFFFFE55C),
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                shadow = Shadow(Color(0xAA000000), Offset(0f, 3f), 6f)
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            color = Color(0xFFDCE7FF),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VictoryStatBox(
                                label = "BALL",
                                value = "+$animatedScore",
                                accent = Color(0xFF38BDF8),
                                modifier = Modifier.weight(1f)
                            )
                            VictoryStatBox(
                                label = "MUKOFOT",
                                value = "+$animatedXp XP",
                                accent = Color(0xFF4ADE80),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .shadow(8.dp, RoundedCornerShape(18.dp))
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFF15803D))
                                .padding(bottom = 5.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF86EFAC), Color(0xFF22C55E), Color(0xFF16A34A))
                                    )
                                )
                                .gameBounceClick(onClick = onNextLevel)
                                .testTag("victory_next_level_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = primaryButtonLabel,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.8.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF334155))
                                    .border(1.5.dp, Color(0xFF64748B), RoundedCornerShape(14.dp))
                                    .gameBounceClick(onClick = onReplay)
                                    .testTag("victory_replay_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Replay,
                                        contentDescription = "Qayta",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Qayta",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF1E293B))
                                    .border(1.5.dp, Color(0xFF475569), RoundedCornerShape(14.dp))
                                    .gameBounceClick(onClick = onExit)
                                    .testTag("victory_exit_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Home,
                                        contentDescription = "Chiqish",
                                        tint = Color(0xFFCBD5E1),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Chiqish",
                                        color = Color(0xFFCBD5E1),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VictoryStarBadge(scale: Float, isCenter: Boolean) {
    val size = if (isCenter) 64.dp else 48.dp
    Box(
        modifier = Modifier
            .size(size)
            .offset(y = if (isCenter) (-8).dp else 0.dp)
            .scale(scale.coerceIn(0f, 1.35f))
            .rotate(if (isCenter) 0f else -8f),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = Color(0xFFFF9800),
            modifier = Modifier
                .size(size)
                .offset(y = 3.dp)
        )
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = "Yulduz",
            tint = Color(0xFFFFEA00),
            modifier = Modifier.size(size)
        )
    }
}

@Composable
private fun VictoryStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0F172A))
            .border(1.5.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = Color(0xFF94A3B8),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = accent,
            fontSize = 19.sp,
            fontWeight = FontWeight.Black
        )
    }
}
