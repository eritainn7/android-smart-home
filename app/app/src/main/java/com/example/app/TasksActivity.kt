package com.example.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.app.data.DeviceTask
import com.example.app.data.TaskDatabase
import com.example.app.ui.ShakeToRecolor
import com.example.app.ui.themes.LocalAppPalette
import com.example.app.ui.themes.SmartHomeTheme
import com.example.app.ui.voice.rememberVoiceRecognizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TasksActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val deviceId = intent.getStringExtra(EXTRA_DEVICE_ID).orEmpty()
        val deviceName = intent.getStringExtra(EXTRA_DEVICE_NAME)
            ?: getString(R.string.task_device_unknown)
        setContent {
            SmartHomeTheme {
                // Тряска телефона предлагает сменить палитру: цвета меняются только после подтверждения.
                ShakeToRecolor()
                TasksScreen(
                    database = remember { TaskDatabase(applicationContext) },
                    deviceId = deviceId,
                    deviceName = deviceName,
                    onBack = ::finish
                )
            }
        }
    }

    companion object {
        const val EXTRA_DEVICE_ID = "device_id"
        const val EXTRA_DEVICE_NAME = "device_name"
    }
}

@Composable
private fun TasksScreen(
    database: TaskDatabase,
    deviceId: String,
    deviceName: String,
    onBack: () -> Unit
) {
    var description by remember { mutableStateOf("") }
    var tasks by remember { mutableStateOf<List<DeviceTask>>(emptyList()) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    // Цвета берём из палитры темы: тряска перекрашивает весь экран целиком.
    val palette = LocalAppPalette.current

    // Строки читаем через stringResource в composable-скоупе, а в лямбдах/корутинах
    // используем уже готовый текст: context.getString() из LocalContext.current
    // небезопасен (lint LocalContextGetResourceValueCall).
    val voicePrompt = stringResource(R.string.task_voice_prompt)
    val voiceUnavailable = stringResource(R.string.task_voice_unavailable)
    val voiceEmpty = stringResource(R.string.task_voice_empty)
    val missingDescription = stringResource(R.string.task_missing_description)
    val taskSaved = stringResource(R.string.task_saved)
    val taskDeleted = stringResource(R.string.task_deleted)

    fun reload() {
        scope.launch { tasks = withContext(Dispatchers.IO) { database.getTasks(deviceId) } }
    }

    val startVoiceInput = rememberVoiceRecognizer(
        prompt = voicePrompt,
        onUnavailable = {
            scope.launch { snackbar.showSnackbar(voiceUnavailable) }
        },
        onEmptyResult = {
            scope.launch { snackbar.showSnackbar(voiceEmpty) }
        },
        onResult = { spoken ->
            // дописываем в конец, чтобы не потерять уже введённый текст
            description = if (description.isBlank()) spoken else description.trimEnd() + " " + spoken
        }
    )

    LaunchedEffect(deviceId) { reload() }
    Scaffold(
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(palette.gradient)),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBack) {
                    Text("‹", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.tasks_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(deviceName, color = palette.accentLight)
                }
                Image(
                    painter = painterResource(R.drawable.ic_smart_home),
                    contentDescription = null,
                    modifier = Modifier.size(62.dp)
                )
            }

            Card(colors = CardDefaults.cardColors(containerColor = palette.card)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.tasks_subtitle), style = MaterialTheme.typography.titleMedium, color = palette.cardText)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            modifier = Modifier.weight(1f),
                            label = { Text(stringResource(R.string.task_description_label)) },
                            placeholder = { Text(stringResource(R.string.task_description_hint)) },
                            minLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.primary,
                                unfocusedBorderColor = palette.cardSubtext,
                                focusedTextColor = palette.cardText,
                                unfocusedTextColor = palette.cardText,
                                cursorColor = palette.primary,
                                focusedLabelColor = palette.primary,
                                unfocusedLabelColor = palette.cardSubtext,
                                focusedPlaceholderColor = palette.cardSubtext,
                                unfocusedPlaceholderColor = palette.cardSubtext
                            )
                        )
                        FilledIconButton(
                            onClick = startVoiceInput,
                            modifier = Modifier.size(56.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = palette.primary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_microphone),
                                contentDescription = stringResource(R.string.task_voice_input)
                            )
                        }
                    }
                    Text(
                        stringResource(R.string.task_voice_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.cardSubtext
                    )
                    Button(
                        onClick = {
                            val text = description.trim()
                            if (text.isEmpty()) {
                                scope.launch { snackbar.showSnackbar(missingDescription) }
                            } else {
                                scope.launch {
                                    withContext(Dispatchers.IO) { database.addTask(deviceId, text) }
                                    description = ""
                                    reload()
                                    snackbar.showSnackbar(taskSaved)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = Color.White)
                    ) { Text(stringResource(R.string.task_save)) }
                }
            }

            Text(stringResource(R.string.task_list_title), style = MaterialTheme.typography.titleLarge, color = palette.textSection)
            if (tasks.isEmpty()) {
                Text(stringResource(R.string.tasks_empty), color = palette.textMuted)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    items(tasks, key = { it.id }) { task ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = palette.card)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(task.description, modifier = Modifier.weight(1f), color = palette.cardText)
                                IconButton(onClick = {
                                    scope.launch {
                                        withContext(Dispatchers.IO) { database.deleteTask(task.id) }
                                        reload()
                                        snackbar.showSnackbar(taskDeleted)
                                    }
                                }) {
                                    Text("×", style = MaterialTheme.typography.titleLarge, color = palette.danger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}