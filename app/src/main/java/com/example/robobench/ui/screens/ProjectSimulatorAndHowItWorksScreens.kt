package com.example.robobench.ui.screens

import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.robobench.data.catalog.ProjectAndCodeCatalog
import com.example.robobench.data.local.ProjectEntity
import com.example.robobench.domain.engine.RoboticsEngine
import com.example.robobench.domain.engine.WireSignalKind
import com.example.robobench.ui.RoboBenchViewModel
import com.example.robobench.ui.components.BenchPanelCard
import com.example.robobench.ui.components.CrispOutlinedPillButton
import com.example.robobench.ui.components.CrispPillButton
import com.example.robobench.ui.components.FidelityBadge
import com.example.robobench.ui.components.ModernSectionHeader
import com.example.robobench.ui.components.OscilloscopePlot
import com.example.robobench.ui.components.PlotSeries
import com.example.robobench.ui.components.TelemetryMetricBox
import com.example.ui.theme.BenchAmber
import com.example.ui.theme.CrispIce
import com.example.ui.theme.InstrumentDarkBg
import com.example.ui.theme.InstrumentDarkSurface
import com.example.ui.theme.InstrumentGridLine
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoMetricStyle
import com.example.ui.theme.PhosphorCyan
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.TraceChannelA
import com.example.ui.theme.TraceChannelB
import com.example.ui.theme.TraceChannelC
import com.example.ui.theme.WireAnalogColor
import com.example.ui.theme.WireDataColor
import com.example.ui.theme.WireDigitalColor
import com.example.ui.theme.WireGroundColor
import com.example.ui.theme.WirePowerColor
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

