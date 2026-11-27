package com.example.ui.games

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class Crossword2026TileKind {
    EMPTY,
    MAGENTA_CROSS,
    WHITE_WORD,
    FROSTED_SLOT
}

private data class Crossword2026Cell(
    val row: Int,
    val col: Int,
    val targetChar: Char,
    val kind: Crossword2026TileKind,
    val clueHint: String = ""
)

private data class Crossword2026LevelSpec(
    val level: Int,
    val cells: List<Crossword2026Cell>,
    val letterDeck: List<Char>
)

/**
 * Full-Screen Play Store-Quality "CROSS / WORD 2026" Alpine Sunset & Palm Fronds 3D Crossword Game.
 * Features:
 * - True full-bleed coral-red outer frame (#FF4B1F) & curved neon-lime "2026" badge (#D8FF38)
 * - Animated Alpine Sunset mountains, sunbeams, gently swaying tropical palm fronds & fireflies
 * - 3D beveled magenta "C R O S S" + white "W O R D" tiles + spring-animated frosted glass slots
 * - Sparkle particle bursts + Play Store 3-star confetti Victory celebration
 */
@Composable
fun Crossword2026AlpineGame(
    onBack: () -> Unit,
    onScoreEarned: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var level by remember { mutableIntStateOf(1) }

    val levelSpec = remember(level) {
        if (level % 2 == 1) {
            Crossword2026LevelSpec(
                level = level,
                cells = listOf(
                    Crossword2026Cell(0, 1, 'C', Crossword2026TileKind.MAGENTA_CROSS),
                    Crossword2026Cell(0, 2, 'A', Crossword2026TileKind.FROSTED_SLOT, "CAT — Mushuk (C _ _)"),
                    Crossword2026Cell(0, 3, 'T', Crossword2026TileKind.FROSTED_SLOT, "CAT / TOD — (C A _)"),
                    Crossword2026Cell(1, 1, 'R', Crossword2026TileKind.MAGENTA_CROSS),
                    Crossword2026Cell(1, 3, 'O', Crossword2026TileKind.FROSTED_SLOT, "TOD — (T _ D)"),
                    Crossword2026Cell(2, 0, 'W', Crossword2026TileKind.WHITE_WORD),
                    Crossword2026Cell(2, 1, 'O', Crossword2026TileKind.MAGENTA_CROSS),
                    Crossword2026Cell(2, 2, 'R', Crossword2026TileKind.WHITE_WORD),
                    Crossword2026Cell(2, 3, 'D', Crossword2026TileKind.WHITE_WORD),
                    Crossword2026Cell(3, 1, 'S', Crossword2026TileKind.MAGENTA_CROSS),
                    Crossword2026Cell(4, 1, 'S', Crossword2026TileKind.MAGENTA_CROSS),
                    Crossword2026Cell(4, 2, 'U', Crossword2026TileKind.FROSTED_SLOT, "SUN — Quyosh (S _ _)"),
                    Crossword2026Cell(4, 3, 'N', Crossword2026TileKind.FROSTED_SLOT, "SUN — Quyosh (S U _)")
                ),
                letterDeck = listOf('A', 'T', 'O', 'U', 'N')
            )
        } else {
            Crossword2026LevelSpec(
                level = level,
                cells = listOf(
                    Crossword2026Cell(0, 1, 'L', Crossword2026TileKind.MAGENTA_CROSS),
                    Crossword2026Cell(0, 2, 'A', Crossword2026TileKind.FROSTED_SLOT, "LAP — (L _ P)"),
                    Crossword2026Cell(0, 3, 'P', Crossword2026TileKind.FROSTED_SLOT, "LAP / PEN — (L A _)"),
                    Crossword2026Cell(1, 1, 'E', Crossword2026TileKind.MAGENTA_CROSS),
                    Crossword2026Cell(1, 3, 'E', Crossword2026TileKind.FROSTED_SLOT, "PEN — Ruchka (P _ N)"),
                    Crossword2026Cell(2, 0, 'M', Crossword2026TileKind.WHITE_WORD),
                    Crossword2026Cell(2, 1, 'A', Crossword2026TileKind.MAGENTA_CROSS),
                    Crossword2026Cell(2, 2, 'I', Crossword2026TileKind.WHITE_WORD),
                    Crossword2026Cell(2, 3, 'N', Crossword2026TileKind.WHITE_WORD),
                    Crossword2026Cell(3, 1, 'R', Crossword2026TileKind.MAGENTA_CROSS),
                    Crossword2026Cell(4, 1, 'N', Crossword2026TileKind.MAGENTA_CROSS),
                    Crossword2026Cell(4, 2, 'E', Crossword2026TileKind.FROSTED_SLOT, "NET — Tarmoq (N _ T)"),
                    Crossword2026Cell(4, 3, 'T', Crossword2026TileKind.FROSTED_SLOT, "NET — Tarmoq (N E _)")
                ),
                letterDeck = listOf('A', 'P', 'E', 'E', 'T')
            )
        }
    }

    val cellLookup = remember(levelSpec) {
        levelSpec.cells.associateBy { it.row to it.col }
    }
    val frostedSlots = remember(levelSpec) {
        levelSpec.cells.filter { it.kind == Crossword2026TileKind.FROSTED_SLOT }
    }

    val filledSlots = remember(levelSpec) { mutableStateMapOf<Pair<Int, Int>, Char>() }
    var selectedSlot by remember(levelSpec) { mutableStateOf<Pair<Int, Int>?>(null) }
    var statusText by remember(levelSpec) {
        mutableStateOf("CROSS × WORD 2026 • Shaffof kataklarni bosing yoki harf tanlang")
    }
    var bonusScore by remember { mutableIntStateOf(2026) }
    var burstEvent by remember { mutableStateOf<BurstEvent?>(null) }
    var showVictory by remember { mutableStateOf(false) }

    fun checkSolvedState() {
        val allSolved = frostedSlots.all { filledSlots[it.row to it.col] == it.targetChar }
        if (allSolved) {
            onScoreEarned(250)
            showVictory = true
        }
    }

    val ambientTransition = rememberInfiniteTransition(label = "alpine_ambient")
    val swayPhase by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "palm_sway"
    )
    val glowPulse by ambientTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sunset_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFF4B1F))
            .testTag("crossword_2026_alpine_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Main Coral-Red Framed Alpine Sunset Artwork matching Image 3 pixel-for-pixel
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                val frameWidth = maxWidth
                val frameHeight = maxHeight

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    // 1. Animated Alpine Sunset Mountain, Pine Forest, Meadow, Swaying Palms & Lottie Sparkles
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawAnimatedAlpineSunsetAndPalmsScene(
                            swayPhase = swayPhase,
                            glowPulse = glowPulse
                        )
                    }
                    LottieAmbientSparklesLayer(alpha = 0.60f)

                    // 2. Clean Floating In-Game Back & Level Pill (doesn't crowd the artwork)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .shadow(5.dp, CircleShape)
                                .clip(CircleShape)
                                .background(Color(0xBB1E1B2E))
                                .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                                .gameBounceClick { onBack() }
                                .testTag("crossword_2026_back_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Orqaga",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .shadow(4.dp, RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xBB1E1B2E))
                                .border(1.5.dp, Color(0xFFD8FF38), RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFFD8FF38),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "LVL $level • $bonusScore XP",
                                color = Color(0xFFD8FF38),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    // 3. Center 5x4 3D Crossword Grid ("CROSS" vertical magenta + "WORD" horizontal white + frosted slots)
                    val tileSize: Dp = (minOf(frameWidth, frameHeight) * 0.168f).coerceIn(54.dp, 76.dp)
                    val tileSpacing: Dp = (tileSize * 0.11f).coerceIn(5.dp, 9.dp)

                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = (-8).dp),
                        verticalArrangement = Arrangement.spacedBy(tileSpacing),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        for (r in 0..4) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(tileSpacing),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (c in 0..3) {
                                    val cell = cellLookup[r to c]
                                    if (cell == null) {
                                        Spacer(modifier = Modifier.size(tileSize))
                                    } else {
                                        val isSelected = selectedSlot == (r to c)
                                        val filledChar = filledSlots[r to c]
                                        Crossword2026BeveledTile(
                                            cell = cell,
                                            filledChar = filledChar,
                                            isSelected = isSelected,
                                            tileSize = tileSize,
                                            onClick = {
                                                if (cell.kind == Crossword2026TileKind.FROSTED_SLOT) {
                                                    selectedSlot = r to c
                                                    statusText = cell.clueHint
                                                } else {
                                                    statusText = "CROSS × WORD 2026 • Asosiy kesishma: ${cell.targetChar}"
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Sweeping Coral-Red Bottom-Left Badge with Bold Italic Neon-Lime "2026"
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val badgeTopY = h * 0.805f

                        val badgePath = Path().apply {
                            moveTo(0f, badgeTopY)
                            lineTo(w * 0.39f, badgeTopY)
                            cubicTo(
                                w * 0.485f, badgeTopY,
                                w * 0.495f, h * 0.90f,
                                w * 0.565f, h * 0.975f
                            )
                            quadraticTo(w * 0.595f, h, w * 0.64f, h)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(path = badgePath, color = Color(0xFFFF4B1F))
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(0.54f)
                            .height(frameHeight * 0.19f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "2026",
                            style = TextStyle(
                                color = Color(0xFFD8FF38),
                                fontSize = (minOf(frameWidth, frameHeight).value * 0.135f).sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                letterSpacing = 1.sp,
                                shadow = Shadow(Color(0x55000000), Offset(2f, 3f), 4f)
                            ),
                            modifier = Modifier.testTag("crossword_2026_badge_text")
                        )
                    }
                }
            }

            // Interactive Glossy Letter Deck & Boosters Bar styled seamlessly on Coral Frame
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = statusText,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Hint button
                        Box(
                            modifier = Modifier
                                .shadow(4.dp, RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFD8FF38))
                                .gameBounceClick {
                                    val nextEmpty = frostedSlots.firstOrNull {
                                        filledSlots[it.row to it.col] != it.targetChar
                                    }
                                    if (nextEmpty != null) {
                                        filledSlots[nextEmpty.row to nextEmpty.col] = nextEmpty.targetChar
                                        selectedSlot = nextEmpty.row to nextEmpty.col
                                        bonusScore += 50
                                        onScoreEarned(50)
                                        burstEvent = BurstEvent(
                                            id = System.nanoTime(),
                                            label = "'${nextEmpty.targetChar}' OCHILDI! +50",
                                            accentColor = Color(0xFFF725EB)
                                        )
                                        statusText = "Maslahat: '${nextEmpty.targetChar}' o‘rnatildi!"
                                        checkSolvedState()
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("crossword_2026_hint_btn")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = "Hint",
                                    tint = Color(0xFF1E1B2E),
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Yordam",
                                    color = Color(0xFF1E1B2E),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        // Reset button
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.25f))
                                .gameBounceClick {
                                    filledSlots.clear()
                                    selectedSlot = null
                                    showVictory = false
                                    statusText = "CROSS × WORD 2026 • Asl ko‘rinish tiklandi"
                                }
                                .testTag("crossword_2026_reset_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 3D Glossy Interactive Letter Keys
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    levelSpec.letterDeck.forEachIndexed { idx, letter ->
                        val isUsed = filledSlots.values.count { it == letter } >=
                            frostedSlots.count { it.targetChar == letter }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(6.dp, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isUsed) Color(0xFF15803D) else Color(0xFFA5069D))
                                .padding(bottom = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = if (isUsed) {
                                            listOf(Color(0xFF4ADE80), Color(0xFF16A34A))
                                        } else {
                                            listOf(Color(0xFFFF59F6), Color(0xFFF725EB))
                                        }
                                    )
                                )
                                .border(1.5.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                                .gameBounceClick {
                                    val targetCell = selectedSlot?.let { cellLookup[it] }
                                        ?.takeIf { it.kind == Crossword2026TileKind.FROSTED_SLOT }
                                        ?: frostedSlots.firstOrNull {
                                            it.targetChar == letter && filledSlots[it.row to it.col] != letter
                                        }
                                        ?: frostedSlots.firstOrNull {
                                            filledSlots[it.row to it.col] == null
                                        }

                                    if (targetCell != null) {
                                        filledSlots[targetCell.row to targetCell.col] = letter
                                        selectedSlot = targetCell.row to targetCell.col
                                        if (letter == targetCell.targetChar) {
                                            bonusScore += 100
                                            onScoreEarned(100)
                                            burstEvent = BurstEvent(
                                                id = System.nanoTime(),
                                                label = "'$letter' AJOYIB! +100",
                                                accentColor = Color(0xFFF725EB)
                                            )
                                            statusText = "To‘g‘ri! '$letter' joylandi (+100 XP)"
                                            checkSolvedState()
                                        } else {
                                            statusText = "'$letter' qo‘yildi — maqsad: '${targetCell.targetChar}'"
                                        }
                                    }
                                }
                                .testTag("crossword_2026_key_${letter}_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter.toString(),
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }

        // Sparkle Burst Layer
        GameFeedbackBurstLayer(event = burstEvent)

        // Lottie Level-Advance Transition Burst
        LottieGameTransitionOverlay(
            triggerKey = level.takeIf { it > 1 },
            label = "BOSQICH $level"
        )

        // Play Store 3-Star Confetti Victory Overlay
        PlayStoreVictoryOverlay(
            visible = showVictory,
            title = "CROSSWORD 2026 G‘ALABA!",
            subtitle = "Barcha yashirin so‘zlar yechildi!",
            scoreEarned = 500,
            xpEarned = 50,
            stars = 3,
            primaryButtonLabel = "BOSQICH ${level + 1}",
            onNextLevel = {
                level += 1
                showVictory = false
            },
            onReplay = {
                filledSlots.clear()
                selectedSlot = null
                showVictory = false
            },
            onExit = onBack
        )
    }
}

@Composable
private fun Crossword2026BeveledTile(
    cell: Crossword2026Cell,
    filledChar: Char?,
    isSelected: Boolean,
    tileSize: Dp,
    onClick: () -> Unit
) {
    val targetScale = when {
        isSelected -> 1.09f
        filledChar != null -> 1.03f
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "tileScale"
    )

    val cornerShape = RoundedCornerShape(10.dp)

    when (cell.kind) {
        Crossword2026TileKind.MAGENTA_CROSS -> {
            Box(
                modifier = Modifier
                    .size(tileSize)
                    .scale(scale)
                    .shadow(7.dp, cornerShape, ambientColor = Color.Black, spotColor = Color.Black)
                    .clip(cornerShape)
                    .background(Color(0xFFBC08B4))
                    .gameBounceClick(onClick = onClick)
                    .testTag("crossword_2026_tile_${cell.row}_${cell.col}")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 4.dp)
                        .clip(cornerShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFFF47F5), Color(0xFFF31EE3), Color(0xFFE512D6))
                            )
                        )
                        .border(1.dp, Color(0xFFFF88F9).copy(alpha = 0.65f), cornerShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cell.targetChar.toString(),
                        style = TextStyle(
                            color = Color.White,
                            fontSize = (tileSize.value * 0.60f).sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            shadow = Shadow(Color(0x66000000), Offset(0f, 3f), 4f)
                        )
                    )
                }
            }
        }

        Crossword2026TileKind.WHITE_WORD -> {
            Box(
                modifier = Modifier
                    .size(tileSize)
                    .scale(scale)
                    .shadow(7.dp, cornerShape, ambientColor = Color.Black, spotColor = Color.Black)
                    .clip(cornerShape)
                    .background(Color(0xFFC4C8D0))
                    .gameBounceClick(onClick = onClick)
                    .testTag("crossword_2026_tile_${cell.row}_${cell.col}")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 4.dp)
                        .clip(cornerShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFC), Color(0xFFEEF2F6))
                            )
                        )
                        .border(1.dp, Color.White, cornerShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cell.targetChar.toString(),
                        style = TextStyle(
                            color = Color(0xFF0A0A0C),
                            fontSize = (tileSize.value * 0.60f).sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            shadow = Shadow(Color(0x33000000), Offset(0f, 2f), 2f)
                        )
                    )
                }
            }
        }

        Crossword2026TileKind.FROSTED_SLOT -> {
            val isCorrect = filledChar == cell.targetChar
            Box(
                modifier = Modifier
                    .size(tileSize)
                    .scale(scale)
                    .shadow(
                        elevation = if (filledChar != null) 6.dp else 2.dp,
                        shape = cornerShape,
                        ambientColor = Color(0x55000000),
                        spotColor = Color(0x55000000)
                    )
                    .clip(cornerShape)
                    .background(
                        when {
                            isCorrect -> Color(0xEEFFFFFF)
                            filledChar != null -> Color(0xDDFFE4E6)
                            else -> Color.White.copy(alpha = 0.68f)
                        }
                    )
                    .border(
                        width = if (isSelected) 2.5.dp else 1.2.dp,
                        color = if (isSelected) Color(0xFFD8FF38) else Color.White.copy(alpha = 0.78f),
                        shape = cornerShape
                    )
                    .gameBounceClick(onClick = onClick)
                    .testTag("crossword_2026_slot_${cell.row}_${cell.col}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .background(Color.Black.copy(alpha = 0.16f))
                )

                if (filledChar != null) {
                    Text(
                        text = filledChar.toString(),
                        style = TextStyle(
                            color = if (isCorrect) Color(0xFF0F172A) else Color(0xFFE11D48),
                            fontSize = (tileSize.value * 0.58f).sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }

        Crossword2026TileKind.EMPTY -> {
            Spacer(modifier = Modifier.size(tileSize))
        }
    }
}

private fun DrawScope.drawAnimatedAlpineSunsetAndPalmsScene(
    swayPhase: Float,
    glowPulse: Float
) {
    val w = size.width
    val h = size.height

    // 1. Lavender-violet to warm rose sunset sky gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFB4A5F5),
                Color(0xFFD1BEF9),
                Color(0xFFF3D5EC),
                Color(0xFFFDE2E4)
            ),
            startY = 0f,
            endY = h * 0.52f
        ),
        size = Size(w, h * 0.54f)
    )

    // Radiant sunset horizon glow behind the Dolomite peaks
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFE5B4).copy(alpha = 0.75f * glowPulse),
                Color(0x44FFAB91),
                Color.Transparent
            ),
            center = Offset(w * 0.68f, h * 0.34f),
            radius = w * 0.52f
        ),
        radius = w * 0.52f,
        center = Offset(w * 0.68f, h * 0.34f)
    )

    // Soft violet clouds in upper-left/center sky
    val cloudPath = Path().apply {
        moveTo(w * 0.16f, h * 0.28f)
        cubicTo(w * 0.25f, h * 0.24f, w * 0.38f, h * 0.23f, w * 0.52f, h * 0.26f)
        cubicTo(w * 0.45f, h * 0.29f, w * 0.26f, h * 0.30f, w * 0.16f, h * 0.28f)
        close()
    }
    drawPath(path = cloudPath, color = Color(0xFF7B77B8).copy(alpha = 0.45f))

    // 2. Jagged Sunlit Rose-Purple Alpine/Dolomite Mountain Peaks
    val dolomitePeaks = Path().apply {
        moveTo(w * 0.43f, h * 0.46f)
        lineTo(w * 0.49f, h * 0.33f)
        lineTo(w * 0.55f, h * 0.28f)
        lineTo(w * 0.59f, h * 0.31f)
        lineTo(w * 0.63f, h * 0.295f)
        lineTo(w * 0.67f, h * 0.33f)
        lineTo(w * 0.75f, h * 0.21f)
        lineTo(w * 0.85f, h * 0.18f)
        lineTo(w * 0.94f, h * 0.20f)
        lineTo(w, h * 0.22f)
        lineTo(w, h * 0.52f)
        lineTo(w * 0.43f, h * 0.52f)
        close()
    }
    drawPath(
        path = dolomitePeaks,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF7D5A7E), Color(0xFFB57B8C), Color(0xFFD98A8C), Color(0xFF8C6282)),
            start = Offset(w * 0.48f, h * 0.20f),
            end = Offset(w, h * 0.50f)
        )
    )

    val cliffHighlight = Path().apply {
        moveTo(w * 0.72f, h * 0.24f)
        lineTo(w * 0.77f, h * 0.20f)
        lineTo(w * 0.82f, h * 0.36f)
        lineTo(w * 0.70f, h * 0.38f)
        close()
    }
    drawPath(path = cliffHighlight, color = Color(0xFFF3B3A6).copy(alpha = 0.55f))

    // 3. Deep Blue-Slate Mountain Ridge
    val leftMountain = Path().apply {
        moveTo(0f, h * 0.41f)
        lineTo(w * 0.11f, h * 0.405f)
        lineTo(w * 0.24f, h * 0.43f)
        lineTo(w * 0.46f, h * 0.38f)
        lineTo(w * 0.78f, h * 0.44f)
        lineTo(w, h * 0.46f)
        lineTo(w, h * 0.78f)
        lineTo(0f, h * 0.82f)
        close()
    }
    drawPath(
        path = leftMountain,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF2B4162), Color(0xFF1F324D), Color(0xFF18283E)),
            startY = h * 0.38f,
            endY = h * 0.80f
        )
    )

    val midForestSlope = Path().apply {
        moveTo(0f, h * 0.56f)
        quadraticTo(w * 0.35f, h * 0.50f, w * 0.65f, h * 0.48f)
        lineTo(w, h * 0.47f)
        lineTo(w, h * 0.82f)
        lineTo(0f, h * 0.84f)
        close()
    }
    drawPath(
        path = midForestSlope,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF22374A), Color(0xFF172836), Color(0xFF101F24)),
            startY = h * 0.47f,
            endY = h * 0.82f
        )
    )

    // 4. Sunlit Green Alpine Meadow Valley
    val meadowPath = Path().apply {
        moveTo(0f, h * 0.79f)
        quadraticTo(w * 0.45f, h * 0.75f, w, h * 0.77f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(
        path = meadowPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF4F771D), Color(0xFF6A9222), Color(0xFF7B9A26), Color(0xFF5D761E)),
            startY = h * 0.76f,
            endY = h
        )
    )

    for (i in 0..4) {
        val yStart = h * (0.83f + i * 0.035f)
        drawLine(
            color = Color(0xFF314D12).copy(alpha = 0.45f),
            start = Offset(w * 0.42f, yStart),
            end = Offset(w * 0.98f, yStart - h * 0.04f),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round
        )
    }

    // 5. Dense Evergreen Pine Tree Line Silhouette
    val treeCount = 26
    for (i in 0 until treeCount) {
        val progress = i.toFloat() / treeCount
        val treeX = w * (0.17f + progress * 0.83f)
        val baseLineY = if (progress > 0.45f) {
            h * (0.76f + (progress - 0.45f) * 0.10f)
        } else {
            h * (0.80f - progress * 0.05f)
        }
        val treeH = h * (0.13f + (i % 5) * 0.024f)
        val treeW = w * (0.045f + (i % 3) * 0.012f)

        val pinePath = Path().apply {
            moveTo(treeX, baseLineY - treeH)
            lineTo(treeX - treeW * 0.5f, baseLineY)
            lineTo(treeX + treeW * 0.5f, baseLineY)
            close()
        }
        val isSunlitRight = i % 2 == 0 && progress > 0.35f
        drawPath(
            path = pinePath,
            color = if (isSunlitRight) Color(0xFF284718) else Color(0xFF112214)
        )
    }

    // 6. Floating Golden Meadow Fireflies / Light Motes
    for (i in 0..9) {
        val fx = w * (0.12f + i * 0.09f) + cos(swayPhase + i) * 14f
        val fy = h * (0.58f + (i % 4) * 0.09f) + sin(swayPhase * 1.3f + i) * 10f
        drawCircle(
            color = Color(0xFFD8FF38).copy(alpha = 0.55f * glowPulse),
            radius = 4f + (i % 3) * 1.5f,
            center = Offset(fx, fy)
        )
    }

    // 7. Gently Swaying Top-Left & Top-Right Lush Tropical Palm Fronds
    val swayOffset = sin(swayPhase) * (w * 0.018f)
    drawCornerPalmFronds(isLeft = true, swayOffset = swayOffset)
    drawCornerPalmFronds(isLeft = false, swayOffset = -swayOffset)
}

