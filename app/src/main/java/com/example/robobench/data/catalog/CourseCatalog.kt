package com.example.robobench.data.catalog

enum class Difficulty(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class VisualizerType(val label: String) {
    OHMS_CURRENT("Current & Resistance Flow"),
    RC_TRANSIENT("RC Charging & Discharging"),
    DIODE_CONDUCTION("PN Junction Diode I-V"),
    PWM_WAVEFORM("PWM Duty Cycle & Frequency"),
    LOGIC_GATES("Interactive Logic Gates"),
    OP_AMP_GAIN("Op-Amp Feedback Gain"),
    PID_STEP("PID Step Response"),
    ARM_KINEMATICS("2-Link Coordinate Transform")
}

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val typeLabel: String, // "Multiple Choice", "Numerical", "Circuit Fault", "Waveform"
    val options: List<String>,
    val correctIndex: Int,
    val hint: String,
    val explanation: String
)

data class LessonItem(
    val id: String,
    val subjectId: String,
    val title: String,
    val difficulty: Difficulty,
    val durationMinutes: Int,
    val prerequisites: List<String>,
    val objectives: List<String>,
    val explanation: String,
    val equations: List<Pair<String, String>>, // formula -> meaning
    val visualizer: VisualizerType,
    val practicalExample: String,
    val summary: String,
    val relatedCalculatorId: String,
    val relatedSimRoute: String,
    val quizzes: List<QuizQuestion>
)

data class SubjectTrack(
    val id: String,
    val code: String,
    val title: String,
    val subtitle: String,
    val difficulty: Difficulty,
    val topicsCovered: List<String>,
    val lessons: List<LessonItem>
)

object CourseCatalog {

