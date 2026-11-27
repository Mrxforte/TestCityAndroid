package com.example.ui.games

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class BubbleStyle {
    LIME_GREEN,
    HOT_MAGENTA,
    PEARL_CREAM,
    ORANGE_RED,
    GOLD_STAR
}

data class WordBubbleNode(
    val id: Int,
    val letter: String,
    val style: BubbleStyle,
    val normX: Float,
    val normYFromGrass: Float,
    val sizeScale: Float = 1f,
    val isPopped: Boolean = false
)

/**
 * Full-Screen Play Store-Quality Sky Bubble Word Game ("Score: 0 / Live Rank: 43101 / Level: 1 / REAL")
 * featuring animated drifting clouds & sparkling wind swirls, pulsing purple striped danger bar,
 * bobbing 3D glossy letter bubbles, particle burst pop feedback, combo streaks, and 3-star victory celebration.
 */
@Composable
fun BubbleWordSkyGame(
    onPauseOrBack: () -> Unit,
    onWinXp: (Int) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var score by remember { mutableIntStateOf(0) }
    var liveRank by remember { mutableIntStateOf(43101) }
    var level by remember { mutableIntStateOf(1) }
    var levelProgress by remember { mutableFloatStateOf(0.18f) }
    var comboCount by remember { mutableIntStateOf(0) }
    var burstEvent by remember { mutableStateOf<BurstEvent?>(null) }
    var showVictory by remember { mutableStateOf(false) }
    var levelEarnedScore by remember { mutableIntStateOf(0) }

    val initialBubbles = remember(level) {
        val lettersForLevel = when ((level - 1) % 3) {
            0 -> listOf("T", "U", "T", "★", "E", "T", "R", "V", "N", "L", "E", "A", "O", "O", "A", "L", "S", "T")
            1 -> listOf("S", "P", "R", "★", "A", "N", "T", "I", "O", "A", "M", "E", "L", "B", "R", "D", "K", "S")
            else -> listOf("B", "R", "A", "★", "I", "N", "L", "E", "T", "O", "W", "S", "C", "H", "M", "U", "N", "D")
        }
        listOf(
            // Bottom Layer
            WordBubbleNode(1, lettersForLevel[0], BubbleStyle.HOT_MAGENTA, 0.082f, 0.45f, 0.96f),
            WordBubbleNode(2, lettersForLevel[1], BubbleStyle.LIME_GREEN, 0.242f, 0.45f, 0.96f),
            WordBubbleNode(3, lettersForLevel[2], BubbleStyle.HOT_MAGENTA, 0.395f, 0.85f, 0.96f),
            WordBubbleNode(4, lettersForLevel[3], BubbleStyle.GOLD_STAR, 0.542f, 0.45f, 0.96f),
            WordBubbleNode(5, lettersForLevel[4], BubbleStyle.LIME_GREEN, 0.715f, 0.52f, 1.10f),
            WordBubbleNode(6, lettersForLevel[5], BubbleStyle.HOT_MAGENTA, 0.918f, 0.45f, 0.96f),

            // Middle Layer
            WordBubbleNode(7, lettersForLevel[6], BubbleStyle.PEARL_CREAM, 0.082f, 1.42f, 0.96f),
            WordBubbleNode(8, lettersForLevel[7], BubbleStyle.ORANGE_RED, 0.248f, 1.38f, 0.96f),
            WordBubbleNode(9, lettersForLevel[8], BubbleStyle.HOT_MAGENTA, 0.395f, 1.82f, 0.96f),
            WordBubbleNode(10, lettersForLevel[9], BubbleStyle.PEARL_CREAM, 0.575f, 1.48f, 1.12f),
            WordBubbleNode(11, lettersForLevel[10], BubbleStyle.PEARL_CREAM, 0.758f, 1.56f, 0.96f),
            WordBubbleNode(12, lettersForLevel[11], BubbleStyle.PEARL_CREAM, 0.918f, 1.42f, 0.96f),

            // Upper Layer
            WordBubbleNode(13, lettersForLevel[12], BubbleStyle.LIME_GREEN, 0.165f, 2.42f, 1.10f),
            WordBubbleNode(14, lettersForLevel[13], BubbleStyle.LIME_GREEN, 0.324f, 2.95f, 0.96f),
            WordBubbleNode(15, lettersForLevel[14], BubbleStyle.LIME_GREEN, 0.500f, 2.75f, 1.10f),
            WordBubbleNode(16, lettersForLevel[15], BubbleStyle.HOT_MAGENTA, 0.668f, 2.52f, 0.96f),
            WordBubbleNode(17, lettersForLevel[16], BubbleStyle.HOT_MAGENTA, 0.855f, 2.55f, 0.96f),
            WordBubbleNode(18, lettersForLevel[17], BubbleStyle.HOT_MAGENTA, 0.918f, 3.48f, 0.96f)
        )
    }

    val bubbles = remember(level) {
        mutableStateListOf<WordBubbleNode>().apply { addAll(initialBubbles) }
    }

    // Pre-selected bubble IDs forming "REAL" (R=7, E=11, A=12, L=10) on Level 1
    val selectedIds = remember(level) {
        mutableStateListOf<Int>().apply {
            if (level == 1) addAll(listOf(7, 11, 12, 10))
        }
    }

    val currentWord = selectedIds.mapNotNull { id ->
        bubbles.firstOrNull { it.id == id && !it.isPopped }?.letter
    }.joinToString("").replace("★", "")

    fun resetCurrentLevel() {
        bubbles.clear()
        bubbles.addAll(initialBubbles)
        selectedIds.clear()
        if (level == 1) selectedIds.addAll(listOf(7, 11, 12, 10))
        levelProgress = 0.18f
        levelEarnedScore = 0
        comboCount = 0
        showVictory = false
    }

    fun submitCurrentBubbleWord() {
        if (currentWord.length < 2) {
            onShowMessage("Kamida 2 ta harfli pufakchani tanlang!")
            return
        }
        comboCount += 1
        val comboBonus = if (comboCount > 1) comboCount * 50 else 0
        val gainedScore = currentWord.length * 120 + comboBonus
        score += gainedScore
        levelEarnedScore += gainedScore
        liveRank = (liveRank - gainedScore * 3).coerceAtLeast(1)
        levelProgress = (levelProgress + 0.34f).coerceAtMost(1f)

        // Trigger radial sparkle burst + floating combo text
        val comboSuffix = if (comboCount > 1) " • COMBO x$comboCount!" else "!"
        burstEvent = BurstEvent(
            id = System.nanoTime(),
            label = "$currentWord$comboSuffix +$gainedScore",
            accentColor = Color(0xFF42E300),
            normX = 0.5f,
            normY = 0.62f
        )

        val poppedSet = selectedIds.toSet()
        for (i in bubbles.indices) {
            if (bubbles[i].id in poppedSet) {
                bubbles[i] = bubbles[i].copy(isPopped = true)
            }
        }
        selectedIds.clear()
        onWinXp(20)

        // Trigger Play Store Victory Overlay when level bar completes or < 7 bubbles remain
        if (levelProgress >= 0.99f || bubbles.count { !it.isPopped } < 7) {
            showVictory = true
        }
    }

    val ambientTransition = rememberInfiniteTransition(label = "sky_ambient")
    val skyPhase by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sky_drift"
    )
    val bobPhase by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubble_bob"
    )
    val stripeShift by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "danger_stripe"
    )

    val hudTextOutlineStyle = TextStyle(
        color = Color.White,
        fontSize = 21.sp,
        fontWeight = FontWeight.ExtraBold,
        shadow = Shadow(
            color = Color(0xDD052B4E),
            offset = Offset(1.5f, 2.5f),
            blurRadius = 4f
        )
    )

    val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("bubble_word_sky_game")
    ) {
        // 1. Animated Full-Bleed Sky Background with Drifting Clouds, Sunbeams & Lottie Sparkles
        AnimatedSkyCloudsAndSwirlsCanvas(
            skyPhase = skyPhase,
            bobPhase = bobPhase,
            modifier = Modifier.fillMaxSize()
        )
        LottieAmbientSparklesLayer(alpha = 0.55f)

        // 2. Top Safe-Area HUD (Score, Live Rank, Glossy Pause Button, Level & Progress Bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = "Score: $score",
                    style = hudTextOutlineStyle,
                    modifier = Modifier.testTag("bubble_word_score_text")
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Live Rank: $liveRank",
                    style = hudTextOutlineStyle.copy(fontSize = 19.sp)
                )
                if (comboCount > 1) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xCCFF6D00))
                            .border(1.dp, Color(0xFFFFEE55), RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "🔥 COMBO x$comboCount",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Center: Glossy Cyan Pause/Back Button (||)
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(48.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF9EE8FF), Color(0xFF1BA3EC), Color(0xFF0A78C2))
                        )
                    )
                    .border(2.dp, Color(0xFFB5F2FF), CircleShape)
                    .gameBounceClick { onPauseOrBack() }
                    .testTag("bubble_word_pause_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Pause,
                    contentDescription = "Chiqish",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            // Right: Level & Glowing Progress Bar
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Level: $level",
                    style = hudTextOutlineStyle
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .width(126.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFFFFFFF), Color(0xFFD0D5DD), Color(0xFF9EA6B2))
                            )
                        )
                        .border(1.5.dp, Color(0xFF2B3545), RoundedCornerShape(5.dp))
                        .padding(2.dp)
                ) {
                    val animatedFill by animateFloatAsState(
                        targetValue = levelProgress.coerceIn(0.12f, 1f),
                        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                        label = "bubble_level_progress"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedFill)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFFFF8A80), Color(0xFFE01E12), Color(0xFF9E0B04))
                                )
                            )
                    )
                }
            }
        }

        // 3. Full-Screen Playfield: Animated Striped Danger Bar, Floating 3D Bubbles, Grass & Sand Tray
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val maxW = maxWidth
            val maxH = maxHeight
            val bottomTrayHeight = 116.dp + navBottomInset
            val grassLineY = maxH - bottomTrayHeight
            val baseBubbleSize = (maxW * 0.168f).coerceAtMost(74.dp)

            // Animated Diagonal Striped Purple Danger Bar
            AnimatedStripedPurpleDangerBar(
                stripeShift = stripeShift,
                bobPhase = bobPhase,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = maxH * 0.27f)
                    .height(28.dp)
            )

            // Packed 3D Glossy Bubbles with gentle floating bob & spring tap bounce
            bubbles.forEachIndexed { idx, bubble ->
                if (!bubble.isPopped) {
                    val isSelected = selectedIds.contains(bubble.id)
                    val bubbleDiameter = baseBubbleSize * bubble.sizeScale
                    val bobOffsetDp = (sin(bobPhase + idx * 0.65f) * 3.2f).dp
                    val xOffset = (maxW * bubble.normX) - (bubbleDiameter / 2f)
                    val yOffset = grassLineY - (baseBubbleSize * bubble.normYFromGrass) - (bubbleDiameter / 2f) + bobOffsetDp

                    val popScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.09f else 1.0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "bubble_scale"
                    )

                    Glossy3DWordBubble(
                        node = bubble,
                        isSelected = isSelected,
                        onClick = {
                            if (bubble.style == BubbleStyle.GOLD_STAR) {
                                score += 250
                                levelEarnedScore += 250
                                burstEvent = BurstEvent(
                                    id = System.nanoTime(),
                                    label = "★ YULDUZ +250!",
                                    accentColor = Color(0xFFFFCC00),
                                    normX = bubble.normX,
                                    normY = 0.72f
                                )
                                onWinXp(10)
                            } else {
                                if (selectedIds.contains(bubble.id)) {
                                    selectedIds.remove(bubble.id)
                                } else {
                                    selectedIds.add(bubble.id)
                                }
                            }
                        },
                        modifier = Modifier
                            .offset(x = xOffset, y = yOffset)
                            .size(bubbleDiameter)
                            .scale(popScale)
                            .testTag("bubble_node_${bubble.id}")
                    )
                }
            }

            // Bottom Lush Grass Strip + Textured Sandy Beach Tray (edge-to-edge bottom)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(bottomTrayHeight)
            ) {
                GrassAndSandTrayCanvas(modifier = Modifier.fillMaxSize())

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(top = 24.dp, start = 16.dp, end = 14.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Glossy Orange-Red Cancel Button (X)
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFFFFA866), Color(0xFFFF4500), Color(0xFFC22500)),
                                    center = Offset(35f, 35f),
                                    radius = 90f
                                )
                            )
                            .border(2.dp, Color(0xFFFFCA99), CircleShape)
                            .gameBounceClick {
                                if (selectedIds.isNotEmpty()) {
                                    selectedIds.clear()
                                } else {
                                    resetCurrentLevel()
                                }
                            }
                            .testTag("bubble_word_clear_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tozalash",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    // Center: Formed Word ("REAL") + dark bracketed underline
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = currentWord.ifEmpty { if (level == 1) "REAL" else "..." },
                            color = Color(0xFF0D0D0D),
                            fontSize = 31.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("bubble_word_current_word")
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth(0.90f)
                                .height(6.dp)
                        ) {
                            val uw = size.width
                            val uh = size.height
                            drawLine(Color(0xFF3E3524), Offset(0f, uh), Offset(uw, uh), strokeWidth = 3.5f)
                            drawLine(Color(0xFF3E3524), Offset(0f, 0f), Offset(0f, uh), strokeWidth = 3.5f)
                            drawLine(Color(0xFF3E3524), Offset(uw, 0f), Offset(uw, uh), strokeWidth = 3.5f)
                        }
                    }

                    // Right: Oversized Metallic-Rimmed Glossy Green Checkmark Button (✔)
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .shadow(10.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFF8FAFC),
                                        Color(0xFF8C939E),
                                        Color(0xFFD5DBE3),
                                        Color(0xFF4A5058)
                                    )
                                )
                            )
                            .border(2.dp, Color(0xFF2C3036), CircleShape)
                            .padding(9.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFFB4FF54), Color(0xFF48CC00), Color(0xFF1F7A00)),
                                    center = Offset(45f, 45f),
                                    radius = 110f
                                )
                            )
                            .border(1.5.dp, Color(0xFF1B4F00), CircleShape)
                            .gameBounceClick { submitCurrentBubbleWord() }
                            .testTag("bubble_word_submit_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Tasdiqlash",
                            tint = Color.White,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
            }
        }

        // 4. Sparkle Particle Burst & Floating Score Popup
        GameFeedbackBurstLayer(event = burstEvent)

        // 5. Lottie Level-Advance Transition Burst
        LottieGameTransitionOverlay(
            triggerKey = level.takeIf { it > 1 },
            label = "BOSQICH $level"
        )

        // 6. Play Store 3-Star Victory Celebration Overlay
        PlayStoreVictoryOverlay(
            visible = showVictory,
            title = "BOSQICH $level BAJARILDI!",
            subtitle = "Live Rank: #$liveRank • Combo: x$comboCount",
            scoreEarned = levelEarnedScore.coerceAtLeast(480),
            xpEarned = 35,
            stars = 3,
            primaryButtonLabel = "BOSQICH ${level + 1}",
            onNextLevel = {
                level += 1
                levelProgress = 0.18f
                levelEarnedScore = 0
                comboCount = 0
                showVictory = false
            },
            onReplay = { resetCurrentLevel() },
            onExit = onPauseOrBack
        )
    }
}