private fun DrawScope.drawCornerPalmFronds(isLeft: Boolean, swayOffset: Float) {
    val w = size.width
    val h = size.height

    val originX = if (isLeft) -w * 0.02f else w * 1.02f
    val originY = -h * 0.02f
    val dir = if (isLeft) 1f else -1f

    val stems = listOf(
        Triple(w * 0.31f, h * 0.14f, 18),
        Triple(w * 0.13f, h * 0.39f, 20)
    )

    stems.forEachIndexed { stemIdx, (reachX, reachY, leafletCount) ->
        val endX = (if (isLeft) reachX else w - reachX) + swayOffset
        val endY = reachY + swayOffset * 0.35f
        val ctrlX = originX + dir * (reachX * 0.55f)
        val ctrlY = originY + reachY * 0.25f

        val stemPath = Path().apply {
            moveTo(originX, originY)
            quadraticTo(ctrlX, ctrlY, endX, endY)
        }
        drawPath(
            path = stemPath,
            color = Color(0xFF4E8C13),
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )

        for (i in 1..leafletCount) {
            val t = i.toFloat() / leafletCount
            val oneMinusT = 1f - t
            val px = oneMinusT * oneMinusT * originX + 2 * oneMinusT * t * ctrlX + t * t * endX
            val py = oneMinusT * oneMinusT * originY + 2 * oneMinusT * t * ctrlY + t * t * endY

            val leafletLen = (1f - t * 0.55f) * (w * 0.13f)
            val angle = if (stemIdx == 0) {
                if (isLeft) (0.35f + t * 0.55f) else (2.79f - t * 0.55f)
            } else {
                if (isLeft) (0.15f + t * 0.35f) else (2.99f - t * 0.35f)
            }

            val tipX = px + cos(angle) * leafletLen * (if (stemIdx == 1 && !isLeft) -0.4f else 1f)
            val tipY = py + sin(angle).coerceAtLeast(0.25f) * leafletLen

            val leafPath = Path().apply {
                moveTo(px, py)
                quadraticTo((px + tipX) * 0.5f + dir * 4f, (py + tipY) * 0.5f - 3f, tipX, tipY)
                quadraticTo((px + tipX) * 0.5f - dir * 2f, (py + tipY) * 0.5f + 3f, px, py)
                close()
            }
            val leafColor = if (i % 2 == 0) Color(0xFF68B61B) else Color(0xFF47890E)
            drawPath(path = leafPath, color = leafColor)
        }
    }
}
