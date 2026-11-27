package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import java.util.Locale

@Composable
fun LiveTeacher(enabled: Boolean, ask: suspend (String) -> String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentAsk by rememberUpdatedState(ask)
    var active by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Tayyor") }
    var transcript by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var ready by remember { mutableStateOf(false) }
    var session by remember { mutableStateOf(0) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) { session++; active = true } else status = "Mikrofon ruxsati kerak."
    }
    val tts = remember { TextToSpeech(context.applicationContext) { code ->
        scope.launch { ready = code == TextToSpeech.SUCCESS }
    } }
    DisposableEffect(tts) { onDispose { tts.stop(); tts.shutdown() } }
    LaunchedEffect(enabled) { if (!enabled) active = false }
    DisposableEffect(active, session, ready) {
        var closed = false
        var phase = "idle"
        var task: Job? = null
        var retries = 0
        val recognizer = if (active && ready && SpeechRecognizer.isRecognitionAvailable(context)) SpeechRecognizer.createSpeechRecognizer(context) else null
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ")
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        fun listen() {
            if (closed || !active || recognizer == null) return
            phase = "listening"
            status = "Tinglayapman…"
            try { recognizer.startListening(intent) } catch (_: Exception) { status = "Mikrofon ishga tushmadi."; active = false }
        }
        fun restart() {
            task?.cancel()
            task = scope.launch { delay(500); listen() }
        }
        if (recognizer != null) {
            if (tts.setLanguage(Locale.forLanguageTag("uz-UZ")) < 0) {
                status = "Qurilmada o‘zbekcha TTS mavjud emas."
                active = false
            } else {
                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(id: String?) {}
                    override fun onDone(id: String?) { scope.launch { if (!closed && phase == "speaking" && id == "live-$session") restart() } }
                    override fun onError(id: String?) { scope.launch { if (!closed) { status = "Ovoz chiqarishda xato."; active = false } } }
                })
                recognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() { if (!closed && phase == "listening") status = "Savolni aniqlayapman…" }
                    override fun onPartialResults(results: Bundle?) {
                        if (!closed && phase == "listening") transcript = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    }
                    override fun onResults(results: Bundle?) {
                        if (closed || phase != "listening") return
                        val question = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.take(1000).orEmpty()
                        if (question.isBlank()) { restart(); return }
                        retries = 0
                        transcript = question
                        phase = "thinking"
                        status = "Ustoz o‘ylayapti…"
                        recognizer.cancel()
                        task = scope.launch {
                            try {
                                answer = currentAsk(question)
                                if (closed) return@launch
                                phase = "speaking"
                                status = "Ustoz gapiryapti…"
                                if (tts.speak(answer.take(TextToSpeech.getMaxSpeechInputLength()), TextToSpeech.QUEUE_FLUSH, null, "live-$session") == TextToSpeech.ERROR) {
                                    status = "Ovoz chiqarishda xato."; active = false
                                }
                            } catch (e: CancellationException) { throw e }
                            catch (_: Exception) { status = "AI bilan ulanishda xato."; active = false }
                        }
                    }
                    override fun onError(error: Int) {
                        if (closed || phase != "listening") return
                        if ((error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT || error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY) && retries++ < 5) restart()
                        else { status = "Ovoz tanish xatosi: $error"; active = false }
                    }
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
                listen()
            }
        } else if (active && ready) { status = "Ovoz tanish xizmati mavjud emas."; active = false }
        onDispose {
            closed = true
            task?.cancel()
            recognizer?.cancel()
            recognizer?.destroy()
            tts.stop()
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Jonli AI ustoz", style = MaterialTheme.typography.titleLarge)
        Text(status)
        Button(enabled = active || (enabled && ready), onClick = {
            if (active) { active = false; status = "Suhbat tugadi." }
            else if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) { session++; active = true }
            else permission.launch(Manifest.permission.RECORD_AUDIO)
        }) { Text(if (active) "Suhbatni tugatish" else "Suhbatni boshlash") }
        if (transcript.isNotBlank()) Text("Siz: $transcript")
        if (answer.isNotBlank()) Text("Ustoz: $answer")
    }
}
