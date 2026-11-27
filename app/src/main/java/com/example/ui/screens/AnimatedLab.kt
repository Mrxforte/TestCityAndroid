package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.isActive
import kotlin.math.*

private data class VisualTopic(val subject:String,val title:String,val steps:List<String>)
private val visualTopics=listOf(
    VisualTopic("Fizika","Erkin tushish",listOf("Boshlang‘ich holat","Jism tezlanadi","Yerga yetadi")),
    VisualTopic("Matematika","Kvadrat funksiya",listOf("Koordinatalar","Nuqtalarni hisoblash","Parabola")),
    VisualTopic("Kimyo","Suv molekulasi",listOf("Vodorod va kislorod","Bog‘lar qayta tuziladi","Suv molekulasi")),
    VisualTopic("Biologiya","Hujayra bo‘linishi",listOf("Bitta hujayra","Yadro bo‘linishi","Ikki hujayra")),
    VisualTopic("Tarix","Amir Temur davri",listOf("1370 — hokimiyatga kelishi","1402 — Anqara jangi","1405 — vafoti")),
    VisualTopic("Geografiya","Suv aylanishi",listOf("Bug‘lanish","Kondensatsiya","Yog‘in")),
    VisualTopic("Ona tili","Gap bo‘laklari",listOf("Bola — ega","kitobni — to‘ldiruvchi","o‘qidi — kesim")),
    VisualTopic("Adabiyot","Syujet tuzilishi",listOf("Tugun","Kulminatsiya","Yechim")),
    VisualTopic("Ingliz tili","Present Simple",listOf("I","read","books")),
    VisualTopic("Rus tili","Gap tuzilishi",listOf("Я","читаю","книгу")),
    VisualTopic("Informatika","Bubble sort",listOf("3, 2, 1","2, 3, 1","2, 1, 3","1, 2, 3")),
    VisualTopic("Astronomiya","Yer orbitasi",listOf("Orbita boshlanishi","Yarim aylanish","To‘liq aylanish")),
    VisualTopic("Iqtisodiyot","Talab va taklif",listOf("Talab egri chizig‘i","Taklif egri chizig‘i","Muvozanat")),
    VisualTopic("Huquq","Huquqiy vaziyat tahlili",listOf("Faktlarni aniqlash","Amaldagi normani tekshirish","Asoslangan xulosa"))
)

