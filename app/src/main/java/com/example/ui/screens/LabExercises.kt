package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.random.Random

private data class LabProblem(val question:String,val solution:String,val answer:Double,val unit:String)
private fun problem(subject:Int):LabProblem {
    val a=Random.nextInt(2,9)
    val b=Random.nextInt(2,6)
    return when(subject) {
        0 -> LabProblem("Massasi $a kg bo‘lgan jismga ${a*b} N kuch ta’sir qiladi. Ishqalanish yo‘q. Tezlanishni toping.","F = ma; a = F/m = ${a*b}/$a = $b",b.toDouble(),"m/s²")
        1 -> LabProblem("y = ${a}x + $b. x = $b bo‘lganda y ni toping.","y = $a × $b + $b = ${a*b+b}",(a*b+b).toDouble(),"")
        2 -> LabProblem("${2*a} ta H₂ va $a ta O₂ to‘liq reaksiyaga kirishsa nechta H₂O molekulasi hosil bo‘ladi?","2H₂ + O₂ → 2H₂O; $a × 2 = ${2*a}",(2*a).toDouble(),"ta")
        else -> LabProblem("Bitta hujayra $b marta bo‘linsa, barcha hujayralar har bosqichda ikki baravar ortadigan ideal modelda nechta hujayra bo‘ladi?","N = 2^$b = ${1 shl b}",(1 shl b).toDouble(),"ta")
    }
}

@Composable
fun LabExercises(subject:Int) {
    var mode by remember(subject) { mutableStateOf(0) }
    var item by remember(subject) { mutableStateOf(problem(subject)) }
    var input by remember(subject) { mutableStateOf("") }
    var feedback by remember(subject) { mutableStateOf("") }
    var reveal by remember(subject) { mutableStateOf(false) }
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Row {
            TextButton(onClick={mode=0}) { Text("Tajriba") }
            TextButton(onClick={mode=1; reveal=false; feedback=""}) { Text("Misol") }
            TextButton(onClick={mode=2; reveal=false; feedback=""; input=""}) { Text("Masala") }
        }
        if(mode!=0) {
            Text(item.question,style=MaterialTheme.typography.titleMedium)
            if(mode==1) Text(item.solution)
            else {
                OutlinedTextField(input,{input=it;feedback=""},label={Text("Javob "+item.unit)},modifier=Modifier.fillMaxWidth())
                Button(onClick={
                    val n=input.trim().replace(',','.').toDoubleOrNull()
                    feedback=if(n==null || !n.isFinite()) "Son kiriting." else if(abs(n-item.answer)<0.0001) "To‘g‘ri!" else "Noto‘g‘ri. Formulani tekshiring."
                }) { Text("Tekshirish") }
                if(feedback.isNotEmpty()) Text(feedback)
                TextButton(onClick={reveal=true}) { Text("Yechimni ko‘rish") }
                if(reveal) Text(item.solution)
            }
            OutlinedButton(onClick={item=problem(subject);input="";feedback="";reveal=false}) { Text("Yangi misol yoki masala") }
        }
    }
}
