package com.example.ui.games

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
private fun AnimatedArcadeBackground(
    topColor: Color,
    midColor: Color,
    bottomColor: Color,
    orbColor: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "arcade_bg")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.verticalGradient(colors = listOf(topColor, midColor, bottomColor))
            )

            for (i in 0..8) {
                val cx = w * (0.12f + (i * 0.11f) % 0.85f) + cos(phase + i) * 28f
                val cy = h * (0.14f + (i * 0.13f) % 0.78f) + sin(phase * 0.8f + i) * 34f
                val r = w * (0.09f + (i % 3) * 0.05f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orbColor.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = r
                    ),
                    radius = r,
                    center = Offset(cx, cy)
                )
            }
        }
        LottieAmbientSparklesLayer(alpha = 0.70f)
    }
}

@Composable
private fun ArcadeGameTopHud(
    title: String,
    badge: String,
    score: Int,
    onBack: () -> Unit,
    onReset: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .shadow(5.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f))
                .border(1.5.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                .gameBounceClick(onClick = onBack)
                .testTag("arcade_back_btn"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Orqaga",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = badge,
                color = Color(0xFFFFEA00),
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp
            )
            Text(
                text = title,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x55000000))
                    .border(1.5.dp, Color(0xFFFFD600), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFEA00),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$score",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .gameBounceClick(onClick = onReset),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Qayta",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Full-Screen Play Store-Quality Matching Pairs Game ("Mosini top").
 */