@Composable
fun AnimatedLab() {
    var selected by remember { mutableStateOf(0) }
    var expanded by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var height by remember { mutableStateOf(20f) }
    var gravity by remember { mutableStateOf(9.81f) }
    val topic=visualTopics[selected]
    val primary=MaterialTheme.colorScheme.primary
    val secondary=MaterialTheme.colorScheme.tertiary
    val ink=MaterialTheme.colorScheme.onSurface
    LaunchedEffect(playing,selected) {
        if(playing) {
            val initial=progress
            val start=withFrameNanos { it }
            while(isActive && progress<1f) {
                progress=withFrameNanos { (initial+(it-start)/5_000_000_000f).coerceIn(0f,1f) }
            }
            playing=false
        }
    }
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("Animatsiyali mavzular",style=MaterialTheme.typography.titleLarge)
        Box {
            OutlinedButton(onClick={expanded=true}) { Text(topic.subject+" — "+topic.title) }
            DropdownMenu(expanded,{expanded=false}) {
                visualTopics.forEachIndexed { i,t ->
                    DropdownMenuItem(text={Text(t.subject+" — "+t.title)},onClick={playing=false;progress=0f;selected=i;expanded=false})
                }
            }
        }
        if(selected==0) {
            Text("Balandlik: ${height.toInt()} m")
            Slider(height,{height=it;playing=false;progress=0f},valueRange=5f..50f)
            Text("Gravitatsiya: $gravity m/s²")
            Row { listOf("Yer" to 9.81f,"Oy" to 1.62f,"Mars" to 3.71f).forEach { (name,g) -> TextButton(onClick={gravity=g;playing=false;progress=0f}) { Text(name) } } }
            Text("t = √(2h/g) = ${sqrt(2*height/gravity)} s")
        }
        val stage=(progress*(topic.steps.size-1)).toInt().coerceIn(0,topic.steps.lastIndex)
        Canvas(Modifier.fillMaxWidth().height(200.dp)) {
            val w=size.width;val h=size.height
            when(selected) {
                0 -> {
                    drawLine(ink,Offset(0f,h*.9f),Offset(w,h*.9f),2f)
                    drawCircle(primary,12f,Offset(w*.5f,h*(.1f+.73f*progress*progress)))
                }
                1 -> {
                    drawLine(ink,Offset(0f,h*.8f),Offset(w,h*.8f))
                    drawLine(ink,Offset(w*.5f,0f),Offset(w*.5f,h))
                    for(i in 0 until (100*progress).toInt()) {
                        fun point(j:Int):Offset { val x=j/50f-1f;return Offset(w*(.5f+x*.45f),h*(.8f-x*x*.7f)) }
                        drawLine(primary,point(i),point(i+1),3f)
                    }
                }
                2 -> {
                    val c=Offset(w*.5f,h*.5f)
                    drawCircle(secondary,22f,c)
                    drawCircle(primary,13f,c+Offset(-w*(.35f-.25f*progress),h*.15f))
                    drawCircle(primary,13f,c+Offset(w*(.35f-.25f*progress),h*.15f))
                }
                3 -> {
                    val d=w*.2f*progress
                    for(sign in listOf(-1,1)) {
                        val c=Offset(w*.5f+sign*d,h*.5f)
                        drawCircle(primary,h*.2f,c)
                        drawCircle(secondary,h*.07f,c)
                    }
                }
                5 -> {
                    val angle=progress*2*PI
                    drawCircle(primary,14f,Offset(w*.5f+(cos(angle)*w*.3).toFloat(),h*.5f+(sin(angle)*h*.3).toFloat()))
                    drawLine(secondary,Offset(w*.1f,h*.85f),Offset(w*.9f,h*.85f),5f)
                }
                10 -> {
                    val values=listOf(listOf(3,2,1),listOf(2,3,1),listOf(2,1,3),listOf(1,2,3))[stage]
                    values.forEachIndexed { i,v -> drawRect(primary,Offset(w*(.12f+i*.28f),h*(.9f-v*.23f)),Size(w*.18f,h*v*.23f)) }
                }
                11 -> {
                    val radius=minOf(w,h)*.35f
                    val center=Offset(w/2,h/2)
                    drawCircle(secondary,20f,center)
                    drawCircle(ink,radius,center,style=androidx.compose.ui.graphics.drawscope.Stroke(1f))
                    val angle=progress*2*PI
                    drawCircle(primary,10f,center+Offset((cos(angle)*radius).toFloat(),(sin(angle)*radius).toFloat()))
                }
                12 -> {
                    drawLine(ink,Offset(w*.1f,h*.9f),Offset(w*.9f,h*.9f))
                    drawLine(ink,Offset(w*.1f,h*.9f),Offset(w*.1f,h*.1f))
                    drawLine(primary,Offset(w*.15f,h*.15f),Offset(w*(.15f+.7f*progress),h*(.15f+.7f*progress)),3f)
                    drawLine(secondary,Offset(w*.15f,h*.85f),Offset(w*(.15f+.7f*progress),h*(.85f-.7f*progress)),3f)
                }
                else -> {
                    val y=h*.5f
                    drawLine(ink,Offset(w*.1f,y),Offset(w*.9f,y),2f)
                    topic.steps.forEachIndexed { i,_ ->
                        val x=w*(.1f+.8f*i/(topic.steps.size-1))
                        drawCircle(if(i<=stage) primary else secondary,if(i==stage) 15f else 8f,Offset(x,y))
                    }
                }
            }
        }
        topic.steps.forEachIndexed { i,step -> Text(step,color=if(i==stage) primary else ink) }
        Slider(progress,{playing=false;progress=it})
        Row {
            Button(onClick={if(progress>=1f) progress=0f;playing=!playing}) { Text(if(playing) "Pauza" else "Boshlash") }
            TextButton(onClick={playing=false;progress=0f}) { Text("Qayta boshlash") }
        }
        Text("Ko‘rgazmali model; animatsiya vaqti real jarayon vaqtiga teng emas.",style=MaterialTheme.typography.bodySmall)
    }
}
