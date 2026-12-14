package com.example.robobench.data.catalog

import com.example.robobench.domain.engine.WireSignalKind

data class HowItWorksStep(
    val stepNumber: Int,
    val title: String,
    val activeComponent: String,
    val signalType: WireSignalKind,
    val explanation: String,
    val liveSignalNote: String
)

data class FaultDemo(
    val id: String,
    val title: String,
    val componentAffected: String,
    val outcomeSummary: String,
    val engineeringReason: String
)

data class SimParamSpec(
    val key: String,
    val label: String,
    val unit: String,
    val min: Float,
    val max: Float,
    val defaultValue: Float
)

data class SimProjectItem(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: Difficulty,
    val fidelityBadge: String,
    val overview: String,
    val objectives: List<String>,
    val components: List<String>,
    val estimatedCostUsd: Double,
    val wiringSummary: String,
    val params: List<SimParamSpec>,
    val howItWorksSteps: List<HowItWorksStep>,
    val faultDemos: List<FaultDemo>,
    val exampleCode: String,
    val troubleshooting: List<String>,
    val relatedLessonId: String,
    val relatedCalcId: String
)

data class CodeTemplateItem(
    val id: String,
    val title: String,
    val platform: String, // Arduino C++, ESP-IDF, STM32 HAL, MicroPython, Python / ROS 2
    val category: String,
    val description: String,
    val code: String
)

object ProjectAndCodeCatalog {

