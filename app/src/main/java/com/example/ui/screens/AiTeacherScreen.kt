package com.example.ui.screens

import androidx.compose.foundation.layout.*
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

@Composable
fun AiTeacherScreen(onBack: () -> Unit) {
    var endpoint by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("7") }
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("Orqaga") }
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
        if (busy) CircularProgressIndicator()
        if (answer.isNotBlank()) Text(answer)
    }
}
