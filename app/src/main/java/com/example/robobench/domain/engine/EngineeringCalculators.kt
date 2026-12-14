package com.example.robobench.domain.engine

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

data class CalcStep(val label: String, val expression: String)

data class CalcOutput(
    val title: String,
    val primaryValue: String,
    val secondaryMetrics: List<Pair<String, String>> = emptyList(),
    val formula: String,
    val steps: List<CalcStep>,
    val explanation: String,
    val warning: String? = null,
    val isValid: Boolean = true,
    val errorMessage: String? = null
)

object EngineeringCalculators {

    fun formatSi(value: Double, unit: String): String {
        if (!value.isFinite()) return "Invalid"
        val absVal = abs(value)
        return when {
            absVal == 0.0 -> "0.00 $unit"
            absVal >= 1e6 - 1e-3 -> String.format("%.3f M%s", value / 1e6, unit)
            absVal >= 1e3 - 1e-6 -> String.format("%.3f k%s", value / 1e3, unit)
            absVal >= 1.0 - 1e-9 -> String.format("%.3f %s", value, unit)
            absVal >= 1e-3 - 1e-12 -> String.format("%.3f m%s", value * 1e3, unit)
            absVal >= 1e-6 - 1e-15 -> String.format("%.3f µ%s", value * 1e6, unit)
            absVal >= 1e-9 - 1e-18 -> String.format("%.3f n%s", value * 1e9, unit)
            else -> String.format("%.3e %s", value, unit)
        }
    }

    private fun invalid(title: String, msg: String): CalcOutput = CalcOutput(
        title = title,
        primaryValue = "—",
        formula = "",
        steps = emptyList(),
        explanation = msg,
        isValid = false,
        errorMessage = msg
    )

    // 1. Ohm's Law & Power
    fun ohmsLaw(voltage: Double?, current: Double?, resistance: Double?): CalcOutput {
        val provided = listOf(voltage, current, resistance).count { it != null }
        if (provided < 2) return invalid("Ohm's Law", "Provide at least two valid values among V, I, and R.")
        return when {
            voltage == null && current != null && resistance != null -> {
                if (resistance < 0.0) return invalid("Ohm's Law", "Resistance must be ≥ 0 Ω.")
                val v = current * resistance
                val p = v * current
                CalcOutput(
                    title = "Ohm's Law (Solve Voltage)",
                    primaryValue = formatSi(v, "V"),
                    secondaryMetrics = listOf("Power (P)" to formatSi(p, "W"), "Conductance (G)" to if (resistance > 0) formatSi(1.0 / resistance, "S") else "∞"),
                    formula = "V = I × R,   P = V × I",
                    steps = listOf(
                        CalcStep("Substitute", "V = ${formatSi(current, "A")} × ${formatSi(resistance, "Ω")}"),
                        CalcStep("Voltage", "V = ${formatSi(v, "V")}"),
                        CalcStep("Power", "P = ${formatSi(v, "V")} × ${formatSi(current, "A")} = ${formatSi(p, "W")}")
                    ),
                    explanation = "Voltage drop scales linearly with current through an ohmic resistor."
                )
            }
            current == null && voltage != null && resistance != null -> {
                if (resistance <= 0.0) return invalid("Ohm's Law", "Resistance must be > 0 Ω to avoid division by zero.")
                val i = voltage / resistance
                val p = voltage * i
                CalcOutput(
                    title = "Ohm's Law (Solve Current)",
                    primaryValue = formatSi(i, "A"),
                    secondaryMetrics = listOf("Power (P)" to formatSi(p, "W")),
                    formula = "I = V / R,   P = V² / R",
                    steps = listOf(
                        CalcStep("Substitute", "I = ${formatSi(voltage, "V")} / ${formatSi(resistance, "Ω")}"),
                        CalcStep("Current", "I = ${formatSi(i, "A")}"),
                        CalcStep("Power", "P = ${formatSi(p, "W")}")
                    ),
                    explanation = "Current is directly proportional to applied voltage and inversely proportional to resistance.",
                    warning = if (p > 0.25) "Power exceeds standard 1/4 W resistor rating (${formatSi(p, "W")}). Use ≥ 0.5 W resistor." else null
                )
            }
            resistance == null && voltage != null && current != null -> {
                if (abs(current) < 1e-12) return invalid("Ohm's Law", "Current cannot be 0 A when solving for resistance.")
                val r = voltage / current
                if (r < 0.0) return invalid("Ohm's Law", "Voltage and current must share polarity for passive resistance.")
                val p = voltage * current
                CalcOutput(
                    title = "Ohm's Law (Solve Resistance)",
                    primaryValue = formatSi(r, "Ω"),
                    secondaryMetrics = listOf("Power (P)" to formatSi(p, "W")),
                    formula = "R = V / I",
                    steps = listOf(
                        CalcStep("Substitute", "R = ${formatSi(voltage, "V")} / ${formatSi(current, "A")}"),
                        CalcStep("Resistance", "R = ${formatSi(r, "Ω")}")
                    ),
                    explanation = "Required resistance to limit current to ${formatSi(current, "A")} at ${formatSi(voltage, "V")}."
                )
            }
            else -> invalid("Ohm's Law", "Leave the unknown variable blank to solve for it.")
        }
    }