@Composable
fun MatchingPairsFullScreenGame(
    onBack: () -> Unit,
    onWinXp: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var level by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var burstEvent by remember { mutableStateOf<BurstEvent?>(null) }
    var showVictory by remember { mutableStateOf(false) }

    val pairs = remember(level) {
        when ((level - 1) % 2) {
            0 -> listOf(
                Triple(0, "Na", "Natriy"),
                Triple(1, "O", "Kislorod"),
                Triple(2, "H", "Vodorod"),
                Triple(3, "Fe", "Temir")
            )
            else -> listOf(
                Triple(0, "π ≈", "3.14"),
                Triple(1, "√144", "12"),
                Triple(2, "2⁵", "32"),
                Triple(3, "9²", "81")
            )
        }
    }

    val leftItems = remember(pairs) { pairs.map { it.first to it.second } }
    val rightItems = remember(pairs) { pairs.map { it.first to it.third }.shuffled() }

    val matchedIds = remember(level) { mutableStateListOf<Int>() }
    var selectedLeft by remember(level) { mutableStateOf<Int?>(null) }
    var selectedRight by remember(level) { mutableStateOf<Int?>(null) }

    fun checkPair(leftId: Int?, rightId: Int?) {
        if (leftId != null && rightId != null) {
            if (leftId == rightId) {
                matchedIds.add(leftId)
                combo += 1
                val gained = 100 + combo * 25
                score += gained
                onWinXp(10)
                burstEvent = BurstEvent(
                    id = System.nanoTime(),
                    label = "MOS KELDI! +$gained",
                    accentColor = Color(0xFF4ADE80)
                )
                selectedLeft = null
                selectedRight = null
                if (matchedIds.size == pairs.size) {
                    onWinXp(25)
                    showVictory = true
                }
            } else {
                combo = 0
                burstEvent = BurstEvent(
                    id = System.nanoTime(),
                    label = "Qayta urining!",
                    accentColor = Color(0xFFFB7185)
                )
                selectedLeft = null
                selectedRight = null
            }
        }
    }

    Box(modifier = modifier.fillMaxSize().testTag("matching_fullscreen_game")) {
        AnimatedArcadeBackground(
            topColor = Color(0xFF1A1048),
            midColor = Color(0xFF2B2475),
            bottomColor = Color(0xFF121C44),
            orbColor = Color(0xFF38BDF8)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ArcadeGameTopHud(
                title = "Mosini Top",
                badge = "BOSQICH $level • COMBO x${combo.coerceAtLeast(1)}",
                score = score,
                onBack = onBack,
                onReset = {
                    matchedIds.clear()
                    selectedLeft = null
                    selectedRight = null
                    combo = 0
                    showVictory = false
                }
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Chap va o‘ng ustundagi mos juftliklarni ulang",
                color = Color(0xFFCBD5E1),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
            ) {
                for (i in pairs.indices) {
                    val (lId, lLabel) = leftItems[i]
                    val (rId, rLabel) = rightItems[i]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Match3DCard(
                            label = lLabel,
                            isMatched = matchedIds.contains(lId),
                            isSelected = selectedLeft == lId,
                            accent = Color(0xFF38BDF8),
                            onClick = {
                                if (!matchedIds.contains(lId)) {
                                    selectedLeft = lId
                                    checkPair(lId, selectedRight)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Match3DCard(
                            label = rLabel,
                            isMatched = matchedIds.contains(rId),
                            isSelected = selectedRight == rId,
                            accent = Color(0xFFA855F7),
                            onClick = {
                                if (!matchedIds.contains(rId)) {
                                    selectedRight = rId
                                    checkPair(selectedLeft, rId)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        GameFeedbackBurstLayer(event = burstEvent)

        PlayStoreVictoryOverlay(
            visible = showVictory,
            title = "JUFTLIKLAR TOPILDI!",
            subtitle = "Bosqich $level • $score ball",
            scoreEarned = score,
            xpEarned = 35,
            primaryButtonLabel = "BOSQICH ${level + 1}",
            onNextLevel = {
                level += 1
                showVictory = false
            },
            onReplay = {
                matchedIds.clear()
                showVictory = false
            },
            onExit = onBack
        )
    }
}

@Composable
private fun Match3DCard(
    label: String,
    isMatched: Boolean,
    isSelected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = when {
            isMatched -> 0.96f
            isSelected -> 1.05f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "match_card_scale"
    )
    val bgTop by animateColorAsState(
        targetValue = when {
            isMatched -> Color(0xFF22C55E)
            isSelected -> accent
            else -> Color(0xFF334155)
        },
        label = "match_card_bg"
    )
    val bgBottom = when {
        isMatched -> Color(0xFF15803D)
        isSelected -> accent.copy(alpha = 0.7f)
        else -> Color(0xFF1E293B)
    }

    Box(
        modifier = modifier
            .height(78.dp)
            .scale(scale)
            .shadow(8.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(bgBottom)
            .padding(bottom = 5.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bgTop)
            .border(
                width = if (isSelected || isMatched) 2.dp else 1.dp,
                color = if (isSelected) Color(0xFFFFEA00) else Color.White.copy(alpha = 0.35f),
                shape = RoundedCornerShape(18.dp)
            )
            .gameBounceClick(enabled = !isMatched, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            if (isMatched) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Full-Screen Play Store-Quality 3D Card-Flip Memory Game ("Xotira kartalari").
 */
@Composable
fun MemoryMatchFullScreenGame(
    onBack: () -> Unit,
    onWinXp: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var level by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var moves by remember { mutableIntStateOf(0) }
    var burstEvent by remember { mutableStateOf<BurstEvent?>(null) }
    var showVictory by remember { mutableStateOf(false) }

    val cards = remember(level) {
        val symbols = if (level % 2 == 1) {
            listOf("∑", "⚛", "π", "★", "∑", "⚛", "π", "★")
        } else {
            listOf("DNA", "H₂O", "E=mc²", "Ω", "DNA", "H₂O", "E=mc²", "Ω")
        }
        symbols.shuffled()
    }

    val flippedIndices = remember(level) { mutableStateListOf<Int>() }
    val matchedIndices = remember(level) { mutableStateListOf<Int>() }
    var pendingCheck by remember(level) { mutableStateOf(false) }

    LaunchedEffect(flippedIndices.size) {
        if (flippedIndices.size == 2) {
            pendingCheck = true
            moves += 1
            val a = flippedIndices[0]
            val b = flippedIndices[1]
            if (cards[a] == cards[b]) {
                delay(220)
                matchedIndices.add(a)
                matchedIndices.add(b)
                flippedIndices.clear()
                score += 120
                onWinXp(10)
                burstEvent = BurstEvent(
                    id = System.nanoTime(),
                    label = "${cards[a]} TOPILDI! +120",
                    accentColor = Color(0xFF4ADE80)
                )
                if (matchedIndices.size == cards.size) {
                    onWinXp(30)
                    showVictory = true
                }
            } else {
                delay(650)
                flippedIndices.clear()
            }
            pendingCheck = false
        }
    }

    Box(modifier = modifier.fillMaxSize().testTag("memory_fullscreen_game")) {
        AnimatedArcadeBackground(
            topColor = Color(0xFF0F2B3C),
            midColor = Color(0xFF174A5B),
            bottomColor = Color(0xFF0C1E2B),
            orbColor = Color(0xFF2DD4BF)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ArcadeGameTopHud(
                title = "Xotira Kartalari",
                badge = "BOSQICH $level • URINISH: $moves",
                score = score,
                onBack = onBack,
                onReset = {
                    flippedIndices.clear()
                    matchedIndices.clear()
                    moves = 0
                    showVictory = false
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
            ) {
                for (r in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (c in 0 until 2) {
                            val idx = r * 2 + c
                            val isFaceUp = flippedIndices.contains(idx) || matchedIndices.contains(idx)
                            val isMatched = matchedIndices.contains(idx)
                            Flip3DMemoryCard(
                                symbol = cards[idx],
                                isFaceUp = isFaceUp,
                                isMatched = isMatched,
                                onClick = {
                                    if (!pendingCheck && !isFaceUp && flippedIndices.size < 2) {
                                        flippedIndices.add(idx)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.45f)
                            )
                        }
                    }
                }
            }
        }

        GameFeedbackBurstLayer(event = burstEvent)

        PlayStoreVictoryOverlay(
            visible = showVictory,
            title = "XOTIRA CHEMPIONI!",
            subtitle = "$moves ta urinishda barcha juftliklar ochildi!",
            scoreEarned = score,
            xpEarned = 35,
            primaryButtonLabel = "BOSQICH ${level + 1}",
            onNextLevel = {
                level += 1
                moves = 0
                showVictory = false
            },
            onReplay = {
                flippedIndices.clear()
                matchedIndices.clear()
                moves = 0
                showVictory = false
            },
            onExit = onBack
        )
    }
}

@Composable
private fun Flip3DMemoryCard(
    symbol: String,
    isFaceUp: Boolean,
    isMatched: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFaceUp) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "card_flip_3d"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .shadow(8.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(
                when {
                    rotation <= 90f -> Brush.verticalGradient(
                        colors = listOf(Color(0xFF0284C7), Color(0xFF0369A1))
                    )
                    isMatched -> Brush.verticalGradient(
                        colors = listOf(Color(0xFF4ADE80), Color(0xFF16A34A))
                    )
                    else -> Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0))
                    )
                }
            )
            .border(
                width = 2.dp,
                color = if (isMatched) Color(0xFFFFEA00) else Color.White.copy(alpha = 0.5f),
                shape = RoundedCornerShape(20.dp)
            )
            .gameBounceClick(enabled = !isFaceUp, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (rotation <= 90f) {
            Text(
                text = "?",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Black
            )
        } else {
            Text(
                text = symbol,
                color = if (isMatched) Color.White else Color(0xFF0F172A),
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.graphicsLayer { rotationY = 180f }
            )
        }
    }
}

/**
 * Full-Screen Play Store-Quality Sequence Order Game ("Ketma-ketlik").
 */
@Composable
fun SequenceOrderFullScreenGame(
    onBack: () -> Unit,
    onWinXp: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val targetOrder = remember {
        listOf("1. Qadimgi davr", "2. O‘rta asrlar", "3. Yangi davr", "4. Eng yangi davr")
    }
    val currentOrder = remember {
        mutableStateListOf(
            "3. Yangi davr",
            "1. Qadimgi davr",
            "4. Eng yangi davr",
            "2. O‘rta asrlar"
        )
    }
    var score by remember { mutableIntStateOf(0) }
    var burstEvent by remember { mutableStateOf<BurstEvent?>(null) }
    var showVictory by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().testTag("sequence_fullscreen_game")) {
        AnimatedArcadeBackground(
            topColor = Color(0xFF281242),
            midColor = Color(0xFF4C1D95),
            bottomColor = Color(0xFF1E1B4B),
            orbColor = Color(0xFFF472B6)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ArcadeGameTopHud(
                title = "Ketma-ketlik",
                badge = "XRONOLOGIYA",
                score = score,
                onBack = onBack,
                onReset = {
                    currentOrder.clear()
                    currentOrder.addAll(listOf("3. Yangi davr", "1. Qadimgi davr", "4. Eng yangi davr", "2. O‘rta asrlar"))
                    showVictory = false
                }
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Yuqoriga ko‘tarish uchun kartani bosing",
                color = Color(0xFFE2E8F0),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
            ) {
                currentOrder.forEachIndexed { index, item ->
                    val isInPlace = item == targetOrder[index]
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                            .shadow(8.dp, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isInPlace) Color(0xFF15803D) else Color(0xFF4338CA))
                            .padding(bottom = 5.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isInPlace) Color(0xFF22C55E) else Color(0xFF6366F1))
                            .border(
                                width = 1.5.dp,
                                color = if (isInPlace) Color(0xFFFFEA00) else Color.White.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .gameBounceClick {
                                if (index > 0) {
                                    val tmp = currentOrder[index - 1]
                                    currentOrder[index - 1] = currentOrder[index]
                                    currentOrder[index] = tmp
                                    if (currentOrder.toList() == targetOrder) {
                                        score += 300
                                        onWinXp(25)
                                        burstEvent = BurstEvent(
                                            id = System.nanoTime(),
                                            label = "TO‘G‘RI TARTIB! +300",
                                            accentColor = Color(0xFF4ADE80)
                                        )
                                        showVictory = true
                                    }
                                }
                            }
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Icon(
                                imageVector = if (isInPlace) Icons.Default.Check else Icons.Default.ArrowUpward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        GameFeedbackBurstLayer(event = burstEvent)

        PlayStoreVictoryOverlay(
            visible = showVictory,
            title = "MUKAMMAL TARTIB!",
            subtitle = "Tarixiy davrlar to‘g‘ri joylashtirildi!",
            scoreEarned = score.coerceAtLeast(300),
            xpEarned = 30,
            primaryButtonLabel = "QAYTA O‘YNASH",
            onNextLevel = {
                currentOrder.clear()
                currentOrder.addAll(listOf("3. Yangi davr", "1. Qadimgi davr", "4. Eng yangi davr", "2. O‘rta asrlar"))
                showVictory = false
            },
            onReplay = {
                currentOrder.clear()
                currentOrder.addAll(listOf("3. Yangi davr", "1. Qadimgi davr", "4. Eng yangi davr", "2. O‘rta asrlar"))
                showVictory = false
            },
            onExit = onBack
        )
    }
}

/**
 * Full-Screen Play Store-Quality True/False Lightning Blitz Game ("To‘g‘ri yoki noto‘g‘ri").
 */
@Composable
fun TrueFalseRushFullScreenGame(
    onBack: () -> Unit,
    onWinXp: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val questions = remember {
        listOf(
            "Suvning kimyoviy formulasi H₂O." to true,
            "Yorug‘lik tovushdan sekinroq tarqaladi." to false,
            "O‘zbekiston poytaxti — Toshkent shahri." to true,
            "Uchburchakning ichki burchaklari yig‘indisi 360°." to false
        )
    }
    var qIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var burstEvent by remember { mutableStateOf<BurstEvent?>(null) }
    var showVictory by remember { mutableStateOf(false) }

    val (statement, expected) = questions[qIndex]

    fun submitChoice(choice: Boolean) {
        if (choice == expected) {
            streak += 1
            val pts = 100 + streak * 25
            score += pts
            onWinXp(10)
            burstEvent = BurstEvent(
                id = System.nanoTime(),
                label = "TO‘G‘RI! +$pts",
                accentColor = Color(0xFF4ADE80)
            )
        } else {
            streak = 0
            burstEvent = BurstEvent(
                id = System.nanoTime(),
                label = "XATO!",
                accentColor = Color(0xFFFB7185)
            )
        }
        if (qIndex < questions.lastIndex) {
            qIndex += 1
        } else {
            onWinXp(25)
            showVictory = true
        }
    }

    Box(modifier = modifier.fillMaxSize().testTag("truefalse_fullscreen_game")) {
        AnimatedArcadeBackground(
            topColor = Color(0xFF1F1135),
            midColor = Color(0xFF581C87),
            bottomColor = Color(0xFF1E1B4B),
            orbColor = Color(0xFFF59E0B)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ArcadeGameTopHud(
                title = "Tezkor Hukm",
                badge = "SAVOL ${qIndex + 1}/${questions.size} • STREAK x$streak",
                score = score,
                onBack = onBack,
                onReset = {
                    qIndex = 0
                    score = 0
                    streak = 0
                    showVictory = false
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(16.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFFCBD5E1))
                        .padding(bottom = 7.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.verticalGradient(colors = listOf(Color.White, Color(0xFFF1F5F9)))
                        )
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = statement,
                            color = Color(0xFF0F172A),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            lineHeight = 32.sp
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(66.dp)
                        .shadow(8.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF15803D))
                        .padding(bottom = 5.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF22C55E))
                        .gameBounceClick { submitChoice(true) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("TO‘G‘RI", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(66.dp)
                        .shadow(8.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFB91C1C))
                        .padding(bottom = 5.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFEF4444))
                        .gameBounceClick { submitChoice(false) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("NOTO‘G‘RI", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                }
            }
        }

        GameFeedbackBurstLayer(event = burstEvent)

        PlayStoreVictoryOverlay(
            visible = showVictory,
            title = "BLITZ YAKUNLANDI!",
            subtitle = "Jami ball: $score",
            scoreEarned = score.coerceAtLeast(150),
            xpEarned = 30,
            primaryButtonLabel = "YANA O‘YNASH",
            onNextLevel = {
                qIndex = 0
                score = 0
                streak = 0
                showVictory = false
            },
            onReplay = {
                qIndex = 0
                score = 0
                streak = 0
                showVictory = false
            },
            onExit = onBack
        )
    }
}
