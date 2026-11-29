package com.example.ui.screens

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.os.Handler
import android.os.Looper
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale

// Offline-first lesson; no API key, endpoint or network is required.
internal data class QalamjonBeat(
    val speech: String,
    val motion: QalamjonMotion,
    val board: List<String>,
    val durationMs: Long
)
internal enum class QalamjonMotion {
    WAVE, TALK, THINK, POINT, JUMP, WRITE, NOD, CELEBRATE, LISTEN
}

internal object QalamjonDemo {
    val beats = listOf(
        QalamjonBeat("Salom! Men Qalamjon. Bugun tenglamani birga yechamiz!", QalamjonMotion.WAVE, emptyList(), 3600),
        QalamjonBeat("Tenglama — noma'lum sonni topishga yordam beradi.", QalamjonMotion.TALK, listOf("Bugungi mavzu", "Chiziqli tenglama"), 3800),
        QalamjonBeat("Bir oz o'ylab ko'raylik. Noma'lum x ni yolg'iz qoldirishimiz kerak.", QalamjonMotion.THINK, listOf("2x + 6 = 14", "Nima qilish kerak?"), 3800),
        QalamjonBeat("Avval tenglamani doskaga yozamiz.", QalamjonMotion.JUMP, listOf("2x + 6 = 14"), 2600),
        QalamjonBeat("Ikki tomondan ham oltini ayiramiz.", QalamjonMotion.WRITE, listOf("2x + 6 = 14", "2x = 14 - 6"), 4100),
        QalamjonBeat("O'n to'rtdan oltini ayirsak, sakkiz qoladi.", QalamjonMotion.POINT, listOf("2x + 6 = 14", "2x = 8"), 3800),
        QalamjonBeat("Endi ikkala tomonni ikkiga bo'lamiz.", QalamjonMotion.WRITE, listOf("2x + 6 = 14", "2x = 8", "x = 8 : 2"), 4100),
        QalamjonBeat("Demak, x to'rtga teng!", QalamjonMotion.CELEBRATE, listOf("2x + 6 = 14", "2x = 8", "x = 4  ✓"), 3800),
        QalamjonBeat("Tekshiramiz: ikki karra to'rt, ustiga olti — o'n to'rt!", QalamjonMotion.NOD, listOf("2 × 4 + 6 = 14", "14 = 14  ✓"), 4600),
        QalamjonBeat("Ajoyib! Endi siz urinib ko'ring: uch x qo'shuv uch, o'n sakkizga teng.", QalamjonMotion.POINT, listOf("Sizning navbatingiz!", "3x + 3 = 18", "x = ?"), 4700),
        QalamjonBeat("Savolingizni yozing yoki darsni yana bir bor ko'ring.", QalamjonMotion.LISTEN, listOf("3x + 3 = 18", "x = ?"), 3000)
    )
}

private val Purple = Color(0xFF7131DF)
private val LightLilac = Color(0xFFF6F0FF)
private val Ink = Color(0xFF261648)
private val BoardGreen = Color(0xFF1B5552)

