package com.example.app.ui.anims

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.app.R

@Composable
fun AddingChipAnimation() {
    Box(
        Modifier.fillMaxSize().background(Color(0xB3000000)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(22.dp)) {
            Box(Modifier.size(160.dp), contentAlignment = Alignment.Center) {
                // светодиоды по углам микросхемы мигают в разных фазах
                LedDot(0.1f, 14.dp, Color(0xFF7FD3E6), Modifier.align(Alignment.TopStart).offset(x = 8.dp, y = 8.dp))
                LedDot(0.5f, 14.dp, Color(0xFF7FD3E6), Modifier.align(Alignment.TopEnd).offset(x = (-8).dp, y = 8.dp))
                LedDot(0.3f, 14.dp, Color(0xFFFFC55A), Modifier.align(Alignment.BottomStart).offset(x = 8.dp, y = (-8).dp))
                LedDot(0.8f, 14.dp, Color(0xFFFFC55A), Modifier.align(Alignment.BottomEnd).offset(x = (-8).dp, y = (-8).dp))
                // микросхема
                Icon(
                    painter = painterResource(R.drawable.ic_device),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(104.dp)
                )
            }
            Text("Добавляем устройство…", style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
    }
}
