package com.example.robobench.data.catalog

import com.example.robobench.domain.engine.ComponentElectricalSpec

data class BoardPin(
    val number: String,
    val name: String,
    val side: String, // "LEFT" or "RIGHT"
    val voltageLimit: String,
    val capabilities: Set<String>, // GPIO, ADC, PWM, UART, SPI, I2C, INT, POWER, GND
    val notes: String
)

data class McuBoardSpec(
    val id: String,
    val name: String,
    val chip: String,
    val clockMhz: String,
    val logicVoltage: String,
    val flashRam: String,
    val summary: String,
    val pins: List<BoardPin>
)

enum class ModuleAnimationKind {
    RESISTOR, CAPACITOR, DIODE, MOSFET, OP_AMP, TIMER_555,
    HC_SR04, MPU6050, LDR, ENCODER, DC_MOTOR, SERVO, STEPPER, RELAY
}

data class EngineeringModuleItem(
    val id: String,
    val name: String,
    val category: String,
    val shortTag: String,
    val introduction: String,
    val workingPrinciple: String,
    val operatingSpecs: List<Pair<String, String>>,
    val pinout: List<Pair<String, String>>,
    val applications: List<String>,
    val commonMistakes: List<String>,
    val exampleWiring: String,
    val exampleCode: String,
    val datasheetRef: String,
    val animationKind: ModuleAnimationKind,
    val relatedLessonId: String,
    val relatedCalcId: String,
    val electricalSpec: ComponentElectricalSpec
)

object ComponentAndBoardCatalog {

