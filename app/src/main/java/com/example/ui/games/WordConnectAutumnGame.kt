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
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.sin

private data class WordConnectLevelSpec(
    val level: Int,
    val wheelChars: List<Char>,
    val targetCells: Map<String, Char>,
    val preSolved: Set<String>,
    val validWords: Map<String, List<String>>,
    val bonusWords: Set<String>
)

/**
 * Full-Screen Play Store-Quality Word Connect "LEVEL 9" (BEST / SET) Autumn Forest Game
 * with animated falling autumn leaves, golden god-rays, textured forest trunks,
 * spring-animated solved tiles, glowing interactive letter wheel, sparkle bursts,
 * and a 3-star confetti Victory overlay.
 */
@Composable
fun WordConnectAutumnGame(
    onBack: () -> Unit,
    onWinXp: (Int) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var levelNumber by remember { mutableIntStateOf(9) }

    val levelSpec = remember(levelNumber) {
        when ((levelNumber - 9).mod(3)) {
            0 -> WordConnectLevelSpec(
                level = levelNumber,
                wheelChars = listOf('E', 'T', 'S', 'B'),
                targetCells = mapOf(
                    "0-0" to 'B', "0-1" to 'E', "0-2" to 'S', "0-3" to 'T',
                    "1-2" to 'E',
                    "2-0" to 'B', "2-1" to 'E', "2-2" to 'T',
                    "3-0" to 'E'
                ),
                preSolved = setOf("0-0", "0-1", "0-2", "0-3"),
                validWords = mapOf(
                    "BEST" to listOf("0-0", "0-1", "0-2", "0-3"),
                    "SET" to listOf("0-2", "1-2", "2-2"),
                    "BET" to listOf("2-0", "2-1", "2-2"),
                    "BE" to listOf("2-0", "3-0")
                ),
                bonusWords = setOf("EST", "TEB", "TES")
            )
            1 -> WordConnectLevelSpec(
                level = levelNumber,
                wheelChars = listOf('A', 'T', 'R', 'S'),
                targetCells = mapOf(
                    "0-0" to 'S', "0-1" to 'T', "0-2" to 'A', "0-3" to 'R',
                    "1-2" to 'R',
                    "2-0" to 'R', "2-1" to 'A', "2-2" to 'T',
                    "3-0" to 'T'
                ),
                preSolved = setOf("0-0", "0-1", "0-2", "0-3"),
                validWords = mapOf(
                    "STAR" to listOf("0-0", "0-1", "0-2", "0-3"),
                    "ART" to listOf("0-2", "1-2", "2-2"),
                    "RAT" to listOf("2-0", "2-1", "2-2"),
                    "SAT" to listOf("0-0", "2-1", "2-2")
                ),
                bonusWords = setOf("TAR", "ARS", "TSAR")
            )
            else -> WordConnectLevelSpec(
                level = levelNumber,
                wheelChars = listOf('O', 'W', 'D', 'R'),
                targetCells = mapOf(
                    "0-0" to 'W', "0-1" to 'O', "0-2" to 'R', "0-3" to 'D',
                    "1-2" to 'O',
                    "2-0" to 'R', "2-1" to 'O', "2-2" to 'W',
                    "3-0" to 'D'
                ),
                preSolved = setOf("0-0", "0-1", "0-2", "0-3"),
                validWords = mapOf(
                    "WORD" to listOf("0-0", "0-1", "0-2", "0-3"),
                    "ROW" to listOf("0-2", "1-2", "2-2"),
                    "ROD" to listOf("2-0", "1-2", "3-0")
                ),
                bonusWords = setOf("DOW", "ORD")
            )
        }
    }

    val solvedCells = remember(levelNumber) {
        mutableStateMapOf<String, Boolean>().apply {
            levelSpec.preSolved.forEach { put(it, true) }
        }
    }

    var coins by remember { mutableIntStateOf(1705) }
    var extraWordsCount by remember { mutableIntStateOf(0) }
    var earnedScore by remember { mutableIntStateOf(0) }
    var burstEvent by remember { mutableStateOf<BurstEvent?>(null) }
    var showVictory by remember { mutableStateOf(false) }

    val wheelLetters = remember(levelNumber) {
        mutableStateListOf<Char>().apply { addAll(levelSpec.wheelChars) }
    }
    val selectedWheelIndices = remember(levelNumber) {
        mutableStateListOf<Int>().apply {
            if (levelNumber == 9) addAll(listOf(1, 0, 2))
        }
    }
    var activeDragOffset by remember { mutableStateOf<Offset?>(null) }

    val currentWord = selectedWheelIndices.map { wheelLetters[it] }.joinToString("")

    fun checkBoardVictory() {
        if (levelSpec.targetCells.keys.all { solvedCells[it] == true }) {
            onWinXp(35)
            showVictory = true
        }
    }

    fun resetLevelState() {
        solvedCells.clear()
        levelSpec.preSolved.forEach { solvedCells[it] = true }
        selectedWheelIndices.clear()
        if (levelNumber == 9) selectedWheelIndices.addAll(listOf(1, 0, 2))
        earnedScore = 0
        showVictory = false
    }

    fun submitCurrentWord(word: String) {
        val keysForWord = levelSpec.validWords[word]
        if (keysForWord != null) {
            val newlySolved = keysForWord.any { solvedCells[it] != true }
            keysForWord.forEach { solvedCells[it] = true }
            if (newlySolved) {
                val gain = word.length * 40
                coins += 15
                earnedScore += gain
                onWinXp(15)
                burstEvent = BurstEvent(
                    id = System.nanoTime(),
                    label = "$word! +15 🪙",
                    accentColor = Color(0xFF56C824),
                    normX = 0.5f,
                    normY = 0.42f
                )
            } else {
                onShowMessage("$word so‘zi allaqachon ochilgan")
            }
        } else if (word in levelSpec.bonusWords) {
            extraWordsCount += 1
            coins += 10
            earnedScore += 50
            onWinXp(5)
            burstEvent = BurstEvent(
                id = System.nanoTime(),
                label = "BONUS: $word +10 🪙",
                accentColor = Color(0xFFF59E0B),
                normX = 0.25f,
                normY = 0.80f
            )
        } else if (word.length >= 2) {
            onShowMessage("$word — jadvalda yo‘q, boshqa harf zanjirini sinab ko‘ring")
        }

        checkBoardVictory()
    }

    val ambientTransition = rememberInfiniteTransition(label = "autumn_ambient")
    val leafFallPhase by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "leaf_fall"
    )
    val sunPulse by ambientTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sun_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("word_connect_autumn_game")
    ) {
        // 1. Rich Painted Autumn Forest Path Background with Animated Sunbeams, Falling Leaves & Lottie Sparkles
        AnimatedAutumnForestBackground(
            leafFallPhase = leafFallPhase,
            sunPulse = sunPulse,
            modifier = Modifier.fillMaxSize()
        )
        LottieAmbientSparklesLayer(alpha = 0.65f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 2. Top Bar: Gear, Back, LEVEL 9, Coins Pill ($ 1705 +)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            resetLevelState()
                            onShowMessage("Bosqich $levelNumber yangilandi")
                        },
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 5.dp,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Sozlamalar",
                                tint = Color(0xFF4798B5),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 5.dp,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("word_connect_back_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Orqaga",
                                tint = Color(0xFF4798B5),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "LEVEL $levelNumber",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        shadow = Shadow(Color(0x99000000), Offset(0f, 3f), 6f)
                    )
                )

                Surface(
                    onClick = {
                        coins += 100
                        burstEvent = BurstEvent(
                            id = System.nanoTime(),
                            label = "+100 TANGA!",
                            accentColor = Color(0xFFFFCA28),
                            normX = 0.82f,
                            normY = 0.14f
                        )
                    },
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    shadowElevation = 5.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFEE55))
                                .border(2.dp, Color(0xFFF2C922), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$",
                                color = Color(0xFFD69800),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }

                        Text(
                            text = coins.toString(),
                            color = Color(0xFF687A86),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )

                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF59B889)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Tanga qo‘shish",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 3. Upper 4x4 Crossword Grid with spring pop-in animation
            Column(
                modifier = Modifier.fillMaxWidth(0.84f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (r in 0..3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (c in 0..3) {
                            val key = "$r-$c"
                            val letter = levelSpec.targetCells[key]
                            if (letter != null) {
                                val isSolved = solvedCells[key] == true
                                val tileBg by animateColorAsState(
                                    targetValue = if (isSolved) Color(0xFF56C824) else Color(0xE8F3EFEA),
                                    animationSpec = tween(250),
                                    label = "tile_bg"
                                )
                                val tileScale by animateFloatAsState(
                                    targetValue = if (isSolved) 1.02f else 0.97f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "tile_pop"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .scale(tileScale)
                                        .shadow(
                                            elevation = if (isSolved) 7.dp else 4.dp,
                                            shape = RoundedCornerShape(11.dp),
                                            ambientColor = Color.Black,
                                            spotColor = Color.Black
                                        )
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(if (isSolved) Color(0xFF2E7D11) else Color(0xFFBDB6AC))
                                        .padding(bottom = 4.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(tileBg)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSolved) Color(0xFF9DF26C) else Color.White.copy(alpha = 0.7f),
                                            shape = RoundedCornerShape(11.dp)
                                        )
                                        .gameBounceClick {
                                            if (!isSolved) {
                                                if (coins >= 15) {
                                                    solvedCells[key] = true
                                                    coins -= 15
                                                    earnedScore += 25
                                                    onWinXp(5)
                                                    checkBoardVictory()
                                                } else {
                                                    onShowMessage("Katakni ochish uchun kamida 15 tanga kerak")
                                                }
                                            }
                                        }
                                        .testTag("word_connect_cell_$key"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSolved) {
                                        Text(
                                            text = letter.toString(),
                                            style = TextStyle(
                                                color = Color.White,
                                                fontSize = 40.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                shadow = Shadow(Color(0x44000000), Offset(0f, 2f), 3f)
                                            )
                                        )
                                    }
                                }
                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Active Formed Word Green Pill ("SET")
            val displayedPillWord = currentWord.ifEmpty { if (levelNumber == 9) "SET" else "..." }
            Box(
                modifier = Modifier
                    .shadow(6.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF2E6B12))
                    .padding(bottom = 4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF7BE842), Color(0xFF56C824))
                        )
                    )
                    .gameBounceClick {
                        submitCurrentWord(displayedPillWord)
                    }
                    .padding(horizontal = 26.dp, vertical = 7.dp)
                    .testTag("word_connect_active_pill"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayedPillWord,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.6.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 5. Lower Section: Left Boosters, Interactive Translucent Wheel, Right Boosters
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BoosterActionColumn(
                        icon = {
                            Icon(
                                imageVector = Icons.Default.GpsFixed,
                                contentDescription = "Nishon yordami",
                                tint = Color(0xFF4798B5),
                                modifier = Modifier.size(26.dp)
                            )
                        },
                        price = "25",
                        onClick = {
                            val firstUnsolved = levelSpec.targetCells.keys.firstOrNull { solvedCells[it] != true }
                            if (firstUnsolved != null && coins >= 25) {
                                coins -= 25
                                solvedCells[firstUnsolved] = true
                                burstEvent = BurstEvent(
                                    id = System.nanoTime(),
                                    label = "${levelSpec.targetCells[firstUnsolved]} ochildi!",
                                    accentColor = Color(0xFF38BDF8)
                                )
                                checkBoardVictory()
                            } else if (firstUnsolved == null) {
                                onShowMessage("Barcha kataklar ochilgan!")
                            }
                        }
                    )

                    BoosterActionColumn(
                        icon = {
                            Icon(
                                imageVector = Icons.Default.AutoFixHigh,
                                contentDescription = "Sehrli tayoqcha",
                                tint = Color(0xFF4798B5),
                                modifier = Modifier.size(26.dp)
                            )
                        },
                        price = "50",
                        onClick = {
                            val unsolved = levelSpec.targetCells.keys.filter { solvedCells[it] != true }.take(2)
                            if (unsolved.isNotEmpty() && coins >= 50) {
                                coins -= 50
                                unsolved.forEach { solvedCells[it] = true }
                                onWinXp(15)
                                burstEvent = BurstEvent(
                                    id = System.nanoTime(),
                                    label = "SEHRLI YORDAM +${unsolved.size}",
                                    accentColor = Color(0xFFA855F7)
                                )
                                checkBoardVictory()
                            }
                        }
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp)
                ) {
                    BoosterActionColumn(
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = "Chiroq yordami",
                                tint = Color(0xFF4798B5),
                                modifier = Modifier.size(26.dp)
                            )
                        },
                        price = "15",
                        onClick = {
                            val nextKey = levelSpec.targetCells.keys.firstOrNull { solvedCells[it] != true }
                            if (nextKey != null && coins >= 15) {
                                coins -= 15
                                solvedCells[nextKey] = true
                                onWinXp(5)
                                checkBoardVictory()
                            }
                        }
                    )
                }

                // Center Translucent Letter Wheel
                InteractiveLetterWheel(
                    letters = wheelLetters,
                    selectedIndices = selectedWheelIndices,
                    activeDragOffset = activeDragOffset,
                    onUpdateSelection = { newIndices ->
                        selectedWheelIndices.clear()
                        selectedWheelIndices.addAll(newIndices)
                    },
                    onUpdateDragOffset = { activeDragOffset = it },
                    onFinishWord = { word ->
                        submitCurrentWord(word)
                    },
                    modifier = Modifier.size(236.dp)
                )

                // Bottom-Left: "Extra Words" Pill
                Surface(
                    onClick = {
                        onShowMessage("Qo‘shimcha topilgan so‘zlar: $extraWordsCount ta")
                    },
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    shadowElevation = 5.dp,
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = extraWordsCount.toString(),
                            color = Color(0xFF3E95B2),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Extra Words",
                            color = Color(0xFF4798B5),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }

                // Bottom-Right: Shuffle Button
                Surface(
                    onClick = {
                        val currentChars = wheelLetters.toList().shuffled()
                        wheelLetters.clear()
                        wheelLetters.addAll(currentChars)
                        selectedWheelIndices.clear()
                    },
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 5.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(48.dp)
                        .testTag("word_connect_shuffle_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Shuffle,
                            contentDescription = "Harflarni aralashtirish",
                            tint = Color(0xFF4798B5),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // 6. Sparkle Burst Overlay
        GameFeedbackBurstLayer(event = burstEvent)

        // 7. Lottie Level-Advance Transition Burst
        LottieGameTransitionOverlay(
            triggerKey = levelNumber.takeIf { it > 9 },
            label = "LEVEL $levelNumber"
        )

        // 8. Play Store 3-Star Victory Celebration
        PlayStoreVictoryOverlay(
            visible = showVictory,
            title = "LEVEL $levelNumber YUTUQ!",
            subtitle = "Barcha so‘zlar topildi • Tanga: $coins 🪙",
            scoreEarned = earnedScore.coerceAtLeast(240),
            xpEarned = 35,
            stars = 3,
            primaryButtonLabel = "LEVEL ${levelNumber + 1}",
            onNextLevel = {
                levelNumber += 1
                earnedScore = 0
                showVictory = false
            },
            onReplay = { resetLevelState() },
            onExit = onBack
        )
    }
}