    val subjects: List<SubjectTrack> = listOf(
        SubjectTrack(
            id = "ee_fundamentals",
            code = "A",
            title = "Electrical Engineering Fundamentals",
            subtitle = "Charge, Voltage, Current, Ohm's Law, Power & Kirchhoff's Laws",
            difficulty = Difficulty.BEGINNER,
            topicsCovered = listOf("Electricity & Charge", "Conductors & Insulators", "Voltage & Current", "Ohm's Law", "Power & Energy", "Series & Parallel", "KCL & KVL", "Grounding & Multimeters"),
            lessons = listOf(
                LessonItem(
                    id = "ee_ohms_law",
                    subjectId = "ee_fundamentals",
                    title = "Voltage, Current, Resistance & Ohm's Law",
                    difficulty = Difficulty.BEGINNER,
                    durationMinutes = 8,
                    prerequisites = listOf("None — foundational lesson"),
                    objectives = listOf(
                        "Distinguish conventional current direction from physical electron flow",
                        "Compute current, voltage drop, and dissipated power using Ohm's Law",
                        "Prevent component damage by sizing series current-limiting resistors"
                    ),
                    explanation = "Voltage (V) is electrical potential difference driving charge carriers through a circuit. Resistance (R) opposes charge flow and converts electrical energy to heat. In linear ohmic components, current (I) rises proportionally with voltage and falls inversely with resistance. Note that conventional current flows from positive (+) to negative (−), whereas free electrons drift from (−) toward (+).",
                    equations = listOf(
                        "V = I × R" to "Ohm's Law (Volts = Amps × Ohms)",
                        "P = V × I = I²R" to "Electrical Power dissipated as heat (Watts)"
                    ),
                    visualizer = VisualizerType.OHMS_CURRENT,
                    practicalExample = "Powering a 2.0 V red LED from a 5.0 V Arduino pin at 15 mA requires dropping 3.0 V across a series resistor: R = 3.0 V / 0.015 A = 200 Ω (use standard 220 Ω).",
                    summary = "Always verify both current (I = V/R) and resistor wattage (P = I²R) before energizing hardware.",
                    relatedCalculatorId = "ohms_law",
                    relatedSimRoute = "project_sim/led_resistor",
                    quizzes = CourseQuizBank.eeOhmsLaw
                ),
                LessonItem(
                    id = "ee_kcl_kvl",
                    subjectId = "ee_fundamentals",
                    title = "Series/Parallel Circuits, KCL & KVL",
                    difficulty = Difficulty.BEGINNER,
                    durationMinutes = 10,
                    prerequisites = listOf("Ohm's Law"),
                    objectives = listOf(
                        "Apply Kirchhoff's Current Law (KCL) at circuit junctions",
                        "Apply Kirchhoff's Voltage Law (KVL) around closed loops",
                        "Design accurate resistive voltage dividers"
                    ),
                    explanation = "Kirchhoff's Current Law states that charge is conserved at every node: ΣI_in = ΣI_out. Kirchhoff's Voltage Law states that energy is conserved around any closed loop: the algebraic sum of all voltage rises and drops equals zero. Together they form the foundation of Modified Nodal Analysis used inside circuit simulators.",
                    equations = listOf(
                        "Σ I_node = 0" to "Kirchhoff's Current Law (KCL)",
                        "Σ V_loop = 0" to "Kirchhoff's Voltage Law (KVL)",
                        "Vout = Vin · R2 / (R1 + R2)" to "Unloaded Voltage Divider"
                    ),
                    visualizer = VisualizerType.OHMS_CURRENT,
                    practicalExample = "Scaling a 5 V HC-SR04 ECHO pulse down to 3.3 V for an ESP32 input uses R1 = 1 kΩ and R2 = 2 kΩ: Vout = 5 × 2/(1+2) = 3.33 V.",
                    summary = "Series elements share identical current; parallel elements share identical node voltage.",
                    relatedCalculatorId = "voltage_divider",
                    relatedSimRoute = "circuit_builder",
                    quizzes = CourseQuizBank.eeKclKvl
                )
            )
        ),
        SubjectTrack(
            id = "circuit_analysis",
            code = "B",
            title = "Circuit Analysis & AC Networks",
            subtitle = "Nodal, Mesh, Thevenin/Norton, RC/RL/RLC Transients & Phasors",
            difficulty = Difficulty.INTERMEDIATE,
            topicsCovered = listOf("Nodal & Mesh Analysis", "Thevenin & Norton", "Superposition", "Max Power Transfer", "RC/RL/RLC Transients", "Phasors & Impedance", "Resonance & Complex Power"),
            lessons = listOf(
                LessonItem(
                    id = "ca_rc_transient",
                    subjectId = "circuit_analysis",
                    title = "RC Transient Response & Time Constants",
                    difficulty = Difficulty.INTERMEDIATE,
                    durationMinutes = 11,
                    prerequisites = listOf("KCL & KVL"),
                    objectives = listOf(
                        "Calculate the time constant τ = R·C for charging and discharging",
                        "Predict capacitor voltage at 1τ, 3τ, and 5τ",
                        "Relate RC time constant to first-order low-pass cutoff frequency"
                    ),
                    explanation = "A capacitor resists instantaneous voltage change because stored charge Q = C·V requires finite current I = C·(dV/dt). When stepped from 0 V to Vs through resistor R, voltage climbs exponentially toward Vs with time constant τ = R·C. The same RC network attenuates AC frequencies above fc = 1/(2πRC).",
                    equations = listOf(
                        "Vc(t) = Vs · (1 − e^(−t/RC))" to "Step charging curve",
                        "τ = R × C" to "Time constant (63.2% of final value)",
                        "fc = 1 / (2πRC)" to "−3 dB Low-Pass Cutoff Frequency"
                    ),
                    visualizer = VisualizerType.RC_TRANSIENT,
                    practicalExample = "Hardware switch debouncing with R = 10 kΩ and C = 1 µF yields τ = 10 ms, filtering mechanical contact bounce cleanly before a microcontroller GPIO.",
                    summary = "Capacitors behave as short circuits at t = 0+ and open circuits in DC steady state (t > 5τ).",
                    relatedCalculatorId = "rc_time",
                    relatedSimRoute = "project_sim/rc_charging",
                    quizzes = CourseQuizBank.caRcTransient
                )
            )
        ),
        SubjectTrack(
            id = "analog_electronics",
            code = "C",
            title = "Analog Electronics",
            subtitle = "Diodes, BJTs, MOSFETs, Op-Amps, Active Filters, 555 Timers & Power",
            difficulty = Difficulty.INTERMEDIATE,
            topicsCovered = listOf("PN & Zener Diodes", "Rectifiers", "BJT & MOSFET Switching", "Amplifiers", "Operational Amplifiers", "Comparators & Schmitt Triggers", "Filters & Oscillators", "Linear & Switching Regulators"),
            lessons = listOf(
                LessonItem(
                    id = "an_opamp",
                    subjectId = "analog_electronics",
                    title = "Operational Amplifiers & Negative Feedback",
                    difficulty = Difficulty.INTERMEDIATE,
                    durationMinutes = 12,
                    prerequisites = listOf("Circuit Analysis"),
                    objectives = listOf(
                        "Apply the two golden rules of ideal negative-feedback op-amps",
                        "Design inverting and non-inverting amplifier stages",
                        "Recognize rail saturation and slew-rate limits"
                    ),
                    explanation = "An operational amplifier amplifies the voltage difference between its non-inverting (+) and inverting (−) inputs by a massive open-loop gain (>100,000). With negative feedback from output to (−), the op-amp drives its output to keep V+ ≈ V− while drawing virtually zero input current.",
                    equations = listOf(
                        "Av (Non-Inverting) = 1 + Rf / Rin" to "In-phase voltage gain ≥ 1",
                        "Av (Inverting) = −Rf / Rin" to "180° phase-inverted gain"
                    ),
                    visualizer = VisualizerType.OP_AMP_GAIN,
                    practicalExample = "Amplifying a 10 mV/°C LM35 temperature sensor by 5× uses a non-inverting stage with Rin = 10 kΩ and Rf = 40 kΩ to maximize 5 V ADC resolution.",
                    summary = "Negative feedback trades raw open-loop gain for precise, resistor-defined gain and linearity.",
                    relatedCalculatorId = "opamp_gain",
                    relatedSimRoute = "project_sim/opamp_noninv",
                    quizzes = CourseQuizBank.anOpAmp
                ),
                LessonItem(
                    id = "an_diodes_mosfet",
                    subjectId = "analog_electronics",
                    title = "Diodes, Rectifiers & MOSFET Switching",
                    difficulty = Difficulty.INTERMEDIATE,
                    durationMinutes = 10,
                    prerequisites = listOf("Ohm's Law"),
                    objectives = listOf(
                        "Explain PN junction forward bias (~0.7 V silicon) and reverse blocking",
                        "Use N-channel logic-level MOSFETs to switch high-current loads",
                        "Place flyback diodes across inductive motor and relay coils"
                    ),
                    explanation = "Diodes conduct readily once anode-to-cathode voltage exceeds Vf (~0.7 V Si, ~0.3 V Schottky) and block reverse current. Logic-level MOSFETs act as voltage-controlled low-resistance switches (Rds(on) in milliohms) when Vgs exceeds threshold Vgs(th), enabling a 3.3 V or 5 V MCU pin to switch multi-amp motors efficiently.",
                    equations = listOf(
                        "P_cond = I² × Rds(on)" to "MOSFET conduction power loss",
                        "V_L = L · (di/dt)" to "Inductive flyback spike requiring a freewheeling diode"
                    ),
                    visualizer = VisualizerType.DIODE_CONDUCTION,
                    practicalExample = "Switching a 12 V, 2 A DC motor from an ESP32 uses an IRLZ44N logic-level MOSFET (with 10 kΩ gate pull-down and 1N5819 flyback diode across the motor).",
                    summary = "Always pick logic-level MOSFETs (Vgs(th) < 2 V) for 3.3 V MCUs and never omit flyback diodes on coils.",
                    relatedCalculatorId = "led_resistor",
                    relatedSimRoute = "project_sim/mosfet_switch",
                    quizzes = CourseQuizBank.anDiodesMosfet
                )
            )
        ),
        SubjectTrack(
            id = "digital_logic",
            code = "D",
            title = "Digital Electronics & Logic Design",
            subtitle = "Binary/Hex, Logic Gates, Boolean Algebra, Adders, Flip-Flops & FSMs",
            difficulty = Difficulty.BEGINNER,
            topicsCovered = listOf("Binary & Hex", "Logic Gates", "Boolean Algebra & De Morgan", "Adders & MUX", "Latches & Flip-Flops", "Counters & Shift Registers", "Finite State Machines", "Timing Diagrams"),
            lessons = listOf(
                LessonItem(
                    id = "dig_gates_boolean",
                    subjectId = "digital_logic",
                    title = "Logic Gates, Truth Tables & Combinational Design",
                    difficulty = Difficulty.BEGINNER,
                    durationMinutes = 9,
                    prerequisites = listOf("None"),
                    objectives = listOf(
                        "Predict outputs for AND, OR, NOT, NAND, NOR, and XOR gates",
                        "Apply De Morgan's Laws to simplify Boolean expressions",
                        "Combine XOR and AND gates to form a Binary Half Adder"
                    ),
                    explanation = "Digital systems encode information as discrete HIGH (1) and LOW (0) voltage states. Combinational logic circuits produce outputs solely from present inputs. NAND and NOR are universal gates—any digital processor can be synthesized purely from NAND gates.",
                    equations = listOf(
                        "¬(A · B) = ¬A + ¬B" to "De Morgan's First Theorem",
                        "Sum = A ⊕ B,  Carry = A · B" to "1-Bit Binary Half Adder"
                    ),
                    visualizer = VisualizerType.LOGIC_GATES,
                    practicalExample = "Quadrature rotary encoder decoding uses XOR edge detection combined with a D flip-flop to sense clockwise vs. counter-clockwise shaft rotation.",
                    summary = "Verify digital designs by building exhaustive truth tables before wiring ICs or writing HDL.",
                    relatedCalculatorId = "number_system",
                    relatedSimRoute = "project_sim/half_adder",
                    quizzes = CourseQuizBank.digGatesBoolean
                )
            )
        ),
        SubjectTrack(
            id = "embedded_systems",
            code = "E",
            title = "Embedded Systems & Peripherals",
            subtitle = "GPIO, ADC/DAC, PWM, Timers, Interrupts, UART, I²C, SPI, CAN & RTOS",
            difficulty = Difficulty.INTERMEDIATE,
            topicsCovered = listOf("MCU Architecture", "GPIO & Pull-ups", "ADC & DAC", "PWM & Timers", "Interrupts & Watchdogs", "UART / SPI / I2C / CAN", "Embedded C/C++", "RTOS Fundamentals"),
            lessons = listOf(
                LessonItem(
                    id = "emb_pwm",
                    subjectId = "embedded_systems",
                    title = "PWM Generation, Hardware Timers & Duty Cycle",
                    difficulty = Difficulty.INTERMEDIATE,
                    durationMinutes = 10,
                    prerequisites = listOf("Digital Logic", "Ohm's Law"),
                    objectives = listOf(
                        "Compute PWM frequency from timer clock, prescaler, and auto-reload period",
                        "Control effective average voltage delivered to LEDs, servos, and DC motors",
                        "Choose PWM frequencies that avoid audible motor whine"
                    ),
                    explanation = "Pulse-Width Modulation switches a digital output rapidly between 0 V and Vcc. By varying the ratio of ON time to total period (Duty Cycle = Ton / T), a microcontroller controls average power delivered to loads with minimal switching heat loss. Hardware timers generate jitter-free PWM independently of the CPU loop.",
                    equations = listOf(
                        "V_avg = Vcc × (Duty / 100%)" to "Average output voltage",
                        "f_PWM = f_CLK / (PSC × (ARR + 1))" to "Hardware Timer Frequency"
                    ),
                    visualizer = VisualizerType.PWM_WAVEFORM,
                    practicalExample = "Standard hobby servos expect 50 Hz PWM (20 ms period) where pulse width 1.0 ms = 0°, 1.5 ms = 90°, and 2.0 ms = 180°. DC motors often use 15–25 kHz to stay silent above human hearing.",
                    summary = "PWM frequency controls ripple and acoustic noise; duty cycle controls average power or servo angle.",
                    relatedCalculatorId = "pwm_timer",
                    relatedSimRoute = "project_sim/pwm_dc_motor",
                    quizzes = CourseQuizBank.embPwm
                )
            )
        ),
        SubjectTrack(
            id = "mcu_boards",
            code = "F",
            title = "Microcontroller Tracks (Arduino, ESP32, STM32, Pico)",
            subtitle = "Board Architecture, Pin Mapping, Peripherals & Firmware Workflows",
            difficulty = Difficulty.BEGINNER,
            topicsCovered = listOf("Arduino Uno & Mega (5V AVR)", "ESP32 DevKit (Dual-Core Wi-Fi/BLE)", "STM32 Blue Pill (ARM Cortex-M3)", "Raspberry Pi Pico (RP2040 PIO)"),
            lessons = listOf(
                LessonItem(
                    id = "mcu_compare",
                    subjectId = "mcu_boards",
                    title = "Choosing Between Arduino, ESP32, STM32 & RP2040",
                    difficulty = Difficulty.BEGINNER,
                    durationMinutes = 8,
                    prerequisites = listOf("Embedded Systems"),
                    objectives = listOf(
                        "Compare 5 V vs. 3.3 V logic levels, clock speeds, ADC bits, and peripherals",
                        "Identify special boot/strapping pin restrictions on ESP32 and STM32",
                        "Select the right development board for robotics and IoT builds"
                    ),
                    explanation = "Arduino Uno (ATmega328P, 16 MHz, 5 V) is ideal for learning and simple 5 V sensor rigs. ESP32 (240 MHz dual-core, 3.3 V) brings Wi-Fi/BLE and 12-bit ADC. STM32F103 Blue Pill (72 MHz ARM Cortex-M3) excels at deterministic motor timers and CAN/industrial control. Raspberry Pi Pico (133 MHz dual Cortex-M0+) adds programmable PIO state machines.",
                    equations = listOf(
                        "ADC Step = Vref / (2^N − 1)" to "10-bit (1023) vs 12-bit (4095) quantization"
                    ),
                    visualizer = VisualizerType.PWM_WAVEFORM,
                    practicalExample = "For a Wi-Fi teleoperated rover with IMU and dual encoders, ESP32 provides built-in wireless telemetry and hardware PCNT pulse counters.",
                    summary = "Always verify GPIO voltage tolerance (3.3 V vs 5 V) in the Pinout Explorer before wiring sensors.",
                    relatedCalculatorId = "adc_voltage",
                    relatedSimRoute = "embedded_lab",
                    quizzes = CourseQuizBank.mcuCompare
                )
            )
        ),
        SubjectTrack(
            id = "robotics_mechatronics",
            code = "G",
            title = "Robotics, Kinematics & ROS 2",
            subtitle = "DOF, Forward/Inverse Kinematics, DH Parameters, Mobile Robotics & SLAM",
            difficulty = Difficulty.ADVANCED,
            topicsCovered = listOf("Coordinate Frames", "Forward & Inverse Kinematics", "DH Parameters & Jacobians", "Singularities", "Differential Drive & Odometry", "A* / Dijkstra / RRT", "ROS 2 Nodes, Topics & URDF"),
            lessons = listOf(
                LessonItem(
                    id = "rob_kinematics",
                    subjectId = "robotics_mechatronics",
                    title = "Planar Manipulator Forward & Inverse Kinematics",
                    difficulty = Difficulty.ADVANCED,
                    durationMinutes = 14,
                    prerequisites = listOf("Trigonometry & Matrices"),
                    objectives = listOf(
                        "Compute end-effector pose (x, y, φ) from joint angles via Forward Kinematics",
                        "Solve closed-form elbow-up/elbow-down Inverse Kinematics via Law of Cosines",
                        "Recognize kinematic singularities where det(J) → 0"
                    ),
                    explanation = "Forward Kinematics maps joint variables (θ₁, θ₂) uniquely to Cartesian tool position (x, y). Inverse Kinematics reverses this mapping to command motors to reach a target coordinate—often yielding multiple solutions (elbow-up vs. elbow-down) or no solution outside the reachable workspace. Near full extension (θ₂ ≈ 0° or 180°), the Jacobian determinant vanishes and the arm loses mobility along the radial direction.",
                    equations = listOf(
                        "x = L1·cos(θ1) + L2·cos(θ1 + θ2)" to "2-Link Forward Kinematics X",
                        "y = L1·sin(θ1) + L2·sin(θ1 + θ2)" to "2-Link Forward Kinematics Y",
                        "det(J) = L1 · L2 · sin(θ2)" to "Singular when sin(θ2) = 0"
                    ),
                    visualizer = VisualizerType.ARM_KINEMATICS,
                    practicalExample = "A pick-and-place SCARA arm with L1 = 150 mm and L2 = 120 mm has an annular workspace from 30 mm to 270 mm radius.",
                    summary = "Plan smooth joint trajectories away from workspace boundaries to avoid infinite joint velocity near singularities.",
                    relatedCalculatorId = "encoder_rpm",
                    relatedSimRoute = "robotics_lab",
                    quizzes = CourseQuizBank.robKinematics
                ),
                LessonItem(
                    id = "rob_ros2",
                    subjectId = "robotics_mechatronics",
                    title = "ROS 2 Architecture: Nodes, Topics, Services, TF2 & URDF",
                    difficulty = Difficulty.INTERMEDIATE,
                    durationMinutes = 11,
                    prerequisites = listOf("Python / C++ Basics"),
                    objectives = listOf(
                        "Differentiate ROS 2 Topics (pub/sub), Services (req/res), and Actions (long-running)",
                        "Understand robot geometry in URDF and coordinate transforms in TF2",
                        "Connect Nav2 planning and SLAM to differential-drive velocity topics (/cmd_vel)"
                    ),
                    explanation = "ROS 2 decomposes autonomous robots into modular processes called Nodes communicating over DDS. Continuous sensor streams (LiDAR scans, odometry, /cmd_vel) use asynchronous Topics. One-shot commands use Services, while preemptable navigation goals use Actions. URDF describes link geometry and joints, while TF2 broadcasts live 3D coordinate frame trees.",
                    equations = listOf(
                        "v = (vR + vL) / 2,   ω = (vR − vL) / L" to "Twist (/cmd_vel) to differential wheel speeds"
                    ),
                    visualizer = VisualizerType.ARM_KINEMATICS,
                    practicalExample = "Publishing geometry_msgs/Twist on /cmd_vel commands a mobile robot's linear velocity (m/s) and yaw rate (rad/s).",
                    summary = "Use Topics for high-rate sensor/control streams and Actions for Nav2 goal execution with feedback.",
                    relatedCalculatorId = "encoder_rpm",
                    relatedSimRoute = "programming_studio",
                    quizzes = CourseQuizBank.robRos2
                )
            )
        ),
        SubjectTrack(
            id = "control_systems",
            code = "H",
            title = "Control Systems & Sensor Fusion",
            subtitle = "Transfer Functions, Stability, PID Tuning, Bode Plots & Kalman Filters",
            difficulty = Difficulty.ADVANCED,
            topicsCovered = listOf("Transfer Functions", "1st & 2nd-Order Response", "Stability & Root Locus", "Bode Plots", "PID Control", "State-Space", "Complementary & Kalman Filters"),
            lessons = listOf(
                LessonItem(
                    id = "ctrl_pid",
                    subjectId = "control_systems",
                    title = "Closed-Loop PID Control & Step Response Tuning",
                    difficulty = Difficulty.INTERMEDIATE,
                    durationMinutes = 12,
                    prerequisites = listOf("Calculus Basics"),
                    objectives = listOf(
                        "Understand how Kp, Ki, and Kd independently shape rise time, overshoot, and steady-state error",
                        "Prevent integral windup when actuators saturate",
                        "Tune a DC motor or balancing robot systematically"
                    ),
                    explanation = "A PID controller computes control effort u(t) from error e(t) = Setpoint − Measured. Proportional (Kp) accelerates response but leaves steady-state offset and causes oscillation if too high. Integral (Ki) eliminates steady-state error by accumulating past error. Derivative (Kd) reacts to error rate of change, adding damping to curb overshoot.",
                    equations = listOf(
                        "u(t) = Kp·e(t) + Ki·∫e(t)dt + Kd·de(t)/dt" to "Parallel PID Control Law"
                    ),
                    visualizer = VisualizerType.PID_STEP,
                    practicalExample = "For DC motor speed control, start with Ki = Kd = 0, raise Kp until brisk response, add Ki to zero steady load sag, then add mild Kd if overshoot exceeds 5%.",
                    summary = "Measure Rise Time, Overshoot %, Settling Time, and Steady-State Error while tuning—never tune blind.",
                    relatedCalculatorId = "pwm_timer",
                    relatedSimRoute = "control_lab",
                    quizzes = CourseQuizBank.ctrlPid
                )
            )
        ),
        SubjectTrack(
            id = "physics_math",
            code = "I–J",
            title = "Engineering Physics & Mathematics",
            subtitle = "Mechanics, Electromagnetism, Vectors, Matrices, Complex Numbers & Calculus",
            difficulty = Difficulty.BEGINNER,
            topicsCovered = listOf("Torque & Rotational Inertia", "Electromagnetic Induction", "Trigonometry & Vectors", "4×4 Homogeneous Matrices", "Complex Phasors", "Differential Equations"),
            lessons = listOf(
                LessonItem(
                    id = "pm_em_torque",
                    subjectId = "physics_math",
                    title = "Electromagnetism, Back-EMF & Rotational Torque",
                    difficulty = Difficulty.BEGINNER,
                    durationMinutes = 9,
                    prerequisites = listOf("Electrical Fundamentals"),
                    objectives = listOf(
                        "Connect Lorentz force (F = I·L×B) to DC motor shaft torque",
                        "Explain why spinning motors generate Back-EMF opposing supply voltage",
                        "Calculate gearbox torque multiplication and speed reduction"
                    ),
                    explanation = "Current flowing through a conductor inside a magnetic field experiences mechanical force, producing rotor torque τ = Kt·I. Simultaneously, as the rotor spins inside the stator field, Faraday's law induces a back electromotive force (Back-EMF = Ke·ω) opposing supply voltage, naturally limiting no-load speed.",
                    equations = listOf(
                        "τ = Kt × I" to "Motor torque proportional to armature current",
                        "V = I·R + Ke·ω" to "DC Motor steady-state voltage equation"
                    ),
                    visualizer = VisualizerType.OHMS_CURRENT,
                    practicalExample = "Adding a 30:1 gearbox to a high-speed 6000 RPM motor yields 200 RPM output shaft speed with nearly 30× higher torque (minus gear efficiency losses).",
                    summary = "Stall torque happens at zero speed (zero Back-EMF), which is why motor stall current peaks dramatically.",
                    relatedCalculatorId = "encoder_rpm",
                    relatedSimRoute = "module/dc_motor",
                    quizzes = CourseQuizBank.pmEmTorque
                )
            )
        ),
        SubjectTrack(
            id = "comp_arch_pcb_ai",
            code = "K–M",
            title = "Computer Architecture, PCB Design & Signal/Edge AI",
            subtitle = "CPU/ALU, Bitwise C, Schematics & PCB Routing, Sampling, FFT & Edge AI",
            difficulty = Difficulty.INTERMEDIATE,
            topicsCovered = listOf("Registers & ALU", "Bitwise Embedded C", "PCB Stackups & Ground Planes", "IPC-2221 Trace Width & DRC", "Nyquist Sampling & Digital Filters", "Edge AI for Robotics"),
            lessons = listOf(
                LessonItem(
                    id = "pcb_foundations",
                    subjectId = "comp_arch_pcb_ai",
                    title = "PCB Layout, Ground Planes, Trace Width & DRC",
                    difficulty = Difficulty.INTERMEDIATE,
                    durationMinutes = 10,
                    prerequisites = listOf("Circuit Analysis"),
                    objectives = listOf(
                        "Size copper power traces safely using IPC-2221 current & ΔT limits",
                        "Place 100 nF decoupling capacitors immediately adjacent to IC power pins",
                        "Maintain solid reference ground planes to minimize EMI and return-path inductance"
                    ),
                    explanation = "Transitioning a breadboard prototype into a reliable PCB requires clean schematic net labels, accurate component footprints, short high-current power paths, continuous ground return planes, and mandatory Design Rule Checks (clearance, trace width, silkscreen, drill sizes) prior to exporting Gerber and drill files.",
                    equations = listOf(
                        "f_sample ≥ 2 × f_max" to "Nyquist-Shannon Sampling Theorem (Signal Processing)",
                        "W_trace = f(I, ΔT, oz)" to "IPC-2221 Trace Width Sizing"
                    ),
                    visualizer = VisualizerType.RC_TRANSIENT,
                    practicalExample = "A 3 A motor power rail on 1 oz external copper (10 °C rise) requires at least ~1.4 mm trace width—far wider than a 0.25 mm digital signal trace.",
                    summary = "Route high-speed clocks and power loops first, pour a continuous ground plane, and always run ERC + DRC.",
                    relatedCalculatorId = "pcb_trace",
                    relatedSimRoute = "pcb_lab",
                    quizzes = CourseQuizBank.pcbFoundations
                )
            )
        )
    )

    val allLessons: List<LessonItem> = subjects.flatMap { it.lessons }

    fun findLesson(id: String): LessonItem = allLessons.firstOrNull { it.id == id } ?: allLessons.first()
    fun findSubject(id: String): SubjectTrack = subjects.firstOrNull { it.id == id } ?: subjects.first()
}