    // 2a. Resistor 4-Band Color Code
    fun resistorColorCode(band1Digit: Int, band2Digit: Int, multiplierExp: Int, tolerancePercent: Double): CalcOutput {
        if (band1Digit !in 0..9 || band2Digit !in 0..9) return invalid("4-Band Resistor", "Invalid digit band.")
        if (multiplierExp !in -2..9) return invalid("4-Band Resistor", "Invalid multiplier band.")
        val base = band1Digit * 10 + band2Digit
        val multFactor = 10.0.pow(multiplierExp)
        val ohms = base * multFactor
        val minVal = ohms * (1.0 - tolerancePercent / 100.0)
        val maxVal = ohms * (1.0 + tolerancePercent / 100.0)
        val tolText = formatTolerance(tolerancePercent)
        return CalcOutput(
            title = "4-Band Carbon Film Resistor",
            primaryValue = "${formatSi(ohms, "Ω")} ±$tolText%",
            secondaryMetrics = listOf(
                "Minimum" to formatSi(minVal, "Ω"),
                "Maximum" to formatSi(maxVal, "Ω")
            ),
            formula = "R = (10·B₁ + B₂) × 10^M",
            steps = listOf(
                CalcStep("Significant Digits", "$band1Digit$band2Digit = $base"),
                CalcStep("Apply Multiplier", "$base × 10^$multiplierExp = ${formatSi(ohms, "Ω")}"),
                CalcStep("Tolerance Range", "${formatSi(minVal, "Ω")} to ${formatSi(maxVal, "Ω")} (±$tolText%)")
            ),
            explanation = "Standard EIA 4-band resistor (2 significant digits + multiplier + tolerance), typically carbon film with ±5% or ±10% tolerance."
        )
    }

    // 2b. Resistor 5-Band Precision Color Code
    fun resistor5BandColorCode(
        band1Digit: Int,
        band2Digit: Int,
        band3Digit: Int,
        multiplierExp: Int,
        tolerancePercent: Double
    ): CalcOutput {
        if (band1Digit !in 0..9 || band2Digit !in 0..9 || band3Digit !in 0..9) {
            return invalid("5-Band Resistor", "Invalid digit band.")
        }
        if (multiplierExp !in -2..9) return invalid("5-Band Resistor", "Invalid multiplier band.")
        val base = band1Digit * 100 + band2Digit * 10 + band3Digit
        val ohms = base * 10.0.pow(multiplierExp)
        val minVal = ohms * (1.0 - tolerancePercent / 100.0)
        val maxVal = ohms * (1.0 + tolerancePercent / 100.0)
        val tolText = formatTolerance(tolerancePercent)
        return CalcOutput(
            title = "5-Band Metal Film Resistor",
            primaryValue = "${formatSi(ohms, "Ω")} ±$tolText%",
            secondaryMetrics = listOf(
                "Minimum" to formatSi(minVal, "Ω"),
                "Maximum" to formatSi(maxVal, "Ω")
            ),
            formula = "R = (100·B₁ + 10·B₂ + B₃) × 10^M",
            steps = listOf(
                CalcStep("3 Significant Digits", "$band1Digit$band2Digit$band3Digit = $base"),
                CalcStep("Apply Multiplier", "$base × 10^$multiplierExp = ${formatSi(ohms, "Ω")}"),
                CalcStep("Tolerance Range", "${formatSi(minVal, "Ω")} to ${formatSi(maxVal, "Ω")} (±$tolText%)")
            ),
            explanation = "Precision EIA 5-band metal film resistor (3 significant digits + multiplier + tight tolerance such as ±1% Brown or ±0.5% Green)."
        )
    }

