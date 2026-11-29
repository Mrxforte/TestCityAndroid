package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.R
import kotlinx.coroutines.delay
import java.util.Locale

private val ClassroomPurple = Color(0xFF7526D5)
private val ClassroomLilac = Color(0xFFF4EAFE)

/**
 * Qalamjon classroom illustration with independent Compose board text.
 * The static artwork is retained; animated semantic cues are overlaid.
 * Independent skeletal character animation and live AI are not yet implemented.
 */
@Composable
fun QalamjonPixelClassroom(onBack: () -> Unit, onNavigate: (String) -> Unit = {}) {
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(true) }
    var input by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }
    var ready by remember { mutableStateOf(false) }
    var engine by remember { mutableStateOf<TextToSpeech?>(null) }
    val beat = QalamjonDemo.beats[step]
    val motionPreset = remember(beat.speech, beat.motion) { Qalamjon700.forSpeech(beat.speech, beat.motion) }
    DisposableEffect(context) {
        val tts = TextToSpeech(context.applicationContext) { ready = it == TextToSpeech.SUCCESS }
        engine = tts
        onDispose { tts.stop(); tts.shutdown(); engine = null }
    }
    LaunchedEffect(step, playing, ready) {
        if (!playing) return@LaunchedEffect
        if (ready) {
            engine?.let { tts ->
                if (tts.setLanguage(Locale.forLanguageTag("uz-UZ")) >= TextToSpeech.LANG_AVAILABLE) {
                    tts.speak(beat.speech, TextToSpeech.QUEUE_FLUSH, null, "classroom-$step")
                }
            }
        }
        delay(beat.durationMs)
        if (step < QalamjonDemo.beats.lastIndex) step++ else playing = false
    }
    Scaffold(
        containerColor = ClassroomLilac,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFFF8F2FF)) {
                data class Item(val title: String, val route: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
                listOf(
                    Item("Bosh", "home", Icons.Default.Home),
                    Item("AI Ustoz", "teacher", Icons.Default.AutoAwesome),
                    Item("Testlar", "testhub", Icons.Default.Article),
                    Item("Reyting", "leaderboard", Icons.Default.EmojiEvents),
                    Item("Profil", "profile", Icons.Default.Person)
                ).forEach { tab ->
                    NavigationBarItem(
                        selected = tab.route == "teacher",
                        onClick = { if (tab.route != "teacher") onNavigate(tab.route) },
                        icon = { Icon(tab.icon, tab.title) },
                        label = { Text(tab.title, fontSize = 10.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ClassroomPurple, selectedTextColor = ClassroomPurple,
                            indicatorColor = Color(0xFFE7D4FF)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Orqaga")
                }
                Text("AI Ustoz", Modifier.weight(1f), fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                Button(
                    onClick = { playing = !playing; if (!playing) engine?.stop() },
                    colors = ButtonDefaults.buttonColors(containerColor = ClassroomPurple),
                    contentPadding = PaddingValues(horizontal = 13.dp)
                ) {
                    Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, null, Modifier.size(17.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(if (playing) "Pauza" else "Davom", fontSize = 12.sp)
                }
            }
            Surface(
                Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 7.dp),
                color = Color.White.copy(alpha = .9f),
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 3.dp
            ) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.GraphicEq, null, tint = ClassroomPurple)
                    Spacer(Modifier.width(10.dp))
                    Text(beat.speech, fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(6.dp))
            BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1223f / 580f)) {
                Image(
                    painter = painterResource(R.drawable.qalamjon_classroom),
                    contentDescription = "Qalamjon va doskali sinfxona",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds
                )
                QalamjonMotionOverlay(
                    preset = motionPreset,
                    playing = playing,
                    modifier = Modifier.fillMaxSize()
                )
                if (beat.board.isNotEmpty()) {
                    Column(
                        Modifier.offset(x = maxWidth * .49f, y = maxHeight * .22f)
                            .width(maxWidth * .40f).height(maxHeight * .60f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        beat.board.forEach { line ->
                            Text(line, color = Color.White, fontSize = 15.sp,
                                lineHeight = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { engine?.stop(); playing = false; step = (step - 1).coerceAtLeast(0) }) {
                    Icon(Icons.Default.SkipPrevious, "Oldingi", tint = ClassroomPurple)
                }
                Text("${step + 1} / ${QalamjonDemo.beats.size}", fontWeight = FontWeight.Bold)
                IconButton(onClick = {
                    engine?.stop(); playing = false; step = (step + 1).coerceAtMost(QalamjonDemo.beats.lastIndex)
                }) { Icon(Icons.Default.SkipNext, "Keyingi", tint = ClassroomPurple) }
                IconButton(onClick = { engine?.stop(); step = 0; playing = true }) {
                    Icon(Icons.Default.Replay, "Qayta boshlash", tint = ClassroomPurple)
                }
            }
            Spacer(Modifier.weight(1f))
            if (feedback.isNotBlank()) {
                Text(feedback, Modifier.padding(horizontal = 18.dp), fontSize = 12.sp)
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { feedback = "Mikrofon va jonli AI keyingi bosqichda ulanadi." },
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(ClassroomPurple)
                ) { Icon(Icons.Default.Mic, "Mikrofon", tint = Color.White) }
                Spacer(Modifier.width(6.dp))
                OutlinedTextField(
                    value = input, onValueChange = { input = it },
                    placeholder = { Text("Savolingizni yozing...", fontSize = 13.sp) },
                    singleLine = true, shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = ClassroomPurple,
                        unfocusedBorderColor = Color.Transparent
                    )
                )
                Spacer(Modifier.width(6.dp))
                IconButton(
                    enabled = input.isNotBlank(),
                    onClick = {
                        feedback = if (input.trim() == "5" || input.trim().lowercase().contains("x = 5"))
                            "To‘g‘ri! x = 5." else "Jonli AI backend hali ulanmagan."
                        input = ""
                    },
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(ClassroomPurple)
                ) { Icon(Icons.Default.Send, "Yuborish", tint = Color.White) }
            }
        }
    }
}
