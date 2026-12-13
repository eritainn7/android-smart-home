package com.example.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.json.JSONObject
import android.content.Intent
import com.example.app.R
import com.example.app.TasksActivity
import com.example.app.data.DeviceEvents
import com.example.app.data.HomeRepository
import com.example.app.data.SessionStore
import com.example.app.ui.anims.AddingChipAnimation
import com.example.app.ui.anims.GroupCreatedAnimation
import com.example.app.ui.themes.LocalAppPalette
import com.example.app.viewmodels.SmartHomeViewModel

@Composable
fun SmartHomeScreen(repository: HomeRepository, session: SessionStore, deviceEvents: DeviceEvents, onLogout: () -> Unit) {
    val context = LocalContext.current
    // Цвета берём из палитры темы: тряска перекрашивает весь экран целиком.
    val palette = LocalAppPalette.current
    val vm: SmartHomeViewModel = viewModel(factory = SmartHomeViewModelFactory(repository, session, deviceEvents))
    val state by vm.state.collectAsState()
    var showGroupDialog by remember { mutableStateOf(false) }
    var showDeviceDialog by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }
    var deviceName by remember { mutableStateOf("") }
    var homieId by remember { mutableStateOf("") }
    var liveTemperature by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    LaunchedEffect(Unit) { vm.start() }
    LaunchedEffect(state.liveEvent) {
        val text = state.liveEvent ?: return@LaunchedEffect
        runCatching {
            val root = JSONObject(text)
            if (root.optString("type") == "telemetry") {
                val data = root.getJSONObject("data")
                if (data.optString("property") == "temperature") {
                    val id = data.getString("deviceId")
                    val device = state.devices.firstOrNull { it.id == id }
                    if (device != null) liveTemperature = liveTemperature + (id to data.getString("value"))
                }
            }
        }
    }
    Scaffold(
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(palette.gradient)),
        containerColor = Color.Transparent
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text("Мой дом", style = MaterialTheme.typography.headlineMedium, color = palette.onBackground)
                    Text("Управление устройствами", style = MaterialTheme.typography.bodyMedium, color = palette.textMuted)
                }
                OutlinedButton(
                    onClick = { context.startActivity(Intent(context, TasksActivity::class.java)) },
                    border = BorderStroke(1.dp, palette.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.onBackground)
                ) { Text("Задачи") }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = onLogout, colors = ButtonDefaults.textButtonColors(contentColor = palette.onBackground)) { Text("Выйти") }
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error); TextButton(onClick = vm::dismissMessages, colors = ButtonDefaults.textButtonColors(contentColor = palette.onBackground)) { Text("Закрыть") } }
            state.info?.let { Text(it, color = palette.accentLight); TextButton(onClick = vm::dismissMessages, colors = ButtonDefaults.textButtonColors(contentColor = palette.onBackground)) { Text("Ок") } }
            Text("Группы", style = MaterialTheme.typography.titleMedium, color = palette.textSection)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(0.3f, fill = false)) {
                items(state.groups, key = { it.id }) { group ->
                    FilterChip(
                        selected = group.id == state.selectedGroupId,
                        onClick = { vm.selectGroup(group.id) },
                        label = { Text(group.name) },
                        leadingIcon = {
                            Icon(painterResource(R.drawable.ic_group), contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = palette.chipContainer,
                            labelColor = palette.textMuted,
                            iconColor = palette.textMuted,
                            selectedContainerColor = palette.primary,
                            selectedLabelColor = palette.onBackground,
                            selectedLeadingIconColor = palette.onBackground
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = group.id == state.selectedGroupId,
                            borderColor = palette.primary,
                            selectedBorderColor = palette.primary
                        )
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showGroupDialog = true },
                    border = BorderStroke(1.dp, palette.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.onBackground)
                ) { Text("Добавить группу") }
                OutlinedButton(
                    onClick = { showDeviceDialog = true },
                    enabled = state.selectedGroupId != null,
                    border = BorderStroke(1.dp, palette.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.onBackground)
                ) { Text("Добавить устройство") }
            }
            Text("Устройства", style = MaterialTheme.typography.titleMedium, color = palette.textSection)
            if (state.isLoading) CircularProgressIndicator(color = palette.accentLight)
            if (state.groups.isEmpty() && !state.isLoading) Text("Групп пока нет. Создайте группу, чтобы добавить устройство.", color = palette.textMuted)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(state.devices, key = { it.id }) { device ->
                    Card(
                        onClick = {
                            context.startActivity(
                                Intent(context, TasksActivity::class.java).apply {
                                    putExtra(TasksActivity.EXTRA_DEVICE_ID, device.id)
                                    putExtra(TasksActivity.EXTRA_DEVICE_NAME, device.name)
                                }
                            )
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.card),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(deviceIconRes(device.properties)),
                                    contentDescription = null,
                                    tint = palette.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(device.name, style = MaterialTheme.typography.titleMedium, color = palette.cardText, modifier = Modifier.weight(1f))
                                TextButton(onClick = { vm.deleteDevice(device.id) }, colors = ButtonDefaults.textButtonColors(contentColor = palette.danger)) { Text("Удалить") }
                            }
                            Text("ID: ${device.homieDeviceId}", style = MaterialTheme.typography.bodySmall, color = palette.cardSubtext)
                            val temperature = (liveTemperature[device.id] ?: device.properties.optString("temperature")).takeIf { it.isNotBlank() }
                            Text(
                                if (temperature != null) "Температура: $temperature °C" else "Ожидаем данные устройства",
                                color = if (temperature != null) palette.primaryDark else palette.cardSubtext
                            )
                        }
                    }
                }
            }
        }
    }
    if (state.addingDevice) AddingChipAnimation()
    if (state.creatingGroup) GroupCreatedAnimation()
    if (showGroupDialog) AlertDialog(
        onDismissRequest = { showGroupDialog = false },
        title = { Text("Новая группа") },
        text = { OutlinedTextField(groupName, { groupName = it }, label = { Text("Название") }, singleLine = true) },
        confirmButton = { TextButton(onClick = { if (groupName.isNotBlank()) { vm.createGroup(groupName); groupName = ""; showGroupDialog = false } }) { Text("Создать") } },
        dismissButton = { TextButton(onClick = { showGroupDialog = false }) { Text("Отмена") } }
    )
    if (showDeviceDialog) AlertDialog(
        onDismissRequest = { showDeviceDialog = false },
        title = { Text("Добавить устройство") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(deviceName, { deviceName = it }, label = { Text("Название") }, singleLine = true)
            OutlinedTextField(homieId, { homieId = it }, label = { Text("Homie device ID") }, singleLine = true)
        } },
        confirmButton = { TextButton(onClick = { if (deviceName.isNotBlank() && homieId.matches(Regex("[A-Za-z0-9_-]{1,64}"))) { vm.addDevice(deviceName, homieId); deviceName = ""; homieId = ""; showDeviceDialog = false } }) { Text("Добавить") } },
        dismissButton = { TextButton(onClick = { showDeviceDialog = false }) { Text("Отмена") } }
    )
}

/** Выбирает иконку устройства по его свойствам (homie-протокол).
 *  Каждое свойство — датчик/исполнительный орган, по имени которого определяем тип. */
private fun deviceIconRes(properties: JSONObject): Int {
    val keys = properties.keys().asSequence().map { it.lowercase() }.toList()
    return when {
        keys.any { it.contains("humid") || it.contains("moist") } -> R.drawable.ic_humidity
        keys.any { it.contains("temp") } -> R.drawable.ic_thermometer
        keys.any { it.contains("light") || it.contains("lumin") } -> R.drawable.ic_lightbulb
        keys.any { it.contains("switch") || it.contains("power") || it.contains("plug") } -> R.drawable.ic_switch
        else -> R.drawable.ic_device
    }
}

private class SmartHomeViewModelFactory(
    private val repository: HomeRepository,
    private val session: SessionStore,
    private val events: DeviceEvents
) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = SmartHomeViewModel(repository, session, events) as T
}
