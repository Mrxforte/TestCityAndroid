package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SubjectRowItem
import com.example.ui.components.TestCityActionRow
import com.example.ui.components.TestCityBrandText
import com.example.ui.components.TestCityChipGroup
import com.example.ui.components.TestCityOptionRow
import com.example.ui.components.TestCityPrimaryButton
import com.example.ui.components.TestCityProgressBar
import com.example.ui.components.TestCityScreenHeader
import com.example.ui.components.TestCitySecondaryButton
import com.example.ui.state.TestCityUiState
import com.example.ui.theme.TestCityColors
import com.example.ui.theme.TestCityTheme
import com.example.ui.viewmodel.TestCityViewModel

@Composable
fun RenderOnboardingAndHomeScreens(
    state: TestCityUiState,
    viewModel: TestCityViewModel
) {
    val screen = state.currentScreen
    val subject = state.currentSubject ?: state.allSubjects.first()

    when (screen.kind) {
        // 1. Splash
        "splash" -> {
            Surface(
                shape = TestCityTheme.styles.heroShape,
                color = TestCityColors.Navy,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .rotate(-8f)
                            .clip(RoundedCornerShape(25.dp))
                            .background(TestCityColors.Lime)
                            .padding(horizontal = 28.dp, vertical = 18.dp)
                    ) {
                        Text(
                            text = "T",
                            color = TestCityColors.Navy,
                            fontSize = 54.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "TestCity",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Har savol — yangi imkoniyat",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TestCityColors.NavyMutedText
                    )
                    Spacer(modifier = Modifier.height(28.dp))
                    TestCityPrimaryButton(
                        text = "Davom etish",
                        onClick = { viewModel.navigateToKind("welcome") }
                    )
                }
            }
        }

        // 2. Xush kelibsiz
        "welcome" -> {
            Surface(
                shape = TestCityTheme.styles.heroShape,
                color = TestCityColors.Navy,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WelcomeTile(letter = "A", bg = TestCityColors.Sky, fg = TestCityColors.BlueDeep, rotation = -8f)
                        WelcomeTile(letter = "B", bg = TestCityColors.Lime, fg = TestCityColors.Navy, rotation = 9f)
                        WelcomeTile(letter = "C", bg = TestCityColors.Sky, fg = TestCityColors.BlueDeep, rotation = -6f)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Bilimingizni\nkuchga aylantiring",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Fanlar, imtihonlar va bilim o‘yinlari bitta joyda (Local-First & Offline).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TestCityColors.NavyMutedText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    TestCityPrimaryButton(
                        text = "Boshlash",
                        onClick = { viewModel.navigateToKind("onboard") }
                    )
                    TestCitySecondaryButton(
                        text = "Hisobim bor",
                        onClick = { viewModel.navigateToKind("login") }
                    )
                    TestCitySecondaryButton(
                        text = "Mehmon bo‘lib kirish",
                        onClick = { viewModel.navigateToKind("home") }
                    )
                }
            }
        }

        // 3. Imkoniyatlar
        "onboard" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                WelcomeTile(letter = "∑", bg = TestCityColors.Sky, fg = TestCityColors.BlueDeep, rotation = -8f)
                Spacer(modifier = Modifier.size(16.dp))
                WelcomeTile(letter = "✦", bg = TestCityColors.Lime, fg = TestCityColors.Navy, rotation = 8f)
            }
            Text(
                text = "O‘zingizga mos usul",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            TestCityActionRow(
                title = "Mavzu bo‘yicha",
                subtitle = "Fan, sinf va mavzuni tanlang",
                onClick = { viewModel.navigateToKind("subjectpick") }
            )
            TestCityActionRow(
                title = "Imtihonga tayyorlaning",
                subtitle = "DTM va sertifikat mashqlari",
                onClick = { viewModel.navigateToKind("dtmdir") }
            )
            TestCityActionRow(
                title = "O‘ynab mustahkamlang",
                subtitle = "Krossvord va moslashtirish",
                onClick = { viewModel.navigateToKind("games") }
            )
            TestCityPrimaryButton(
                text = "Davom etish",
                onClick = { viewModel.navigateToKind("language") }
            )
        }

        // 4. Til tanlash
        "language" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            listOf("O‘zbekcha", "Русский", "English", "Қазақша", "Тоҷикӣ").forEach { lang ->
                TestCityOptionRow(
                    label = lang,
                    selected = state.language == lang,
                    onClick = { viewModel.selectLanguage(lang) }
                )
            }
            TestCityPrimaryButton(
                text = "Tanlash",
                onClick = { viewModel.navigateToKind("goal") }
            )
        }

        // 5. Maqsad tanlash
        "goal" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            listOf(
                "DTM tayyorgarligi",
                "Maktab fanlari",
                "Milliy sertifikat",
                "Attestatsiya",
                "IELTS / CEFR"
            ).forEach { goal ->
                TestCityOptionRow(
                    label = goal,
                    selected = state.userGoal == goal,
                    onClick = { viewModel.selectUserGoal(goal) }
                )
            }
            TestCityPrimaryButton(
                text = "Davom etish",
                onClick = { viewModel.navigateToKind("dailygoal") }
            )
        }

        // 6. Kunlik maqsad
        "dailygoal" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            Text(
                text = "Kuniga qancha mashq qilasiz?",
                style = MaterialTheme.typography.headlineSmall
            )
            TestCityChipGroup(
                items = listOf(10, 20, 30),
                selectedItem = state.dailyGoalMinutes,
                labelMapper = { "$it daqiqa" },
                onSelect = { viewModel.selectDailyMinutes(it) }
            )
            Text(
                text = "Maqsadni keyin sozlamalardan o‘zgartirishingiz mumkin. Tanlovingiz Room keshida saqlanadi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Davom etish",
                onClick = { viewModel.navigateToKind("login") }
            )
        }

        // 7..11. Auth Flow (login, register, reset, password)
        "login", "register", "reset", "password" -> {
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
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (screen.kind == "register") {
                        OutlinedTextField(
                            value = state.displayName,
                            onValueChange = { viewModel.updateProfileName(it) },
                            label = { Text("Ismingiz") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (screen.kind != "password") {
                        OutlinedTextField(
                            value = state.emailInput,
                            onValueChange = { viewModel.updateEmailInput(it) },
                            label = { Text("Email") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (screen.kind in setOf("login", "register", "password")) {
                        OutlinedTextField(
                            value = state.passwordInput,
                            onValueChange = { viewModel.updatePasswordInput(it) },
                            label = { Text("Parol (kamida 8 belgi)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Local-first profil qurilmada Room bazasida saqlanadi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val primaryLabel = when (screen.kind) {
                "reset" -> "Tiklash havolasini yuborish"
                "password" -> "Parolni yangilash"
                else -> "Davom etish"
            }
            val nextKind = when (screen.kind) {
                "reset" -> "password"
                "password" -> "login"
                else -> "consent"
            }
            TestCityPrimaryButton(
                text = primaryLabel,
                onClick = { viewModel.navigateToKind(nextKind) }
            )
            if (screen.kind == "login") {
                TestCitySecondaryButton(
                    text = "Google bilan kirish",
                    onClick = { viewModel.navigateToKind("google") }
                )
                TestCitySecondaryButton(
                    text = "Ro‘yxatdan o‘tish",
                    onClick = { viewModel.navigateToKind("register") }
                )
                TestCitySecondaryButton(
                    text = "Parolni unutdingizmi?",
                    onClick = { viewModel.navigateToKind("reset") }
                )
            }
        }

        // 9. Google orqali kirish
        "google" -> {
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
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(TestCityTheme.styles.iconContainerShape)
                            .background(TestCityColors.SkySoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "G",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TestCityColors.Blue
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Google hisobingiz bilan kiring",
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Android Credential Manager oqimi bilan tezkor sinxronlash.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Namuna hisob bilan davom etish",
                onClick = { viewModel.navigateToKind("consent") }
            )
            TestCitySecondaryButton(
                text = "Email bilan kirish",
                onClick = { viewModel.navigateToKind("login") }
            )
        }

        // 12. Reklama maxfiyligi
        "consent" -> {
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
                        text = "Reklama tanlovlaringiz",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Reklama va maxfiylik tanlovlari hududingiz hamda foydalanuvchi holatiga mos ko‘rsatiladi.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Android’da amaldagi Google UMP formasi ishlatiladi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            TestCityPrimaryButton(
                text = "Tanlovlarni ko‘rish",
                onClick = { viewModel.navigateToKind("privacy") }
            )
            TestCitySecondaryButton(
                text = "Davom etish",
                onClick = { viewModel.navigateToKind("home") }
            )
        }

        // 13. Bosh sahifa (Main Dashboard)
        "home" -> {
            HomeDashboardContent(state = state, viewModel = viewModel)
        }

        // 14 & 23. Barcha fanlar / Fanni tanlang
        "subjects", "subjectpick" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "${state.allSubjects.size} ta fan profili Room lokal bazasida mavjud",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            OutlinedTextField(
                value = state.subjectSearchQuery,
                onValueChange = { viewModel.updateSubjectSearchQuery(it) },
                placeholder = { Text("Fan nomini qidiring…") },
                singleLine = true,
                shape = TestCityTheme.styles.chipShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .testTag("subject_search_input")
            )
            val filtered = state.allSubjects.filter {
                state.subjectSearchQuery.isBlank() ||
                    it.name.contains(state.subjectSearchQuery, ignoreCase = true) ||
                    it.family.contains(state.subjectSearchQuery, ignoreCase = true)
            }
            filtered.forEach { subj ->
                SubjectRowItem(
                    subject = subj,
                    onClick = { viewModel.selectSubject(subj.code, nextKind = "subject") }
                )
            }
        }

        // 15. Qidiruv
        "search" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            OutlinedTextField(
                value = state.subjectSearchQuery,
                onValueChange = { viewModel.updateSubjectSearchQuery(it) },
                placeholder = { Text("Fan yoki mavzu") },
                singleLine = true,
                shape = TestCityTheme.styles.chipShape,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            TestCityPrimaryButton(
                text = "Qidirish",
                onClick = { viewModel.navigateToKind("searchresults") }
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Tez o‘tish",
                style = MaterialTheme.typography.headlineSmall
            )
            TestCityActionRow(
                title = "Mavzuli test",
                subtitle = "Fan va mavzu tanlash",
                onClick = { viewModel.navigateToKind("subjectpick") }
            )
            TestCityActionRow(
                title = "Xalqaro dasturlar",
                subtitle = "IELTS · TOEFL · SAT · CEFR",
                onClick = { viewModel.navigateToKind("international") }
            )
        }

        // 16. Qidiruv natijalari
        "searchresults" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "So‘rov: ${state.subjectSearchQuery.ifBlank { "Barcha fanlar" }}",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            state.allSubjects
                .filter {
                    state.subjectSearchQuery.isBlank() ||
                        it.name.contains(state.subjectSearchQuery, ignoreCase = true)
                }
                .forEach { subj ->
                    SubjectRowItem(
                        subject = subj,
                        onClick = { viewModel.selectSubject(subj.code, nextKind = "subject") }
                    )
                }
        }

        // 17. Bildirishnomalar
        "notifications" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            TestCityActionRow(
                title = "Bugungi maqsad",
                subtitle = "Yangi mashqni boshlashga tayyormisiz?",
                iconSymbol = "☀",
                onClick = { viewModel.navigateToKind("dailyplan") }
            )
            TestCityActionRow(
                title = "Test yakunlandi",
                subtitle = "So‘nggi natijangizni ko‘ring",
                iconSymbol = "✓",
                onClick = { viewModel.navigateToKind("history") }
            )
            TestCityActionRow(
                title = "Offline kesh yangilandi",
                subtitle = "${state.offlinePacks.size} ta paket qurilmada tayyor",
                iconSymbol = "↓",
                onClick = { viewModel.navigateToKind("downloads") }
            )
        }

        // 18. Kunlik reja
        "dailyplan" -> {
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
                        text = "Bugun ${state.dailyGoalMinutes} daqiqa",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    TestCityProgressBar(progressFraction = 0.4f)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "1 / 3 vazifa tugallangan",
                        style = MaterialTheme.typography.labelMedium,
                        color = TestCityColors.NavyMutedText
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityActionRow(
                title = "10 ta mavzuli savol",
                subtitle = "Tanlangan fan: ${subject.name}",
                onClick = { viewModel.navigateToKind("subjectpick") }
            )
            TestCityActionRow(
                title = "Bitta bilim o‘yini",
                subtitle = "Krossvordni yeching",
                onClick = { viewModel.navigateToKind("crosslevels") }
            )
            TestCityActionRow(
                title = "Xatolarni takrorlash",
                subtitle = "Avvalgi natijalaringizdan",
                onClick = { viewModel.navigateToKind("mistakes") }
            )
        }

        // 19. Davom ettirish
        "resume" -> {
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
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "8 / 30 savol · mavzuli mashq (${state.selectedGrade}-sinf)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    TestCityProgressBar(progressFraction = 0.27f)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Tanlangan javob va qolgan vaqt Room lokal keshidan tiklanadi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            TestCityPrimaryButton(
                text = "Davom etish",
                onClick = { viewModel.navigateToKind("quiz") }
            )
            TestCitySecondaryButton(
                text = "Yangi test tuzish",
                onClick = { viewModel.navigateToKind("subjectpick") }
            )
        }

        // 20. Saqlangan savollar (Room DB backed)
        "saved" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "Room bazasida ${state.savedQuestions.size} ta saqlangan savol",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            state.savedQuestions.forEach { sq ->
                TestCityActionRow(
                    title = sq.title,
                    subtitle = "${sq.subjectName} · ${sq.prompt}",
                    iconSymbol = "☆",
                    onClick = {
                        viewModel.selectSubject(sq.subjectCode, nextKind = "quiz")
                    }
                )
            }
            TestCitySecondaryButton(
                text = "Joriy fan savolini saqlash / o‘chirish",
                onClick = { viewModel.toggleBookmarkCurrentQuestion() }
            )
        }

        // 21. Yuklab olingan testlar (Room DB Offline Packs with TTL expiration)
        "downloads" -> {
            TestCityScreenHeader(
                title = screen.title,
                subtitle = "Offline rejim uchun Room bazasida saqlangan paketlar",
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            state.offlinePacks.forEach { pack ->
                TestCityActionRow(
                    title = "${pack.subjectName} · ${pack.grade}-sinf",
                    subtitle = "${pack.questionCount} ta savol · ${pack.sizeKb} KB · ${pack.bookName}",
                    iconSymbol = "↓",
                    onClick = {
                        viewModel.selectSubject(pack.subjectCode, nextKind = "preview")
                    }
                )
            }
            TestCityPrimaryButton(
                text = "${subject.name} (${state.selectedGrade}-sinf) paketini yuklash",
                onClick = { viewModel.downloadCurrentSubjectOfflinePack() },
                testTag = "download_offline_pack_button"
            )
            TestCitySecondaryButton(
                text = "Boshqa fan tanlash",
                onClick = { viewModel.navigateToKind("subjectpick") }
            )
            Text(
                text = "Room TTL siyosati muddati o‘tgan kesh paketlarini avtomatik tozalab, xotira sarfini optimal ushlaydi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // 22. Test markazi
        "testhub" -> {
            TestCityScreenHeader(
                title = screen.title,
                groupBadge = screen.group,
                onBack = { viewModel.navigateBack() }
            )
            TestCityActionRow(
                title = "Mavzuli test",
                subtitle = "Fan → sinf → darslik → mavzu",
                iconSymbol = "▤",
                onClick = { viewModel.navigateToKind("subjectpick") }
            )
            TestCityActionRow(
                title = "Aralash test",
                subtitle = "Bir nechta fan yoki mavzu",
                iconSymbol = "⤨",
                onClick = { viewModel.navigateToKind("mixedsource") }
            )
            TestCityActionRow(
                title = "DTM simulyatsiya",
                subtitle = "Yo‘nalish va fan bloklari",
                iconSymbol = "◎",
                onClick = { viewModel.navigateToKind("dtmdir") }
            )
            TestCityActionRow(
                title = "Milliy sertifikat",
                subtitle = "Fanga mos dastur",
                iconSymbol = "◇",
                onClick = { viewModel.navigateToKind("national") }
            )
            TestCityActionRow(
                title = "Attestatsiya",
                subtitle = "Dastur bo‘yicha mashq",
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
    }
}

@Composable
private fun HomeDashboardContent(
    state: TestCityUiState,
    viewModel: TestCityViewModel
) {
    val subject = state.currentSubject ?: state.allSubjects.first()
    val dimens = TestCityTheme.dimens

    // Header Row with Brand & Profile Avatar
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TestCityBrandText()
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { viewModel.navigateToKind("notifications") },
                shape = CircleShape,
                color = TestCityColors.SkySoft,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Box(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🔔", fontSize = 18.sp)
                }
            }
            Surface(
                onClick = { viewModel.navigateToKind("profile") },
                shape = CircleShape,
                color = TestCityColors.Sky,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_profile_avatar")
            ) {
                Box(
                    modifier = Modifier.size(dimens.avatarSmallSize),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.displayName.take(2).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = TestCityColors.Blue,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Hero Banner Card
    Surface(
        shape = TestCityTheme.styles.heroShape,
        color = TestCityColors.Navy,
        contentColor = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Salom, ${state.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TestCityColors.NavyMutedText
                )
                Text(
                    text = "♨ 5 kun · ${state.xpPoints} XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = TestCityColors.Lime,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Keyingi marrangiz\nqanday?",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(22.dp))

            // 3-step Journey Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                JourneyStepBadge(symbol = "✦", label = "Mashq", active = true)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .padding(horizontal = 8.dp)
                        .background(TestCityColors.NavyDivider)
                )
                JourneyStepBadge(symbol = "◎", label = "Sinov", active = false)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .padding(horizontal = 8.dp)
                        .background(TestCityColors.NavyDivider)
                )
                JourneyStepBadge(symbol = "↗", label = "Natija", active = false)
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Resume Row
    TestCityActionRow(
        title = "Davom etish",
        subtitle = "${subject.name} · 8 / 30 savol (${state.selectedGrade}-sinf)",
        iconSymbol = "↻",
        onClick = { viewModel.navigateToKind("resume") },
        testTag = "home_resume_row"
    )

    // DTM Simulation Highlight Card
    Surface(
        onClick = { viewModel.navigateToKind("dtmdir") },
        shape = TestCityTheme.styles.rowShape,
        color = TestCityColors.Lime,
        contentColor = TestCityColors.Navy,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("home_dtm_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "YO‘NALISH BO‘YICHA",
                    style = MaterialTheme.typography.labelSmall,
                    color = TestCityColors.LimeText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "DTM simulyatsiya",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TestCityColors.Navy
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Fan bloklarini tanlang (${state.dtmSubjects.joinToString(" · ")})",
                    style = MaterialTheme.typography.bodySmall,
                    color = TestCityColors.LimeText
                )
            }
            Text(
                text = "↗",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TestCityColors.Navy
            )
        }
    }

    // 2-Column Grid: Mavzuli test & Aralash test
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = { viewModel.navigateToKind("subjectpick") },
            shape = TestCityTheme.styles.cardShape,
            color = TestCityColors.Sky,
            modifier = Modifier
                .weight(1f)
                .testTag("home_topic_test_card")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(TestCityTheme.styles.iconContainerShape)
                        .background(Color.White.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "▤", fontSize = 20.sp, color = TestCityColors.Blue)
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Mavzuli test",
                    style = MaterialTheme.typography.titleMedium,
                    color = TestCityColors.Ink
                )
                Text(
                    text = "Fan → mavzu",
                    style = MaterialTheme.typography.bodySmall,
                    color = TestCityColors.Muted
                )
            }
        }

        Surface(
            onClick = { viewModel.navigateToKind("mixedsource") },
            shape = TestCityTheme.styles.cardShape,
            color = TestCityColors.WarmPeach,
            modifier = Modifier
                .weight(1f)
                .testTag("home_mixed_test_card")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(TestCityTheme.styles.iconContainerShape)
                        .background(Color.White.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "⤨", fontSize = 20.sp, color = TestCityColors.Blue)
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Aralash test",
                    style = MaterialTheme.typography.titleMedium,
                    color = TestCityColors.Ink
                )
                Text(
                    text = "O‘zingiz tuzing",
                    style = MaterialTheme.typography.bodySmall,
                    color = TestCityColors.Muted
                )
            }
        }
    }

    TestCityActionRow(
        title = "Sertifikatlar",
        subtitle = "Milliy · Attestatsiya · Xalqaro (IELTS / SAT)",
        iconSymbol = "◇",
        onClick = { viewModel.navigateToKind("certificates") }
    )

    Spacer(modifier = Modifier.height(12.dp))
    Text(
        text = "O‘ynab o‘rganing · Pixel-Perfect O‘yinlar",
        style = MaterialTheme.typography.headlineSmall
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = { viewModel.navigateToKind("crossword") },
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFFF4B1F),
            contentColor = Color.White,
            modifier = Modifier
                .weight(1f)
                .testTag("home_game_crossword_2026")
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "2026",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFD8FF38)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "CROSS\nWORD",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 17.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Alpine 3D",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Surface(
            onClick = { viewModel.navigateToKind("word") },
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF43A022),
            contentColor = Color.White,
            modifier = Modifier
                .weight(1f)
                .testTag("home_game_word_connect")
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "LEVEL 9",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFFFE066)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "BEST\nSET",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 17.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Word Wheel",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
        }

        Surface(
            onClick = { viewModel.navigateToKind("speed") },
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF0A85EA),
            contentColor = Color.White,
            modifier = Modifier
                .weight(1f)
                .testTag("home_game_bubble_sky")
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "RANK 43101",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFD8FF38)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "BUBBLE\nREAL",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 17.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Level 1 Sky",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.88f)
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
            text = "O‘yinlar maydoni",
            onClick = { viewModel.navigateToKind("games") },
            modifier = Modifier.weight(1f)
        )
        TestCitySecondaryButton(
            text = "Mosini top",
            onClick = { viewModel.navigateToKind("matching") },
            modifier = Modifier.weight(1f)
        )
    }

    TestCityActionRow(
        title = "Kunlik reja",
        subtitle = "Bugungi 3 ta vazifa",
        iconSymbol = "☀",
        onClick = { viewModel.navigateToKind("dailyplan") }
    )
    TestCityActionRow(
        title = "Offline paketlar va kesh",
        subtitle = "${state.offlinePacks.size} ta yuklangan paket · ${state.savedQuestions.size} ta saqlangan savol",
        iconSymbol = "↓",
        onClick = { viewModel.navigateToKind("downloads") }
    )
}

@Composable
private fun WelcomeTile(
    letter: String,
    bg: Color,
    fg: Color,
    rotation: Float
) {
    Box(
        modifier = Modifier
            .rotate(rotation)
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            color = fg,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun JourneyStepBadge(
    symbol: String,
    label: String,
    active: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(if (active) TestCityColors.Lime else Color(0xFF283C58)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = symbol,
                color = if (active) TestCityColors.Navy else Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TestCityColors.NavyMutedText
        )
    }
}