@Composable
private fun BoosterActionColumn(
    icon: @Composable () -> Unit,
    price: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.gameBounceClick { onClick() }
    ) {
        Surface(
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 5.dp,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                icon()
            }
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.White,
            shadowElevation = 3.dp,
            modifier = Modifier.offset(y = (-6).dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(15.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFEE55)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$",
                        color = Color(0xFFD69800),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(
                    text = price,
                    color = Color(0xFFD69800),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun InteractiveLetterWheel(
    letters: List<Char>,
    selectedIndices: List<Int>,
    activeDragOffset: Offset?,
    onUpdateSelection: (List<Int>) -> Unit,
    onUpdateDragOffset: (Offset?) -> Unit,
    onFinishWord: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    fun getNodeCenter(index: Int, width: Float, height: Float): Offset {
        val cx = width / 2f
        val cy = height / 2f
        val rx = width * 0.31f
        val ry = height * 0.31f
        return when (index) {
            0 -> Offset(cx, cy - ry)
            1 -> Offset(cx - rx, cy + 12f)
            2 -> Offset(cx + rx, cy + 12f)
            else -> Offset(cx, cy + ry + 10f)
        }
    }

    fun findHitNode(point: Offset, width: Float, height: Float): Int? {
        val hitRadius = width * 0.17f
        for (i in letters.indices) {
            val c = getNodeCenter(i, width, height)
            if (hypot(point.x - c.x, point.y - c.y) <= hitRadius) {
                return i
            }
        }
        return null
    }

    Box(
        modifier = modifier
            .onSizeChanged { boxSize = it }
            .pointerInput(letters) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        val w = boxSize.width.toFloat()
                        val h = boxSize.height.toFloat()
                        val hit = findHitNode(startOffset, w, h)
                        if (hit != null) {
                            onUpdateSelection(listOf(hit))
                            onUpdateDragOffset(startOffset)
                        }
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val pos = change.position
                        onUpdateDragOffset(pos)
                        val w = boxSize.width.toFloat()
                        val h = boxSize.height.toFloat()
                        val hit = findHitNode(pos, w, h)
                        if (hit != null && !selectedIndices.contains(hit)) {
                            onUpdateSelection(selectedIndices + hit)
                        }
                    },
                    onDragEnd = {
                        onUpdateDragOffset(null)
                        val formed = selectedIndices.map { letters[it] }.joinToString("")
                        if (formed.length >= 2) {
                            onFinishWord(formed)
                        }
                    },
                    onDragCancel = {
                        onUpdateDragOffset(null)
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Outer translucent rim & frosted glass wheel
            drawCircle(
                color = Color(0x44FFFFFF),
                radius = w * 0.50f,
                center = Offset(w / 2f, h / 2f)
            )
            drawCircle(
                color = Color(0xC2FFFFFF),
                radius = w * 0.485f,
                center = Offset(w / 2f, h / 2f)
            )

            // Green glowing connecting lines
            if (selectedIndices.isNotEmpty()) {
                for (i in 0 until selectedIndices.size - 1) {
                    val start = getNodeCenter(selectedIndices[i], w, h)
                    val end = getNodeCenter(selectedIndices[i + 1], w, h)
                    drawLine(
                        color = Color(0x4456C824),
                        start = start,
                        end = end,
                        strokeWidth = 22.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFF56C824),
                        start = start,
                        end = end,
                        strokeWidth = 14.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                val lastCenter = getNodeCenter(selectedIndices.last(), w, h)
                if (activeDragOffset != null) {
                    drawLine(
                        color = Color(0xFF56C824),
                        start = lastCenter,
                        end = activeDragOffset,
                        strokeWidth = 14.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        if (boxSize.width > 0) {
            val w = boxSize.width.toFloat()
            val h = boxSize.height.toFloat()
            val nodeDiameterDp = 58.dp

            letters.forEachIndexed { index, ch ->
                val isSelected = selectedIndices.contains(index)
                val centerPx = getNodeCenter(index, w, h)
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.09f else 1.0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "node_scale"
                )

                val relX = ((centerPx.x - w / 2f) / (w / 2f))
                val relY = ((centerPx.y - h / 2f) / (h / 2f))

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = (relX * 74).dp, y = (relY * 74).dp)
                        .size(nodeDiameterDp * scale)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) Color(0xFF56C824) else Color.Transparent
                        )
                        .gameBounceClick {
                            if (selectedIndices.contains(index)) {
                                if (selectedIndices.last() == index && selectedIndices.size >= 2) {
                                    val word = selectedIndices.map { letters[it] }.joinToString("")
                                    onFinishWord(word)
                                } else {
                                    onUpdateSelection(selectedIndices - index)
                                }
                            } else {
                                val updated = selectedIndices + index
                                onUpdateSelection(updated)
                                val word = updated.map { letters[it] }.joinToString("")
                                if (word.length >= 3) {
                                    onFinishWord(word)
                                }
                            }
                        }
                        .testTag("wheel_letter_$ch"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ch.toString(),
                        color = if (isSelected) Color.White else Color(0xFF0A0A0A),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedAutumnForestBackground(
    leafFallPhase: Float,
    sunPulse: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Warm misty autumn sunlight gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFC47321),
                    Color(0xFFE6A445),
                    Color(0xFFFBE1A4),
                    Color(0xFFD69038),
                    Color(0xFFA85B16)
                )
            )
        )

        // Glowing sunlit forest clearing
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFFCE8).copy(alpha = 0.92f * sunPulse),
                    Color(0xAAFFE09E),
                    Color.Transparent
                ),
                center = Offset(w * 0.52f, h * 0.54f),
                radius = w * 0.72f
            ),
            center = Offset(w * 0.52f, h * 0.54f),
            radius = w * 0.72f
        )

        // Perspective forest dirt & leaf-strewn path
        val pathShape = Path().apply {
            moveTo(w * 0.36f, h * 0.54f)
            lineTo(w * 0.66f, h * 0.54f)
            lineTo(w * 1.08f, h)
            lineTo(-w * 0.08f, h)
            close()
        }
        drawPath(
            path = pathShape,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFF3CE8B), Color(0xFFD79C4A), Color(0xFFB76E22)),
                startY = h * 0.54f,
                endY = h
            )
        )

        // Painted textured tree trunks with bark light ridges
        val trunks = listOf(
            Triple(-0.03f, 0.11f, 0.74f) to Color(0xFF472B13),
            Triple(0.11f, 0.075f, 0.60f) to Color(0xFF5D3A1C),
            Triple(0.32f, 0.055f, 0.44f) to Color(0xFF724B27),
            Triple(0.43f, 0.040f, 0.36f) to Color(0xFF835B34),
            Triple(0.63f, 0.058f, 0.47f) to Color(0xFF6B4623),
            Triple(0.76f, 0.19f, 0.80f) to Color(0xFF422811)
        )
        trunks.forEach { (geom, baseColor) ->
            val (xFrac, wFrac, hFrac) = geom
            val tx = w * xFrac
            val tw = w * wFrac
            val th = h * hFrac
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(baseColor, baseColor.copy(alpha = 0.82f), Color(0xFF9C6D3F)),
                    startX = tx,
                    endX = tx + tw
                ),
                topLeft = Offset(tx, 0f),
                size = Size(tw, th)
            )
            // Bark vertical grain lines
            drawLine(
                color = Color(0x552B1707),
                start = Offset(tx + tw * 0.35f, h * 0.05f),
                end = Offset(tx + tw * 0.32f, th * 0.92f),
                strokeWidth = 3f
            )
        }

        // Diagonal golden sunbeams streaming through the trees
        val beamColors = listOf(Color(0x38FFFDE7), Color.Transparent)
        listOf(0.24f, 0.46f, 0.66f).forEachIndexed { i, startFrac ->
            val beam = Path().apply {
                moveTo(w * startFrac, 0f)
                lineTo(w * (startFrac + 0.11f), 0f)
                lineTo(w * (startFrac + 0.34f), h * 0.82f)
                lineTo(w * (startFrac + 0.10f), h * 0.82f)
                close()
            }
            drawPath(
                path = beam,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        beamColors[0].copy(alpha = (0.28f - i * 0.04f) * sunPulse),
                        beamColors[1]
                    )
                )
            )
        }

        // Multi-tone autumn canopy clusters (amber, crimson, bright gold)
        val foliageClusters = listOf(
            Triple(0.14f, 0.08f, Color(0xFFD97B19)),
            Triple(0.32f, 0.05f, Color(0xFFE89B2D)),
            Triple(0.50f, 0.07f, Color(0xFFF5C156)),
            Triple(0.68f, 0.06f, Color(0xFFD67315)),
            Triple(0.86f, 0.10f, Color(0xFFB8560D)),
            Triple(0.24f, 0.18f, Color(0xFFE08822)),
            Triple(0.74f, 0.20f, Color(0xFFCC5B14)),
            Triple(0.10f, 0.28f, Color(0xFFC96512)),
            Triple(0.88f, 0.32f, Color(0xFFB5510C))
        )
        foliageClusters.forEach { (fx, fy, col) ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(col.copy(alpha = 0.85f), col.copy(alpha = 0.3f), Color.Transparent),
                    center = Offset(w * fx, h * fy),
                    radius = w * 0.22f
                ),
                radius = w * 0.22f,
                center = Offset(w * fx, h * fy)
            )
        }

        // Animated falling golden & crimson autumn leaves
        for (i in 0 until 16) {
            val baseX = (i * 0.068f + 0.05f) % 0.94f
            val fallProgress = (leafFallPhase + i * 0.09f) % 1f
            val lx = w * baseX + sin(fallProgress * 2f * PI.toFloat() + i) * 28f
            val ly = fallProgress * h
            val leafColor = when (i % 3) {
                0 -> Color(0xFFE65100)
                1 -> Color(0xFFFFB300)
                else -> Color(0xFFC62828)
            }
            rotate(degrees = fallProgress * 360f + i * 35f, pivot = Offset(lx, ly)) {
                drawOval(
                    color = leafColor.copy(alpha = 0.85f),
                    topLeft = Offset(lx - 11f, ly - 5f),
                    size = Size(22f, 11f)
                )
            }
        }
    }
}
