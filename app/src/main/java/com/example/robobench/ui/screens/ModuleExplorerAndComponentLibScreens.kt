package com.example.robobench.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.robobench.data.catalog.ComponentAndBoardCatalog
import com.example.robobench.data.catalog.ModuleAnimationKind
import com.example.robobench.domain.engine.CompatibilityEngine
import com.example.robobench.domain.engine.CompatibilityStatus
import com.example.robobench.domain.engine.RoboticsEngine
import com.example.robobench.ui.components.BenchPanelCard
import com.example.robobench.ui.components.CrispOutlinedPillButton
import com.example.robobench.ui.components.FidelityBadge
import com.example.robobench.ui.components.TelemetryMetricBox
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.TraceChannelA
import com.example.ui.theme.TraceChannelB
import com.example.ui.theme.TraceChannelC
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

@Composable
fun ModuleExplorerListScreen(
    onNavigate: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCat by rememberSaveable { mutableStateOf("All") }
    val categories = listOf("All") + ComponentAndBoardCatalog.modules.map { it.category }.distinct()
    val filtered = ComponentAndBoardCatalog.modules.filter { m ->
        (selectedCat == "All" || m.category == selectedCat) &&
            (query.isBlank() || m.name.contains(query, ignoreCase = true) || m.shortTag.contains(query, ignoreCase = true))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("module_explorer_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            com.example.robobench.ui.components.ModernSectionHeader(
                title = "Module Explorer",
                subtitle = "Animated internals, verified pinouts & live experiments",
                accent = com.example.ui.theme.PhosphorCyan
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search MOSFET, HC-SR04, MPU6050, L298N…") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { c ->
                    FilterChip(
                        selected = selectedCat == c,
                        onClick = { selectedCat = c },
                        shape = androidx.compose.foundation.shape.CircleShape,
                        label = { Text(c) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { mod ->
            BenchPanelCard(accentColor = com.example.ui.theme.PhosphorCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FidelityBadge(mod.category, com.example.ui.theme.PhosphorCyan)
                    Text(mod.shortTag, style = MaterialTheme.typography.labelSmall, color = com.example.ui.theme.BenchAmber)
                }
                Text(mod.name, style = MaterialTheme.typography.titleLarge)
                Text(mod.introduction, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(
                    onClick = { onNavigate("module/${mod.id}") },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    modifier = Modifier.fillMaxWidth().testTag("open_module_${mod.id}")
                ) { Text("Inspect & Experiment →") }
            }
        }
    }
}

@Composable
fun ModuleDetailScreen(
    moduleId: String,
    onNavigate: (String) -> Unit
) {
    val mod = remember(moduleId) { ComponentAndBoardCatalog.findModule(moduleId) }
    var expParam1 by rememberSaveable(moduleId) { mutableFloatStateOf(50f) }
    var expParam2 by rememberSaveable(moduleId) { mutableFloatStateOf(20f) }
    var animTick by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(moduleId) {
        while (true) {
            delay(40L)
            animTick = (animTick + 0.08f) % (2f * PI.toFloat())
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("module_detail_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BenchPanelCard(accentColor = MaterialTheme.colorScheme.primary) {
                FidelityBadge(mod.category, MaterialTheme.colorScheme.primary)
                Text(mod.name, style = MaterialTheme.typography.headlineSmall)
                Text(mod.introduction, style = MaterialTheme.typography.bodyLarge)
                Text("Working Principle", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                Text(mod.workingPrinciple, style = MaterialTheme.typography.bodyMedium)
            }
        }

        // Interactive Module Experiment + Live Animation
        item {
            BenchPanelCard(accentColor = MaterialTheme.colorScheme.secondary) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Interactive Experiment",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    CrispOutlinedPillButton(text = "Reset", onClick = { expParam1 = 50f; expParam2 = 20f })
                }

                val primaryCol = MaterialTheme.colorScheme.primary
                val secondaryCol = MaterialTheme.colorScheme.secondary
                val tertiaryCol = MaterialTheme.colorScheme.tertiary

                when (mod.animationKind) {
                    ModuleAnimationKind.HC_SR04 -> {
                        val distCm = expParam1.coerceIn(5f, 250f)
                        val echoUs = (2.0 * distCm) / 0.0343
                        Canvas(
                            modifier = Modifier.fillMaxWidth().height(120.dp)
                                .clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.background)
                        ) {
                            val startX = 48f
                            val targetX = startX + (distCm / 250f) * (size.width - 100f)
                            val cy = size.height / 2f
                            drawRect(primaryCol, Offset(14f, cy - 26f), androidx.compose.ui.geometry.Size(34f, 52f))
                            drawRect(secondaryCol, Offset(targetX, cy - 34f), androidx.compose.ui.geometry.Size(14f, 68f))
                            val waveFrac = (animTick / (2f * PI.toFloat()))
                            val pulseX = startX + (targetX - startX) * waveFrac
                            drawCircle(tertiaryCol, radius = 10f, center = Offset(pulseX, cy - 10f), style = Stroke(3f))
                            val echoX = targetX - (targetX - startX) * waveFrac
                            drawCircle(primaryCol, radius = 10f, center = Offset(echoX, cy + 10f), style = Stroke(3f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TelemetryMetricBox("Target Distance", "${distCm.toInt()} cm", TraceChannelA, Modifier.weight(1f))
                            TelemetryMetricBox("ECHO Duration", "${echoUs.toInt()} µs", TraceChannelB, Modifier.weight(1f))
                        }
                        Slider(value = expParam1, onValueChange = { expParam1 = it }, valueRange = 5f..250f)
                    }
                    ModuleAnimationKind.MPU6050 -> {
                        val pitch = (expParam1 - 50f) * 1.4f
                        val roll = (expParam2 - 50f) * 1.4f
                        val q = RoboticsEngine.eulerToQuaternion(roll.toDouble(), pitch.toDouble(), 0.0)
                        val ax = sin(Math.toRadians(pitch.toDouble())) * 9.81
                        val ay = sin(Math.toRadians(roll.toDouble())) * 9.81
                        Canvas(
                            modifier = Modifier.fillMaxWidth().height(130.dp)
                                .clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.background)
                        ) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val pRad = Math.toRadians(pitch.toDouble()).toFloat()
                            val rRad = Math.toRadians(roll.toDouble()).toFloat()
                            val dx = cos(rRad) * 60f
                            val dy = sin(rRad) * 35f + sin(pRad) * 28f
                            drawLine(primaryCol, Offset(cx - dx, cy - dy), Offset(cx + dx, cy + dy), 8f)
                            drawLine(secondaryCol, Offset(cx, cy), Offset(cx + sin(pRad) * 50f, cy - cos(pRad) * 45f), 5f)
                            drawCircle(tertiaryCol, 8f, Offset(cx, cy))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TelemetryMetricBox("Pitch / Roll", "${pitch.toInt()}° / ${roll.toInt()}°", TraceChannelA, Modifier.weight(1f))
                            TelemetryMetricBox("Accel X / Y", String.format("%.1f / %.1f", ax, ay), TraceChannelB, Modifier.weight(1f))
                        }
                        Text("Quaternion: w=${String.format("%.2f", q.w)}, x=${String.format("%.2f", q.x)}, y=${String.format("%.2f", q.y)}, z=${String.format("%.2f", q.z)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Pitch Tilt", style = MaterialTheme.typography.labelSmall)
                        Slider(value = expParam1, onValueChange = { expParam1 = it }, valueRange = 0f..100f)
                        Text("Roll Tilt", style = MaterialTheme.typography.labelSmall)
                        Slider(value = expParam2, onValueChange = { expParam2 = it }, valueRange = 0f..100f)
                    }
                    ModuleAnimationKind.DC_MOTOR, ModuleAnimationKind.SERVO -> {
                        val isServo = mod.animationKind == ModuleAnimationKind.SERVO
                        val angleRad = if (isServo) Math.toRadians((expParam1 * 1.8).coerceIn(0.0, 180.0)).toFloat() else animTick * (expParam1 / 25f)
                        Canvas(
                            modifier = Modifier.fillMaxWidth().height(120.dp)
                                .clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.background)
                        ) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            drawCircle(primaryCol, 44f, Offset(cx, cy), style = Stroke(4f))
                            drawLine(
                                secondaryCol,
                                Offset(cx, cy),
                                Offset(cx + cos(angleRad) * 40f, cy - sin(angleRad) * 40f),
                                strokeWidth = 7f
                            )
                            drawCircle(tertiaryCol, 7f, Offset(cx, cy))
                        }
                        if (isServo) {
                            val deg = (expParam1 * 1.8f).coerceIn(0f, 180f)
                            val pulseMs = 1.0f + (deg / 180f)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TelemetryMetricBox("Target Angle", "${deg.toInt()}°", TraceChannelA, Modifier.weight(1f))
                                TelemetryMetricBox("50Hz Pulse", String.format("%.2f ms", pulseMs), TraceChannelB, Modifier.weight(1f))
                            }
                        } else {
                            val rpm = (expParam1 * 2.4f).toInt()
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TelemetryMetricBox("PWM Duty", "${expParam1.toInt()}%", TraceChannelA, Modifier.weight(1f))
                                TelemetryMetricBox("Shaft RPM", "$rpm RPM", TraceChannelC, Modifier.weight(1f))
                            }
                        }
                        Slider(value = expParam1, onValueChange = { expParam1 = it }, valueRange = 0f..100f)
                    }
                    ModuleAnimationKind.LDR -> {
                        val lux = (expParam1 * 4f).coerceAtLeast(1f)
                        val rLdrK = (500.0 / lux.toDouble().pow(0.85))
                        val vOut = 5.0 * rLdrK / (10.0 + rLdrK)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TelemetryMetricBox("Ambient Lux", "${lux.toInt()} lx", TraceChannelB, Modifier.weight(1f))
                            TelemetryMetricBox("R_LDR", String.format("%.1f kΩ", rLdrK), TraceChannelA, Modifier.weight(1f))
                            TelemetryMetricBox("Divider V", String.format("%.2f V", vOut), TraceChannelC, Modifier.weight(1f))
                        }
                        Slider(value = expParam1, onValueChange = { expParam1 = it }, valueRange = 1f..100f)
                    }
                    else -> {
                        val vGate = expParam1 / 10f
                        val conducting = vGate >= 2.0f
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TelemetryMetricBox("Control Input", String.format("%.1f V", vGate), TraceChannelA, Modifier.weight(1f))
                            TelemetryMetricBox("Operating State", if (conducting) "ACTIVE / ON" else "CUTOFF / OFF", if (conducting) TraceChannelC else TraceChannelB, Modifier.weight(1f))
                        }
                        Slider(value = expParam1, onValueChange = { expParam1 = it }, valueRange = 0f..100f)
                    }
                }
            }
        }

        item {
            BenchPanelCard {
                Text("Pinout & Operating Specifications", style = MaterialTheme.typography.titleMedium)
                mod.pinout.forEach { (pin, desc) ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(pin, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(0.32f))
                        Text(desc, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.68f))
                    }
                }
                Spacer(Modifier.height(4.dp))
                mod.operatingSpecs.forEach { (k, v) ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(k, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                        Text(v, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        item {
            BenchPanelCard {
                Text("Wiring, Code & Common Mistakes", style = MaterialTheme.typography.titleMedium)
                Text("Example Wiring: ${mod.exampleWiring}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Text(mod.exampleCode, style = MonoCodeStyle, modifier = Modifier.padding(10.dp))
                }
                Text("Common Mistakes:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                mod.commonMistakes.forEach { m -> Text("• $m", style = MaterialTheme.typography.bodySmall) }
                Text("Reference Datasheet: ${mod.datasheetRef}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CrispOutlinedPillButton(text = "Lesson", onClick = { onNavigate("lesson/${mod.relatedLessonId}") }, modifier = Modifier.weight(1f))
                    CrispOutlinedPillButton(text = "Calculators", onClick = { onNavigate("electronics_lab") }, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun ComponentLibraryAndCompatibilityScreen(
    onNavigate: (String) -> Unit
) {
    val allSpecs = ComponentAndBoardCatalog.compatibilitySpecs
    var selectedIds by rememberSaveable { mutableStateOf(listOf("esp32_spec", "hc_sr04")) }
    val selectedSpecs = allSpecs.filter { it.id in selectedIds }
    val report = remember(selectedIds) { CompatibilityEngine.checkCompatibility(selectedSpecs) }

    val statusColor = when (report.status) {
        CompatibilityStatus.VERIFIED_COMPATIBLE -> MaterialTheme.colorScheme.tertiary
        CompatibilityStatus.COMPATIBLE_WITH_CONDITIONS -> MaterialTheme.colorScheme.secondary
        CompatibilityStatus.INCOMPATIBLE -> MaterialTheme.colorScheme.error
        CompatibilityStatus.NEEDS_MORE_INFO -> MaterialTheme.colorScheme.primary
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("component_library_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Component Library & Compatibility Checker", style = MaterialTheme.typography.headlineSmall)
            Text("Select two or more hardware components below to verify voltage rails, 3.3 V / 5 V logic safety, motor driver stages, and current limits.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        item {
            BenchPanelCard(accentColor = statusColor) {
                FidelityBadge(report.status.label, statusColor)
                Text(report.summary, style = MaterialTheme.typography.bodyLarge)
                report.checks.forEach { (title, detail) ->
                    Text("• $title: $detail", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (selectedIds.isNotEmpty()) {
                    CrispOutlinedPillButton(text = "Clear Selection", onClick = { selectedIds = emptyList() })
                }
            }
        }

        items(allSpecs, key = { it.id }) { spec ->
            val checked = spec.id in selectedIds
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedIds = if (checked) selectedIds - spec.id else selectedIds + spec.id
                    }
                    .testTag("compat_item_${spec.id}"),
                shape = RoundedCornerShape(14.dp),
                color = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(spec.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${spec.category} · Supply ${spec.supplyMinV}–${spec.supplyMaxV}V · Logic ${spec.logicVoltageV?.let { "${it}V" } ?: "N/A"} · ${spec.maxCurrentDrawMa.toInt()} mA",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.padding(4.dp))
                    Text(if (checked) "Selected ✓" else "+ Check", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false)
                }
            }
        }

        item {
            CrispOutlinedPillButton(
                text = "Open Module Explorer",
                onClick = { onNavigate("module_explorer") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