@Composable
private fun Glossy3DWordBubble(
    node: WordBubbleNode,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (highlightCol, midCol, darkCol) = when (node.style) {
        BubbleStyle.LIME_GREEN -> Triple(Color(0xFFB5FF59), Color(0xFF42E300), Color(0xFF1B8A00))
        BubbleStyle.HOT_MAGENTA -> Triple(Color(0xFFFF9CF0), Color(0xFFFF14B8), Color(0xFFA80074))
        BubbleStyle.PEARL_CREAM -> Triple(Color(0xFFFFFFFF), Color(0xFFE6DEC8), Color(0xFFA99D82))
        BubbleStyle.ORANGE_RED -> Triple(Color(0xFFFFA880), Color(0xFFFF3D00), Color(0xFFA81900))
        BubbleStyle.GOLD_STAR -> Triple(Color(0xFFFFF799), Color(0xFFFFCC00), Color(0xFFC48800))
    }

    Box(
        modifier = modifier
            .shadow(if (isSelected) 12.dp else 5.dp, CircleShape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(CircleShape)
            .gameBounceClick { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            if (isSelected) {
                drawCircle(
                    color = Color(0x99FFE55C),
                    radius = r,
                    center = center
                )
            }

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(highlightCol, midCol, darkCol),
                    center = Offset(center.x * 0.65f, center.y * 0.62f),
                    radius = r * 1.25f
                ),
                radius = r - 2f,
                center = center
            )

            // Glossy top-left specular crescent highlight
            drawArc(
                color = Color.White.copy(alpha = 0.72f),
                startAngle = 195f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(r * 0.22f, r * 0.20f),
                size = Size(r * 1.56f, r * 1.48f),
                style = Stroke(width = r * 0.14f)
            )

            drawArc(
                color = Color.White.copy(alpha = 0.35f),
                startAngle = 15f,
                sweepAngle = 75f,
                useCenter = false,
                topLeft = Offset(r * 0.24f, r * 0.24f),
                size = Size(r * 1.52f, r * 1.52f),
                style = Stroke(width = r * 0.08f)
            )

            drawCircle(
                color = if (isSelected) Color(0xFFFFEE55) else Color(0xFF2B2B2B),
                radius = r - 1.5f,
                center = center,
                style = Stroke(width = if (isSelected) 5.5f else 3f)
            )

            if (node.style == BubbleStyle.GOLD_STAR) {
                val starPath = Path()
                val outerR = r * 0.54f
                val innerR = r * 0.25f
                for (i in 0 until 10) {
                    val angleRad = Math.toRadians((i * 36.0) - 90.0)
                    val currR = if (i % 2 == 0) outerR else innerR
                    val px = center.x + (currR * cos(angleRad)).toFloat()
                    val py = center.y + (currR * sin(angleRad)).toFloat()
                    if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
                }
                starPath.close()
                drawPath(path = starPath, color = Color(0xFFFFD600))
                drawPath(path = starPath, color = Color(0xFF7A5600), style = Stroke(width = 3.5f))
            }
        }

        if (node.style != BubbleStyle.GOLD_STAR) {
            Text(
                text = node.letter,
                style = TextStyle(
                    color = Color(0xFF0E0E0E),
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    shadow = Shadow(Color.White.copy(alpha = 0.65f), Offset(1f, 1f), 2f)
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AnimatedStripedPurpleDangerBar(
    stripeShift: Float,
    bobPhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF8C7DFF), Color(0xFF432EE0), Color(0xFF28189E))
            )
        )

        val stripeSpacing = 36f
        val stripeWidth = 14f
        val animOffset = stripeShift * stripeSpacing
        var x = -h - stripeSpacing + animOffset
        while (x < w + h) {
            val stripePath = Path().apply {
                moveTo(x, h)
                lineTo(x + stripeWidth, h)
                lineTo(x + stripeWidth + h, 0f)
                lineTo(x + h, 0f)
                close()
            }
            drawPath(path = stripePath, color = Color.White.copy(alpha = 0.42f))
            x += stripeSpacing
        }

        drawLine(Color(0xFF1B1063), Offset(0f, 0f), Offset(w, 0f), strokeWidth = 3f)
        drawLine(Color(0xFF1B1063), Offset(0f, h), Offset(w, h), strokeWidth = 3f)

        val arrowBob = sin(bobPhase * 2f) * 2.5f
        listOf(0.20f, 0.50f, 0.80f).forEach { frac ->
            val cx = w * frac
            val arrowPath = Path().apply {
                moveTo(cx - 22f, h * 0.22f + arrowBob)
                lineTo(cx, h * 0.82f + arrowBob)
                lineTo(cx + 22f, h * 0.22f + arrowBob)
                lineTo(cx, h * 0.45f + arrowBob)
                close()
            }
            drawPath(path = arrowPath, color = Color(0xFF563BFF))
            drawPath(path = arrowPath, color = Color(0xFF140A47), style = Stroke(width = 3.5f))
        }
    }
}

