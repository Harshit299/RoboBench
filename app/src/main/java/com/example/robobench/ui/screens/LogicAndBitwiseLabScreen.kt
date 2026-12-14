package com.example.robobench.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.robobench.domain.engine.BitwiseOpType
import com.example.robobench.domain.engine.LogicBitwiseEngine
import com.example.robobench.domain.engine.LogicGateType
import com.example.robobench.ui.components.BenchPanelCard
import com.example.robobench.ui.components.FidelityBadge
import com.example.robobench.ui.components.ModernSectionHeader
import com.example.robobench.ui.components.SegmentedPillBar
import com.example.robobench.ui.components.TelemetryMetricBox
import com.example.ui.theme.BenchAmber
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.MonoMetricStyle
import com.example.ui.theme.PhosphorCyan
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.ProbeCrimson

@Composable
fun LogicAndBitwiseLabScreen() {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("logic_bitwise_lab_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SegmentedPillBar(
                items = listOf("Logic Gates", "Bitwise Ops", "Circuits & Expr"),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it }
            )
        }

        when (selectedTab) {
            0 -> item { LogicGatesBench() }
            1 -> item { BitwiseOperationsBench() }
            else -> item { CombinationalAndExprBench() }
        }
    }
}

@Composable
private fun LogicGatesBench() {
    var selectedGate by remember { mutableStateOf(LogicGateType.AND) }
    var inputA by rememberSaveable { mutableStateOf(true) }
    var inputB by rememberSaveable { mutableStateOf(false) }

    val output = remember(selectedGate, inputA, inputB) {
        LogicBitwiseEngine.evalGate(selectedGate, inputA, inputB)
    }
    val table = remember(selectedGate) { LogicBitwiseEngine.truthTable(selectedGate) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Gate Selector Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(LogicGateType.entries) { gate ->
                val selected = gate == selectedGate
                FilterChip(
                    selected = selected,
                    onClick = { selectedGate = gate },
                    label = { Text(gate.shortName, maxLines = 1, softWrap = false) },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                        selectedLabelColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier.testTag("gate_chip_${gate.name.lowercase()}")
                )
            }
        }

        // Interactive IEEE Gate Visualizer Card
        BenchPanelCard(accentColor = if (output) SignalEmerald else PhosphorCyan) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        selectedGate.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        "Tap input pads on the schematic or toggle buttons below",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FidelityBadge(
                    label = if (output) "OUT = 1 (HIGH)" else "OUT = 0 (LOW)",
                    accent = if (output) SignalEmerald else BenchAmber
                )
            }

            LogicGateInteractiveCanvas(
                gate = selectedGate,
                inputA = inputA,
                inputB = inputB,
                output = output,
                onToggleA = { inputA = !inputA },
                onToggleB = { inputB = !inputB }
            )

            // Tactile Toggle Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LogicToggleTile(
                    label = "Input A",
                    state = inputA,
                    onClick = { inputA = !inputA },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("logic_toggle_a")
                )
                if (!selectedGate.isUnary) {
                    LogicToggleTile(
                        label = "Input B",
                        state = inputB,
                        onClick = { inputB = !inputB },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("logic_toggle_b")
                    )
                }
                LogicOutputTile(
                    label = "Output Y",
                    state = output,
                    modifier = Modifier.weight(1f)
                )
            }

            // Boolean & De Morgan Formula Box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, PhosphorCyan.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            selectedGate.booleanFormula,
                            style = MonoMetricStyle.copy(fontSize = 15.sp),
                            color = PhosphorCyan
                        )
                        Text(
                            selectedGate.deMorganAlt,
                            style = MonoMetricStyle.copy(fontSize = 12.sp),
                            color = ElectricViolet
                        )
                    }
                    Text(
                        selectedGate.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Interactive Truth Table Card
        BenchPanelCard(accentColor = ElectricViolet) {
            ModernSectionHeader(
                title = "Interactive Truth Table",
                subtitle = "Tap any row to drive the gate inputs",
                accent = ElectricViolet
            )

            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f))
                    .padding(vertical = 8.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("A", style = MonoMetricStyle.copy(fontSize = 13.sp), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                if (!selectedGate.isUnary) {
                    Text("B", style = MonoMetricStyle.copy(fontSize = 13.sp), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                }
                Text("Y (${selectedGate.shortName})", style = MonoMetricStyle.copy(fontSize = 13.sp), color = PhosphorCyan, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center)
            }

            table.forEach { row ->
                val isActive = row.a == inputA && (selectedGate.isUnary || row.b == inputB)
                val rowBg by animateColorAsState(
                    targetValue = if (isActive) PhosphorCyan.copy(alpha = 0.18f) else Color.Transparent,
                    label = "tt_row_bg"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(rowBg)
                        .border(
                            width = if (isActive) 1.dp else 0.5.dp,
                            color = if (isActive) PhosphorCyan else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            inputA = row.a
                            if (row.b != null) inputB = row.b
                        }
                        .padding(vertical = 9.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (row.a) "1" else "0",
                        style = MonoMetricStyle.copy(fontSize = 14.sp),
                        color = if (row.a) SignalEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    if (!selectedGate.isUnary && row.b != null) {
                        Text(
                            if (row.b) "1" else "0",
                            style = MonoMetricStyle.copy(fontSize = 14.sp),
                            color = if (row.b) SignalEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                    }
                    Box(
                        modifier = Modifier.weight(1.2f),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = (if (row.output) SignalEmerald else ProbeCrimson).copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = if (row.output) "1 (HIGH)" else "0 (LOW)",
                                style = MonoMetricStyle.copy(fontSize = 12.sp),
                                color = if (row.output) SignalEmerald else ProbeCrimson,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogicGateInteractiveCanvas(
    gate: LogicGateType,
    inputA: Boolean,
    inputB: Boolean,
    output: Boolean,
    onToggleA: () -> Unit,
    onToggleB: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "logic_pulse")
    val pulseT by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse_t"
    )

    val highColor = SignalEmerald
    val lowColor = Color(0xFF475569)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(178.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF07111F))
            .border(1.dp, PhosphorCyan.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .pointerInput(gate) {
                detectTapGestures { pos ->
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    if (pos.x < w * 0.36f) {
                        if (gate.isUnary) {
                            onToggleA()
                        } else if (pos.y < h * 0.5f) {
                            onToggleA()
                        } else {
                            onToggleB()
                        }
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cy = h * 0.5f

            // Subtle Blueprint Grid
            val step = 28f
            var gx = 0f
            while (gx <= w) {
                drawLine(Color(0xFF0F2138), Offset(gx, 0f), Offset(gx, h), 1f)
                gx += step
            }
            var gy = 0f
            while (gy <= h) {
                drawLine(Color(0xFF0F2138), Offset(0f, gy), Offset(w, gy), 1f)
                gy += step
            }

            val gateLeft = w * 0.36f
            val gateRight = w * 0.64f
            val gateTop = h * 0.22f
            val gateBottom = h * 0.78f
            val gateHeight = gateBottom - gateTop
            val gateWidth = gateRight - gateLeft

            val inAx = w * 0.14f
            val inAy = if (gate.isUnary) cy else h * 0.35f
            val inBy = h * 0.65f
            val outX = w * 0.86f

            // Input Wire A
            val colorA = if (inputA) highColor else lowColor
            drawLine(colorA, Offset(inAx, inAy), Offset(gateLeft + 10f, inAy), strokeWidth = 5f, cap = StrokeCap.Round)
            if (inputA) {
                val px = inAx + (gateLeft - inAx) * pulseT
                drawCircle(Color.White.copy(alpha = 0.85f), radius = 4.5f, center = Offset(px, inAy))
            }

            // Input Pad A
            drawCircle(colorA.copy(alpha = 0.25f), radius = 24f, center = Offset(inAx, inAy))
            drawCircle(colorA, radius = 16f, center = Offset(inAx, inAy))

            // Input Wire B (binary gates)
            if (!gate.isUnary) {
                val colorB = if (inputB) highColor else lowColor
                drawLine(colorB, Offset(inAx, inBy), Offset(gateLeft + 10f, inBy), strokeWidth = 5f, cap = StrokeCap.Round)
                if (inputB) {
                    val px = inAx + (gateLeft - inAx) * pulseT
                    drawCircle(Color.White.copy(alpha = 0.85f), radius = 4.5f, center = Offset(px, inBy))
                }
                drawCircle(colorB.copy(alpha = 0.25f), radius = 24f, center = Offset(inAx, inBy))
                drawCircle(colorB, radius = 16f, center = Offset(inAx, inBy))
            }

            // Output Wire
            val hasBubble = gate in setOf(LogicGateType.NOT, LogicGateType.NAND, LogicGateType.NOR, LogicGateType.XNOR)
            val wireStartX = if (hasBubble) gateRight + 16f else gateRight
            val colorOut = if (output) highColor else lowColor
            drawLine(colorOut, Offset(wireStartX, cy), Offset(outX, cy), strokeWidth = 5f, cap = StrokeCap.Round)
            if (output) {
                val px = wireStartX + (outX - wireStartX) * pulseT
                drawCircle(Color.White.copy(alpha = 0.9f), radius = 4.5f, center = Offset(px, cy))
            }

            // Output LED
            if (output) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SignalEmerald.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(outX, cy),
                        radius = 44f
                    ),
                    radius = 44f,
                    center = Offset(outX, cy)
                )
            }
            drawCircle(Color(0xFF1E293B), radius = 20f, center = Offset(outX, cy))
            drawCircle(colorOut, radius = 14f, center = Offset(outX, cy))
            drawCircle(Color.White.copy(alpha = if (output) 0.6f else 0.12f), radius = 5f, center = Offset(outX - 4f, cy - 4f))

            // Draw IEEE Gate Body
            val bodyStroke = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val bodyFill = Color(0xFF11223A)
            val bodyEdge = PhosphorCyan

            val path = Path()
            when (gate) {
                LogicGateType.AND, LogicGateType.NAND -> {
                    val midX = gateLeft + gateWidth * 0.48f
                    path.moveTo(gateLeft, gateTop)
                    path.lineTo(midX, gateTop)
                    path.arcTo(
                        rect = Rect(midX - gateHeight / 2f, gateTop, gateRight, gateBottom),
                        startAngleDegrees = -90f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false
                    )
                    path.lineTo(gateLeft, gateBottom)
                    path.close()
                }
                LogicGateType.OR, LogicGateType.NOR, LogicGateType.XOR, LogicGateType.XNOR -> {
                    val offset = if (gate == LogicGateType.XOR || gate == LogicGateType.XNOR) 12f else 0f
                    val bx = gateLeft + offset
                    path.moveTo(bx, gateTop)
                    path.quadraticTo(bx + gateWidth * 0.55f, gateTop, gateRight, cy)
                    path.quadraticTo(bx + gateWidth * 0.55f, gateBottom, bx, gateBottom)
                    path.quadraticTo(bx + gateWidth * 0.22f, cy, bx, gateTop)
                    path.close()

                    if (offset > 0f) {
                        val xorArc = Path().apply {
                            moveTo(gateLeft - 2f, gateTop)
                            quadraticTo(gateLeft + gateWidth * 0.2f, cy, gateLeft - 2f, gateBottom)
                        }
                        drawPath(xorArc, bodyEdge, style = bodyStroke)
                    }
                }
                LogicGateType.NOT, LogicGateType.BUFFER -> {
                    path.moveTo(gateLeft + 8f, gateTop)
                    path.lineTo(gateRight, cy)
                    path.lineTo(gateLeft + 8f, gateBottom)
                    path.close()
                }
            }
            drawPath(path, bodyFill)
            drawPath(path, bodyEdge, style = bodyStroke)

            if (hasBubble) {
                drawCircle(bodyFill, radius = 8f, center = Offset(gateRight + 8f, cy))
                drawCircle(BenchAmber, radius = 8f, center = Offset(gateRight + 8f, cy), style = Stroke(3.5f))
            }
        }

        // Crisp Overlay Labels (A, B, Gate Name, Y)
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (gate.isUnary) 0.dp else 32.dp)
        ) {
            Text(
                text = if (inputA) "A=1" else "A=0",
                style = MonoMetricStyle.copy(fontSize = 11.sp),
                color = Color.White,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xAA07111F))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
            if (!gate.isUnary) {
                Text(
                    text = if (inputB) "B=1" else "B=0",
                    style = MonoMetricStyle.copy(fontSize = 11.sp),
                    color = Color.White,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xAA07111F))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Text(
            text = gate.shortName,
            style = MonoMetricStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = PhosphorCyan,
            modifier = Modifier.align(Alignment.Center)
        )

        Text(
            text = if (output) "Y=1" else "Y=0",
            style = MonoMetricStyle.copy(fontSize = 11.sp),
            color = if (output) SignalEmerald else Color(0xFF94A3B8),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp, top = 54.dp)
        )
    }
}

