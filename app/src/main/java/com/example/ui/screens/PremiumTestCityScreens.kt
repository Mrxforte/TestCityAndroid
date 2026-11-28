package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.games.LottieAmbientSparklesLayer
import com.example.domain.model.SubjectProfile
import com.example.ui.state.TestCityUiState
import com.example.ui.viewmodel.TestCityViewModel

private val Purple = Color(0xFF6C3CEB)
private val DeepPurple = Color(0xFF292167)
private val Ink = Color(0xFF17133E)
private val SoftPurple = Color(0xFFF4F0FF)

private data class Art(val symbol: String, val first: Color, val second: Color)
private fun art(code: String): Art {
    val icon = when (code) {
        "matematika" -> "🧮"; "fizika" -> "⚛️"; "kimyo" -> "⚗️"; "biologiya" -> "🧬"
        "geografiya" -> "🌍"; "ingliz-tili" -> "📚"; "rus-tili" -> "🇷🇺"
        "ona-tili" -> "📖"; "ozbek-tili" -> "🇺🇿"; "adabiyot" -> "🪶"
        "informatika" -> "💻"; "astronomiya" -> "🪐"; "tabiatshunoslik" -> "🌿"
        "tabiiy-fanlar" -> "🔬"; "fransuz-tili" -> "🇫🇷"; "nemis-tili" -> "🇩🇪"
        "huquq" -> "⚖️"; "iqtisod" -> "📊"; "chizmachilik" -> "📐"
        "musiqa" -> "🎵"; "tasviriy-sanat" -> "🎨"; "texnologiya" -> "⚙️"
        "jismoniy-tarbiya" -> "⚽"; "tarbiya" -> "🤝"; "odobnoma" -> "🫶"
        "manaviyat-asoslari" -> "🪷"; "milliy-istiqlol-goyasi" -> "🏵️"
        "vatan-tuygusi" -> "🇺🇿"; "dunyo-dinlari-tarixi" -> "🕌"
        "chaqiruv-tayyorgarligi" -> "🛡️"; "tarix" -> "🏛️"
        else -> "🎓"
    }
    val palette = when(code.hashCode().ushr(1) % 6) {
        0 -> Color(0xFFB9DEFF) to Color(0xFFDBD6FF)
        1 -> Color(0xFFFFC5E2) to Color(0xFFFFE5F2)
        2 -> Color(0xFFB9F2DF) to Color(0xFFE1FAF4)
        3 -> Color(0xFFFFD9B1) to Color(0xFFFFF0D9)
        4 -> Color(0xFFD0C3FF) to Color(0xFFF1D9FF)
        else -> Color(0xFFBFEAFF) to Color(0xFFE6F4FF)
    }
    return Art(icon, palette.first, palette.second)
}

@Composable
private fun AnimatedSubjectCard(subject: SubjectProfile, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val spec = remember(subject.code) { art(subject.code) }
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) .96f else 1f, animationSpec = spring(), label = "card_scale")
    Surface(
        onClick = { pressed = !pressed; onClick() },
        modifier = modifier.scale(scale).testTag("premium_subject_${subject.code}"),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(spec.first, spec.second)))
                .heightIn(min = 122.dp)
                .padding(13.dp)
        ) {
            Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                Text(spec.symbol, fontSize = 37.sp)
                Spacer(Modifier.height(10.dp))
                Text(subject.name, fontWeight = FontWeight.Bold, color = Ink, maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, lineHeight = 17.sp)
                Text("${subject.books.size} darslik", color = Color(0xFF555078), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun SubjectGrid(subjects: List<SubjectProfile>, onSelect: (SubjectProfile) -> Unit, limit: Int = Int.MAX_VALUE) {
    subjects.take(limit).chunked(2).forEach { pair ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            pair.forEach { subject ->
                AnimatedSubjectCard(subject, { onSelect(subject) }, Modifier.weight(1f))
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun PremiumHero(title: String, subtitle: String, symbol: String) {
    val transition = rememberInfiniteTransition(label = "hero")
    val pulse by transition.animateFloat(
        initialValue = 0.94f, targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hero_pulse"
    )
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(DeepPurple, Purple, Color(0xFFB05EF3))))
            .padding(22.dp)
    ) {
        LottieAmbientSparklesLayer(alpha = 0.23f, modifier = Modifier.matchParentSize())
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 27.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.height(9.dp))
                Text(subtitle, fontSize = 13.sp, color = Color.White.copy(alpha = .9f), lineHeight = 19.sp)
            }
            Text(symbol, fontSize = 64.sp, modifier = Modifier.scale(pulse))
        }
    }
}

