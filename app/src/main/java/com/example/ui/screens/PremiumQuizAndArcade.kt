package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.R
import com.example.ui.state.TestCityUiState
import com.example.ui.viewmodel.TestCityViewModel

private val QuizPurple = Color(0xFF7136ED)
private val QuizDark = Color(0xFF291A68)
private val QuizInk = Color(0xFF1D1647)
private val QuizLavender = Color(0xFFF4F0FF)

@Composable
private fun PremiumHeader(title: String, subtitle: String, emoji: String) {
    Surface(shape = RoundedCornerShape(27.dp), color = Color.Transparent) {
        Row(
            Modifier.fillMaxWidth().background(
                Brush.linearGradient(listOf(QuizDark, QuizPurple, Color(0xFFAB67F4)))
            ).padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text(subtitle, color = Color.White.copy(alpha = .86f), fontSize = 12.sp)
            }
            Text(emoji, fontSize = 48.sp)
        }
    }
}

@Composable
fun PremiumActiveQuizScreen(state: TestCityUiState, viewModel: TestCityViewModel) {
    val subject = state.currentSubject ?: state.allSubjects.firstOrNull()
    val question = state.currentQuestion
    val mode = when (state.currentScreen.kind) {
        "dtmquiz" -> "dtm"
        "nationalquiz" -> "national"
        "attestationquiz" -> "attestation"
        "internationalquiz" -> "international"
        "mixedquiz" -> "mixed"
        else -> "topic"
    }
    val exam = mode in setOf("dtm", "national", "attestation", "international")
    val alreadyAnswered = state.answerReviews.any { it.questionIndex == state.currentQuestionIndex }
    val progress = state.currentQuestionIndex.toFloat() / state.quizSize.coerceAtLeast(1)
    PremiumHeader(subject?.name ?: "Test ishlash", "${state.selectedGrade}-sinf · ${state.quizMode}", "🧠")
    Spacer(Modifier.height(15.dp))
    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 5.dp) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${state.currentQuestionIndex} / ${state.quizSize}", fontWeight = FontWeight.Bold, color = QuizInk)
                Text("${(progress * 100).toInt()}%", color = QuizPurple, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(9.dp))
            LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                color = QuizPurple, trackColor = QuizLavender)
        }
    }
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        OutlinedButton(onClick = { viewModel.navigateToKind("navigator") }, modifier = Modifier.weight(1f)) { Text("▦ Savollar paneli", fontSize = 12.sp) }
        OutlinedButton(onClick = { viewModel.navigateToKind("pause") }, modifier = Modifier.weight(1f)) { Text("Ⅱ Tanaffus", fontSize = 12.sp) }
    }
    Spacer(Modifier.height(12.dp))
    Surface(shape = RoundedCornerShape(26.dp), color = Color.White, shadowElevation = 7.dp) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text("SAVOL ${state.currentQuestionIndex}", color = QuizPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            Text(question?.text ?: "Savol yuklanmoqda...", color = QuizInk, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 27.sp)
            if(!question?.visualBanner.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Surface(shape = RoundedCornerShape(16.dp), color = QuizLavender) {
                    Text(question?.visualBanner.orEmpty(), Modifier.fillMaxWidth().padding(16.dp),
                        textAlign = TextAlign.Center, color = QuizInk)
                }
            }
            Spacer(Modifier.height(17.dp))
            val choices = question?.options.orEmpty()
            choices.forEachIndexed { index, option ->
                val letter = ('A' + index).toString()
                val selected = state.selectedOption == letter
                val selectionScale by animateFloatAsState(if(selected) 1.01f else 1f, label = "answer_selection")
                Surface(
                    onClick = { if (!alreadyAnswered) viewModel.selectQuizAnswer(letter) },
                    modifier = Modifier.fillMaxWidth().scale(selectionScale).padding(bottom = 9.dp)
                        .testTag("quiz_option_$letter"),
                    color = if(selected) QuizLavender else Color(0xFFFAF9FF),
                    shape = RoundedCornerShape(17.dp),
                    border = BorderStroke(if(selected) 2.dp else 1.dp, if(selected) QuizPurple else Color(0xFFE5E0F2))
                ) {
                    Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = if(selected) QuizPurple else Color(0xFFE7E2F2)) {
                            Box(Modifier.size(35.dp), contentAlignment = Alignment.Center) {
                                Text(letter, fontWeight = FontWeight.Bold, color = if(selected) Color.White else QuizInk)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(option, color = QuizInk, modifier = Modifier.weight(1f), fontWeight = if(selected) FontWeight.SemiBold else FontWeight.Normal)
                        if(selected) Text("✓", fontWeight = FontWeight.Bold, color = QuizPurple, fontSize = 18.sp)
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = { viewModel.toggleBookmarkCurrentQuestion() }) { Text("☆ Saqlash") }
        Button(
            onClick = { viewModel.submitCurrentAnswer(mode) },
            enabled = state.selectedOption.isNotBlank() && !alreadyAnswered,
            modifier = Modifier.weight(1f).testTag("submit_answer_button"),
            colors = ButtonDefaults.buttonColors(containerColor = QuizPurple),
            shape = RoundedCornerShape(19.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) { Text(if(exam) "Javobni saqlash →" else "Tekshirish →", fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun PremiumExplanationScreen(state: TestCityUiState, viewModel: TestCityViewModel) {
    val review = state.activeReview
    val q = review?.question
    val correct = review?.isCorrect == true
    val fromMistakes = state.backStack.lastOrNull()?.let { id ->
        state.allScreens.firstOrNull { it.id == id }?.kind == "mistakes"
    } == true
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.lottie_confetti_burst))
    PremiumHeader(if(correct) "To‘g‘ri javob!" else "Javob tahlili", if(correct) "Ajoyib! Bilimingiz mustahkam." else "Izoh orqali yaxshiroq o‘rganing.", if(correct) "✅" else "📖")
    if(correct) {
        Box(Modifier.fillMaxWidth().height(96.dp)) {
            LottieAnimation(composition, iterations = 1, modifier = Modifier.fillMaxSize())
        }
    } else Spacer(Modifier.height(20.dp))
    Surface(shape = RoundedCornerShape(25.dp), color = Color.White, shadowElevation = 5.dp) {
        Column(Modifier.fillMaxWidth().padding(21.dp)) {
            Text("📚 Izoh va yechim", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = QuizInk)
            Spacer(Modifier.height(12.dp))
            Text(q?.text ?: "Savol ma’lumoti mavjud emas.", fontWeight = FontWeight.SemiBold, color = QuizInk)
            Spacer(Modifier.height(10.dp))
            Text(q?.explanation?.takeIf { it.isNotBlank() } ?: "Bu savol uchun tasdiqlangan izoh hali mavjud emas.", color = QuizInk, lineHeight = 24.sp)
            Spacer(Modifier.height(16.dp))
            Surface(shape = RoundedCornerShape(15.dp), color = Color(0xFFDAF7E9)) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Text("To‘g‘ri javob: ${q?.correctOption ?: "—"}",
                        fontWeight = FontWeight.Bold, color = Color(0xFF12744A))
                    val correctIndex = (q?.correctOption?.firstOrNull()?.uppercaseChar() ?: 'A') - 'A'
                    val correctText = q?.options?.getOrNull(correctIndex)
                    if (!correctText.isNullOrBlank()) {
                        Spacer(Modifier.height(5.dp))
                        Text(correctText, color = QuizInk, lineHeight = 22.sp)
                    }
                }
            }
            val chosen = review?.selectedOption.orEmpty()
            if (!correct && chosen.isNotBlank() && q != null) {
                val selectedIndex = chosen.first().uppercaseChar() - 'A'
                val selectedText = q.options.getOrNull(selectedIndex)
                val reason = review?.mistakeReason
                run {
                    Spacer(Modifier.height(12.dp))
                    Surface(shape = RoundedCornerShape(15.dp), color = Color(0xFFFFF0EF)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text("Nega tanlagan javobingiz noto‘g‘ri?", fontWeight = FontWeight.Bold, color = Color(0xFF9A342E))
                            Spacer(Modifier.height(5.dp))
                            Text("Siz tanlagan: $chosen — ${selectedText ?: "—"}", color = QuizInk, lineHeight = 22.sp)
                            Spacer(Modifier.height(5.dp))
                            Text(reason?.takeIf { it.isNotBlank() }
                                ?: "Bu variant noto‘g‘ri. Yuqoridagi yechim va to‘g‘ri javobni solishtiring; aynan ushbu variantga oid sabab bankda hali kiritilmagan.",
                                color = QuizInk, lineHeight = 22.sp)
                        }
                    }
                }
            }
            if (!q?.sourceRule.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                Text("Qoida yoki formula", color = QuizPurple, fontWeight = FontWeight.Bold)
                Text(q?.sourceRule.orEmpty(), color = QuizInk, lineHeight = 22.sp)
            }
            if (!q?.sourceQuote.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                Text("Manba matni", color = QuizPurple, fontWeight = FontWeight.Bold)
                Text(q?.sourceQuote.orEmpty(), color = QuizInk, lineHeight = 22.sp)
            }
            Spacer(Modifier.height(12.dp))
            Spacer(Modifier.height(6.dp))
            Text("Darslik va mavzu", color = QuizPurple, fontWeight = FontWeight.Bold)
            if (!q?.sourceBook.isNullOrBlank()) {
                Text("Kitob: ${q?.sourceBook}", color = QuizInk, fontSize = 14.sp)
            }
            val topic = q?.topicTitle?.takeIf { it.isNotBlank() }
                ?: q?.topicCode?.takeIf { it.isNotBlank() }
            if (topic != null) {
                Text("Mavzu: $topic", color = QuizInk, fontSize = 14.sp)
            }
            if (q?.sourcePage != null && q.sourcePage > 0) {
                Text("Bet: ${q.sourcePage}", color = QuizInk, fontSize = 14.sp)
            }
            if (q?.sourceBook.isNullOrBlank() && topic == null && q?.sourcePage == null) {
                Text("Bu savolning darslik, mavzu va bet ma’lumotlari hali tasdiqlanmagan.",
                    color = Color(0xFF6B6784), fontSize = 12.sp)
            }
        }
    }
    Spacer(Modifier.height(20.dp))
    if (fromMistakes) {
        Button(onClick = { viewModel.returnToMistakes() }, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = QuizPurple)) { Text("Xatolar tahliliga qaytish") }
    } else {
        Button(onClick = { viewModel.proceedToNextQuestion() }, modifier = Modifier.fillMaxWidth().testTag("next_question_button"),
            colors = ButtonDefaults.buttonColors(containerColor = QuizPurple)) { Text("Keyingi savol →") }
        TextButton(onClick = { viewModel.finishQuizNow("Mavzuli test", "result") }, modifier = Modifier.fillMaxWidth()) { Text("Natijani ko‘rish", color = QuizPurple) }
    }
}