    private fun formatTolerance(tol: Double): String =
        if (tol == tol.toLong().toDouble()) tol.toLong().toString() else String.format("%.2f", tol).trimEnd('0').trimEnd('.')

    // 3. LED Current Limiting Resistor
    fun ledResistor(supplyV: Double, forwardV: Double, targetCurrentMa: Double): CalcOutput {
        if (supplyV <= forwardV) return invalid("LED Resistor", "Supply voltage must exceed LED forward voltage (Vf = ${forwardV}V).")
        if (targetCurrentMa <= 0.0) return invalid("LED Resistor", "Target LED current must be > 0 mA.")
        val iAmp = targetCurrentMa / 1000.0
        val vDrop = supplyV - forwardV
        val rExact = vDrop / iAmp
        val pResistor = vDrop * iAmp
        val pLed = forwardV * iAmp
        val e24 = nearestStandardE24(rExact)
        val actualI = (vDrop / e24) * 1000.0
        return CalcOutput(
            title = "LED Current-Limiting Resistor",
            primaryValue = formatSi(rExact, "Ω"),
            secondaryMetrics = listOf(
                "Nearest E24" to formatSi(e24, "Ω"),
                "Actual LED I" to String.format("%.1f mA", actualI),
                "Resistor Power" to formatSi(pResistor, "W"),
                "LED Power" to formatSi(pLed, "W")
            ),
            formula = "R = (Vs − Vf) / If",
            steps = listOf(
                CalcStep("Resistor Voltage", "Vr = $supplyV V − $forwardV V = ${String.format("%.2f", vDrop)} V"),
                CalcStep("Exact Resistance", "R = ${String.format("%.2f", vDrop)} V / ${String.format("%.4f", iAmp)} A = ${formatSi(rExact, "Ω")}"),
                CalcStep("Nearest Standard", "${formatSi(e24, "Ω")} yields ${String.format("%.1f", actualI)} mA")
            ),
            explanation = "A series resistor drops excess voltage and prevents thermal runaway in the LED PN junction.",
            warning = if (targetCurrentMa > 25.0) "Warning: >25 mA exceeds typical 5mm indicator LED maximum continuous current." else null
        )
    }

    // 4. Voltage Divider
    fun voltageDivider(vin: Double, r1: Double, r2: Double): CalcOutput {
        if (r1 < 0.0 || r2 < 0.0 || (r1 + r2) <= 0.0) return invalid("Voltage Divider", "R1 and R2 must be non-negative with R1 + R2 > 0.")
        val vout = vin * (r2 / (r1 + r2))
        val i = vin / (r1 + r2)
        val rTh = (r1 * r2) / (r1 + r2)
        return CalcOutput(
            title = "Resistive Voltage Divider",
            primaryValue = formatSi(vout, "V"),
            secondaryMetrics = listOf(
                "Ratio (Vout/Vin)" to String.format("%.4f", r2 / (r1 + r2)),
                "Quiescent Current" to formatSi(i, "A"),
                "Output Impedance (Rth)" to formatSi(rTh, "Ω")
            ),
            formula = "Vout = Vin × R2 / (R1 + R2)",
            steps = listOf(
                CalcStep("Total R", "Rtot = ${formatSi(r1, "Ω")} + ${formatSi(r2, "Ω")} = ${formatSi(r1 + r2, "Ω")}"),
                CalcStep("Divider Output", "Vout = $vin × (${formatSi(r2, "Ω")} / ${formatSi(r1 + r2, "Ω")}) = ${formatSi(vout, "V")}"),
                CalcStep("Thevenin Rth", "Rth = R1 || R2 = ${formatSi(rTh, "Ω")}")
            ),
            explanation = "For accurate sensing, any connected load impedance should be at least 10× larger than Rth."
        )
    }