@Composable
private fun AnimatedSkyCloudsAndSwirlsCanvas(
    skyPhase: Float,
    bobPhase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Rich multi-stop sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0375D1),
                    Color(0xFF1B93EC),
                    Color(0xFF55BEFF),
                    Color(0xFF9EDFFF)
                )
            )
        )

        // Radiant top-left sun glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66FFFDE7), Color(0x18FFF9C4), Color.Transparent),
                center = Offset(w * 0.14f, h * 0.08f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.14f, h * 0.08f)
        )

        // Gently drifting fluffy clouds
        val cloudDrift = sin(skyPhase * 2f * PI.toFloat()) * (w * 0.08f)
        val cloudColor = Color.White.copy(alpha = 0.78f)
        val cloudShadow = Color(0x3363B3ED)

        // Cloud 1 (top-left)
        val c1x = w * 0.28f + cloudDrift
        drawCircle(cloudShadow, w * 0.17f, Offset(c1x, h * 0.045f))
        drawCircle(cloudColor, w * 0.14f, Offset(c1x - w * 0.12f, h * 0.04f))
        drawCircle(cloudColor, w * 0.17f, Offset(c1x, h * 0.025f))
        drawCircle(cloudColor, w * 0.12f, Offset(c1x + w * 0.13f, h * 0.04f))

        // Cloud 2 (top-right)
        val c2x = w * 0.82f - cloudDrift * 0.7f
        drawCircle(cloudColor, w * 0.10f, Offset(c2x, h * 0.03f))
        drawCircle(cloudColor, w * 0.08f, Offset(c2x + w * 0.08f, h * 0.038f))

        // Cloud 3 (mid-right behind danger bar)
        val c3x = w * 0.78f + cloudDrift * 0.85f
        drawCircle(cloudColor, w * 0.13f, Offset(c3x, h * 0.235f))
        drawCircle(cloudColor, w * 0.095f, Offset(c3x + w * 0.10f, h * 0.245f))
        drawCircle(cloudColor, w * 0.095f, Offset(c3x - w * 0.09f, h * 0.245f))

        // Cloud 4 (mid-left soft distant cloud)
        val c4x = w * 0.15f - cloudDrift * 0.5f
        drawCircle(Color.White.copy(alpha = 0.45f), w * 0.11f, Offset(c4x, h * 0.46f))
        drawCircle(Color.White.copy(alpha = 0.45f), w * 0.08f, Offset(c4x + w * 0.08f, h * 0.47f))

        // Pulsing spiral wind swirls
        val swirlPulse = 1f + sin(bobPhase) * 0.04f
        val swirlCenters = listOf(
            Offset(w * 0.16f, h * 0.21f) to (w * 0.14f),
            Offset(w * 0.22f, h * 0.39f) to (w * 0.11f),
            Offset(w * 0.65f, h * 0.47f) to (w * 0.14f)
        )
        swirlCenters.forEach { (center, maxR) ->
            for (ring in 1..3) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = maxR * (ring / 3f) * swirlPulse,
                    center = center,
                    style = Stroke(width = 3f)
                )
            }
        }

        // Sparkling floating sky motes
        for (i in 0..10) {
            val mx = w * ((0.11f + i * 0.085f + skyPhase * 0.3f) % 1f)
            val my = h * (0.14f + (i % 5) * 0.12f) + sin(bobPhase + i) * 14f
            drawCircle(
                color = Color.White.copy(alpha = 0.45f),
                radius = 3.5f + (i % 3) * 1.5f,
                center = Offset(mx, my)
            )
        }
    }
}