    val boards: List<McuBoardSpec> = listOf(
        McuBoardSpec(
            id = "arduino_uno",
            name = "Arduino Uno R3",
            chip = "ATmega328P (8-bit AVR)",
            clockMhz = "16 MHz",
            logicVoltage = "5.0 V",
            flashRam = "32 KB Flash / 2 KB SRAM",
            summary = "Classic 5 V prototyping board with 14 digital I/O (6 PWM) and 6 10-bit analog inputs. Max 20 mA recommended per GPIO.",
            pins = listOf(
                BoardPin("5V", "5V Rail", "LEFT", "5.0 V out", setOf("POWER"), "Regulated 5 V supply (~450 mA USB limit)."),
                BoardPin("3V3", "3.3V Rail", "LEFT", "3.3 V out", setOf("POWER"), "Low-current 3.3 V regulator (max 50 mA)."),
                BoardPin("GND", "GND", "LEFT", "0 V", setOf("GND"), "Common ground reference."),
                BoardPin("A0", "PC0 / ADC0", "LEFT", "0–5 V", setOf("GPIO", "ADC"), "10-bit ADC channel 0 (0..1023)."),
                BoardPin("A4", "SDA / ADC4", "LEFT", "0–5 V", setOf("GPIO", "ADC", "I2C"), "Hardware I²C Data line."),
                BoardPin("A5", "SCL / ADC5", "LEFT", "0–5 V", setOf("GPIO", "ADC", "I2C"), "Hardware I²C Clock line."),
                BoardPin("D0", "RX0", "RIGHT", "0–5 V", setOf("GPIO", "UART"), "Hardware UART Receive (shared with USB serial)."),
                BoardPin("D1", "TX0", "RIGHT", "0–5 V", setOf("GPIO", "UART"), "Hardware UART Transmit (avoid heavy loads during upload)."),
                BoardPin("D2", "INT0", "RIGHT", "0–5 V", setOf("GPIO", "INT"), "External hardware interrupt 0 (ideal for encoders)."),
                BoardPin("D3", "INT1 / PWM", "RIGHT", "0–5 V", setOf("GPIO", "INT", "PWM"), "External interrupt 1 + 490 Hz PWM."),
                BoardPin("D9", "OC1A / PWM", "RIGHT", "0–5 V", setOf("GPIO", "PWM"), "16-bit Timer1 PWM (Servo / DC Motor control)."),
                BoardPin("D10", "SS / PWM", "RIGHT", "0–5 V", setOf("GPIO", "PWM", "SPI"), "SPI Chip Select + Timer1 PWM."),
                BoardPin("D11", "MOSI / PWM", "RIGHT", "0–5 V", setOf("GPIO", "PWM", "SPI"), "SPI Master Out Slave In."),
                BoardPin("D13", "SCK / LED", "RIGHT", "0–5 V", setOf("GPIO", "SPI"), "SPI Clock + onboard indicator LED.")
            )
        ),
        McuBoardSpec(
            id = "esp32_devkit",
            name = "ESP32 DevKit V1",
            chip = "ESP32-WROOM-32 (Dual Xtensa LX6)",
            clockMhz = "240 MHz",
            logicVoltage = "3.3 V (NOT 5V tolerant)",
            flashRam = "4 MB Flash / 520 KB SRAM",
            summary = "High-performance 3.3 V Wi-Fi/BLE MCU with 12-bit ADC, LEDC hardware PWM on nearly all output pins, and flexible UART/I²C/SPI matrix.",
            pins = listOf(
                BoardPin("3V3", "3.3V Rail", "LEFT", "3.3 V out", setOf("POWER"), "Onboard AMS1117 3.3 V rail."),
                BoardPin("GND", "GND", "LEFT", "0 V", setOf("GND"), "Common ground reference."),
                BoardPin("VP", "GPIO36 / ADC1_0", "LEFT", "0–3.3 V", setOf("ADC", "INT"), "Input-only pin (no internal pull-up/pull-down)."),
                BoardPin("D34", "GPIO34 / ADC1_6", "LEFT", "0–3.3 V", setOf("ADC", "INT"), "Input-only ADC1 channel (works alongside Wi-Fi)."),
                BoardPin("D32", "GPIO32 / ADC1_4", "LEFT", "0–3.3 V", setOf("GPIO", "ADC", "PWM", "INT"), "Safe general GPIO + ADC1 + Touch."),
                BoardPin("D25", "GPIO25 / DAC1", "LEFT", "0–3.3 V", setOf("GPIO", "PWM", "INT"), "True 8-bit Analog DAC channel 1."),
                BoardPin("D21", "GPIO21 / SDA", "RIGHT", "0–3.3 V", setOf("GPIO", "I2C", "PWM", "INT"), "Default I²C SDA pin."),
                BoardPin("D22", "GPIO22 / SCL", "RIGHT", "0–3.3 V", setOf("GPIO", "I2C", "PWM", "INT"), "Default I²C SCL pin."),
                BoardPin("D18", "GPIO18 / SCK", "RIGHT", "0–3.3 V", setOf("GPIO", "SPI", "PWM", "INT"), "VSPI Clock + safe LEDC PWM output."),
                BoardPin("D19", "GPIO19 / MISO", "RIGHT", "0–3.3 V", setOf("GPIO", "SPI", "PWM", "INT"), "VSPI MISO."),
                BoardPin("D23", "GPIO23 / MOSI", "RIGHT", "0–3.3 V", setOf("GPIO", "SPI", "PWM", "INT"), "VSPI MOSI."),
                BoardPin("TX2", "GPIO17 / UART2", "RIGHT", "0–3.3 V", setOf("GPIO", "UART", "PWM"), "Dedicated UART2 TX (doesn't conflict with USB).")
            )
        ),
        McuBoardSpec(
            id = "stm32_bluepill",
            name = "STM32F103C8T6 Blue Pill",
            chip = "ARM Cortex-M3",
            clockMhz = "72 MHz",
            logicVoltage = "3.3 V (Selected FT pins 5V tolerant)",
            flashRam = "64 KB Flash / 20 KB SRAM",
            summary = "Deterministic ARM Cortex-M3 board with advanced 16-bit motor-control timers, 12-bit ADC, hardware CAN, SPI, I²C, and quadrature encoder timer modes.",
            pins = listOf(
                BoardPin("3V3", "3.3V", "LEFT", "3.3 V", setOf("POWER"), "Main MCU VDD rail."),
                BoardPin("GND", "GND", "LEFT", "0 V", setOf("GND"), "Common ground."),
                BoardPin("PA0", "TIM2_CH1 / ADC0", "LEFT", "0–3.3 V", setOf("GPIO", "ADC", "PWM", "INT"), "12-bit ADC0 + Hardware Encoder Timer2 CH1."),
                BoardPin("PA1", "TIM2_CH2 / ADC1", "LEFT", "0–3.3 V", setOf("GPIO", "ADC", "PWM", "INT"), "12-bit ADC1 + Hardware Encoder Timer2 CH2."),
                BoardPin("PA5", "SPI1_SCK / ADC5", "LEFT", "0–3.3 V", setOf("GPIO", "ADC", "SPI"), "High-speed SPI1 Clock."),
                BoardPin("PA7", "SPI1_MOSI / PWM", "LEFT", "0–3.3 V", setOf("GPIO", "ADC", "SPI", "PWM"), "SPI1 MOSI / TIM3_CH2."),
                BoardPin("PA9", "USART1_TX", "RIGHT", "5V Tolerant", setOf("GPIO", "UART", "PWM"), "Primary UART1 TX + TIM1_CH2."),
                BoardPin("PA10", "USART1_RX", "RIGHT", "5V Tolerant", setOf("GPIO", "UART", "PWM"), "Primary UART1 RX + TIM1_CH3."),
                BoardPin("PB6", "I2C1_SCL / PWM", "RIGHT", "5V Tolerant", setOf("GPIO", "I2C", "PWM", "INT"), "I²C1 SCL + TIM4_CH1."),
                BoardPin("PB7", "I2C1_SDA / PWM", "RIGHT", "5V Tolerant", setOf("GPIO", "I2C", "PWM", "INT"), "I²C1 SDA + TIM4_CH2."),
                BoardPin("PB8", "CAN_RX / PWM", "RIGHT", "5V Tolerant", setOf("GPIO", "PWM", "INT"), "Remapped CAN RX + TIM4_CH3."),
                BoardPin("PC13", "LED_BUILTIN", "RIGHT", "0–3.3 V", setOf("GPIO"), "Active-low onboard LED (max 3 mA RTC domain).")
            )
        ),
        McuBoardSpec(
            id = "rpi_pico",
            name = "Raspberry Pi Pico",
            chip = "RP2040 (Dual ARM Cortex-M0+)",
            clockMhz = "133 MHz",
            logicVoltage = "3.3 V",
            flashRam = "2 MB Flash / 264 KB SRAM",
            summary = "Dual-core 3.3 V board with 8 Programmable I/O (PIO) state machines, 16 PWM channels across every GPIO, and MicroPython / C SDK support.",
            pins = listOf(
                BoardPin("3V3", "3V3(OUT)", "LEFT", "3.3 V", setOf("POWER"), "Buck-boost 3.3 V regulated output (~300 mA)."),
                BoardPin("GND", "GND", "LEFT", "0 V", setOf("GND"), "Common ground."),
                BoardPin("GP0", "UART0_TX / I2C0", "LEFT", "0–3.3 V", setOf("GPIO", "UART", "I2C", "PWM", "INT"), "Flexible peripheral pin + PWM0A."),
                BoardPin("GP1", "UART0_RX / I2C0", "LEFT", "0–3.3 V", setOf("GPIO", "UART", "I2C", "PWM", "INT"), "UART0 RX + PWM0B."),
                BoardPin("GP4", "I2C0_SDA / PWM", "LEFT", "0–3.3 V", setOf("GPIO", "I2C", "PWM", "INT"), "Default I²C0 Data."),
                BoardPin("GP5", "I2C0_SCL / PWM", "LEFT", "0–3.3 V", setOf("GPIO", "I2C", "PWM", "INT"), "Default I²C0 Clock."),
                BoardPin("GP16", "SPI0_RX / PWM", "RIGHT", "0–3.3 V", setOf("GPIO", "SPI", "PWM", "INT"), "SPI0 MISO."),
                BoardPin("GP18", "SPI0_SCK / PWM", "RIGHT", "0–3.3 V", setOf("GPIO", "SPI", "PWM", "INT"), "SPI0 Clock."),
                BoardPin("GP19", "SPI0_TX / PWM", "RIGHT", "0–3.3 V", setOf("GPIO", "SPI", "PWM", "INT"), "SPI0 MOSI."),
                BoardPin("GP26", "ADC0 / I2C1", "RIGHT", "0–3.3 V", setOf("GPIO", "ADC", "I2C", "PWM"), "12-bit ADC channel 0."),
                BoardPin("GP27", "ADC1 / I2C1", "RIGHT", "0–3.3 V", setOf("GPIO", "ADC", "I2C", "PWM"), "12-bit ADC channel 1."),
                BoardPin("GP28", "ADC2", "RIGHT", "0–3.3 V", setOf("GPIO", "ADC", "PWM"), "12-bit ADC channel 2.")
            )
        ),
        McuBoardSpec(
            id = "arduino_mega",
            name = "Arduino Mega 2560",
            chip = "ATmega2560 (8-bit AVR)",
            clockMhz = "16 MHz",
            logicVoltage = "5.0 V",
            flashRam = "256 KB Flash / 8 KB SRAM",
            summary = "High-I/O 5 V board with 54 digital pins (15 PWM), 16 analog inputs, and 4 hardware UART ports for multi-sensor robotics.",
            pins = listOf(
                BoardPin("5V", "5V Rail", "LEFT", "5.0 V", setOf("POWER"), "Regulated 5 V rail."),
                BoardPin("GND", "GND", "LEFT", "0 V", setOf("GND"), "Common ground."),
                BoardPin("A0", "ADC0", "LEFT", "0–5 V", setOf("GPIO", "ADC"), "10-bit ADC input 0 (up to A15)."),
                BoardPin("D2", "INT4 / PWM", "LEFT", "0–5 V", setOf("GPIO", "INT", "PWM"), "External Interrupt + PWM."),
                BoardPin("D18", "TX1 / INT3", "RIGHT", "0–5 V", setOf("GPIO", "UART", "INT"), "Hardware Serial1 TX + External Interrupt."),
                BoardPin("D19", "RX1 / INT2", "RIGHT", "0–5 V", setOf("GPIO", "UART", "INT"), "Hardware Serial1 RX + External Interrupt."),
                BoardPin("D20", "SDA / INT1", "RIGHT", "0–5 V", setOf("GPIO", "I2C", "INT"), "Hardware I²C Data (has onboard 10 kΩ pull-up)."),
                BoardPin("D21", "SCL / INT0", "RIGHT", "0–5 V", setOf("GPIO", "I2C", "INT"), "Hardware I²C Clock (has onboard 10 kΩ pull-up)."),
                BoardPin("D50", "MISO", "RIGHT", "0–5 V", setOf("GPIO", "SPI"), "Hardware SPI MISO."),
                BoardPin("D51", "MOSI", "RIGHT", "0–5 V", setOf("GPIO", "SPI"), "Hardware SPI MOSI."),
                BoardPin("D52", "SCK", "RIGHT", "0–5 V", setOf("GPIO", "SPI"), "Hardware SPI Clock.")
            )
        )
    )