    val projects: List<SimProjectItem> = listOf(
        SimProjectItem(
            id = "led_resistor",
            title = "LED Current-Limiting Circuit",
            category = "Basic Electronics",
            difficulty = Difficulty.BEGINNER,
            fidelityBadge = "Mathematical Ohm's Law Model",
            overview = "Safely power an indicator LED from a DC voltage rail by dropping excess supply voltage across a series resistor.",
            objectives = listOf("Apply Ohm's Law across a diode + resistor loop", "Observe how resistance governs brightness and thermal power"),
            components = listOf("5V DC Supply", "220 Ω 1/4W Resistor", "5mm Red LED (Vf = 2.0V)", "Breadboard & Jumper Wires"),
            estimatedCostUsd = 1.50,
            wiringSummary = "Vs(+) → R1 → LED Anode(+) → LED Cathode(−) → GND",
            params = listOf(
                SimParamSpec("vs", "Supply Voltage (Vs)", "V", 1.5f, 12.0f, 5.0f),
                SimParamSpec("r", "Series Resistor (R)", "Ω", 47f, 1000f, 220f),
                SimParamSpec("vf", "LED Forward Vf", "V", 1.8f, 3.4f, 2.0f)
            ),
            howItWorksSteps = listOf(
                HowItWorksStep(1, "Power Energizes Rail", "DC Supply (Vs)", WireSignalKind.POWER, "DC source creates potential difference between positive rail and ground reference.", "Conventional current flows from + to −; electrons drift − to +."),
                HowItWorksStep(2, "Current Limiting Drop", "Series Resistor R1", WireSignalKind.ANALOG, "Resistor absorbs (Vs − Vf) volts and restricts loop current to I = (Vs − Vf) / R.", "Vr = Vs − Vf dissipated as gentle warmth."),
                HowItWorksStep(3, "PN Junction Recombination", "LED Indicator", WireSignalKind.ANALOG, "When Vs > Vf, electrons cross the junction and emit photons proportional to forward current.", "Safe nominal current: 5–20 mA."),
                HowItWorksStep(4, "Ground Return Loop", "GND Reference", WireSignalKind.GROUND, "Current returns to the negative source terminal completing Kirchhoff's closed loop.", "Node potential = 0.00 V.")
            ),
            faultDemos = listOf(
                FaultDemo("no_resistor", "Remove Series Resistor", "Resistor R1", "FAULT: LED overcurrent surge (>150 mA) — immediate thermal burnout!", "Above Vf, a diode has very low internal resistance; bypassing R1 creates an uncontrolled current spike."),
                FaultDemo("no_gnd", "Disconnect Ground Wire", "GND Return", "OPEN CIRCUIT: 0.0 mA flows; LED stays dark.", "Without a closed return path to source negative, charge cannot circulate.")
            ),
            exampleCode = "// Pure analog circuit — or drive from Arduino Pin 13:\nvoid setup() { pinMode(13, OUTPUT); }\nvoid loop() { digitalWrite(13, HIGH); }",
            troubleshooting = listOf("LED stays dark → Check polarity (long leg = Anode, flat edge = Cathode).", "LED very dim → Resistor may be 22 kΩ instead of 220 Ω."),
            relatedLessonId = "ee_ohms_law",
            relatedCalcId = "led_resistor"
        ),
        SimProjectItem(
            id = "ldr_streetlight",
            title = "LDR Automatic Street Light",
            category = "Basic Electronics",
            difficulty = Difficulty.BEGINNER,
            fidelityBadge = "Mathematical Voltage-Divider + Switching Model",
            overview = "Automatically switches an LED lamp ON at dusk when ambient illumination falls below a calibrated threshold.",
            objectives = listOf("Analyze a sensor-driven voltage divider", "Understand transistor/comparator threshold switching"),
            components = listOf("5V Supply", "GL5528 LDR Photoresistor", "10 kΩ Fixed Resistor", "2N2222 NPN BJT", "LED + 220 Ω"),
            estimatedCostUsd = 3.20,
            wiringSummary = "5V → Fixed 10kΩ → Base Node → LDR → GND | Base → 2N2222 → LED",
            params = listOf(
                SimParamSpec("lux", "Ambient Light Level", "lux", 1f, 500f, 15f),
                SimParamSpec("rref", "Reference Resistor", "kΩ", 1f, 50f, 10f),
                SimParamSpec("thresh", "Switch Threshold", "V", 0.5f, 4.0f, 1.8f)
            ),
            howItWorksSteps = listOf(
                HowItWorksStep(1, "Photons Strike LDR", "LDR Photoresistor", WireSignalKind.ANALOG, "Darkness raises LDR resistance (>100 kΩ); sunlight lowers it (<2 kΩ).", "R_ldr varies inversely with ambient lux."),
                HowItWorksStep(2, "Divider Produces Signal", "10kΩ + LDR Divider", WireSignalKind.ANALOG, "Higher dark resistance pulls the divider midpoint voltage UP toward 5 V.", "V_div = 5V × R_ldr / (R_ref + R_ldr)."),
                HowItWorksStep(3, "Threshold Comparison", "NPN Transistor / MCU", WireSignalKind.DIGITAL, "Once V_div crosses threshold, the switch saturates into ON state.", "Digital state transitions LOW → HIGH at dusk."),
                HowItWorksStep(4, "Lamp Illuminates", "Streetlight LED", WireSignalKind.POWER, "Collector-emitter path conducts regulated current through the LED lamp.", "LED turns ON automatically in darkness.")
            ),
            faultDemos = listOf(
                FaultDemo("open_ldr", "Remove LDR Sensor", "LDR", "Lamp stays permanently ON even in bright daylight.", "Open lower divider leg pulls midpoint straight to 5 V via R_ref."),
                FaultDemo("no_gnd_ldr", "Disconnect GND", "Common Ground", "System dead — 0 mA in both sensing and lamp stages.", "No reference potential for voltage division or emitter current.")
            ),
            exampleCode = "int adc = analogRead(A0);\nbool isDark = (adc > 600);\ndigitalWrite(LED_PIN, isDark ? HIGH : LOW);",
            troubleshooting = listOf("Lamp flickers at twilight → Add hysteresis (Schmitt trigger or ±30 ADC deadband in code)."),
            relatedLessonId = "ee_kcl_kvl",
            relatedCalcId = "voltage_divider"
        ),
        SimProjectItem(
            id = "rc_charging",
            title = "RC Charging & Discharging Transient",
            category = "Analog Electronics",
            difficulty = Difficulty.INTERMEDIATE,
            fidelityBadge = "Mathematical Differential Equation Model",
            overview = "Explore exponential capacitor charging curves, time constant τ = RC, and low-pass filtering behavior.",
            objectives = listOf("Measure 63.2% rise at t = 1τ", "See how R and C trade off charging speed vs. peak inrush current"),
            components = listOf("5V Step Source", "10 kΩ Resistor", "100 µF Electrolytic Capacitor", "Virtual Oscilloscope"),
            estimatedCostUsd = 2.00,
            wiringSummary = "Step Vs → R → Node Vc (Oscilloscope CH1) → C(+) → GND",
            params = listOf(
                SimParamSpec("vs", "Step Voltage", "V", 1.0f, 12.0f, 5.0f),
                SimParamSpec("r", "Resistance (R)", "kΩ", 1f, 100f, 10f),
                SimParamSpec("c", "Capacitance (C)", "µF", 10f, 470f, 100f)
            ),
            howItWorksSteps = listOf(
                HowItWorksStep(1, "Step Input Applied", "5V Step Source", WireSignalKind.POWER, "Input jumps instantaneously from 0 V to Vs at t = 0.", "Initial Vc(0) = 0 V; peak inrush I(0) = Vs / R."),
                HowItWorksStep(2, "Exponential Accumulation", "Capacitor C", WireSignalKind.ANALOG, "Charge flows through R onto capacitor plates, raising Vc and tapering current.", "At t = τ = RC, Vc reaches 63.2% of Vs."),
                HowItWorksStep(3, "Steady-State Equilibrium", "RC Node", WireSignalKind.ANALOG, "By t = 5τ, Vc ≈ 99.3% Vs and charging current approaches zero.", "Energy stored: E = ½·C·Vs².")
            ),
            faultDemos = listOf(
                FaultDemo("short_cap", "Short Capacitor Terminals", "Capacitor C", "Vc remains clamped at 0 V while R heats up at Vs²/R.", "Zero impedance path bypasses charge storage.")
            ),
            exampleCode = "// Measure RC rise time using Arduino millis() & analogRead(A0)",
            troubleshooting = listOf("Capacitor never charges → Check electrolytic polarity and verify supply rail."),
            relatedLessonId = "ca_rc_transient",
            relatedCalcId = "rc_time"
        ),
        SimProjectItem(
            id = "opamp_noninv",
            title = "Non-Inverting Op-Amp Signal Amplifier",
            category = "Analog Electronics",
            difficulty = Difficulty.INTERMEDIATE,
            fidelityBadge = "Mathematical Feedback Model (with Rail Clipping)",
            overview = "Boost weak millivolt sensor signals cleanly without loading the sensor source impedance.",
            objectives = listOf("Adjust Rf/Rin ratio and observe linear gain", "Observe output saturation when gain × Vin exceeds supply rail"),
            components = listOf("LM358 / MCP6002 Op-Amp", "10 kΩ Rin", "47 kΩ Rf", "±12V or 0–5V Rail"),
            estimatedCostUsd = 3.00,
            wiringSummary = "Vin → Op-Amp(+) | Vout → Rf → Op-Amp(−) → Rin → GND",
            params = listOf(
                SimParamSpec("vin", "Input Signal (Vin)", "V", 0.1f, 3.0f, 0.5f),
                SimParamSpec("rin", "Rin", "kΩ", 1f, 50f, 10f),
                SimParamSpec("rf", "Feedback Rf", "kΩ", 1f, 100f, 40f)
            ),
            howItWorksSteps = listOf(
                HowItWorksStep(1, "Sensor Signal Enters (+)", "Non-Inverting Input", WireSignalKind.ANALOG, "High-impedance (+) terminal senses Vin without drawing current.", "Input current ≈ nanoamps."),
                HowItWorksStep(2, "Feedback Divider Balances (−)", "Rf & Rin Network", WireSignalKind.ANALOG, "Op-amp drives Vout until divided voltage at (−) matches Vin.", "Vout = Vin × (1 + Rf/Rin)."),
                HowItWorksStep(3, "Rail Saturation Check", "Output Stage", WireSignalKind.ANALOG, "Output clips gracefully if commanded Vout exceeds power rail (5V/12V).", "Keep Vout within linear rail headroom.")
            ),
            faultDemos = listOf(
                FaultDemo("open_rf", "Remove Feedback Resistor Rf", "Feedback Rf", "CLIPPED: Op-amp slams to supply rail as open-loop comparator!", "Without negative feedback, open-loop gain (~100,000×) saturates immediately.")
            ),
            exampleCode = "// Analog conditioning front-end prior to MCU ADC pin A0",
            troubleshooting = listOf("Output stuck near 3.8 V on 5 V rail → LM358 is not rail-to-rail; use MCP6002 for true 0–5 V swing."),
            relatedLessonId = "an_opamp",
            relatedCalcId = "opamp_gain"
        ),
        SimProjectItem(
            id = "half_adder",
            title = "Digital Binary Half Adder (XOR + AND)",
            category = "Digital Electronics",
            difficulty = Difficulty.BEGINNER,
            fidelityBadge = "Exact Boolean Logic Evaluator",
            overview = "Add two single binary bits (A, B) into a Sum bit and Carry bit using foundational combinational logic gates.",
            objectives = listOf("Verify all 4 input combinations against binary arithmetic", "Trace Sum = A ⊕ B and Carry = A · B"),
            components = listOf("74HC86 XOR Gate", "74HC08 AND Gate", "2× Logic Switches", "2× Output LEDs"),
            estimatedCostUsd = 2.50,
            wiringSummary = "A, B → XOR(Sum) & AND(Carry)",
            params = listOf(
                SimParamSpec("a", "Input Bit A (0/1)", "bit", 0f, 1f, 1f),
                SimParamSpec("b", "Input Bit B (0/1)", "bit", 0f, 1f, 1f)
            ),
            howItWorksSteps = listOf(
                HowItWorksStep(1, "Binary Inputs Applied", "Inputs A & B", WireSignalKind.DIGITAL, "Each switch sets a clean logic LOW (0 V) or HIGH (5 V).", "Inputs represent 1-bit binary operands."),
                HowItWorksStep(2, "XOR Computes Sum", "74HC86 XOR Gate", WireSignalKind.DIGITAL, "Outputs HIGH when exactly one input is 1 (0+1=1, 1+0=1; 1+1=0 with carry).", "Sum = A ⊕ B."),
                HowItWorksStep(3, "AND Computes Carry", "74HC08 AND Gate", WireSignalKind.DIGITAL, "Outputs HIGH only when both A and B are 1 (binary 10₂ = decimal 2).", "Carry = A · B.")
            ),
            faultDemos = listOf(
                FaultDemo("swap_and_or", "Replace AND with OR Gate", "Carry Gate", "WRONG ARITHMETIC: 1 + 0 outputs Carry=1 (reads as 3 instead of 1).", "Carry must only assert on overflow (both bits HIGH).")
            ),
            exampleCode = "bool sum = a ^ b;\nbool carry = a & b;",
            troubleshooting = listOf("Erratic outputs → Always tie unused CMOS gate inputs to GND or VCC."),
            relatedLessonId = "dig_gates_boolean",
            relatedCalcId = "number_system"
        ),
        SimProjectItem(
            id = "pwm_dc_motor",
            title = "Arduino / STM32 PWM DC Motor Control",
            category = "Arduino & Motor Control",
            difficulty = Difficulty.INTERMEDIATE,
            fidelityBadge = "Educational Behavioral + Mathematical Motor Model",
            overview = "Drive a 12 V DC motor smoothly via microcontroller PWM and an L298N H-bridge driver with live RPM and power readouts.",
            objectives = listOf("Link PWM duty cycle directly to average voltage and motor RPM", "Observe driver voltage drop and load current behavior"),
            components = listOf("Arduino Uno / STM32", "L298N H-Bridge", "12V Geared DC Motor", "12V 2A Power Supply"),
            estimatedCostUsd = 24.00,
            wiringSummary = "MCU PWM(D9) → L298N ENA | D8/D7 → IN1/IN2 | 12V → VMS | Common GND",
            params = listOf(
                SimParamSpec("duty", "PWM Duty Cycle", "%", 0f, 100f, 65f),
                SimParamSpec("vsup", "Motor Supply (Vms)", "V", 6f, 24f, 12f),
                SimParamSpec("load", "Mechanical Load", "%", 0f, 100f, 20f)
            ),
            howItWorksSteps = listOf(
                HowItWorksStep(1, "MCU Generates PWM", "Timer1 Pin D9", WireSignalKind.DIGITAL, "Hardware timer switches D9 at fixed frequency with variable ON-time duty cycle.", "Duty cycle 0–100% commands target effort."),
                HowItWorksStep(2, "H-Bridge Amplifies Power", "L298N Driver", WireSignalKind.POWER, "Low-current 5 V PWM switches high-current 12 V battery power across the motor.", "Typical BJT driver drop ≈ 2.0 V."),
                HowItWorksStep(3, "Motor Converts Power to RPM", "DC Geared Motor", WireSignalKind.ANALOG, "Armature inductance smooths PWM pulses into steady torque and shaft rotation.", "RPM rises linearly above ~15% friction deadband.")
            ),
            faultDemos = listOf(
                FaultDemo("no_common_gnd", "Disconnect MCU-to-Driver GND", "Common Ground", "UNPREDICTABLE: Driver ignores PWM or chatters erratically.", "Logic inputs have no shared 0 V reference relative to the H-bridge."),
                FaultDemo("disable_ena", "Disconnect ENA Pin", "L298N ENA", "MOTOR STOPPED: 0 RPM regardless of IN1/IN2.", "ENA gates the entire H-bridge output stage.")
            ),
            exampleCode = "analogWrite(9, map(dutyPercent, 0, 100, 0, 255));\ndigitalWrite(8, HIGH); digitalWrite(7, LOW);",
            troubleshooting = listOf("Motor hums without spinning below 20% duty → Static brush/gear friction; add startup kick or raise PWM."),
            relatedLessonId = "emb_pwm",
            relatedCalcId = "pwm_timer"
        ),
        SimProjectItem(
            id = "ultrasonic_distance",
            title = "HC-SR04 Ultrasonic Distance Meter",
            category = "Sensors & Actuators",
            difficulty = Difficulty.BEGINNER,
            fidelityBadge = "Mathematical Time-of-Flight Physics Model",
            overview = "Measure real-time obstacle distance using 40 kHz sound pulses and time-of-flight echo duration calculation.",
            objectives = listOf("Compute echo pulse width (µs) from target distance and speed of sound", "Trace the 8-step acoustic measurement sequence"),
            components = listOf("Arduino / ESP32", "HC-SR04 Ultrasonic Sensor", "1kΩ / 2kΩ Level Divider (if 3.3V)"),
            estimatedCostUsd = 6.50,
            wiringSummary = "VCC→5V, GND→GND, TRIG→D9, ECHO→D10",
            params = listOf(
                SimParamSpec("dist", "Object Distance", "cm", 3f, 350f, 45f),
                SimParamSpec("temp", "Air Temperature", "°C", 0f, 45f, 22f)
            ),
            howItWorksSteps = listOf(
                HowItWorksStep(1, "Send 10 µs Trigger", "MCU TRIG Pin", WireSignalKind.DIGITAL, "Microcontroller pulses TRIG HIGH for 10 microseconds to start a ping.", "TRIG = HIGH for 10 µs."),
                HowItWorksStep(2, "Emit 40 kHz Burst", "HC-SR04 Transmitter", WireSignalKind.ANALOG, "Piezoelectric transducer fires eight 40 kHz ultrasonic sound cycles.", "Speed of sound c ≈ 331.3 + 0.606·T m/s."),
                HowItWorksStep(3, "Acoustic Reflection", "Target Surface", WireSignalKind.ANALOG, "Sound wave strikes obstacle and echoes back toward receiver.", "Round-trip path = 2 × distance."),
                HowItWorksStep(4, "Measure ECHO Duration", "MCU Input Capture", WireSignalKind.DATA, "ECHO stays HIGH for exact round-trip travel time; distance = (t × c) / 2.", "Displayed in cm with sub-cm precision.")
            ),
            faultDemos = listOf(
                FaultDemo("disconnect_trig", "Disconnect TRIG Wire", "TRIG Pin", "NO ECHO: Sensor never fires; timeout returns 0 cm.", "HC-SR04 requires a 10 µs rising edge on TRIG to initiate measurement.")
            ),
            exampleCode = "digitalWrite(TRIG, HIGH); delayMicroseconds(10); digitalWrite(TRIG, LOW);\nfloat cm = pulseIn(ECHO, HIGH, 30000) * 0.0343f / 2.0f;",
            troubleshooting = listOf("Reads 0 cm consistently → Verify ECHO isn't swapped with TRIG and allow 60 ms between pings."),
            relatedLessonId = "emb_pwm",
            relatedCalcId = "voltage_divider"
        ),
        SimProjectItem(
            id = "esp32_telemetry",
            title = "ESP32 Wi-Fi Environmental & IMU Telemetry",
            category = "ESP32 & STM32",
            difficulty = Difficulty.INTERMEDIATE,
            fidelityBadge = "Educational Behavioral Telemetry Model",
            overview = "Sample temperature, humidity, and MPU6050 tilt on an ESP32 over I²C and stream structured JSON telemetry packets.",
            objectives = listOf("Verify 3.3 V I²C bus wiring and pull-up resistors", "Observe ADC / I²C sampling intervals and power budget"),
            components = listOf("ESP32 DevKit V1", "MPU6050 IMU (0x68)", "DHT22 Sensor", "4.7 kΩ I²C Pull-ups"),
            estimatedCostUsd = 14.00,
            wiringSummary = "ESP32 3V3/GND → Sensors | GPIO21→SDA, GPIO22→SCL, GPIO4→DHT22",
            params = listOf(
                SimParamSpec("temp", "Ambient Temp", "°C", 10f, 55f, 26f),
                SimParamSpec("tilt", "IMU Pitch Tilt", "deg", -45f, 45f, 12f),
                SimParamSpec("rate", "Sample Rate", "Hz", 1f, 50f, 10f)
            ),
            howItWorksSteps = listOf(
                HowItWorksStep(1, "I²C Master Addressing", "ESP32 GPIO21/22", WireSignalKind.DATA, "ESP32 asserts START and addresses MPU6050 at 7-bit address 0x68.", "I²C Fast Mode 400 kHz."),
                HowItWorksStep(2, "Sensor Register Read", "MPU6050 & DHT22", WireSignalKind.DATA, "16-bit signed accelerometer/gyro registers stream back over SDA.", "Converted to m/s² and degrees."),
                HowItWorksStep(3, "JSON Packet Telemetry", "Wi-Fi Radio Stack", WireSignalKind.DIGITAL, "ESP32 formats payload and transmits at configured Hz rate.", "Peak Wi-Fi TX pulse ~220 mA on 3.3 V rail.")
            ),
            faultDemos = listOf(
                FaultDemo("missing_pullup", "Remove I²C Pull-Up Resistors", "SDA/SCL Pull-Ups", "BUS HANG: I²C scan fails to find 0x68 (open-drain lines stay LOW).", "I²C lines can only pull LOW; external 4.7 kΩ resistors pull lines back HIGH.")
            ),
            exampleCode = "Wire.begin(21, 22);\n// Read MPU6050 registers 0x3B..0x48 and publish JSON over Wi-Fi",
            troubleshooting = listOf("Brownout detector triggered on Wi-Fi start → Use a quality USB cable or 470 µF bulk capacitor on 3V3."),
            relatedLessonId = "mcu_compare",
            relatedCalcId = "adc_voltage"
        ),
        SimProjectItem(
            id = "diff_drive_robot",
            title = "Line-Following & Obstacle-Avoiding Mobile Robot",
            category = "Robotics",
            difficulty = Difficulty.ADVANCED,
            fidelityBadge = "Mathematical Differential-Drive Kinematics Model",
            overview = "Autonomous 2-wheel differential-drive robot combining wheel encoder RPM feedback, IR/ultrasonic sensing, and steering velocity control.",
            objectives = listOf("Compute linear velocity v and turn rate ω from left/right wheel RPM", "Observe turning radius and obstacle avoidance steering"),
            components = listOf("STM32 / ESP32 Controller", "TB6612FNG Dual Driver", "2× Geared Motors + Encoders", "HC-SR04 + IR Array", "2S LiPo Battery"),
            estimatedCostUsd = 58.00,
            wiringSummary = "Dual PWM + 4× Encoder INT pins + HC-SR04 front + IR line sensors",
            params = listOf(
                SimParamSpec("leftRpm", "Left Wheel RPM", "RPM", -120f, 120f, 75f),
                SimParamSpec("rightRpm", "Right Wheel RPM", "RPM", -120f, 120f, 55f),
                SimParamSpec("wheelMm", "Wheel Diameter", "mm", 40f, 120f, 65f)
            ),
            howItWorksSteps = listOf(
                HowItWorksStep(1, "Perceive Environment", "IR & Ultrasonic", WireSignalKind.ANALOG, "Sensors detect line offset error and frontal obstacle distance.", "Feeds steering controller setpoint."),
                HowItWorksStep(2, "Compute Wheel Velocities", "Kinematic Mixer", WireSignalKind.DATA, "Controller commands asymmetric left/right RPM to curve smoothly.", "v = (vR+vL)/2, ω = (vR−vL)/L."),
                HowItWorksStep(3, "Closed-Loop Encoder Odometry", "Dual Encoders", WireSignalKind.DIGITAL, "Quadrature pulses verify true wheel RPM and update robot pose (x, y, θ).", "Corrects slip and battery voltage sag.")
            ),
            faultDemos = listOf(
                FaultDemo("swap_motor_pol", "Reverse Right Motor Wires", "Right Wheel Motor", "SPIN IN PLACE: Robot rotates uncontrollably instead of driving forward.", "Opposite wheel polarity sets v ≈ 0 and maximum angular velocity ω.")
            ),
            exampleCode = "float v = 0.5f * (vR + vL);\nfloat omega = (vR - vL) / WHEELBASE_M;",
            troubleshooting = listOf("Robot drifts left on straight commands → Run per-wheel PID using optical/Hall encoders."),
            relatedLessonId = "rob_kinematics",
            relatedCalcId = "encoder_rpm"
        )
    )