@Composable
fun PremiumResultScreen(state: TestCityUiState, viewModel: TestCityViewModel) {
    val total = state.quizSize.coerceAtLeast(1)
    val right = state.lastCorrectCount.coerceIn(0, total)
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.lottie_victory_trophy))
    PremiumHeader("Test natijasi", "Sinov yakunlandi — natijangiz tayyor!", "🏆")
    Box(Modifier.fillMaxWidth().height(155.dp), contentAlignment = Alignment.Center) {
        LottieAnimation(composition, iterations = LottieConstants.IterateForever, modifier = Modifier.size(155.dp))
    }
    Surface(color = Color.White, shape = RoundedCornerShape(26.dp), shadowElevation = 6.dp) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${state.lastScorePercent}%", color = QuizPurple, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)
            Text("$right / $total to‘g‘ri javob", fontWeight = FontWeight.Bold, color = QuizInk)
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(progress = { (state.lastScorePercent / 100f).coerceIn(0f,1f) },
                modifier = Modifier.fillMaxWidth().height(11.dp).clip(CircleShape),
                color = QuizPurple, trackColor = QuizLavender)
            Spacer(Modifier.height(17.dp))
            Text("✅ To‘g‘ri: $right      ❌ Xato: ${total-right}", color = QuizInk)
        }
    }
    Spacer(Modifier.height(17.dp))
    Button(onClick = { viewModel.navigateToKind("mistakes") }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = QuizPurple)) {
        Text("Xatolarni tahlil qilish")
    }
    OutlinedButton(onClick = { viewModel.navigateToKind("subjectpick") }, modifier = Modifier.fillMaxWidth()) { Text("Qayta test ishlash") }
    TextButton(onClick = { viewModel.navigateToKind("home") }, modifier = Modifier.fillMaxWidth()) { Text("Bosh sahifaga qaytish") }
}

