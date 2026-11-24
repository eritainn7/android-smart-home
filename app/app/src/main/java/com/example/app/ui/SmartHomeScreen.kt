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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.json.JSONObject
import com.example.app.R
import com.example.app.data.DeviceEvents
import com.example.app.data.HomeRepository
import com.example.app.data.SessionStore
import com.example.app.ui.anims.AddingChipAnimation
import com.example.app.ui.anims.GroupCreatedAnimation
import com.example.app.ui.themes.AppColors
import com.example.app.viewmodels.SmartHomeViewModel

@Composable
fun SmartHomeScreen(repository: HomeRepository, session: SessionStore, deviceEvents: DeviceEvents, onLogout: () -> Unit) {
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
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(AppColors.Gradient)),
        containerColor = Color.Transparent
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text("Мой дом", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text("Управление устройствами", style = MaterialTheme.typography.bodyMedium, color = AppColors.TextMuted)
                }
                TextButton(onClick = onLogout, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) { Text("Выйти") }
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error); TextButton(onClick = vm::dismissMessages, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) { Text("Закрыть") } }
            state.info?.let { Text(it, color = AppColors.LightTeal); TextButton(onClick = vm::dismissMessages, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) { Text("Ок") } }
            Text("Группы", style = MaterialTheme.typography.titleMedium, color = AppColors.TextSection)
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
                            containerColor = Color(0x1AFFFFFF),
                            labelColor = AppColors.TextMuted,
                            iconColor = AppColors.TextMuted,
                            selectedContainerColor = AppColors.Primary,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = group.id == state.selectedGroupId,
                            borderColor = AppColors.Primary,
                            selectedBorderColor = AppColors.Primary
                        )
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showGroupDialog = true },
                    border = BorderStroke(1.dp, AppColors.Primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) { Text("Добавить группу") }
                OutlinedButton(
                    onClick = { showDeviceDialog = true },
                    enabled = state.selectedGroupId != null,
                    border = BorderStroke(1.dp, AppColors.Primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) { Text("Добавить устройство") }
            }
            Text("Устройства", style = MaterialTheme.typography.titleMedium, color = AppColors.TextSection)
            if (state.isLoading) CircularProgressIndicator(color = AppColors.LightTeal)
            if (state.groups.isEmpty() && !state.isLoading) Text("Групп пока нет. Создайте группу, чтобы добавить устройство.", color = AppColors.TextMuted)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(state.devices, key = { it.id }) { device ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.CardWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(deviceIconRes(device.properties)),
                                    contentDescription = null,
                                    tint = AppColors.Primary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(device.name, style = MaterialTheme.typography.titleMedium, color = AppColors.CardText, modifier = Modifier.weight(1f))
                                TextButton(onClick = { vm.deleteDevice(device.id) }, colors = ButtonDefaults.textButtonColors(contentColor = AppColors.Danger)) { Text("Удалить") }
                            }
                            Text("ID: ${device.homieDeviceId}", style = MaterialTheme.typography.bodySmall, color = AppColors.CardSubtext)
                            val temperature = (liveTemperature[device.id] ?: device.properties.optString("temperature")).takeIf { it.isNotBlank() }
                            Text(
                                if (temperature != null) "Температура: $temperature °C" else "Ожидаем данные устройства",
                                color = if (temperature != null) AppColors.PrimaryDark else AppColors.CardSubtext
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

/** Полноэкранная анимация после создания группы: робот наклоняет корпус вправо
 *  на 45° и машет правой рукой, затем возвращается в исходную позицию (~3 с). */
@Composable
private fun GroupCreatedAnimation() {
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

/** Робот, собранный из Composable-фигур. bodyTilt — наклон всего корпуса (°), armWave — взмах правой руки (°). */
@Composable
private fun DancingRobot(bodyTilt: Float, armWave: Float) {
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

/** Полноэкранная анимация «микросхема с мигающими светодиодами»,
 *  показывается, пока устройство добавляется (+ немного сверху — пауза в ViewModel). */
@Composable
private fun AddingChipAnimation() {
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

/** Один мигающий светодиод. phase задаёт фазу мигания, чтобы LED мигали несинхронно. */
@Composable
private fun LedDot(phase: Float, size: Dp, color: Color, modifier: Modifier) {
    val transition = rememberInfiniteTransition(label = "led")
    val alpha by transition.animateFloat(
        initialValue = phase,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "ledAlpha"
    )
    Box(modifier.size(size).background(color.copy(alpha = alpha), CircleShape))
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