    // 5. Series & Parallel Resistance
    fun seriesParallelResistance(r1: Double, r2: Double): CalcOutput {
        if (r1 <= 0.0 || r2 <= 0.0) return invalid("Series & Parallel R", "Resistors must be > 0 Ω.")
        val series = r1 + r2
        val parallel = (r1 * r2) / (r1 + r2)
        return CalcOutput(
            title = "Series & Parallel Equivalent",
            primaryValue = "Par: ${formatSi(parallel, "Ω")}",
            secondaryMetrics = listOf(
                "Series (R1 + R2)" to formatSi(series, "Ω"),
                "Parallel (R1 || R2)" to formatSi(parallel, "Ω")
            ),
            formula = "Rs = R1 + R2,   Rp = (R1·R2)/(R1 + R2)",
            steps = listOf(
                CalcStep("Series", "Rs = ${formatSi(r1, "Ω")} + ${formatSi(r2, "Ω")} = ${formatSi(series, "Ω")}"),
                CalcStep("Parallel", "Rp = (${formatSi(r1, "Ω")} × ${formatSi(r2, "Ω")}) / ${formatSi(series, "Ω")} = ${formatSi(parallel, "Ω")}")
            ),
            explanation = "Parallel equivalent resistance is always smaller than the smallest individual branch resistor."
        )
    }

    // 6. RC Time Constant & Cutoff Frequency
    fun rcTimeConstant(rOhms: Double, cMicroFarads: Double, supplyV: Double): CalcOutput {
        if (rOhms <= 0.0 || cMicroFarads <= 0.0) return invalid("RC Time Constant", "Resistance and capacitance must be > 0.")
        val cFarads = cMicroFarads * 1e-6
        val tau = rOhms * cFarads
        val fc = 1.0 / (2.0 * PI * tau)
        val energy = 0.5 * cFarads * supplyV * supplyV
        return CalcOutput(
            title = "RC Time Constant & Filter",
            primaryValue = "τ = ${formatSi(tau, "s")}",
            secondaryMetrics = listOf(
                "5τ (99.3% Charged)" to formatSi(5.0 * tau, "s"),
                "Cutoff Freq (-3dB)" to formatSi(fc, "Hz"),
                "Stored Energy" to formatSi(energy, "J")
            ),
            formula = "τ = R × C,   fc = 1 / (2πRC)",
            steps = listOf(
                CalcStep("Convert C", "${cMicroFarads} µF = ${String.format("%.3e", cFarads)} F"),
                CalcStep("Time Constant", "τ = ${formatSi(rOhms, "Ω")} × ${formatSi(cFarads, "F")} = ${formatSi(tau, "s")}"),
                CalcStep("Cutoff (-3dB)", "fc = 1 / (2π × ${formatSi(tau, "s")}) = ${formatSi(fc, "Hz")}")
            ),
            explanation = "At t = 1τ the capacitor reaches 63.2% of Vs (${String.format("%.2f", supplyV * (1.0 - exp(-1.0)))} V); at t = 5τ it is effectively fully charged."
        )
    }

