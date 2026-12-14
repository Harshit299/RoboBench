package com.example.robobench.data.catalog

/**
 * Curated 10-question MCQ bank for every RoboBench Academy lesson (13 lessons × 10 MCQs = 130 MCQs).
 */
object CourseQuizBank {

    val eeOhmsLaw: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_ohm_1",
            prompt = "A 5.0 V supply drives a 250 Ω resistor connected to GND. What is the steady current?",
            typeLabel = "Numerical",
            options = listOf("10 mA", "20 mA", "50 mA", "125 mA"),
            correctIndex = 1,
            hint = "Divide voltage in Volts by resistance in Ohms: I = V / R.",
            explanation = "I = 5.0 V / 250 Ω = 0.02 A = 20 mA. Power is P = 5 V × 0.02 A = 0.1 W."
        ),
        QuizQuestion(
            id = "q_ohm_2",
            prompt = "If you accidentally remove the series resistor from a 5 V LED circuit, what happens?",
            typeLabel = "Circuit Fault",
            options = listOf("LED dims slightly", "Current surges and damages the LED", "Supply voltage drops to 0 V safely", "Nothing changes"),
            correctIndex = 1,
            hint = "Forward-biased diodes have very low dynamic resistance above Vf.",
            explanation = "Without a series resistor, excess voltage above Vf (~2 V) creates a near-short current spike that rapidly overheats the LED die."
        ),
        QuizQuestion(
            id = "q_ohm_3",
            prompt = "A 100 Ω resistor carries a steady current of 50 mA. What is the voltage drop across it?",
            typeLabel = "Numerical",
            options = listOf("0.5 V", "2.0 V", "5.0 V", "50 V"),
            correctIndex = 2,
            hint = "Convert 50 mA to Amps (0.05 A) and use V = I × R.",
            explanation = "V = 0.05 A × 100 Ω = 5.0 V."
        ),
        QuizQuestion(
            id = "q_ohm_4",
            prompt = "How much power is dissipated as heat by a 10 Ω resistor carrying 0.5 A?",
            typeLabel = "Numerical",
            options = listOf("0.25 W", "2.5 W", "5.0 W", "20 W"),
            correctIndex = 1,
            hint = "Use P = I² × R.",
            explanation = "P = (0.5 A)² × 10 Ω = 0.25 × 10 = 2.5 W. A standard 1/4 W resistor would burn out immediately."
        ),
        QuizQuestion(
            id = "q_ohm_5",
            prompt = "In which direction do physical free electrons drift inside a metallic wire connected to a battery?",
            typeLabel = "Concept",
            options = listOf("From positive (+) to negative (−)", "From negative (−) toward positive (+)", "Back and forth equally in DC", "Perpendicular to the wire"),
            correctIndex = 1,
            hint = "Electrons carry negative charge and are attracted to the positive terminal.",
            explanation = "Conventional current is defined from (+) to (−), whereas negatively charged electrons physically drift from (−) toward (+)."
        ),
        QuizQuestion(
            id = "q_ohm_6",
            prompt = "You want to power a 2.0 V red LED at 10 mA from a 5.0 V pin. What is the ideal series resistor?",
            typeLabel = "Numerical",
            options = listOf("100 Ω", "200 Ω", "300 Ω", "500 Ω"),
            correctIndex = 2,
            hint = "Drop the remaining voltage (Vs − Vf) across R at 0.010 A.",
            explanation = "R = (5.0 V − 2.0 V) / 0.010 A = 3.0 V / 0.01 A = 300 Ω (330 Ω standard value is slightly safer)."
        ),
        QuizQuestion(
            id = "q_ohm_7",
            prompt = "If you double the voltage across a fixed ohmic resistor, what happens to the dissipated power?",
            typeLabel = "Concept",
            options = listOf("Halves", "Doubles", "Quadruples (4×)", "Stays unchanged"),
            correctIndex = 2,
            hint = "Recall P = V² / R.",
            explanation = "Because P = V² / R, doubling V increases power by 2² = 4×."
        ),
        QuizQuestion(
            id = "q_ohm_8",
            prompt = "How must a digital multimeter be connected to safely measure DC current through a load?",
            typeLabel = "Lab Practice",
            options = listOf("In parallel across the supply", "In series by breaking the circuit loop", "Across ground only", "With the power completely disconnected"),
            correctIndex = 1,
            hint = "An ammeter has very low internal shunt resistance.",
            explanation = "Current must flow through the ammeter, so it is wired in series; connecting an ammeter in parallel across a supply creates a short circuit."
        ),
        QuizQuestion(
            id = "q_ohm_9",
            prompt = "A 12 V supply delivers 2 A to a heater for 3 hours. How much electrical energy is consumed?",
            typeLabel = "Numerical",
            options = listOf("24 Wh", "36 Wh", "72 Wh", "144 Wh"),
            correctIndex = 2,
            hint = "First find Power P = V × I, then multiply by hours.",
            explanation = "P = 12 V × 2 A = 24 W. Over 3 hours, Energy = 24 W × 3 h = 72 Wh."
        ),
        QuizQuestion(
            id = "q_ohm_10",
            prompt = "A 1/4 W (0.25 W) 100 Ω resistor is placed across a 9 V battery. What is the outcome?",
            typeLabel = "Circuit Fault",
            options = listOf("Operates cool at 0.09 W", "Dissipates 0.81 W and overheats/burns", "Limits voltage to 5 V safely", "Draws zero current"),
            correctIndex = 1,
            hint = "Calculate P = V² / R and compare against 0.25 W.",
            explanation = "P = 9² / 100 = 0.81 W, which is over 3× the 0.25 W rating, causing rapid overheating."
        )
    )

    val eeKclKvl: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_kvl_1",
            prompt = "A 12 V battery feeds two equal 1 kΩ resistors in series. What is the voltage at the midpoint?",
            typeLabel = "Multiple Choice",
            options = listOf("3.0 V", "6.0 V", "9.0 V", "12.0 V"),
            correctIndex = 1,
            hint = "Equal series resistors split supply voltage equally.",
            explanation = "Vout = 12 V × 1k / (1k + 1k) = 6.0 V."
        ),
        QuizQuestion(
            id = "q_kvl_2",
            prompt = "At a circuit node, currents of 3 A and 5 A enter while one branch leaves with 2 A. What leaves via the remaining branch?",
            typeLabel = "Numerical",
            options = listOf("4 A", "6 A", "8 A", "10 A"),
            correctIndex = 1,
            hint = "KCL: Sum of currents entering equals sum of currents leaving.",
            explanation = "Total entering = 3 + 5 = 8 A. Remaining leaving current = 8 − 2 = 6 A."
        ),
        QuizQuestion(
            id = "q_kvl_3",
            prompt = "What is the equivalent resistance of two 100 Ω resistors connected in parallel?",
            typeLabel = "Numerical",
            options = listOf("25 Ω", "50 Ω", "100 Ω", "200 Ω"),
            correctIndex = 1,
            hint = "Two identical resistors in parallel yield R / 2.",
            explanation = "Req = (100 × 100) / (100 + 100) = 50 Ω."
        ),
        QuizQuestion(
            id = "q_kvl_4",
            prompt = "Three resistors of 10 Ω, 20 Ω, and 30 Ω are wired in series. What is the total resistance?",
            typeLabel = "Numerical",
            options = listOf("5.45 Ω", "20 Ω", "60 Ω", "6000 Ω"),
            correctIndex = 2,
            hint = "Series resistances add directly.",
            explanation = "R_total = 10 + 20 + 30 = 60 Ω."
        ),
        QuizQuestion(
            id = "q_kvl_5",
            prompt = "Which quantity is always identical across components connected in parallel?",
            typeLabel = "Concept",
            options = listOf("Current", "Voltage across their terminals", "Power dissipated", "Resistance"),
            correctIndex = 1,
            hint = "Parallel branches share the exact same two electrical nodes.",
            explanation = "Components connected between the same two nodes always have identical voltage across them."
        ),
        QuizQuestion(
            id = "q_kvl_6",
            prompt = "A 5 V signal passes through a divider with R1 = 1 kΩ (top) and R2 = 2 kΩ (bottom). What is unloaded Vout?",
            typeLabel = "Numerical",
            options = listOf("1.67 V", "2.50 V", "3.33 V", "4.00 V"),
            correctIndex = 2,
            hint = "Vout = Vin × R2 / (R1 + R2).",
            explanation = "Vout = 5 × 2 / (1 + 2) = 3.33 V—ideal for level-shifting 5 V logic down to 3.3 V."
        ),
        QuizQuestion(
            id = "q_kvl_7",
            prompt = "What fundamental conservation law underpins Kirchhoff's Voltage Law (KVL)?",
            typeLabel = "Concept",
            options = listOf("Conservation of charge", "Conservation of energy", "Conservation of momentum", "Faraday's law"),
            correctIndex = 1,
            hint = "Voltage is energy per unit charge (J/C).",
            explanation = "Going around a closed loop returns a charge to its original potential, so total energy gained equals total energy dropped (ΣV = 0)."
        ),
        QuizQuestion(
            id = "q_kvl_8",
            prompt = "What happens to Vout of a 10 kΩ / 10 kΩ voltage divider when a 1 kΩ load is connected across the bottom resistor?",
            typeLabel = "Circuit Fault",
            options = listOf("Vout stays at Vin/2", "Vout drops significantly due to loading", "Vout rises toward Vin", "Current drops to zero"),
            correctIndex = 1,
            hint = "The 1 kΩ load is in parallel with the bottom 10 kΩ resistor.",
            explanation = "10 kΩ || 1 kΩ ≈ 909 Ω, collapsing Vout from 50% down to ~8.3% of Vin. Use a buffer or low-impedance regulator for heavy loads."
        ),
        QuizQuestion(
            id = "q_kvl_9",
            prompt = "In a closed loop with a 9 V battery and two series resistors, one drops 3.2 V. What does the other drop?",
            typeLabel = "Numerical",
            options = listOf("3.2 V", "5.8 V", "6.2 V", "12.2 V"),
            correctIndex = 1,
            hint = "Apply KVL: 9 V − 3.2 V − V2 = 0.",
            explanation = "V2 = 9.0 V − 3.2 V = 5.8 V."
        ),
        QuizQuestion(
            id = "q_kvl_10",
            prompt = "Why should a resistive voltage divider NOT be used to power a Wi-Fi microcontroller like an ESP32?",
            typeLabel = "Lab Practice",
            options = listOf("Resistors block DC current", "Dynamic current bursts cause severe voltage droop", "Voltage dividers only work on AC", "It doubles supply voltage"),
            correctIndex = 1,
            hint = "Think of varying load resistance in parallel with R2.",
            explanation = "MCU current spikes (e.g., 200 mA Wi-Fi TX bursts) collapse a resistive divider's output voltage; always use a buck converter or LDO regulator."
        )
    )

    val caRcTransient: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_rc_1",
            prompt = "With R = 10 kΩ and C = 100 µF, what is one time constant τ?",
            typeLabel = "Numerical",
            options = listOf("0.1 s", "1.0 s", "10 s", "0.01 s"),
            correctIndex = 1,
            hint = "Multiply 10,000 Ω × 0.0001 F.",
            explanation = "τ = 10,000 × 100×10⁻⁶ = 1.0 second. After 5τ (5 s), Vc reaches 99.3% of Vs."
        ),
        QuizQuestion(
            id = "q_rc_2",
            prompt = "When charging from 0 V toward 10 V, what percentage of Vs does Vc reach after exactly one time constant (1τ)?",
            typeLabel = "Concept",
            options = listOf("36.8%", "50.0%", "63.2%", "99.3%"),
            correctIndex = 2,
            hint = "Evaluate 1 − e⁻¹.",
            explanation = "1 − e⁻¹ ≈ 0.632, so the capacitor reaches 63.2% of supply voltage (6.32 V) at t = τ."
        ),
        QuizQuestion(
            id = "q_rc_3",
            prompt = "How does an uncharged ideal capacitor behave at the exact instant (t = 0+) a DC step voltage is applied?",
            typeLabel = "Concept",
            options = listOf("Like an open circuit", "Like a short circuit (0 V across it)", "Like a constant current source", "Like a diode"),
            correctIndex = 1,
            hint = "Capacitor voltage cannot change instantaneously.",
            explanation = "Because Vc(0+) = Vc(0−) = 0 V, initial current is limited purely by the resistor: I(0+) = Vs / R."
        ),
        QuizQuestion(
            id = "q_rc_4",
            prompt = "How does a capacitor behave in DC steady state after more than 5 time constants (t > 5τ)?",
            typeLabel = "Concept",
            options = listOf("Like a short circuit", "Like an open circuit (zero DC current)", "Like an inductor", "Like a negative resistor"),
            correctIndex = 1,
            hint = "When dV/dt = 0, what is I = C·dV/dt?",
            explanation = "Once fully charged to Vs, dV/dt = 0 so steady-state DC current drops to zero."
        ),
        QuizQuestion(
            id = "q_rc_5",
            prompt = "A capacitor charged to 10 V discharges through R. What is its voltage after exactly 1τ?",
            typeLabel = "Numerical",
            options = listOf("6.32 V", "5.00 V", "3.68 V", "0.67 V"),
            correctIndex = 2,
            hint = "Discharging follows Vc(t) = V0 · e^(−t/τ).",
            explanation = "At t = τ, Vc = 10 × e⁻¹ ≈ 3.68 V."
        ),
        QuizQuestion(
            id = "q_rc_6",
            prompt = "What is the −3 dB cutoff frequency fc of a first-order RC low-pass filter with R = 1 kΩ and C = 1 µF?",
            typeLabel = "Numerical",
            options = listOf("15.9 Hz", "159 Hz", "1.59 kHz", "1000 Hz"),
            correctIndex = 1,
            hint = "Use fc = 1 / (2πRC).",
            explanation = "RC = 10⁻³ s, so fc = 1 / (2π × 0.001) ≈ 159.15 Hz."
        ),
        QuizQuestion(
            id = "q_rc_7",
            prompt = "If you double the supply voltage Vs in an RC charging circuit while keeping R and C constant, what happens to τ?",
            typeLabel = "Concept",
            options = listOf("τ doubles", "τ halves", "τ remains completely unchanged", "τ quadruples"),
            correctIndex = 2,
            hint = "Check the formula τ = R × C.",
            explanation = "Time constant τ depends only on R and C; doubling Vs doubles peak current I = Vs/R and final voltage, but takes the same time to reach 63.2%."
        ),
        QuizQuestion(
            id = "q_rc_8",
            prompt = "What is the energy stored in a 100 µF capacitor charged to 10 V?",
            typeLabel = "Numerical",
            options = listOf("0.5 mJ", "5.0 mJ", "10 mJ", "50 mJ"),
            correctIndex = 1,
            hint = "Use E = ½ · C · V².",
            explanation = "E = 0.5 × 100×10⁻⁶ × 10² = 0.005 J = 5.0 mJ."
        ),
        QuizQuestion(
            id = "q_rc_9",
            prompt = "Why is an RC network commonly added across a mechanical push-button connected to an MCU GPIO?",
            typeLabel = "Lab Practice",
            options = listOf("To boost button voltage to 12 V", "To filter out rapid contact bounce glitches (hardware debounce)", "To measure temperature", "To amplify audio"),
            correctIndex = 1,
            hint = "Mechanical switches chatter for 5–20 ms when pressed.",
            explanation = "An RC time constant around 10–20 ms smooths rapid mechanical contact chatter into a single clean logic transition."
        ),
        QuizQuestion(
            id = "q_rc_10",
            prompt = "What is the peak charging current at t = 0+ for Vs = 12 V, R = 4 kΩ, and C = 47 µF?",
            typeLabel = "Numerical",
            options = listOf("0.3 mA", "3.0 mA", "4.0 mA", "48 mA"),
            correctIndex = 1,
            hint = "At t = 0+, Vc = 0 V so I_peak = Vs / R.",
            explanation = "I_peak = 12 V / 4000 Ω = 0.003 A = 3.0 mA."
        )
    )

    val anOpAmp: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_op_1",
            prompt = "A non-inverting op-amp uses Rin = 10 kΩ and Rf = 90 kΩ with Vin = 0.4 V. What is Vout?",
            typeLabel = "Numerical",
            options = listOf("3.6 V", "4.0 V", "−3.6 V", "0.44 V"),
            correctIndex = 1,
            hint = "Remember the '+1' in non-inverting gain: Av = 1 + Rf/Rin.",
            explanation = "Av = 1 + (90k / 10k) = 10. Therefore Vout = 10 × 0.4 V = 4.0 V."
        ),
        QuizQuestion(
            id = "q_op_2",
            prompt = "What are the two golden rules of an ideal op-amp operating with negative feedback?",
            typeLabel = "Concept",
            options = listOf("Infinite input current and V+ = 0", "Zero input current and V+ ≈ V−", "Output is always 5 V and R_in = 0", "Gain is always 1 and Vout = Vin"),
            correctIndex = 1,
            hint = "High input impedance draws no current, and high open-loop gain drives the input difference to zero.",
            explanation = "With negative feedback, an ideal op-amp draws zero current into its inputs and forces V+ = V−."
        ),
        QuizQuestion(
            id = "q_op_3",
            prompt = "An inverting amplifier has Rin = 10 kΩ and Rf = 50 kΩ. What is its voltage gain Av?",
            typeLabel = "Numerical",
            options = listOf("+5", "−5", "+6", "−6"),
            correctIndex = 1,
            hint = "Inverting gain is Av = −Rf / Rin.",
            explanation = "Av = −50 kΩ / 10 kΩ = −5 (amplifies by 5× and inverts phase by 180°)."
        ),
        QuizQuestion(
            id = "q_op_4",
            prompt = "What is the voltage gain of a unity-gain voltage follower (buffer) where Vout connects directly to V−?",
            typeLabel = "Concept",
            options = listOf("0", "0.5", "1", "Infinity"),
            correctIndex = 2,
            hint = "Substitute Rf = 0 into Av = 1 + Rf / Rin.",
            explanation = "A buffer has Av = 1, converting a high-impedance sensor source into a strong low-impedance output."
        ),
        QuizQuestion(
            id = "q_op_5",
            prompt = "An op-amp powered by ±12 V rails has Av = 10 and receives Vin = 2.0 V. What happens at Vout?",
            typeLabel = "Circuit Fault",
            options = listOf("Outputs 20 V linearly", "Clips/saturates near +12 V rail", "Outputs 0 V", "Inverts to −20 V"),
            correctIndex = 1,
            hint = "An op-amp output cannot exceed its power supply rails.",
            explanation = "Ideal Vout would be 20 V, but the output stage clips near the +12 V supply rail."
        ),
        QuizQuestion(
            id = "q_op_6",
            prompt = "What happens if feedback is accidentally wired from Vout to the non-inverting (+) terminal instead of (−)?",
            typeLabel = "Circuit Fault",
            options = listOf("Creates a smoother low-pass filter", "Creates positive feedback latching output to a rail (hysteresis/comparator)", "Halves the gain", "Makes input impedance zero"),
            correctIndex = 1,
            hint = "Positive feedback reinforces output changes instead of opposing them.",
            explanation = "Positive feedback turns the op-amp into a latching comparator or Schmitt trigger instead of a linear amplifier."
        ),
        QuizQuestion(
            id = "q_op_7",
            prompt = "In an inverting op-amp whose (+) pin is tied to GND, what is the node at the (−) pin called?",
            typeLabel = "Concept",
            options = listOf("Floating rail", "Virtual ground", "Current mirror", "Emitter follower"),
            correctIndex = 1,
            hint = "Negative feedback forces V− ≈ V+ = 0 V without physically connecting V− to GND.",
            explanation = "The (−) input is held at 0 V by feedback action, earning the name 'virtual ground'."
        ),
        QuizQuestion(
            id = "q_op_8",
            prompt = "What does the Gain-Bandwidth Product (GBWP) of an op-amp specify?",
            typeLabel = "Concept",
            options = listOf("Maximum output current", "Closed-loop gain × −3 dB bandwidth is approximately constant", "Maximum supply voltage", "Input offset voltage"),
            correctIndex = 1,
            hint = "Higher closed-loop gain trades away bandwidth.",
            explanation = "For a 1 MHz GBWP op-amp configured for Av = 10, usable −3 dB bandwidth is 1 MHz / 10 = 100 kHz."
        ),
        QuizQuestion(
            id = "q_op_9",
            prompt = "What op-amp parameter limits how fast the output voltage can swing in V/µs for large high-frequency signals?",
            typeLabel = "Concept",
            options = listOf("CMRR", "Slew rate", "Input bias current", "Thermal resistance"),
            correctIndex = 1,
            hint = "Measured in Volts per microsecond.",
            explanation = "Slew rate is the maximum rate of change (dVout/dt) the internal stage can produce; exceeding it distorts sine waves into triangles."
        ),
        QuizQuestion(
            id = "q_op_10",
            prompt = "Which op-amp configuration is best for rejecting common-mode noise on a Wheatstone bridge strain gauge?",
            typeLabel = "Lab Practice",
            options = listOf("Single inverting stage", "Instrumentation amplifier (differential input)", "Open-loop comparator", "Half-wave rectifier"),
            correctIndex = 1,
            hint = "Bridge sensors produce small differential voltages riding on a common offset.",
            explanation = "An instrumentation amplifier offers very high input impedance on both legs and high Common-Mode Rejection Ratio (CMRR)."
        )
    )

    val anDiodesMosfet: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_diode_1",
            prompt = "Why is a reverse-biased diode placed in parallel with a DC motor or relay coil?",
            typeLabel = "Circuit Fault",
            options = listOf("To double motor torque", "To safely dissipate inductive back-EMF voltage spikes on turn-off", "To convert AC to DC", "To act as a fuse"),
            correctIndex = 1,
            hint = "Inductors oppose sudden drops in current via V = L·di/dt.",
            explanation = "When the MOSFET switches off, collapsing magnetic flux generates a high reverse voltage spike; the flyback diode provides a safe recirculation path."
        ),
        QuizQuestion(
            id = "q_diode_2",
            prompt = "What is the approximate forward voltage drop (Vf) of a standard silicon PN junction diode like the 1N4007?",
            typeLabel = "Concept",
            options = listOf("0.1 V", "0.7 V", "2.2 V", "5.0 V"),
            correctIndex = 1,
            hint = "Standard silicon junction barrier potential.",
            explanation = "Silicon PN diodes begin conducting strongly around 0.65–0.7 V, whereas Schottky diodes drop only ~0.2–0.35 V."
        ),
        QuizQuestion(
            id = "q_diode_3",
            prompt = "What advantage does a Schottky diode (e.g., 1N5819) offer over a 1N4007 silicon diode?",
            typeLabel = "Concept",
            options = listOf("Higher forward drop", "Lower forward voltage drop and much faster switching speed", "Higher reverse voltage rating up to 1000 V", "Infinite current rating"),
            correctIndex = 1,
            hint = "Metal-semiconductor junctions have no minority-carrier storage delay.",
            explanation = "Schottky diodes feature ~0.3 V Vf and fast recovery, making them ideal for buck converters and reverse-polarity protection."
        ),
        QuizQuestion(
            id = "q_diode_4",
            prompt = "Which region is a Zener diode specifically engineered to operate in for voltage regulation?",
            typeLabel = "Concept",
            options = listOf("Forward saturation", "Reverse breakdown region", "Open-circuit cutoff", "Thermal runaway"),
            correctIndex = 1,
            hint = "Zener voltage Vz occurs when reverse-biased.",
            explanation = "A Zener diode clamps reverse voltage cleanly at Vz when current is limited by a series resistor."
        ),
        QuizQuestion(
            id = "q_diode_5",
            prompt = "An N-channel MOSFET with Rds(on) = 0.05 Ω switches a 4 A motor load. What is its conduction power loss?",
            typeLabel = "Numerical",
            options = listOf("0.2 W", "0.8 W", "4.0 W", "8.0 W"),
            correctIndex = 1,
            hint = "Use P = I² × Rds(on).",
            explanation = "P = 4² × 0.05 = 16 × 0.05 = 0.8 W."
        ),
        QuizQuestion(
            id = "q_diode_6",
            prompt = "Why is a 10 kΩ pull-down resistor commonly placed between an N-channel MOSFET's Gate and Source (GND)?",
            typeLabel = "Lab Practice",
            options = listOf("To increase motor speed", "To keep the MOSFET safely OFF when the MCU pin is floating at boot", "To limit drain voltage", "To replace the flyback diode"),
            correctIndex = 1,
            hint = "MOSFET gates are tiny capacitors that hold stray charge when left floating.",
            explanation = "During MCU reset, GPIO pins float high-Z; a gate pull-down guarantees Vgs = 0 V so the motor doesn't twitch unexpectedly."
        ),
        QuizQuestion(
            id = "q_diode_7",
            prompt = "You drive a standard IRF540N MOSFET (needs Vgs = 10 V for full turn-on) directly from a 3.3 V ESP32 pin. What happens?",
            typeLabel = "Circuit Fault",
            options = listOf("Runs ice cold at full efficiency", "Partially turns on with high Rds(on) and overheats", "Doubles the 3.3 V gate voltage", "Blocks reverse current"),
            correctIndex = 1,
            hint = "Check Vgs(th) vs full enhancement Vgs rating.",
            explanation = "At 3.3 V, a non-logic-level MOSFET stays in its high-resistance linear region, starving the load and overheating. Use a logic-level MOSFET or gate driver."
        ),
        QuizQuestion(
            id = "q_diode_8",
            prompt = "How many diodes are used in a standard full-wave bridge rectifier?",
            typeLabel = "Multiple Choice",
            options = listOf("1", "2", "4", "6"),
            correctIndex = 2,
            hint = "Think of the classic diamond diode bridge.",
            explanation = "A full-wave bridge rectifier uses 4 diodes, steering both positive and negative AC half-cycles in the same direction through the load."
        ),
        QuizQuestion(
            id = "q_diode_9",
            prompt = "How does a MOSFET primarily differ from a BJT in terms of control mechanism?",
            typeLabel = "Concept",
            options = listOf("MOSFET is voltage-controlled (Vgs); BJT is current-controlled (Ib)", "MOSFET is current-controlled; BJT is voltage-controlled", "MOSFETs only conduct AC", "BJTs have infinite input impedance"),
            correctIndex = 0,
            hint = "Look at the insulated oxide gate of a MOSFET.",
            explanation = "A MOSFET gate draws almost zero steady DC current (voltage-driven), whereas a BJT requires continuous base current Ib = Ic / β."
        ),
        QuizQuestion(
            id = "q_diode_10",
            prompt = "Where is an N-channel MOSFET normally placed in a simple low-side switching circuit?",
            typeLabel = "Lab Practice",
            options = listOf("Between +Vsupply and the load", "Between the load's negative terminal and GND", "In parallel with the power supply", "Between the battery terminals"),
            correctIndex = 1,
            hint = "Low-side switching keeps Source tied directly to GND so Vgs = Vgpio.",
            explanation = "Placing the N-MOSFET on the low side references Source to GND, letting a 3.3 V / 5 V MCU turn it on cleanly."
        )
    )

    val digGatesBoolean: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_dig_1",
            prompt = "Which logic gate outputs HIGH (1) ONLY when its two inputs are different?",
            typeLabel = "Multiple Choice",
            options = listOf("AND", "NAND", "XOR", "NOR"),
            correctIndex = 2,
            hint = "Think of exclusive-OR used in binary addition.",
            explanation = "XOR outputs 1 for (0,1) and (1,0), and 0 when both inputs match."
        ),
        QuizQuestion(
            id = "q_dig_2",
            prompt = "What is the decimal value of the unsigned 8-bit binary number 0010 1101₂?",
            typeLabel = "Numerical",
            options = listOf("37", "43", "45", "53"),
            correctIndex = 2,
            hint = "Sum powers of two where bits are 1: 32 + 8 + 4 + 1.",
            explanation = "32 + 8 + 4 + 1 = 45 (0x2D in hexadecimal)."
        ),
        QuizQuestion(
            id = "q_dig_3",
            prompt = "According to De Morgan's Theorem, ¬(A · B) is logically equivalent to:",
            typeLabel = "Concept",
            options = listOf("¬A · ¬B", "¬A + ¬B", "A + B", "A ⊕ B"),
            correctIndex = 1,
            hint = "Break the bar, change the sign (AND ↔ OR).",
            explanation = "De Morgan's First Theorem states NAND(A, B) = (NOT A) OR (NOT B)."
        ),
        QuizQuestion(
            id = "q_dig_4",
            prompt = "Which pair of gates are both 'universal gates' capable of implementing any Boolean function alone?",
            typeLabel = "Concept",
            options = listOf("AND and OR", "XOR and XNOR", "NAND and NOR", "NOT and Buffer"),
            correctIndex = 2,
            hint = "You need inversion plus a combining operation.",
            explanation = "Either NAND alone or NOR alone can construct NOT, AND, OR, XOR, and entire CPUs."
        ),
        QuizQuestion(
            id = "q_dig_5",
            prompt = "In a 1-bit Binary Half Adder with inputs A = 1 and B = 1, what are Sum and Carry?",
            typeLabel = "Multiple Choice",
            options = listOf("Sum = 1, Carry = 0", "Sum = 0, Carry = 1", "Sum = 1, Carry = 1", "Sum = 0, Carry = 0"),
            correctIndex = 1,
            hint = "1 + 1 in binary equals 10₂.",
            explanation = "Sum = A ⊕ B = 0; Carry = A · B = 1."
        ),
        QuizQuestion(
            id = "q_dig_6",
            prompt = "What hexadecimal value equals binary 1111 1010₂?",
            typeLabel = "Numerical",
            options = listOf("0xAF", "0xEA", "0xFA", "0xF5"),
            correctIndex = 2,
            hint = "Split into two 4-bit nibbles: 1111 = F, 1010 = A.",
            explanation = "1111₂ = 15 (F) and 1010₂ = 10 (A), giving 0xFA (250 decimal)."
        ),
        QuizQuestion(
            id = "q_dig_7",
            prompt = "How does a sequential logic circuit (like a D flip-flop) differ from a combinational circuit?",
            typeLabel = "Concept",
            options = listOf("It uses analog voltages", "Its output depends on both current inputs and stored past state (memory)", "It has no clock signal", "It uses only AND gates"),
            correctIndex = 1,
            hint = "Flip-flops store 1 bit of state across clock edges.",
            explanation = "Combinational circuits are memoryless; sequential circuits contain feedback/memory elements synchronized by a clock."
        ),
        QuizQuestion(
            id = "q_dig_8",
            prompt = "What does a 4-to-1 Multiplexer (MUX) require to select which of its 4 inputs reaches the output?",
            typeLabel = "Multiple Choice",
            options = listOf("1 select line", "2 select lines", "4 select lines", "8 select lines"),
            correctIndex = 1,
            hint = "2^S = N inputs.",
            explanation = "2² = 4, so 2 select lines (S1, S0) uniquely address 4 input channels."
        ),
        QuizQuestion(
            id = "q_dig_9",
            prompt = "What is the result of the bitwise expression (0b1100 & 0b1010) | 0b0001?",
            typeLabel = "Numerical",
            options = listOf("0b1001", "0b1111", "0b1000", "0b0111"),
            correctIndex = 0,
            hint = "First compute AND (1100 & 1010 = 1000), then OR with 0001.",
            explanation = "0b1100 & 0b1010 = 0b1000; 0b1000 | 0b0001 = 0b1001 (9 decimal)."
        ),
        QuizQuestion(
            id = "q_dig_10",
            prompt = "Why must unused CMOS logic gate inputs NEVER be left floating?",
            typeLabel = "Circuit Fault",
            options = listOf("They short the battery", "Noise can bias them mid-rail, causing oscillation and high shoot-through current", "The chip refuses to solder", "They permanently erase ROM"),
            correctIndex = 1,
            hint = "CMOS inputs have extremely high impedance.",
            explanation = "Floating CMOS inputs drift into the undefined transition region where both P- and N-channel FETs conduct simultaneously, causing erratic switching and heating."
        )
    )

    val embPwm: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_pwm_1",
            prompt = "A 12 V motor driver receives a 25% duty cycle PWM signal. Neglecting driver drop, what is the average voltage across the motor?",
            typeLabel = "Waveform",
            options = listOf("2.4 V", "3.0 V", "6.0 V", "9.0 V"),
            correctIndex = 1,
            hint = "V_avg = Vsupply × Duty Cycle.",
            explanation = "V_avg = 12 V × 0.25 = 3.0 V."
        ),
        QuizQuestion(
            id = "q_pwm_2",
            prompt = "What is the period T of a standard 50 Hz hobby servo PWM signal?",
            typeLabel = "Numerical",
            options = listOf("1 ms", "10 ms", "20 ms", "50 ms"),
            correctIndex = 2,
            hint = "T = 1 / f.",
            explanation = "T = 1 / 50 Hz = 0.02 s = 20 ms."
        ),
        QuizQuestion(
            id = "q_pwm_3",
            prompt = "In a standard hobby RC servo, which pulse width typically centers the horn to 90°?",
            typeLabel = "Lab Practice",
            options = listOf("0.5 ms", "1.0 ms", "1.5 ms", "2.5 ms"),
            correctIndex = 2,
            hint = "Midpoint between 1.0 ms (0°) and 2.0 ms (180°).",
            explanation = "Standard servos map 1.0 ms → 0°, 1.5 ms → 90° center, and 2.0 ms → 180°."
        ),
        QuizQuestion(
            id = "q_pwm_4",
            prompt = "Why do roboticists often choose 18–25 kHz PWM for brushed DC motor drivers instead of 1 kHz?",
            typeLabel = "Lab Practice",
            options = listOf("To double motor voltage", "To push switching whine above the range of human hearing", "Because MOSFETs cannot switch below 10 kHz", "To slow down the timer"),
            correctIndex = 1,
            hint = "Human hearing tops out around 18–20 kHz.",
            explanation = "At 1 kHz, motor windings vibrate audibly as a loud high-pitched whine; >20 kHz is ultrasonic and silent."
        ),
        QuizQuestion(
            id = "q_pwm_5",
            prompt = "A 16 MHz timer uses Prescaler = 16 and ARR = 999. What is its PWM frequency?",
            typeLabel = "Numerical",
            options = listOf("100 Hz", "1 kHz", "10 kHz", "16 kHz"),
            correctIndex = 1,
            hint = "f_PWM = f_CLK / (PSC × (ARR + 1)).",
            explanation = "16,000,000 / (16 × 1000) = 1,000 Hz = 1 kHz."
        ),
        QuizQuestion(
            id = "q_pwm_6",
            prompt = "How many discrete duty-cycle levels does an 8-bit hardware PWM timer provide?",
            typeLabel = "Numerical",
            options = listOf("128", "256", "1024", "4096"),
            correctIndex = 1,
            hint = "Compute 2⁸.",
            explanation = "An 8-bit counter spans 0 to 255, providing 256 discrete steps (e.g., Arduino analogWrite)."
        ),
        QuizQuestion(
            id = "q_pwm_7",
            prompt = "Why is PWM vastly more power-efficient than a series potentiometer for dimming a high-power LED?",
            typeLabel = "Concept",
            options = listOf("PWM runs at higher resistance", "The switching transistor stays fully OFF (I=0) or fully ON (V≈0), minimizing heat", "Potentiometers block DC", "PWM generates extra energy"),
            correctIndex = 1,
            hint = "Power dissipated in a switch is V × I.",
            explanation = "In a switch, either I ≈ 0 (OFF) or Vds ≈ 0 (ON), so very little power is wasted as heat compared to a linear resistor."
        ),
        QuizQuestion(
            id = "q_pwm_8",
            prompt = "What simple external circuit converts a microcontroller's PWM pin into a smooth analog DC voltage?",
            typeLabel = "Concept",
            options = listOf("A bridge rectifier", "An RC low-pass filter", "A Zener diode alone", "An XOR gate"),
            correctIndex = 1,
            hint = "You want to pass DC (0 Hz) and attenuate the PWM carrier frequency.",
            explanation = "An RC low-pass filter with cutoff fc << f_PWM averages the pulses into a smooth analog voltage Vcc × Duty."
        ),
        QuizQuestion(
            id = "q_pwm_9",
            prompt = "Why is hardware timer PWM preferred over toggling a pin with delay() inside the main loop?",
            typeLabel = "Concept",
            options = listOf("Hardware timers run independently without CPU blocking or jitter", "delay() cannot output HIGH", "Hardware timers use less flash memory only", "Software loops cannot exceed 1 Hz"),
            correctIndex = 0,
            hint = "What happens to software timing when interrupts or sensor reads occur?",
            explanation = "Hardware PWM peripherals generate rock-steady pulses in silicon even while the CPU handles UART, I2C, or PID math."
        ),
        QuizQuestion(
            id = "q_pwm_10",
            prompt = "If a 5 V PWM signal has Ton = 3 ms and Toff = 7 ms, what are its duty cycle and average voltage?",
            typeLabel = "Numerical",
            options = listOf("30% and 1.5 V", "42.8% and 2.14 V", "70% and 3.5 V", "30% and 3.0 V"),
            correctIndex = 0,
            hint = "Total period T = Ton + Toff = 10 ms.",
            explanation = "Duty = 3 ms / 10 ms = 30%. Average voltage = 5 V × 0.30 = 1.5 V."
        )
    )

    val mcuCompare: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_mcu_1",
            prompt = "What is the native GPIO logic voltage of ESP32 DevKit and Raspberry Pi Pico?",
            typeLabel = "Multiple Choice",
            options = listOf("1.8 V", "3.3 V", "5.0 V", "12.0 V"),
            correctIndex = 1,
            hint = "Modern 32-bit MCUs run at lower core/IO voltages than classic AVR.",
            explanation = "Both ESP32 and RP2040 operate at 3.3 V logic; feeding 5 V directly into their GPIOs risks permanent ESD clamp damage."
        ),
        QuizQuestion(
            id = "q_mcu_2",
            prompt = "What is the ADC resolution of an Arduino Uno (ATmega328P) compared to an ESP32?",
            typeLabel = "Multiple Choice",
            options = listOf("8-bit vs 10-bit", "10-bit (0–1023) vs 12-bit (0–4095)", "12-bit vs 16-bit", "Both are 10-bit"),
            correctIndex = 1,
            hint = "Uno maps 0–5 V to 1024 levels; ESP32 uses 4096 levels.",
            explanation = "Arduino Uno has a 10-bit ADC (2¹⁰ = 1024 levels), whereas ESP32 and STM32 feature 12-bit ADCs (4096 levels)."
        ),
        QuizQuestion(
            id = "q_mcu_3",
            prompt = "Which board features built-in Wi-Fi and Bluetooth Low Energy (BLE) out of the box?",
            typeLabel = "Multiple Choice",
            options = listOf("Arduino Uno R3", "ESP32 DevKit", "STM32F103 Blue Pill", "ATtiny85"),
            correctIndex = 1,
            hint = "Espressif's flagship dual-core IoT chip.",
            explanation = "The ESP32 integrates dual-core 240 MHz CPUs with onboard 2.4 GHz Wi-Fi and BLE radios."
        ),
        QuizQuestion(
            id = "q_mcu_4",
            prompt = "What unique peripheral allows Raspberry Pi Pico (RP2040) to synthesize custom high-speed protocols in hardware?",
            typeLabel = "Concept",
            options = listOf("CAN-FD transceiver", "PIO (Programmable I/O) state machines", "Integrated FPGA fabric", "Built-in Wi-Fi DSP"),
            correctIndex = 1,
            hint = "8 independent tiny deterministic I/O processors.",
            explanation = "RP2040's PIO state machines can bit-bang WS2812 LEDs, VGA, quadrature encoders, or custom serial buses with zero CPU load."
        ),
        QuizQuestion(
            id = "q_mcu_5",
            prompt = "On an ESP32 DevKit, what happens if a sensor holds strapping pin GPIO0 LOW during power-up?",
            typeLabel = "Circuit Fault",
            options = listOf("Boosts clock speed to 400 MHz", "Enters serial bootloader flash mode instead of running your app", "Disables Wi-Fi permanently", "Activates 5 V tolerance"),
            correctIndex = 1,
            hint = "GPIO0 is sampled at reset to choose boot mode.",
            explanation = "Holding GPIO0 LOW at reset forces ESP32 into UART download mode; avoid connecting active-low loads to strapping pins (GPIO0, 2, 12, 15)."
        ),
        QuizQuestion(
            id = "q_mcu_6",
            prompt = "With a 12-bit ADC referenced to 3.3 V, approximately how many millivolts does 1 LSB step represent?",
            typeLabel = "Numerical",
            options = listOf("0.81 mV", "3.22 mV", "4.88 mV", "12.9 mV"),
            correctIndex = 0,
            hint = "Divide 3300 mV by 4095.",
            explanation = "3300 mV / 4095 ≈ 0.806 mV per ADC count."
        ),
        QuizQuestion(
            id = "q_mcu_7",
            prompt = "How many signal wires does a standard I²C bus require between an MCU and multiple sensors (excluding GND/VCC)?",
            typeLabel = "Multiple Choice",
            options = listOf("1 (DATA)", "2 (SDA and SCL)", "4 (MOSI, MISO, SCK, CS)", "6"),
            correctIndex = 1,
            hint = "I²C stands for Inter-Integrated Circuit two-wire bus.",
            explanation = "I²C uses just two open-drain lines with pull-up resistors: SDA (data) and SCL (clock), addressing devices by 7-bit address."
        ),
        QuizQuestion(
            id = "q_mcu_8",
            prompt = "Which communication protocol is typically fastest for full-duplex streaming to an SD card or OLED display?",
            typeLabel = "Concept",
            options = listOf("UART at 9600 baud", "Standard I²C (100 kHz)", "SPI (push-pull up to 10–40+ MHz)", "1-Wire"),
            correctIndex = 2,
            hint = "Uses dedicated MOSI, MISO, and SCK push-pull lines.",
            explanation = "SPI uses push-pull drivers with separate TX/RX lines, easily achieving tens of MHz full-duplex throughput."
        ),
        QuizQuestion(
            id = "q_mcu_9",
            prompt = "Why do many STM32 boards excel in industrial robotics and brushless motor control?",
            typeLabel = "Concept",
            options = listOf("They use 5 V AVR cores", "Advanced complementary PWM timers with dead-time insertion, hardware encoder modes, and CAN", "They do not require ground connections", "They run Android natively"),
            correctIndex = 1,
            hint = "Look at STM32 TIM1/TIM8 motor-control timers.",
            explanation = "STM32 ARM Cortex-M chips include dedicated 3-phase motor timers with dead-time, hardware quadrature decoders, and deterministic interrupts."
        ),
        QuizQuestion(
            id = "q_mcu_10",
            prompt = "What is the safest way to connect a 5 V HC-SR04 ultrasonic ECHO output to a 3.3 V ESP32 GPIO input?",
            typeLabel = "Lab Practice",
            options = listOf("Wire directly and ignore warnings", "Use a 1 kΩ / 2 kΩ resistor divider or bidirectional logic level shifter", "Add a 100 µF capacitor in series", "Reverse VCC and GND"),
            correctIndex = 1,
            hint = "Scale 5 V down to ~3.3 V before reaching the 3.3 V pin.",
            explanation = "A 1 kΩ / 2 kΩ voltage divider scales 5 V to 3.33 V cleanly, protecting the ESP32 input from overvoltage."
        )
    )

    val robKinematics: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_rob_1",
            prompt = "When does a 2-link planar robotic arm reach a kinematic singularity?",
            typeLabel = "Multiple Choice",
            options = listOf("When θ2 = 90°", "When θ2 = 0° or 180° (fully extended or folded)", "When L1 = L2 only", "Never"),
            correctIndex = 1,
            hint = "Check when det(J) = L1·L2·sin(θ2) equals zero.",
            explanation = "Because sin(0°) = sin(180°) = 0, the arm collapses along a single line and loses a degree of freedom radially."
        ),
        QuizQuestion(
            id = "q_rob_2",
            prompt = "A 2-link planar arm has L1 = 1.0 m and L2 = 0.5 m. What is its maximum horizontal reach?",
            typeLabel = "Numerical",
            options = listOf("0.5 m", "1.0 m", "1.5 m", "2.0 m"),
            correctIndex = 2,
            hint = "Maximum reach occurs when both links align straight (θ2 = 0°).",
            explanation = "R_max = L1 + L2 = 1.0 + 0.5 = 1.5 m."
        ),
        QuizQuestion(
            id = "q_rob_3",
            prompt = "For the same arm (L1 = 1.0 m, L2 = 0.5 m), what is the inner dead-zone radius it CANNOT reach?",
            typeLabel = "Numerical",
            options = listOf("0.0 m", "0.5 m", "1.0 m", "1.5 m"),
            correctIndex = 1,
            hint = "Minimum reach occurs when the arm folds back on itself: |L1 − L2|.",
            explanation = "R_min = |1.0 − 0.5| = 0.5 m. Points closer than 0.5 m to the base are unreachable."
        ),
        QuizQuestion(
            id = "q_rob_4",
            prompt = "What is the primary goal of Inverse Kinematics (IK)?",
            typeLabel = "Concept",
            options = listOf("Computing end-effector position from joint angles", "Computing required joint angles (θ1, θ2, ...) to achieve a desired target pose (x, y, z)", "Measuring motor current", "Balancing battery cells"),
            correctIndex = 1,
            hint = "Inverse goes from task space (Cartesian) back to joint space.",
            explanation = "IK solves for joint angles that place the tool at a target coordinate, often yielding multiple valid configurations (elbow-up / elbow-down)."
        ),
        QuizQuestion(
            id = "q_rob_5",
            prompt = "With L1 = 1.0 m, L2 = 1.0 m, θ1 = 0°, and θ2 = 90°, what is the end-effector (x, y) position?",
            typeLabel = "Numerical",
            options = listOf("(2.0, 0.0)", "(1.0, 1.0)", "(0.0, 2.0)", "(1.41, 1.41)"),
            correctIndex = 1,
            hint = "x = L1·cos(0°) + L2·cos(90°); y = L1·sin(0°) + L2·sin(90°).",
            explanation = "x = 1·1 + 1·0 = 1.0 m; y = 1·0 + 1·1 = 1.0 m."
        ),
        QuizQuestion(
            id = "q_rob_6",
            prompt = "Why do robotic trajectory planners often prefer cubic or quintic polynomials over linear joint interpolation?",
            typeLabel = "Concept",
            options = listOf("Linear interpolation uses too much memory", "Cubic/quintic profiles ensure smooth zero start/end velocity (and zero acceleration for quintic), preventing mechanical jerk", "Linear trajectories cannot move straight", "Quintic is faster than light"),
            correctIndex = 1,
            hint = "Think of infinite acceleration spikes at start/stop of a linear ramp.",
            explanation = "Linear interpolation causes instantaneous velocity jumps (infinite acceleration) at endpoints; quintic polynomials enforce continuous position, velocity, and acceleration."
        ),
        QuizQuestion(
            id = "q_rob_7",
            prompt = "What does the Manipulator Jacobian matrix J relate in robotics?",
            typeLabel = "Concept",
            options = listOf("Battery voltage to weight", "Joint velocities (q̇) to end-effector linear/angular velocities (ẋ = J·q̇)", "Wheel radius to gear teeth", "Sensor noise to temperature"),
            correctIndex = 1,
            hint = "Partial derivatives of forward kinematics with respect to joint angles.",
            explanation = "The Jacobian maps joint velocity vectors to Cartesian end-effector velocity (ẋ = J·q̇) and static forces to joint torques (τ = Jᵀ·F)."
        ),
        QuizQuestion(
            id = "q_rob_8",
            prompt = "How many degrees of freedom (DOF) are needed for a rigid end-effector to reach arbitrary 3D position (x, y, z) AND arbitrary 3D orientation (roll, pitch, yaw)?",
            typeLabel = "Multiple Choice",
            options = listOf("3 DOF", "4 DOF", "6 DOF", "9 DOF"),
            correctIndex = 2,
            hint = "3 translational + 3 rotational dimensions.",
            explanation = "Full 3D pose control requires 6 independent DOF (3 position + 3 orientation)."
        ),
        QuizQuestion(
            id = "q_rob_9",
            prompt = "In a 3-DOF spatial arm with a horizontal yaw base (θ0) and two vertical pitching links (θ1, θ2), how does θ0 affect the end-effector's height Z?",
            typeLabel = "Concept",
            options = listOf("Increases Z linearly", "Does not change Z at all—it rotates the arm horizontally around the vertical axis", "Inverts Z", "Halves Z"),
            correctIndex = 1,
            hint = "Rotating around the vertical Z axis only changes X and Y.",
            explanation = "Base yaw θ0 rotates the planar radial reach r in the XY plane (x = r·cos θ0, y = r·sin θ0) while leaving vertical height Z untouched."
        ),
        QuizQuestion(
            id = "q_rob_10",
            prompt = "What are Denavit-Hartenberg (DH) parameters used for?",
            typeLabel = "Concept",
            options = listOf("Tuning PID gains", "A standardized 4-parameter convention to assign coordinate frames and compute 4×4 link transforms", "Choosing wire gauge", "Encrypting telemetry"),
            correctIndex = 1,
            hint = "Uses a, α, d, and θ for each joint-link pair.",
            explanation = "DH parameters provide a systematic minimal representation to build homogeneous transformation matrices along any serial robot chain."
        )
    )

    val robRos2: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_ros_1",
            prompt = "Which ROS 2 communication primitive is best suited for streaming 50 Hz IMU sensor readings?",
            typeLabel = "Multiple Choice",
            options = listOf("Service", "Topic (Publish/Subscribe)", "Parameter", "URDF"),
            correctIndex = 1,
            hint = "Continuous many-to-many data streams use asynchronous publish/subscribe.",
            explanation = "Topics allow multiple subscribers (EKF, RViz, logger) to consume high-frequency sensor data without blocking the publisher."
        ),
        QuizQuestion(
            id = "q_ros_2",
            prompt = "Which ROS 2 primitive is designed for long-running preemptable tasks like navigating a robot to a waypoint with continuous progress feedback?",
            typeLabel = "Multiple Choice",
            options = listOf("Topic", "Service", "Action", "Parameter"),
            correctIndex = 2,
            hint = "Supports Goal, Feedback, Result, and Cancellation.",
            explanation = "Actions handle asynchronous long-running tasks (such as Nav2 NavigateToPose) with live feedback and goal cancellation."
        ),
        QuizQuestion(
            id = "q_ros_3",
            prompt = "What is the role of TF2 in a ROS 2 robotics stack?",
            typeLabel = "Concept",
            options = listOf("Compiling C++ code", "Tracking and transforming 3D coordinate frames (map → odom → base_link → lidar) over time", "Flashing firmware", "Controlling battery charging"),
            correctIndex = 1,
            hint = "Transforms sensor points from LiDAR frame to robot base or map frame.",
            explanation = "TF2 maintains a time-indexed tree of 3D coordinate transforms so any node can convert points and poses between frames."
        ),
        QuizQuestion(
            id = "q_ros_4",
            prompt = "What standard message type is published on /cmd_vel to command a differential-drive mobile robot?",
            typeLabel = "Multiple Choice",
            options = listOf("sensor_msgs/LaserScan", "geometry_msgs/Twist", "std_msgs/Bool", "nav_msgs/OccupancyGrid"),
            correctIndex = 1,
            hint = "Contains linear (x, y, z) and angular (x, y, z) velocity vectors.",
            explanation = "geometry_msgs/Twist carries linear.x (forward m/s) and angular.z (yaw rad/s) velocity commands."
        ),
        QuizQuestion(
            id = "q_ros_5",
            prompt = "What does a URDF (Unified Robot Description Format) XML file define?",
            typeLabel = "Concept",
            options = listOf("Wi-Fi credentials", "Robot links, joints, visual/collision geometry, and inertial properties", "Battery chemistry", "PID gains only"),
            correctIndex = 1,
            hint = "Used by RViz, Gazebo, and robot_state_publisher.",
            explanation = "URDF models the kinematic tree, dimensions, joint limits, and inertia of a robot."
        ),
        QuizQuestion(
            id = "q_ros_6",
            prompt = "What underlying middleware standard handles decentralized peer-to-peer discovery and QoS in ROS 2?",
            typeLabel = "Concept",
            options = listOf("ROS Master XML-RPC", "DDS (Data Distribution Service)", "HTTP/1.0", "Bluetooth Classic"),
            correctIndex = 1,
            hint = "Eliminated the single-point-of-failure roscore master from ROS 1.",
            explanation = "ROS 2 runs over DDS, providing peer-to-peer discovery and configurable Quality of Service (QoS) profiles."
        ),
        QuizQuestion(
            id = "q_ros_7",
            prompt = "For high-frequency noisy sensor streams like camera frames or LiDAR scans over Wi-Fi, which QoS Reliability policy is usually preferred?",
            typeLabel = "Lab Practice",
            options = listOf("Best Effort (drop stale packets rather than delaying fresh frames)", "Infinite Retransmit", "Blocking Synchronous", "Manual ACK only"),
            correctIndex = 0,
            hint = "Old sensor data is worse than skipping one dropped packet.",
            explanation = "Best Effort QoS avoids head-of-line blocking and latency spikes from retransmitting stale frames."
        ),
        QuizQuestion(
            id = "q_ros_8",
            prompt = "If a differential-drive robot's left wheel speed is vL = 0.4 m/s and right wheel speed is vR = 0.4 m/s, what is its yaw rate ω?",
            typeLabel = "Numerical",
            options = listOf("0.0 rad/s (moves straight)", "0.4 rad/s", "0.8 rad/s", "−0.4 rad/s"),
            correctIndex = 0,
            hint = "ω = (vR − vL) / wheelbase.",
            explanation = "Equal wheel speeds give ω = (0.4 − 0.4) / L = 0 rad/s, driving straight forward at 0.4 m/s."
        ),
        QuizQuestion(
            id = "q_ros_9",
            prompt = "In a differential-drive robot with wheelbase L = 0.2 m, vR = +0.3 m/s and vL = −0.3 m/s. How does the robot move?",
            typeLabel = "Numerical",
            options = listOf("Forward at 0.3 m/s", "Spins in place counter-clockwise at 3.0 rad/s", "Moves backward", "Stands completely still"),
            correctIndex = 1,
            hint = "v = (vR + vL)/2 and ω = (vR − vL)/L.",
            explanation = "v = (0.3 − 0.3)/2 = 0 m/s; ω = (0.3 − (−0.3))/0.2 = 3.0 rad/s pure in-place rotation."
        ),
        QuizQuestion(
            id = "q_ros_10",
            prompt = "Which path-planning algorithm uses both path cost g(n) and an admissible heuristic h(n) to find optimal shortest grid paths faster than Dijkstra?",
            typeLabel = "Concept",
            options = listOf("Breadth-First Search only", "A* (A-Star) Search", "Random Walk", "Bubble Sort"),
            correctIndex = 1,
            hint = "Evaluates f(n) = g(n) + h(n).",
            explanation = "A* guides exploration toward the goal using heuristic h(n) while guaranteeing optimality when h(n) never overestimates true cost."
        )
    )

    val ctrlPid: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_pid_1",
            prompt = "Which PID term directly eliminates persistent steady-state error under constant load?",
            typeLabel = "Multiple Choice",
            options = listOf("Proportional (Kp)", "Integral (Ki)", "Derivative (Kd)", "Sampling period only"),
            correctIndex = 1,
            hint = "Which term integrates residual error over time?",
            explanation = "The Integral term continues accumulating control effort until the steady-state error reaches zero."
        ),
        QuizQuestion(
            id = "q_pid_2",
            prompt = "What happens if Proportional gain Kp is increased too aggressively in a closed-loop motor controller?",
            typeLabel = "Concept",
            options = listOf("Response becomes infinitely slow", "Large overshoot, sustained ringing, or instability", "Steady-state error becomes strictly zero", "Sensor noise vanishes"),
            correctIndex = 1,
            hint = "Excessive gain pushes closed-loop poles toward or past the imaginary axis.",
            explanation = "Too much Kp drives aggressive corrections that overshoot the setpoint and can trigger violent oscillation."
        ),
        QuizQuestion(
            id = "q_pid_3",
            prompt = "What is the primary physical effect of adding Derivative gain (Kd) to a PD/PID controller?",
            typeLabel = "Concept",
            options = listOf("Eliminates steady-state bias", "Adds virtual damping that predicts error trend and reduces overshoot", "Increases rise time to infinity", "Removes need for a sensor"),
            correctIndex = 1,
            hint = "Derivative responds to de/dt (how fast the error is closing).",
            explanation = "Kd applies braking action as the system rapidly approaches the setpoint, curbing overshoot and improving settling time."
        ),
        QuizQuestion(
            id = "q_pid_4",
            prompt = "What is 'integral windup' and how is it prevented?",
            typeLabel = "Circuit Fault",
            options = listOf("Motor shaft tangling; fixed by grease", "Unbounded integral accumulation while the actuator is saturated; prevented by clamping or back-calculation", "Clock drift; fixed by crystal", "ADC overflow only"),
            correctIndex = 1,
            hint = "Happens when PWM is already at 100% yet error remains non-zero.",
            explanation = "When output saturates, the integrator keeps growing huge, causing massive delayed overshoot; anti-windup clamps the integral accumulator."
        ),
        QuizQuestion(
            id = "q_pid_5",
            prompt = "Why can raw Derivative (Kd · de/dt) perform poorly on a noisy encoder or analog sensor?",
            typeLabel = "Lab Practice",
            options = listOf("Differentiation amplifies high-frequency measurement noise into jittery actuator spikes", "Derivatives only work on constant signals", "It slows down CPU division", "It ignores setpoint changes"),
            correctIndex = 0,
            hint = "Small fast noise divided by tiny dt yields huge spikes.",
            explanation = "Always apply a low-pass filter to the derivative term (or take derivative on measurement instead of error) to avoid noise amplification."
        ),
        QuizQuestion(
            id = "q_pid_6",
            prompt = "In a step response plot, what is 'Settling Time'?",
            typeLabel = "Waveform",
            options = listOf("Time until the output first moves", "Time for the output to enter and remain within a specified band (e.g., ±2%) of the final value", "Time to reach maximum peak", "Total simulation length"),
            correctIndex = 1,
            hint = "Measures how quickly oscillations die down to steady state.",
            explanation = "Settling time quantifies how long the system takes to stay permanently within ±2% (or ±5%) of the setpoint."
        ),
        QuizQuestion(
            id = "q_pid_7",
            prompt = "A control loop has setpoint 100 RPM and peaks at 115 RPM before settling at 100 RPM. What is the Percent Overshoot?",
            typeLabel = "Numerical",
            options = listOf("5%", "10%", "15%", "115%"),
            correctIndex = 2,
            hint = "%OS = ((Peak − Steady) / Steady) × 100%.",
            explanation = "%OS = ((115 − 100) / 100) × 100% = 15%."
        ),
        QuizQuestion(
            id = "q_pid_8",
            prompt = "A second-order system with damping ratio ζ = 1.0 is classified as:",
            typeLabel = "Concept",
            options = listOf("Undamped", "Underdamped", "Critically damped (fastest response without overshoot)", "Unstable"),
            correctIndex = 2,
            hint = "ζ < 1 rings; ζ = 1 sits right at the boundary; ζ > 1 is sluggish.",
            explanation = "A critically damped system (ζ = 1) converges as fast as possible without overshooting the setpoint."
        ),
        QuizQuestion(
            id = "q_pid_9",
            prompt = "In sensor fusion for a balancing robot IMU, why are an accelerometer and gyroscope combined with a Complementary or Kalman filter?",
            typeLabel = "Concept",
            options = listOf("To save pins", "Gyroscope is smooth short-term but drifts; accelerometer is noisy short-term but accurate long-term", "Accelerometers measure yaw directly", "Gyroscopes output battery voltage"),
            correctIndex = 1,
            hint = "Each sensor compensates for the exact weakness of the other.",
            explanation = "Fusing high-passed gyro integration with low-passed accelerometer tilt produces a responsive, drift-free angle estimate."
        ),
        QuizQuestion(
            id = "q_pid_10",
            prompt = "In the classic Ziegler-Nichols or manual tuning sequence, which gain should you tune FIRST while keeping the other two at zero?",
            typeLabel = "Lab Practice",
            options = listOf("Derivative (Kd)", "Integral (Ki)", "Proportional (Kp)", "All three randomly at once"),
            correctIndex = 2,
            hint = "Establish baseline responsiveness before fixing offset or damping.",
            explanation = "Start with Ki = 0 and Kd = 0, raise Kp until brisk response, then tune Ki for steady-state accuracy and Kd for damping."
        )
    )

    val pmEmTorque: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_phys_1",
            prompt = "When does a brushed DC motor draw its highest current?",
            typeLabel = "Multiple Choice",
            options = listOf("At maximum no-load RPM", "When stalled (0 RPM, zero Back-EMF)", "At 50% speed", "When disconnected"),
            correctIndex = 1,
            hint = "Check V = I·R + Ke·ω when ω = 0.",
            explanation = "At stall (ω = 0), Back-EMF is zero so I_stall = V / R_armature, drawing peak current."
        ),
        QuizQuestion(
            id = "q_phys_2",
            prompt = "A DC motor has armature resistance R = 2 Ω and runs from a 12 V supply. What is its stall current at 0 RPM?",
            typeLabel = "Numerical",
            options = listOf("2 A", "6 A", "12 A", "24 A"),
            correctIndex = 1,
            hint = "At stall, Back-EMF = 0 so I_stall = V / R.",
            explanation = "I_stall = 12 V / 2 Ω = 6.0 A."
        ),
        QuizQuestion(
            id = "q_phys_3",
            prompt = "A 6000 RPM motor drives a 30:1 reduction gearbox. What is the ideal output shaft speed?",
            typeLabel = "Numerical",
            options = listOf("100 RPM", "200 RPM", "300 RPM", "180,000 RPM"),
            correctIndex = 1,
            hint = "Divide input speed by gear ratio.",
            explanation = "6000 RPM / 30 = 200 RPM, while output torque multiplies by nearly 30× (times gear efficiency)."
        ),
        QuizQuestion(
            id = "q_phys_4",
            prompt = "A robot arm holds a 2 kg mass horizontally at distance L = 0.5 m from the shoulder joint (g ≈ 9.81 m/s²). What static holding torque is needed?",
            typeLabel = "Numerical",
            options = listOf("1.0 N·m", "4.9 N·m", "9.81 N·m", "19.6 N·m"),
            correctIndex = 2,
            hint = "Torque τ = Force × Lever Arm = (m · g) × L.",
            explanation = "F = 2 × 9.81 = 19.62 N; τ = 19.62 N × 0.5 m = 9.81 N·m."
        ),
        QuizQuestion(
            id = "q_phys_5",
            prompt = "What physical law explains why a spinning DC motor generates Back-EMF opposing its supply voltage?",
            typeLabel = "Concept",
            options = listOf("Ohm's Law", "Faraday's Law of Electromagnetic Induction & Lenz's Law", "Kirchhoff's Current Law", "Boyle's Law"),
            correctIndex = 1,
            hint = "Moving conductors cutting magnetic flux lines induce an opposing voltage.",
            explanation = "Faraday's law induces voltage proportional to angular speed (Ke·ω), and Lenz's law ensures it opposes the applied voltage."
        ),
        QuizQuestion(
            id = "q_phys_6",
            prompt = "A motor with torque constant Kt = 0.08 N·m/A draws 2.5 A. What electromagnetic torque does it generate?",
            typeLabel = "Numerical",
            options = listOf("0.032 N·m", "0.20 N·m", "0.80 N·m", "2.58 N·m"),
            correctIndex = 1,
            hint = "τ = Kt × I.",
            explanation = "τ = 0.08 × 2.5 = 0.20 N·m."
        ),
        QuizQuestion(
            id = "q_phys_7",
            prompt = "How is mechanical rotational power (in Watts) calculated from torque τ (N·m) and angular speed ω (rad/s)?",
            typeLabel = "Concept",
            options = listOf("P = τ / ω", "P = τ × ω", "P = τ + ω", "P = ½ · τ · ω²"),
            correctIndex = 1,
            hint = "Rotational analog of P = Force × Velocity.",
            explanation = "Mechanical power is P = τ × ω (Watts). At stall (ω = 0) and no-load (τ = 0), mechanical power output is zero; peak power occurs at half stall torque."
        ),
        QuizQuestion(
            id = "q_phys_8",
            prompt = "What happens to a mobile robot's acceleration if you double its rotational inertia or mass while keeping motor torque constant?",
            typeLabel = "Concept",
            options = listOf("Acceleration doubles", "Acceleration is cut in half", "Acceleration stays identical", "Top speed doubles"),
            correctIndex = 1,
            hint = "Apply Newton's second law for rotation: τ = I · α.",
            explanation = "Since α = τ / I, doubling inertia halves angular acceleration."
        ),
        QuizQuestion(
            id = "q_phys_9",
            prompt = "Why do robotics engineers select wheel motors with ~2× safety margin over calculated peak torque?",
            typeLabel = "Lab Practice",
            options = listOf("Motors run faster when oversized", "To cover gearbox friction, floor inclines, acceleration bursts, and prevent thermal stall", "To reduce voltage", "Because torque decreases linearly with voltage squared"),
            correctIndex = 1,
            hint = "Real-world mechanisms have gear losses, stiction, and dynamic loads.",
            explanation = "Real gearboxes lose 15–30% efficiency and ramps/acceleration demand extra torque; a 1.5–2× margin prevents overheating."
        ),
        QuizQuestion(
            id = "q_phys_10",
            prompt = "In an optical quadrature encoder rated at 1000 PPR (pulses per revolution), reading rising and falling edges on both channels A and B (4× decoding) yields:",
            typeLabel = "Numerical",
            options = listOf("250 counts/rev", "1000 counts/rev", "2000 counts/rev", "4000 counts/rev"),
            correctIndex = 3,
            hint = "Multiply PPR by 4 in 4× quadrature mode.",
            explanation = "4× quadrature decoding counts all 4 state transitions per cycle, yielding 4 × 1000 = 4000 counts/rev (0.09° resolution)."
        )
    )

    val pcbFoundations: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_pcb_1",
            prompt = "Where should a 100 nF ceramic decoupling capacitor be placed on a PCB?",
            typeLabel = "Multiple Choice",
            options = listOf("As close as possible to the IC's VCC and GND pins", "Next to the power jack only", "Only on analog circuits", "Anywhere on the board"),
            correctIndex = 0,
            hint = "Minimize trace inductance between capacitor and IC switching rails.",
            explanation = "Placing decoupling caps directly beside IC power pins supplies instantaneous switching current and suppresses rail droop/EMI."
        ),
        QuizQuestion(
            id = "q_pcb_2",
            prompt = "Why is a continuous, unbroken ground plane poured on the bottom/inner layer of a PCB?",
            typeLabel = "Concept",
            options = listOf("To make the board heavier", "Provides a low-impedance, low-inductance return path that reduces EMI and ground bounce", "To replace all signal traces", "To prevent solder from melting"),
            correctIndex = 1,
            hint = "High-frequency return currents flow directly underneath their signal traces.",
            explanation = "A solid ground plane minimizes loop area, lowers return inductance, shields noise, and helps spread heat."
        ),
        QuizQuestion(
            id = "q_pcb_3",
            prompt = "Which standard formula/chart is used to size PCB copper trace width for a given current and allowed temperature rise (ΔT)?",
            typeLabel = "Concept",
            options = listOf("USB 2.0 Spec", "IPC-2221 Trace Width Standard", "ASCII Table", "Nyquist Criterion"),
            correctIndex = 1,
            hint = "Relates current (A), copper weight (oz/ft²), and ΔT (°C).",
            explanation = "IPC-2221 specifies minimum external and internal trace cross-section so copper traces don't overheat under load."
        ),
        QuizQuestion(
            id = "q_pcb_4",
            prompt = "If you switch from 1 oz copper to 2 oz copper for the same current and temperature rise, how does the required trace width change?",
            typeLabel = "Concept",
            options = listOf("Must double in width", "Can be roughly half as wide (same cross-sectional area)", "Stays identical", "Becomes zero"),
            correctIndex = 1,
            hint = "Cross-sectional area = thickness × width.",
            explanation = "2 oz copper is twice as thick (~70 µm vs 35 µm), so half the width provides the same copper cross-section."
        ),
        QuizQuestion(
            id = "q_pcb_5",
            prompt = "What is the purpose of running DRC (Design Rule Check) before exporting Gerber files for manufacturing?",
            typeLabel = "Lab Practice",
            options = listOf("To simulate C++ firmware", "To catch spacing violations, narrow traces, unrouted airwires, acid traps, and drill clearance errors", "To paint the silkscreen", "To lower component cost automatically"),
            correctIndex = 1,
            hint = "Verifies your layout obeys your fab house's physical manufacturing tolerances.",
            explanation = "DRC guarantees copper-to-copper clearances, minimum trace/via sizes, and silkscreen-on-pad rules pass fabrication cleanly."
        ),
        QuizQuestion(
            id = "q_pcb_6",
            prompt = "Why are 45° chamfered corners preferred over sharp 90° right-angle bends on PCB signal traces?",
            typeLabel = "Concept",
            options = listOf("90° bends do not conduct DC", "45° corners reduce acid etching traps, save routing length, and reduce impedance discontinuity at high frequencies", "Fab houses refuse 45° corners", "45° bends increase resistance"),
            correctIndex = 1,
            hint = "Think of clean routing density and uniform trace width around bends.",
            explanation = "45° bends keep routing compact, avoid manufacturing acid pockets, and maintain more consistent trace width/impedance."
        ),
        QuizQuestion(
            id = "q_pcb_7",
            prompt = "What happens when a single via carrying 3 A of motor current is too small (e.g., 0.3 mm drill)?",
            typeLabel = "Circuit Fault",
            options = listOf("Acts as a heatsink", "Excessive resistance causes local overheating or via barrel burnout; use multiple parallel stitching vias", "Increases voltage", "Reduces EMI"),
            correctIndex = 1,
            hint = "Via plating is thin copper cylinder wall.",
            explanation = "A small via typically handles ~0.5–1 A safely; high-current layer transitions require multiple vias in parallel."
        ),
        QuizQuestion(
            id = "q_pcb_8",
            prompt = "What standard manufacturing file set do you upload to a PCB fabrication house to produce bare boards?",
            typeLabel = "Lab Practice",
            options = listOf("PDF and DOCX", "Gerber files (copper, soldermask, silkscreen, outline) + Excellon NC Drill file", "MP4 video", "Only .ino sketch"),
            correctIndex = 1,
            hint = "Each PCB layer is exported as a 2D vector photoplot file.",
            explanation = "Fabricators use RS-274X Gerber layer files plus Excellon drill files to etch copper, apply soldermask/silkscreen, and drill holes."
        ),
        QuizQuestion(
            id = "q_pcb_9",
            prompt = "According to the Nyquist-Shannon Sampling Theorem, what is the minimum ADC sampling rate required to capture a 5 kHz signal without aliasing?",
            typeLabel = "Numerical",
            options = listOf("2.5 kHz", "5 kHz", "At least 10 kHz (f_sample ≥ 2 × f_max)", "50 Hz"),
            correctIndex = 2,
            hint = "Sample strictly above twice the highest signal frequency component.",
            explanation = "Nyquist requires f_sample ≥ 2 × f_max = 10 kHz (in practice, 5–10× f_max plus an RC anti-aliasing filter is ideal)."
        ),
        QuizQuestion(
            id = "q_pcb_10",
            prompt = "Why should a high-current DC motor driver power loop be kept short and physically separated from sensitive analog sensor traces?",
            typeLabel = "Lab Practice",
            options = listOf("To make the PCB look symmetrical", "Rapid motor PWM switching currents radiate magnetic/ground noise that corrupts low-level analog readings", "Analog sensors cannot share a PCB", "Short power loops increase voltage drop"),
            correctIndex = 1,
            hint = "High di/dt loops act as magnetic loop antennas and induce ground bounce.",
            explanation = "Tight power/switching loops minimize radiated EMI and keep noisy motor return currents out of the quiet analog ground region."
        )
    )
}
