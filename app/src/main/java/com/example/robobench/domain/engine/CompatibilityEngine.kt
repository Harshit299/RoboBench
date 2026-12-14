package com.example.robobench.domain.engine

enum class CompatibilityStatus(val label: String) {
    VERIFIED_COMPATIBLE("Verified Compatible"),
    COMPATIBLE_WITH_CONDITIONS("Compatible with Conditions"),
    INCOMPATIBLE("Incompatible"),
    NEEDS_MORE_INFO("Requires More Information")
}

data class ComponentElectricalSpec(
    val id: String,
    val name: String,
    val category: String,
    val supplyMinV: Double,
    val supplyMaxV: Double,
    val logicVoltageV: Double?, // null if passive/power-only
    val maxCurrentDrawMa: Double,
    val maxSourceCurrentMa: Double = 0.0,
    val interfaces: Set<String> = emptySet(),
    val fiveVoltTolerant: Boolean = false
)

data class CompatibilityReport(
    val status: CompatibilityStatus,
    val summary: String,
    val checks: List<Pair<String, String>>
)

object CompatibilityEngine {

    fun checkCompatibility(selected: List<ComponentElectricalSpec>): CompatibilityReport {
        if (selected.size < 2) {
            return CompatibilityReport(
                status = CompatibilityStatus.NEEDS_MORE_INFO,
                summary = "Select at least two components to run an electrical compatibility check.",
                checks = emptyList()
            )
        }

        val checks = mutableListOf<Pair<String, String>>()
        var hasCondition = false
        var hasIncompatible = false

        // 1. Logic-level compatibility check
        val logicDevices = selected.filter { it.logicVoltageV != null }
        if (logicDevices.size >= 2) {
            val minLogic = logicDevices.minOf { it.logicVoltageV!! }
            val maxLogic = logicDevices.maxOf { it.logicVoltageV!! }
            if (maxLogic - minLogic > 0.5) {
                val lowerDevices = logicDevices.filter { it.logicVoltageV!! < maxLogic - 0.5 }
                val allTolerant = lowerDevices.all { it.fiveVoltTolerant }
                if (allTolerant) {
                    hasCondition = true
                    checks.add("Logic Levels" to "Mixed ${minLogic}V / ${maxLogic}V logic detected. 5V-tolerant inputs present, but verify specific pins.")
                } else {
                    hasCondition = true
                    checks.add("Logic Levels (Level Shifter Required)" to "${lowerDevices.joinToString { it.name }} (${minLogic}V) cannot accept raw ${maxLogic}V signals. Add a bidirectional level shifter or resistive divider.")
                }
            } else {
                checks.add("Logic Levels" to "Matched at ${maxLogic}V across logic devices.")
            }
        }

        // 2. Power rail & actuator current check
        val totalDrawMa = selected.sumOf { it.maxCurrentDrawMa }
        val sources = selected.filter { it.maxSourceCurrentMa > 0.0 }
        val mcus = selected.filter { it.category == "Microcontrollers" }
        val motors = selected.filter { it.category == "Motors" }
        val drivers = selected.filter { it.category == "Motor Drivers" }

        if (motors.isNotEmpty() && mcus.isNotEmpty() && drivers.isEmpty()) {
            hasIncompatible = true
            checks.add("Motor Drive Stage Missing" to "Never drive ${motors.joinToString { it.name }} directly from MCU GPIO pins (max 20–40 mA). Add an H-bridge or MOSFET driver (e.g., L298N, TB6612FNG).")
        }

        if (sources.isNotEmpty()) {
            val totalSupplyMa = sources.sumOf { it.maxSourceCurrentMa }
            if (totalDrawMa > totalSupplyMa) {
                hasIncompatible = true
                checks.add("Current Budget Exceeded" to "Combined draw (${totalDrawMa.toInt()} mA) exceeds power supply capacity (${totalSupplyMa.toInt()} mA).")
            } else {
                checks.add("Current Budget" to "Estimated peak load ${totalDrawMa.toInt()} mA fits within ${totalSupplyMa.toInt()} mA supply capacity.")
            }
        } else {
            checks.add("Power Supply" to "Total estimated current draw: ${totalDrawMa.toInt()} mA. Select a power source to verify headroom.")
        }

        // 3. Shared communication interfaces
        val allIfaces = selected.map { it.interfaces }.filter { it.isNotEmpty() }
        if (allIfaces.size >= 2) {
            val shared = allIfaces.reduce { acc, set -> acc.intersect(set) }
            if (shared.isNotEmpty()) {
                checks.add("Bus Interfaces" to "Shared protocol(s) found: ${shared.joinToString(", ")}.")
            } else {
                checks.add("Bus Interfaces" to "No common digital bus (UART/I2C/SPI) — check analog/GPIO/PWM pin wiring.")
            }
        }

        val status = when {
            hasIncompatible -> CompatibilityStatus.INCOMPATIBLE
            hasCondition -> CompatibilityStatus.COMPATIBLE_WITH_CONDITIONS
            sources.isEmpty() && logicDevices.size < 2 -> CompatibilityStatus.NEEDS_MORE_INFO
            else -> CompatibilityStatus.VERIFIED_COMPATIBLE
        }

        val summary = when (status) {
            CompatibilityStatus.VERIFIED_COMPATIBLE -> "All checked voltage, logic-level, and current limits are compatible."
            CompatibilityStatus.COMPATIBLE_WITH_CONDITIONS -> "Compatible when level-shifting or external power constraints are observed."
            CompatibilityStatus.INCOMPATIBLE -> "Critical electrical mismatch detected—review findings before wiring hardware."
            CompatibilityStatus.NEEDS_MORE_INFO -> "Add a microcontroller or power supply for complete electrical verification."
        }

        return CompatibilityReport(status, summary, checks)
    }
}