@Composable
private fun GrassAndSandTrayCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val grassHeight = 34.dp.toPx()

        // Warm textured golden beach sand
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFC29E52), Color(0xFFE7C77A), Color(0xFFDAB768), Color(0xFFC6A04F)),
                startY = grassHeight * 0.4f,
                endY = h
            ),
            topLeft = Offset(0f, grassHeight * 0.3f),
            size = Size(w, h - grassHeight * 0.3f)
        )

        // Subtle sand pebble details
        for (i in 0..14) {
            val px = w * ((i * 0.073f + 0.04f) % 0.96f)
            val py = grassHeight * 1.4f + ((i * 19f) % (h - grassHeight * 1.6f).coerceAtLeast(10f))
            drawCircle(
                color = Color(0x448A6A2B),
                radius = 3f + (i % 3),
                center = Offset(px, py)
            )
        }

        // Bright lime-green upper grass strip
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF9BE600), Color(0xFF5AB800))
            ),
            topLeft = Offset(0f, 0f),
            size = Size(w, grassHeight * 0.55f)
        )

        drawLine(Color(0xFF244D00), Offset(0f, 0f), Offset(w, 0f), strokeWidth = 3f)

        val bladeCount = 24
        val step = w / bladeCount
        val shadowPath = Path().apply {
            moveTo(0f, grassHeight * 0.35f)
            for (i in 0 until bladeCount) {
                val xMid = i * step + step * 0.5f
                val xEnd = (i + 1) * step
                val tipY = if (i % 2 == 0) grassHeight * 1.05f else grassHeight * 0.85f
                lineTo(xMid, tipY + 8f)
                lineTo(xEnd, grassHeight * 0.38f + 8f)
            }
            lineTo(w, grassHeight * 0.35f)
            close()
        }
        drawPath(path = shadowPath, color = Color(0x55221806))

        val grassBladesPath = Path().apply {
            moveTo(0f, grassHeight * 0.32f)
            for (i in 0 until bladeCount) {
                val xMid = i * step + step * 0.5f
                val xEnd = (i + 1) * step
                val tipY = if (i % 2 == 0) grassHeight * 1.0f else grassHeight * 0.80f
                lineTo(xMid, tipY)
                lineTo(xEnd, grassHeight * 0.35f)
            }
            lineTo(w, 0f)
            lineTo(0f, 0f)
            close()
        }
        drawPath(
            path = grassBladesPath,
            brush = Brush.verticalGradient(colors = listOf(Color(0xFF8CE000), Color(0xFF3E8C00)))
        )
    }
}
