package com.example.app.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.example.app.R
import com.example.app.sensors.ShakeDetector
import com.example.app.ui.themes.LocalAppPalette
import com.example.app.ui.themes.PaletteController

/**
 * Тряска устройства предлагает сменить тему оформления: сначала показывается
 * модальное окно с вопросом, и только положительный ответ перекрашивает
 * интерфейс (бирюза ⇄ кроваво-красный). Отказ оставляет цвета как есть.
 *
 * На экране, где нет тряски (например, экран входа без акселерометра),
 * модальное окно просто никогда не появится.
 */
@Composable
fun ShakeToRecolor() {
    var dialogVisible by remember { mutableStateOf(false) }

    rememberShakeToRecolor {
        // Пока окно открыто, повторные тряски не переоткрывают его.
        if (!dialogVisible) dialogVisible = true
    }

    if (dialogVisible) {
        ThemeChangeDialog(
            onConfirm = {
                dialogVisible = false
                PaletteController.toggle()
            },
            onDismiss = { dialogVisible = false }
        )
    }
}

/** Модальное подтверждение смены палитры; текст подсказывает, на что меняемся. */
@Composable
private fun ThemeChangeDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val palette = LocalAppPalette.current
    val bloody by PaletteController.bloody.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        titleContentColor = palette.cardText,
        textContentColor = palette.cardSubtext,
        title = { Text(stringResource(R.string.theme_confirm_title)) },
        text = {
            Text(
                stringResource(
                    if (bloody) R.string.theme_confirm_message_teal
                    else R.string.theme_confirm_message_blood
                )
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = palette.primary)
            ) { Text(stringResource(R.string.theme_confirm_apply)) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = palette.cardSubtext)
            ) { Text(stringResource(R.string.theme_confirm_cancel)) }
        }
    )
}

/**
 * Слушает акселерометр и вызывает [onShake] при каждой распознанной тряске.
 *
 * Слушает сенсор только пока Activity в состоянии RESUMED — в фоне подписка
 * снимается, чтобы не тратить батарею. Колбэк обновляется без пересоздания
 * подписки, поэтому всегда видит актуальное состояние композиции.
 */
@Composable
private fun rememberShakeToRecolor(onShake: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = context as? LifecycleOwner
    val currentOnShake by rememberUpdatedState(onShake)

    DisposableEffect(lifecycleOwner) {
        if (lifecycleOwner == null) return@DisposableEffect onDispose {}

        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (manager == null || accelerometer == null) return@DisposableEffect onDispose {}

        val detector = ShakeDetector()
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
                val values = event.values
                val shaken = detector.onAcceleration(
                    x = values[0],
                    y = values[1],
                    z = values[2],
                    timestampMs = SystemClock.elapsedRealtime()
                )
                if (shaken) currentOnShake()
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    detector.reset()
                    manager.unregisterListener(listener)
                    manager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)
                }
                Lifecycle.Event.ON_PAUSE -> manager.unregisterListener(listener)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            manager.unregisterListener(listener)
        }
    }
}