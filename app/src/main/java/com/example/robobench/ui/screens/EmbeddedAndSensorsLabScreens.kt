package com.example.robobench.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.robobench.data.catalog.ComponentAndBoardCatalog
import com.example.robobench.domain.engine.ProtocolEngine
import com.example.robobench.domain.engine.ProtocolKind
import com.example.robobench.ui.RoboBenchViewModel
import com.example.robobench.ui.components.BenchPanelCard
import com.example.robobench.ui.components.CrispOutlinedPillButton
import com.example.robobench.ui.components.CrispPillButton
import com.example.robobench.ui.components.FidelityBadge
import com.example.robobench.ui.components.OscilloscopePlot
import com.example.robobench.ui.components.PlotSeries
import com.example.robobench.ui.components.TelemetryMetricBox
import com.example.ui.theme.MonoMetricStyle
import com.example.ui.theme.TraceChannelA
import com.example.ui.theme.TraceChannelB
import com.example.ui.theme.TraceChannelC
import com.example.ui.theme.TraceChannelD

@Composable
fun EmbeddedSystemsLabScreen(
    onNavigate: (String) -> Unit
) {
    var selectedBoardId by rememberSaveable { mutableStateOf(ComponentAndBoardCatalog.boards.first().id) }
    var capFilter by rememberSaveable { mutableStateOf("ALL") }
    var selectedPinNumber by rememberSaveable { mutableStateOf<String?>(null) }

    // Protocol visualizer state
    var protocolKind by rememberSaveable { mutableStateOf(ProtocolKind.I2C) }
    var payloadByte by rememberSaveable { mutableIntStateOf(0xA5) }
    var i2cAddr by rememberSaveable { mutableIntStateOf(0x68) }
    var spiMode by rememberSaveable { mutableIntStateOf(0) }
    var uartBaud by rememberSaveable { mutableIntStateOf(115200) }

    val board = ComponentAndBoardCatalog.boards.firstOrNull { it.id == selectedBoardId } ?: ComponentAndBoardCatalog.boards.first()
    val leftPins = board.pins.filter { it.side == "LEFT" }
    val rightPins = board.pins.filter { it.side == "RIGHT" }
    val activePin = board.pins.firstOrNull { it.number == selectedPinNumber } ?: board.pins.first()

    val protocolFrame = remember(protocolKind, payloadByte, i2cAddr, spiMode, uartBaud) {
        when (protocolKind) {
            ProtocolKind.UART -> ProtocolEngine.buildUartFrame(payloadByte, uartBaud)
            ProtocolKind.I2C -> ProtocolEngine.buildI2cFrame(i2cAddr, payloadByte, isRead = false)
            ProtocolKind.SPI -> ProtocolEngine.buildSpiFrame(payloadByte, spiMode)
            ProtocolKind.CAN -> ProtocolEngine.buildCanFrame(0x123, payloadByte)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("embedded_lab_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Microcontroller Pinout Explorer", style = MaterialTheme.typography.headlineSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ComponentAndBoardCatalog.boards) { b ->
                    FilterChip(
                        selected = b.id == selectedBoardId,
                        onClick = { selectedBoardId = b.id; selectedPinNumber = null },
                        label = { Text(b.name) },
                        modifier = Modifier.testTag("board_chip_${b.id}")
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("ALL", "ADC", "PWM", "UART", "SPI", "I2C", "INT")) { cap ->
                    FilterChip(
                        selected = capFilter == cap,
                        onClick = { capFilter = cap },
                        label = { Text(cap) }
                    )
                }
            }
        }

        // Interactive Board Pinout Diagram
        item {
            BenchPanelCard(accentColor = MaterialTheme.colorScheme.primary) {
                Text("${board.name} · ${board.chip}", style = MaterialTheme.typography.titleMedium)
                Text("${board.clockMhz}  ·  Logic: ${board.logicVoltage}  ·  ${board.flashRam}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                Text(board.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        leftPins.forEach { pin ->
                            val matches = capFilter == "ALL" || capFilter in pin.capabilities
                            val isSel = pin.number == activePin.number
                            PinTile(pin.number, pin.name, matches, isSel) { selectedPinNumber = pin.number }
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        rightPins.forEach { pin ->
                            val matches = capFilter == "ALL" || capFilter in pin.capabilities
                            val isSel = pin.number == activePin.number
                            PinTile(pin.number, pin.name, matches, isSel) { selectedPinNumber = pin.number }
                        }
                    }
                }

                // Selected Pin Inspector
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Pin ${activePin.number} — ${activePin.name}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text("Voltage Limit: ${activePin.voltageLimit}  ·  Functions: ${activePin.capabilities.joinToString(", ")}", style = MaterialTheme.typography.labelMedium)
                        Text(activePin.notes, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Communication Protocol Timing Visualizer
        item {
            BenchPanelCard(accentColor = MaterialTheme.colorScheme.secondary) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Protocol Timing",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    FidelityBadge("Bit-Accurate", MaterialTheme.colorScheme.tertiary)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ProtocolKind.entries) { pk ->
                        FilterChip(
                            selected = protocolKind == pk,
                            onClick = { protocolKind = pk },
                            label = { Text(pk.label, maxLines = 1, softWrap = false) },
                            modifier = Modifier.testTag("proto_chip_${pk.name.lowercase()}")
                        )
                    }
                }
                Text(protocolFrame.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Text(protocolFrame.bitTimingSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                // Digital Logic Analyzer Waveform Canvas
                val channelColors = listOf(TraceChannelA, TraceChannelB, TraceChannelC, TraceChannelD)
                val gridCol = MaterialTheme.colorScheme.outlineVariant
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    protocolFrame.channels.forEachIndexed { cIdx, ch ->
                        val col = channelColors[cIdx % channelColors.size]
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(ch.name, style = MaterialTheme.typography.labelSmall, color = col)
                            if (ch.annotations.isNotEmpty()) {
                                Text(
                                    ch.annotations.take(6).joinToString(" · ") { it.second },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Canvas(modifier = Modifier.fillMaxWidth().height(42.dp)) {
                            val n = ch.levels.size.coerceAtLeast(2)
                            val dx = size.width / n
                            val hiY = 8f
                            val loY = size.height - 8f
                            drawLine(gridCol, Offset(0f, loY), Offset(size.width, loY), 1f)
                            val path = Path()
                            ch.levels.forEachIndexed { idx, lvl ->
                                val x = idx * dx
                                val y = if (lvl == 1) hiY else loY
                                if (idx == 0) {
                                    path.moveTo(x, y)
                                } else {
                                    val prevY = if (ch.levels[idx - 1] == 1) hiY else loY
                                    path.lineTo(x, prevY)
                                    path.lineTo(x, y)
                                }
                                path.lineTo(x + dx, y)
                            }
                            drawPath(path, color = col, style = Stroke(width = 3.2f))
                        }
                    }
                }

                Text("Payload Byte: 0x${payloadByte.toString(16).uppercase().padStart(2, '0')} ($payloadByte)", style = MaterialTheme.typography.labelSmall)
                Slider(value = payloadByte.toFloat(), onValueChange = { payloadByte = it.toInt() }, valueRange = 0f..255f)

                when (protocolKind) {
                    ProtocolKind.UART -> {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf(9600, 38400, 57600, 115200)) { b ->
                                FilterChip(selected = uartBaud == b, onClick = { uartBaud = b }, label = { Text("$b bps") })
                            }
                        }
                    }
                    ProtocolKind.I2C -> {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf(0x68 to "MPU6050 (0x68)", 0x3C to "OLED (0x3C)", 0x76 to "BME280 (0x76)")) { (addr, lbl) ->
                                FilterChip(selected = i2cAddr == addr, onClick = { i2cAddr = addr }, label = { Text(lbl) })
                            }
                        }
                    }
                    ProtocolKind.SPI -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (0..3).forEach { m ->
                                FilterChip(selected = spiMode == m, onClick = { spiMode = m }, label = { Text("Mode $m") })
                            }
                        }
                    }
                    ProtocolKind.CAN -> Unit
                }

                Text(protocolFrame.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CrispOutlinedPillButton(text = "ADC & PWM", onClick = { onNavigate("electronics_lab") }, modifier = Modifier.weight(1f))
                    CrispOutlinedPillButton(text = "Firmware", onClick = { onNavigate("programming_studio") }, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PinTile(
    number: String,
    name: String,
    highlighted: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("pin_tile_$number"),
        shape = RoundedCornerShape(10.dp),
        color = when {
            selected -> MaterialTheme.colorScheme.primary
            highlighted -> MaterialTheme.colorScheme.surfaceVariant
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
        },
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                number,
                style = MonoMetricStyle.copy(fontWeight = FontWeight.Bold),
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                maxLines = 1,
                softWrap = false
            )
            Text(
                name,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = if (highlighted) 1f else 0.45f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SensorsAndActuatorsLabScreen(
    vm: RoboBenchViewModel,
    onNavigate: (String) -> Unit
) {
    val rows by vm.sensorCsvData.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var newT by rememberSaveable { mutableStateOf("8.0") }
    var newCh1 by rememberSaveable { mutableStateOf("31.0") }
    var newCh2 by rememberSaveable { mutableStateOf("12.2") }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    // Zero-permission Storage Access Framework CSV Import & Export
    val openCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val text = runCatching { context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } }.getOrNull()
            if (text != null && vm.loadSensorCsv(text)) {
                statusMsg = "Imported CSV sensor stream successfully."
            } else {
                statusMsg = "Could not parse CSV (expected numeric columns: time,ch1,ch2)."
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            val csv = buildString {
                appendLine("time_s,channel_1,channel_2")
                rows.forEach { r -> appendLine(r.joinToString(",")) }
            }
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(csv) }
                statusMsg = "Exported ${rows.size} rows to CSV."
            }.onFailure { statusMsg = "Export failed: ${it.localizedMessage}" }
        }
    }

    val ch1Pts = rows.mapNotNull { r -> if (r.size >= 2) r[0] to r[1] else null }
    val ch2Pts = rows.mapNotNull { r -> if (r.size >= 3) r[0] to r[2] else null }
    val ch1Mean = ch1Pts.map { it.second }.average().takeIf { !it.isNaN() } ?: 0.0
    val ch1Peak = ch1Pts.maxOfOrNull { it.second } ?: 0.0
    val ch2Peak = ch2Pts.maxOfOrNull { it.second } ?: 0.0

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("sensors_lab_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BenchPanelCard(accentColor = MaterialTheme.colorScheme.primary) {
                Text("Sensor Data Playground", style = MaterialTheme.typography.headlineSmall)
                Text("Plot multi-channel telemetry, append live readings, or import/export CSV files via Android SAF (zero storage permissions needed).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OscilloscopePlot(
                    series = buildList {
                        if (ch1Pts.size >= 2) add(PlotSeries("CH1 (Temp/Accel)", TraceChannelA, ch1Pts))
                        if (ch2Pts.size >= 2) add(PlotSeries("CH2 (Rate/Current)", TraceChannelB, ch2Pts))
                    },
                    xLabel = "Time (s)",
                    yLabel = "Sensor Channels"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TelemetryMetricBox("Samples", "${rows.size}", TraceChannelA, Modifier.weight(1f))
                    TelemetryMetricBox("CH1 Mean", String.format("%.2f", ch1Mean), TraceChannelC, Modifier.weight(1f))
                    TelemetryMetricBox("CH1 / CH2 Peak", "${String.format("%.1f", ch1Peak)} / ${String.format("%.1f", ch2Peak)}", TraceChannelB, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CrispOutlinedPillButton(text = "Import CSV", onClick = { openCsvLauncher.launch(arrayOf("text/*", "text/csv")) }, modifier = Modifier.weight(1f))
                    CrispOutlinedPillButton(text = "Export CSV", onClick = { exportCsvLauncher.launch("robobench_telemetry.csv") }, modifier = Modifier.weight(1f))
                }
                statusMsg?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary) }
            }
        }

        item {
            BenchPanelCard {
                Text("Append Data Point", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newT, onValueChange = { newT = it }, label = { Text("t (s)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = newCh1, onValueChange = { newCh1 = it }, label = { Text("CH1") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = newCh2, onValueChange = { newCh2 = it }, label = { Text("CH2") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                CrispPillButton(
                    text = "+ Plot Sample",
                    onClick = {
                        val t = newT.toDoubleOrNull() ?: return@CrispPillButton
                        val c1 = newCh1.toDoubleOrNull() ?: return@CrispPillButton
                        val c2 = newCh2.toDoubleOrNull() ?: return@CrispPillButton
                        vm.appendSensorDataPoint(t, c1, c2)
                        newT = String.format("%.1f", t + 1.0)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("append_sensor_point_btn")
                )
            }
        }

        item {
            BenchPanelCard {
                Text("Interactive Sensor & Actuator Modules", style = MaterialTheme.typography.titleMedium)
                val shortcuts = listOf(
                    "MPU6050 6-Axis IMU Visualizer" to "module/mpu6050",
                    "HC-SR04 Ultrasonic ToF" to "module/hc_sr04",
                    "12V Geared DC Motor + Encoder" to "module/dc_motor",
                    "SG90 / MG996R Servo PWM" to "module/servo_motor",
                    "L298N H-Bridge Motor Driver" to "module/l298n",
                    "Encoder RPM & Motor Calculators" to "electronics_lab"
                )
                shortcuts.forEach { (title, route) ->
                    CrispOutlinedPillButton(text = title, onClick = { onNavigate(route) }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