    val codeTemplates: List<CodeTemplateItem> = listOf(
        CodeTemplateItem(
            id = "tpl_arduino_pwm_motor",
            title = "PWM DC Motor Speed Control",
            platform = "Arduino C++",
            category = "Motor Control",
            description = "Potentiometer-controlled bidirectional DC motor driver using Arduino Uno & L298N.",
            code = """// RoboBench — Arduino Uno PWM DC Motor Control (L298N)
const int PIN_ENA = 9;   // Timer1 PWM
const int PIN_IN1 = 8;
const int PIN_IN2 = 7;
const int PIN_POT = A0;

void setup() {
  pinMode(PIN_ENA, OUTPUT);
  pinMode(PIN_IN1, OUTPUT);
  pinMode(PIN_IN2, OUTPUT);
  Serial.begin(115200);
}

void loop() {
  int raw = analogRead(PIN_POT);           // 0..1023
  int duty = map(raw, 0, 1023, 0, 255);    // 8-bit PWM
  digitalWrite(PIN_IN1, HIGH);
  digitalWrite(PIN_IN2, LOW);
  analogWrite(PIN_ENA, duty);
  Serial.print("Duty %: ");
  Serial.println((duty * 100) / 255);
  delay(50);
}"""
        ),
        CodeTemplateItem(
            id = "tpl_arduino_hcsr04",
            title = "HC-SR04 Ultrasonic Distance",
            platform = "Arduino C++",
            category = "Sensors",
            description = "Non-blocking timeout-safe ultrasonic time-of-flight rangefinder.",
            code = """// RoboBench — HC-SR04 Ultrasonic Sensor
const int PIN_TRIG = 9;
const int PIN_ECHO = 10;

float readDistanceCm() {
  digitalWrite(PIN_TRIG, LOW);
  delayMicroseconds(2);
  digitalWrite(PIN_TRIG, HIGH);
  delayMicroseconds(10);
  digitalWrite(PIN_TRIG, LOW);
  unsigned long durationUs = pulseIn(PIN_ECHO, HIGH, 30000UL);
  if (durationUs == 0) return -1.0f; // Out of range
  return (durationUs * 0.0343f) * 0.5f;
}

void setup() {
  pinMode(PIN_TRIG, OUTPUT);
  pinMode(PIN_ECHO, INPUT);
  Serial.begin(115200);
}

void loop() {
  float cm = readDistanceCm();
  Serial.println(cm > 0 ? String(cm, 1) + " cm" : "Timeout");
  delay(60); // Prevent ghost echoes
}"""
        ),
        CodeTemplateItem(
            id = "tpl_esp32_mpu6050",
            title = "MPU6050 I²C IMU + Complementary Filter",
            platform = "ESP-IDF / Arduino ESP32",
            category = "IMU & Fusion",
            description = "Reads 6-axis accelerometer/gyro on ESP32 GPIO21/22 and fuses pitch angle.",
            code = """// RoboBench — ESP32 MPU6050 Complementary Filter
#include <Wire.h>
#include <math.h>

const uint8_t MPU_ADDR = 0x68;
float pitchDeg = 0.0f;
unsigned long lastUs = 0;

void setup() {
  Serial.begin(115200);
  Wire.begin(21, 22);
  Wire.setClock(400000);
  Wire.beginTransmission(MPU_ADDR);
  Wire.write(0x6B); Wire.write(0x00); // Wake MPU6050
  Wire.endTransmission(true);
  lastUs = micros();
}

void loop() {
  Wire.beginTransmission(MPU_ADDR);
  Wire.write(0x3B);
  Wire.endTransmission(false);
  Wire.requestFrom(MPU_ADDR, (uint8_t)14, (uint8_t)true);
  int16_t ax = (Wire.read() << 8) | Wire.read();
  int16_t ay = (Wire.read() << 8) | Wire.read();
  int16_t az = (Wire.read() << 8) | Wire.read();
  Wire.read(); Wire.read(); // Skip Temp
  int16_t gx = (Wire.read() << 8) | Wire.read();
  int16_t gy = (Wire.read() << 8) | Wire.read();
  Wire.read(); Wire.read();

  float dt = (micros() - lastUs) * 1e-6f;
  lastUs = micros();
  float accelPitch = atan2f((float)ax, sqrtf((float)ay*ay + (float)az*az)) * 57.2958f;
  float gyroRate = gy / 131.0f; // ±250 deg/s scale
  pitchDeg = 0.96f * (pitchDeg + gyroRate * dt) + 0.04f * accelPitch;
  Serial.printf("Pitch: %.2f deg\n", pitchDeg);
  delay(10);
}"""
        ),
        CodeTemplateItem(
            id = "tpl_stm32_hal_pwm",
            title = "STM32 HAL Hardware Timer PWM + Encoder",
            platform = "STM32 HAL (C)",
            category = "Embedded Timers",
            description = "Configures TIM1 PWM output and TIM2 hardware quadrature encoder interface.",
            code = """/* RoboBench — STM32F103 HAL PWM & Quadrature Encoder */
#include "main.h"

extern TIM_HandleTypeDef htim1; // 20 kHz PWM on PA8 (ARR = 3599 @ 72 MHz)
extern TIM_HandleTypeDef htim2; // Encoder Mode on PA0/PA1

void Motor_Init(void) {
  HAL_TIM_PWM_Start(&htim1, TIM_CHANNEL_1);
  HAL_TIM_Encoder_Start(&htim2, TIM_CHANNEL_ALL);
}

void Motor_SetDutyPercent(float dutyPercent) {
  if (dutyPercent < 0.0f) dutyPercent = 0.0f;
  if (dutyPercent > 100.0f) dutyPercent = 100.0f;
  uint32_t arr = __HAL_TIM_GET_AUTORELOAD(&htim1);
  uint32_t ccr = (uint32_t)((dutyPercent / 100.0f) * (float)arr);
  __HAL_TIM_SET_COMPARE(&htim1, TIM_CHANNEL_1, ccr);
}

int16_t Encoder_ReadDelta(void) {
  int16_t count = (int16_t)__HAL_TIM_GET_COUNTER(&htim2);
  __HAL_TIM_SET_COUNTER(&htim2, 0);
  return count;
}"""
        ),
        CodeTemplateItem(
            id = "tpl_pid_controller",
            title = "Discrete PID Controller (Anti-Windup)",
            platform = "C++ / Embedded",
            category = "Control Systems",
            description = "Reusable discrete-time PID class with integral clamping and output saturation.",
            code = """// RoboBench — Reusable Discrete PID Controller
struct PidController {
  float kp, ki, kd;
  float integral = 0.0f;
  float prevError = 0.0f;
  float outMin = -100.0f, outMax = 100.0f;

  float update(float setpoint, float measured, float dtSec) {
    float err = setpoint - measured;
    integral += err * dtSec;
    // Clamp integral to prevent actuator windup
    if (integral > 50.0f) integral = 50.0f;
    if (integral < -50.0f) integral = -50.0f;
    float deriv = (err - prevError) / dtSec;
    prevError = err;
    float u = kp * err + ki * integral + kd * deriv;
    if (u > outMax) u = outMax;
    if (u < outMin) u = outMin;
    return u;
  }
};"""
        ),
        CodeTemplateItem(
            id = "tpl_micropython_servo",
            title = "Raspberry Pi Pico Servo & SPI",
            platform = "MicroPython",
            category = "Actuators",
            description = "50 Hz hardware PWM servo positioning on RP2040 GP15.",
            code = """# RoboBench — Raspberry Pi Pico MicroPython Servo Control
from machine import Pin, PWM
import time

servo = PWM(Pin(15))
servo.freq(50)  # 20 ms period

def set_angle(deg: float):
    deg = max(0.0, min(180.0, deg))
    # Map 0..180 deg -> 1.0..2.0 ms pulse (16-bit duty_u16)
    pulse_ms = 1.0 + (deg / 180.0)
    duty_u16 = int((pulse_ms / 20.0) * 65535)
    servo.duty_u16(duty_u16)

while True:
    for angle in (0, 45, 90, 135, 180, 90):
        set_angle(angle)
        time.sleep(0.7)"""
        ),
        CodeTemplateItem(
            id = "tpl_ros2_diffdrive",
            title = "ROS 2 Differential-Drive Controller Node",
            platform = "Python / ROS 2",
            category = "Robotics",
            description = "Subscribes to /cmd_vel Twist messages and computes left/right wheel angular velocity.",
            code = """# RoboBench — ROS 2 Differential-Drive Kinematics Node
import rclpy
from rclpy.node import Node
from geometry_msgs.msg import Twist

class DiffDriveNode(Node):
    def __init__(self):
        super().__init__('diff_drive_controller')
        self.wheel_radius = 0.0325  # meters
        self.wheel_base = 0.18      # meters
        self.sub = self.create_subscription(Twist, '/cmd_vel', self.on_cmd, 10)

    def on_cmd(self, msg: Twist):
        v = msg.linear.x
        w = msg.angular.z
        v_left = v - (w * self.wheel_base * 0.5)
        v_right = v + (w * self.wheel_base * 0.5)
        rpm_l = (v_left / self.wheel_radius) * 9.5493
        rpm_r = (v_right / self.wheel_radius) * 9.5493
        self.get_logger().info(f'Wheel Targets -> L: {rpm_l:.1f} RPM | R: {rpm_r:.1f} RPM')

def main():
    rclpy.init()
    rclpy.spin(DiffDriveNode())
    rclpy.shutdown()"""
        )
    )

    fun findProject(id: String): SimProjectItem = projects.firstOrNull { it.id == id } ?: projects.first()
}