    // 7. Battery Runtime & Regulator Dissipation
    fun batteryAndRegulator(capacityMah: Double, loadCurrentMa: Double, vin: Double, vout: Double): CalcOutput {
        if (capacityMah <= 0.0 || loadCurrentMa <= 0.0) return invalid("Battery & Regulator", "Capacity and load current must be > 0.")
        if (vin < vout || vout <= 0.0) return invalid("Battery & Regulator", "Input voltage must be ≥ regulated output voltage.")
        val runtimeHours = (capacityMah / loadCurrentMa) * 0.85 // 85% usable capacity derating
        val pRegHeat = (vin - vout) * (loadCurrentMa / 1000.0)
        val efficiency = (vout / vin) * 100.0
        return CalcOutput(
            title = "Battery Runtime & Linear Regulator",
            primaryValue = String.format("%.2f hrs", runtimeHours),
            secondaryMetrics = listOf(
                "Regulator Heat" to formatSi(pRegHeat, "W"),
                "Linear Efficiency" to String.format("%.1f%%", efficiency),
                "Load Power" to formatSi(vout * loadCurrentMa / 1000.0, "W")
            ),
            formula = "T ≈ 0.85 × (mAh / Iload),   Pheat = (Vin − Vout) × Iload",
            steps = listOf(
                CalcStep("Derated Runtime", "0.85 × ($capacityMah mAh / $loadCurrentMa mA) = ${String.format("%.2f", runtimeHours)} h"),
                CalcStep("Linear Heat Loss", "P = ($vin − $vout) V × ${loadCurrentMa / 1000.0} A = ${formatSi(pRegHeat, "W")}")
            ),
            explanation = "Includes a realistic 0.85 battery derating factor. Linear regulators shed excess voltage directly as heat.",
            warning = if (pRegHeat > 1.0) "High dissipation (${formatSi(pRegHeat, "W")})! Use a heatsink or switch to a buck converter." else null
        )
    }

    // 8. RLC Impedance & Resonance (Circuit Analysis)
    fun rlcAnalysis(rOhms: Double, lMilliHenry: Double, cMicroFarads: Double, freqHz: Double): CalcOutput {
        if (rOhms < 0.0 || lMilliHenry <= 0.0 || cMicroFarads <= 0.0 || freqHz <= 0.0) {
            return invalid("RLC Resonance & Impedance", "L, C, and frequency must be > 0, and R ≥ 0.")
        }
        val lH = lMilliHenry * 1e-3
        val cF = cMicroFarads * 1e-6
        val xl = 2.0 * PI * freqHz * lH
        val xc = 1.0 / (2.0 * PI * freqHz * cF)
        val xNet = xl - xc
        val zMag = sqrt(rOhms * rOhms + xNet * xNet)
        val phaseDeg = atan2(xNet, rOhms) * 180.0 / PI
        val f0 = 1.0 / (2.0 * PI * sqrt(lH * cF))
        val pf = if (zMag > 0) cos(atan2(xNet, rOhms)) else 1.0
        val qFactor = if (rOhms > 0) (1.0 / rOhms) * sqrt(lH / cF) else Double.POSITIVE_INFINITY
        return CalcOutput(
            title = "Series RLC AC Analysis",
            primaryValue = "|Z| = ${formatSi(zMag, "Ω")}",
            secondaryMetrics = listOf(
                "Resonant f₀" to formatSi(f0, "Hz"),
                "Phase ∠Z" to String.format("%.1f°", phaseDeg),
                "Power Factor" to String.format("%.3f", pf),
                "XL / XC" to "${formatSi(xl, "Ω")} / ${formatSi(xc, "Ω")}",
                "Q-Factor" to if (qFactor.isFinite()) String.format("%.2f", qFactor) else "∞"
            ),
            formula = "Z = √(R² + (XL − XC)²),   f₀ = 1 / (2π√LC)",
            steps = listOf(
                CalcStep("Inductive XL", "2π × $freqHz × ${lMilliHenry}mH = ${formatSi(xl, "Ω")}"),
                CalcStep("Capacitive XC", "1 / (2π × $freqHz × ${cMicroFarads}µF) = ${formatSi(xc, "Ω")}"),
                CalcStep("Impedance", "|Z| = ${formatSi(zMag, "Ω")} ∠ ${String.format("%.1f°", phaseDeg)}"),
                CalcStep("Resonance", "f₀ = ${formatSi(f0, "Hz")}")
            ),
            explanation = if (xNet > 0) "Net inductive impedance (current lags voltage)." else if (xNet < 0) "Net capacitive impedance (current leads voltage)." else "Circuit is at exact resonance (unity power factor)."
        )
    }