@Composable
fun ProjectSimulatorLibraryScreen(
    onNavigate: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCat by rememberSaveable { mutableStateOf("All") }
    val cats = listOf("All") + ProjectAndCodeCatalog.projects.map { it.category }.distinct()
    val filtered = ProjectAndCodeCatalog.projects.filter { p ->
        (selectedCat == "All" || p.category == selectedCat) &&
            (query.isBlank() || p.title.contains(query, ignoreCase = true) || p.overview.contains(query, ignoreCase = true))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("project_sim_library_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ModernSectionHeader(
                title = "Project Simulator",
                subtitle = "Live interactive hardware animations & telemetry",
                accent = BenchAmber
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search LED, RC, Op-Amp, PWM Motor, Ultrasonic…") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cats) { cat ->
                    FilterChip(
                        selected = selectedCat == cat,
                        onClick = { selectedCat = cat },
                        shape = CircleShape,
                        label = { Text(cat, maxLines = 1, softWrap = false) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { proj ->
            BenchPanelCard(accentColor = BenchAmber) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    FidelityBadge("${proj.category} · ${proj.difficulty.label}", PhosphorCyan)
                    Text("~$${String.format("%.2f", proj.estimatedCostUsd)}", style = MonoMetricStyle, color = BenchAmber)
                }
                Text(proj.title, style = MaterialTheme.typography.titleLarge)
                Text(proj.overview, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FidelityBadge(proj.fidelityBadge, SignalEmerald)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CrispPillButton(
                        text = "Simulate",
                        onClick = { onNavigate("project_sim/${proj.id}") },
                        modifier = Modifier.weight(1f).testTag("open_sim_${proj.id}")
                    )
                    CrispOutlinedPillButton(
                        text = "How It Works",
                        onClick = { onNavigate("how_it_works/${proj.id}") },
                        modifier = Modifier.weight(1f).testTag("open_hiw_${proj.id}")
                    )
                }
            }
        }
    }
}

@Composable
fun ProjectSimulatorDetailScreen(
    projectId: String,
    vm: RoboBenchViewModel,
    onNavigate: (String) -> Unit
) {
    val project = remember(projectId) { ProjectAndCodeCatalog.findProject(projectId) }
    val allParams by vm.simParams.collectAsStateWithLifecycle()
    val savedMap = allParams[projectId].orEmpty()

    var isRunning by rememberSaveable(projectId) { mutableStateOf(true) }
    var simSpeed by rememberSaveable(projectId) { mutableFloatStateOf(1.0f) }
    var animTimeSec by remember(projectId) { mutableFloatStateOf(0f) }
    var savedMsg by remember { mutableStateOf<String?>(null) }

    // Smooth 30fps simulation clock driving all 9 hardware animations & live scope traces
    LaunchedEffect(isRunning, simSpeed, projectId) {
        while (isRunning) {
            delay(33L)
            animTimeSec += 0.033f * simSpeed
        }
    }

    fun pVal(key: String): Float = savedMap[key] ?: project.params.first { it.key == key }.defaultValue

    // Compute real project-specific telemetry & live animated scope waveforms
    val metrics: List<Pair<String, String>>
    val plotPoints: List<Pair<Double, Double>>
    when (project.id) {
        "led_resistor" -> {
            val vs = pVal("vs").toDouble()
            val r = pVal("r").toDouble().coerceAtLeast(1.0)
            val vf = pVal("vf").toDouble()
            val iMa = if (vs > vf) ((vs - vf) / r) * 1000.0 else 0.0
            val pMw = (vs - vf).coerceAtLeast(0.0) * iMa
            metrics = listOf(
                "LED Current" to String.format("%.1f mA", iMa),
                "Res Power" to String.format("%.1f mW", pMw),
                "LED State" to if (iMa > 25.0) "OVERLOAD!" else if (iMa > 1.0) "LIT ${(iMa / 20.0 * 100).toInt().coerceAtMost(100)}%" else "OFF"
            )
            // Live current trace with subtle supply ripple
            plotPoints = (0..30).map { i ->
                val ripple = if (iMa > 0.1) sin((i * 0.4) + animTimeSec * 4.0) * (iMa * 0.025) else 0.0
                i.toDouble() to (iMa + ripple)
            }
        }
        "ldr_streetlight" -> {
            val lux = pVal("lux").toDouble().coerceAtLeast(1.0)
            val rRef = pVal("rref").toDouble() * 1000.0
            val thresh = pVal("thresh").toDouble()
            val rLdr = 500_000.0 / lux.pow(0.85)
            val vDiv = 5.0 * rLdr / (rRef + rLdr)
            val lampOn = vDiv >= thresh
            metrics = listOf(
                "LDR Ohms" to String.format("%.1f kΩ", rLdr / 1000.0),
                "Divider V" to String.format("%.2f V", vDiv),
                "Lamp" to if (lampOn) "ON (Dusk)" else "OFF (Day)"
            )
            plotPoints = (1..40).map { lx ->
                val rl = 500_000.0 / (lx * 10.0).pow(0.85)
                (lx * 10.0) to (5.0 * rl / (rRef + rl))
            }
        }
        "rc_charging" -> {
            val vs = pVal("vs").toDouble()
            val rOhms = pVal("r").toDouble() * 1000.0
            val cF = pVal("c").toDouble() * 1e-6
            val tau = (rOhms * cF).coerceAtLeast(0.05)
            val cycleDur = 5.0 * tau
            val tCur = (animTimeSec.toDouble() % cycleDur)
            val vcNow = vs * (1.0 - exp(-tCur / tau))
            metrics = listOf(
                "Tau τ" to String.format("%.2f s", tau),
                "Vc(t) Live" to String.format("%.2f V", vcNow),
                "5τ Full" to String.format("%.2f s", cycleDur)
            )
            plotPoints = (0..40).map { i ->
                val t = cycleDur * i / 40.0
                t to vs * (1.0 - exp(-t / tau))
            }
        }
        "opamp_noninv" -> {
            val vin = pVal("vin").toDouble()
            val rin = pVal("rin").toDouble().coerceAtLeast(0.1)
            val rf = pVal("rf").toDouble()
            val av = 1.0 + rf / rin
            val rawOut = vin * av
            val clipped = rawOut.coerceAtMost(12.0)
            metrics = listOf(
                "Gain Av" to String.format("%.2f×", av),
                "Peak Vout" to String.format("%.2f V", clipped),
                "Status" to if (rawOut > 12.0) "CLIPPED" else "LINEAR"
            )
            val phase = animTimeSec.toDouble() * 3.5
            plotPoints = (0..40).map { i ->
                val x = i * 0.16
                x to (vin * sin(x + phase) * av).coerceIn(-12.0, 12.0)
            }
        }
        "half_adder" -> {
            val a = if (pVal("a") >= 0.5f) 1 else 0
            val b = if (pVal("b") >= 0.5f) 1 else 0
            val sum = a xor b
            val carry = a and b
            metrics = listOf(
                "Inputs (A,B)" to "($a, $b)",
                "Sum (A⊕B)" to "$sum",
                "Carry (A·B)" to "$carry (=${carry * 2 + sum})"
            )
            plotPoints = listOf(
                0.0 to a.toDouble(), 0.9 to a.toDouble(),
                1.0 to b.toDouble(), 1.9 to b.toDouble(),
                2.0 to sum.toDouble(), 2.9 to sum.toDouble(),
                3.0 to carry.toDouble(), 3.9 to carry.toDouble()
            )
        }
        "pwm_dc_motor" -> {
            val duty = pVal("duty").toDouble()
            val vsup = pVal("vsup").toDouble()
            val load = pVal("load").toDouble()
            val vEff = ((vsup - 2.0).coerceAtLeast(0.0)) * (duty / 100.0)
            val rpm = if (duty < 15.0) 0.0 else ((vEff * 28.0) - load * 1.4).coerceAtLeast(0.0)
            val currentA = if (duty < 5.0) 0.0 else (0.15 + (load / 100.0) * 1.35) * (duty / 100.0)
            metrics = listOf(
                "Eff. Volts" to String.format("%.2f V", vEff),
                "Speed" to String.format("%.0f RPM", rpm),
                "Current" to String.format("%.2f A", currentA)
            )
            val shift = (animTimeSec * 22f).toInt()
            plotPoints = (0..39).map { i ->
                val phase = ((i + shift) % 10) * 10.0
                i.toDouble() to if (phase < duty) vsup else 0.0
            }
        }
        "ultrasonic_distance" -> {
            val distCm = pVal("dist").toDouble()
            val tempC = pVal("temp").toDouble()
            val speedCmUs = (331.3 + 0.606 * tempC) * 1e-4
            val echoUs = (2.0 * distCm) / speedCmUs
            metrics = listOf(
                "Echo Pulse" to String.format("%.0f µs", echoUs),
                "Sound c" to String.format("%.1f m/s", 331.3 + 0.606 * tempC),
                "Distance" to String.format("%.1f cm", distCm)
            )
            plotPoints = (0..40).map { i ->
                val us = i * 650.0
                us to if (us in 1200.0..(1200.0 + echoUs)) 5.0 else 0.0
            }
        }
        "diff_drive_robot" -> {
            val lRpm = pVal("leftRpm").toDouble()
            val rRpm = pVal("rightRpm").toDouble()
            val radM = (pVal("wheelMm").toDouble() / 2000.0)
            val res = RoboticsEngine.differentialDrive(radM, 0.18, lRpm, rRpm)
            metrics = listOf(
                "Linear v" to String.format("%.2f m/s", res.linearVelMs),
                "Yaw ω" to String.format("%.2f rad/s", res.angularVelRadS),
                "Radius R" to (res.turningRadiusM?.let { String.format("%.2f m", it) } ?: "Straight ∞")
            )
            plotPoints = (0..30).map { i -> i * 0.1 to res.linearVelMs * (i * 0.1 + (animTimeSec % 3f)) }
        }
        else -> {
            val temp = pVal("temp").toDouble()
            val tilt = pVal("tilt").toDouble()
            val rate = pVal("rate").toDouble()
            metrics = listOf(
                "Temp" to String.format("%.1f °C", temp),
                "IMU Pitch" to String.format("%.1f°", tilt),
                "TX Rate" to String.format("%.0f Hz", rate)
            )
            plotPoints = (0..36).map { i ->
                i.toDouble() to tilt + sin(i * 0.35 + animTimeSec * rate * 0.4) * 2.2
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("project_sim_detail_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BenchPanelCard(accentColor = MaterialTheme.colorScheme.primary) {
                FidelityBadge(project.fidelityBadge, MaterialTheme.colorScheme.tertiary)
                Text(project.title, style = MaterialTheme.typography.headlineSmall)
                Text(project.overview, style = MaterialTheme.typography.bodyMedium)
                Text("Wiring: ${project.wiringSummary}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    CrispPillButton(
                        text = if (isRunning) "Pause" else "Play",
                        onClick = { isRunning = !isRunning },
                        modifier = Modifier.weight(1f).testTag("sim_play_pause")
                    )
                    CrispOutlinedPillButton(
                        text = "Reset",
                        onClick = { vm.resetSimParams(projectId); animTimeSec = 0f },
                        modifier = Modifier.weight(1f).testTag("sim_reset")
                    )
                    CrispOutlinedPillButton(
                        text = "Guide",
                        onClick = { onNavigate("how_it_works/${project.id}") },
                        modifier = Modifier.weight(1f).testTag("sim_how_it_works")
                    )
                }
            }
        }

        // Dedicated Live Interactive Hardware Animation Stage for EVERY Project
        item {
            BenchPanelCard(accentColor = BenchAmber) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Live Hardware Animation",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    FidelityBadge(if (isRunning) "Running ${String.format("%.1fx", simSpeed)}" else "Paused", if (isRunning) SignalEmerald else BenchAmber)
                }

                ProjectLiveAnimationCanvas(
                    projectId = project.id,
                    animTimeSec = animTimeSec,
                    pVal = ::pVal,
                    onParamUpdate = { key, value -> vm.updateSimParam(projectId, key, value) },
                    modifier = Modifier.testTag("project_live_animation_canvas")
                )
            }
        }

        item {
            BenchPanelCard {
                Text("Live Measurements", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    metrics.forEachIndexed { idx, (k, v) ->
                        val c = when (idx) { 0 -> TraceChannelA; 1 -> TraceChannelB; else -> TraceChannelC }
                        TelemetryMetricBox(k, v, c, Modifier.weight(1f))
                    }
                }
                if (project.id == "rc_charging") {
                    val vs = pVal("vs").toDouble().coerceAtLeast(1.0)
                    val rOhms = (pVal("r").toDouble() * 1000.0).coerceAtLeast(100.0)
                    val cF = pVal("c").toDouble() * 1e-6
                    val tau = (rOhms * cF).coerceAtLeast(0.05)
                    val cycleDur = 5.0 * tau
                    val peakCurrentMa = (vs / rOhms) * 1000.0
                    val currentPts = (0..40).map { i ->
                        val t = cycleDur * i / 40.0
                        t to peakCurrentMa * exp(-t / tau)
                    }
                    OscilloscopePlot(
                        series = listOf(
                            PlotSeries("Vc(V)", TraceChannelA, plotPoints),
                            PlotSeries("I(mA)", TraceChannelB, currentPts)
                        ),
                        xLabel = "Time (s)",
                        yLabel = "Vc (0–${String.format("%.1f", vs)}V)",
                        dualYAxis = true,
                        yAxisMin = 0.0,
                        yAxisMax = vs,
                        secondaryYAxisMax = peakCurrentMa
                    )
                } else {
                    OscilloscopePlot(
                        series = listOf(PlotSeries("Live Signal", TraceChannelA, plotPoints)),
                        xLabel = "Time / Sweep",
                        yLabel = "Telemetry Trace"
                    )
                }
            }
        }

        item {
            BenchPanelCard {
                Text("Interactive Parameters", style = MaterialTheme.typography.titleMedium)
                project.params.forEach { spec ->
                    val current = pVal(spec.key)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(spec.label, style = MaterialTheme.typography.bodyMedium)
                        Text("${String.format("%.1f", current)} ${spec.unit}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = current,
                        onValueChange = { vm.updateSimParam(projectId, spec.key, it) },
                        valueRange = spec.min..spec.max
                    )
                }
                Text("Simulation Speed: ${String.format("%.1fx", simSpeed)}", style = MaterialTheme.typography.labelSmall)
                Slider(value = simSpeed, onValueChange = { simSpeed = it }, valueRange = 0.5f..2.5f)
            }
        }

        item {
            BenchPanelCard {
                Text("Required Components & Example Code", style = MaterialTheme.typography.titleMedium)
                Text(project.components.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Text(project.exampleCode, style = MonoCodeStyle, modifier = Modifier.padding(10.dp))
                }
                Text("Troubleshooting:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                project.troubleshooting.forEach { tip ->
                    Text("• $tip", style = MaterialTheme.typography.bodySmall)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CrispPillButton(
                        text = "Save Project",
                        onClick = {
                            vm.saveProject(
                                ProjectEntity(
                                    title = "${project.title} (Custom)",
                                    description = project.overview,
                                    objectives = project.objectives.joinToString("; "),
                                    componentsSummary = project.components.joinToString(", "),
                                    estimatedCostUsd = project.estimatedCostUsd,
                                    pinAssignments = project.wiringSummary,
                                    codeContent = project.exampleCode,
                                    calculationsLog = metrics.joinToString(" | ") { "${it.first}: ${it.second}" },
                                    simulationNotes = "Imported from Project Simulator (${project.fidelityBadge}).",
                                    debuggingHistory = project.troubleshooting.joinToString("\n"),
                                    checklistSerialized = "done|Simulate parameters;;todo|Assemble hardware on breadboard"
                                )
                            )
                            savedMsg = "Saved customized project to Workspace."
                        },
                        modifier = Modifier.weight(1f).testTag("save_sim_to_workspace")
                    )
                    CrispOutlinedPillButton(
                        text = "Lesson",
                        onClick = { onNavigate("lesson/${project.relatedLessonId}") },
                        modifier = Modifier.weight(0.75f)
                    )
                }
                savedMsg?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary) }
            }
        }
    }
}

