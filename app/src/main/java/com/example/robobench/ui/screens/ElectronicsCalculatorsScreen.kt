package com.example.robobench.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.robobench.domain.engine.CalcOutput
import com.example.robobench.domain.engine.EngineeringCalculators
import com.example.robobench.ui.RoboBenchViewModel
import com.example.robobench.ui.components.BenchPanelCard
import com.example.robobench.ui.components.CalloutInsightCard
import com.example.robobench.ui.components.CrispOutlinedPillButton
import com.example.robobench.ui.components.CrispPillButton
import com.example.robobench.ui.components.FidelityBadge
import com.example.robobench.ui.components.OscilloscopePlot
import com.example.robobench.ui.components.PlotSeries
import com.example.robobench.ui.components.SegmentedPillBar
import com.example.robobench.ui.components.StudioFilterPill
import com.example.robobench.ui.components.TelemetryMetricBox
import com.example.ui.theme.InstrumentDarkBg
import com.example.ui.theme.LightAmber
import com.example.ui.theme.LightEmerald
import com.example.ui.theme.MonoMetricStyle
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.TraceChannelA
import com.example.ui.theme.TraceChannelB
import com.example.ui.theme.TraceChannelC
import kotlin.math.exp

private enum class CalcTool(val label: String, val suite: String) {
    RC_TIME("RC Charging", "Basic"),
    RESISTOR_COLOR("4/5-Band Resistor", "Basic"),
    OHMS("Ohm's Law", "Basic"),
    LED("LED Resistor", "Basic"),
    DIVIDER("Voltage Divider", "Basic"),
    SERIES_PAR("Series / Parallel R", "Basic"),
    BATTERY_REG("Battery & Regulator", "Basic"),
    RLC("RLC Resonance & AC", "Circuit Analysis"),
    OPAMP("Op-Amp Gain", "Analog"),
    TIMER_555("555 Astable Timer", "Analog"),
    NUM_CONV("Bin/Dec/Hex", "Digital"),
    ADC("ADC Voltage", "Embedded"),
    PWM_TIMER("PWM Timer", "Embedded"),
    ENCODER_RPM("Encoder to RPM", "Sensors & Motors"),
    PCB_TRACE("IPC-2221 PCB Trace", "PCB")
}

private data class ResistorColorSpec(
    val name: String,
    val color: Color,
    val digit: Int? = null,
    val multiplierExp: Int? = null,
    val multiplierLabel: String? = null,
    val tolerancePercent: Double? = null
)

private val EiaDigitColors = listOf(
    ResistorColorSpec("Black", Color(0xFF18181B), digit = 0, multiplierExp = 0, multiplierLabel = "×1Ω"),
    ResistorColorSpec("Brown", Color(0xFF7C3F19), digit = 1, multiplierExp = 1, multiplierLabel = "×10Ω", tolerancePercent = 1.0),
    ResistorColorSpec("Red", Color(0xFFDC2626), digit = 2, multiplierExp = 2, multiplierLabel = "×100Ω", tolerancePercent = 2.0),
    ResistorColorSpec("Orange", Color(0xFFF97316), digit = 3, multiplierExp = 3, multiplierLabel = "×1kΩ"),
    ResistorColorSpec("Yellow", Color(0xFFEAB308), digit = 4, multiplierExp = 4, multiplierLabel = "×10kΩ"),
    ResistorColorSpec("Green", Color(0xFF16A34A), digit = 5, multiplierExp = 5, multiplierLabel = "×100kΩ", tolerancePercent = 0.5),
    ResistorColorSpec("Blue", Color(0xFF2563EB), digit = 6, multiplierExp = 6, multiplierLabel = "×1MΩ", tolerancePercent = 0.25),
    ResistorColorSpec("Violet", Color(0xFF7C3AED), digit = 7, multiplierExp = 7, multiplierLabel = "×10MΩ", tolerancePercent = 0.1),
    ResistorColorSpec("Grey", Color(0xFF6B7280), digit = 8),
    ResistorColorSpec("White", Color(0xFFF8FAFC), digit = 9)
)

private val EiaMultiplierColors = listOf(
    ResistorColorSpec("Silver", Color(0xFFC0C7D1), multiplierExp = -2, multiplierLabel = "×0.01Ω"),
    ResistorColorSpec("Gold", Color(0xFFD4AF37), multiplierExp = -1, multiplierLabel = "×0.1Ω"),
    EiaDigitColors[0],
    EiaDigitColors[1],
    EiaDigitColors[2],
    EiaDigitColors[3],
    EiaDigitColors[4],
    EiaDigitColors[5],
    EiaDigitColors[6]
)

