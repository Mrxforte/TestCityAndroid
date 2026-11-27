package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

private suspend fun adaptiveRequest(base: String, path: String, token: String, body: JSONObject? = null): JSONObject = withContext(Dispatchers.IO) {
    val url = URL(base.trimEnd('/') + "/" + path)
    require(url.protocol == "https" && url.userInfo == null)
    val c = url.openConnection() as HttpsURLConnection
    try {
        c.instanceFollowRedirects = false
        c.connectTimeout = 10000
        c.readTimeout = 30000
        c.setRequestProperty("Authorization", "Bearer $token")
        if (body != null) {
            c.requestMethod = "POST"
            c.doOutput = true
            c.setRequestProperty("Content-Type", "application/json")
            c.outputStream.use { it.write(body.toString().toByteArray()) }
        }
        check(c.responseCode in 200..299)
        JSONObject(c.inputStream.bufferedReader().use { it.readText() })
    } finally { c.disconnect() }
}

@Composable
fun AdaptiveStudyScreen(onBack: () -> Unit) {
    var base by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var book by remember { mutableStateOf("") }
    var plan by remember { mutableStateOf<JSONObject?>(null) }
    var practice by remember { mutableStateOf<JSONObject?>(null) }
    var result by remember { mutableStateOf<JSONObject?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val answers = remember { mutableStateMapOf<String,String>() }
    val scope = rememberCoroutineScope()
    fun run(action: suspend () -> Unit) {
        busy = true
        error = ""
        scope.launch {
            try { action() }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { error = "So‘rov bajarilmadi. API, token va darslikni tekshiring." }
            finally { busy = false }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) { Text("Orqaga") }
        Text("Shaxsiy o‘quv dasturi", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(base,{base=it},label={Text("HTTPS API (/api/adaptive)")},modifier=Modifier.fillMaxWidth(),enabled=!busy)
        OutlinedTextField(token,{token=it},label={Text("JWT access token")},visualTransformation=androidx.compose.ui.text.input.PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth(),enabled=!busy)
        OutlinedTextField(book,{book=it},label={Text("Darslik ID")},enabled=!busy)
        Button(enabled=!busy && base.startsWith("https://") && token.isNotBlank() && (book.toIntOrNull() ?: 0)>0,onClick={run {
            plan=adaptiveRequest(base,"plan/?book_id="+book.toInt(),token)
            practice=null; result=null; answers.clear()
        }}) { Text("Rejani yuklash") }
        val topics = plan?.optJSONArray("topics")
        if (topics != null && practice == null) for (i in 0 until topics.length()) {
            val t=topics.getJSONObject(i)
            OutlinedButton(enabled=!busy && t.getBoolean("unlocked"),onClick={run {
                practice=adaptiveRequest(base,"practice/",token,JSONObject().put("topic_id",t.getInt("id")))
                answers.clear(); result=null
            }}) { Text(t.getString("title")+" — "+t.getDouble("score").toInt()+"%") }
        }
        val batch=practice
        val questions=batch?.optJSONArray("questions")
        if (questions != null && result == null) {
            for(i in 0 until questions.length()) {
                val q=questions.getJSONObject(i)
                val id=q.getInt("id").toString()
                Text(q.getString("text"))
                for(option in listOf("A","B","C","D")) {
                    Row {
                        RadioButton(selected=answers[id]==option,onClick={answers[id]=option},enabled=!busy)
                        Text(q.getJSONObject("options").getString(option))
                    }
                }
            }
            Button(enabled=!busy && answers.size==questions.length(),onClick={run {
                result=adaptiveRequest(base,"assess/",token,JSONObject().put("ticket",batch.getString("ticket")).put("answers",JSONObject(answers.toMap())))
            }}) { Text("Baholash") }
        }
        result?.let { r ->
            Text("Natija: "+r.getDouble("score").toInt()+"%")
            Text(r.getString("recommendation"))
            val mistakes=r.getJSONArray("mistakes")
            for(i in 0 until mistakes.length()) Text(mistakes.getJSONObject(i).getString("explanation"))
            Button(enabled=!busy,onClick={run {
                plan=adaptiveRequest(base,"plan/?book_id="+book.toInt(),token)
                practice=null; result=null; answers.clear()
            }}) { Text("Rejaga qaytish") }
        }
        if(busy) CircularProgressIndicator()
        if(error.isNotBlank()) Text(error)
    }
}
