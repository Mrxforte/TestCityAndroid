package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SubjectRowItem
import com.example.ui.components.TestCityActionRow
import com.example.ui.components.TestCityAdBannerPlaceholder
import com.example.ui.components.TestCityChipGroup
import com.example.ui.components.TestCityPrimaryButton
import com.example.ui.components.TestCityProgressBar
import com.example.ui.components.TestCityScreenHeader
import com.example.ui.components.TestCitySecondaryButton
import com.example.ui.state.TestCityUiState
import com.example.ui.theme.TestCityColors
import com.example.ui.theme.TestCityTheme
import com.example.ui.viewmodel.TestCityViewModel

@Composable
fun RenderGamesAndProfileScreens(
    state: TestCityUiState,
    viewModel: TestCityViewModel
) {
    val screen = state.currentScreen
    val subject = state.currentSubject ?: state.allSubjects.first()

    when (screen.kind) {
        // 73. O‘yinlar maydoni
        "games" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Surface(
                shape = TestCityTheme.styles.heroShape,
                color = TestCityColors.Navy,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "PIXEL-PERFECT O‘YINLAR ARKADASI",
                        style = MaterialTheme.typography.labelMedium,
                        color = TestCityColors.Lime
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "3 ta Maxsus So‘z O‘yini",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Crossword 2026 · Word Connect LVL 9 · Bubble Word REAL · ${state.xpPoints} XP",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TestCityColors.NavyMutedText
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { viewModel.navigateToKind("crossword") },
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFFF4B1F),
                            contentColor = Color.White,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("games_hub_crossword_2026")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("2026", color = Color(0xFFD8FF38), fontWeight = FontWeight.Black, fontSize = 11.sp)
                                Text("CROSS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            }
                        }
                        Surface(
                            onClick = { viewModel.navigateToKind("word") },
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF43A022),
                            contentColor = Color.White,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("games_hub_word_connect")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("LVL 9", color = Color(0xFFFFE066), fontWeight = FontWeight.Black, fontSize = 11.sp)
                                Text("BEST/SET", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            }
                        }
                        Surface(
                            onClick = { viewModel.navigateToKind("speed") },
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF0A85EA),
                            contentColor = Color.White,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("games_hub_bubble_sky")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("43101", color = Color(0xFFD8FF38), fontWeight = FontWeight.Black, fontSize = 11.sp)
                                Text("REAL", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            TestCityActionRow(
                title = "Crossword 2026 (CROSS × WORD)",
                subtitle = "Alpine Sunset & Palm Fronds 3D Krossvord",
                iconSymbol = "⊞",
                onClick = { viewModel.navigateToKind("crossword") }
            )
            TestCityActionRow(
                title = "Word Connect · LEVEL 9 (BEST / SET)",
                subtitle = "Kuzgi o‘rmon yo‘lagi va harf g‘ildiragi",
                iconSymbol = "Aa",
                onClick = { viewModel.navigateToKind("word") }
            )
            TestCityActionRow(
                title = "Bubble Word Sky · REAL (Level 1)",
                subtitle = "3D rangli harf sharlari · Live Rank 43101",
                iconSymbol = "ϟ",
                onClick = { viewModel.navigateToKind("speed") }
            )
            TestCityActionRow(
                title = "Krossvord bosqichlari",
                subtitle = "Bosqichlar va fanlar kesimida",
                iconSymbol = "▤",
                onClick = { viewModel.navigateToKind("crosslevels") }
            )
            TestCityActionRow(
                title = "Mosini top",
                subtitle = "Juftliklarni ulang",
                iconSymbol = "⇄",
                onClick = { viewModel.navigateToKind("matching") }
            )
            TestCityActionRow(
                title = "Xotira kartalari",
                subtitle = "Mos kartalarni toping",
                iconSymbol = "▣",
                onClick = { viewModel.navigateToKind("memory") }
            )
            TestCityActionRow(
                title = "Ketma-ketlik",
                subtitle = "Tartibni tiklang",
                iconSymbol = "↕",
                onClick = { viewModel.navigateToKind("sequence") }
            )
            TestCityActionRow(
                title = "To‘g‘ri yoki noto‘g‘ri",
                subtitle = "Hukmni tekshiring",
                iconSymbol = "✓",
                onClick = { viewModel.navigateToKind("truefalse") }
            )
        }

        // 74. O‘yin uchun fan
        "gamesubject" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            state.allSubjects.take(12).forEach { subj ->
                SubjectRowItem(
                    subject = subj,
                    onClick = { viewModel.selectSubject(subj.code, nextKind = "crosslevels") }
                )
            }
        }

        // 75. Kunlik chaqiruv
        "challenge" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(text = "Bugungi uchlik (Pixel-Perfect)", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "1) Crossword 2026 (CROSS/WORD), 2) Word Connect LEVEL 9 (BEST/SET), 3) Bubble Word Sky (REAL).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TestCityProgressBar(progressFraction = 0.33f)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "1. Crossword 2026 o‘ynash",
                onClick = { viewModel.navigateToKind("crossword") }
            )
            TestCitySecondaryButton(
                text = "2. Word Connect (LEVEL 9 · BEST/SET)",
                onClick = { viewModel.navigateToKind("word") }
            )
            TestCitySecondaryButton(
                text = "3. Bubble Word Sky (REAL · Rank 43101)",
                onClick = { viewModel.navigateToKind("speed") }
            )
        }

        // 76. Krossvord bosqichlari
        "crosslevels" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = subject.name,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            for (rowIdx in 0 until 3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (colIdx in 1..2) {
                        val level = rowIdx * 2 + colIdx
                        Surface(
                            onClick = { viewModel.navigateToKind("crossword") },
                            shape = TestCityTheme.styles.cardShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "$level",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TestCityColors.Blue
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (level == 1) "Boshlang‘ich · 2 so‘z" else "Yangi bosqich · 2 so‘z",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            TestCitySecondaryButton(
                text = "Boshqa fan",
                onClick = { viewModel.navigateToKind("gamesubject") }
            )
        }

        // 77. Krossvord (Interactive 7x7 Grid)
        "crossword" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "Kataklarga harf kiriting (KITOB va TARIX)",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            val expectedMap = TestCityViewModel.buildExpectedCrosswordMap()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (r in 0 until 7) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (c in 0 until 7) {
                            val key = "$r-$c"
                            val expectedChar = expectedMap[key]
                            if (expectedChar != null) {
                                val currentVal = state.crosswordCells[key] ?: expectedChar
                                val isCorrect = currentVal.equals(expectedChar, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (isCorrect) TestCityColors.SuccessBg else Color.White
                                        )
                                        .padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    BasicTextField(
                                        value = currentVal,
                                        onValueChange = { viewModel.updateCrosswordCell(key, it) },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = TestCityColors.Ink,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            textAlign = TextAlign.Center
                                        )
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFE8EDF5))
                                )
                            }
                        }
                    }
                }
            }

            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(text = "Eniga", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Bilim manbai, varaqlardan iborat narsa. (5) — KITOB",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Bo‘yiga", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "O‘tmishni o‘rganuvchi fan. (5) — TARIX",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            TestCityPrimaryButton(
                text = "Javoblarni tekshirish",
                onClick = { viewModel.checkCrossword() },
                testTag = "crossword_check_button"
            )
            TestCitySecondaryButton(
                text = "Yordam",
                onClick = { viewModel.navigateToKind("hint") }
            )
        }

        // 78. Krossvord yordami
        "hint" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(text = "Qaysi yordam kerak?", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Birinchi so‘zning birinchi harfi — K (KITOB). Ikkinchi so‘z — T (TARIX).",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            TestCityPrimaryButton(
                text = "Yordam bilan davom etish",
                onClick = { viewModel.navigateToKind("crossword") }
            )
            TestCitySecondaryButton(
                text = "Qo‘shimcha harf ochish",
                onClick = { viewModel.showToast("Harf ochildi: K · T") }
            )
        }

        // 79. Mosini top
        "matching" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "Atama va uning mos javobini ketma-ket tanlang",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            val pairs = listOf(
                0 to "Na", 0 to "Natriy",
                1 to "O", 1 to "Kislorod",
                2 to "H", 2 to "Vodorod"
            )
            for (rowIdx in 0 until 3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (colIdx in 0..1) {
                        val (pairId, label) = pairs[rowIdx * 2 + colIdx]
                        val isMatched = state.matchedPairs.contains(pairId)
                        val isPending = state.pendingMatchChoice?.first == pairId &&
                            state.pendingMatchChoice.second == label
                        Surface(
                            onClick = { viewModel.handleMatchingTap(pairId, label) },
                            enabled = !isMatched,
                            shape = TestCityTheme.styles.cardShape,
                            color = when {
                                isMatched -> TestCityColors.SuccessBg
                                isPending -> TestCityColors.Sky
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isPending) TestCityColors.Blue else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 22.dp, horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isMatched) "$label ✓" else label,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            TestCityPrimaryButton(
                text = "Bosqich natijasi",
                onClick = { viewModel.navigateToKind("gameresult") }
            )
        }

        // 80. Xotira kartalari
        "memory" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "Kartalarni ochib juft belgilarni eslab qoling",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            val symbols = listOf("∑", "∑", "⚛", "Aa", "⚛", "Aa")
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0..1) {
                        val idx = r * 2 + c
                        val flipped = state.flippedMemoryIndices.contains(idx)
                        Surface(
                            onClick = { viewModel.toggleMemoryCard(idx) },
                            shape = TestCityTheme.styles.cardShape,
                            color = if (flipped) TestCityColors.Sky else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .height(92.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (flipped) symbols[idx] else "?",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TestCityColors.Blue
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            TestCityPrimaryButton(
                text = "Bosqich natijasi",
                onClick = { viewModel.navigateToKind("gameresult") }
            )
        }

        // 81. So‘zni top
        "word" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "O‘tmishni o‘rganuvchi fan?",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                "TARIX".forEach { ch ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(TestCityColors.Sky)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = ch.toString(),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TestCityColors.BlueDeep
                        )
                    }
                }
            }
            OutlinedTextField(
                value = state.wordGuess,
                onValueChange = { viewModel.updateWordGuess(it) },
                label = { Text("Javobni yozing") },
                placeholder = { Text("TARIX") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            TestCityPrimaryButton(
                text = "Tekshirish",
                onClick = { viewModel.checkWordGame() }
            )
        }

        // 82. Tezkor savol
        "speed" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "30",
                    style = MaterialTheme.typography.displayLarge,
                    color = TestCityColors.Blue
                )
                Text(
                    text = "soniya · tezkor hisob",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "7 × 8 = ?",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            TestCityChipGroup(
                items = listOf(48, 54, 56, 64),
                selectedItem = state.speedSelectedAnswer,
                onSelect = { viewModel.selectSpeedAnswer(it) }
            )
            TestCityPrimaryButton(
                text = "Javob berish",
                onClick = { viewModel.checkSpeedAnswer() }
            )
        }

        // 83. Ketma-ketlik
        "sequence" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "Davrlarni qadimgidan yangiga tartiblang",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            state.sequenceOrder.forEachIndexed { idx, period ->
                TestCityActionRow(
                    title = "${idx + 1}. $period",
                    subtitle = "Yuqoriga ko‘tarish uchun bosing",
                    iconSymbol = "↑",
                    onClick = { viewModel.moveSequenceItemUp(idx) }
                )
            }
            TestCityPrimaryButton(
                text = "Natijani ko‘rish",
                onClick = { viewModel.navigateToKind("gameresult") }
            )
        }

        // 84. To‘g‘ri yoki noto‘g‘ri
        "truefalse" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    text = "Suvning kimyoviy formulasi H₂O.",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(24.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TestCityPrimaryButton(
                    text = "To‘g‘ri",
                    onClick = { viewModel.answerTrueFalse(true) },
                    modifier = Modifier.weight(1f)
                )
                TestCitySecondaryButton(
                    text = "Noto‘g‘ri",
                    onClick = { viewModel.answerTrueFalse(false) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 85. Bosqich natijasi
        "gameresult" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .rotate(-8f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(TestCityColors.Lime)
                        .padding(horizontal = 28.dp, vertical = 18.dp)
                ) {
                    Text(
                        text = "✦",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TestCityColors.Navy
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Bosqich yakunlandi",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Jami yig‘ilgan ball · ${state.xpPoints} XP",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TestCityPrimaryButton(
                text = "Yana o‘ynash",
                onClick = { viewModel.navigateToKind("games") }
            )
            TestCitySecondaryButton(
                text = "Mukofotlar",
                onClick = { viewModel.navigateToKind("rewards") }
            )
        }

        // 86. Mukofotlar
        "rewards" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            TestCityActionRow(
                title = "Birinchi qadam",
                subtitle = "Birinchi mashqni tugating (+15 XP)",
                iconSymbol = "✦",
                onClick = { viewModel.navigateToKind("games") }
            )
            TestCityActionRow(
                title = "Bilim izlovchi",
                subtitle = "3 ta o‘yin turini sinang",
                iconSymbol = "◇",
                onClick = { viewModel.navigateToKind("games") }
            )
            TestCityActionRow(
                title = "Muntazamlik",
                subtitle = "Kunlik maqsadga qayting",
                iconSymbol = "♨",
                onClick = { viewModel.navigateToKind("dailyplan") }
            )
        }

        // 87. Haftalik reyting
        "leaderboard" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            TestCityChipGroup(
                items = listOf("Haftalik", "Barcha davr"),
                selectedItem = state.leaderboardPeriod,
                onSelect = { viewModel.selectLeaderboardPeriod(it) }
            )
            val leaders = listOf(
                "Dilnoza" to 320,
                "Sardor" to 285,
                state.displayName to (240 + state.xpPoints),
                "Madina" to 210,
                "Javohir" to 195
            ).sortedByDescending { it.second }

            leaders.forEachIndexed { idx, (name, score) ->
                TestCityActionRow(
                    title = name,
                    subtitle = "${idx + 1}-o‘rin · $score XP",
                    iconSymbol = "${idx + 1}",
                    onClick = { viewModel.navigateToKind("profile") }
                )
            }
        }

        // 88. Mening natijalarim
        "statistics" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Surface(
                shape = TestCityTheme.styles.heroShape,
                color = TestCityColors.Navy,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "Har kuni bir qadam",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "5 kunlik faoliyat · ${state.attempts.size} ta saqlangan urinish",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TestCityColors.NavyMutedText
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(text = "Fanlar kesimida", style = MaterialTheme.typography.headlineSmall)
            state.allSubjects.take(4).forEachIndexed { idx, subj ->
                val pct = 85 - idx * 8
                Card(
                    shape = TestCityTheme.styles.cardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = subj.name, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        TestCityProgressBar(progressFraction = pct / 100f)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$pct% o‘zlashtirish",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            TestCityPrimaryButton(
                text = "Natija tarixi",
                onClick = { viewModel.navigateToKind("history") }
            )
        }

        // 89. Natija tarixi (Room Attempt Records)
        "history" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "Room lokal bazasidan ${state.attempts.size} ta urinish",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            state.attempts.forEach { att ->
                val syncTag = if (att.isSynced) "Sinxronlangan ✓" else "Lokal (Sinxron navbatda)"
                TestCityActionRow(
                    title = "${att.mode} · ${att.subjectName}",
                    subtitle = "${att.correctAnswers} / ${att.totalQuestions} (${att.scorePercent}%) · ${att.durationFormatted} · $syncTag",
                    iconSymbol = "▤",
                    onClick = { viewModel.navigateToKind("result") }
                )
            }
        }

        // 90. Profil
        "profile" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(TestCityColors.Sky),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.displayName.take(2).uppercase(),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TestCityColors.Blue
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = state.displayName,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Bilim bilan yuksalamiz · ${state.xpPoints} XP",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TestCityActionRow(
                title = "Profilni tahrirlash",
                subtitle = "Ism va til (${state.language})",
                iconSymbol = "✎",
                onClick = { viewModel.navigateToKind("editprofile") }
            )
            TestCityActionRow(
                title = "Mening natijalarim",
                subtitle = "Fanlar va faoliyat",
                iconSymbol = "↗",
                onClick = { viewModel.navigateToKind("statistics") }
            )
            TestCityActionRow(
                title = "Saqlangan savollar",
                subtitle = "${state.savedQuestions.size} ta savol Room keshida",
                iconSymbol = "☆",
                onClick = { viewModel.navigateToKind("saved") }
            )
            TestCityActionRow(
                title = "Sozlamalar",
                subtitle = "Til, mavzu, offline kesh va eslatma",
                iconSymbol = "⚙",
                onClick = { viewModel.navigateToKind("preferences") }
            )
            TestCityActionRow(
                title = "Sinxronlash va kesh holati",
                subtitle = "${state.activeCacheEntries.size} ta kesh yozuvi · ${state.dirtyCacheCount} ta navbatda",
                iconSymbol = "↻",
                onClick = { viewModel.navigateToKind("sync") }
            )
            TestCityActionRow(
                title = "Hisobdan chiqish",
                subtitle = "Lokal yuklamalar saqlanib qoladi",
                iconSymbol = "↪",
                onClick = { viewModel.navigateToKind("logout") }
            )
        }

        // 91. Profilni tahrirlash
        "editprofile" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            OutlinedTextField(
                value = state.displayName,
                onValueChange = { viewModel.updateProfileName(it) },
                label = { Text("Ism") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_name_input")
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Ilova tili", style = MaterialTheme.typography.titleSmall)
            TestCityChipGroup(
                items = listOf("O‘zbekcha", "Русский", "English"),
                selectedItem = state.language,
                onSelect = { viewModel.selectLanguage(it) }
            )
            TestCityPrimaryButton(
                text = "Saqlash",
                onClick = { viewModel.updateProfileName(state.displayName) }
            )
        }

        // 92. Sozlamalar
        "preferences" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            TestCityActionRow(
                title = "Til",
                subtitle = state.language,
                iconSymbol = "Aa",
                onClick = { viewModel.navigateToKind("language") }
            )
            TestCityActionRow(
                title = "Kunlik maqsad",
                subtitle = "${state.dailyGoalMinutes} daqiqa · ${state.reminderTime}",
                iconSymbol = "◷",
                onClick = { viewModel.navigateToKind("reminder") }
            )
            TestCityActionRow(
                title = "Yuklab olinganlar",
                subtitle = "${state.offlinePacks.size} ta offline mashq paketi",
                iconSymbol = "↓",
                onClick = { viewModel.navigateToKind("downloads") }
            )
            TestCityActionRow(
                title = "Maxfiylik",
                subtitle = "Reklama tanlovlari va ruxsatlar",
                iconSymbol = "◇",
                onClick = { viewModel.navigateToKind("privacy") }
            )
            TestCityActionRow(
                title = "Yordam",
                subtitle = "Savol va murojaatlar",
                iconSymbol = "?",
                onClick = { viewModel.navigateToKind("support") }
            )
        }

        // 93. Eslatma va maqsad
        "reminder" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            OutlinedTextField(
                value = state.reminderTime,
                onValueChange = { viewModel.updateReminderTime(it) },
                label = { Text("Eslatma vaqti") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(text = "Kunlik mashq", style = MaterialTheme.typography.headlineSmall)
            TestCityChipGroup(
                items = listOf(10, 20, 30),
                selectedItem = state.dailyGoalMinutes,
                labelMapper = { "$it daqiqa" },
                onSelect = { viewModel.selectDailyMinutes(it) }
            )
            TestCityPrimaryButton(
                text = "Saqlash",
                onClick = { viewModel.navigateToKind("preferences") }
            )
        }

        // 94. Yordam
        "support" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Test qanday tanlanadi?", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Fan, sinf, darslik va mavzuni tanlang. Keyin hajm va rejimni belgilang.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Internet uzilsa nima bo‘ladi?", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Room Local-First kesh tufayli yuklangan mashqlar lokal davom etadi va aloqa tiklanganda sinxronlanadi.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = state.supportMessage,
                onValueChange = { viewModel.updateSupportMessage(it) },
                label = { Text("Murojaat") },
                placeholder = { Text("Savolingizni yozing…") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            TestCityPrimaryButton(
                text = "Yuborish",
                onClick = { viewModel.showToast("Murojaatingiz lokal navbatga saqlandi") }
            )
        }

        // 95. Internet uzildi
        "offline" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "⌁",
                        style = MaterialTheme.typography.displayLarge,
                        color = TestCityColors.Blue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Internet aloqasi yo‘q — Local-First rejim faol",
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Yuklab olingan ${state.offlinePacks.size} ta paket bilan uzluksiz davom eting.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Offline testlar",
                onClick = { viewModel.navigateToKind("downloads") }
            )
            TestCitySecondaryButton(
                text = "Qayta tekshirish va sinxronlash",
                onClick = { viewModel.navigateToKind("sync") }
            )
        }

        // 96. Ma’lumot yuklanmadi
        "error" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(text = "So‘rov bajarilmadi", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tanlovlaringiz Room lokal keshida saqlandi. Qayta urinib ko‘ring.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Qayta urinish",
                onClick = { viewModel.navigateToKind("loading") }
            )
            TestCitySecondaryButton(
                text = "Tanlovga qaytish",
                onClick = { viewModel.navigateToKind("settings") }
            )
        }

        // 97. Sinxronlash (Local-First Room Sync & Cache TTL Manager)
        "sync" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "Local-First Room kesh va tezkor sinxronizatsiya",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Javoblar va kesh holati",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Faol Room kesh yozuvlari: ${state.activeCacheEntries.size} / 64 (TTL himoyalangan)\n" +
                            "• Sinxronlash navbatidagi yozuvlar: ${state.dirtyCacheCount}\n" +
                            "• Oxirgi tozalangan eski kesh: ${state.lastEvictedCount} ta\n" +
                            "• Oxirgi sinxronlangan yozuvlar: ${state.lastSyncedCount} ta",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Hozir sinxronlash (${state.dirtyCacheCount})",
                onClick = { viewModel.triggerLocalFirstSync() },
                testTag = "sync_screen_action_button"
            )
            TestCitySecondaryButton(
                text = "Muddati o‘tgan keshni tozalash (TTL)",
                onClick = { viewModel.triggerCacheMaintenance() }
            )
            TestCitySecondaryButton(
                text = "Natija tarixiga o‘tish",
                onClick = { viewModel.navigateToKind("history") }
            )
        }

        // 98. Banner holati
        "adstate" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(text = "Javob izohi", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Banner izoh matnidan keyin alohida blokda ko‘rinadi.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            TestCityAdBannerPlaceholder()
            Text(
                text = "Reklama yuklanmasa joy yig‘iladi. CTA reklamadan yetarli ajratiladi. Faol o‘yin kataklari yonida banner ko‘rsatilmaydi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            TestCityPrimaryButton(
                text = "Javob izohi ekraniga",
                onClick = { viewModel.navigateToKind("explanation") }
            )
        }

        // 99. Hisobdan chiqish
        "logout" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(text = "Hisobdan chiqasizmi?", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Qurilmada Room bazasida saqlangan mashqlar yuklab olinganlar bo‘limida qoladi.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Chiqish",
                onClick = { viewModel.navigateToKind("welcome") }
            )
            TestCitySecondaryButton(
                text = "Profilga qaytish",
                onClick = { viewModel.navigateToKind("profile") }
            )
        }

        // 100. Maxfiylik va ruxsatlar
        "privacy" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(text = "Maxfiylik tanlovlari", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Reklama roziligi va qurilma ruxsatlarini boshqaring.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = state.notificationsPermissionEnabled,
                            onCheckedChange = { viewModel.toggleNotificationPermission(it) }
                        )
                        Text(
                            text = "Bildirishnomalar",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = state.micPermissionEnabled,
                            onCheckedChange = { viewModel.toggleMicPermission(it) }
                        )
                        Text(
                            text = "Mikrofon — Speaking mashqlari uchun",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Davom etish",
                onClick = { viewModel.navigateToKind("home") }
            )
        }
    }
}