@Composable
private fun LogicToggleTile(
    label: String,
    state: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (state) SignalEmerald else Color(0xFF64748B)
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = if (state) 0.18f else 0.1f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                if (state) "1 · HIGH" else "0 · LOW",
                style = MonoMetricStyle.copy(fontSize = 14.sp),
                color = accent,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun LogicOutputTile(
    label: String,
    state: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = if (state) SignalEmerald else ProbeCrimson
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.2.dp, accent)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                if (state) "1 · ON" else "0 · OFF",
                style = MonoMetricStyle.copy(fontSize = 14.sp),
                color = accent,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun BitwiseOperationsBench() {
    var bitWidth by rememberSaveable { mutableIntStateOf(8) }
    var selectedOp by remember { mutableStateOf(BitwiseOpType.AND) }
    var operandA by rememberSaveable { mutableIntStateOf(0b1010_0101) } // 0xA5 (165)
    var operandB by rememberSaveable { mutableIntStateOf(0b0011_1100) } // 0x3C (60)
    var shiftAmount by rememberSaveable { mutableIntStateOf(2) }
    var inputAText by rememberSaveable { mutableStateOf("165") }
    var inputBText by rememberSaveable { mutableStateOf("60") }

    val mask = LogicBitwiseEngine.maskForWidth(bitWidth)
    val effectiveBOrShift = if (selectedOp.isShift) shiftAmount.coerceIn(0, bitWidth - 1) else (operandB and mask)
    val result = remember(operandA, effectiveBOrShift, selectedOp, bitWidth) {
        LogicBitwiseEngine.evalBitwise(operandA, effectiveBOrShift, selectedOp, bitWidth)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Bit Width & Presets Bar
        BenchPanelCard(accentColor = BenchAmber) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Bitwise & Shift ALU", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text("Tap individual bits or enter decimal/hex", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(8, 16).forEach { w ->
                        FilterChip(
                            selected = bitWidth == w,
                            onClick = {
                                bitWidth = w
                                operandA = operandA and LogicBitwiseEngine.maskForWidth(w)
                                operandB = operandB and LogicBitwiseEngine.maskForWidth(w)
                                shiftAmount = shiftAmount.coerceIn(0, w - 1)
                                inputAText = operandA.toString()
                                inputBText = operandB.toString()
                            },
                            label = { Text("${w}-bit", maxLines = 1, softWrap = false) },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                selectedLabelColor = MaterialTheme.colorScheme.background
                            )
                        )
                    }
                }
            }

            // All 12 Bitwise & Shift Operations
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BitwiseOpType.entries) { op ->
                    FilterChip(
                        selected = op == selectedOp,
                        onClick = { selectedOp = op },
                        label = { Text("${op.symbol} ${op.label.removePrefix("Bitwise ")}", maxLines = 1, softWrap = false) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                            selectedLabelColor = MaterialTheme.colorScheme.background
                        ),
                        modifier = Modifier.testTag("bitwise_op_${op.name.lowercase()}")
                    )
                }
            }

            Text(
                text = selectedOp.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Quick Embedded Register Presets
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val presets = listOf(
                    "Set Bit 3" to { selectedOp = BitwiseOpType.OR; operandB = 1 shl 3; inputBText = operandB.toString() },
                    "Clear Bit 2" to { selectedOp = BitwiseOpType.AND; operandB = (1 shl 2).inv() and mask; inputBText = operandB.toString() },
                    "Toggle Low 4" to { selectedOp = BitwiseOpType.XOR; operandB = 0x0F; inputBText = operandB.toString() },
                    "Extract Low Nibble" to { selectedOp = BitwiseOpType.AND; operandB = 0x0F; inputBText = operandB.toString() },
                    "Swap Nibbles (ROL 4)" to { selectedOp = BitwiseOpType.ROL; shiftAmount = 4 },
                    "Sign Shift (ASR 2)" to { selectedOp = BitwiseOpType.SHR_ARITH; operandA = if (bitWidth == 8) 0x8C else 0x80C0; inputAText = operandA.toString(); shiftAmount = 2 }
                )
                items(presets) { (title, action) ->
                    Surface(
                        shape = CircleShape,
                        color = ElectricViolet.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.4f)),
                        modifier = Modifier.clickable(onClick = action)
                    ) {
                        Text(
                            title,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricViolet,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Interactive Bit Strips Panel
        BenchPanelCard(accentColor = PhosphorCyan) {
            // Operand A
            BitStripSection(
                title = "Operand A",
                value = operandA and mask,
                bitWidth = bitWidth,
                accent = PhosphorCyan,
                interactive = true,
                onToggleBit = { bitIdx ->
                    operandA = (operandA xor (1 shl bitIdx)) and mask
                    inputAText = operandA.toString()
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputAText,
                    onValueChange = { raw ->
                        inputAText = raw
                        parseIntFlexible(raw)?.let { parsed ->
                            operandA = parsed and mask
                        }
                    },
                    label = { Text("A (dec or 0xHex)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bitwise_input_a")
                )

                if (!selectedOp.isUnary && !selectedOp.isShift) {
                    OutlinedTextField(
                        value = inputBText,
                        onValueChange = { raw ->
                            inputBText = raw
                            parseIntFlexible(raw)?.let { parsed ->
                                operandB = parsed and mask
                            }
                        },
                        label = { Text("B (dec or 0xHex)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bitwise_input_b")
                    )
                }
            }

            // Operand B or Shift Control
            if (!selectedOp.isUnary) {
                if (selectedOp.isShift) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Shift / Rotate Distance (N)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                "$shiftAmount bit${if (shiftAmount == 1) "" else "s"}",
                                style = MonoMetricStyle.copy(fontSize = 14.sp),
                                color = BenchAmber
                            )
                        }
                        Slider(
                            value = shiftAmount.toFloat(),
                            onValueChange = { shiftAmount = it.toInt().coerceIn(0, bitWidth - 1) },
                            valueRange = 0f..(bitWidth - 1).toFloat(),
                            steps = (bitWidth - 2).coerceAtLeast(0),
                            modifier = Modifier.testTag("bitwise_shift_slider")
                        )
                    }
                } else {
                    BitStripSection(
                        title = "Operand B (Mask)",
                        value = operandB and mask,
                        bitWidth = bitWidth,
                        accent = BenchAmber,
                        interactive = true,
                        onToggleBit = { bitIdx ->
                            operandB = (operandB xor (1 shl bitIdx)) and mask
                            inputBText = operandB.toString()
                        }
                    )
                }
            }

            // Divider with operator badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f).height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
                FidelityBadge(label = "RESULT  Y = ${selectedOp.symbol}", accent = SignalEmerald)
                Box(modifier = Modifier.weight(1f).height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
            }

            // Result Y Bit Strip
            BitStripSection(
                title = "Result Y",
                value = result.resultMasked,
                bitWidth = bitWidth,
                accent = SignalEmerald,
                interactive = false,
                onToggleBit = {}
            )
        }

        // Telemetry Readout & C Expression
        BenchPanelCard(accentColor = SignalEmerald) {
            ModernSectionHeader(
                title = "Register Telemetry & Flags",
                accent = SignalEmerald
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TelemetryMetricBox("Unsigned", "${result.resultMasked}", SignalEmerald, Modifier.weight(1f))
                TelemetryMetricBox("Signed", "${result.signedResult}", PhosphorCyan, Modifier.weight(1f))
                TelemetryMetricBox("Hex", result.hexStr, BenchAmber, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TelemetryMetricBox("Octal", result.octStr, ElectricViolet, Modifier.weight(1f))
                TelemetryMetricBox("1-Bits", "${result.popCount}/$bitWidth", PhosphorCyan, Modifier.weight(1f))
                TelemetryMetricBox(
                    "Flags",
                    "Z:${if (result.zeroFlag) 1 else 0} N:${if (result.signFlag) 1 else 0} C:${result.carryBit}",
                    BenchAmber,
                    Modifier.weight(1f)
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF07111F),
                border = BorderStroke(1.dp, SignalEmerald.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = result.cExpression,
                    style = MonoMetricStyle.copy(fontSize = 13.sp),
                    color = SignalEmerald,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun BitStripSection(
    title: String,
    value: Int,
    bitWidth: Int,
    accent: Color,
    interactive: Boolean,
    onToggleBit: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
            Text(
                "${LogicBitwiseEngine.formatHex(value, bitWidth)}  ·  $value",
                style = MonoMetricStyle.copy(fontSize = 12.sp),
                color = accent
            )
        }

        // Render rows of 8 bits each (1 row for 8-bit, 2 rows for 16-bit)
        val rows = if (bitWidth == 16) listOf(15 downTo 8, 7 downTo 0) else listOf(7 downTo 0)
        rows.forEach { range ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                range.forEach { bitIdx ->
                    val isOne = ((value ushr bitIdx) and 1) == 1
                    val cellBg by animateColorAsState(
                        targetValue = if (isOne) accent.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        label = "bit_bg_$bitIdx"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(cellBg)
                            .border(
                                width = if (isOne) 1.2.dp else 0.7.dp,
                                color = if (isOne) accent else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .then(
                                if (interactive) Modifier.clickable { onToggleBit(bitIdx) } else Modifier
                            )
                            .padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isOne) "1" else "0",
                            style = MonoMetricStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                            color = if (isOne) accent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "b$bitIdx",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

private fun parseIntFlexible(raw: String): Int? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    return when {
        trimmed.startsWith("0x", ignoreCase = true) -> trimmed.drop(2).toIntOrNull(16)
        trimmed.startsWith("0b", ignoreCase = true) -> trimmed.drop(2).toIntOrNull(2)
        else -> trimmed.toIntOrNull(10)
    }
}

@Composable
private fun CombinationalAndExprBench() {
    val focusManager = LocalFocusManager.current
    var blockMode by rememberSaveable { mutableIntStateOf(0) } // 0: Full Adder, 1: 2:1 MUX, 2: 2-to-4 Decoder

    // Full Adder state
    var faA by rememberSaveable { mutableStateOf(true) }
    var faB by rememberSaveable { mutableStateOf(true) }
    var faCin by rememberSaveable { mutableStateOf(false) }

    // MUX state
    var muxD0 by rememberSaveable { mutableStateOf(true) }
    var muxD1 by rememberSaveable { mutableStateOf(false) }
    var muxSel by rememberSaveable { mutableStateOf(false) }

    // Decoder state
    var decA1 by rememberSaveable { mutableStateOf(true) }
    var decA0 by rememberSaveable { mutableStateOf(false) }
    var decEn by rememberSaveable { mutableStateOf(true) }

    // Boolean Expression state
    var exprText by rememberSaveable { mutableStateOf("(A & B) | (!A & C)") }
    val evalTable = remember(exprText) { LogicBitwiseEngine.generateExpressionTruthTable(exprText) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Interactive Combinational Building Blocks
        BenchPanelCard(accentColor = PhosphorCyan) {
            ModernSectionHeader(
                title = "Combinational Logic Blocks",
                subtitle = "Full Adder, Multiplexer & Decoder",
                accent = PhosphorCyan
            )
            SegmentedPillBar(
                items = listOf("Full Adder", "2:1 MUX", "2→4 Decoder"),
                selectedIndex = blockMode,
                onSelect = { blockMode = it }
            )

            when (blockMode) {
                0 -> {
                    val res = LogicBitwiseEngine.evalFullAdder(faA, faB, faCin)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LogicToggleTile("A", faA, { faA = !faA }, Modifier.weight(1f))
                        LogicToggleTile("B", faB, { faB = !faB }, Modifier.weight(1f))
                        LogicToggleTile("Cin", faCin, { faCin = !faCin }, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LogicOutputTile("Sum (A⊕B⊕Cin)", res.sum, Modifier.weight(1f))
                        LogicOutputTile("Cout (Carry)", res.carryOut, Modifier.weight(1f))
                    }
                    Text(
                        "Binary sum = ${(if (res.carryOut) 2 else 0) + (if (res.sum) 1 else 0)} (binary ${if (res.carryOut) 1 else 0}${if (res.sum) 1 else 0})",
                        style = MonoMetricStyle.copy(fontSize = 12.sp),
                        color = PhosphorCyan
                    )
                }
                1 -> {
                    val y = LogicBitwiseEngine.evalMux2To1(muxD0, muxD1, muxSel)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LogicToggleTile("D0", muxD0, { muxD0 = !muxD0 }, Modifier.weight(1f))
                        LogicToggleTile("D1", muxD1, { muxD1 = !muxD1 }, Modifier.weight(1f))
                        LogicToggleTile("SEL", muxSel, { muxSel = !muxSel }, Modifier.weight(1f))
                    }
                    LogicOutputTile("MUX Output Y = ${if (muxSel) "D1" else "D0"}", y, Modifier.fillMaxWidth())
                }
                else -> {
                    val outs = LogicBitwiseEngine.evalDecoder2To4(decA1, decA0, decEn)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LogicToggleTile("A1 (MSB)", decA1, { decA1 = !decA1 }, Modifier.weight(1f))
                        LogicToggleTile("A0 (LSB)", decA0, { decA0 = !decA0 }, Modifier.weight(1f))
                        LogicToggleTile("EN", decEn, { decEn = !decEn }, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        outs.forEachIndexed { idx, active ->
                            LogicOutputTile("Y$idx", active, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 2. Boolean Expression Evaluator & Truth Table Generator
        BenchPanelCard(accentColor = ElectricViolet) {
            ModernSectionHeader(
                title = "Boolean Expression Evaluator",
                subtitle = "Supports A–D, !, &, |, ^, and parentheses",
                accent = ElectricViolet
            )

            OutlinedTextField(
                value = exprText,
                onValueChange = { exprText = it },
                label = { Text("Expression (e.g. (A & B) | !C)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("boolean_expr_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val exprPresets = listOf(
                    "(A & B) | (!A & C)",
                    "(A ^ B) ^ C",
                    "!(A | B)",
                    "(A & !B) | (!A & B)",
                    "A & (B | C)"
                )
                items(exprPresets) { p ->
                    FilterChip(
                        selected = exprText == p,
                        onClick = {
                            exprText = p
                            focusManager.clearFocus()
                        },
                        label = { Text(p, maxLines = 1, softWrap = false) },
                        shape = CircleShape
                    )
                }
            }

            if (evalTable == null) {
                Text(
                    "Syntax error — use variables A..D, operators !, &, |, ^, and matched parentheses.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ProbeCrimson
                )
            } else {
                val minterms = evalTable.rows.mapIndexedNotNull { idx, (_, out) -> if (out) idx else null }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Variables: ${evalTable.variables.joinToString(", ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FidelityBadge(
                        label = "Σm(${minterms.joinToString(",")})",
                        accent = if (minterms.isEmpty()) BenchAmber else SignalEmerald
                    )
                }

                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f))
                        .padding(vertical = 7.dp, horizontal = 10.dp)
                ) {
                    evalTable.variables.forEach { v ->
                        Text(
                            v.toString(),
                            style = MonoMetricStyle.copy(fontSize = 12.sp),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        "OUT",
                        style = MonoMetricStyle.copy(fontSize = 12.sp),
                        color = ElectricViolet,
                        modifier = Modifier.weight(1.2f),
                        textAlign = TextAlign.Center
                    )
                }

                // Rows
                evalTable.rows.forEach { (vals, out) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (out) SignalEmerald.copy(alpha = 0.09f) else Color.Transparent)
                            .padding(vertical = 5.dp, horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        vals.forEach { bit ->
                            Text(
                                if (bit) "1" else "0",
                                style = MonoMetricStyle.copy(fontSize = 13.sp),
                                color = if (bit) PhosphorCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            if (out) "1" else "0",
                            style = MonoMetricStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                            color = if (out) SignalEmerald else ProbeCrimson,
                            modifier = Modifier.weight(1.2f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
