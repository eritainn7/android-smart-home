package com.example.app.ui.anims

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Composable
fun DancingRobot(bodyTilt: Float, armWave: Float) {
    Column(
        Modifier.graphicsLayer {
            rotationZ = bodyTilt
            transformOrigin = TransformOrigin(0.5f, 1f) // наклон от «ног»
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        // антенна
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(10.dp).background(Color(0xFFFFC55A), CircleShape))
            Box(Modifier.width(4.dp).height(18.dp).background(Color(0xFF7FD3E6), RoundedCornerShape(2.dp)))
        }
        // голова с «глазами»
        Box(
            Modifier.size(width = 76.dp, height = 50.dp).background(Color(0xFF255E73), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(26.dp)) {
                LedDot(0.1f, 12.dp, Color(0xFFFFC55A), Modifier)
                LedDot(0.6f, 12.dp, Color(0xFF7FD3E6), Modifier)
            }
        }
        // корпус + руки
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            // левая рука (неподвижна)
            Box(Modifier.size(width = 16.dp, height = 64.dp).background(Color(0xFF2E6E80), RoundedCornerShape(8.dp)))
            // торс
            Box(
                Modifier.size(width = 58.dp, height = 76.dp).background(Color(0xFF2E6E80), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.align(Alignment.TopCenter).padding(top = 10.dp).size(14.dp).background(Color(0xFF7FD3E6), CircleShape))
                Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).size(width = 40.dp, height = 16.dp).background(Color(0xFF101E2B), RoundedCornerShape(4.dp)))
            }
            // правая рука (машет): вращение вокруг плеча
            Box(
                Modifier.graphicsLayer {
                    rotationZ = armWave
                    transformOrigin = TransformOrigin(0.5f, 0f)
                }
            ) {
                Box(Modifier.size(width = 16.dp, height = 64.dp).background(Color(0xFF2E6E80), RoundedCornerShape(8.dp)))
            }
        }
    }
}
