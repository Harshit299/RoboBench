package com.example.robobench.domain.engine

import kotlin.math.abs
import kotlin.math.exp

enum class CircuitComponentType(
    val displayName: String,
    val defaultPrefix: String,
    val defaultValue: Double,
    val valueUnit: String,
    val pins: List<String>,
    val ratedVoltage: Double = 5.0
) {
    DC_SOURCE("DC Voltage Source", "V", 5.0, "V", listOf("POS", "NEG"), 12.0),
    GROUND("Ground Reference", "GND", 0.0, "V", listOf("GND"), 0.0),
    RESISTOR("Resistor", "R", 220.0, "Ω", listOf("A", "B"), 50.0),
    CAPACITOR("Capacitor", "C", 100.0, "µF", listOf("POS", "NEG"), 25.0),
    LED("LED Indicator", "D", 2.0, "Vf", listOf("ANODE", "CATHODE"), 5.0),
    SWITCH("Push Switch", "SW", 1.0, "Closed=1", listOf("A", "B"), 24.0),
    NPN_BJT("NPN BJT (2N2222)", "Q", 100.0, "hFE", listOf("BASE", "COLL", "EMIT"), 30.0),
    ARDUINO_UNO("Arduino Uno (5V)", "MCU", 5.0, "V", listOf("5V", "GND", "D9_PWM", "A0"), 5.0),
    ESP32("ESP32 DevKit (3.3V)", "MCU", 3.3, "V", listOf("3V3", "GND", "GPIO18", "ADC1"), 3.3),
    HC_SR04("HC-SR04 Ultrasonic", "SNS", 25.0, "cm", listOf("VCC", "TRIG", "ECHO", "GND"), 5.0),
    DC_MOTOR("DC Motor", "M", 12.0, "Ω", listOf("M+", "M-"), 12.0)
}

enum class WireSignalKind(val label: String) {
    POWER("Power Rail"),
    GROUND("Ground"),
    ANALOG("Analog Signal"),
    DIGITAL("Digital / PWM"),
    DATA("Bus / Data")
}

data class PlacedComponent(
    val id: String,
    val type: CircuitComponentType,
    val label: String,
    val value: Double,
    val x: Float,
    val y: Float,
    val rotationDeg: Int = 0
)

data class CircuitWire(
    val id: String,
    val fromCompId: String,
    val fromPin: String,
    val toCompId: String,
    val toPin: String,
    val signalKind: WireSignalKind = WireSignalKind.ANALOG
)

enum class ErcSeverity { ERROR, WARNING, INFO }

data class ErcFinding(
    val severity: ErcSeverity,
    val title: String,
    val detail: String
)

data class SimulationResult(
    val nodeVoltages: Map<String, Double>, // "compId:pin" -> Volts
    val componentCurrentsMa: Map<String, Double>, // compId -> mA
    val componentPowerMw: Map<String, Double>,
    val scopeSamples: List<Pair<Double, Double>>, // time (ms) -> voltage (V)
    val scopeCurrentSamples: List<Pair<Double, Double>> = emptyList(), // time (ms) -> current (mA)
    val probeNodeLabel: String = "CH1 Node",
    val ercFindings: List<ErcFinding>,
    val fidelityLabel: String,
    val summary: String
)

object CircuitEngine {