@Composable
private fun Shortcut(title: String, symbol: String, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier, color = color, shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(vertical = 16.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(symbol, fontSize = 27.sp)
            Spacer(Modifier.height(5.dp))
            Text(title, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
fun PremiumHomeScreen(state: TestCityUiState, viewModel: TestCityViewModel) {
    PremiumHero("Salom! 👋", "Bilimingizni sinab ko‘ring, rivojlaning va yangi marralarni zabt eting.", "🎓")
    Spacer(Modifier.height(15.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Shortcut("Testlar", "📝", SoftPurple, { viewModel.navigateToKind("testhub") }, Modifier.weight(1f))
        Shortcut("O‘yinlar", "🎮", Color(0xFFFFE7F8), { viewModel.navigateToKind("games") }, Modifier.weight(1f))
        Shortcut("Sertifikat", "🏅", Color(0xFFFFF0DD), { viewModel.navigateToKind("certificates") }, Modifier.weight(1f))
        Shortcut("Natijalar", "📊", Color(0xFFDBF5F1), { viewModel.navigateToKind("stats") }, Modifier.weight(1f))
    }
    Spacer(Modifier.height(20.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("🔥 Fanlar bo‘yicha testlar", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
        TextButton(onClick = { viewModel.navigateToKind("subjectpick") }) { Text("Hammasi", color = Purple) }
    }
    SubjectGrid(state.allSubjects, { viewModel.selectSubject(it.code, nextKind = "subject") }, 6)
    Spacer(Modifier.height(8.dp))
    Surface(onClick = { viewModel.navigateToKind("dtmdir") }, color = Purple, shape = RoundedCornerShape(23.dp)) {
        Row(Modifier.fillMaxWidth().padding(19.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Imtihonga tayyormisiz?", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 19.sp)
                Text("DTM simulyatsiyasini boshlang", color = Color.White.copy(alpha = .85f), fontSize = 13.sp)
            }
            Text("🏆", fontSize = 45.sp)
        }
    }
}

@Composable
fun PremiumTestHubScreen(state: TestCityUiState, viewModel: TestCityViewModel) {
    var category by remember { mutableStateOf("Barchasi") }
    PremiumHero("Testlar", "Fanlar, sertifikatlar va aralash testlar — bir joyda.", "📋")
    Spacer(Modifier.height(13.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        listOf("Barchasi", "Fanlar", "Sertifikat").forEach { item ->
            val chosen = category == item
            Surface(onClick = { category = item }, color = if(chosen) Purple else SoftPurple, shape = RoundedCornerShape(25.dp)) {
                Text(item, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    color = if(chosen) Color.White else Ink, fontWeight = FontWeight.Medium, fontSize = 12.sp)
            }
        }
    }
    Spacer(Modifier.height(17.dp))
    if(category != "Sertifikat") {
        Text("Barcha fanlar", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(10.dp))
        SubjectGrid(state.allSubjects, { viewModel.selectSubject(it.code, nextKind = "subject") })
    }
    if(category != "Fanlar") {
        Text("Imtihon va sertifikatlar", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(9.dp))
        listOf(
            Triple("🎯  Aralash test", "mixedsource", Color(0xFFFFD9EB)),
            Triple("🎓  DTM simulyatsiya", "dtmdir", Color(0xFFFFEACC)),
            Triple("🏅  Milliy sertifikat", "national", Color(0xFFD5F5EC)),
            Triple("📜  Attestatsiya", "attestation", Color(0xFFE7DDFF)),
            Triple("🌍  IELTS / TOEFL / SAT / CEFR", "international", Color(0xFFD8EDFF))
        ).forEach { (title, kind, color) ->
            Surface(onClick = { viewModel.navigateToKind(kind) }, color = color, shape = RoundedCornerShape(19.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp)) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Ink)
                    Text("›", fontSize = 25.sp, color = Purple)
                }
            }
        }
    }
}

@Composable
fun PremiumSubjectPicker(state: TestCityUiState, viewModel: TestCityViewModel) {
    Text("Barcha fanlar", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
    Spacer(Modifier.height(5.dp))
    Text("${state.allSubjects.size} ta fan · sinf, darslik va mavzu bo‘yicha", color = Color(0xFF66617F))
    Spacer(Modifier.height(14.dp))
    var query by remember { mutableStateOf("") }
    OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Fanlarni qidiring...") }, singleLine = true,
        shape = RoundedCornerShape(18.dp))
    Spacer(Modifier.height(14.dp))
    SubjectGrid(state.allSubjects.filter { it.name.contains(query, ignoreCase = true) },
        { viewModel.selectSubject(it.code, nextKind = "subject") })
}