    val modules: List<EngineeringModuleItem> = listOf(
        EngineeringModuleItem(
            id = "resistor",
            name = "Carbon / Metal Film Resistor",
            category = "Passive Components",
            shortTag = "Current Limiting & Voltage Division",
            introduction = "Two-terminal passive component that introduces precise electrical resistance to limit current, divide voltages, and pull logic pins to defined states.",
            workingPrinciple = "Collisions between drifting charge carriers and the resistive film lattice dissipate electrical energy as heat proportional to I²R.",
            operatingSpecs = listOf("Resistance Range" to "1 Ω – 10 MΩ", "Common Power Rating" to "0.25 W / 0.5 W / 1 W", "Tolerance" to "±1% (Metal) / ±5% (Carbon)"),
            pinout = listOf("Pin 1" to "Non-polarized terminal A", "Pin 2" to "Non-polarized terminal B"),
            applications = listOf("LED current limiting", "Resistive voltage dividers", "I²C / GPIO pull-up & pull-down networks", "Op-amp feedback gain setting"),
            commonMistakes = listOf("Exceeding 1/4 W power rating on low-value resistors", "Misreading multiplier color band (e.g., 1 kΩ vs 10 kΩ)"),
            exampleWiring = "5V -> [220 Ω Resistor] -> LED Anode -> LED Cathode -> GND",
            exampleCode = "// Passive element: calculate R = (Vs - Vf) / I",
            datasheetRef = "EIA-RS-279 Standard Color Code & IEC 60063 E-Series",
            animationKind = ModuleAnimationKind.RESISTOR,
            relatedLessonId = "ee_ohms_law",
            relatedCalcId = "resistor_color",
            electricalSpec = ComponentElectricalSpec("resistor", "Resistor (1/4W)", "Passive Components", 0.0, 200.0, null, 0.0)
        ),
        EngineeringModuleItem(
            id = "capacitor",
            name = "Electrolytic & Ceramic Capacitor",
            category = "Passive Components",
            shortTag = "Energy Storage & Decoupling",
            introduction = "Stores energy in an electric field between two conductive plates separated by a dielectric, opposing sudden voltage fluctuations.",
            workingPrinciple = "Charging current decays exponentially as plate voltage rises toward supply voltage with time constant τ = R·C; blocks steady DC while passing AC.",
            operatingSpecs = listOf("Capacitance" to "10 pF – 10,000 µF", "Voltage Rating" to "6.3 V – 50 V+ (derate 2×)", "Polarity" to "Electrolytic polarized; Ceramic non-polarized"),
            pinout = listOf("Anode (+)" to "Longer lead (positive rail)", "Cathode (−)" to "Shorter lead / stripe mark (GND)"),
            applications = listOf("100 nF MCU power rail decoupling", "Bulk motor supply buffering", "RC low-pass filtering & switch debouncing", "555 timer oscillation"),
            commonMistakes = listOf("Reversing polarity on electrolytic caps (venting hazard)", "Operating near rated voltage without 50% derating margin"),
            exampleWiring = "VCC -> [10 kΩ] -> Node -> [100 µF Cap +] -> GND",
            exampleCode = "// Hardware RC debounce: τ = R * C = 10ms",
            datasheetRef = "IEC 60384 Fixed Capacitors Reference",
            animationKind = ModuleAnimationKind.CAPACITOR,
            relatedLessonId = "ca_rc_transient",
            relatedCalcId = "rc_time",
            electricalSpec = ComponentElectricalSpec("capacitor", "Capacitor (100µF 25V)", "Passive Components", 0.0, 25.0, null, 0.0)
        ),
        EngineeringModuleItem(
            id = "mosfet",
            name = "IRLZ44N Logic-Level N-MOSFET",
            category = "Transistors & Power",
            shortTag = "High-Current Low-Side Switch",
            introduction = "Voltage-controlled power field-effect transistor capable of switching tens of amps directly from 3.3 V or 5 V logic gates with milliohm ON resistance.",
            workingPrinciple = "Applying positive Gate-to-Source voltage Vgs above threshold (~1.5 V) induces an N-type conducting channel between Drain and Source without steady gate current.",
            operatingSpecs = listOf("Vds Max" to "55 V", "Id Continuous" to "47 A (with heatsink)", "Rds(on)" to "22 mΩ @ Vgs = 5 V", "Vgs(th)" to "1.0 – 2.0 V"),
            pinout = listOf("Pin 1 (G)" to "Gate (connect via 100–220 Ω + 10 kΩ pull-down)", "Pin 2 (D)" to "Drain (connect to Load −)", "Pin 3 (S)" to "Source (connect to Common GND)"),
            applications = listOf("PWM DC motor speed switching", "High-power LED strips", "Solenoid & heater control", "Reverse-polarity protection"),
            commonMistakes = listOf("Using standard 10 V Vgs MOSFETs (like IRF540) on 3.3 V MCUs causing partial turn-on and overheating", "Leaving the Gate floating without a 10 kΩ pull-down"),
            exampleWiring = "MCU PWM -> 220 Ω -> Gate (10 kΩ to GND) | 12V -> Motor -> Drain | Source -> GND",
            exampleCode = "analogWrite(MOSFET_GATE_PIN, 180); // 70% PWM low-side switching",
            datasheetRef = "Infineon IRLZ44NPbF Official Datasheet",
            animationKind = ModuleAnimationKind.MOSFET,
            relatedLessonId = "an_diodes_mosfet",
            relatedCalcId = "ohms_law",
            electricalSpec = ComponentElectricalSpec("mosfet", "IRLZ44N Logic MOSFET", "Motor Drivers", 3.3, 55.0, 3.3, 1.0, 10000.0, setOf("PWM", "GPIO"), true)
        ),
        EngineeringModuleItem(
            id = "hc_sr04",
            name = "HC-SR04 Ultrasonic Distance Sensor",
            category = "Sensors",
            shortTag = "40 kHz Time-of-Flight Ranging",
            introduction = "Non-contact acoustic rangefinder measuring obstacle distances from 2 cm to 400 cm using 40 kHz ultrasonic sound bursts.",
            workingPrinciple = "A 10 µs HIGH pulse on TRIG emits eight 40 kHz ultrasonic cycles. ECHO stays HIGH for the round-trip travel duration; distance = (duration_µs × 0.0343) / 2 cm.",
            operatingSpecs = listOf("Operating Voltage" to "5.0 V DC", "Current Draw" to "15 mA active", "Range" to "2 cm – 400 cm (±3 mm)", "Beam Angle" to "~15°"),
            pinout = listOf("VCC" to "5.0 V power supply", "TRIG" to "10 µs digital trigger input", "ECHO" to "5 V pulse-width output (use divider for 3.3 V MCUs!)", "GND" to "Ground"),
            applications = listOf("Obstacle-avoiding robots", "Liquid level sensing", "Parking & proximity alarms"),
            commonMistakes = listOf("Connecting 5 V ECHO pin directly to ESP32/STM32 3.3 V GPIO without a 1 kΩ/2 kΩ divider", "Triggering faster than every 60 ms causing ghost echoes"),
            exampleWiring = "VCC->5V, GND->GND, TRIG->D9, ECHO->D10 (via 1k/2k divider for 3.3V boards)",
            exampleCode = "digitalWrite(TRIG, HIGH); delayMicroseconds(10); digitalWrite(TRIG, LOW);\nlong us = pulseIn(ECHO, HIGH, 30000);\nfloat cm = (us * 0.0343f) / 2.0f;",
            datasheetRef = "ElecFreaks / SparkFun HC-SR04 Ultrasonic Timing Spec",
            animationKind = ModuleAnimationKind.HC_SR04,
            relatedLessonId = "emb_pwm",
            relatedCalcId = "voltage_divider",
            electricalSpec = ComponentElectricalSpec("hc_sr04", "HC-SR04 Ultrasonic", "Sensors", 4.5, 5.5, 5.0, 15.0, 0.0, setOf("GPIO"))
        ),
        EngineeringModuleItem(
            id = "mpu6050",
            name = "MPU6050 6-Axis IMU (Accel + Gyro)",
            category = "Sensors",
            shortTag = "I²C Orientation & Angular Rate",
            introduction = "MEMS 6-DOF Inertial Measurement Unit integrating a 3-axis accelerometer and 3-axis gyroscope with an onboard Digital Motion Processor.",
            workingPrinciple = "Micro-machined capacitive proof masses sense linear acceleration (including gravity for pitch/roll) and Coriolis forces for angular velocity; complementary or Kalman filtering fuses both to eliminate drift and vibration noise.",
            operatingSpecs = listOf("Supply Voltage" to "3.3 V – 5 V (GY-521 LDO)", "Logic Level" to "3.3 V I²C", "I²C Address" to "0x68 (AD0=GND) / 0x69 (AD0=VCC)", "Current" to "3.9 mA"),
            pinout = listOf("VCC" to "3.3 V or 5 V (module LDO)", "GND" to "Ground", "SCL" to "I²C Clock", "SDA" to "I²C Data", "AD0" to "Address LSB select", "INT" to "Data Ready Interrupt"),
            applications = listOf("Self-balancing inverted pendulum robots", "Drone flight stabilization", "Gesture & tilt telemetry"),
            commonMistakes = listOf("Forgetting to wake the sensor from sleep mode (PWR_MGMT_1 register 0x6B = 0)", "Skipping stationary gyroscope bias calibration at boot"),
            exampleWiring = "VCC->3V3, GND->GND, SDA->I2C SDA, SCL->I2C SCL",
            exampleCode = "Wire.beginTransmission(0x68);\nWire.write(0x6B); Wire.write(0); // Wake MPU6050\nWire.endTransmission(true);",
            datasheetRef = "TDK InvenSense MPU-6000 / MPU-6050 Product Specification v3.4",
            animationKind = ModuleAnimationKind.MPU6050,
            relatedLessonId = "ctrl_pid",
            relatedCalcId = "adc_voltage",
            electricalSpec = ComponentElectricalSpec("mpu6050", "MPU6050 6-Axis IMU", "Sensors", 3.3, 5.0, 3.3, 4.0, 0.0, setOf("I2C"))
        ),
        EngineeringModuleItem(
            id = "ldr",
            name = "LDR Photoresistor (GL5528)",
            category = "Sensors",
            shortTag = "Ambient Light Resistance Sensor",
            introduction = "Cadmium-sulfide light-dependent resistor whose resistance drops dramatically from >1 MΩ in darkness to ~1 kΩ under bright light.",
            workingPrinciple = "Incident photons excite electrons across the semiconductor band gap, increasing carrier density and lowering bulk resistance. Placed in a voltage divider, it feeds an analog voltage to an ADC or comparator.",
            operatingSpecs = listOf("Dark Resistance" to "≥ 1 MΩ", "Light Resistance (10 lux)" to "10 – 20 kΩ", "Peak Sensitivity" to "540 nm (green)", "Max Power" to "100 mW"),
            pinout = listOf("Pin 1" to "Non-polarized lead A", "Pin 2" to "Non-polarized lead B"),
            applications = listOf("Automatic dusk-to-dawn street lights", "Light-seeking robots", "Display auto-brightness"),
            commonMistakes = listOf("Reading LDR directly without a fixed series pull-down/pull-up resistor", "Using an LDR for high-speed optical communication (slow ~30 ms response)"),
            exampleWiring = "5V -> [LDR] -> Node (to A0) -> [10 kΩ Fixed Resistor] -> GND",
            exampleCode = "int lightAdc = analogRead(A0);\ndigitalWrite(LED_PIN, lightAdc < 350 ? HIGH : LOW);",
            datasheetRef = "GL55 Series CdS Photoresistor Specification",
            animationKind = ModuleAnimationKind.LDR,
            relatedLessonId = "ee_kcl_kvl",
            relatedCalcId = "voltage_divider",
            electricalSpec = ComponentElectricalSpec("ldr", "LDR Photoresistor", "Sensors", 0.0, 50.0, null, 2.0, 0.0, setOf("ADC"))
        ),
        EngineeringModuleItem(
            id = "dc_motor",
            name = "12V Geared DC Motor + Encoder",
            category = "Motors",
            shortTag = "PWM Speed & Quadrature Feedback",
            introduction = "Brushed permanent-magnet DC motor paired with a reduction gearbox and Hall-effect quadrature encoder for closed-loop mobile robotics.",
            workingPrinciple = "Armature current creates magnetic torque proportional to current (τ = Kt·I). Reversing polarity via an H-bridge reverses rotation; PWM duty cycle controls average speed while encoder channels A/B (90° apart) measure RPM and direction.",
            operatingSpecs = listOf("Rated Voltage" to "6 – 12 V DC", "No-Load Current" to "120 mA", "Stall Current" to "1.5 – 2.2 A", "Encoder" to "Hall A/B Quadrature"),
            pinout = listOf("M+" to "Motor terminal + (to Driver OUT1)", "M−" to "Motor terminal − (to Driver OUT2)", "ENC_A / B" to "Quadrature pulse outputs to MCU INT pins"),
            applications = listOf("Differential-drive mobile robots", "Conveyors & winches", "Closed-loop PID velocity actuators"),
            commonMistakes = listOf("Driving directly from MCU GPIO pins instead of an H-bridge driver", "Powering motors from the Arduino 5 V regulator causing brownout resets"),
            exampleWiring = "12V Battery -> L298N/TB6612 VM | Driver OUT1/OUT2 -> Motor M+/M−",
            exampleCode = "analogWrite(ENA, pwmDuty); // Direction set via IN1/IN2",
            datasheetRef = "Standard N20 / JGA25-370 Geared DC Motor Spec",
            animationKind = ModuleAnimationKind.DC_MOTOR,
            relatedLessonId = "pm_em_torque",
            relatedCalcId = "encoder_rpm",
            electricalSpec = ComponentElectricalSpec("dc_motor", "12V Geared DC Motor", "Motors", 6.0, 12.0, null, 1500.0, 0.0, setOf("PWM"))
        ),
        EngineeringModuleItem(
            id = "servo_motor",
            name = "SG90 / MG996R Servo Motor",
            category = "Motors",
            shortTag = "Closed-Loop Angular Positioning",
            introduction = "Integrated DC motor, gearbox, potentiometer feedback sensor, and control PCB that holds a commanded shaft angle from 0° to 180°.",
            workingPrinciple = "Internal closed-loop electronics compare incoming 50 Hz PWM pulse width (1.0 ms = 0°, 1.5 ms = 90°, 2.0 ms = 180°) against an internal shaft potentiometer and drive the motor until error reaches zero.",
            operatingSpecs = listOf("Supply Voltage" to "4.8 – 6.0 V DC", "Signal" to "50 Hz PWM (1–2 ms pulse)", "Stall Current" to "650 mA (SG90) / 2.5 A (MG996R)", "Angle Range" to "0° – 180°"),
            pinout = listOf("Brown/Black" to "GND (common with MCU)", "Red" to "5–6 V external power", "Orange/Yellow" to "PWM control signal"),
            applications = listOf("Robotic arms & grippers", "Pan-tilt sensor turrets", "RC steering linkages"),
            commonMistakes = listOf("Drawing >1 A servo stall current from USB 5 V causing MCU reboot", "Forgetting common ground between external servo battery and MCU"),
            exampleWiring = "External 5V 2A -> Servo Red, Common GND -> Brown, MCU D9 -> Orange",
            exampleCode = "#include <Servo.h>\nServo arm; arm.attach(9); arm.write(90);",
            datasheetRef = "TowerPro SG90 / MG996R Technical Sheet",
            animationKind = ModuleAnimationKind.SERVO,
            relatedLessonId = "emb_pwm",
            relatedCalcId = "pwm_timer",
            electricalSpec = ComponentElectricalSpec("servo_motor", "MG996R Servo Motor", "Motors", 4.8, 6.0, 3.3, 1200.0, 0.0, setOf("PWM"), true)
        ),
        EngineeringModuleItem(
            id = "l298n",
            name = "L298N Dual H-Bridge Motor Driver",
            category = "Motor Drivers",
            shortTag = "Dual DC / Stepper Power Stage",
            introduction = "High-voltage dual full-bridge driver IC capable of bidirectional PWM control of two DC motors or one bipolar stepper motor.",
            workingPrinciple = "Four power transistors per channel form an 'H' topology: enabling diagonal pairs reverses current polarity through the motor windings while ENA/ENB modulate speed via PWM.",
            operatingSpecs = listOf("Motor Supply (VS)" to "5 – 35 V DC", "Logic Supply (VSS)" to "5.0 V", "Continuous Current" to "2 A per channel", "Voltage Drop" to "~1.8–2.5 V BJT saturation"),
            pinout = listOf("12V / VMS" to "Motor battery +", "GND" to "Common power & MCU GND", "ENA / ENB" to "PWM speed inputs", "IN1–IN4" to "Direction logic inputs", "OUT1–OUT4" to "Motor terminals"),
            applications = listOf("2WD / 4WD rover drive trains", "Bipolar stepper prototyping", "Solenoid bidirectional switching"),
            commonMistakes = listOf("Leaving ENA jumper installed while trying to PWM speed", "Forgetting ~2 V internal BJT drop when running low-voltage 5 V motors"),
            exampleWiring = "Battery + -> VMS | Common GND -> MCU GND | D9->ENA, D8->IN1, D7->IN2",
            exampleCode = "digitalWrite(IN1, HIGH); digitalWrite(IN2, LOW); analogWrite(ENA, 200);",
            datasheetRef = "STMicroelectronics L298 Dual Full-Bridge Driver Datasheet",
            animationKind = ModuleAnimationKind.RELAY,
            relatedLessonId = "emb_pwm",
            relatedCalcId = "battery_reg",
            electricalSpec = ComponentElectricalSpec("l298n", "L298N Motor Driver", "Motor Drivers", 5.0, 35.0, 5.0, 50.0, 2000.0, setOf("PWM", "GPIO"))
        ),
        EngineeringModuleItem(
            id = "timer_555",
            name = "NE555 Precision Timer IC",
            category = "Analog & ICs",
            shortTag = "Astable Oscillator & Monostable Pulse",
            introduction = "Iconic 8-pin mixed-signal IC combining two comparators, a 3×5 kΩ reference divider (1/3 & 2/3 Vcc), an SR flip-flop, and a discharge transistor.",
            workingPrinciple = "In astable mode, an external timing capacitor charges between 1/3 Vcc and 2/3 Vcc through R1+R2 and discharges through R2, toggling Pin 3 continuously.",
            operatingSpecs = listOf("Supply Voltage" to "4.5 – 16 V DC", "Output Drive" to "200 mA sink/source", "Max Frequency" to "~500 kHz (NE555)"),
            pinout = listOf("1: GND" to "Ground", "2: TRIG" to "Trigger (<1/3 Vcc sets OUT HIGH)", "3: OUT" to "Square-wave output", "4: RESET" to "Active-low reset (tie to VCC)", "6: THRES" to "Threshold (>2/3 Vcc resets)", "7: DISCH" to "Open-collector discharge", "8: VCC" to "Power"),
            applications = listOf("Clock & tone generation", "PWM LED dimmers without MCU", "Switch debouncing & one-shot delays"),
            commonMistakes = listOf("Leaving Pin 4 (RESET) floating instead of tying to VCC", "Omitting 10 nF bypass capacitor on Pin 5 (CTRL)"),
            exampleWiring = "VCC->Pin8&4, R1(Pin8-7), R2(Pin7-6&2), C(Pin2-GND), Output on Pin3",
            exampleCode = "// Hardware oscillator: f = 1.44 / ((R1 + 2*R2) * C)",
            datasheetRef = "Texas Instruments NE555 Precision Timers Datasheet",
            animationKind = ModuleAnimationKind.TIMER_555,
            relatedLessonId = "ca_rc_transient",
            relatedCalcId = "timer_555",
            electricalSpec = ComponentElectricalSpec("timer_555", "NE555 Timer IC", "Analog & ICs", 4.5, 16.0, 5.0, 15.0, 200.0, setOf("PWM"))
        )
    )