    fun validateAndSimulate(
        components: List<PlacedComponent>,
        wires: List<CircuitWire>,
        probePinKey: String? = null
    ): SimulationResult {
        val findings = mutableListOf<ErcFinding>()
        if (components.isEmpty()) {
            return SimulationResult(
                nodeVoltages = emptyMap(),
                componentCurrentsMa = emptyMap(),
                componentPowerMw = emptyMap(),
                scopeSamples = emptyList(),
                ercFindings = listOf(ErcFinding(ErcSeverity.INFO, "Empty Workbench", "Add components from the palette and wire pins to simulate.")),
                fidelityLabel = "Mathematical DC / Transient Solver",
                summary = "No components placed."
            )
        }

        // 1. Build electrical net graph via Union-Find across pin keys ("compId:pin")
        val parent = mutableMapOf<String, String>()
        fun find(x: String): String {
            var r = x
            while (parent.getOrDefault(r, r) != r) r = parent[r]!!
            var curr = x
            while (curr != r) {
                val next = parent.getOrDefault(curr, curr)
                parent[curr] = r
                curr = next
            }
            return r
        }
        fun union(a: String, b: String) {
            val ra = find(a)
            val rb = find(b)
            if (ra != rb) parent[ra] = rb
        }

        components.forEach { c ->
            c.type.pins.forEach { pin ->
                val key = "${c.id}:$pin"
                parent[key] = key
            }
        }
        wires.forEach { w ->
            val a = "${w.fromCompId}:${w.fromPin}"
            val b = "${w.toCompId}:${w.toPin}"
            if (a in parent && b in parent) union(a, b)
        }

        // 2. ERC checks
        val hasGround = components.any { it.type == CircuitComponentType.GROUND || it.type == CircuitComponentType.ARDUINO_UNO || it.type == CircuitComponentType.ESP32 }
        val hasPower = components.any { it.type == CircuitComponentType.DC_SOURCE || it.type == CircuitComponentType.ARDUINO_UNO || it.type == CircuitComponentType.ESP32 }
        if (!hasGround) {
            findings.add(ErcFinding(ErcSeverity.ERROR, "Missing Ground Reference", "Place a Ground (GND) symbol so nodal voltages have a 0 V reference."))
        }
        if (!hasPower) {
            findings.add(ErcFinding(ErcSeverity.ERROR, "Missing Power Source", "Add a DC Voltage Source or Microcontroller power rail."))
        }

        // Check voltage-level mismatch (e.g., ESP32 3.3V wired directly to 5V Arduino or HC-SR04 ECHO)
        val hasEsp32 = components.any { it.type == CircuitComponentType.ESP32 }
        val has5VLogic = components.any { it.type == CircuitComponentType.ARDUINO_UNO || it.type == CircuitComponentType.HC_SR04 }
        if (hasEsp32 && has5VLogic) {
            val espPins = components.filter { it.type == CircuitComponentType.ESP32 }.flatMap { c -> c.type.pins.filter { it != "GND" }.map { "${c.id}:$it" } }.map(::find).toSet()
            val fiveVPins = components.filter { it.type == CircuitComponentType.ARDUINO_UNO || it.type == CircuitComponentType.HC_SR04 }
                .flatMap { c -> c.type.pins.filter { it != "GND" }.map { "${c.id}:$it" } }.map(::find).toSet()
            if (espPins.intersect(fiveVPins).isNotEmpty()) {
                findings.add(
                    ErcFinding(
                        ErcSeverity.WARNING,
                        "Logic-Level Mismatch (3.3V ↔ 5V)",
                        "ESP32 GPIOs are 3.3V tolerant only. Use a resistive voltage divider or logic level shifter when connecting 5V signals such as HC-SR04 ECHO or Arduino TX."
                    )
                )
            }
        }

        // Check direct short between DC source POS and NEG
        components.filter { it.type == CircuitComponentType.DC_SOURCE }.forEach { src ->
            if (find("${src.id}:POS") == find("${src.id}:NEG")) {
                findings.add(ErcFinding(ErcSeverity.ERROR, "Short Circuit on ${src.label}", "${src.label} positive and negative terminals share the same net."))
            }
        }

        // Check unconnected required pins
        val wiredPins = wires.flatMap { listOf("${it.fromCompId}:${it.fromPin}", "${it.toCompId}:${it.toPin}") }.toSet()
        components.filter { it.type != CircuitComponentType.GROUND }.forEach { comp ->
            val missing = comp.type.pins.take(2).filter { "${comp.id}:$it" !in wiredPins }
            if (missing.isNotEmpty()) {
                findings.add(
                    ErcFinding(
                        ErcSeverity.WARNING,
                        "Unconnected Pins on ${comp.label}",
                        "${comp.label} has open pin(s): ${missing.joinToString(", ")}."
                    )
                )
            }
        }

        if (findings.any { it.severity == ErcSeverity.ERROR }) {
            return SimulationResult(
                nodeVoltages = emptyMap(),
                componentCurrentsMa = emptyMap(),
                componentPowerMw = emptyMap(),
                scopeSamples = emptyList(),
                ercFindings = findings,
                fidelityLabel = "ERC Electrical Rule Check",
                summary = "Resolve ${findings.count { it.severity == ErcSeverity.ERROR }} electrical error(s) before running DC solver."
            )
        }

        // 3. Identify Ground Net ID(s)
        val groundNets = mutableSetOf<String>()
        components.forEach { c ->
            when (c.type) {
                CircuitComponentType.GROUND -> groundNets.add(find("${c.id}:GND"))
                CircuitComponentType.ARDUINO_UNO -> groundNets.add(find("${c.id}:GND"))
                CircuitComponentType.ESP32 -> groundNets.add(find("${c.id}:GND"))
                else -> {}
            }
        }
        // Also merge all ground nets together logically as Node 0
        val canonicalNets = parent.keys.map(::find).distinct().filter { it !in groundNets }
        val netToIndex = canonicalNets.withIndex().associate { (idx, net) -> net to idx }
        fun netIdx(compId: String, pin: String): Int {
            val root = find("$compId:$pin")
            return if (root in groundNets) -1 else netToIndex[root] ?: -1
        }

        // Collect voltage sources (DC_SOURCE, Arduino 5V, ESP32 3V3)
        data class VSource(val posIdx: Int, val negIdx: Int, val volts: Double, val compId: String)
        val vSources = mutableListOf<VSource>()
        components.forEach { c ->
            when (c.type) {
                CircuitComponentType.DC_SOURCE -> vSources.add(VSource(netIdx(c.id, "POS"), netIdx(c.id, "NEG"), c.value, c.id))
                CircuitComponentType.ARDUINO_UNO -> vSources.add(VSource(netIdx(c.id, "5V"), netIdx(c.id, "GND"), 5.0, c.id))
                CircuitComponentType.ESP32 -> vSources.add(VSource(netIdx(c.id, "3V3"), netIdx(c.id, "GND"), 3.3, c.id))
                else -> {}
            }
        }

        // 4. Assemble Modified Nodal Analysis (MNA) matrix A*x = z
        val n = canonicalNets.size
        val m = vSources.size
        val dim = n + m
        if (dim == 0) {
            return SimulationResult(
                nodeVoltages = emptyMap(),
                componentCurrentsMa = emptyMap(),
                componentPowerMw = emptyMap(),
                scopeSamples = emptyList(),
                ercFindings = findings,
                fidelityLabel = "Mathematical DC Solver",
                summary = "All pins connected to Ground (0.00 V)."
            )
        }

        val mat = Array(dim) { DoubleArray(dim) }
        val rhs = DoubleArray(dim)

        fun stampConductance(a: Int, b: Int, g: Double) {
            if (a >= 0) mat[a][a] += g
            if (b >= 0) mat[b][b] += g
            if (a >= 0 && b >= 0) {
                mat[a][b] -= g
                mat[b][a] -= g
            }
        }

        // Tiny Gmin leakage to ground so floating nodes never produce singular matrices
        for (i in 0 until n) mat[i][i] += 1e-9

        components.forEach { c ->
            when (c.type) {
                CircuitComponentType.RESISTOR -> {
                    val r = c.value.coerceAtLeast(1e-3)
                    stampConductance(netIdx(c.id, "A"), netIdx(c.id, "B"), 1.0 / r)
                }
                CircuitComponentType.SWITCH -> {
                    val r = if (c.value >= 0.5) 0.05 else 1e7
                    stampConductance(netIdx(c.id, "A"), netIdx(c.id, "B"), 1.0 / r)
                }
                CircuitComponentType.DC_MOTOR -> {
                    val r = c.value.coerceAtLeast(1.0)
                    stampConductance(netIdx(c.id, "M+"), netIdx(c.id, "M-"), 1.0 / r)
                }
                CircuitComponentType.LED -> {
                    // Piecewise-linear LED model: Vf drop in series with 15Ω dynamic resistance when forward biased
                    val rDyn = 15.0
                    val a = netIdx(c.id, "ANODE")
                    val k = netIdx(c.id, "CATHODE")
                    stampConductance(a, k, 1.0 / rDyn)
                    val iNorton = c.value.coerceIn(1.5, 3.6) / rDyn
                    if (a >= 0) rhs[a] += iNorton
                    if (k >= 0) rhs[k] -= iNorton
                }
                CircuitComponentType.CAPACITOR -> {
                    // DC steady-state open circuit (tiny conductance 1e-8 S)
                    stampConductance(netIdx(c.id, "POS"), netIdx(c.id, "NEG"), 1e-8)
                }
                CircuitComponentType.NPN_BJT -> {
                    // Simplified active/saturation linear conductance
                    stampConductance(netIdx(c.id, "BASE"), netIdx(c.id, "EMIT"), 1.0 / 1000.0)
                    stampConductance(netIdx(c.id, "COLL"), netIdx(c.id, "EMIT"), 1.0 / 50.0)
                }
                else -> {}
            }
        }

        vSources.forEachIndexed { idx, vs ->
            val row = n + idx
            if (vs.posIdx >= 0) {
                mat[vs.posIdx][row] += 1.0
                mat[row][vs.posIdx] += 1.0
            }
            if (vs.negIdx >= 0) {
                mat[vs.negIdx][row] -= 1.0
                mat[row][vs.negIdx] -= 1.0
            }
            rhs[row] = vs.volts
        }

        val solution = solveLinearSystem(mat, rhs)
            ?: return SimulationResult(
                nodeVoltages = emptyMap(),
                componentCurrentsMa = emptyMap(),
                componentPowerMw = emptyMap(),
                scopeSamples = emptyList(),
                ercFindings = findings + ErcFinding(ErcSeverity.ERROR, "Singular Circuit Matrix", "Check for conflicting voltage sources in parallel or disconnected loops."),
                fidelityLabel = "Mathematical DC Solver (MNA)",
                summary = "Solver could not converge due to conflicting voltage sources."
            )

        // Extract pin voltages and branch currents
        val pinVoltages = mutableMapOf<String, Double>()
        components.forEach { c ->
            c.type.pins.forEach { p ->
                val idx = netIdx(c.id, p)
                val v = if (idx < 0) 0.0 else solution[idx]
                pinVoltages["${c.id}:$p"] = v
            }
        }

        val currentsMa = mutableMapOf<String, Double>()
        val powersMw = mutableMapOf<String, Double>()
        components.forEach { c ->
            when (c.type) {
                CircuitComponentType.RESISTOR -> {
                    val vDrop = (pinVoltages["${c.id}:A"] ?: 0.0) - (pinVoltages["${c.id}:B"] ?: 0.0)
                    val iMa = (vDrop / c.value.coerceAtLeast(1e-3)) * 1000.0
                    currentsMa[c.id] = iMa
                    powersMw[c.id] = abs(vDrop * iMa)
                }
                CircuitComponentType.LED -> {
                    val vAnode = pinVoltages["${c.id}:ANODE"] ?: 0.0
                    val vCath = pinVoltages["${c.id}:CATHODE"] ?: 0.0
                    val vDiff = vAnode - vCath
                    val iMa = if (vDiff > c.value * 0.85) ((vDiff - c.value).coerceAtLeast(0.0) / 15.0) * 1000.0 else 0.0
                    // Also check series resistor current if LED is forward conducting
                    val seriesCurrentMa = findAdjacentResistorCurrent(c, wires, currentsMa) ?: iMa
                    val finalLedMa = if (vDiff > 1.2) seriesCurrentMa else 0.0
                    currentsMa[c.id] = finalLedMa
                    powersMw[c.id] = abs(vDiff * finalLedMa)
                    if (abs(finalLedMa) > 25.0) {
                        findings.add(
                            ErcFinding(
                                ErcSeverity.WARNING,
                                "LED Overcurrent on ${c.label}",
                                "${c.label} draws ${String.format("%.1f", abs(finalLedMa))} mA (> 25 mA limit). Add or increase a series current-limiting resistor."
                            )
                        )
                    }
                }
                CircuitComponentType.DC_MOTOR -> {
                    val vDiff = (pinVoltages["${c.id}:M+"] ?: 0.0) - (pinVoltages["${c.id}:M-"] ?: 0.0)
                    val iMa = (vDiff / c.value.coerceAtLeast(1.0)) * 1000.0
                    currentsMa[c.id] = iMa
                    powersMw[c.id] = abs(vDiff * iMa)
                }
                CircuitComponentType.SWITCH -> {
                    val r = if (c.value >= 0.5) 0.05 else 1e7
                    val vDiff = (pinVoltages["${c.id}:A"] ?: 0.0) - (pinVoltages["${c.id}:B"] ?: 0.0)
                    val iMa = (vDiff / r) * 1000.0
                    currentsMa[c.id] = iMa
                    powersMw[c.id] = abs(vDiff * iMa)
                }
                else -> {}
            }
        }
        // Extract voltage-source branch currents directly from MNA solution[n + idx]
        vSources.forEachIndexed { idx, vs ->
            val srcCurrentMa = abs(solution[n + idx]) * 1000.0
            if (srcCurrentMa > 0.01) {
                currentsMa[vs.compId] = srcCurrentMa
                powersMw[vs.compId] = abs(vs.volts * srcCurrentMa)
            }
        }

        // Resolve CH1 oscilloscope probe node (user-selected or smart default non-zero load node)
        val cap = components.firstOrNull { it.type == CircuitComponentType.CAPACITOR }
        val res = components.firstOrNull { it.type == CircuitComponentType.RESISTOR }
        val vsMax = vSources.maxOfOrNull { it.volts } ?: 5.0
        val defaultProbeKey = when {
            probePinKey != null && probePinKey in pinVoltages -> probePinKey
            components.any { it.type == CircuitComponentType.LED } -> {
                val led = components.first { it.type == CircuitComponentType.LED }
                "${led.id}:ANODE"
            }
            res != null -> "${res.id}:B"
            else -> pinVoltages.entries.firstOrNull { abs(it.value) > 0.01 }?.key
                ?: pinVoltages.keys.firstOrNull()
        }
        val probeV = defaultProbeKey?.let { pinVoltages[it] } ?: vsMax
        val probeLabel = defaultProbeKey?.let { key ->
            val parts = key.split(":")
            val compLbl = components.firstOrNull { it.id == parts.getOrNull(0) }?.label ?: parts.getOrNull(0).orEmpty()
            "$compLbl:${parts.getOrNull(1).orEmpty()}"
        } ?: "Node V"

        val peakBranchMa = currentsMa.entries
            .filter { (cid, _) -> components.none { it.id == cid && it.type == CircuitComponentType.DC_SOURCE } }
            .maxOfOrNull { abs(it.value) }
            ?: currentsMa.values.maxOfOrNull { abs(it) }
            ?: 0.0

        val hasPwmWired = wires.any {
            it.fromPin.contains("PWM") || it.toPin.contains("PWM") ||
                it.fromPin == "GPIO18" || it.toPin == "GPIO18"
        }

        val scopeSamples: List<Pair<Double, Double>>
        val scopeCurrentSamples: List<Pair<Double, Double>>
        when {
            cap != null && res != null -> {
                val tauMs = (res.value * cap.value * 1e-6) * 1000.0
                val safeTau = tauMs.coerceAtLeast(0.05)
                val tEnd = (5.0 * safeTau).coerceIn(1.0, 2000.0)
                val iPeakMa = (vsMax / res.value.coerceAtLeast(1.0)) * 1000.0
                scopeSamples = (0..60).map { i ->
                    val t = tEnd * i / 60.0
                    t to (vsMax * (1.0 - exp(-t / safeTau)))
                }
                scopeCurrentSamples = (0..60).map { i ->
                    val t = tEnd * i / 60.0
                    t to (iPeakMa * exp(-t / safeTau))
                }
            }
            hasPwmWired -> {
                val rail = if (components.any { it.type == CircuitComponentType.ESP32 }) 3.3 else 5.0
                scopeSamples = (0..60).map { i ->
                    val t = i * 0.25 // ms
                    val v = if ((i % 12) < 6) rail else 0.0
                    t to v
                }
                scopeCurrentSamples = (0..60).map { i ->
                    val t = i * 0.25
                    val cur = if ((i % 12) < 6) peakBranchMa else 0.0
                    t to cur
                }
            }
            else -> {
                // Realistic power-on step transient (t=0..10 ms) rising smoothly to solved DC operating point
                val tauMs = 1.2
                scopeSamples = (0..50).map { i ->
                    val t = i * 0.2 // 0..10 ms
                    val step = if (i < 4) 0.0 else 1.0 - exp(-(t - 0.8).coerceAtLeast(0.0) / tauMs)
                    t to (probeV * step)
                }
                scopeCurrentSamples = (0..50).map { i ->
                    val t = i * 0.2
                    val step = if (i < 4) 0.0 else 1.0 - exp(-(t - 0.8).coerceAtLeast(0.0) / tauMs)
                    t to (peakBranchMa * step)
                }
            }
        }

        val hasMcu = components.any { it.type == CircuitComponentType.ARDUINO_UNO || it.type == CircuitComponentType.ESP32 }
        val fidelity = if (hasMcu) "DC MNA Solver + MCU Model" else "MNA DC / Transient Solver"
        val summary = buildString {
            append("Solved ${canonicalNets.size} node(s) · Probe $probeLabel = ${String.format("%.2f", probeV)} V. ")
            if (peakBranchMa > 0.01) {
                append("Branch I = ${String.format("%.2f", peakBranchMa)} mA.")
            } else {
                append("Peak rail: ${String.format("%.2f", vsMax)} V.")
            }
        }

        return SimulationResult(
            nodeVoltages = pinVoltages,
            componentCurrentsMa = currentsMa,
            componentPowerMw = powersMw,
            scopeSamples = scopeSamples,
            scopeCurrentSamples = scopeCurrentSamples,
            probeNodeLabel = probeLabel,
            ercFindings = if (findings.isEmpty()) listOf(ErcFinding(ErcSeverity.INFO, "ERC Passed", "No electrical rule violations detected.")) else findings,
            fidelityLabel = fidelity,
            summary = summary
        )
    }

