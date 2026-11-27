package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.TestCityActionRow
import com.example.ui.components.TestCityAdBannerPlaceholder
import com.example.ui.components.TestCityChipGroup
import com.example.ui.components.TestCityNoteBanner
import com.example.ui.components.TestCityOptionRow
import com.example.ui.components.TestCityPillBadge
import com.example.ui.components.TestCityPrimaryButton
import com.example.ui.components.TestCityProgressBar
import com.example.ui.components.TestCityScreenHeader
import com.example.ui.components.TestCitySecondaryButton
import com.example.ui.state.TestCityUiState
import com.example.ui.theme.TestCityColors
import com.example.ui.theme.TestCityTheme
import com.example.ui.viewmodel.TestCityViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RenderQuizAndExamScreens(
    state: TestCityUiState,
    viewModel: TestCityViewModel
) {
    val screen = state.currentScreen
    val subject = state.currentSubject ?: state.allSubjects.first()

    when (screen.kind) {
        // 24. Fan sahifasi
        "subject" -> {
            TestCityScreenHeader(
                title = subject.name,
                subtitle = "${subject.archetype} · ${subject.grades.joinToString(", ")}-sinf",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Text(
                text = "Qanday mashq qilamiz?",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(6.dp))
            TestCityActionRow(
                title = "Mavzu bo‘yicha",
                subtitle = "Sinf, darslik va mavzu",
                iconSymbol = "▤",
                onClick = { viewModel.navigateToKind("grades") }
            )
            TestCityActionRow(
                title = "Yo‘nalish bo‘yicha",
                subtitle = subject.directions.take(2).joinToString(" · ") { it.name },
                iconSymbol = "⊞",
                onClick = { viewModel.navigateToKind("directions") }
            )
            TestCityActionRow(
                title = "Aralash mashq",
                subtitle = "Shu fan savollari",
                iconSymbol = "⤨",
                onClick = { viewModel.navigateToKind("settings") }
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Fan yo‘nalishlari",
                style = MaterialTheme.typography.headlineSmall
            )
            subject.directions.forEach { dir ->
                TestCityOptionRow(
                    label = dir.name,
                    subtitle = dir.sourceKinds.joinToString(", "),
                    selected = state.selectedDirectionCode == dir.code,
                    onClick = { viewModel.selectDirection(dir.code, nextKind = "settings") }
                )
            }
        }

        // 25. Sinf tanlash
        "grades" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = subject.name,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            TestCityChipGroup(
                items = subject.grades,
                selectedItem = state.selectedGrade,
                labelMapper = { "$it-sinf" },
                onSelect = { viewModel.selectGrade(it) }
            )
            TestCityPrimaryButton(
                text = "Darslikni tanlash",
                onClick = { viewModel.navigateToKind("books") }
            )
        }

        // 26. Darslik tanlash
        "books" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "${subject.name} · ${state.selectedGrade}-sinf",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            val booksForGrade = subject.books.filter { it.startsWith("${state.selectedGrade}-") }
                .ifEmpty { subject.books }

            booksForGrade.forEach { book ->
                val cleanTitle = book.replace('_', ' ').replace('-', ' ')
                TestCityOptionRow(
                    label = cleanTitle,
                    selected = state.selectedBook == book,
                    onClick = { viewModel.selectBook(book, nextKind = "chapters") }
                )
            }
            TestCitySecondaryButton(
                text = "Mavzularni ko‘rish",
                onClick = { viewModel.navigateToKind("topics") }
            )
        }

        // 27. Bob tanlash
        "chapters" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = state.selectedBook.replace('_', ' ').replace('-', ' '),
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            val chapters = listOf(
                "1-bob · Asosiy tushunchalar",
                "2-bob · Amaliy mashqlar",
                "3-bob · Takrorlash"
            )
            chapters.forEach { ch ->
                TestCityOptionRow(
                    label = ch,
                    selected = state.selectedChapter == ch,
                    onClick = { viewModel.selectChapter(ch, nextKind = "topics") }
                )
            }
            Text(
                text = "Bob yozuvlari tanlangan darslik profiliga asoslanadi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // 28. Mavzu tanlash
        "topics" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "${subject.name} · ${state.selectedChapter}",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            val topics = listOf(
                1 to "Asosiy tushunchalar",
                2 to "Qonun va qoidalar",
                3 to "Amaliy topshiriqlar",
                4 to "Yakuniy takrorlash"
            )
            topics.forEach { (id, title) ->
                TestCityOptionRow(
                    label = title,
                    subtitle = "Mavzu #$id · Room keshida mavjud",
                    selected = state.selectedTopicId == id,
                    onClick = { viewModel.selectTopic(id, nextKind = "settings") }
                )
            }
            TestCitySecondaryButton(
                text = "Tayyorlanayotgan mavzu holati",
                onClick = { viewModel.navigateToKind("empty") }
            )
        }

        // 29. Fanga xos yo‘nalish
        "directions" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = subject.name,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            subject.directions.forEach { dir ->
                TestCityOptionRow(
                    label = dir.name,
                    subtitle = "Manba: ${dir.sourceKinds.joinToString(", ")}",
                    selected = state.selectedDirectionCode == dir.code,
                    onClick = { viewModel.selectDirection(dir.code, nextKind = "settings") }
                )
            }
        }

        // 30 & 45. Test parametrlari / Qiyinlik va hajm
        "settings", "mixedsettings" -> {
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
                    Text(text = "Savollar soni", style = MaterialTheme.typography.titleMedium)
                    TestCityChipGroup(
                        items = listOf(10, 20, 30),
                        selectedItem = state.quizSize,
                        labelMapper = { "$it ta" },
                        onSelect = { viewModel.updateQuizSettings(size = it) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Qiyinlik", style = MaterialTheme.typography.titleMedium)
                    TestCityChipGroup(
                        items = listOf("Barchasi", "Oson", "O‘rta", "Qiyin"),
                        selectedItem = state.quizDifficulty,
                        onSelect = { viewModel.updateQuizSettings(difficulty = it) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Rejim", style = MaterialTheme.typography.titleMedium)
                    TestCityChipGroup(
                        items = listOf("Mashq", "Vaqtli sinov"),
                        selectedItem = state.quizMode,
                        onSelect = { viewModel.updateQuizSettings(mode = it) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Tarkibni ko‘rish",
                onClick = {
                    viewModel.navigateToKind(if (screen.kind == "settings") "preview" else "mixedpreview")
                }
            )
        }

        // 31. Test oldidan
        "preview" -> {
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
                        text = subject.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${state.selectedGrade}-sinf · ${state.quizSize} savol · ${state.quizMode}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TestCityColors.Sky
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Yo‘nalish: ${state.selectedDirectionCode.ifBlank { "Mavzu bo‘yicha" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TestCityColors.NavyMutedText
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Mashqda javob izohi tekshirgandan keyin ko‘rinadi. Vaqtli sinovda tahlil yakunda ochiladi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            TestCityPrimaryButton(
                text = "Testni boshlash",
                onClick = { viewModel.navigateToKind("loading") }
            )
        }

        // 32. Savollar yuklanmoqda
        "loading" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            repeat(3) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .height(74.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(TestCityColors.SkySoft)
                )
            }
            Text(
                text = "Savollar to‘plami Room lokal keshidan tayyorlanmoqda…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )
            TestCityPrimaryButton(
                text = "Testni ochish",
                onClick = { viewModel.navigateToKind("quiz") }
            )
            TestCitySecondaryButton(
                text = "Xato holatini ko‘rish",
                onClick = { viewModel.navigateToKind("error") }
            )
        }

        // 33, 47, 56, 62, 66. Active Quiz Screens
        "quiz", "mixedquiz", "dtmquiz", "nationalquiz", "attestationquiz" -> {
            ActiveQuizScreenContent(state = state, viewModel = viewModel)
        }

        // 34. Javob izohi
        "explanation" -> {
            val question = state.currentQuestion ?: viewModel.let {
                state.currentQuestion
            }
            val isCorrect = state.selectedOption == (question?.correctOption ?: "B")
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            TestCityPillBadge(
                text = if (isCorrect) "To‘g‘ri javob (✓)" else "Javobni qayta ko‘rib chiqing",
                backgroundColor = if (isCorrect) TestCityColors.SuccessBg else TestCityColors.FailureBg,
                contentColor = if (isCorrect) TestCityColors.Success else TestCityColors.Failure
            )
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Javob izohi",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = question?.explanation ?: "To‘g‘ri javob darslik manbasi bilan tasdiqlangan.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Manba: ${subject.name} · ${state.selectedBook.replace('_', ' ')}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            TestCityAdBannerPlaceholder()
            TestCityPrimaryButton(
                text = "Keyingi savol",
                onClick = { viewModel.proceedToNextQuestion() },
                testTag = "next_question_button"
            )
            TestCitySecondaryButton(
                text = "Natijani ko‘rish",
                onClick = { viewModel.finishQuizNow("Mavzuli test", "result") }
            )
        }

        // 35. Savollar xaritasi
        "navigator" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "${subject.name} · ${state.quizSize} ta savol",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (qNum in 1..state.quizSize) {
                    val isCurrent = qNum == state.currentQuestionIndex
                    Surface(
                        onClick = { viewModel.jumpToQuestion(qNum) },
                        shape = TestCityTheme.styles.chipShape,
                        color = if (isCurrent) TestCityColors.Navy else MaterialTheme.colorScheme.surface,
                        contentColor = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = qNum.toString(),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }
            }
            Text(
                text = "Ko‘k — joriy savol. Istalgan savol raqamini bosib o‘tishingiz mumkin.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            TestCityPrimaryButton(
                text = "Testni yakunlash",
                onClick = { viewModel.navigateToKind("confirm") }
            )
        }

        // 36. Tanaffus
        "pause" -> {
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
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Ⅱ",
                        style = MaterialTheme.typography.displayLarge,
                        color = TestCityColors.Blue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Javoblaringiz Room lokal keshida saqlangan",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Mashqni davom ettirish",
                onClick = { viewModel.navigateToKind("quiz") }
            )
            TestCitySecondaryButton(
                text = "Testdan chiqish",
                onClick = { viewModel.navigateToKind("confirm") }
            )
        }

        // 37. Yakunlashni tasdiqlash
        "confirm" -> {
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
                    Text(
                        text = "Testni yakunlaysizmi?",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Javob berilmagan savollar yakuniy hisobda alohida ko‘rsatiladi va urinish Room bazasida saqlanadi.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Yakunlash",
                onClick = { viewModel.finishQuizNow("Mavzuli test", "result") }
            )
            TestCitySecondaryButton(
                text = "Testga qaytish",
                onClick = { viewModel.navigateToKind("quiz") }
            )
        }

        // 38, 48, 58, 63, 72. Test / Exam Results
        "result", "mixedresult", "dtmresult", "nationalresult", "internationalresult" -> {
            QuizResultScreenContent(state = state, viewModel = viewModel)
        }

        // 39. Xatolar tahlili
        "mistakes" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            TestCityActionRow(
                title = "1-savol · ${subject.name}",
                subtitle = "Tanlovingiz A · to‘g‘ri javob B",
                iconSymbol = "↻",
                onClick = { viewModel.navigateToKind("explanation") }
            )
            TestCityActionRow(
                title = "4-savol · Atamalar va qoidalar",
                subtitle = "Izoh va darslik manbasini ko‘rish",
                iconSymbol = "↻",
                onClick = { viewModel.navigateToKind("explanation") }
            )
            TestCityPrimaryButton(
                text = "Xatolar bo‘yicha yangi mashq",
                onClick = { viewModel.navigateToKind("preview") }
            )
        }

        // 40. Mavzu tayyorlanmoqda
        "empty" -> {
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
                        text = "Bu mavzu hali tayyorlanmoqda",
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Hozir mavjud mavzulardan birini tanlang.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Boshqa mavzu tanlash",
                onClick = { viewModel.navigateToKind("topics") }
            )
        }

        // 41. Aralash test manbalari
        "mixedsource" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            TestCityActionRow(
                title = "Bitta fan ichida",
                subtitle = "Bir nechta mavzu va qiyinlik",
                iconSymbol = "▤",
                onClick = { viewModel.navigateToKind("multitopic") }
            )
            TestCityActionRow(
                title = "Bir nechta fan",
                subtitle = "Savollar ulushini belgilang",
                iconSymbol = "⤨",
                onClick = { viewModel.navigateToKind("multisubject") }
            )
        }

        // 42. Bir nechta fan
        "multisubject" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "Tanlangan fanlar: ${state.mixedSubjects.size} ta",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            state.allSubjects.take(12).forEach { subj ->
                val isChecked = state.mixedSubjects.contains(subj.code)
                Surface(
                    onClick = { viewModel.toggleMixedSubject(subj.code) },
                    shape = TestCityTheme.styles.rowShape,
                    color = if (isChecked) TestCityColors.SkySelected else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (isChecked) 2.dp else 1.dp,
                        if (isChecked) TestCityColors.Blue else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { viewModel.toggleMixedSubject(subj.code) }
                        )
                        Text(
                            text = subj.name,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
            TestCityPrimaryButton(
                text = "Mavzularni tanlash",
                onClick = { viewModel.navigateToKind("multitopic") }
            )
        }

        // 43. Sinf va mavzular
        "multitopic" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            state.mixedSubjects.forEach { code ->
                val subj = state.allSubjects.firstOrNull { it.code == code } ?: subject
                Card(
                    shape = TestCityTheme.styles.cardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = subj.name, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Sinflar: ${subj.grades.joinToString(", ")}-sinf · Barcha mavjud mavzular",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            TestCityPrimaryButton(
                text = "Savollar ulushi",
                onClick = { viewModel.navigateToKind("distribution") }
            )
        }

        // 44. Savollar taqsimoti
        "distribution" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            state.mixedSubjects.forEach { code ->
                val subj = state.allSubjects.firstOrNull { it.code == code } ?: subject
                val weight = state.mixedWeights[code] ?: 1
                Card(
                    shape = TestCityTheme.styles.cardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${subj.name} (Ulush: $weight)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        TestCityChipGroup(
                            items = listOf(1, 2, 3, 5),
                            selectedItem = weight,
                            labelMapper = { "${it}x" },
                            onSelect = { viewModel.updateMixedWeight(code, it) }
                        )
                    }
                }
            }
            Text(
                text = "Nisbatlar yakuniy hajmga mos butun savol sonlariga normallashtiriladi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            TestCityPrimaryButton(
                text = "Parametrlar",
                onClick = { viewModel.navigateToKind("mixedsettings") }
            )
        }

        // 46. Aralash test tarkibi
        "mixedpreview" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            val mixedNames = state.mixedSubjects.mapNotNull { code ->
                state.allSubjects.firstOrNull { it.code == code }?.name
            }.joinToString(" · ")
            Surface(
                shape = TestCityTheme.styles.heroShape,
                color = TestCityColors.Navy,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "${state.quizSize} ta aralash savol",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = mixedNames,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TestCityColors.Lime
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Bir xil fan va savol ID juftligi qayta qo‘shilmaydi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TestCityPrimaryButton(
                text = "Boshlash",
                onClick = { viewModel.navigateToKind("mixedquiz") }
            )
        }

        // 49. DTM yo‘nalishlari
        "dtmdir" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            listOf("Aniq fanlar", "Tabiiy fanlar", "Gumanitar fanlar", "Tillar").forEach { dir ->
                TestCityOptionRow(
                    label = dir,
                    selected = state.dtmDirection == dir,
                    onClick = { viewModel.selectDtmDirection(dir, nextKind = "dtmprogram") }
                )
            }
        }

        // 50. Dastur va qabul davri
        "dtmprogram" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "Yo‘nalish: ${state.dtmDirection}",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            TestCityNoteBanner(
                text = "Yakuniy tarkib tasdiqlangan qabul davri dasturidan olinadi va lokal keshda saqlanadi."
            )
            TestCityOptionRow(
                label = "Mashq dasturi · uch fan bloki",
                selected = true,
                onClick = {}
            )
            TestCityPrimaryButton(
                text = "Fanlarni tanlash",
                onClick = { viewModel.navigateToKind("dtmsubject1") }
            )
        }

        // 51, 52, 53. DTM Fan Bloklari
        "dtmsubject1", "dtmsubject2", "dtmsubject3" -> {
            val blockIndex = screen.kind.last().digitToInt() - 1
            val currentBlockCode = state.dtmSubjects.getOrElse(blockIndex) { "matematika" }
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "Fan bloki ${blockIndex + 1} / 3",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            state.allSubjects.take(11).forEach { subj ->
                TestCityOptionRow(
                    label = subj.name,
                    selected = currentBlockCode == subj.code,
                    onClick = { viewModel.selectDtmSubjectForBlock(blockIndex, subj.code) }
                )
            }
            val nextKind = if (blockIndex == 2) "dtmblocks" else "dtmsubject${blockIndex + 2}"
            TestCityPrimaryButton(
                text = "Davom etish",
                onClick = { viewModel.navigateToKind(nextKind) }
            )
        }

        // 54. Bloklar va savollar
        "dtmblocks" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            state.dtmSubjects.forEachIndexed { idx, code ->
                val subjName = state.allSubjects.firstOrNull { it.code == code }?.name ?: code
                TestCityActionRow(
                    title = "${idx + 1}-fan · $subjName",
                    subtitle = "30 ta savol · Blok ${idx + 1}",
                    iconSymbol = "▣",
                    onClick = { viewModel.navigateToKind("dtmsubject${idx + 1}") }
                )
            }
            TestCityPrimaryButton(
                text = "Imtihon tartibi",
                onClick = { viewModel.navigateToKind("dtmrules") }
            )
        }

        // 55. Imtihon tartibi
        "dtmrules" -> {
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
                    Text(
                        text = "Vaqtli simulyatsiya",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Qolgan vaqt ekranda ko‘rinadi. Fan bloklari va savollar xaritasi orqali o‘tasiz. Javoblar yakunlagach tahlil qilinadi.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Local-first sessiya har bir javobni Room bazasida darhol keshlaydi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Simulyatsiyani boshlash",
                onClick = { viewModel.navigateToKind("dtmquiz") }
            )
        }

        // 57. Vaqt tugadi
        "timeout" -> {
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
                        text = "00:00",
                        style = MaterialTheme.typography.displayLarge,
                        color = TestCityColors.Failure
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Vaqt yakunlandi",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Oxirgi saqlangan javoblar hisoblanadi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Natijaga o‘tish",
                onClick = { viewModel.finishQuizNow("DTM simulyatsiya", "dtmresult") }
            )
        }

        // 59. Sertifikat markazi
        "certificates" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            TestCityActionRow(
                title = "Milliy sertifikat",
                subtitle = "Fanga mos bo‘lim va baholash",
                iconSymbol = "◇",
                onClick = { viewModel.navigateToKind("national") }
            )
            TestCityActionRow(
                title = "Attestatsiya",
                subtitle = "Mutaxassislik bo‘yicha mashq",
                iconSymbol = "✓",
                onClick = { viewModel.navigateToKind("attestation") }
            )
            TestCityActionRow(
                title = "Xalqaro dasturlar",
                subtitle = "IELTS · TOEFL · SAT · CEFR",
                iconSymbol = "↗",
                onClick = { viewModel.navigateToKind("international") }
            )
        }

        // 60. Milliy sertifikat fani
        "national" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            listOf("tarix" to "Tarix", "matematika" to "Matematika", "fizika" to "Fizika", "ona-tili" to "Ona tili").forEach { (code, label) ->
                TestCityOptionRow(
                    label = label,
                    selected = state.selectedSubjectCode == code,
                    onClick = { viewModel.selectSubject(code, nextKind = "nationalprogram") }
                )
            }
        }

        // 64. Attestatsiya fani
        "attestation" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            TestCityOptionRow(
                label = "Tarix (Attestatsiya)",
                selected = state.selectedSubjectCode == "tarix",
                onClick = { viewModel.selectSubject("tarix", nextKind = "attestationprogram") }
            )
            TestCityOptionRow(
                label = "Matematika (Attestatsiya)",
                selected = state.selectedSubjectCode == "matematika",
                onClick = { viewModel.selectSubject("matematika", nextKind = "attestationprogram") }
            )
        }

        // 61 & 65. Milliy sertifikat / Attestatsiya dasturi
        "nationalprogram", "attestationprogram" -> {
            val isNational = screen.kind == "nationalprogram"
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
                        text = subject.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isNational) "Milliy sertifikat dasturi" else "Pedagoglar attestatsiyasi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TestCityColors.Lime
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            TestCityActionRow(
                title = "Test savollari",
                subtitle = "Savollar soni va vaqt faol dasturdan",
                iconSymbol = "▤",
                onClick = { viewModel.navigateToKind(if (isNational) "nationalquiz" else "attestationquiz") }
            )
            TestCityActionRow(
                title = "Amaliy topshiriqlar",
                subtitle = "Ochiq javob va baholash mezoni",
                iconSymbol = "✎",
                onClick = { viewModel.navigateToKind("productive") }
            )
            TestCityPrimaryButton(
                text = "Mashqni boshlash",
                onClick = { viewModel.navigateToKind(if (isNational) "nationalquiz" else "attestationquiz") }
            )
        }

        // 67. Xalqaro dasturlar
        "international" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            listOf("IELTS Academic", "TOEFL iBT", "SAT", "CEFR").forEach { prog ->
                TestCityOptionRow(
                    label = prog,
                    selected = state.certificateProgram == prog,
                    onClick = { viewModel.selectCertificateProgram(prog, nextKind = "ielts") }
                )
            }
            Text(
                text = "SAT uchun Reading & Writing va Math; IELTS uchun to‘rt ko‘nikma.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // 68. IELTS / SAT bo‘limlari
        "ielts" -> {
            val isSat = state.certificateProgram == "SAT"
            TestCityScreenHeader(
                title = state.certificateProgram,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            if (isSat) {
                TestCityActionRow(
                    title = "Reading & Writing",
                    subtitle = "Matn va savol paneli",
                    iconSymbol = "Aa",
                    onClick = { viewModel.navigateToKind("reading") }
                )
                TestCityActionRow(
                    title = "Math",
                    subtitle = "Formula va masala",
                    iconSymbol = "∑",
                    onClick = {
                        viewModel.selectSubject("matematika", nextKind = "nationalquiz")
                    }
                )
            } else {
                TestCityActionRow(
                    title = "Listening",
                    subtitle = "Audio va javoblar",
                    iconSymbol = "♫",
                    onClick = { viewModel.navigateToKind("listening") }
                )
                TestCityActionRow(
                    title = "Reading",
                    subtitle = "Matn va savollar",
                    iconSymbol = "Aa",
                    onClick = { viewModel.navigateToKind("reading") }
                )
                TestCityActionRow(
                    title = "Writing",
                    subtitle = "Yozma javob",
                    iconSymbol = "✎",
                    onClick = {
                        viewModel.updateProductiveSkill("Writing")
                        viewModel.navigateToKind("productive")
                    }
                )
                TestCityActionRow(
                    title = "Speaking",
                    subtitle = "Nutq yozuvi",
                    iconSymbol = "◉",
                    onClick = {
                        viewModel.updateProductiveSkill("Speaking")
                        viewModel.navigateToKind("productive")
                    }
                )
            }
            TestCityNoteBanner(text = "Bo‘lim natijalari Room lokal keshida saqlanadi.")
        }

        // 69. Listening mashqi
        "listening" -> {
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
                    Text(text = "Part 1 · Academic Library", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    TestCitySecondaryButton(
                        text = "▶ Audio tinglash (01:14 / 03:20)",
                        onClick = { viewModel.showToast("Audio trek lokal keshdan ijro etilmoqda") }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TestCityProgressBar(progressFraction = 0.35f)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Complete the sentence:", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = state.listeningAnswer,
                onValueChange = { viewModel.updateListeningAnswer(it) },
                label = { Text("The library opens at…") },
                placeholder = { Text("8:00 AM") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Reading bo‘limiga o‘tish",
                onClick = { viewModel.navigateToKind("reading") }
            )
        }

        // 70. Reading mashqi
        "reading" -> {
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
                    Text(text = "Practice passage", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Libraries help people learn. Readers can find books, use computers and study together. Some libraries also offer language classes.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "What can readers do in a library?",
                style = MaterialTheme.typography.titleMedium
            )
            listOf("Study together", "Buy vegetables", "Repair cars").forEach { option ->
                TestCityOptionRow(
                    label = option,
                    selected = state.readingAnswer == option,
                    onClick = { viewModel.selectReadingAnswer(option) }
                )
            }
            TestCityPrimaryButton(
                text = "Keyingi bo‘lim",
                onClick = { viewModel.navigateToKind("productive") }
            )
        }

        // 71. Writing va Speaking
        "productive" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            TestCityChipGroup(
                items = listOf("Writing", "Speaking"),
                selectedItem = state.productiveSkill,
                onSelect = { viewModel.updateProductiveSkill(it) }
            )
            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Describe a place where you enjoy studying.",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Baholash mezoni: Task Response, Coherence, Lexical Resource, Grammar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (state.productiveSkill == "Speaking") {
                TestCitySecondaryButton(
                    text = "◉ Ovoznı yozishni boshlash",
                    onClick = { viewModel.showToast("Speaking audio yozuvi keshga saqlandi") }
                )
            } else {
                OutlinedTextField(
                    value = state.productiveText,
                    onValueChange = { viewModel.updateProductiveText(it) },
                    label = { Text("Javobingiz") },
                    placeholder = { Text("Write your essay or response here…") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Natijaga o‘tish",
                onClick = { viewModel.finishQuizNow(state.certificateProgram, "internationalresult") }
            )
        }
    }
}

@Composable
private fun ActiveQuizScreenContent(
    state: TestCityUiState,
    viewModel: TestCityViewModel
) {
    val screen = state.currentScreen
    val subject = state.currentSubject ?: state.allSubjects.first()
    val question = state.currentQuestion ?: viewModel.let {
        state.currentQuestion
    }
    val isDtm = screen.kind == "dtmquiz"
    val quizType = when (screen.kind) {
        "dtmquiz" -> "dtm"
        "mixedquiz" -> "mixed"
        else -> "topic"
    }

    TestCityScreenHeader(
        title = screen.title,
        groupBadge = screen.group,
        onBack = { viewModel.navigateBack() }
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TestCityPillBadge(text = subject.name)
        Text(
            text = if (isDtm) "◷ 01:24:18" else "◷ 09:42",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }

    Spacer(modifier = Modifier.height(10.dp))
    TestCityProgressBar(
        progressFraction = state.currentQuestionIndex.toFloat() / state.quizSize.coerceAtLeast(1).toFloat()
    )
    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${state.currentQuestionIndex} / ${state.quizSize} savol",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            onClick = { viewModel.navigateToKind("navigator") },
            shape = TestCityTheme.styles.chipShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = "Savollar xaritasi",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }
    }

    Spacer(modifier = Modifier.height(20.dp))
    Text(
        text = question?.text ?: "Savol matni",
        style = MaterialTheme.typography.headlineMedium
    )

    if (!question?.visualBanner.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(12.dp))
        Card(
            shape = TestCityTheme.styles.cardShape,
            colors = CardDefaults.cardColors(containerColor = TestCityColors.SkySoft),
            border = BorderStroke(1.dp, TestCityColors.Sky),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = question?.visualBanner.orEmpty(),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = if (subject.code == "informatika") FontFamily.Monospace else MaterialTheme.typography.headlineSmall.fontFamily
                ),
                color = TestCityColors.BlueDeep,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
    val optionLetters = listOf("A", "B", "C", "D")
    val options = question?.options ?: listOf("A varianti", "B varianti", "C varianti", "D varianti")

    options.forEachIndexed { idx, optionText ->
        val letter = optionLetters.getOrElse(idx) { "A" }
        val isPicked = state.selectedOption == letter
        Surface(
            onClick = { viewModel.selectQuizAnswer(letter) },
            shape = TestCityTheme.styles.rowShape,
            color = if (isPicked) Color(0xFFEAF3FF) else MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                if (isPicked) 2.dp else 1.dp,
                if (isPicked) TestCityColors.Blue else MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
                .testTag("quiz_option_$letter")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isPicked) TestCityColors.Blue else Color(0xFFEEF2F8))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = letter,
                        fontWeight = FontWeight.Bold,
                        color = if (isPicked) Color.White else TestCityColors.Ink
                    )
                }
                Text(
                    text = optionText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TestCitySecondaryButton(
            text = "☆ Saqlash",
            onClick = { viewModel.toggleBookmarkCurrentQuestion() },
            modifier = Modifier.weight(1f),
            testTag = "bookmark_question_button"
        )
        TestCitySecondaryButton(
            text = "Ⅱ Tanaffus",
            onClick = { viewModel.navigateToKind("pause") },
            modifier = Modifier.weight(1f)
        )
    }

    TestCityPrimaryButton(
        text = if (isDtm) "Javobni saqlash" else "Tekshirish",
        enabled = state.selectedOption.isNotEmpty(),
        onClick = { viewModel.submitCurrentAnswer(quizType) },
        testTag = "submit_answer_button"
    )
}