@Composable
fun QalamjonDemoLesson(onBack: () -> Unit, onNavigate: (String) -> Unit = {}) {
    val context = LocalContext.current
    var index by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(true) }
    var soundEnabled by remember { mutableStateOf(true) }
    var voiceReady by remember { mutableStateOf(false) }
    var voiceStatus by remember { mutableStateOf("") }
    var input by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var written by remember { mutableIntStateOf(0) }
    var completedSpeech by remember { mutableStateOf<String?>(null) }
    var isSpeaking by remember { mutableStateOf(false) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    val beat = QalamjonDemo.beats[index]

    DisposableEffect(context) {
        val engine = TextToSpeech(context.applicationContext) { status ->
            voiceReady = status == TextToSpeech.SUCCESS
            if (status != TextToSpeech.SUCCESS) voiceStatus = "Qurilmada ovoz xizmati mavjud emas."
        }
        tts = engine
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            private val main = Handler(Looper.getMainLooper())
            override fun onStart(utteranceId: String?) {
                main.post { isSpeaking = true }
            }
            override fun onDone(utteranceId: String?) {
                main.post { completedSpeech = utteranceId; isSpeaking = false }
            }
            override fun onError(utteranceId: String?) {
                main.post { completedSpeech = utteranceId }
            }
        })
        onDispose { engine.stop(); engine.shutdown(); tts = null }
    }

    // Autoplay begins immediately on screen entry. A missing Uzbek voice does not block animation.
    LaunchedEffect(index, running, voiceReady, soundEnabled) {
        if (!running) { isSpeaking = false; return@LaunchedEffect }
        val utteranceId = "qalamjon-$index"
        var speechStarted = false
        if (soundEnabled && voiceReady) {
            val voice = tts
            if (voice != null) {
                val localeResult = voice.setLanguage(Locale.forLanguageTag("uz-UZ"))
                if (localeResult >= TextToSpeech.LANG_AVAILABLE) {
                    completedSpeech = null
                    speechStarted = voice.speak(beat.speech, TextToSpeech.QUEUE_FLUSH, null, utteranceId) ==
                        TextToSpeech.SUCCESS
                    voiceStatus = ""
                } else { isSpeaking = false; voiceStatus = "O'zbekcha TTS o'rnatilmagan: dars matn bilan davom etadi." }
            }
        }
        if (speechStarted) {
            // Follow actual TTS completion, bounded so a broken speech engine cannot stall the demo.
            val maxWait = (beat.speech.length * 145L).coerceIn(beat.durationMs, 17000L)
            var elapsed = 0L
            while (completedSpeech != utteranceId && elapsed < maxWait) {
                delay(100)
                elapsed += 100L
            }
            delay(450)
        } else { isSpeaking = false; delay(beat.durationMs) }
        if (index < QalamjonDemo.beats.lastIndex) index++ else running = false
    }
    LaunchedEffect(index) {
        written = 0
        val symbols = beat.board.sumOf { it.length }
        // Board text reveals while Qalamjon points or writes; calculations stay deterministic.
        val writingTime = if (beat.motion == QalamjonMotion.WRITE || beat.motion == QalamjonMotion.JUMP) 1700L else 650L
        for (count in 1..symbols) {
            delay((writingTime / symbols.coerceAtLeast(1)).coerceAtLeast(20))
            written = count
        }
    }

    Scaffold(
        containerColor = LightLilac,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFFF6EEFF)) {
                data class Tab(val label: String, val kind: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
                val tabs = listOf(
                    Tab("Bosh", "home", Icons.Default.Home),
                    Tab("AI Ustoz", "teacher", Icons.Default.AutoAwesome),
                    Tab("Testlar", "testhub", Icons.Default.Article),
                    Tab("Reyting", "leaderboard", Icons.Default.EmojiEvents),
                    Tab("Profil", "profile", Icons.Default.Person)
                )
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = tab.kind == "teacher",
                        onClick = { if (tab.kind != "teacher") onNavigate(tab.kind) },
                        icon = { Icon(tab.icon, tab.label) },
                        label = { Text(tab.label, maxLines = 1, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Purple, selectedTextColor = Purple,
                            indicatorColor = Color(0xFFE5D0FF))
                    )
                }
            }
        }
    ) { innerPadding ->
    Column(Modifier.fillMaxWidth().padding(innerPadding).background(LightLilac)
        .verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Orqaga", tint = Ink) }
            Column(Modifier.weight(1f)) {
                Text("AI Ustoz", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("Qalamjon · Matematikadan namuna", color = Purple, fontSize = 12.sp)
            }
            FilledTonalButton(onClick = { running = !running; if (!running) tts?.stop() },
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = Purple, contentColor = Color.White)) {
                Icon(if (running) Icons.Default.Pause else Icons.Default.PlayArrow, null, Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (running) "Pauza" else "Davom")
            }
        }
        // The first screen is intentionally the classroom, not a backend URL configuration form.
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.VolumeUp, null, tint = Purple)
            Spacer(Modifier.width(8.dp))
            Text(beat.speech, modifier = Modifier.weight(1f),
                color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            IconButton(onClick = { soundEnabled = !soundEnabled; if (!soundEnabled) tts?.stop() }) {
                Icon(if (soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    if (soundEnabled) "Ovozni o'chirish" else "Ovozni yoqish", tint = Purple)
            }
        }
        Surface(Modifier.fillMaxWidth().padding(12.dp).shadow(9.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp), color = Color(0xFFAD76ED)) {
            Column {
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("✦  Qalamjon sinfxonasi", color = Color.White,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("${index + 1}/${QalamjonDemo.beats.size}", color = Color.White)
                }
                Row(Modifier.fillMaxWidth().padding(10.dp).height(280.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    PencilMascot(
                        motion = if (submitted) {
                            if (input.trim() == "5") QalamjonMotion.CELEBRATE else QalamjonMotion.THINK
                        } else beat.motion,
                        modifier = Modifier.weight(0.39f).fillMaxHeight(),
                        talking = running && !submitted && (isSpeaking || !soundEnabled || voiceStatus.isNotBlank())
                    )
                    Box(Modifier.weight(0.61f).fillMaxHeight().padding(vertical = 14.dp)) {
                        Box(Modifier.fillMaxSize()
                            .shadow(6.dp, RoundedCornerShape(13.dp))
                            .border(7.dp, Color(0xFFBC7842), RoundedCornerShape(13.dp))
                            .background(BoardGreen, RoundedCornerShape(13.dp))
                            .padding(14.dp),
                            contentAlignment = Alignment.CenterStart) {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                var left = written
                                beat.board.forEach { line ->
                                    val visible = line.take(left.coerceAtLeast(0))
                                    left -= line.length
                                    Text(visible.ifBlank { " " },
                                        color = if (line.contains("✓")) Color(0xFFF7D95D) else Color.White,
                                        fontSize = if (line.length > 18) 17.sp else 23.sp,
                                        fontWeight = FontWeight.Bold, lineHeight = 29.sp)
                                }
                            }
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { (index + 1f) / QalamjonDemo.beats.size },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    color = Color(0xFFFFDB6B), trackColor = Color(0xFFDDC3FF))
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { tts?.stop(); running = false; index = (index - 1).coerceAtLeast(0) },
                enabled = index > 0, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.SkipPrevious, null, Modifier.size(18.dp)); Text("Oldingi")
            }
            Button(onClick = {
                tts?.stop()
                index = (index + 1).coerceAtMost(QalamjonDemo.beats.lastIndex)
                running = true
            }, modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                Text("Keyingi"); Icon(Icons.Default.SkipNext, null, Modifier.size(18.dp))
            }
            IconButton(onClick = { tts?.stop(); index = 0; running = true; submitted = false }) {
                Icon(Icons.Default.Refresh, "Darsni qayta boshlash", tint = Purple)
            }
        }
        if (voiceStatus.isNotBlank()) {
            Text(voiceStatus, color = Color(0xFF794C14), fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 18.dp))
        }
        Card(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("O'zingiz sinab ko'ring", color = Ink, fontWeight = FontWeight.Bold)
                Text("3x + 3 = 18   →   x = ?", color = Purple,
                    fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = input, onValueChange = { input = it.take(8); submitted = false },
                        label = { Text("x qiymati") }, singleLine = true,
                        modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { submitted = true; running = false; tts?.stop() },
                        enabled = input.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                        Icon(Icons.Default.Check, "Tekshirish")
                    }
                }
                if (submitted) Text(
                    if (input.trim() == "5") "To'g'ri! 3×5 + 3 = 18. Qalamjon xursand! 🎉"
                    else "Yana urinib ko'ring: 18 − 3 = 15, so'ng 15 : 3 = 5.",
                    color = if (input.trim() == "5") Color(0xFF197B4B) else Color(0xFF9F5424),
                    fontWeight = FontWeight.Medium)
            }
        }
        Text("DEMO · Internet va backend talab qilinmaydi. Jonli AI suhbat keyin ulanadi.",
            color = Color(0xFF675780), fontSize = 11.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
    }
    }
}

