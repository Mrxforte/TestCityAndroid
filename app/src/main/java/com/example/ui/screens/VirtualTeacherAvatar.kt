package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun VirtualTeacherAvatar(thinking: Boolean) {
    val transition = rememberInfiniteTransition(label = "teacher")
    val bob by transition.animateFloat(initialValue = 0f, targetValue = 5f, animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "idle")
    val accent = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(120.dp)) {
        val r = size.height * .28f
        val center = Offset(size.width / 2, size.height * .38f + bob)
        drawCircle(accent, r * 1.05f, center)
        drawCircle(Color(0xFFFFD5B5), r * .85f, center)
        drawCircle(Color.DarkGray, r * .09f, center + Offset(-r*.3f,-r*.12f))
        drawCircle(Color.DarkGray, r * .09f, center + Offset(r*.3f,-r*.12f))
        drawLine(Color.DarkGray, center + Offset(-r*.2f,r*.3f), center + Offset(r*.2f,r*.3f), 3f)
        drawOval(accent, Offset(center.x-r,center.y+r*.85f), androidx.compose.ui.geometry.Size(r*2,r*1.2f))
    }
    Text(if (thinking) "Ustoz javob tayyorlamoqda…" else "Virtual ustoz")
}
