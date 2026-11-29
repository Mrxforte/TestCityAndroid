package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent
import android.graphics.Bitmap
import java.io.ByteArrayOutputStream
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import java.util.Locale
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

private suspend fun askTeacher(endpoint: String, subject: String, grade: Int, question: String): String =
    withContext(Dispatchers.IO) {
        val url = URL(endpoint)
        require(url.protocol == "https" && url.userInfo == null)
        val connection = url.openConnection() as HttpsURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.requestMethod = "POST"
            connection.connectTimeout = 10000
            connection.readTimeout = 40000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            val payload = JSONObject().put("subject", subject).put("grade", grade).put("question", question)
            connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            check(connection.responseCode in 200..299)
            val result = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            buildString {
                append(result.getString("answer"))
                val sources = result.getJSONArray("sources")
                for (i in 0 until sources.length()) {
                    val source = sources.getJSONObject(i)
                    append("\n[").append(source.getInt("id")).append("] ").append(source.getString("book"))
                    if (!source.isNull("page")) append(", ").append(source.getInt("page")).append("-bet")
                }
            }
        } finally { connection.disconnect() }
    }

private suspend fun readPhoto(endpoint: String, bitmap: Bitmap): String = withContext(Dispatchers.IO) {
    val url = URL(endpoint.trimEnd('/') + "/camera/")
    require(url.protocol == "https" && url.userInfo == null)
    val connection = url.openConnection() as HttpsURLConnection
    val boundary = "TestCity" + java.util.UUID.randomUUID()
    try {
        connection.instanceFollowRedirects = false
        connection.requestMethod = "POST"
        connection.connectTimeout = 10000
        connection.readTimeout = 40000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        val bytes = ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }.toByteArray()
        connection.outputStream.use {
            it.write(("--$boundary\r\nContent-Disposition: form-data; name=\"image\"; filename=\"question.jpg\"\r\nContent-Type: image/jpeg\r\n\r\n").toByteArray())
            it.write(bytes)
            it.write("\r\n--$boundary--\r\n".toByteArray())
        }
        check(connection.responseCode in 200..299)
        JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).getString("question")
    } finally { connection.disconnect() }
}

@Composable
fun AiTeacherScreen(onBack: () -> Unit, onNavigate: (String) -> Unit = {}) {
    // Launch the local animated teacher immediately; backend configuration is optional later.
    QalamjonPixelClassroom(onBack, onNavigate)
}

@Composable
private fun LegacyAiTeacherScreen(onBack: () -> Unit) {
    var adaptive by remember { mutableStateOf(false) }
    if (adaptive) { AdaptiveStudyScreen { adaptive = false }; return }
    var endpoint by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("7") }
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember { TextToSpeech(context.applicationContext) { status -> ttsReady = status == TextToSpeech.SUCCESS } }
    DisposableEffect(tts) { onDispose { tts.stop(); tts.shutdown() } }
    val speech = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let { question = it.take(1000) }
    }
    var board by remember { mutableStateOf(false) }
    val strokes = remember { mutableStateListOf<Pair<Offset, Offset>>() }
    var voiceError by remember { mutableStateOf("") }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            val target = endpoint.trim()
            busy = true
            scope.launch {
                try { question = readPhoto(target, bitmap).take(1000) }
                catch (cancel: CancellationException) { throw cancel }
                catch (_: Exception) { voiceError = "Rasmni o‘qib bo‘lmadi." }
                finally { busy = false }
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("Orqaga") }
        TextButton(onClick = { adaptive = true }) { Text("Shaxsiy o‘quv dasturi") }
        Text("AI Ustoz", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(endpoint, { endpoint = it }, label = { Text("HTTPS API manzili (/api/teacher/)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(subject, { subject = it }, label = { Text("Darslikdagi fan nomi") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(grade, { grade = it }, label = { Text("Sinf (1–11)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(question, { question = it.take(1000) }, label = { Text("Qaysi mavzuni tushuntiray?") }, modifier = Modifier.fillMaxWidth())
        Button(enabled = !busy && endpoint.startsWith("https://") && subject.isNotBlank() && (grade.toIntOrNull() ?: 0) in 1..11 && question.isNotBlank(), onClick = {
            val e = endpoint.trim()
            val s = subject.trim()
            val g = grade.toInt()
            val q = question.trim()
            busy = true
            answer = ""
            scope.launch {
                try { answer = askTeacher(e, s, g, q) }
                catch (cancel: CancellationException) { throw cancel }
                catch (_: Exception) { answer = "Ulanishda xatolik. API manzilini va internetni tekshiring." }
                finally { busy = false }
            }
        }) { Text("Tushuntirib ber") }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                try {
                    speech.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ"))
                } catch (_: Exception) { voiceError = "Ovoz tanish xizmati mavjud emas." }
            }) { Text("Mikrofon") }
            OutlinedButton(enabled = ttsReady && answer.isNotBlank(), onClick = {
                if (tts.setLanguage(Locale.forLanguageTag("uz-UZ")) < 0) voiceError = "O‘zbekcha ovoz qurilmada mavjud emas."
                else tts.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "teacher")
            }) { Text("Tinglash") }
        }
        if (voiceError.isNotBlank()) Text(voiceError)
        OutlinedButton(enabled = !busy && endpoint.startsWith("https://"), onClick = {
            try { camera.launch(null) } catch (_: Exception) { voiceError = "Kamera mavjud emas." }
        }) { Text("Kamera orqali savol") }
        var live by remember { mutableStateOf(false) }
        TextButton(onClick = { live = !live }) { Text(if (live) "Jonli rejimni yopish" else "Jonli ovozli suhbat") }
        if (live) LiveTeacher(endpoint.startsWith("https://") && subject.isNotBlank() && (grade.toIntOrNull() ?: 0) in 1..11 && !busy) { spoken ->
            askTeacher(endpoint.trim(), subject.trim(), grade.toInt(), spoken)
        }
        VirtualTeacherAvatar(busy)
        var lab by remember { mutableStateOf(false) }
        TextButton(onClick = { lab = !lab }) { Text("Virtual laboratoriya") }
        if (lab) ScienceLab()
        TextButton(onClick = { board = !board }) { Text("Interaktiv doska") }
        if (board) {
            val ink = MaterialTheme.colorScheme.onSurface
            Surface(tonalElevation = 2.dp) {
                Canvas(Modifier.fillMaxWidth().height(240.dp).pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        if (strokes.size < 10000) strokes.add((change.position - drag) to change.position)
                        change.consume()
                    }
                }) {
                    strokes.forEach { (a,b) -> drawLine(ink,a,b,4f) }
                }
            }
            TextButton(onClick = { strokes.clear() }) { Text("Doskani tozalash") }
        }
        if (busy) CircularProgressIndicator()
        if (answer.isNotBlank()) Text(answer)
    }
}