    // Extra compatibility-checker specs (MCUs + Power supplies)
    val compatibilitySpecs: List<ComponentElectricalSpec> = listOf(
        ComponentElectricalSpec("uno_spec", "Arduino Uno (5V)", "Microcontrollers", 5.0, 12.0, 5.0, 45.0, 450.0, setOf("GPIO", "ADC", "PWM", "UART", "SPI", "I2C")),
        ComponentElectricalSpec("esp32_spec", "ESP32 DevKit (3.3V)", "Microcontrollers", 3.3, 5.0, 3.3, 180.0, 300.0, setOf("GPIO", "ADC", "PWM", "UART", "SPI", "I2C"), fiveVoltTolerant = false),
        ComponentElectricalSpec("stm32_spec", "STM32 Blue Pill (3.3V)", "Microcontrollers", 3.3, 5.0, 3.3, 50.0, 200.0, setOf("GPIO", "ADC", "PWM", "UART", "SPI", "I2C", "CAN"), fiveVoltTolerant = true),
        ComponentElectricalSpec("pico_spec", "Raspberry Pi Pico (3.3V)", "Microcontrollers", 1.8, 5.5, 3.3, 40.0, 300.0, setOf("GPIO", "ADC", "PWM", "UART", "SPI", "I2C"), fiveVoltTolerant = false),
        ComponentElectricalSpec("lipo_3s", "3S LiPo 11.1V (5A Buck)", "Power Supplies", 11.1, 12.6, null, 0.0, 5000.0),
        ComponentElectricalSpec("usb_5v", "USB 5V Supply (500mA)", "Power Supplies", 5.0, 5.0, null, 0.0, 500.0)
    ) + modules.map { it.electricalSpec }

    fun findModule(id: String): EngineeringModuleItem = modules.firstOrNull { it.id == id } ?: modules.first()
}