    // 9. Op-Amp Gain (Inverting & Non-Inverting)
    fun opAmpGain(rIn: Double, rFeedback: Double, vin: Double, inverting: Boolean): CalcOutput {
        if (rIn <= 0.0 || rFeedback <= 0.0) return invalid("Op-Amp Gain", "Rin and Rf must be > 0 Ω.")
        val gain = if (inverting) -(rFeedback / rIn) else 1.0 + (rFeedback / rIn)
        val vout = gain * vin
        val gainDb = 20.0 * kotlin.math.log10(abs(gain).coerceAtLeast(1e-9))
        return CalcOutput(
            title = if (inverting) "Inverting Op-Amp" else "Non-Inverting Op-Amp",
            primaryValue = String.format("Av = %.2f (%.1f dB)", gain, gainDb),
            secondaryMetrics = listOf(
                "Output Vout" to formatSi(vout, "V"),
                "Input Z" to if (inverting) formatSi(rIn, "Ω") else "High (≈ MΩ–GΩ)"
            ),
            formula = if (inverting) "Av = −Rf / Rin" else "Av = 1 + (Rf / Rin)",
            steps = listOf(
                CalcStep("Closed-Loop Gain", "Av = ${String.format("%.3f", gain)}"),
                CalcStep("Output Voltage", "Vout = ${String.format("%.3f", gain)} × $vin V = ${formatSi(vout, "V")}")
            ),
            explanation = if (inverting) "Output is 180° out of phase with Vin; virtual ground exists at the inverting terminal." else "Output stays in phase with Vin with very high input impedance.",
            warning = if (abs(vout) > 12.0) "Ensure op-amp supply rails exceed ${formatSi(abs(vout), "V")} to prevent clipping." else null
        )
    }

    // 10. 555 Timer Astable Calculator
    fun timer555Astable(r1Ohms: Double, r2Ohms: Double, cMicroFarads: Double): CalcOutput {
        if (r1Ohms <= 0.0 || r2Ohms <= 0.0 || cMicroFarads <= 0.0) {
            return invalid("555 Astable Timer", "R1, R2, and C must all be > 0.")
        }
        val cF = cMicroFarads * 1e-6
        val tHigh = ln(2.0) * (r1Ohms + r2Ohms) * cF
        val tLow = ln(2.0) * r2Ohms * cF
        val period = tHigh + tLow
        val freq = 1.0 / period
        val duty = (tHigh / period) * 100.0
        return CalcOutput(
            title = "555 Timer Astable Multivibrator",
            primaryValue = formatSi(freq, "Hz"),
            secondaryMetrics = listOf(
                "Duty Cycle" to String.format("%.1f%%", duty),
                "Time HIGH" to formatSi(tHigh, "s"),
                "Time LOW" to formatSi(tLow, "s"),
                "Period (T)" to formatSi(period, "s")
            ),
            formula = "f = 1.44 / ((R1 + 2·R2)·C),   D = (R1 + R2)/(R1 + 2·R2)",
            steps = listOf(
                CalcStep("T_high", "0.693 × (${formatSi(r1Ohms + r2Ohms, "Ω")}) × ${cMicroFarads}µF = ${formatSi(tHigh, "s")}"),
                CalcStep("T_low", "0.693 × ${formatSi(r2Ohms, "Ω")} × ${cMicroFarads}µF = ${formatSi(tLow, "s")}"),
                CalcStep("Frequency", "f = 1 / ${formatSi(period, "s")} = ${formatSi(freq, "Hz")}")
            ),
            explanation = "Standard 555 astable topology always produces duty cycle > 50% because charging passes through R1+R2 while discharging passes only through R2."
        )
    }