/** Fully drawable 2D mascot. Pink eraser, yellow pencil body, two gloves, no legs. */
@Composable
private fun PencilMascot(motion: QalamjonMotion, modifier: Modifier = Modifier, talking: Boolean = false) {
    val pulse = rememberInfiniteTransition(label = "qalamjon-motion")
    val bob by pulse.animateFloat(0f, 7f,
        infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "floating")
    val swing by pulse.animateFloat(-9f, 11f,
        infiniteRepeatable(tween(450, easing = LinearEasing), RepeatMode.Reverse), label = "arms")
    val mouthPulse by pulse.animateFloat(0.35f, 1f,
        infiniteRepeatable(tween(220, easing = LinearEasing), RepeatMode.Reverse), label = "speech-mouth")
    val blink by pulse.animateFloat(1f, 0.23f,
        infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse), label = "blink")
    val leap by animateFloatAsState(
        targetValue = if (motion == QalamjonMotion.JUMP) -42f else if (motion == QalamjonMotion.WRITE) -12f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow), label = "jump")
    val rotate by animateFloatAsState(
        targetValue = when (motion) {
            QalamjonMotion.POINT, QalamjonMotion.WRITE -> 15f
            QalamjonMotion.THINK -> -12f
            QalamjonMotion.JUMP -> -22f
            else -> 0f
        }, animationSpec = tween(500), label = "pose")
    val waving = motion == QalamjonMotion.WAVE
    val celebrating = motion == QalamjonMotion.CELEBRATE
    val writing = motion == QalamjonMotion.WRITE
    val pointing = motion == QalamjonMotion.POINT || writing
    val listening = motion == QalamjonMotion.LISTEN
    val thinking = motion == QalamjonMotion.THINK
    Canvas(modifier.graphicsLayer { rotationZ = rotate; translationY = bob + leap }
        .semantics { contentDescription = "Qalamjon animatsiyali qalam ustoz: $motion" }) {
        val sx = size.width / 140f
        val sy = size.height / 260f
        fun xy(x: Float, y: Float) = Offset(x*sx, y*sy)
        fun line(startX:Float,startY:Float,endX:Float,endY:Float,color:Color,width:Float) =
            drawLine(color,xy(startX,startY),xy(endX,endY),width*sx)
        // Floating body and sharpened graphite tip.
        val body = Path().apply {
            moveTo(33*sx,62*sy); lineTo(111*sx,62*sy); lineTo(111*sx,177*sy)
            lineTo(72*sx,246*sy); lineTo(33*sx,177*sy); close()
        }
        drawPath(body, Color(0xFFFFC928))
        val shade = Path().apply {
            moveTo(90*sx,62*sy); lineTo(111*sx,62*sy); lineTo(111*sx,177*sy)
            lineTo(72*sx,246*sy); lineTo(83*sx,189*sy); close()
        }
        drawPath(shade, Color(0xFFE7A021))
        val tip = Path().apply {
            moveTo(33*sx,177*sy); lineTo(111*sx,177*sy); lineTo(72*sx,246*sy); close()
        }
        drawPath(tip, Color(0xFFF5CC96))
        val graphite = Path().apply {
            moveTo(59*sx,222*sy); lineTo(85*sx,222*sy); lineTo(72*sx,246*sy); close()
        }
        drawPath(graphite, Color(0xFF343040))
        // Silver ferrule with a rounded pink eraser.
        drawRoundRect(Color(0xFFD1C9E2),xy(32f,47f),Size(80*sx,20*sy),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8*sx))
        drawRoundRect(Color(0xFFF38FBA),xy(32f,15f),Size(80*sx,43*sy),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(20*sx))
        line(33f,51f,111f,51f,Color(0xFFA39CAC),3f)
        // Eyebrows, eyes and animated blink.
        line(46f,90f,60f,88f,Color(0xFF603331),3f)
        line(87f,88f,101f,91f,Color(0xFF603331),3f)
        drawOval(Color.White,xy(43f,101f),Size(28*sx,24*sy*blink))
        drawOval(Color.White,xy(78f,101f),Size(28*sx,24*sy*blink))
        drawCircle(Color(0xFF35234F),5*sx,xy(57f,111f),)
        drawCircle(Color(0xFF35234F),5*sx,xy(92f,111f),)
        drawCircle(Color(0xFFFF9F7D),7*sx,xy(43f,139f))
        drawCircle(Color(0xFFFF9F7D),7*sx,xy(102f,139f))
        if (talking) {
            drawOval(Color(0xFF7D284B),xy(62f,138f),Size(22*sx,(5f+13f*mouthPulse)*sy))
            drawOval(Color(0xFFFFA4B0),xy(67f,141f+7f*mouthPulse),Size(12*sx,(3f+3f*mouthPulse)*sy))
        } else {
            val smile = Path().apply { moveTo(61*sx,143*sy); quadraticTo(73*sx,158*sy,88*sx,142*sy) }
            drawPath(smile,Color(0xFF762B4D),style = Stroke(width=3*sx))
        }
        // Separate arm movements keep the same character rig in every lesson beat.
        val leftY = when {
            celebrating -> 89f + swing * .7f
            waving -> 103f + swing
            thinking -> 121f + swing * .15f
            listening -> 158f
            else -> 159f + swing * .12f
        }
        val rightY = when {
            celebrating -> 88f - swing * .7f
            writing -> 91f + swing * .55f
            pointing -> 103f + swing * .25f
            waving -> 113f - swing
            thinking -> 129f
            else -> 158f + swing * .12f
        }
        line(33f,154f,12f,leftY,Color(0xFF603837),8f)
        line(111f,154f,133f,rightY,Color(0xFF603837),8f)
        drawCircle(Color.White,11*sx,xy(12f,leftY))
        drawCircle(Color.White,11*sx,xy(133f,rightY))
        if (pointing) {
            line(132f,rightY,139f,rightY-19f,Color.White,6f)
            if (writing) {
                // A tiny chalk tip makes the handwriting pose visually meaningful.
                drawLine(Color(0xFFFFF5C4), xy(139f,rightY-19f), xy(141f,rightY-29f), 3*sx)
            }
        }
        if (thinking) {
            // Thought bubbles appear only while explaining a difficult step.
            drawCircle(Color.White.copy(alpha=.8f), 4*sx, xy(117f,89f))
            drawCircle(Color.White.copy(alpha=.85f), 6*sx, xy(126f,73f))
        }
        if (celebrating) {
            drawCircle(Color(0xFFFFE66D), 4*sx, xy(18f,72f))
            drawCircle(Color(0xFFFFE66D), 5*sx, xy(124f,62f))
        }
    }
}