@Composable
fun PremiumArcadeHub(state: TestCityUiState, viewModel: TestCityViewModel) {
    PremiumHeader("O‘yinlar olami", "Bilimni o‘yinga aylantiring · ${state.xpPoints} XP", "🎮")
    Spacer(Modifier.height(15.dp))
    Text("O‘ynash uchun birini tanlang", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = QuizInk)
    Spacer(Modifier.height(12.dp))
    val games = listOf(
        Triple("🧩", "Krossvord 2026", "crossword"),
        Triple("🔤", "Word Connect", "word"),
        Triple("🎈", "Bubble Word Sky", "speed"),
        Triple("🧠", "Xotira kartalari", "memory"),
        Triple("🃏", "Mosini top", "matching"),
        Triple("🔢", "Ketma-ketlik", "sequence"),
        Triple("⚡", "To‘g‘ri / noto‘g‘ri", "truefalse")
    )
    games.chunked(2).forEach { pair ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            pair.forEachIndexed { i, game ->
                val color = if((games.indexOf(game) % 4) < 2) Color(0xFFE7D9FF) else Color(0xFFFFDDED)
                var tapped by remember { mutableStateOf(false) }
                val scale by animateFloatAsState(if(tapped) .95f else 1f, label = "arcade_tap")
                Surface(onClick = { tapped = !tapped; viewModel.navigateToKind(game.third) },
                    modifier = Modifier.weight(1f).scale(scale).testTag("arcade_${game.third}"),
                    color = color, shape = RoundedCornerShape(24.dp)) {
                    Column(Modifier.heightIn(min = 159.dp).padding(15.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                        Text(game.first, fontSize = 51.sp)
                        Text(game.second, color = QuizInk, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Text("▶ O‘ynash", color = QuizPurple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
            if(pair.size == 1) Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
    }
}