@Composable
private fun QuizResultScreenContent(
    state: TestCityUiState,
    viewModel: TestCityViewModel
) {
    val screen = state.currentScreen
    val correctCount = ((state.quizSize * state.lastScorePercent) / 100).coerceAtLeast(1)

    TestCityScreenHeader(
        title = screen.title,
        groupBadge = screen.group,
        onBack = { viewModel.navigateBack() }
    )

    // Score Ring
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .clip(CircleShape)
                .border(12.dp, TestCityColors.Blue, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${state.lastScorePercent}%",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Local-First Natija",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    Text(
        text = "Yaxshi qadam!",
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
    Text(
        text = "Kuchli tomonlaringizni saqlang, xatolar ustida ishlang.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 14.dp)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            shape = TestCityTheme.styles.cardShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "To‘g‘ri",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$correctCount / ${state.quizSize}",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }
        Card(
            shape = TestCityTheme.styles.cardShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Vaqt",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "12:34",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    TestCityActionRow(
        title = "Xatolarni ko‘rish",
        subtitle = "${(state.quizSize - correctCount).coerceAtLeast(1)} ta savol tahlili",
        iconSymbol = "↻",
        onClick = { viewModel.navigateToKind("mistakes") }
    )

    if (screen.kind in setOf("mixedresult", "dtmresult")) {
        val list = if (screen.kind == "dtmresult") state.dtmSubjects else state.mixedSubjects
        list.forEach { code ->
            val subjName = state.allSubjects.firstOrNull { it.code == code }?.name ?: code
            Card(
                shape = TestCityTheme.styles.cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = subjName, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    TestCityProgressBar(progressFraction = 0.8f)
                }
            }
        }
    }

    TestCityAdBannerPlaceholder()
    TestCityPrimaryButton(
        text = "Yana mashq qilish",
        onClick = { viewModel.navigateToKind("subjectpick") }
    )
    TestCitySecondaryButton(
        text = "Bosh sahifa",
        onClick = { viewModel.navigateToKind("home") }
    )
}
