package com.example.robobench.data.ai

import kotlinx.coroutines.delay

enum class AiAssistantMode(val label: String, val tagline: String) {
    LEARNING("Learning Tutor", "Step-by-step concepts, equations & practice hints"),
    CIRCUIT("Circuit Assistant", "Topology checks, resistor sizing & wiring diagnostics"),
    EMBEDDED("Embedded Systems", "MCU pinouts, timers, interrupts, UART/I²C/SPI"),
    ROBOTICS("Robotics & Control", "Kinematics, PID tuning, path planning & ROS 2"),
    CODE_DEBUGGER("Code Debugger", "Analyze C/C++/Python firmware errors & logic bugs"),
    PROJECT("Project Planner", "BOM selection, milestones & experiment checklists")
}

data class AiChatMessage(
    val id: Long,
    val isUser: Boolean,
    val mode: AiAssistantMode,
    val content: String,
    val isPlaceholderResponse: Boolean = false
)

interface EngineeringAiRepository {
    val requiresFirebaseNotice: String?
    suspend fun ask(mode: AiAssistantMode, prompt: String, activeContext: String): String
}

/**
 * Placeholder implementation used when Firebase AI Logic is not enabled.
 * Provides clearly labeled sample engineering guidance grounded in RoboBench's local knowledge
 * without making unauthenticated API calls or embedding client-side API keys.
 */
class LocalPlaceholderAiRepository : EngineeringAiRepository {
    override val requiresFirebaseNotice: String =
        "AI Assistant is running in offline sample mode. Enable Firebase AI Logic to connect live Gemini engineering responses."

    override suspend fun ask(mode: AiAssistantMode, prompt: String, activeContext: String): String {
        delay(350)
        val q = prompt.lowercase()
        val header = "[Sample Offline Response — Enable Firebase AI Logic for Live Gemini]\n" +
            "Mode: ${mode.label}" +
            (if (activeContext.isNotBlank()) " | Context: $activeContext\n\n" else "\n\n")

        val body = when {
            "pwm" in q || "motor" in q -> """
                **Verified Engineering Facts:**
                • Average DC motor voltage scales with duty cycle: V_avg ≈ V_supply × Duty.
                • Never drive motors directly from MCU GPIOs (20–40 mA max). Use an H-bridge (L298N, TB6612FNG) or logic-level MOSFET with a flyback diode.

                **Suggested Next Steps in RoboBench:**
                1. Open *Electronics Lab → PWM Timer Calculator* to compute PSC and ARR for 20 kHz silent motor drive.
                2. Test duty cycle vs. load in *Project Simulator → PWM DC Motor Control*.
                3. Tune closed-loop RPM in *Control Systems Lab → PID Simulator*.
            """.trimIndent()

            "pid" in q || "overshoot" in q || "oscillat" in q -> """
                **PID Tuning Checklist:**
                • High overshoot or sustained oscillation → Reduce Kp by 25–40% or increase Kd to add damping.
                • Persistent steady-state offset under load → Gradually increase Ki (and clamp integral term to prevent windup).
                • Sluggish rise time → Increase Kp incrementally while checking settling time.

                **Try It Live:** Switch to *Control Systems Lab* to adjust Kp, Ki, and Kd on the DC Motor or Self-Balancing plant.
            """.trimIndent()

            "i2c" in q || "spi" in q || "uart" in q || "esp32" in q || "stm32" in q -> """
                **Embedded Hardware Verification:**
                • **I²C:** Requires common GND and external 4.7 kΩ pull-up resistors on both SDA and SCL. Verify 7-bit address (e.g., MPU6050 = 0x68).
                • **Logic Levels:** ESP32 and Raspberry Pi Pico are strictly 3.3 V. Always divide down 5 V sensor outputs (like HC-SR04 ECHO) using 1 kΩ + 2 kΩ resistors.
                • **UART:** Cross TX → RX and RX → TX, and match baud rates within ±2%.

                **Open Tool:** Inspect board pins in *Embedded Systems Lab → Pinout Explorer* and bit timings in *Protocol Visualizer*.
            """.trimIndent()

            "led" in q || "resistor" in q || "ohm" in q || "divider" in q -> """
                **Circuit Analysis Breakdown:**
                • LED Series Resistor: R = (Vs − Vf) / If. For 5 V rail, Red LED (Vf ≈ 2.0 V), and 15 mA target → R = 3.0 / 0.015 = 200 Ω (pick standard 220 Ω).
                • Always check power rating: P = I² × R (keep below 0.25 W for standard axial resistors).

                **Verify:** Launch *Electronics Lab → LED Resistor Calculator* or build the circuit in *Circuit Builder* to run ERC + DC Nodal Analysis.
            """.trimIndent()

            mode == AiAssistantMode.CODE_DEBUGGER -> """
                **Systematic Firmware Debugging Steps:**
                1. Confirm `pinMode()` direction and peripheral clock enable before writing outputs.
                2. Check integer overflow or integer division truncation (e.g., use `3.3f / 4095.0f` instead of `3 / 4095`).
                3. Verify shared variables modified inside ISRs are declared `volatile`.
                4. Confirm common ground and probe the signal in *Protocol Visualizer*.
            """.trimIndent()

            mode == AiAssistantMode.ROBOTICS -> """
                **Robotics Analysis Guide:**
                • **2-Link Forward Kinematics:** x = L1·cos(θ1) + L2·cos(θ1 + θ2), y = L1·sin(θ1) + L2·sin(θ1 + θ2).
                • **Singularity Warning:** Keep θ2 away from 0° and 180° where det(J) = L1·L2·sin(θ2) → 0.
                • **Path Planning:** Use A* for shortest-path optimal grid search and RRT for fast continuous/high-DOF exploration.
            """.trimIndent()

            else -> """
                **Structured Engineering Approach (${mode.label}):**
                • **Verified Baseline:** Start by checking supply voltage rails, common ground continuity, and component current limits before modifying firmware.
                • **Assumptions to Confirm:** Target board logic level (3.3 V vs 5 V), load peak current, and required sampling/PWM frequency.
                • **Recommended RoboBench Workflow:** Review the related lesson → run the matching calculator → validate wiring in *Circuit Builder* → log findings in *Project Workspace*.
            """.trimIndent()
        }
        return header + body
    }
}