    // 11. Number System & Bitwise Converter (Digital)
    fun numberSystemConvert(input: String, radix: Int): CalcOutput {
        val cleaned = input.trim().removePrefix("0x").removePrefix("0X").removePrefix("0b").removePrefix("0B")
        val value = cleaned.toLongOrNull(radix)
            ?: return invalid("Number Converter", "Invalid base-$radix integer input.")
        val bin = value.toString(2).padStart(8, '0')
        val hex = "0x" + value.toString(16).uppercase()
        val oct = "0o" + value.toString(8)
        return CalcOutput(
            title = "Number System Converter",
            primaryValue = "Dec: $value",
            secondaryMetrics = listOf(
                "Binary" to "0b$bin",
                "Hexadecimal" to hex,
                "Octal" to oct,
                "Bitwise NOT (8-bit)" to "0b${((value.inv()) and 0xFF).toString(2).padStart(8, '0')}"
            ),
            formula = "Value = Σ dᵢ · baseⁱ",
            steps = listOf(
                CalcStep("Parsed Base-$radix", "$cleaned (base $radix) = $value (base 10)"),
                CalcStep("Hex / Bin", "$hex  |  0b$bin")
            ),
            explanation = "Essential for register bitmask manipulation, I2C addressing, and digital logic debugging."
        )
    }

    // 12. Embedded ADC & PWM Timer Prescaler
    fun adcVoltage(rawCount: Int, resolutionBits: Int, vRef: Double): CalcOutput {
        if (resolutionBits !in 6..24 || vRef <= 0.0) return invalid("ADC Calculator", "Resolution must be 6–24 bits and Vref > 0V.")
        val maxCount = (1L shl resolutionBits) - 1L
        if (rawCount < 0 || rawCount > maxCount) return invalid("ADC Calculator", "Raw count must be between 0 and $maxCount.")
        val stepMv = (vRef / maxCount.toDouble()) * 1000.0
        val voltage = (rawCount.toDouble() / maxCount.toDouble()) * vRef
        return CalcOutput(
            title = "ADC Digital-to-Voltage",
            primaryValue = formatSi(voltage, "V"),
            secondaryMetrics = listOf(
                "LSB Step Size" to String.format("%.3f mV/bit", stepMv),
                "Max Count" to maxCount.toString(),
                "Percent Full Scale" to String.format("%.1f%%", (rawCount.toDouble() / maxCount) * 100.0)
            ),
            formula = "V = (ADC_raw / (2^N − 1)) × Vref",
            steps = listOf(
                CalcStep("Max Steps", "2^$resolutionBits − 1 = $maxCount"),
                CalcStep("LSB Resolution", "$vRef V / $maxCount = ${String.format("%.3f", stepMv)} mV"),
                CalcStep("Measured Voltage", "($rawCount / $maxCount) × $vRef V = ${formatSi(voltage, "V")}")
            ),
            explanation = "Represents ideal uniform quantization; real ADCs also specify INL/DNL and ±1 LSB noise."
        )
    }

    fun pwmTimerPrescaler(clockMhz: Double, prescaler: Int, arrPeriod: Int, dutyPercent: Double): CalcOutput {
        if (clockMhz <= 0.0 || prescaler < 1 || arrPeriod < 1) return invalid("PWM Timer", "Clock, prescaler, and ARR period must be > 0.")
        val duty = dutyPercent.coerceIn(0.0, 100.0)
        val fClk = clockMhz * 1e6
        val fPwm = fClk / (prescaler.toDouble() * (arrPeriod.toDouble() + 1.0))
        val ccr = ((arrPeriod + 1) * (duty / 100.0)).toInt()
        val periodUs = 1e6 / fPwm
        return CalcOutput(
            title = "MCU Timer PWM Calculator",
            primaryValue = formatSi(fPwm, "Hz"),
            secondaryMetrics = listOf(
                "Compare Reg (CCR)" to "$ccr / $arrPeriod",
                "Period" to String.format("%.2f µs", periodUs),
                "Pulse Width (Ton)" to String.format("%.2f µs", periodUs * duty / 100.0)
            ),
            formula = "f_PWM = f_CLK / (PSC × (ARR + 1))",
            steps = listOf(
                CalcStep("Timer Tick", "${clockMhz} MHz / $prescaler = ${formatSi(fClk / prescaler, "Hz")}"),
                CalcStep("PWM Frequency", "${formatSi(fClk / prescaler, "Hz")} / ${arrPeriod + 1} = ${formatSi(fPwm, "Hz")}"),
                CalcStep("Compare Value", "CCR = $ccr for ${String.format("%.1f", duty)}% duty")
            ),
            explanation = "Matches STM32, AVR/Arduino, and RP2040 hardware timer counter architecture."
        )
    }

