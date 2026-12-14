package com.example.robobench.ui.screens

import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.robobench.domain.engine.CircuitComponentType
import com.example.robobench.domain.engine.ErcSeverity
import com.example.robobench.domain.engine.PlacedComponent
import com.example.robobench.domain.engine.WireSignalKind
import com.example.robobench.ui.CircuitViewMode
import com.example.robobench.ui.RoboBenchViewModel
import com.example.robobench.ui.components.BenchPanelCard
import com.example.robobench.ui.components.CrispOutlinedPillButton
import com.example.robobench.ui.components.CrispPillButton
import com.example.robobench.ui.components.FidelityBadge
import com.example.robobench.ui.components.OscilloscopePlot
import com.example.robobench.ui.components.PlotSeries
import com.example.robobench.ui.components.SegmentedPillBar
import com.example.robobench.ui.components.TelemetryMetricBox
import com.example.ui.theme.BenchAmber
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot

@Composable
fun CircuitBuilderScreen(
    vm: RoboBenchViewModel
) {
    val state by vm.circuitState.collectAsStateWithLifecycle()
    val savedCircuits by vm.savedCircuits.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var saveBanner by remember { mutableStateOf<String?>(null) }
    var wireToast by remember { mutableStateOf<String?>(null) }
    var flowPhase by remember { mutableFloatStateOf(0f) }

    // Canvas interaction mode: false = Move/Select, true = Wire Connect Mode
    var wireMode by rememberSaveable { mutableStateOf(false) }

    // Live drag-to-wire rubber-band preview state (world coordinates)
    var dragWireStart by remember { mutableStateOf<Pair<String, String>?>(null) }
    var dragWireCurrentWorld by remember { mutableStateOf<Offset?>(null) }
    var dragWireHoverTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    // Zoom & Pan state for Schematic / Breadboard / Module canvas
    var zoomScale by rememberSaveable { mutableFloatStateOf(1.0f) }
    var panX by rememberSaveable { mutableFloatStateOf(0f) }
    var panY by rememberSaveable { mutableFloatStateOf(0f) }
    var zoomAnimJob by remember { mutableStateOf<Job?>(null) }

    fun animateZoomTo(targetZoom: Float, resetPan: Boolean = false) {
        zoomAnimJob?.cancel()
        val clamped = targetZoom.coerceIn(0.55f, 3.0f)
        val startZoom = zoomScale
        val startPanX = panX
        val startPanY = panY
        zoomAnimJob = coroutineScope.launch {
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
            ) { t, _ ->
                zoomScale = startZoom + (clamped - startZoom) * t
                if (resetPan) {
                    panX = startPanX * (1f - t)
                    panY = startPanY * (1f - t)
                }
            }
        }
    }

    // Progressive oscilloscope sweep animation triggered on every Simulate click
    val scopeSweep = remember { Animatable(1f) }
    LaunchedEffect(state.simulationRunCount) {
        scopeSweep.snapTo(0.08f)
        scopeSweep.animateTo(1f, animationSpec = tween(durationMillis = 480))
    }

    val hasActiveCurrent = remember(state.simulationResult) {
        state.simulationResult?.componentCurrentsMa?.values?.any { abs(it) > 0.1 } == true
    }

    LaunchedEffect(hasActiveCurrent) {
        while (hasActiveCurrent) {
            delay(40L)
            flowPhase = (flowPhase + 0.03f) % 1f
        }
    }

    val selectedComp = state.components.firstOrNull { it.id == state.selectedComponentId }
    var valueDraft by remember(selectedComp?.id, selectedComp?.value) {
        mutableStateOf(selectedComp?.value?.toString() ?: "")
    }

    val paletteItems = CircuitComponentType.entries.filter {
        searchQuery.isBlank() || it.displayName.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("circuit_builder_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.circuitName,
                    onValueChange = { vm.updateCircuitName(it) },
                    label = { Text("Circuit Name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.padding(4.dp))
                CrispPillButton(
                    text = "Save",
                    onClick = {
                        focusManager.clearFocus()
                        vm.saveCurrentCircuitToRoom()
                        saveBanner = "Saved '${state.circuitName}' locally."
                    },
                    modifier = Modifier.testTag("save_circuit_btn")
                )
            }
            saveBanner?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
            }
            Spacer(Modifier.height(8.dp))
            SegmentedPillBar(
                items = CircuitViewMode.entries.map { it.label },
                selectedIndex = CircuitViewMode.entries.indexOf(state.viewMode),
                onSelect = { idx ->
                    focusManager.clearFocus()
                    vm.setCircuitViewMode(CircuitViewMode.entries[idx])
                }
            )
        }

        // Interactive Zoomable Canvas — Visually Distinct Schematic, Breadboard & PCB Module Views
        item {
            val gridColor = MaterialTheme.colorScheme.outlineVariant
            val bgColor = when (state.viewMode) {
                CircuitViewMode.SCHEMATIC -> Color(0xFF071222) // Blueprint CAD Schematic Slate
                CircuitViewMode.BREADBOARD -> Color(0xFF1D2733) // Protoboard Mat
                CircuitViewMode.MODULE -> Color(0xFF0B1418) // Dark Hardware Workbench
            }
            val primaryColor = MaterialTheme.colorScheme.primary
            val secondaryColor = MaterialTheme.colorScheme.secondary
            val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh

            val modeCaption = when (state.viewMode) {
                CircuitViewMode.SCHEMATIC -> "IEEE CAD Schematic · Symbols & Orthogonal Nets"
                CircuitViewMode.BREADBOARD -> "Solderless Breadboard · Rails, Holes & Jumpers"
                CircuitViewMode.MODULE -> "PCB Breakout Modules · Headers & Cable Harness"
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(bgColor)
                    .border(
                        width = 1.5.dp,
                        color = when (state.viewMode) {
                            CircuitViewMode.SCHEMATIC -> PhosphorCyan.copy(alpha = 0.65f)
                            CircuitViewMode.BREADBOARD -> BenchAmber.copy(alpha = 0.65f)
                            CircuitViewMode.MODULE -> SignalEmerald.copy(alpha = 0.7f)
                        },
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(10.dp)
            ) {
                // Header + Move/Wire Mode + Zoom Controls Bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Move vs Wire Tool Switcher Pill
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xCC0F172A))
                            .border(1.dp, Color(0xFF334155), CircleShape)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (!wireMode) PhosphorCyan else Color.Transparent)
                                .clickable {
                                    wireMode = false
                                    vm.clearPendingWire()
                                    dragWireStart = null
                                    dragWireCurrentWorld = null
                                    dragWireHoverTarget = null
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("circuit_mode_move"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.OpenWith,
                                contentDescription = "Move mode",
                                tint = if (!wireMode) Color(0xFF071222) else Color(0xFF94A3B8),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                "Move",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (!wireMode) Color(0xFF071222) else Color(0xFFCBD5E1),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (wireMode) SignalEmerald else Color.Transparent)
                                .clickable {
                                    focusManager.clearFocus()
                                    wireMode = true
                                    wireToast = null
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("circuit_mode_wire"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.Timeline,
                                contentDescription = "Wire mode",
                                tint = if (wireMode) Color(0xFF071222) else SignalEmerald,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                "Wire",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (wireMode) Color(0xFF071222) else SignalEmerald,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(Modifier.width(6.dp))

                    // Smooth Zoom Pill Toolbar (-, 100%, +, Fit)
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xCC0F172A))
                            .border(1.dp, Color(0xFF334155), CircleShape)
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { animateZoomTo(zoomScale - 0.25f) }
                                .testTag("circuit_zoom_out"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Zoom out", tint = PhosphorCyan, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = "${(zoomScale * 100).toInt()}%",
                            style = MonoMetricStyle.copy(fontSize = 11.sp),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { animateZoomTo(zoomScale + 0.25f) }
                                .testTag("circuit_zoom_in"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Zoom in", tint = PhosphorCyan, modifier = Modifier.size(16.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { animateZoomTo(1.0f, resetPan = true) }
                                .testTag("circuit_zoom_reset"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CenterFocusStrong, contentDescription = "Reset zoom", tint = BenchAmber, modifier = Modifier.size(15.dp))
                        }
                    }
                }

                // Contextual status & wiring instruction strip
                val pending = state.pendingWireFrom
                val pendingLabel = pending?.let { (cid, pin) ->
                    val cl = state.components.firstOrNull { it.id == cid }?.label ?: cid
                    "$cl:$pin"
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            pendingLabel != null -> "Wire from $pendingLabel → tap or drop on target pin"
                            wireMode -> "Wire Mode: Drag pin → pin, or tap two pins to connect"
                            wireToast != null -> wireToast!!
                            else -> modeCaption
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (wireMode || pendingLabel != null) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = when {
                            pendingLabel != null -> BenchAmber
                            wireMode -> SignalEmerald
                            wireToast != null -> SignalEmerald
                            state.viewMode == CircuitViewMode.SCHEMATIC -> PhosphorCyan
                            state.viewMode == CircuitViewMode.BREADBOARD -> BenchAmber
                            else -> SignalEmerald
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (pending != null) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF334155))
                                .clickable { vm.clearPendingWire() }
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel wire", tint = Color.White, modifier = Modifier.size(12.dp))
                            Text("Cancel", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Stable updated state holders so pointerInput(Unit) NEVER restarts mid-pinch or mid-drag!
                val latestComponents by rememberUpdatedState(state.components)
                val latestViewMode by rememberUpdatedState(state.viewMode)
                val latestWireMode by rememberUpdatedState(wireMode)
                val latestPendingWire by rememberUpdatedState(state.pendingWireFrom)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(324.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clipToBounds()
                        .testTag("circuit_canvas")
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    val firstDown = awaitFirstDown(requireUnconsumed = false)
                                    zoomAnimJob?.cancel()

                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val usableH = (h - 42f).coerceAtLeast(120f)
                                    val pivot = Offset(w / 2f, usableH / 2f)

                                    fun screenToWorld(p: Offset): Offset = Offset(
                                        (p.x - pivot.x - panX) / zoomScale + pivot.x,
                                        (p.y - pivot.y - panY) / zoomScale + pivot.y
                                    )

                                    fun findNearestPin(
                                        worldPos: Offset,
                                        exclude: Pair<String, String>? = null,
                                        hitRadiusWorld: Float = (40f / zoomScale).coerceIn(26f, 56f)
                                    ): Triple<PlacedComponent, String, Offset>? {
                                        val comps = latestComponents
                                        val mode = latestViewMode
                                        var best: Triple<PlacedComponent, String, Offset>? = null
                                        var bestDist = hitRadiusWorld
                                        for (c in comps) {
                                            for (pin in c.type.pins) {
                                                if (exclude != null && exclude.first == c.id && exclude.second == pin) continue
                                                val anchor = computePinAnchor(c, pin, w, usableH, mode)
                                                val d = hypot(anchor.x - worldPos.x, anchor.y - worldPos.y)
                                                if (d < bestDist) {
                                                    bestDist = d
                                                    best = Triple(c, pin, anchor)
                                                }
                                            }
                                        }
                                        return best
                                    }

                                    val downWorld = screenToWorld(firstDown.position)
                                    val isWiringActive = latestWireMode || latestPendingWire != null

                                    // Check pin hit first if in Wire Mode or finishing a pending wire
                                    val hitPinDown = if (isWiringActive) findNearestPin(downWorld) else null
                                    val hitComp = if (!isWiringActive) {
                                        latestComponents.minByOrNull { c ->
                                            val ctr = computeCompCenter(c, w, usableH)
                                            hypot(ctr.x - downWorld.x, ctr.y - downWorld.y)
                                        }?.takeIf { c ->
                                            val ctr = computeCompCenter(c, w, usableH)
                                            hypot(ctr.x - downWorld.x, ctr.y - downWorld.y) < 76f
                                        }
                                    } else null

                                    if (hitComp != null) {
                                        vm.selectCircuitComponent(hitComp.id)
                                    }

                                    var movedTotal = 0f
                                    var didMultiTouch = false
                                    var activeDragPin: Pair<String, String>? = if (hitPinDown != null && latestWireMode) {
                                        hitPinDown.first.id to hitPinDown.second
                                    } else null
                                    var lastWorldPos = downWorld

                                    if (activeDragPin != null) {
                                        dragWireStart = activeDragPin
                                        dragWireCurrentWorld = hitPinDown!!.third
                                        dragWireHoverTarget = null
                                    }

                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val activePointers = event.changes.filter { it.pressed }
                                        if (activePointers.isEmpty()) break

                                        if (activePointers.size >= 2) {
                                            if (!didMultiTouch) {
                                                didMultiTouch = true
                                                dragWireStart = null
                                                dragWireCurrentWorld = null
                                                dragWireHoverTarget = null
                                                activeDragPin = null
                                            }
                                            val zChange = event.calculateZoom()
                                            val pChange = event.calculatePan()
                                            if (zChange != 1f || pChange != Offset.Zero) {
                                                val oldZoom = zoomScale
                                                val newZoom = (oldZoom * zChange).coerceIn(0.55f, 3.0f)
                                                val zoomRatio = newZoom / oldZoom
                                                val centroid = event.calculateCentroid(useCurrent = true)
                                                val relX = centroid.x - pivot.x
                                                val relY = centroid.y - pivot.y
                                                val maxPanX = w * 0.55f * newZoom + w * 0.25f
                                                val maxPanY = usableH * 0.55f * newZoom + usableH * 0.25f
                                                panX = (relX - (relX - panX) * zoomRatio + pChange.x).coerceIn(-maxPanX, maxPanX)
                                                panY = (relY - (relY - panY) * zoomRatio + pChange.y).coerceIn(-maxPanY, maxPanY)
                                                zoomScale = newZoom
                                                event.changes.forEach { it.consume() }
                                            }
                                        } else if (!didMultiTouch) {
                                            val change = activePointers.first()
                                            val delta = change.positionChange()
                                            if (delta != Offset.Zero) {
                                                movedTotal += hypot(delta.x, delta.y)
                                                lastWorldPos = screenToWorld(change.position)
                                                change.consume()

                                                if (activeDragPin != null) {
                                                    dragWireCurrentWorld = lastWorldPos
                                                    val snapTarget = findNearestPin(lastWorldPos, exclude = activeDragPin)
                                                    dragWireHoverTarget = snapTarget?.let { it.first.id to it.second }
                                                } else if (hitComp != null) {
                                                    vm.moveCircuitComponent(
                                                        hitComp.id,
                                                        delta.x / (zoomScale * w),
                                                        delta.y / (zoomScale * usableH)
                                                    )
                                                } else {
                                                    val maxPanX = w * 0.55f * zoomScale + w * 0.25f
                                                    val maxPanY = usableH * 0.55f * zoomScale + usableH * 0.25f
                                                    panX = (panX + delta.x).coerceIn(-maxPanX, maxPanX)
                                                    panY = (panY + delta.y).coerceIn(-maxPanY, maxPanY)
                                                }
                                            }
                                        }
                                    }

                                    // Pointer released — complete drag-to-wire or tap-to-wire!
                                    if (!didMultiTouch) {
                                        if (activeDragPin != null && movedTotal >= 14f) {
                                            // User dragged a wire from activeDragPin to lastWorldPos
                                            val dropPin = findNearestPin(lastWorldPos, exclude = activeDragPin)
                                            if (dropPin != null) {
                                                val fromLbl = latestComponents.firstOrNull { it.id == activeDragPin!!.first }?.label ?: activeDragPin!!.first
                                                val ok = vm.connectWire(
                                                    activeDragPin!!.first,
                                                    activeDragPin!!.second,
                                                    dropPin.first.id,
                                                    dropPin.second
                                                )
                                                if (ok) {
                                                    wireToast = "Connected $fromLbl:${activeDragPin!!.second} ↔ ${dropPin.first.label}:${dropPin.second}"
                                                }
                                            }
                                        } else if (movedTotal < 14f) {
                                            if (hitPinDown != null && isWiringActive) {
                                                val prev = latestPendingWire
                                                vm.tapPinForWiring(hitPinDown.first.id, hitPinDown.second)
                                                if (prev != null && !(prev.first == hitPinDown.first.id && prev.second == hitPinDown.second)) {
                                                    val fromLbl = latestComponents.firstOrNull { it.id == prev.first }?.label ?: prev.first
                                                    wireToast = "Connected $fromLbl:${prev.second} ↔ ${hitPinDown.first.label}:${hitPinDown.second}"
                                                }
                                            } else if (hitComp == null) {
                                                focusManager.clearFocus()
                                                if (latestPendingWire != null && hitPinDown == null) {
                                                    vm.clearPendingWire()
                                                }
                                            }
                                        }
                                    }

                                    dragWireStart = null
                                    dragWireCurrentWorld = null
                                    dragWireHoverTarget = null
                                }
                            }
                    ) {
                        val w = size.width
                        val h = size.height
                        val usableH = h - 42f
                        val pivot = Offset(w / 2f, usableH / 2f)

                        withTransform({
                            translate(left = panX, top = panY)
                            scale(scaleX = zoomScale, scaleY = zoomScale, pivot = pivot)
                        }) {
                            // 1. Distinct Mode-Specific Background Backdrop
                            when (state.viewMode) {
                                CircuitViewMode.SCHEMATIC -> {
                                    // Crisp blueprint drafting grid (major + minor)
                                    val minor = 24f
                                    var gx = 0f
                                    while (gx <= w) {
                                        val isMajor = (gx.toInt() % 96 == 0)
                                        drawLine(
                                            PhosphorCyan.copy(alpha = if (isMajor) 0.16f else 0.06f),
                                            Offset(gx, 0f), Offset(gx, usableH),
                                            strokeWidth = if (isMajor) 1.4f else 0.8f
                                        )
                                        gx += minor
                                    }
                                    var gy = 0f
                                    while (gy <= usableH) {
                                        val isMajor = (gy.toInt() % 96 == 0)
                                        drawLine(
                                            PhosphorCyan.copy(alpha = if (isMajor) 0.16f else 0.06f),
                                            Offset(0f, gy), Offset(w, gy),
                                            strokeWidth = if (isMajor) 1.4f else 0.8f
                                        )
                                        gy += minor
                                    }
                                }
                                CircuitViewMode.BREADBOARD -> {
                                    // Protoboard white-slate body with +5V / GND rails & DIP trench
                                    drawRoundRect(
                                        Color(0xFF263344),
                                        topLeft = Offset(10f, 8f),
                                        size = Size(w - 20f, usableH - 16f),
                                        cornerRadius = CornerRadius(14f, 14f)
                                    )
                                    drawLine(WirePowerColor.copy(alpha = 0.85f), Offset(22f, 22f), Offset(w - 22f, 22f), 4f)
                                    drawLine(WireGroundColor.copy(alpha = 0.9f), Offset(22f, usableH - 20f), Offset(w - 22f, usableH - 20f), 4f)
                                    // Center DIP channel trench
                                    drawRect(Color(0xFF141C26), topLeft = Offset(22f, usableH * 0.5f - 7f), size = Size(w - 44f, 14f))
                                    var gx = 32f
                                    while (gx < w - 24f) {
                                        var gy = 38f
                                        while (gy < usableH - 30f) {
                                            if (abs(gy - usableH * 0.5f) > 12f) {
                                                drawCircle(Color(0xFF0F172A), 3f, Offset(gx, gy))
                                                drawCircle(Color(0xFF64748B).copy(alpha = 0.5f), 3f, Offset(gx, gy), style = Stroke(0.8f))
                                            }
                                            gy += 22f
                                        }
                                        gx += 22f
                                    }
                                }
                                CircuitViewMode.MODULE -> {
                                    // ESD Hardware Mat dotted alignment matrix
                                    val step = 32f
                                    var gx = step
                                    while (gx < w) {
                                        var gy = step
                                        while (gy < usableH) {
                                            drawCircle(SignalEmerald.copy(alpha = 0.16f), 1.8f, Offset(gx, gy))
                                            gy += step
                                        }
                                        gx += step
                                    }
                                }
                            }

                            fun compCenter(c: PlacedComponent): Offset = computeCompCenter(c, w, usableH)

                            fun pinAnchor(c: PlacedComponent, pinName: String): Offset =
                                computePinAnchor(c, pinName, w, usableH, state.viewMode)

                            // 2. Draw Wires (Orthogonal CAD traces in Schematic vs Curved Ribbon Jumpers in Breadboard & Module!)
                            state.wires.forEach { wire ->
                                val a = state.components.firstOrNull { it.id == wire.fromCompId } ?: return@forEach
                                val b = state.components.firstOrNull { it.id == wire.toCompId } ?: return@forEach
                                val start = pinAnchor(a, wire.fromPin)
                                val end = pinAnchor(b, wire.toPin)
                                val wireCol = when (wire.signalKind) {
                                    WireSignalKind.POWER -> WirePowerColor
                                    WireSignalKind.GROUND -> WireGroundColor
                                    WireSignalKind.ANALOG -> WireAnalogColor
                                    WireSignalKind.DIGITAL -> WireDigitalColor
                                    WireSignalKind.DATA -> WireDataColor
                                }

                                if (state.viewMode == CircuitViewMode.SCHEMATIC) {
                                    // Crisp orthogonal Manhattan schematic routing
                                    val mid = Offset(end.x, start.y)
                                    drawLine(wireCol.copy(alpha = 0.25f), start, mid, strokeWidth = 8f, cap = StrokeCap.Round)
                                    drawLine(wireCol.copy(alpha = 0.25f), mid, end, strokeWidth = 8f, cap = StrokeCap.Round)
                                    drawLine(wireCol, start, mid, strokeWidth = 3.2f, cap = StrokeCap.Round)
                                    drawLine(wireCol, mid, end, strokeWidth = 3.2f, cap = StrokeCap.Round)
                                    drawCircle(wireCol, radius = 4.2f, center = mid)

                                    if (hasActiveCurrent) {
                                        val seg1 = hypot(mid.x - start.x, mid.y - start.y)
                                        val seg2 = hypot(end.x - mid.x, end.y - mid.y)
                                        val totalLen = (seg1 + seg2).coerceAtLeast(1f)
                                        for (k in 0..2) {
                                            val t = ((flowPhase + k / 3f) % 1f) * totalLen
                                            val pt = if (t <= seg1) {
                                                val f = (t / seg1.coerceAtLeast(1f))
                                                Offset(start.x + (mid.x - start.x) * f, start.y + (mid.y - start.y) * f)
                                            } else {
                                                val f = ((t - seg1) / seg2.coerceAtLeast(1f))
                                                Offset(mid.x + (end.x - mid.x) * f, mid.y + (end.y - mid.y) * f)
                                            }
                                            drawCircle(Color.White, radius = 3.5f, center = pt)
                                        }
                                    }
                                } else {
                                    // Curved Bézier insulated jumper / JST harness cable for Breadboard & Module views
                                    val ctrl1 = Offset(start.x + (end.x - start.x) * 0.25f, start.y - 34f)
                                    val ctrl2 = Offset(end.x - (end.x - start.x) * 0.25f, end.y + 34f)
                                    val cablePath = Path().apply {
                                        moveTo(start.x, start.y)
                                        cubicTo(ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y, end.x, end.y)
                                    }
                                    // Outer cable insulation sleeve
                                    drawPath(cablePath, Color(0xFF020617).copy(alpha = 0.55f), style = Stroke(width = 9f, cap = StrokeCap.Round))
                                    drawPath(cablePath, wireCol, style = Stroke(width = 5.2f, cap = StrokeCap.Round))
                                    // Black JST connector boots at cable ends
                                    drawCircle(Color(0xFF1E293B), 6.5f, start)
                                    drawCircle(Color(0xFF1E293B), 6.5f, end)
                                    drawCircle(wireCol, 3.5f, start)
                                    drawCircle(wireCol, 3.5f, end)

                                    if (hasActiveCurrent) {
                                        for (k in 0..2) {
                                            val t = (flowPhase + k / 3f) % 1f
                                            val omt = 1f - t
                                            val px = omt * omt * omt * start.x + 3 * omt * omt * t * ctrl1.x + 3 * omt * t * t * ctrl2.x + t * t * t * end.x
                                            val py = omt * omt * omt * start.y + 3 * omt * omt * t * ctrl1.y + 3 * omt * t * t * ctrl2.y + t * t * t * end.y
                                            drawCircle(Color.White, radius = 3.5f, center = Offset(px, py))
                                        }
                                    }
                                }
                            }

                            // 3. Draw Components with Mode-Specific Rendering!
                            val sim = state.simulationResult
                            val labelPaint = Paint().apply {
                                isAntiAlias = true
                                textAlign = Paint.Align.CENTER
                                isFakeBoldText = true
                                textSize = 21f
                            }
                            val subPaint = Paint().apply {
                                isAntiAlias = true
                                textAlign = Paint.Align.CENTER
                                textSize = 17f
                            }
                            val pinPaint = Paint().apply {
                                isAntiAlias = true
                                textAlign = Paint.Align.CENTER
                                isFakeBoldText = true
                                textSize = 14f
                            }

                            state.components.forEach { comp ->
                                val ctr = compCenter(comp)
                                val cx = ctr.x
                                val cy = ctr.y
                                val isSelected = comp.id == state.selectedComponentId
                                val liveMa = sim?.componentCurrentsMa?.get(comp.id)?.let { abs(it) } ?: 0.0

                                val compAccent = when (comp.type) {
                                    CircuitComponentType.DC_SOURCE -> WirePowerColor
                                    CircuitComponentType.GROUND -> WireGroundColor
                                    CircuitComponentType.LED -> BenchAmber
                                    CircuitComponentType.RESISTOR -> PhosphorCyan
                                    CircuitComponentType.CAPACITOR -> TraceChannelA
                                    CircuitComponentType.ARDUINO_UNO, CircuitComponentType.ESP32 -> SignalEmerald
                                    CircuitComponentType.DC_MOTOR -> WireDataColor
                                    CircuitComponentType.HC_SR04 -> WireDigitalColor
                                    else -> primaryColor
                                }

                                val valFmt = if (comp.value == comp.value.toLong().toDouble()) {
                                    "${comp.value.toLong()}${comp.type.valueUnit}"
                                } else {
                                    "${String.format("%.1f", comp.value)}${comp.type.valueUnit}"
                                }

                                when (state.viewMode) {
                                    CircuitViewMode.SCHEMATIC -> {
                                        // Pure IEEE CAD Schematic Node (lightweight drafting box + crisp symbol)
                                        val boxW = 88f
                                        val boxH = 52f
                                        val topLeft = Offset(cx - boxW / 2f, cy - boxH / 2f)

                                        if (isSelected) {
                                            drawRoundRect(
                                                color = secondaryColor.copy(alpha = 0.2f),
                                                topLeft = Offset(topLeft.x - 6f, topLeft.y - 6f),
                                                size = Size(boxW + 12f, boxH + 12f),
                                                cornerRadius = CornerRadius(12f, 12f)
                                            )
                                            drawRoundRect(
                                                color = secondaryColor,
                                                topLeft = Offset(topLeft.x - 4f, topLeft.y - 4f),
                                                size = Size(boxW + 8f, boxH + 8f),
                                                cornerRadius = CornerRadius(10f, 10f),
                                                style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
                                            )
                                        }

                                        // Subtle blueprint halo behind symbol
                                        drawRoundRect(
                                            color = Color(0xCC0A192F),
                                            topLeft = topLeft,
                                            size = Size(boxW, boxH),
                                            cornerRadius = CornerRadius(8f, 8f)
                                        )
                                        drawRoundRect(
                                            color = compAccent.copy(alpha = 0.5f),
                                            topLeft = topLeft,
                                            size = Size(boxW, boxH),
                                            cornerRadius = CornerRadius(8f, 8f),
                                            style = Stroke(1.5f)
                                        )

                                        if (comp.type == CircuitComponentType.LED && liveMa > 0.5) {
                                            val glowCol = if (liveMa > 25.0) Color(0xFFEF4444) else BenchAmber
                                            drawCircle(
                                                Brush.radialGradient(listOf(glowCol.copy(alpha = 0.5f), Color.Transparent), ctr, 54f),
                                                54f, ctr
                                            )
                                        }

                                        rotate(degrees = comp.rotationDeg.toFloat(), pivot = ctr) {
                                            drawSchematicSymbol(comp.type, ctr, compAccent, comp.value, liveMa)
                                        }

                                        comp.type.pins.forEach { pin ->
                                            val anchor = pinAnchor(comp, pin)
                                            val isPending = state.pendingWireFrom == (comp.id to pin) || dragWireStart == (comp.id to pin)
                                            val isHoverSnap = dragWireHoverTarget == (comp.id to pin)
                                            if (wireMode || isPending || isHoverSnap) {
                                                val haloCol = when {
                                                    isHoverSnap -> SignalEmerald
                                                    isPending -> BenchAmber
                                                    else -> SignalEmerald.copy(alpha = 0.7f)
                                                }
                                                drawCircle(haloCol.copy(alpha = 0.25f), if (isPending || isHoverSnap) 16f else 12f, anchor)
                                                drawCircle(haloCol, if (isPending || isHoverSnap) 12f else 9f, anchor, style = Stroke(2.2f))
                                            }
                                            drawCircle(
                                                if (isPending || isHoverSnap) Color.White else compAccent,
                                                if (isPending || isHoverSnap) 7.5f else 5f,
                                                anchor
                                            )
                                            val shortPin = when (pin) {
                                                "POS", "ANODE" -> "+"
                                                "NEG", "CATHODE" -> "−"
                                                "GND" -> "G"
                                                else -> pin.take(3)
                                            }
                                            drawIntoCanvas { canvas ->
                                                pinPaint.color = Color(0xFFE2E8F0).toArgb()
                                                val px = if (anchor.x < cx) anchor.x - 13f else if (anchor.x > cx) anchor.x + 13f else anchor.x
                                                val py = if (anchor.y < cy - 16f) anchor.y - 9f else anchor.y + 5f
                                                canvas.nativeCanvas.drawText(shortPin, px, py, pinPaint)
                                            }
                                        }

                                        val topLabel = if (comp.type == CircuitComponentType.GROUND) "GND" else "${comp.label} · $valFmt"
                                        val botLabel = if (liveMa > 0.05) "${comp.type.shortKind()} · ${String.format("%.1fmA", liveMa)}" else comp.type.shortKind()
                                        drawIntoCanvas { canvas ->
                                            labelPaint.color = if (isSelected) secondaryColor.toArgb() else Color.White.toArgb()
                                            canvas.nativeCanvas.drawText(topLabel, cx, topLeft.y - 7f, labelPaint)
                                            subPaint.color = if (liveMa > 0.05) SignalEmerald.toArgb() else Color(0xFF94A3B8).toArgb()
                                            canvas.nativeCanvas.drawText(botLabel, cx, topLeft.y + boxH + 17f, subPaint)
                                        }
                                    }

                                    CircuitViewMode.BREADBOARD -> {
                                        // Physical Breadboard Part Styling
                                        val boxW = 96f
                                        val boxH = 50f
                                        val topLeft = Offset(cx - boxW / 2f, cy - boxH / 2f)

                                        if (isSelected) {
                                            drawRoundRect(secondaryColor.copy(alpha = 0.25f), Offset(topLeft.x - 6f, topLeft.y - 6f), Size(boxW + 12f, boxH + 12f), CornerRadius(14f, 14f))
                                        }
                                        drawBreadboardPart(comp, ctr, compAccent, liveMa, isSelected)

                                        comp.type.pins.forEach { pin ->
                                            val anchor = pinAnchor(comp, pin)
                                            val isPending = state.pendingWireFrom == (comp.id to pin) || dragWireStart == (comp.id to pin)
                                            val isHoverSnap = dragWireHoverTarget == (comp.id to pin)
                                            if (wireMode || isPending || isHoverSnap) {
                                                val haloCol = if (isPending) BenchAmber else SignalEmerald
                                                drawCircle(haloCol.copy(alpha = 0.28f), if (isPending || isHoverSnap) 16f else 12f, anchor)
                                                drawCircle(haloCol, if (isPending || isHoverSnap) 12f else 9f, anchor, style = Stroke(2.2f))
                                            }
                                            drawCircle(
                                                if (isPending || isHoverSnap) Color.White else Color(0xFFCBD5E1),
                                                if (isPending || isHoverSnap) 7f else 5.2f,
                                                anchor
                                            )
                                        }
                                        drawIntoCanvas { canvas ->
                                            labelPaint.color = Color.White.toArgb()
                                            canvas.nativeCanvas.drawText("${comp.label} ($valFmt)", cx, topLeft.y - 6f, labelPaint)
                                            if (liveMa > 0.05) {
                                                subPaint.color = BenchAmber.toArgb()
                                                canvas.nativeCanvas.drawText("${String.format("%.1f mA", liveMa)}", cx, topLeft.y + boxH + 16f, subPaint)
                                            }
                                        }
                                    }

                                    CircuitViewMode.MODULE -> {
                                        // Distinct Hardware Breakout PCB Module Board!
                                        val boxW = 124f
                                        val boxH = 74f
                                        val topLeft = Offset(cx - boxW / 2f, cy - boxH / 2f)
                                        val pcbFill = when (comp.type) {
                                            CircuitComponentType.DC_SOURCE -> Color(0xFF3B1219) // Red Power Module PCB
                                            CircuitComponentType.ARDUINO_UNO -> Color(0xFF0A3A4A) // Classic Teal Arduino PCB
                                            CircuitComponentType.ESP32 -> Color(0xFF172033) // Matte Black DevKit PCB
                                            CircuitComponentType.LED -> Color(0xFF33240B) // Warm Indicator Breakout PCB
                                            CircuitComponentType.GROUND -> Color(0xFF1E293B) // Busbar Ground Module
                                            else -> Color(0xFF0E3A2A) // Classic Forest Green Breakout PCB
                                        }

                                        if (isSelected) {
                                            drawRoundRect(
                                                secondaryColor.copy(alpha = 0.28f),
                                                Offset(topLeft.x - 8f, topLeft.y - 8f),
                                                Size(boxW + 16f, boxH + 16f),
                                                CornerRadius(16f, 16f)
                                            )
                                        }

                                        // PCB Board Substrate + Copper Edge Outline
                                        drawRoundRect(pcbFill, topLeft, Size(boxW, boxH), CornerRadius(12f, 12f))
                                        drawRoundRect(
                                            color = if (isSelected) secondaryColor else compAccent,
                                            topLeft = topLeft,
                                            size = Size(boxW, boxH),
                                            cornerRadius = CornerRadius(12f, 12f),
                                            style = Stroke(width = if (isSelected) 3.8f else 2.2f)
                                        )

                                        // Top Silkscreen Header Banner on PCB
                                        drawRoundRect(
                                            color = compAccent.copy(alpha = 0.25f),
                                            topLeft = Offset(topLeft.x + 2f, topLeft.y + 2f),
                                            size = Size(boxW - 4f, 22f),
                                            cornerRadius = CornerRadius(10f, 10f)
                                        )

                                        // 4 Metallic Corner Mounting Holes
                                        val holes = listOf(
                                            Offset(topLeft.x + 9f, topLeft.y + 9f),
                                            Offset(topLeft.x + boxW - 9f, topLeft.y + 9f),
                                            Offset(topLeft.x + 9f, topLeft.y + boxH - 9f),
                                            Offset(topLeft.x + boxW - 9f, topLeft.y + boxH - 9f)
                                        )
                                        holes.forEach { hPos ->
                                            drawCircle(Color(0xFFD4AF37), 4.2f, hPos)
                                            drawCircle(Color(0xFF090D16), 2.1f, hPos)
                                        }

                                        // Onboard SMD Power / Activity LED indicator
                                        val smdPos = Offset(topLeft.x + boxW - 22f, topLeft.y + 13f)
                                        val smdLit = liveMa > 0.1 || comp.type == CircuitComponentType.DC_SOURCE
                                        drawCircle(if (smdLit) SignalEmerald else Color(0xFF475569), 4f, smdPos)

                                        // Gold Pin Header Pads along Left & Right PCB Edges
                                        comp.type.pins.forEach { pin ->
                                            val anchor = pinAnchor(comp, pin)
                                            val isPending = state.pendingWireFrom == (comp.id to pin) || dragWireStart == (comp.id to pin)
                                            val isHoverSnap = dragWireHoverTarget == (comp.id to pin)
                                            if (wireMode || isPending || isHoverSnap) {
                                                val haloCol = if (isPending) BenchAmber else SignalEmerald
                                                drawCircle(haloCol.copy(alpha = 0.28f), if (isPending || isHoverSnap) 17f else 13f, anchor)
                                                drawCircle(haloCol, if (isPending || isHoverSnap) 13f else 9.5f, anchor, style = Stroke(2.2f))
                                            }
                                            // Gold square header pad
                                            drawRoundRect(
                                                color = if (isPending || isHoverSnap) Color.White else Color(0xFFD4AF37),
                                                topLeft = Offset(anchor.x - 6f, anchor.y - 6f),
                                                size = Size(12f, 12f),
                                                cornerRadius = CornerRadius(2.5f, 2.5f)
                                            )
                                            drawCircle(Color(0xFF0F172A), 2.5f, anchor)
                                            // Full silkscreen pin name inside PCB edge
                                            drawIntoCanvas { canvas ->
                                                pinPaint.color = Color(0xFFF8FAFC).toArgb()
                                                val insideX = if (anchor.x < cx) anchor.x + 22f else anchor.x - 22f
                                                canvas.nativeCanvas.drawText(pin.take(5), insideX, anchor.y + 5f, pinPaint)
                                            }
                                        }

                                        // PCB Silkscreen Title, Value & Live Telemetry inside Module Card
                                        drawIntoCanvas { canvas ->
                                            labelPaint.textSize = 17f
                                            labelPaint.color = Color.White.toArgb()
                                            canvas.nativeCanvas.drawText("${comp.label} · ${comp.type.moduleTag()}", cx - 4f, topLeft.y + 18f, labelPaint)

                                            subPaint.textSize = 18f
                                            subPaint.color = compAccent.toArgb()
                                            val specLine = if (comp.type == CircuitComponentType.GROUND) "0.00 V REF" else valFmt
                                            canvas.nativeCanvas.drawText(specLine, cx, cy + 12f, subPaint)

                                            if (liveMa > 0.05) {
                                                subPaint.textSize = 15f
                                                subPaint.color = SignalEmerald.toArgb()
                                                canvas.nativeCanvas.drawText("ACTIVE · ${String.format("%.1f mA", liveMa)}", cx, topLeft.y + boxH - 8f, subPaint)
                                            }
                                            labelPaint.textSize = 21f
                                            subPaint.textSize = 17f
                                        }
                                    }
                                }
                            }

                            // 4. Live Rubber-Band Wire Preview while dragging pin-to-pin!
                            val dStart = dragWireStart
                            val dEnd = dragWireCurrentWorld
                            if (dStart != null && dEnd != null) {
                                val srcComp = state.components.firstOrNull { it.id == dStart.first }
                                if (srcComp != null) {
                                    val startPt = pinAnchor(srcComp, dStart.second)
                                    val snappedEnd = dragWireHoverTarget?.let { (tid, tpin) ->
                                        state.components.firstOrNull { it.id == tid }?.let { pinAnchor(it, tpin) }
                                    } ?: dEnd
                                    val previewCol = if (dragWireHoverTarget != null) SignalEmerald else BenchAmber
                                    drawLine(
                                        color = previewCol.copy(alpha = 0.35f),
                                        start = startPt,
                                        end = snappedEnd,
                                        strokeWidth = 9f,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = previewCol,
                                        start = startPt,
                                        end = snappedEnd,
                                        strokeWidth = 3.8f,
                                        cap = StrokeCap.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                                    )
                                    drawCircle(previewCol, 7f, snappedEnd)
                                }
                            }
                        }
                    }

                    // Component quick-select chips overlay along bottom of canvas
                    LazyRow(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(state.components, key = { it.id }) { comp ->
                            val selected = comp.id == state.selectedComponentId
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                                modifier = Modifier.clickable {
                                    focusManager.clearFocus()
                                    vm.selectCircuitComponent(comp.id)
                                }
                            ) {
                                Text(
                                    text = "${comp.label} (${comp.type.shortKind()})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dedicated Quick Wire Connector & Active Wire List (Always Accessible!)
        item {
            var fromCompId by remember(state.components) {
                mutableStateOf(state.components.firstOrNull()?.id ?: "")
            }
            val fromComp = state.components.firstOrNull { it.id == fromCompId } ?: state.components.firstOrNull()
            var fromPin by remember(fromComp?.id) {
                mutableStateOf(fromComp?.type?.pins?.firstOrNull() ?: "")
            }

            var toCompId by remember(state.components) {
                mutableStateOf(state.components.getOrNull(1)?.id ?: state.components.firstOrNull()?.id ?: "")
            }
            val toComp = state.components.firstOrNull { it.id == toCompId } ?: state.components.lastOrNull()
            var toPin by remember(toComp?.id) {
                mutableStateOf(toComp?.type?.pins?.firstOrNull() ?: "")
            }

            BenchPanelCard(accentColor = SignalEmerald) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Wire Connections", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Switch to Wire mode on canvas or connect any two pins below",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FidelityBadge("${state.wires.size} Wires", SignalEmerald)
                }

                if (state.components.size >= 2 && fromComp != null && toComp != null) {
                    Text("From Component & Pin", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.components, key = { "from_${it.id}" }) { c ->
                            FilterChip(
                                selected = fromComp.id == c.id,
                                onClick = { fromCompId = c.id },
                                label = { Text("${c.label} (${c.type.shortKind()})", maxLines = 1, softWrap = false) },
                                shape = CircleShape
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(fromComp.type.pins) { p ->
                            FilterChip(
                                selected = fromPin == p,
                                onClick = { fromPin = p },
                                label = { Text(p, maxLines = 1, softWrap = false) },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PhosphorCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = PhosphorCyan
                                )
                            )
                        }
                    }

                    Text("To Component & Pin", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.components, key = { "to_${it.id}" }) { c ->
                            FilterChip(
                                selected = toComp.id == c.id,
                                onClick = { toCompId = c.id },
                                label = { Text("${c.label} (${c.type.shortKind()})", maxLines = 1, softWrap = false) },
                                shape = CircleShape
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(toComp.type.pins) { p ->
                            FilterChip(
                                selected = toPin == p,
                                onClick = { toPin = p },
                                label = { Text(p, maxLines = 1, softWrap = false) },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SignalEmerald.copy(alpha = 0.2f),
                                    selectedLabelColor = SignalEmerald
                                )
                            )
                        }
                    }

                    CrispPillButton(
                        text = "Connect ${fromComp.label}:$fromPin ↔ ${toComp.label}:$toPin",
                        icon = Icons.Default.Timeline,
                        onClick = {
                            focusManager.clearFocus()
                            val ok = vm.connectWire(fromComp.id, fromPin, toComp.id, toPin)
                            wireToast = if (ok) {
                                "Connected ${fromComp.label}:$fromPin ↔ ${toComp.label}:$toPin"
                            } else {
                                "Wire already exists or same pin selected"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_connect_wire_btn")
                    )
                }

                if (state.wires.isNotEmpty()) {
                    Text("Active Wires (tap to remove):", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.wires, key = { "wire_chip_${it.id}" }) { w ->
                            val fromLbl = state.components.firstOrNull { it.id == w.fromCompId }?.label ?: w.fromCompId
                            val toLbl = state.components.firstOrNull { it.id == w.toCompId }?.label ?: w.toCompId
                            FilterChip(
                                selected = false,
                                onClick = { vm.deleteWire(w.id) },
                                shape = CircleShape,
                                label = { Text("$fromLbl:${w.fromPin} ↔ $toLbl:${w.toPin} ×", maxLines = 1, softWrap = false) }
                            )
                        }
                    }
                }
            }
        }

        // ERC Validation + Live Interactive Dual-Channel Virtual Oscilloscope (Right below canvas for instant feedback!)
        item {
            val sim = state.simulationResult
            val hasErcError = sim?.ercFindings?.any { it.severity == ErcSeverity.ERROR } == true
            val hasErcWarning = sim?.ercFindings?.any { it.severity == ErcSeverity.WARNING } == true
            val ercAccent = when {
                hasErcError -> MaterialTheme.colorScheme.error
                hasErcWarning -> BenchAmber
                else -> SignalEmerald
            }
            val ercBadgeText = when {
                hasErcError -> "ERC ERROR · #${state.simulationRunCount}"
                hasErcWarning -> "ERC WARN · #${state.simulationRunCount}"
                else -> "ERC PASS · #${state.simulationRunCount}"
            }

            BenchPanelCard(accentColor = ercAccent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ERC & Virtual Scope",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        FidelityBadge(ercBadgeText, ercAccent)
                    }
                    Spacer(Modifier.width(8.dp))
                    CrispPillButton(
                        text = "Simulate",
                        icon = Icons.Default.PlayArrow,
                        onClick = {
                            focusManager.clearFocus()
                            vm.runCircuitSimulation()
                        },
                        modifier = Modifier.testTag("run_circuit_sim_btn")
                    )
                }

                if (sim != null) {
                    Text(sim.summary, style = MaterialTheme.typography.bodyMedium)

                    // Color-coded ERC Rules Box
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        sim.ercFindings.forEach { f ->
                            val col = when (f.severity) {
                                ErcSeverity.ERROR -> MaterialTheme.colorScheme.error
                                ErcSeverity.WARNING -> BenchAmber
                                ErcSeverity.INFO -> SignalEmerald
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = col.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, col.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "[${f.severity.name}] ${f.title}: ${f.detail}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = col,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    // Interactive Node Voltage Probe Selector
                    if (sim.nodeVoltages.isNotEmpty() && !hasErcError) {
                        Text(
                            text = "Tap a Node to Move Virtual Scope CH1 Probe:",
                            style = MaterialTheme.typography.labelMedium,
                            color = PhosphorCyan
                        )
                        val nodeEntries = remember(sim.nodeVoltages, state.components) {
                            sim.nodeVoltages.entries.map { (pinKey, volts) ->
                                val parts = pinKey.split(":")
                                val cLbl = state.components.firstOrNull { it.id == parts.getOrNull(0) }?.label ?: parts.getOrNull(0).orEmpty()
                                Triple(pinKey, "$cLbl:${parts.getOrNull(1).orEmpty()}", volts)
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(nodeEntries, key = { it.first }) { (pinKey, displayLbl, volts) ->
                                val isProbed = state.selectedProbeNode == pinKey ||
                                    (state.selectedProbeNode == null && sim.probeNodeLabel == displayLbl)
                                FilterChip(
                                    selected = isProbed,
                                    onClick = { vm.selectCircuitProbeNode(pinKey) },
                                    label = {
                                        Text(
                                            "$displayLbl (${String.format("%.2f", volts)}V)",
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    },
                                    shape = CircleShape,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PhosphorCyan.copy(alpha = 0.22f),
                                        selectedLabelColor = PhosphorCyan
                                    )
                                )
                            }
                        }
                    }

                    // Digital Multimeter Current & Power Readouts
                    if (sim.componentCurrentsMa.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            sim.componentCurrentsMa.entries.take(3).forEachIndexed { idx, (cid, iMa) ->
                                val lbl = state.components.firstOrNull { it.id == cid }?.label ?: cid
                                val accent = when (idx) { 0 -> TraceChannelA; 1 -> TraceChannelB; else -> TraceChannelC }
                                TelemetryMetricBox(
                                    label = "I($lbl)",
                                    value = String.format("%.1f mA", abs(iMa)),
                                    accent = accent,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Live Sweeping Dual-Channel Virtual Oscilloscope
                    if (hasErcError) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Virtual Oscilloscope paused due to ERC Error above. Fix the error and tap Simulate.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else if (sim.scopeSamples.size >= 2) {
                        val visibleCount = (sim.scopeSamples.size * scopeSweep.value).toInt().coerceIn(2, sim.scopeSamples.size)
                        val ch1Slice = sim.scopeSamples.take(visibleCount)
                        val seriesList = buildList {
                            add(PlotSeries("CH1 ${sim.probeNodeLabel} (V)", TraceChannelA, ch1Slice))
                            if (sim.scopeCurrentSamples.size >= 2 && sim.scopeCurrentSamples.any { abs(it.second) > 0.05 }) {
                                val curCount = (sim.scopeCurrentSamples.size * scopeSweep.value).toInt().coerceIn(2, sim.scopeCurrentSamples.size)
                                add(PlotSeries("CH2 I (mA)", TraceChannelB, sim.scopeCurrentSamples.take(curCount)))
                            }
                        }
                        OscilloscopePlot(
                            series = seriesList,
                            xLabel = "Time (ms)",
                            yLabel = "Virtual Oscilloscope · Run #${state.simulationRunCount}",
                            modifier = Modifier.fillMaxWidth().height(195.dp)
                        )
                    }
                }
            }
        }

        // Add Components Palette
        item {
            BenchPanelCard {
                Text("Component Palette (Tap to Add)", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search Resistors, LED, Arduino, ESP32, HC-SR04, Motor...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(paletteItems) { type ->
                        OutlinedButton(
                            onClick = {
                                focusManager.clearFocus()
                                vm.addCircuitComponent(type)
                            },
                            modifier = Modifier.testTag("add_comp_${type.name.lowercase()}")
                        ) {
                            Text("+ ${type.displayName}", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        // Selected Component Inspector & Intelligent Pin Wiring
        if (selectedComp != null) {
            item {
                BenchPanelCard(accentColor = MaterialTheme.colorScheme.secondary) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Inspector: ${selectedComp.label} (${selectedComp.type.displayName})",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.padding(4.dp))
                        Text("Rot ${selectedComp.rotationDeg}°", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                    }
                    OutlinedTextField(
                        value = valueDraft,
                        onValueChange = {
                            valueDraft = it
                            it.toDoubleOrNull()?.let { v -> vm.updateSelectedComponentValue(v) }
                        },
                        label = { Text("Value (${selectedComp.type.valueUnit})") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        CrispOutlinedPillButton(text = "Rotate", onClick = { focusManager.clearFocus(); vm.rotateSelectedComponent() }, modifier = Modifier.weight(1f))
                        CrispOutlinedPillButton(text = "Copy", onClick = { focusManager.clearFocus(); vm.duplicateSelectedComponent() }, modifier = Modifier.weight(1f))
                        CrispOutlinedPillButton(text = "Delete", onClick = { focusManager.clearFocus(); vm.deleteSelectedComponent() }, modifier = Modifier.weight(1f))
                    }

                    Text(
                        text = if (state.pendingWireFrom == null) {
                            "Pin Wiring: Tap a pin below to start a wire, then select another component's pin."
                        } else {
                            "Wiring from ${state.pendingWireFrom!!.first}:${state.pendingWireFrom!!.second} → Tap destination pin:"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.pendingWireFrom != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(selectedComp.type.pins) { pin ->
                            val isPending = state.pendingWireFrom == (selectedComp.id to pin)
                            FilterChip(
                                selected = isPending,
                                onClick = {
                                    focusManager.clearFocus()
                                    vm.tapPinForWiring(selectedComp.id, pin)
                                },
                                label = { Text(pin, maxLines = 1, softWrap = false) },
                                modifier = Modifier.testTag("pin_${selectedComp.id}_$pin")
                            )
                        }
                    }

                    if (state.wires.isNotEmpty()) {
                        Text("Active Wires (${state.wires.size}) — tap to remove:", style = MaterialTheme.typography.labelSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.wires, key = { it.id }) { w ->
                                val fromLbl = state.components.firstOrNull { it.id == w.fromCompId }?.label ?: w.fromCompId
                                val toLbl = state.components.firstOrNull { it.id == w.toCompId }?.label ?: w.toCompId
                                FilterChip(
                                    selected = false,
                                    onClick = { vm.deleteWire(w.id) },
                                    label = { Text("$fromLbl:${w.fromPin} ↔ $toLbl:${w.toPin} ×", maxLines = 1, softWrap = false) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Saved Circuits List
        if (savedCircuits.isNotEmpty()) {
            item {
                BenchPanelCard {
                    Text("Saved Local Circuits (${savedCircuits.size})", style = MaterialTheme.typography.titleMedium)
                    savedCircuits.forEach { sc ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sc.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(sc.validationSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.padding(4.dp))
                            CrispOutlinedPillButton(text = "Load", onClick = { vm.loadSavedCircuit(sc) })
                        }
                    }
                }
            }
        }
    }
}

private fun computeCompCenter(c: PlacedComponent, w: Float, usableH: Float): Offset =
    Offset(c.x * w, (c.y * usableH).coerceIn(48f, usableH - 42f))

private fun computePinAnchor(
    c: PlacedComponent,
    pinName: String,
    w: Float,
    usableH: Float,
    viewMode: CircuitViewMode
): Offset {
    val ctr = computeCompCenter(c, w, usableH)
    val halfW = when (viewMode) {
        CircuitViewMode.MODULE -> 62f
        CircuitViewMode.BREADBOARD -> 48f
        CircuitViewMode.SCHEMATIC -> 44f
    }
    val idx = c.type.pins.indexOf(pinName).coerceAtLeast(0)
    return when {
        c.type == CircuitComponentType.GROUND && viewMode != CircuitViewMode.MODULE ->
            Offset(ctr.x, ctr.y - 24f)
        c.type.pins.size == 2 ->
            if (idx == 0) Offset(ctr.x - halfW, ctr.y) else Offset(ctr.x + halfW, ctr.y)
        else -> {
            val sideLeft = idx < (c.type.pins.size + 1) / 2
            val rowIdx = if (sideLeft) idx else idx - (c.type.pins.size + 1) / 2
            val yOff = -12f + rowIdx * 24f
            Offset(if (sideLeft) ctr.x - halfW else ctr.x + halfW, ctr.y + yOff)
        }
    }
}

private fun CircuitComponentType.shortKind(): String = when (this) {
    CircuitComponentType.DC_SOURCE -> "Battery"
    CircuitComponentType.GROUND -> "Ground"
    CircuitComponentType.RESISTOR -> "Resistor"
    CircuitComponentType.CAPACITOR -> "Capacitor"
    CircuitComponentType.LED -> "LED"
    CircuitComponentType.SWITCH -> "Switch"
    CircuitComponentType.NPN_BJT -> "NPN BJT"
    CircuitComponentType.ARDUINO_UNO -> "Arduino"
    CircuitComponentType.ESP32 -> "ESP32"
    CircuitComponentType.HC_SR04 -> "Ultrasonic"
    CircuitComponentType.DC_MOTOR -> "DC Motor"
}

private fun CircuitComponentType.moduleTag(): String = when (this) {
    CircuitComponentType.DC_SOURCE -> "PSU MOD"
    CircuitComponentType.GROUND -> "GND BUS"
    CircuitComponentType.RESISTOR -> "RES MOD"
    CircuitComponentType.CAPACITOR -> "CAP MOD"
    CircuitComponentType.LED -> "LED MOD"
    CircuitComponentType.SWITCH -> "BTN MOD"
    CircuitComponentType.NPN_BJT -> "DRV MOD"
    CircuitComponentType.ARDUINO_UNO -> "UNO PCB"
    CircuitComponentType.ESP32 -> "ESP32"
    CircuitComponentType.HC_SR04 -> "SONAR"
    CircuitComponentType.DC_MOTOR -> "MOTOR"
}

/**
 * Physical component visual representation for Breadboard View.
 */
private fun DrawScope.drawBreadboardPart(
    comp: PlacedComponent,
    ctr: Offset,
    accent: Color,
    liveMa: Double,
    isSelected: Boolean
) {
    val cx = ctr.x
    val cy = ctr.y
    when (comp.type) {
        CircuitComponentType.RESISTOR -> {
            drawLine(Color(0xFFCBD5E1), Offset(cx - 46f, cy), Offset(cx + 46f, cy), 4f)
            drawRoundRect(Color(0xFFE5C494), Offset(cx - 28f, cy - 12f), Size(56f, 24f), CornerRadius(10f, 10f))
            // Resistor color stripes
            drawRect(Color(0xFFDC2626), Offset(cx - 18f, cy - 12f), Size(5f, 24f))
            drawRect(Color(0xFFDC2626), Offset(cx - 8f, cy - 12f), Size(5f, 24f))
            drawRect(Color(0xFF7C3F19), Offset(cx + 2f, cy - 12f), Size(5f, 24f))
            drawRect(Color(0xFFD4AF37), Offset(cx + 15f, cy - 12f), Size(4f, 24f))
        }
        CircuitComponentType.LED -> {
            drawLine(Color(0xFFCBD5E1), Offset(cx - 46f, cy), Offset(cx + 46f, cy), 3.5f)
            val ledCol = if (liveMa > 25.0) Color(0xFFEF4444) else BenchAmber
            if (liveMa > 0.5) {
                drawCircle(Brush.radialGradient(listOf(ledCol.copy(alpha = 0.65f), Color.Transparent), ctr, 48f), 48f, ctr)
            }
            drawCircle(ledCol.copy(alpha = if (liveMa > 0.5) 0.95f else 0.4f), 19f, ctr)
            drawCircle(Color.White.copy(alpha = 0.7f), 6f, Offset(cx - 6f, cy - 6f))
        }
        CircuitComponentType.DC_SOURCE -> {
            drawRoundRect(Color(0xFF1E293B), Offset(cx - 34f, cy - 20f), Size(68f, 40f), CornerRadius(8f, 8f))
            drawRoundRect(WirePowerColor, Offset(cx - 34f, cy - 20f), Size(22f, 40f), CornerRadius(8f, 8f))
            drawRoundRect(if (isSelected) BenchAmber else Color(0xFF94A3B8), Offset(cx - 34f, cy - 20f), Size(68f, 40f), CornerRadius(8f, 8f), style = Stroke(2.2f))
        }
        else -> {
            drawRoundRect(Color(0xFF1E293B), Offset(cx - 38f, cy - 20f), Size(76f, 40f), CornerRadius(8f, 8f))
            drawRoundRect(if (isSelected) BenchAmber else accent, Offset(cx - 38f, cy - 20f), Size(76f, 40f), CornerRadius(8f, 8f), style = Stroke(2.2f))
            drawSchematicSymbol(comp.type, ctr, accent, comp.value, liveMa)
        }
    }
}

/**
 * Draws crisp IEEE/IEC schematic symbols centered at [center] for Schematic View.
 */
private fun DrawScope.drawSchematicSymbol(
    type: CircuitComponentType,
    center: Offset,
    accent: Color,
    value: Double,
    liveMa: Double
) {
    val cx = center.x
    val cy = center.y
    val stroke = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    when (type) {
        CircuitComponentType.DC_SOURCE -> {
            drawLine(accent, Offset(cx - 34f, cy), Offset(cx - 8f, cy), 3f)
            drawLine(accent, Offset(cx + 8f, cy), Offset(cx + 34f, cy), 3f)
            drawLine(accent, Offset(cx - 8f, cy - 16f), Offset(cx - 8f, cy + 16f), 3.4f)
            drawLine(accent, Offset(cx + 8f, cy - 9f), Offset(cx + 8f, cy + 9f), 5.8f)
            drawLine(Color.White, Offset(cx - 22f, cy - 11f), Offset(cx - 14f, cy - 11f), 2.2f)
            drawLine(Color.White, Offset(cx - 18f, cy - 15f), Offset(cx - 18f, cy - 7f), 2.2f)
        }
        CircuitComponentType.GROUND -> {
            drawLine(accent, Offset(cx, cy - 18f), Offset(cx, cy - 2f), 3.2f)
            drawLine(accent, Offset(cx - 18f, cy - 2f), Offset(cx + 18f, cy - 2f), 3.4f)
            drawLine(accent, Offset(cx - 12f, cy + 6f), Offset(cx + 12f, cy + 6f), 3.2f)
            drawLine(accent, Offset(cx - 5f, cy + 14f), Offset(cx + 5f, cy + 14f), 3.0f)
        }
        CircuitComponentType.RESISTOR -> {
            val path = Path().apply {
                moveTo(cx - 34f, cy)
                lineTo(cx - 22f, cy)
                lineTo(cx - 17f, cy - 11f)
                lineTo(cx - 10f, cy + 11f)
                lineTo(cx - 3f, cy - 11f)
                lineTo(cx + 4f, cy + 11f)
                lineTo(cx + 11f, cy - 11f)
                lineTo(cx + 18f, cy + 11f)
                lineTo(cx + 22f, cy)
                lineTo(cx + 34f, cy)
            }
            drawPath(path, accent, style = stroke)
        }
        CircuitComponentType.CAPACITOR -> {
            drawLine(accent, Offset(cx - 34f, cy), Offset(cx - 6f, cy), 3.2f)
            drawLine(accent, Offset(cx + 6f, cy), Offset(cx + 34f, cy), 3.2f)
            drawLine(accent, Offset(cx - 6f, cy - 15f), Offset(cx - 6f, cy + 15f), 4f)
            drawLine(accent, Offset(cx + 6f, cy - 15f), Offset(cx + 6f, cy + 15f), 4f)
        }
        CircuitComponentType.LED -> {
            val ledCol = if (liveMa > 25.0) Color(0xFFEF4444) else if (liveMa > 0.5) BenchAmber else accent
            drawLine(ledCol, Offset(cx - 34f, cy), Offset(cx - 10f, cy), 3f)
            drawLine(ledCol, Offset(cx + 10f, cy), Offset(cx + 34f, cy), 3f)
            val tri = Path().apply {
                moveTo(cx - 10f, cy - 12f)
                lineTo(cx - 10f, cy + 12f)
                lineTo(cx + 10f, cy)
                close()
            }
            drawPath(tri, ledCol.copy(alpha = if (liveMa > 0.5) 0.55f else 0.18f))
            drawPath(tri, ledCol, style = stroke)
            drawLine(ledCol, Offset(cx + 10f, cy - 13f), Offset(cx + 10f, cy + 13f), 3.6f)
            drawLine(ledCol, Offset(cx - 1f, cy - 13f), Offset(cx + 7f, cy - 21f), 2.4f)
            drawLine(ledCol, Offset(cx + 8f, cy - 11f), Offset(cx + 16f, cy - 19f), 2.4f)
        }
        CircuitComponentType.SWITCH -> {
            drawLine(accent, Offset(cx - 34f, cy), Offset(cx - 14f, cy), 3f)
            drawLine(accent, Offset(cx + 14f, cy), Offset(cx + 34f, cy), 3f)
            drawCircle(accent, 4f, Offset(cx - 14f, cy))
            drawCircle(accent, 4f, Offset(cx + 14f, cy))
            val isClosed = value >= 0.5
            drawLine(
                color = if (isClosed) SignalEmerald else BenchAmber,
                start = Offset(cx - 14f, cy),
                end = if (isClosed) Offset(cx + 14f, cy) else Offset(cx + 12f, cy - 14f),
                strokeWidth = 3.5f,
                cap = StrokeCap.Round
            )
        }
        CircuitComponentType.NPN_BJT -> {
            drawCircle(accent.copy(alpha = 0.2f), 18f, center)
            drawCircle(accent, 18f, center, style = Stroke(2.2f))
            drawLine(accent, Offset(cx - 28f, cy), Offset(cx - 6f, cy), 3f)
            drawLine(accent, Offset(cx - 6f, cy - 11f), Offset(cx - 6f, cy + 11f), 3.5f)
            drawLine(accent, Offset(cx - 6f, cy - 5f), Offset(cx + 12f, cy - 16f), 3f)
            drawLine(accent, Offset(cx - 6f, cy + 5f), Offset(cx + 12f, cy + 16f), 3f)
        }
        CircuitComponentType.ARDUINO_UNO, CircuitComponentType.ESP32 -> {
            drawRoundRect(accent.copy(alpha = 0.22f), Offset(cx - 26f, cy - 16f), Size(52f, 32f), CornerRadius(6f, 6f))
            drawRoundRect(accent, Offset(cx - 26f, cy - 16f), Size(52f, 32f), CornerRadius(6f, 6f), style = Stroke(2.4f))
            drawIntoCanvas { canvas ->
                val p = Paint().apply {
                    isAntiAlias = true
                    color = Color.White.toArgb()
                    textSize = 18f
                    isFakeBoldText = true
                    textAlign = Paint.Align.CENTER
                }
                canvas.nativeCanvas.drawText(if (type == CircuitComponentType.ARDUINO_UNO) "UNO" else "ESP32", cx, cy + 6f, p)
            }
        }
        CircuitComponentType.HC_SR04 -> {
            drawCircle(accent.copy(alpha = 0.2f), 11f, Offset(cx - 14f, cy))
            drawCircle(accent, 11f, Offset(cx - 14f, cy), style = Stroke(2.5f))
            drawCircle(accent.copy(alpha = 0.2f), 11f, Offset(cx + 14f, cy))
            drawCircle(accent, 11f, Offset(cx + 14f, cy), style = Stroke(2.5f))
            drawCircle(accent, 3f, Offset(cx - 14f, cy))
            drawCircle(accent, 3f, Offset(cx + 14f, cy))
        }
        CircuitComponentType.DC_MOTOR -> {
            drawLine(accent, Offset(cx - 34f, cy), Offset(cx - 17f, cy), 3f)
            drawLine(accent, Offset(cx + 17f, cy), Offset(cx + 34f, cy), 3f)
            drawCircle(accent.copy(alpha = 0.22f), 17f, center)
            drawCircle(accent, 17f, center, style = Stroke(2.8f))
            drawIntoCanvas { canvas ->
                val p = Paint().apply {
                    isAntiAlias = true
                    color = Color.White.toArgb()
                    textSize = 22f
                    isFakeBoldText = true
                    textAlign = Paint.Align.CENTER
                }
                canvas.nativeCanvas.drawText("M", cx, cy + 8f, p)
            }
        }
    }
}