/**
 * Real-time interactive 30fps hardware animation canvas supporting ALL 9 RoboBench projects.
 * Supports direct touch interaction (tapping logic inputs, dragging ultrasonic obstacle,
 * dragging sunlight level, etc.) synced live with the ViewModel parameters.
 */
@Composable
private fun ProjectLiveAnimationCanvas(
    projectId: String,
    animTimeSec: Float,
    pVal: (String) -> Float,
    onParamUpdate: (String, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val bgCol = InstrumentDarkBg
    val outlineCol = InstrumentGridLine
    val gridCol = InstrumentGridLine
    val onSurfCol = CrispIce
    val surfaceHigh = InstrumentDarkSurface

    val interactionHint = when (projectId) {
        "half_adder" -> "Tap INPUT A or INPUT B pads directly on the diagram to toggle 0 / 1"
        "ultrasonic_distance" -> "Drag the obstacle wall left or right to change distance live"
        "ldr_streetlight" -> "Drag horizontally across the sky to change ambient sunlight (Lux)"
        "pwm_dc_motor" -> "Adjust Duty Cycle & Load sliders below to spin or stall the motor"
        "diff_drive_robot" -> "Adjust Left / Right RPM below to steer the rover in real time"
        else -> "Animation responds live to all parameter sliders & Play/Pause speed"
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val gestureModifier = when (projectId) {
            "half_adder" -> Modifier.pointerInput(projectId, pVal("a"), pVal("b")) {
                detectTapGestures { offset ->
                    val h = size.height.toFloat().coerceAtLeast(1f)
                    if (offset.x < size.width * 0.36f) {
                        if (offset.y < h * 0.5f) {
                            onParamUpdate("a", if (pVal("a") >= 0.5f) 0f else 1f)
                        } else {
                            onParamUpdate("b", if (pVal("b") >= 0.5f) 0f else 1f)
                        }
                    }
                }
            }
            "ultrasonic_distance" -> Modifier.pointerInput(projectId) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val frac = ((change.position.x - w * 0.25f) / (w * 0.68f)).coerceIn(0f, 1f)
                    onParamUpdate("dist", 5f + frac * 195f)
                }
            }
            "ldr_streetlight" -> Modifier.pointerInput(projectId) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val frac = (change.position.x / w).coerceIn(0f, 1f)
                    onParamUpdate("lux", 1f + frac * 499f)
                }
            }
            else -> Modifier
        }

        Canvas(
            modifier = modifier
                .fillMaxWidth()
                .height(215.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(bgCol)
                .border(1.5.dp, outlineCol, RoundedCornerShape(16.dp))
                .then(gestureModifier)
        ) {
            val w = size.width
            val h = size.height
            val textPaint = Paint().apply {
                isAntiAlias = true
                color = onSurfCol.toArgb()
                textSize = 24f
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }
            val smallPaint = Paint().apply {
                isAntiAlias = true
                color = Color(0xFF94A3B8).toArgb()
                textSize = 20f
                textAlign = Paint.Align.CENTER
            }

            when (projectId) {
                "led_resistor" -> {
                    val vs = pVal("vs").toDouble()
                    val r = pVal("r").toDouble().coerceAtLeast(1.0)
                    val vf = pVal("vf").toDouble()
                    val iMa = if (vs > vf) ((vs - vf) / r) * 1000.0 else 0.0
                    val isOver = iMa > 25.0
                    val brightness = (iMa / 20.0).toFloat().coerceIn(0f, 1f)

                    val left = w * 0.16f
                    val right = w * 0.84f
                    val top = h * 0.28f
                    val bottom = h * 0.78f

                    // Circuit loop outline
                    drawRect(
                        color = if (iMa > 0.5) PhosphorCyan.copy(alpha = 0.65f) else gridCol,
                        topLeft = Offset(left, top),
                        size = Size(right - left, bottom - top),
                        style = Stroke(width = 4.5f)
                    )

                    // Animated current flow dots around the loop
                    if (iMa > 0.3) {
                        val perim = 2f * ((right - left) + (bottom - top))
                        val speedPx = (40f + iMa.toFloat() * 6f).coerceAtMost(280f)
                        val count = 10
                        for (k in 0 until count) {
                            val d = ((animTimeSec * speedPx + k * (perim / count)) % perim)
                            val pt = when {
                                d < (right - left) -> Offset(left + d, top)
                                d < (right - left) + (bottom - top) -> Offset(right, top + (d - (right - left)))
                                d < 2 * (right - left) + (bottom - top) -> Offset(right - (d - (right - left) - (bottom - top)), bottom)
                                else -> Offset(left, bottom - (d - 2 * (right - left) - (bottom - top)))
                            }
                            drawCircle(if (isOver) Color(0xFFEF4444) else BenchAmber, 5.5f, pt)
                        }
                    }

                    // Battery on left branch
                    drawRoundRect(surfaceHigh, Offset(left - 24f, (top + bottom) / 2f - 26f), Size(48f, 52f), CornerRadius(10f, 10f))
                    drawLine(WirePowerColor, Offset(left - 14f, (top + bottom) / 2f - 8f), Offset(left + 14f, (top + bottom) / 2f - 8f), 4f)
                    drawLine(WirePowerColor, Offset(left - 8f, (top + bottom) / 2f + 8f), Offset(left + 8f, (top + bottom) / 2f + 8f), 6f)

                    // Resistor on top branch
                    val rx = w * 0.5f
                    drawRoundRect(surfaceHigh, Offset(rx - 44f, top - 20f), Size(88f, 40f), CornerRadius(10f, 10f))
                    val zig = Path().apply {
                        moveTo(rx - 32f, top)
                        lineTo(rx - 22f, top - 11f)
                        lineTo(rx - 10f, top + 11f)
                        lineTo(rx + 2f, top - 11f)
                        lineTo(rx + 14f, top + 11f)
                        lineTo(rx + 24f, top - 11f)
                        lineTo(rx + 32f, top)
                    }
                    drawPath(zig, PhosphorCyan, style = Stroke(3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                    // Glowing LED dome on right branch
                    val ledC = Offset(right, (top + bottom) / 2f)
                    val ledColor = if (isOver) Color(0xFFEF4444) else BenchAmber
                    if (brightness > 0.04f) {
                        val pulse = if (isOver) (0.65f + 0.35f * sin(animTimeSec * 14f)) else 1f
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(ledColor.copy(alpha = 0.78f * brightness * pulse), Color.Transparent),
                                center = ledC,
                                radius = 64f + 22f * brightness
                            ),
                            radius = 64f + 22f * brightness,
                            center = ledC
                        )
                    }
                    drawCircle(ledColor.copy(alpha = 0.25f + 0.75f * brightness), 22f, ledC)
                    drawCircle(Color.White.copy(alpha = 0.85f), 22f, ledC, style = Stroke(3f))

                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawText("${String.format("%.1f", vs)}V", left, bottom + 28f, textPaint)
                        canvas.nativeCanvas.drawText("R = ${r.toInt()}Ω", rx, top - 26f, textPaint)
                        textPaint.color = if (isOver) Color(0xFFEF4444).toArgb() else onSurfCol.toArgb()
                        canvas.nativeCanvas.drawText(if (isOver) "OVERCURRENT!" else "LED ${String.format("%.1f", iMa)}mA", rx, bottom + 28f, textPaint)
                    }
                }

                "ldr_streetlight" -> {
                    val lux = pVal("lux").coerceIn(1f, 500f)
                    val rRef = pVal("rref").toDouble() * 1000.0
                    val thresh = pVal("thresh").toDouble()
                    val rLdr = 500_000.0 / lux.toDouble().pow(0.85)
                    val vDiv = 5.0 * rLdr / (rRef + rLdr)
                    val lampOn = vDiv >= thresh
                    val dayFrac = (lux / 500f).coerceIn(0f, 1f)

                    // Sky gradient smoothly shifting from night to bright day
                    val skyTop = Color(
                        red = 0.04f + 0.24f * dayFrac,
                        green = 0.07f + 0.50f * dayFrac,
                        blue = 0.16f + 0.74f * dayFrac
                    )
                    val skyBottom = Color(
                        red = 0.09f + 0.45f * dayFrac,
                        green = 0.14f + 0.62f * dayFrac,
                        blue = 0.24f + 0.68f * dayFrac
                    )
                    drawRect(Brush.verticalGradient(listOf(skyTop, skyBottom)), size = Size(w, h * 0.74f))
                    // Ground road
                    drawRect(Color(0xFF1E293B), topLeft = Offset(0f, h * 0.74f), size = Size(w, h * 0.26f))

                    // Sun / Moon orb positioned by Lux (draggable horizontally!)
                    val sunX = w * (0.12f + 0.76f * dayFrac)
                    val sunY = h * (0.28f - 0.10f * sin(dayFrac * PI.toFloat()))
                    val sunColor = if (dayFrac > 0.22f) Color(0xFFFACC15) else Color(0xFFE2E8F0)
                    drawCircle(
                        brush = Brush.radialGradient(listOf(sunColor.copy(alpha = 0.55f), Color.Transparent), Offset(sunX, sunY), 54f),
                        radius = 54f,
                        center = Offset(sunX, sunY)
                    )
                    drawCircle(sunColor, 18f, Offset(sunX, sunY))

                    // Streetlight pole & glowing light cone
                    val poleX = w * 0.72f
                    val lampHead = Offset(poleX - 36f, h * 0.26f)
                    drawLine(Color(0xFF94A3B8), Offset(poleX, h * 0.78f), Offset(poleX, h * 0.26f), 7f, cap = StrokeCap.Round)
                    drawLine(Color(0xFF94A3B8), Offset(poleX, h * 0.26f), lampHead, 6f, cap = StrokeCap.Round)
                    if (lampOn) {
                        val shimmer = 0.85f + 0.15f * sin(animTimeSec * 6f)
                        val cone = Path().apply {
                            moveTo(lampHead.x - 8f, lampHead.y + 4f)
                            lineTo(lampHead.x + 8f, lampHead.y + 4f)
                            lineTo(lampHead.x + 74f, h * 0.78f)
                            lineTo(lampHead.x - 74f, h * 0.78f)
                            close()
                        }
                        drawPath(
                            cone,
                            Brush.verticalGradient(
                                listOf(BenchAmber.copy(alpha = 0.65f * shimmer), BenchAmber.copy(alpha = 0.05f)),
                                startY = lampHead.y,
                                endY = h * 0.78f
                            )
                        )
                    }
                    drawCircle(if (lampOn) BenchAmber else Color(0xFF475569), 11f, lampHead)

                    // LDR Sensor Module on left
                    val ldrPos = Offset(w * 0.22f, h * 0.72f)
                    drawRoundRect(surfaceHigh, Offset(ldrPos.x - 38f, ldrPos.y - 22f), Size(76f, 44f), CornerRadius(10f, 10f))
                    drawRoundRect(PhosphorCyan, Offset(ldrPos.x - 38f, ldrPos.y - 22f), Size(76f, 44f), CornerRadius(10f, 10f), style = Stroke(2.5f))
                    // Animated photon rays hitting LDR
                    if (dayFrac > 0.1f) {
                        val pShift = (animTimeSec * 25f) % 24f
                        drawLine(sunColor.copy(alpha = 0.7f), Offset(sunX, sunY + 16f), Offset(ldrPos.x + (pShift - 12f), ldrPos.y - 24f), 2.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                    }

                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawText("LDR", ldrPos.x, ldrPos.y + 7f, textPaint)
                        canvas.nativeCanvas.drawText(
                            "Lux: ${lux.toInt()}  |  Vout: ${String.format("%.2f", vDiv)}V  |  Lamp: ${if (lampOn) "ON" else "OFF"}",
                            w * 0.5f,
                            h * 0.92f,
                            textPaint
                        )
                    }
                }

                "rc_charging" -> {
                    val vs = pVal("vs").toDouble().coerceAtLeast(1.0)
                    val rOhms = pVal("r").toDouble() * 1000.0
                    val cF = pVal("c").toDouble() * 1e-6
                    val tau = (rOhms * cF).coerceAtLeast(0.05)
                    val cycleDur = 5.0 * tau
                    val tCur = animTimeSec.toDouble() % cycleDur
                    val frac = (1.0 - exp(-tCur / tau)).toFloat().coerceIn(0f, 1f)
                    val currentFrac = exp(-tCur / tau).toFloat().coerceIn(0f, 1f)

                    // Left side: Animated Capacitor Charging Tank
                    val capCx = w * 0.24f
                    val capTop = h * 0.24f
                    val capH = h * 0.54f
                    val capW = 76f
                    drawRoundRect(surfaceHigh, Offset(capCx - capW / 2f, capTop), Size(capW, capH), CornerRadius(12f, 12f))
                    val fillH = capH * frac
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(PhosphorCyan, SignalEmerald)),
                        topLeft = Offset(capCx - capW / 2f + 4f, capTop + capH - fillH),
                        size = Size(capW - 8f, fillH.coerceAtLeast(2f)),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(PhosphorCyan, Offset(capCx - capW / 2f, capTop), Size(capW, capH), CornerRadius(12f, 12f), style = Stroke(3f))

                    // Animated charging pulse dot entering capacitor (slows as capacitor fills)
                    val wireY = h * 0.16f
                    drawLine(BenchAmber, Offset(w * 0.06f, wireY), Offset(capCx, wireY), 3.5f)
                    drawLine(BenchAmber, Offset(capCx, wireY), Offset(capCx, capTop), 3.5f)
                    if (currentFrac > 0.05f) {
                        val dotX = w * 0.06f + ((animTimeSec * (40f + 160f * currentFrac)) % (capCx - w * 0.06f))
                        drawCircle(Color.White, 5f, Offset(dotX, wireY))
                    }

                    // Right side: Live RC Exponential Curve with Dynamic Y-Axis Ticks & Animated Cursor Dot
                    val gLeft = w * 0.48f
                    val gRight = w * 0.94f
                    val gTop = h * 0.18f
                    val gBottom = h * 0.78f
                    drawRect(gridCol.copy(alpha = 0.5f), Offset(gLeft, gTop), Size(gRight - gLeft, gBottom - gTop), style = Stroke(1.5f))
                    // Vs asymptote dashed line
                    drawLine(BenchAmber.copy(alpha = 0.6f), Offset(gLeft, gTop + 8f), Offset(gRight, gTop + 8f), 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
                    val curve = Path()
                    for (i in 0..40) {
                        val s = i / 40f
                        val yVal = (1.0 - exp(-5.0 * s)).toFloat()
                        val px = gLeft + (gRight - gLeft) * s
                        val py = gBottom - (gBottom - gTop - 8f) * yVal
                        if (i == 0) curve.moveTo(px, py) else curve.lineTo(px, py)
                    }
                    drawPath(curve, PhosphorCyan, style = Stroke(4f, cap = StrokeCap.Round))

                    // Live sweeping point
                    val curS = (tCur / cycleDur).toFloat().coerceIn(0f, 1f)
                    val curPt = Offset(gLeft + (gRight - gLeft) * curS, gBottom - (gBottom - gTop - 8f) * frac)
                    drawLine(SignalEmerald.copy(alpha = 0.5f), Offset(curPt.x, gBottom), curPt, 2f)
                    drawCircle(SignalEmerald, 9f, curPt)
                    drawCircle(Color.White, 4f, curPt)

                    drawIntoCanvas { canvas ->
                        // Dynamic Y-axis labels (0V, Vs/2, Vs)
                        val yLblPaint = Paint().apply {
                            isAntiAlias = true
                            color = PhosphorCyan.toArgb()
                            textSize = 19f
                            textAlign = Paint.Align.RIGHT
                        }
                        canvas.nativeCanvas.drawText("${String.format("%.1f", vs)}V", gLeft - 8f, gTop + 14f, yLblPaint)
                        canvas.nativeCanvas.drawText("${String.format("%.1f", vs * 0.5)}V", gLeft - 8f, (gTop + gBottom) / 2f + 6f, yLblPaint)
                        canvas.nativeCanvas.drawText("0.0V", gLeft - 8f, gBottom + 4f, yLblPaint)

                        canvas.nativeCanvas.drawText("${(frac * 100).toInt()}%", capCx, capTop + capH / 2f + 8f, textPaint)
                        canvas.nativeCanvas.drawText("Cap Vc=${String.format("%.2f", vs * frac)}V", capCx, h * 0.92f, smallPaint)
                        canvas.nativeCanvas.drawText("t = ${String.format("%.2f", tCur)}s / 5τ (${String.format("%.2f", cycleDur)}s)", (gLeft + gRight) / 2f, h * 0.92f, smallPaint)
                    }
                }

                "opamp_noninv" -> {
                    val vin = pVal("vin").toDouble()
                    val rin = pVal("rin").toDouble().coerceAtLeast(0.1)
                    val rf = pVal("rf").toDouble()
                    val av = 1.0 + rf / rin
                    val isClipped = vin * av > 12.0

                    val cy = h * 0.50f
                    val railPx = h * 0.34f
                    val vScale = railPx / 12f
                    val phase = animTimeSec * 4.2f

                    // ±12V Supply Rail Clipping Lines
                    drawLine(Color(0xFFEF4444).copy(alpha = 0.65f), Offset(16f, cy - railPx), Offset(w - 16f, cy - railPx), 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                    drawLine(Color(0xFFEF4444).copy(alpha = 0.65f), Offset(16f, cy + railPx), Offset(w - 16f, cy + railPx), 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                    drawLine(gridCol, Offset(16f, cy), Offset(w - 16f, cy), 1.5f)

                    // Scrolling Input Wave (Cyan) & Amplified Output Wave (Amber/Red)
                    val inPath = Path()
                    val outPath = Path()
                    val steps = 60
                    for (i in 0..steps) {
                        val x = 20f + (w - 40f) * (i / steps.toFloat())
                        val ang = i * 0.24f - phase
                        val vInNow = (vin * sin(ang.toDouble())).toFloat()
                        val vOutNow = (vInNow * av.toFloat()).coerceIn(-12f, 12f)
                        val yin = cy - vInNow * vScale
                        val yout = cy - vOutNow * vScale
                        if (i == 0) {
                            inPath.moveTo(x, yin)
                            outPath.moveTo(x, yout)
                        } else {
                            inPath.lineTo(x, yin)
                            outPath.lineTo(x, yout)
                        }
                    }
                    drawPath(inPath, PhosphorCyan, style = Stroke(3.2f, cap = StrokeCap.Round))
                    drawPath(outPath, if (isClipped) Color(0xFFEF4444) else BenchAmber, style = Stroke(4.5f, cap = StrokeCap.Round))

                    drawIntoCanvas { canvas ->
                        textPaint.color = if (isClipped) Color(0xFFEF4444).toArgb() else SignalEmerald.toArgb()
                        canvas.nativeCanvas.drawText(
                            if (isClipped) "RAIL CLIPPED AT ±12V (Av = ${String.format("%.1f", av)}×)" else "LINEAR AMPLIFICATION (Av = ${String.format("%.1f", av)}×)",
                            w * 0.5f,
                            28f,
                            textPaint
                        )
                        smallPaint.color = PhosphorCyan.toArgb()
                        canvas.nativeCanvas.drawText("Cyan = Vin (${String.format("%.1f", vin)}V)  ·  Amber = Vout", w * 0.5f, h - 10f, smallPaint)
                    }
                }

                "half_adder" -> {
                    val a = if (pVal("a") >= 0.5f) 1 else 0
                    val b = if (pVal("b") >= 0.5f) 1 else 0
                    val sum = a xor b
                    val carry = a and b

                    val aPos = Offset(w * 0.16f, h * 0.30f)
                    val bPos = Offset(w * 0.16f, h * 0.72f)
                    val xorPos = Offset(w * 0.52f, h * 0.30f)
                    val andPos = Offset(w * 0.52f, h * 0.72f)
                    val sumPos = Offset(w * 0.85f, h * 0.30f)
                    val cryPos = Offset(w * 0.85f, h * 0.72f)

                    val colA = if (a == 1) SignalEmerald else gridCol
                    val colB = if (b == 1) SignalEmerald else gridCol
                    val colSum = if (sum == 1) BenchAmber else gridCol
                    val colCry = if (carry == 1) PhosphorCyan else gridCol

                    // Wires A/B -> XOR & AND
                    drawLine(colA, Offset(aPos.x + 34f, aPos.y), Offset(xorPos.x - 36f, xorPos.y - 8f), 4f)
                    drawLine(colA, Offset(aPos.x + 56f, aPos.y), Offset(andPos.x - 36f, andPos.y - 8f), 3.5f)
                    drawLine(colB, Offset(bPos.x + 34f, bPos.y), Offset(andPos.x - 36f, andPos.y + 8f), 4f)
                    drawLine(colB, Offset(bPos.x + 56f, bPos.y), Offset(xorPos.x - 36f, xorPos.y + 8f), 3.5f)

                    // Gate outputs -> LEDs
                    drawLine(colSum, Offset(xorPos.x + 36f, xorPos.y), Offset(sumPos.x - 24f, sumPos.y), 4.5f)
                    drawLine(colCry, Offset(andPos.x + 36f, andPos.y), Offset(cryPos.x - 24f, cryPos.y), 4.5f)

                    // Animated signal pulses on HIGH lines
                    val p = (animTimeSec * 0.9f) % 1f
                    if (a == 1) drawCircle(Color.White, 5f, Offset(aPos.x + 34f + (xorPos.x - aPos.x - 70f) * p, aPos.y - 8f * p))
                    if (b == 1) drawCircle(Color.White, 5f, Offset(bPos.x + 34f + (andPos.x - bPos.x - 70f) * p, bPos.y + 8f * p))
                    if (sum == 1) drawCircle(Color.White, 5.5f, Offset(xorPos.x + 36f + (sumPos.x - xorPos.x - 60f) * p, xorPos.y))
                    if (carry == 1) drawCircle(Color.White, 5.5f, Offset(andPos.x + 36f + (cryPos.x - andPos.x - 60f) * p, andPos.y))

                    // Tappable Input Pads A & B
                    listOf(Triple(aPos, "A = $a", a == 1), Triple(bPos, "B = $b", b == 1)).forEach { (pos, lbl, hi) ->
                        drawRoundRect(if (hi) SignalEmerald.copy(alpha = 0.28f) else surfaceHigh, Offset(pos.x - 36f, pos.y - 24f), Size(72f, 48f), CornerRadius(12f, 12f))
                        drawRoundRect(if (hi) SignalEmerald else outlineCol, Offset(pos.x - 36f, pos.y - 24f), Size(72f, 48f), CornerRadius(12f, 12f), style = Stroke(3.5f))
                        drawIntoCanvas { it.nativeCanvas.drawText(lbl, pos.x, pos.y + 8f, textPaint) }
                    }

                    // Gate Blocks (XOR & AND)
                    listOf(Triple(xorPos, "XOR", colSum), Triple(andPos, "AND", colCry)).forEach { (pos, lbl, col) ->
                        drawRoundRect(surfaceHigh, Offset(pos.x - 38f, pos.y - 24f), Size(76f, 48f), CornerRadius(14f, 14f))
                        drawRoundRect(col, Offset(pos.x - 38f, pos.y - 24f), Size(76f, 48f), CornerRadius(14f, 14f), style = Stroke(3f))
                        drawIntoCanvas { it.nativeCanvas.drawText(lbl, pos.x, pos.y + 8f, textPaint) }
                    }

                    // Glowing Output LEDs (SUM & CARRY)
                    listOf(
                        Triple(sumPos, "S=$sum", (sum == 1) to BenchAmber),
                        Triple(cryPos, "C=$carry", (carry == 1) to PhosphorCyan)
                    ).forEach { (pos, lbl, st) ->
                        val (hi, col) = st
                        if (hi) {
                            drawCircle(Brush.radialGradient(listOf(col.copy(alpha = 0.6f), Color.Transparent), pos, 44f), 44f, pos)
                        }
                        drawCircle(if (hi) col else surfaceHigh, 22f, pos)
                        drawCircle(if (hi) Color.White else outlineCol, 22f, pos, style = Stroke(3f))
                        drawIntoCanvas {
                            textPaint.color = if (hi) Color(0xFF06101B).toArgb() else onSurfCol.toArgb()
                            it.nativeCanvas.drawText(lbl, pos.x, pos.y + 7f, textPaint)
                            textPaint.color = onSurfCol.toArgb()
                        }
                    }
                }

                "pwm_dc_motor" -> {
                    val duty = pVal("duty").toDouble()
                    val vsup = pVal("vsup").toDouble()
                    val load = pVal("load").toDouble()
                    val vEff = ((vsup - 2.0).coerceAtLeast(0.0)) * (duty / 100.0)
                    val rpm = if (duty < 15.0) 0.0 else ((vEff * 28.0) - load * 1.4).coerceAtLeast(0.0)

                    // Left: Live Scrolling PWM Pulse Train
                    val pwmLeft = w * 0.06f
                    val pwmRight = w * 0.44f
                    val pwmTop = h * 0.28f
                    val pwmBot = h * 0.68f
                    val periodPx = 56f
                    val shiftPx = (animTimeSec * 90f) % periodPx
                    val pwmPath = Path()
                    val samples = 64
                    for (i in 0..samples) {
                        val x = pwmLeft + (pwmRight - pwmLeft) * (i / samples.toFloat())
                        val ph = (((x - pwmLeft) + shiftPx) % periodPx) / periodPx
                        val y = if (ph < (duty / 100.0)) pwmTop else pwmBot
                        if (i == 0) pwmPath.moveTo(x, y) else pwmPath.lineTo(x, y)
                    }
                    drawRect(gridCol.copy(alpha = 0.4f), Offset(pwmLeft, pwmTop - 10f), Size(pwmRight - pwmLeft, pwmBot - pwmTop + 20f), style = Stroke(1.5f))
                    drawPath(pwmPath, PhosphorCyan, style = Stroke(3.5f))

                    // Connecting wire to Motor
                    drawLine(BenchAmber, Offset(pwmRight, (pwmTop + pwmBot) / 2f), Offset(w * 0.62f, h * 0.48f), 4f)

                    // Right: Continuously Spinning 4-Blade DC Motor Rotor
                    val motorC = Offset(w * 0.74f, h * 0.48f)
                    val motorR = minOf(w * 0.19f, h * 0.34f)
                    drawCircle(surfaceHigh, motorR + 10f, motorC)
                    drawCircle(if (rpm > 1.0) BenchAmber else gridCol, motorR + 10f, motorC, style = Stroke(3.5f))

                    // Rotation angle driven smoothly by RPM & animTimeSec
                    val angleDeg = (animTimeSec * (rpm.toFloat() * 3.8f)) % 360f
                    rotate(degrees = angleDeg, pivot = motorC) {
                        for (bIdx in 0..3) {
                            rotate(degrees = bIdx * 90f, pivot = motorC) {
                                drawRoundRect(
                                    color = if (bIdx % 2 == 0) PhosphorCyan else BenchAmber,
                                    topLeft = Offset(motorC.x - 8f, motorC.y - motorR + 4f),
                                    size = Size(16f, motorR - 10f),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }
                        }
                    }
                    drawCircle(Color.White, 11f, motorC)
                    drawCircle(Color(0xFF0F172A), 5f, motorC)

                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawText("PWM ${duty.toInt()}%", (pwmLeft + pwmRight) / 2f, h * 0.88f, textPaint)
                        canvas.nativeCanvas.drawText(
                            if (rpm > 1.0) "${rpm.toInt()} RPM" else "STALLED / OFF",
                            motorC.x,
                            h * 0.92f,
                            textPaint
                        )
                    }
                }

                "ultrasonic_distance" -> {
                    val distCm = pVal("dist").coerceIn(5f, 200f)
                    val tempC = pVal("temp").toDouble()
                    val speedCmUs = (331.3 + 0.606 * tempC) * 1e-4
                    val echoUs = (2.0 * distCm) / speedCmUs

                    val sensorX = w * 0.16f
                    val cy = h * 0.48f
                    val obsFrac = ((distCm - 5f) / 195f).coerceIn(0f, 1f)
                    val obsX = w * (0.28f + obsFrac * 0.62f)

                    // Floor ruler line
                    drawLine(gridCol, Offset(sensorX, h * 0.82f), Offset(w * 0.94f, h * 0.82f), 2f)

                    // HC-SR04 Sensor Block
                    drawRoundRect(surfaceHigh, Offset(sensorX - 36f, cy - 38f), Size(54f, 76f), CornerRadius(10f, 10f))
                    drawRoundRect(PhosphorCyan, Offset(sensorX - 36f, cy - 38f), Size(54f, 76f), CornerRadius(10f, 10f), style = Stroke(3f))
                    drawCircle(PhosphorCyan, 12f, Offset(sensorX - 9f, cy - 17f), style = Stroke(2.5f))
                    drawCircle(BenchAmber, 12f, Offset(sensorX - 9f, cy + 17f), style = Stroke(2.5f))

                    // Expanding TX Acoustic Waves (Cyan) & Returning Echo Waves (Amber)
                    val travelDist = (obsX - (sensorX + 18f)).coerceAtLeast(24f)
                    val cycle = (animTimeSec * 1.15f) % 2f // 0..1 TX outgoing, 1..2 Echo returning
                    for (ring in 0..2) {
                        val local = ((cycle - ring * 0.14f) + 2f) % 2f
                        if (local < 1f) {
                            val r = (local * travelDist).coerceAtLeast(8f)
                            drawArc(
                                color = PhosphorCyan.copy(alpha = (1f - local * 0.65f)),
                                startAngle = -38f,
                                sweepAngle = 76f,
                                useCenter = false,
                                topLeft = Offset((sensorX + 18f) - r, cy - r),
                                size = Size(r * 2f, r * 2f),
                                style = Stroke(3.5f, cap = StrokeCap.Round)
                            )
                        } else {
                            val back = local - 1f
                            val r = (back * travelDist).coerceAtLeast(8f)
                            drawArc(
                                color = BenchAmber.copy(alpha = (1f - back * 0.65f)),
                                startAngle = 142f,
                                sweepAngle = 76f,
                                useCenter = false,
                                topLeft = Offset(obsX - r, cy - r),
                                size = Size(r * 2f, r * 2f),
                                style = Stroke(3.5f, cap = StrokeCap.Round)
                            )
                        }
                    }

                    // Draggable Obstacle Wall
                    drawRoundRect(Color(0xFFF43F5E).copy(alpha = 0.25f), Offset(obsX, cy - 52f), Size(24f, 104f), CornerRadius(8f, 8f))
                    drawRoundRect(Color(0xFFF43F5E), Offset(obsX, cy - 52f), Size(24f, 104f), CornerRadius(8f, 8f), style = Stroke(3.2f))

                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawText("HC-SR04", sensorX - 6f, cy + 58f, smallPaint)
                        canvas.nativeCanvas.drawText(
                            "${String.format("%.0f", distCm)} cm  ·  Echo: ${String.format("%.0f", echoUs)} µs  (Drag Wall ↔)",
                            w * 0.54f,
                            h * 0.94f,
                            textPaint
                        )
                    }
                }

                "diff_drive_robot" -> {
                    val lRpm = pVal("leftRpm").toDouble()
                    val rRpm = pVal("rightRpm").toDouble()
                    val radM = pVal("wheelMm").toDouble() / 2000.0
                    val res = RoboticsEngine.differentialDrive(radM, 0.18, lRpm, rRpm)

                    // Arena grid
                    val step = 36f
                    var gx = step
                    while (gx < w) { drawLine(gridCol.copy(alpha = 0.35f), Offset(gx, 0f), Offset(gx, h), 1f); gx += step }
                    var gy = step
                    while (gy < h) { drawLine(gridCol.copy(alpha = 0.35f), Offset(0f, gy), Offset(w, gy), 1f); gy += step }

                    val cx = w * 0.5f
                    val cy = h * 0.5f
                    val omega = res.angularVelRadS
                    val v = res.linearVelMs

                    // Compute smooth rover pose (x, y, headingDeg)
                    val roverPos: Offset
                    val headingDeg: Float
                    if (abs(omega) < 0.08) {
                        val travelX = ((animTimeSec * v.toFloat() * 140f) % (w - 80f) + (w - 80f)) % (w - 80f) + 40f
                        roverPos = Offset(travelX, cy)
                        headingDeg = if (v >= 0) 0f else 180f
                        drawLine(PhosphorCyan.copy(alpha = 0.45f), Offset(32f, cy), Offset(w - 32f, cy), 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                    } else {
                        val orbitR = ((res.turningRadiusM?.let { abs(it) } ?: 0.5) * 95.0).toFloat().coerceIn(22f, minOf(w, h) * 0.33f)
                        val theta = (animTimeSec * omega.toFloat() * 1.2f)
                        drawCircle(PhosphorCyan.copy(alpha = 0.35f), orbitR, Offset(cx, cy), style = Stroke(3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))))
                        roverPos = Offset(cx + orbitR * cos(theta), cy - orbitR * sin(theta))
                        headingDeg = -Math.toDegrees(theta.toDouble()).toFloat() + if (omega > 0) -90f else 90f
                    }

                    // Draw Rover Chassis + Animated Wheels + Heading Arrow
                    rotate(degrees = headingDeg, pivot = roverPos) {
                        // Left & Right wheels
                        drawRoundRect(BenchAmber, Offset(roverPos.x - 16f, roverPos.y - 24f), Size(32f, 9f), CornerRadius(3f, 3f))
                        drawRoundRect(SignalEmerald, Offset(roverPos.x - 16f, roverPos.y + 15f), Size(32f, 9f), CornerRadius(3f, 3f))
                        // Body
                        drawRoundRect(surfaceHigh, Offset(roverPos.x - 22f, roverPos.y - 16f), Size(44f, 32f), CornerRadius(9f, 9f))
                        drawRoundRect(PhosphorCyan, Offset(roverPos.x - 22f, roverPos.y - 16f), Size(44f, 32f), CornerRadius(9f, 9f), style = Stroke(3f))
                        // Forward direction arrow
                        drawLine(Color.White, Offset(roverPos.x + 2f, roverPos.y), Offset(roverPos.x + 17f, roverPos.y), 3.5f, cap = StrokeCap.Round)
                        drawCircle(Color.White, 4f, Offset(roverPos.x + 17f, roverPos.y))
                    }

                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawText(
                            "v = ${String.format("%.2f", v)} m/s  ·  ω = ${String.format("%.2f", omega)} rad/s",
                            w * 0.5f,
                            h - 12f,
                            textPaint
                        )
                    }
                }

                else -> {
                    // esp32_telemetry: Live Tilting IMU Horizon PCB + Wi-Fi TX Pulses + Thermal Bar
                    val temp = pVal("temp").coerceIn(10f, 85f)
                    val tilt = pVal("tilt")
                    val rate = pVal("rate").coerceAtLeast(1f)
                    val liveTilt = tilt + sin(animTimeSec * 2.5f) * 3.5f

                    val boardC = Offset(w * 0.36f, h * 0.50f)
                    // Horizon reference line
                    drawLine(gridCol, Offset(24f, boardC.y), Offset(w * 0.66f, boardC.y), 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))

                    // Tilting ESP32 + MPU6050 Board
                    rotate(degrees = liveTilt, pivot = boardC) {
                        drawRoundRect(Color(0xFF0F2922), Offset(boardC.x - 62f, boardC.y - 26f), Size(124f, 52f), CornerRadius(10f, 10f))
                        drawRoundRect(SignalEmerald, Offset(boardC.x - 62f, boardC.y - 26f), Size(124f, 52f), CornerRadius(10f, 10f), style = Stroke(3.2f))
                        drawRoundRect(Color(0xFF334155), Offset(boardC.x - 22f, boardC.y - 16f), Size(44f, 32f), CornerRadius(4f, 4f))
                        drawIntoCanvas { it.nativeCanvas.drawText("ESP32", boardC.x, boardC.y + 7f, textPaint) }
                    }

                    // Live Wi-Fi TX Wave Rings firing at `rate` Hz
                    val wifiOrigin = Offset(boardC.x + 56f, boardC.y - 34f)
                    val txCycle = (animTimeSec * (rate * 0.35f).coerceIn(0.6f, 3.5f)) % 1f
                    for (k in 0..2) {
                        val f = (txCycle + k * 0.33f) % 1f
                        val r = 10f + f * 48f
                        drawArc(
                            color = PhosphorCyan.copy(alpha = 1f - f),
                            startAngle = -65f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = Offset(wifiOrigin.x - r, wifiOrigin.y - r),
                            size = Size(r * 2f, r * 2f),
                            style = Stroke(3.2f, cap = StrokeCap.Round)
                        )
                    }

                    // Right side: Thermal Bar Meter
                    val barX = w * 0.80f
                    val barTop = h * 0.20f
                    val barH = h * 0.56f
                    val tempFrac = ((temp - 10f) / 75f).coerceIn(0f, 1f)
                    val tempCol = if (temp > 60f) Color(0xFFEF4444) else if (temp > 40f) BenchAmber else PhosphorCyan
                    drawRoundRect(surfaceHigh, Offset(barX - 16f, barTop), Size(32f, barH), CornerRadius(10f, 10f))
                    drawRoundRect(tempCol, Offset(barX - 12f, barTop + barH * (1f - tempFrac)), Size(24f, barH * tempFrac), CornerRadius(8f, 8f))
                    drawRoundRect(outlineCol, Offset(barX - 16f, barTop), Size(32f, barH), CornerRadius(10f, 10f), style = Stroke(2.2f))

                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawText("${temp.toInt()}°C", barX, barTop + barH + 26f, textPaint)
                        canvas.nativeCanvas.drawText("Pitch: ${String.format("%.1f", liveTilt)}°  ·  Wi-Fi ${rate.toInt()} Hz", w * 0.38f, h - 12f, smallPaint)
                    }
                }
            }
        }

        Text(
            text = interactionHint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
fun HowItWorksScreen(
    projectId: String,
    vm: RoboBenchViewModel,
    onNavigate: (String) -> Unit
) {
    val project = remember(projectId) { ProjectAndCodeCatalog.findProject(projectId) }
    val steps = project.howItWorksSteps
    var stepIndex by rememberSaveable(projectId) { mutableIntStateOf(0) }
    var isPlaying by rememberSaveable(projectId) { mutableStateOf(true) }
    var speed by rememberSaveable(projectId) { mutableFloatStateOf(1.0f) }
    var activeFaultId by rememberSaveable(projectId) { mutableStateOf<String?>(null) }
    var packetPhase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying, speed, activeFaultId) {
        while (isPlaying) {
            delay((40L / speed).toLong().coerceIn(20L, 100L))
            packetPhase += 0.035f
            if (packetPhase >= 1f) {
                packetPhase = 0f
                if (activeFaultId == null) {
                    stepIndex = (stepIndex + 1) % steps.size.coerceAtLeast(1)
                }
            }
        }
    }

    val currentStep = steps[stepIndex.coerceIn(0, (steps.size - 1).coerceAtLeast(0))]
    val activeFault = project.faultDemos.firstOrNull { it.id == activeFaultId }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("how_it_works_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("How It Works: ${project.title}", style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Visual Signal Flow & Fault Analysis", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.padding(4.dp))
                FidelityBadge("Animated", MaterialTheme.colorScheme.secondary)
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ProjectAndCodeCatalog.projects.take(6)) { p ->
                    FilterChip(
                        selected = p.id == project.id,
                        onClick = { onNavigate("how_it_works/${p.id}") },
                        label = { Text(p.title.take(18), maxLines = 1, softWrap = false) }
                    )
                }
            }
        }

        // Animated Signal Flow Canvas with Labeled Blocks
        item {
            val activeColor = when {
                activeFault != null -> MaterialTheme.colorScheme.error
                currentStep.signalType == WireSignalKind.POWER -> WirePowerColor
                currentStep.signalType == WireSignalKind.GROUND -> WireGroundColor
                currentStep.signalType == WireSignalKind.DIGITAL -> WireDigitalColor
                currentStep.signalType == WireSignalKind.DATA -> WireDataColor
                else -> WireAnalogColor
            }
            val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
            val outlineCol = MaterialTheme.colorScheme.outline
            val onSurfCol = MaterialTheme.colorScheme.onSurface

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .border(1.5.dp, activeColor.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = if (activeFault != null) "FAULT INJECTED: ${activeFault.title}" else "Step ${currentStep.stepNumber}/${steps.size}: ${currentStep.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = activeColor
                )
                Spacer(Modifier.height(8.dp))
                Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                    val w = size.width
                    val h = size.height
                    val count = steps.size.coerceAtLeast(2)
                    val spacing = w / (count + 0.35f)
                    val cy = h * 0.48f
                    val nodePaint = Paint().apply {
                        isAntiAlias = true
                        textAlign = Paint.Align.CENTER
                        isFakeBoldText = true
                        textSize = 20f
                    }
                    val stepNumPaint = Paint().apply {
                        isAntiAlias = true
                        textAlign = Paint.Align.CENTER
                        textSize = 17f
                    }

                    for (i in 0 until count) {
                        val cx = spacing * (i + 0.68f)
                        val isNodeActive = i == stepIndex && activeFault == null
                        val isFaultNode = activeFault != null && i == 1

                        if (i < count - 1) {
                            val nextX = spacing * (i + 1.68f)
                            val wireBroken = activeFault != null && i == 1
                            drawLine(
                                color = if (wireBroken) Color.Red.copy(alpha = 0.4f) else if (i == stepIndex) activeColor else outlineCol,
                                start = Offset(cx + 34f, cy),
                                end = Offset(nextX - 34f, cy),
                                strokeWidth = if (i == stepIndex) 5f else 2.5f
                            )
                            if (i == stepIndex && !wireBroken) {
                                val px = (cx + 34f) + ((nextX - 34f) - (cx + 34f)) * packetPhase
                                drawCircle(activeColor, radius = 8f, center = Offset(px, cy))
                                drawCircle(Color.White, radius = 3.5f, center = Offset(px, cy))
                            }
                        }

                        drawRoundRect(
                            color = surfaceHigh,
                            topLeft = Offset(cx - 36f, cy - 28f),
                            size = Size(72f, 56f),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        drawRoundRect(
                            color = when {
                                isFaultNode -> Color.Red
                                isNodeActive -> activeColor
                                else -> outlineCol
                            },
                            topLeft = Offset(cx - 36f, cy - 28f),
                            size = Size(72f, 56f),
                            cornerRadius = CornerRadius(12f, 12f),
                            style = Stroke(width = if (isNodeActive || isFaultNode) 4.2f else 2f)
                        )

                        val shortComp = steps.getOrNull(i)?.activeComponent?.split(" ")?.firstOrNull()?.take(7) ?: "S${i + 1}"
                        drawIntoCanvas { canvas ->
                            nodePaint.color = if (isNodeActive) activeColor.toArgb() else onSurfCol.toArgb()
                            canvas.nativeCanvas.drawText(shortComp, cx, cy + 6f, nodePaint)
                            stepNumPaint.color = Color(0xFF94A3B8).toArgb()
                            canvas.nativeCanvas.drawText("Step ${i + 1}", cx, cy + 48f, stepNumPaint)
                        }
                    }
                }
                Text("Active Block: ${currentStep.activeComponent}  |  Signal: ${currentStep.signalType.label}", style = MaterialTheme.typography.labelMedium, color = activeColor)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = activeFault?.outcomeSummary ?: currentStep.explanation,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = activeFault?.engineeringReason ?: currentStep.liveSignalNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Playback Controls
        item {
            BenchPanelCard {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CrispPillButton(
                        text = if (isPlaying) "Pause" else "Play",
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier.weight(1f).testTag("hiw_play_pause")
                    )
                    CrispOutlinedPillButton(
                        text = "Replay",
                        onClick = { stepIndex = 0; packetPhase = 0f; activeFaultId = null },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CrispOutlinedPillButton(
                        text = "Prev Step",
                        onClick = { stepIndex = (stepIndex - 1 + steps.size) % steps.size; activeFaultId = null },
                        modifier = Modifier.weight(1f)
                    )
                    CrispOutlinedPillButton(
                        text = "Next Step",
                        onClick = { stepIndex = (stepIndex + 1) % steps.size; activeFaultId = null },
                        modifier = Modifier.weight(1f)
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(steps.indices.toList()) { i ->
                        FilterChip(
                            selected = stepIndex == i && activeFaultId == null,
                            onClick = { stepIndex = i; activeFaultId = null },
                            label = { Text("Step ${i + 1}", maxLines = 1, softWrap = false) }
                        )
                    }
                }
                Text("Animation Speed: ${String.format("%.1fx", speed)}", style = MaterialTheme.typography.labelSmall)
                Slider(value = speed, onValueChange = { speed = it }, valueRange = 0.5f..2.0f)
            }
        }

        // What Happens If a Component Is Removed? (Fault Demos)
        item {
            BenchPanelCard(accentColor = MaterialTheme.colorScheme.error) {
                Text("What Happens If a Component Is Removed?", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                Text("Toggle a fault below to inspect real electrical consequences:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                project.faultDemos.forEach { fault ->
                    val active = activeFaultId == fault.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeFaultId = if (active) null else fault.id }
                            .testTag("fault_demo_${fault.id}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (active) "ACTIVE FAULT: ${fault.title} (Tap to restore)" else "Simulate Fault: ${fault.title}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
                            )
                            Text("Target: ${fault.componentAffected}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                CrispOutlinedPillButton(
                    text = "Open Project Simulator",
                    onClick = { onNavigate("project_sim/${project.id}") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