    // 13. Sensor & Motor & PCB Calculators
    fun encoderToRpm(pulsesPerSec: Double, ppr: Double, gearRatio: Double): CalcOutput {
        if (ppr <= 0.0 || gearRatio <= 0.0 || pulsesPerSec < 0.0) return invalid("Encoder RPM", "PPR and gear ratio must be > 0.")
        val motorRpm = (pulsesPerSec / ppr) * 60.0
        val shaftRpm = motorRpm / gearRatio
        val radPerSec = shaftRpm * 2.0 * PI / 60.0
        return CalcOutput(
            title = "Encoder to Shaft RPM",
            primaryValue = String.format("%.1f RPM", shaftRpm),
            secondaryMetrics = listOf(
                "Motor RPM" to String.format("%.1f RPM", motorRpm),
                "Angular Vel (ω)" to String.format("%.2f rad/s", radPerSec)
            ),
            formula = "RPM_shaft = (Pulses/s × 60) / (PPR × GearRatio)",
            steps = listOf(
                CalcStep("Motor Shaft", "($pulsesPerSec / $ppr) × 60 = ${String.format("%.1f", motorRpm)} RPM"),
                CalcStep("After Gearbox", "${String.format("%.1f", motorRpm)} / $gearRatio = ${String.format("%.1f", shaftRpm)} RPM")
            ),
            explanation = "For 4× quadrature decoding on channels A and B, multiply native encoder PPR by 4."
        )
    }

    fun ipc2221TraceWidth(currentAmps: Double, tempRiseC: Double, copperOz: Double, externalLayer: Boolean): CalcOutput {
        if (currentAmps <= 0.0 || tempRiseC <= 0.0 || copperOz <= 0.0) return invalid("PCB Trace Width", "Current, ΔT, and copper weight must be > 0.")
        // IPC-2221 empirical formula: Area (mil^2) = (I / (k * dT^0.44))^(1/0.725)
        val k = if (externalLayer) 0.048 else 0.024
        val areaMil2 = (currentAmps / (k * tempRiseC.pow(0.44))).pow(1.0 / 0.725)
        val thicknessMil = copperOz * 1.378 // 1 oz copper ≈ 1.378 mil (35 µm)
        val widthMil = areaMil2 / thicknessMil
        val widthMm = widthMil * 0.0254
        return CalcOutput(
            title = "IPC-2221 PCB Trace Width",
            primaryValue = String.format("%.2f mm (%.1f mil)", widthMm, widthMil),
            secondaryMetrics = listOf(
                "Cross-Section" to String.format("%.1f mil²", areaMil2),
                "Layer Type" to if (externalLayer) "External (Outer)" else "Internal"
            ),
            formula = "A = (I / (k · ΔT^0.44))^(1/0.725),   W = A / (1.378 · oz)",
            steps = listOf(
                CalcStep("Copper Thickness", "$copperOz oz = ${String.format("%.2f", thicknessMil)} mil"),
                CalcStep("Required Area", "A = ${String.format("%.1f", areaMil2)} mil²"),
                CalcStep("Minimum Width", "W = ${String.format("%.1f", widthMil)} mil = ${String.format("%.2f", widthMm)} mm")
            ),
            explanation = "External traces dissipate heat better than internal traces, requiring half the width for the same ΔT."
        )
    }

    private fun nearestStandardE24(ohms: Double): Double {
        val e24 = doubleArrayOf(1.0, 1.1, 1.2, 1.3, 1.5, 1.6, 1.8, 2.0, 2.2, 2.4, 2.7, 3.0, 3.3, 3.6, 3.9, 4.3, 4.7, 5.1, 5.6, 6.2, 6.8, 7.5, 8.2, 9.1)
        if (ohms <= 0.0) return 1.0
        var decade = 1.0
        var scaled = ohms
        while (scaled >= 10.0) { scaled /= 10.0; decade *= 10.0 }
        while (scaled < 1.0) { scaled *= 10.0; decade /= 10.0 }
        val chosen = e24.firstOrNull { it >= scaled } ?: 10.0
        return chosen * decade
    }
}
