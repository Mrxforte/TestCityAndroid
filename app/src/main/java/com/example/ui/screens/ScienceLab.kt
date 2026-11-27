package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp

@Composable
fun ScienceLab() {
    var mode by remember { mutableStateOf(0) }
    var mass by remember { mutableStateOf(5f) }
    var force by remember { mutableStateOf(20f) }
    var slope by remember { mutableStateOf(1f) }
    var intercept by remember { mutableStateOf(0f) }
    val ink = MaterialTheme.colorScheme.primary
    val axis = MaterialTheme.colorScheme.onSurface
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row {
            TextButton(onClick={mode=0}) { Text("Fizika") }
            TextButton(onClick={mode=1}) { Text("Matematika") }
        }
        Row {
            TextButton(onClick={mode=2}) { Text("Kimyo") }
            TextButton(onClick={mode=3}) { Text("Biologiya") }
        }
        var animated by remember { mutableStateOf(false) }
        OutlinedButton(onClick={animated=!animated}) { Text(if(animated) "Oddiy laboratoriya" else "Animatsiyali mavzular") }
        if(animated) { AnimatedLab() } else {
        LabExercises(mode)
        if(mode==0) {
            Text("Nyutonning ikkinchi qonuni: F = ma")
            Text("Massa: ${mass.toInt()} kg")
            Slider(value=mass,onValueChange={mass=it},valueRange=1f..10f,steps=8)
            Text("Kuch: ${force.toInt()} N")
            Slider(value=force,onValueChange={force=it},valueRange=0f..40f,steps=39)
            Text("Tezlanish: ${force/mass} m/s²")
            Canvas(Modifier.fillMaxWidth().height(160.dp)) {
                val x=size.width*.15f
                val y=size.height*.5f
                drawRect(ink,Offset(x,y-35f),Size(70f+mass*4,70f))
                val end=Offset(x+70f+mass*4+force/40f*size.width*.4f,y)
                val start=Offset(x+70f+mass*4,y)
                if(force>0) {
                    drawLine(axis,start,end,5f)
                    drawLine(axis,end,end+Offset(-12f,-8f),5f)
                    drawLine(axis,end,end+Offset(-12f,8f),5f)
                }
            }
        } else if(mode==1) {
            Text("Chiziqli funksiya: y = kx + b")
            Text("k = ${slope.toInt()}")
            Slider(value=slope,onValueChange={slope=it},valueRange=-3f..3f,steps=5)
            Text("b = ${intercept.toInt()}")
            Slider(value=intercept,onValueChange={intercept=it},valueRange=-5f..5f,steps=9)
            Canvas(Modifier.fillMaxWidth().height(240.dp)) {
                val scale=minOf(size.width,size.height)/20f
                val center=Offset(size.width/2,size.height/2)
                drawLine(axis,Offset(0f,center.y),Offset(size.width,center.y))
                drawLine(axis,Offset(center.x,0f),Offset(center.x,size.height))
                fun point(x:Float)=Offset(center.x+x*scale,center.y-(slope*x+intercept)*scale)
                for(i in -100 until 100) {
                    val a=point(i/10f); val b=point((i+1)/10f)
                    if(a.x in 0f..size.width && b.x in 0f..size.width && a.y in 0f..size.height && b.y in 0f..size.height) drawLine(ink,a,b,4f)
                }
            }
        } else if(mode==2) {
            var hydrogen by remember { mutableStateOf(4f) }
            var oxygen by remember { mutableStateOf(2f) }
            val reactions = minOf(hydrogen.toInt()/2,oxygen.toInt())
            Text("2H₂ + O₂ → 2H₂O")
            Text("H₂ molekulalari: "+hydrogen.toInt())
            Slider(hydrogen,{hydrogen=it},valueRange=0f..10f,steps=9)
            Text("O₂ molekulalari: "+oxygen.toInt())
            Slider(oxygen,{oxygen=it},valueRange=0f..10f,steps=9)
            Text("Suv: "+(2*reactions)+"; qolgan H₂: "+(hydrogen.toInt()-2*reactions)+"; O₂: "+(oxygen.toInt()-reactions))
            Canvas(Modifier.fillMaxWidth().height(150.dp)) {
                repeat(2*reactions) { n ->
                    val center=Offset(size.width*(n%5+0.5f)/5,size.height*(n/5+0.5f)/2)
                    drawCircle(ink,14f,center)
                    drawCircle(axis,8f,center+Offset(-16f,14f))
                    drawCircle(axis,8f,center+Offset(16f,14f))
                }
            }
        } else {
            var generation by remember { mutableStateOf(0) }
            Text("Mitoz: ideal modelda hujayralar soni har bo‘linishda ikki baravar ortadi.")
            Text("Bo‘linish: "+generation+"; hujayralar: "+(1 shl generation))
            Slider(generation.toFloat(),{generation=it.toInt()},valueRange=0f..5f,steps=4)
            Canvas(Modifier.fillMaxWidth().height(200.dp)) {
                repeat(1 shl generation) { n ->
                    val center=Offset(size.width*(n%8+0.5f)/8,size.height*(n/8+0.5f)/4)
                    val radius=minOf(size.width/20,size.height/10)
                    drawCircle(ink,radius,center)
                    drawCircle(axis,radius*.35f,center)
                }
            }
        }
        }
    }
}