private val EiaToleranceColors = listOf(
    ResistorColorSpec("Brown", Color(0xFF7C3F19), tolerancePercent = 1.0),
    ResistorColorSpec("Red", Color(0xFFDC2626), tolerancePercent = 2.0),
    ResistorColorSpec("Green", Color(0xFF16A34A), tolerancePercent = 0.5),
    ResistorColorSpec("Blue", Color(0xFF2563EB), tolerancePercent = 0.25),
    ResistorColorSpec("Gold", Color(0xFFD4AF37), tolerancePercent = 5.0),
    ResistorColorSpec("Silver", Color(0xFFC0C7D1), tolerancePercent = 10.0)
)

@Composable
fun ElectronicsCalculatorsScreen(
    vm: RoboBenchViewModel,
    onNavigate: (String) -> Unit
) {
    val inputs by vm.calcInputs.collectAsStateWithLifecycle()
    val projects by vm.projects.collectAsStateWithLifecycle()
    val selectedWorkspaceId by vm.selectedWorkspaceProjectId.collectAsStateWithLifecycle()

    var selectedTool by rememberSaveable { mutableStateOf(CalcTool.RC_TIME) }
    var pinnedNotice by rememberSaveable { mutableStateOf<String?>(null) }

    // RC Charging interactive slider states (matching Screenshot 3)
    var rcVoltageV by rememberSaveable { mutableFloatStateOf(3f) }
    var rcResKOhm by rememberSaveable { mutableFloatStateOf(6f) }
    var rcCapUf by rememberSaveable { mutableFloatStateOf(47f) }

    // Ohm's Law solve mode so it's always valid & saveable
    var ohmSolveTarget by rememberSaveable { mutableIntStateOf(0) } // 0=Current I, 1=Voltage V, 2=Resistance R

    // Resistor 4-band & 5-band color state
    var resistorBandCount by rememberSaveable { mutableIntStateOf(4) }
    var b1 by rememberSaveable { mutableIntStateOf(2) }
    var b2 by rememberSaveable { mutableIntStateOf(2) }
    var b3 by rememberSaveable { mutableIntStateOf(0) }
    var multExp by rememberSaveable { mutableIntStateOf(1) }
    var tolerancePct by rememberSaveable { mutableDoubleStateOf(5.0) }

    var opInverting by rememberSaveable { mutableStateOf(false) }
    var numRadix by rememberSaveable { mutableIntStateOf(16) }
    var pcbExternal by rememberSaveable { mutableStateOf(true) }

    val activeTargetProject = remember(projects, selectedWorkspaceId) {
        projects.firstOrNull { it.id == selectedWorkspaceId } ?: projects.firstOrNull()
    }

    val result: CalcOutput = when (selectedTool) {
        CalcTool.OHMS -> when (ohmSolveTarget) {
            0 -> EngineeringCalculators.ohmsLaw(
                voltage = inputs["ohm_v"]?.toDoubleOrNull(),
                current = null,
                resistance = inputs["ohm_r"]?.toDoubleOrNull()
            )
            1 -> EngineeringCalculators.ohmsLaw(
                voltage = null,
                current = inputs["ohm_i"]?.toDoubleOrNull() ?: 0.025,
                resistance = inputs["ohm_r"]?.toDoubleOrNull()
            )
            else -> EngineeringCalculators.ohmsLaw(
                voltage = inputs["ohm_v"]?.toDoubleOrNull(),
                current = inputs["ohm_i"]?.toDoubleOrNull() ?: 0.025,
                resistance = null
            )
        }
        CalcTool.LED -> EngineeringCalculators.ledResistor(
            inputs["led_vs"]?.toDoubleOrNull() ?: 0.0,
            inputs["led_vf"]?.toDoubleOrNull() ?: 0.0,
            inputs["led_ma"]?.toDoubleOrNull() ?: 0.0
        )
        CalcTool.RESISTOR_COLOR -> if (resistorBandCount == 4) {
            EngineeringCalculators.resistorColorCode(b1, b2, multExp, tolerancePct)
        } else {
            EngineeringCalculators.resistor5BandColorCode(b1, b2, b3, multExp, tolerancePct)
        }
        CalcTool.DIVIDER -> EngineeringCalculators.voltageDivider(
            inputs["div_vin"]?.toDoubleOrNull() ?: 0.0,
            inputs["div_r1"]?.toDoubleOrNull() ?: 0.0,
            inputs["div_r2"]?.toDoubleOrNull() ?: 0.0
        )
        CalcTool.SERIES_PAR -> EngineeringCalculators.seriesParallelResistance(
            inputs["sp_r1"]?.toDoubleOrNull() ?: 0.0,
            inputs["sp_r2"]?.toDoubleOrNull() ?: 0.0
        )
        CalcTool.RC_TIME -> EngineeringCalculators.rcTimeConstant(
            rOhms = rcResKOhm.toDouble() * 1000.0,
            cMicroFarads = rcCapUf.toDouble(),
            supplyV = rcVoltageV.toDouble()
        )
        CalcTool.BATTERY_REG -> EngineeringCalculators.batteryAndRegulator(
            inputs["bat_mah"]?.toDoubleOrNull() ?: 0.0,
            inputs["bat_ma"]?.toDoubleOrNull() ?: 0.0,
            inputs["bat_vin"]?.toDoubleOrNull() ?: 0.0,
            inputs["bat_vout"]?.toDoubleOrNull() ?: 0.0
        )
        CalcTool.RLC -> EngineeringCalculators.rlcAnalysis(
            inputs["rlc_r"]?.toDoubleOrNull() ?: 0.0,
            inputs["rlc_l"]?.toDoubleOrNull() ?: 0.0,
            inputs["rlc_c"]?.toDoubleOrNull() ?: 0.0,
            inputs["rlc_f"]?.toDoubleOrNull() ?: 0.0
        )
        CalcTool.OPAMP -> EngineeringCalculators.opAmpGain(
            inputs["op_rin"]?.toDoubleOrNull() ?: 0.0,
            inputs["op_rf"]?.toDoubleOrNull() ?: 0.0,
            inputs["op_vin"]?.toDoubleOrNull() ?: 0.0,
            opInverting
        )
        CalcTool.TIMER_555 -> EngineeringCalculators.timer555Astable(
            inputs["t555_r1"]?.toDoubleOrNull() ?: 0.0,
            inputs["t555_r2"]?.toDoubleOrNull() ?: 0.0,
            inputs["t555_c"]?.toDoubleOrNull() ?: 0.0
        )
        CalcTool.NUM_CONV -> {
            val raw = inputs["num_in"].orEmpty().trim()
            val effectiveRadix = when {
                raw.startsWith("0x", ignoreCase = true) -> 16
                raw.startsWith("0b", ignoreCase = true) -> 2
                else -> numRadix
            }
            EngineeringCalculators.numberSystemConvert(raw, effectiveRadix)
        }
        CalcTool.ADC -> EngineeringCalculators.adcVoltage(
            inputs["adc_raw"]?.toIntOrNull() ?: 0,
            inputs["adc_bits"]?.toIntOrNull() ?: 12,
            inputs["adc_vref"]?.toDoubleOrNull() ?: 3.3
        )
        CalcTool.PWM_TIMER -> EngineeringCalculators.pwmTimerPrescaler(
            inputs["pwm_clk"]?.toDoubleOrNull() ?: 72.0,
            inputs["pwm_psc"]?.toIntOrNull() ?: 72,
            inputs["pwm_arr"]?.toIntOrNull() ?: 999,
            inputs["pwm_duty"]?.toDoubleOrNull() ?: 50.0
        )
        CalcTool.ENCODER_RPM -> EngineeringCalculators.encoderToRpm(
            inputs["enc_pps"]?.toDoubleOrNull() ?: 0.0,
            inputs["enc_ppr"]?.toDoubleOrNull() ?: 0.0,
            inputs["enc_gear"]?.toDoubleOrNull() ?: 1.0
        )
        CalcTool.PCB_TRACE -> EngineeringCalculators.ipc2221TraceWidth(
            inputs["pcb_i"]?.toDoubleOrNull() ?: 0.0,
            inputs["pcb_dt"]?.toDoubleOrNull() ?: 10.0,
            inputs["pcb_oz"]?.toDoubleOrNull() ?: 1.0,
            pcbExternal
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("electronics_calculators_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Clean Pill Calculator Selector
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CalcTool.entries) { tool ->
                    StudioFilterPill(
                        label = tool.label,
                        selected = tool == selectedTool,
                        onClick = { selectedTool = tool; pinnedNotice = null },
                        modifier = Modifier.testTag("calc_chip_${tool.name.lowercase()}")
                    )
                }
            }
        }

        // 2. Main Interactive Calculator Card
        if (selectedTool == CalcTool.RC_TIME) {
            item {
                val rOhms = rcResKOhm.toDouble() * 1000.0
                val cFarads = rcCapUf.toDouble() * 1e-6
                val tauSec = rOhms * cFarads
                val tauMs = tauSec * 1000.0
                val peakCurrentMa = (rcVoltageV.toDouble() / rOhms) * 1000.0
                val t99Sec = 4.60517 * tauSec // ln(100) * tau for 99% charged

                val rcSeries = remember(rcVoltageV, rcResKOhm, rcCapUf) {
                    val steps = 80
                    val totalMs = (5.0 * tauMs).coerceAtLeast(1.0)
                    val vcPts = (0..steps).map { i ->
                        val tMs = totalMs * i / steps
                        val vc = rcVoltageV.toDouble() * (1.0 - exp(-tMs / tauMs.coerceAtLeast(1e-6)))
                        tMs to vc
                    }
                    val iPts = (0..steps).map { i ->
                        val tMs = totalMs * i / steps
                        val cur = peakCurrentMa * exp(-tMs / tauMs.coerceAtLeast(1e-6))
                        tMs to cur
                    }
                    listOf(
                        PlotSeries("Vc (V)", TraceChannelA, vcPts),
                        PlotSeries("I (mA)", TraceChannelB, iPts)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    BenchPanelCard {
                        Text(
                            text = "RC charging circuit",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )

                        StudioLabeledSlider(
                            label = "Supply voltage",
                            valueText = "${rcVoltageV.toInt()} V",
                            value = rcVoltageV,
                            onValueChange = { rcVoltageV = it },
                            valueRange = 1f..24f
                        )
                        StudioLabeledSlider(
                            label = "Resistance",
                            valueText = "${rcResKOhm.toInt()} kΩ",
                            value = rcResKOhm,
                            onValueChange = { rcResKOhm = it },
                            valueRange = 1f..50f
                        )
                        StudioLabeledSlider(
                            label = "Capacitance",
                            valueText = "${rcCapUf.toInt()} µF",
                            value = rcCapUf,
                            onValueChange = { rcCapUf = it },
                            valueRange = 1f..220f
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TelemetryMetricBox(
                                label = "τ = RC",
                                value = if (tauMs >= 1000.0) String.format("%.2f s", tauSec) else String.format("%.0f ms", tauMs),
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryMetricBox(
                                label = "Peak current",
                                value = String.format("%.2f mA", peakCurrentMa),
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryMetricBox(
                                label = "99% charged",
                                value = if (t99Sec >= 1.0) String.format("%.2f s", t99Sec) else String.format("%.0f ms", t99Sec * 1000.0),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // High-contrast dark oscilloscope card matching Screenshot 3
                    OscilloscopePlot(
                        series = rcSeries,
                        xLabel = "t (ms)",
                        yLabel = "Vc (V) & I (mA)",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(238.dp)
                    )
                }
            }
        } else {
            item {
                BenchPanelCard {
                    if (selectedTool == CalcTool.RESISTOR_COLOR) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Resistor Color Code",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            FidelityBadge(
                                if (resistorBandCount == 4) "Carbon Film" else "Metal Film",
                                if (resistorBandCount == 4) LightAmber else StudioIndigo
                            )
                        }

                        SegmentedPillBar(
                            items = listOf("4-Band", "5-Band"),
                            selectedIndex = if (resistorBandCount == 4) 0 else 1,
                            onSelect = { idx ->
                                resistorBandCount = if (idx == 0) 4 else 5
                                if (idx == 1 && tolerancePct == 5.0) tolerancePct = 1.0
                                if (idx == 0 && tolerancePct == 1.0) tolerancePct = 5.0
                            },
                            modifier = Modifier.testTag("resistor_band_count_toggle")
                        )

                        val band1Color = EiaDigitColors[b1].color
                        val band2Color = EiaDigitColors[b2].color
                        val band3Color = EiaDigitColors[b3].color
                        val multSpec = EiaMultiplierColors.firstOrNull { it.multiplierExp == multExp } ?: EiaMultiplierColors[2]
                        val tolSpec = EiaToleranceColors.firstOrNull { it.tolerancePercent == tolerancePct } ?: EiaToleranceColors[4]

                        val activeBandColors = if (resistorBandCount == 4) {
                            listOf(band1Color, band2Color, multSpec.color, tolSpec.color)
                        } else {
                            listOf(band1Color, band2Color, band3Color, multSpec.color, tolSpec.color)
                        }
                        val bandSummary = if (resistorBandCount == 4) {
                            "${EiaDigitColors[b1].name} · ${EiaDigitColors[b2].name} · ${multSpec.name} · ${tolSpec.name}"
                        } else {
                            "${EiaDigitColors[b1].name} · ${EiaDigitColors[b2].name} · ${EiaDigitColors[b3].name} · ${multSpec.name} · ${tolSpec.name}"
                        }

                        SampleResistorCanvas(
                            bandColors = activeBandColors,
                            isFiveBand = resistorBandCount == 5,
                            decodedLabel = result.primaryValue,
                            bandSummary = bandSummary,
                            modifier = Modifier.testTag("sample_resistor_canvas")
                        )

                        Text("Band 1 (1st Digit): ${EiaDigitColors[b1].name} ($b1)", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(EiaDigitColors.drop(1)) { spec ->
                                val d = spec.digit ?: 1
                                ResistorColorChip("${spec.name} $d", spec.color, b1 == d) { b1 = d }
                            }
                        }

                        Text("Band 2 (2nd Digit): ${EiaDigitColors[b2].name} ($b2)", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(EiaDigitColors) { spec ->
                                val d = spec.digit ?: 0
                                ResistorColorChip("${spec.name} $d", spec.color, b2 == d) { b2 = d }
                            }
                        }

                        if (resistorBandCount == 5) {
                            Text("Band 3 (3rd Digit): ${EiaDigitColors[b3].name} ($b3)", style = MaterialTheme.typography.labelMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(EiaDigitColors) { spec ->
                                    val d = spec.digit ?: 0
                                    ResistorColorChip("${spec.name} $d", spec.color, b3 == d) { b3 = d }
                                }
                            }
                        }

                        Text("Multiplier Band: ${multSpec.name} (${multSpec.multiplierLabel})", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(EiaMultiplierColors) { spec ->
                                val exp = spec.multiplierExp ?: 0
                                ResistorColorChip("${spec.name} ${spec.multiplierLabel}", spec.color, multExp == exp) { multExp = exp }
                            }
                        }

                        Text("Tolerance Band: ${tolSpec.name} (±${tolSpec.tolerancePercent}%)", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(EiaToleranceColors) { spec ->
                                val tol = spec.tolerancePercent ?: 5.0
                                val tolFmt = if (tol == tol.toLong().toDouble()) "±${tol.toLong()}%" else "±$tol%"
                                ResistorColorChip("${spec.name} $tolFmt", spec.color, tolerancePct == tol) { tolerancePct = tol }
                            }
                        }
                    } else {
                        Text(
                            text = selectedTool.label,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        when (selectedTool) {
                            CalcTool.OHMS -> {
                                SegmentedPillBar(
                                    items = listOf("Solve I", "Solve V", "Solve R"),
                                    selectedIndex = ohmSolveTarget,
                                    onSelect = { ohmSolveTarget = it }
                                )
                                if (ohmSolveTarget != 1) {
                                    CalcField("Voltage V (Volts)", inputs["ohm_v"].orEmpty()) { vm.updateCalcInput("ohm_v", it) }
                                }
                                if (ohmSolveTarget != 0) {
                                    CalcField("Current I (Amps)", inputs["ohm_i"].orEmpty().ifBlank { "0.025" }) { vm.updateCalcInput("ohm_i", it) }
                                }
                                if (ohmSolveTarget != 2) {
                                    CalcField("Resistance R (Ohms)", inputs["ohm_r"].orEmpty()) { vm.updateCalcInput("ohm_r", it) }
                                }
                            }
                            CalcTool.LED -> {
                                CalcField("Supply Voltage Vs (V)", inputs["led_vs"].orEmpty()) { vm.updateCalcInput("led_vs", it) }
                                CalcField("LED Forward Voltage Vf (V)", inputs["led_vf"].orEmpty()) { vm.updateCalcInput("led_vf", it) }
                                CalcField("Target LED Current (mA)", inputs["led_ma"].orEmpty()) { vm.updateCalcInput("led_ma", it) }
                            }
                            CalcTool.DIVIDER -> {
                                CalcField("Input Voltage Vin (V)", inputs["div_vin"].orEmpty()) { vm.updateCalcInput("div_vin", it) }
                                CalcField("Top Resistor R1 (Ω)", inputs["div_r1"].orEmpty()) { vm.updateCalcInput("div_r1", it) }
                                CalcField("Bottom Resistor R2 (Ω)", inputs["div_r2"].orEmpty()) { vm.updateCalcInput("div_r2", it) }
                            }
                            CalcTool.SERIES_PAR -> {
                                CalcField("Resistor R1 (Ω)", inputs["sp_r1"].orEmpty()) { vm.updateCalcInput("sp_r1", it) }
                                CalcField("Resistor R2 (Ω)", inputs["sp_r2"].orEmpty()) { vm.updateCalcInput("sp_r2", it) }
                            }
                            CalcTool.BATTERY_REG -> {
                                CalcField("Battery Capacity (mAh)", inputs["bat_mah"].orEmpty()) { vm.updateCalcInput("bat_mah", it) }
                                CalcField("Load Current (mA)", inputs["bat_ma"].orEmpty()) { vm.updateCalcInput("bat_ma", it) }
                                CalcField("Input Vin (V)", inputs["bat_vin"].orEmpty()) { vm.updateCalcInput("bat_vin", it) }
                                CalcField("Regulated Vout (V)", inputs["bat_vout"].orEmpty()) { vm.updateCalcInput("bat_vout", it) }
                            }
                            CalcTool.RLC -> {
                                CalcField("Resistance R (Ω)", inputs["rlc_r"].orEmpty()) { vm.updateCalcInput("rlc_r", it) }
                                CalcField("Inductance L (mH)", inputs["rlc_l"].orEmpty()) { vm.updateCalcInput("rlc_l", it) }
                                CalcField("Capacitance C (µF)", inputs["rlc_c"].orEmpty()) { vm.updateCalcInput("rlc_c", it) }
                                CalcField("AC Frequency (Hz)", inputs["rlc_f"].orEmpty()) { vm.updateCalcInput("rlc_f", it) }
                            }
                            CalcTool.OPAMP -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Inverting Topology", style = MaterialTheme.typography.titleSmall)
                                    Switch(checked = opInverting, onCheckedChange = { opInverting = it })
                                }
                                CalcField("Input Resistor Rin (Ω)", inputs["op_rin"].orEmpty()) { vm.updateCalcInput("op_rin", it) }
                                CalcField("Feedback Resistor Rf (Ω)", inputs["op_rf"].orEmpty()) { vm.updateCalcInput("op_rf", it) }
                                CalcField("Input Voltage Vin (V)", inputs["op_vin"].orEmpty()) { vm.updateCalcInput("op_vin", it) }
                            }
                            CalcTool.TIMER_555 -> {
                                CalcField("Resistor R1 (Ω)", inputs["t555_r1"].orEmpty()) { vm.updateCalcInput("t555_r1", it) }
                                CalcField("Resistor R2 (Ω)", inputs["t555_r2"].orEmpty()) { vm.updateCalcInput("t555_r2", it) }
                                CalcField("Timing Capacitor C (µF)", inputs["t555_c"].orEmpty()) { vm.updateCalcInput("t555_c", it) }
                            }
                            CalcTool.NUM_CONV -> {
                                SegmentedPillBar(
                                    items = listOf("DEC", "HEX", "BIN"),
                                    selectedIndex = when (numRadix) { 10 -> 0; 16 -> 1; else -> 2 },
                                    onSelect = { idx -> numRadix = listOf(10, 16, 2)[idx] }
                                )
                                OutlinedTextField(
                                    value = inputs["num_in"].orEmpty(),
                                    onValueChange = { vm.updateCalcInput("num_in", it) },
                                    label = { Text("Integer Value (e.g. 0x68, 255, 0b10110)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            CalcTool.ADC -> {
                                CalcField("Raw ADC Count", inputs["adc_raw"].orEmpty()) { vm.updateCalcInput("adc_raw", it) }
                                CalcField("ADC Resolution (Bits: 10 or 12)", inputs["adc_bits"].orEmpty()) { vm.updateCalcInput("adc_bits", it) }
                                CalcField("Reference Voltage Vref (V)", inputs["adc_vref"].orEmpty()) { vm.updateCalcInput("adc_vref", it) }
                            }
                            CalcTool.PWM_TIMER -> {
                                CalcField("Timer Clock (MHz)", inputs["pwm_clk"].orEmpty()) { vm.updateCalcInput("pwm_clk", it) }
                                CalcField("Prescaler (PSC)", inputs["pwm_psc"].orEmpty()) { vm.updateCalcInput("pwm_psc", it) }
                                CalcField("Auto-Reload Period (ARR)", inputs["pwm_arr"].orEmpty()) { vm.updateCalcInput("pwm_arr", it) }
                                CalcField("Duty Cycle (%)", inputs["pwm_duty"].orEmpty()) { vm.updateCalcInput("pwm_duty", it) }
                            }
                            CalcTool.ENCODER_RPM -> {
                                CalcField("Measured Pulses / sec", inputs["enc_pps"].orEmpty()) { vm.updateCalcInput("enc_pps", it) }
                                CalcField("Encoder PPR", inputs["enc_ppr"].orEmpty()) { vm.updateCalcInput("enc_ppr", it) }
                                CalcField("Gear Ratio (N:1)", inputs["enc_gear"].orEmpty()) { vm.updateCalcInput("enc_gear", it) }
                            }
                            CalcTool.PCB_TRACE -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("External Outer Copper Layer", style = MaterialTheme.typography.titleSmall)
                                    Switch(checked = pcbExternal, onCheckedChange = { pcbExternal = it })
                                }
                                CalcField("Max Current (Amps)", inputs["pcb_i"].orEmpty()) { vm.updateCalcInput("pcb_i", it) }
                                CalcField("Allowed Temp Rise ΔT (°C)", inputs["pcb_dt"].orEmpty()) { vm.updateCalcInput("pcb_dt", it) }
                                CalcField("Copper Weight (oz/ft²)", inputs["pcb_oz"].orEmpty()) { vm.updateCalcInput("pcb_oz", it) }
                            }
                            CalcTool.RESISTOR_COLOR, CalcTool.RC_TIME -> Unit
                        }
                    }
                }
            }
        }

        // 3. Results, Target Project Selector & Full-Width Indigo "Save to Project" Pill CTA
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (selectedTool != CalcTool.RC_TIME) {
                    BenchPanelCard(accentColor = if (result.isValid) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.error) {
                        Text(result.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        if (!result.isValid) {
                            Text(
                                result.errorMessage ?: "Invalid input",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            TelemetryMetricBox("Result", result.primaryValue, TraceChannelA, Modifier.fillMaxWidth())
                            if (result.secondaryMetrics.isNotEmpty()) {
                                result.secondaryMetrics.chunked(2).forEach { pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        pair.forEachIndexed { i, (k, v) ->
                                            TelemetryMetricBox(k, v, if (i == 0) TraceChannelB else TraceChannelC, Modifier.weight(1f))
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }

                            if (result.formula.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Formula & steps",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = StudioIndigo
                                        )
                                        Text(
                                            text = result.formula,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        result.steps.forEach { st ->
                                            Text(
                                                text = "${st.label}: ${st.expression}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            CalloutInsightCard(
                                label = "Engineering Note",
                                body = result.explanation,
                                accent = LightEmerald
                            )
                            result.warning?.let { warn ->
                                CalloutInsightCard(label = "Safety Check", body = warn, accent = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                // Target Project Selector (when multiple projects exist)
                if (projects.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Save to:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(projects, key = { it.id }) { proj ->
                                val chosen = proj.id == activeTargetProject?.id
                                StudioFilterPill(
                                    label = proj.title,
                                    selected = chosen,
                                    onClick = { vm.selectWorkspaceProject(proj.id) },
                                    modifier = Modifier.testTag("calc_target_project_${proj.id}")
                                )
                            }
                        }
                    }
                }

                // Full-width vibrant Indigo "Save to Project" pill button matching Screenshot 3
                CrispPillButton(
                    text = "Save to Project",
                    icon = Icons.Outlined.BookmarkBorder,
                    enabled = result.isValid,
                    onClick = {
                        val metricsSummary = buildString {
                            append(result.title)
                            append("\n")
                            append(result.primaryValue)
                            val extras = result.secondaryMetrics.take(2)
                            if (extras.isNotEmpty()) {
                                append(" · ")
                                append(extras.joinToString(" · ") { "${it.first}: ${it.second}" })
                            }
                        }
                        vm.pinCalculationToLatestProject(
                            summaryLine = metricsSummary,
                            targetProjectId = activeTargetProject?.id,
                            onSaved = { savedName ->
                                pinnedNotice = "Saved to \"$savedName\""
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("pin_calc_to_project")
                )

                pinnedNotice?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LightEmerald.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, LightEmerald.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = LightEmerald, modifier = Modifier.size(18.dp))
                                Text(msg, style = MaterialTheme.typography.labelLarge, color = LightEmerald)
                            }
                            Text(
                                text = "View Log",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = StudioIndigo,
                                modifier = Modifier.clickable { onNavigate("workspace") }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CrispOutlinedPillButton(
                        text = "Open Workspace",
                        onClick = { onNavigate("workspace") },
                        modifier = Modifier.weight(1f)
                    )
                    CrispOutlinedPillButton(
                        text = "Circuit Studio",
                        onClick = { onNavigate("circuit_builder") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioLabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>
) {
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Normal)) {
                    append("$label ")
                }
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                    append(valueText)
                }
            },
            style = MaterialTheme.typography.bodyMedium
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = StudioIndigo,
                activeTrackColor = StudioIndigo,
                inactiveTrackColor = MaterialTheme.colorScheme.outline
            )
        )
    }
}

/**
 * Interactive Sample Axial Resistor Graphic:
 * Renders metallic leads, realistic 3D-shaded ceramic body (beige for 4-band carbon film,
 * sky-blue for 5-band metal film), and live EIA-colored bands updating with user selection.
 */
@Composable
private fun SampleResistorCanvas(
    bandColors: List<Color>,
    isFiveBand: Boolean,
    decodedLabel: String,
    bandSummary: String,
    modifier: Modifier = Modifier
) {
    val bodyBase = if (isFiveBand) Color(0xFF4F9CF9) else Color(0xFFE5C494)
    val bodyLight = if (isFiveBand) Color(0xFF93C5FD) else Color(0xFFF6E3C2)
    val bodyShadow = if (isFiveBand) Color(0xFF2563EB) else Color(0xFFB8925A)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = InstrumentDarkBg
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isFiveBand) "LIVE 5-BAND PREVIEW" else "LIVE 4-BAND PREVIEW",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = Color(0xFF94A3B8)
                )
                Text(
                    text = decodedLabel,
                    style = MonoMetricStyle.copy(fontSize = 15.sp),
                    color = TraceChannelA,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                val w = size.width
                val h = size.height
                val cy = h * 0.5f

                val leadHeight = 12f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF94A3B8), Color(0xFFF1F5F9), Color(0xFF64748B)),
                        startY = cy - leadHeight / 2f,
                        endY = cy + leadHeight / 2f
                    ),
                    topLeft = Offset(8f, cy - leadHeight / 2f),
                    size = Size(w - 16f, leadHeight),
                    cornerRadius = CornerRadius(6f, 6f)
                )

                val bodyLeft = w * 0.16f
                val bodyRight = w * 0.84f
                val bodyWidth = bodyRight - bodyLeft
                val midH = h * 0.50f
                val capH = h * 0.64f
                val capW = bodyWidth * 0.21f

                val bodyBrush = Brush.verticalGradient(
                    0.0f to bodyLight,
                    0.28f to bodyBase,
                    0.78f to bodyBase,
                    1.0f to bodyShadow,
                    startY = cy - capH / 2f,
                    endY = cy + capH / 2f
                )

                drawRoundRect(
                    brush = bodyBrush,
                    topLeft = Offset(bodyLeft + capW * 0.5f, cy - midH / 2f),
                    size = Size(bodyWidth - capW, midH),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    brush = bodyBrush,
                    topLeft = Offset(bodyLeft, cy - capH / 2f),
                    size = Size(capW, capH),
                    cornerRadius = CornerRadius(capW * 0.45f, capW * 0.45f)
                )
                drawRoundRect(
                    brush = bodyBrush,
                    topLeft = Offset(bodyRight - capW, cy - capH / 2f),
                    size = Size(capW, capH),
                    cornerRadius = CornerRadius(capW * 0.45f, capW * 0.45f)
                )

                val bandWidth = if (isFiveBand) bodyWidth * 0.068f else bodyWidth * 0.082f
                val bandPositions = if (isFiveBand) {
                    listOf(
                        bodyLeft + bodyWidth * 0.11f to capH * 0.94f,
                        bodyLeft + bodyWidth * 0.30f to midH,
                        bodyLeft + bodyWidth * 0.44f to midH,
                        bodyLeft + bodyWidth * 0.58f to midH,
                        bodyLeft + bodyWidth * 0.82f to capH * 0.94f
                    )
                } else {
                    listOf(
                        bodyLeft + bodyWidth * 0.12f to capH * 0.94f,
                        bodyLeft + bodyWidth * 0.34f to midH,
                        bodyLeft + bodyWidth * 0.52f to midH,
                        bodyLeft + bodyWidth * 0.80f to capH * 0.94f
                    )
                }

                bandColors.zip(bandPositions).forEach { (bandCol, pos) ->
                    val (bx, bh) = pos
                    val topY = cy - bh / 2f
                    drawRoundRect(
                        color = bandCol,
                        topLeft = Offset(bx, topY),
                        size = Size(bandWidth, bh),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = 0.30f),
                            0.25f to Color.Transparent,
                            0.78f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.35f),
                            startY = topY,
                            endY = topY + bh
                        ),
                        topLeft = Offset(bx, topY),
                        size = Size(bandWidth, bh),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }

                drawRoundRect(
                    color = Color.White.copy(alpha = 0.28f),
                    topLeft = Offset(bodyLeft + capW * 0.35f, cy - midH * 0.34f),
                    size = Size(bodyWidth - capW * 0.7f, 6f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }

            Text(
                text = bandSummary,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ResistorColorChip(
    label: String,
    swatchColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(swatchColor)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            )
        },
        label = {
            Text(
                text = label,
                maxLines = 1,
                softWrap = false
            )
        },
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.onBackground,
            selectedLabelColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
private fun CalcField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )
}
