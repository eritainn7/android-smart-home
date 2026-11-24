package com.example.app.ui.anims

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GroupCreatedAnimation() {
    val bodyTilt = remember { Animatable(0f) }
    val armWave = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        val tiltJob = launch {
            bodyTilt.animateTo(45f, tween(700, easing = LinearOutSlowInEasing))
            delay(1300) // держим наклон, пока робот машет рукой
            bodyTilt.animateTo(0f, tween(700, easing = LinearEasing))
        }
        launch {
            delay(450)
            repeat(3) {
                armWave.animateTo(80f, tween(220, easing = LinearOutSlowInEasing))
                armWave.animateTo(20f, tween(220, easing = LinearEasing))
            }
            armWave.animateTo(0f, tween(250))
        }
        tiltJob.join()
    }
    Box(
        Modifier.fillMaxSize().background(Color(0xCC000000)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(26.dp)) {
            DancingRobot(bodyTilt = bodyTilt.value, armWave = armWave.value)
            Text("Группа создана!", style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
    }
}