    private fun findAdjacentResistorCurrent(
        led: PlacedComponent,
        wires: List<CircuitWire>,
        currentsMa: Map<String, Double>
    ): Double? {
        val neighbors = wires.mapNotNull { w ->
            when {
                w.fromCompId == led.id -> w.toCompId
                w.toCompId == led.id -> w.fromCompId
                else -> null
            }
        }
        return neighbors.firstNotNullOfOrNull { currentsMa[it]?.let { v -> abs(v) } }
    }

    private fun solveLinearSystem(aIn: Array<DoubleArray>, bIn: DoubleArray): DoubleArray? {
        val n = bIn.size
        val a = Array(n) { r -> aIn[r].copyOf() }
        val b = bIn.copyOf()

        for (p in 0 until n) {
            var maxRow = p
            for (i in p + 1 until n) {
                if (abs(a[i][p]) > abs(a[maxRow][p])) maxRow = i
            }
            if (abs(a[maxRow][p]) < 1e-12) return null
            val tmpRow = a[p]; a[p] = a[maxRow]; a[maxRow] = tmpRow
            val tmpB = b[p]; b[p] = b[maxRow]; b[maxRow] = tmpB

            for (i in p + 1 until n) {
                val factor = a[i][p] / a[p][p]
                b[i] -= factor * b[p]
                for (j in p until n) {
                    a[i][j] -= factor * a[p][j]
                }
            }
        }

        val x = DoubleArray(n)
        for (i in n - 1 downTo 0) {
            var sum = b[i]
            for (j in i + 1 until n) sum -= a[i][j] * x[j]
            x[i] = sum / a[i][i]
        }
        return x
    }
}
