package com.example.robobench.data.local

import kotlinx.coroutines.flow.Flow
import kotlin.math.roundToInt

class RoboBenchRepository(private val dao: RoboBenchDao) {
    val projects: Flow<List<ProjectEntity>> = dao.observeProjects()
    val circuits: Flow<List<SavedCircuitEntity>> = dao.observeCircuits()
    val lessonProgress: Flow<List<LessonProgressEntity>> = dao.observeLessonProgress()
    val flashcards: Flow<List<FlashcardEntity>> = dao.observeFlashcards()
    val roadmaps: Flow<List<RoadmapEntity>> = dao.observeRoadmaps()
    val userStats: Flow<UserStatsEntity?> = dao.observeUserStats()
    val codeSnippets: Flow<List<CodeSnippetEntity>> = dao.observeCodeSnippets()

    fun observeProject(id: Long): Flow<ProjectEntity?> = dao.observeProject(id)

    suspend fun ensureSeeded() {
        if (dao.getUserStatsOnce() == null) {
            dao.upsertUserStats(UserStatsEntity())
        }
        if (dao.flashcardCount() == 0) {
            val now = System.currentTimeMillis()
            listOf(
                FlashcardEntity(
                    deckName = "Electrical Fundamentals",
                    front = "Ohm's Law relationship between Voltage, Current, and Resistance",
                    back = "Voltage across an ideal ohmic conductor equals current multiplied by resistance.",
                    formula = "V = I × R",
                    nextReviewAt = now
                ),
                FlashcardEntity(
                    deckName = "Circuit Analysis",
                    front = "RC Circuit Time Constant (τ)",
                    back = "Time required to charge a capacitor to 63.2% of supply voltage through series resistance R.",
                    formula = "τ = R × C",
                    nextReviewAt = now
                ),
                FlashcardEntity(
                    deckName = "Analog Electronics",
                    front = "Non-Inverting Operational Amplifier Closed-Loop Voltage Gain",
                    back = "Always greater than or equal to 1; output stays in phase with the non-inverting input.",
                    formula = "Av = 1 + (Rf / Rin)",
                    nextReviewAt = now
                ),
                FlashcardEntity(
                    deckName = "Embedded Systems",
                    front = "PWM Duty Cycle Formula",
                    back = "Percentage of one full signal period where the digital output stays HIGH.",
                    formula = "D = (Ton / Tperiod) × 100%",
                    nextReviewAt = now
                ),
                FlashcardEntity(
                    deckName = "Robotics & Control",
                    front = "2-Link Planar Manipulator Forward Kinematics (X position)",
                    back = "End-effector horizontal coordinate computed from link lengths L1, L2 and joint angles θ1, θ2.",
                    formula = "x = L1·cos(θ1) + L2·cos(θ1 + θ2)",
                    nextReviewAt = now
                ),
                FlashcardEntity(
                    deckName = "Control Systems",
                    front = "PID Controller Time-Domain Law",
                    back = "Combines proportional reaction to present error, integral correction of past bias, and derivative damping.",
                    formula = "u(t) = Kp·e(t) + Ki·∫e(t)dt + Kd·de(t)/dt",
                    nextReviewAt = now
                )
            ).forEach { dao.upsertFlashcard(it) }
        }
        if (dao.roadmapCount() == 0) {
            dao.upsertRoadmap(
                RoadmapEntity(
                    goalTitle = "Master PWM DC Motor Control",
                    description = "Complete workflow from electrical basics to PID motor speed regulation.",
                    stepsSerialized = listOf(
                        "done|Learn Ohm's Law & Power|lesson/ee_ohms_law",
                        "todo|Understand PWM & Duty Cycle|lesson/emb_pwm",
                        "todo|Explore DC Motor & L298N Driver|module/dc_motor",
                        "todo|Calculate PWM & Motor Parameters|calculator/pwm_timer",
                        "todo|Simulate PWM Motor Control Project|project_sim/pwm_dc_motor",
                        "todo|Tune DC Motor Speed in PID Lab|control_lab"
                    ).joinToString(";;")
                )
            )
            dao.upsertRoadmap(
                RoadmapEntity(
                    goalTitle = "Build an Autonomous Mobile Robot",
                    description = "Sensors, differential-drive kinematics, A* planning, and STM32/ESP32 control.",
                    stepsSerialized = listOf(
                        "todo|Ultrasonic HC-SR04 Time-of-Flight|module/hc_sr04",
                        "todo|Differential Drive Odometry|robotics_lab",
                        "todo|A* & RRT Obstacle Path Planning|robotics_lab",
                        "todo|I2C & MPU6050 IMU Sensor Fusion|embedded_lab",
                        "todo|ROS 2 Nodes, Topics & URDF|lesson/rob_ros2"
                    ).joinToString(";;")
                )
            )
        }
        if (dao.projectCount() == 0) {
            dao.upsertProject(
                ProjectEntity(
                    title = "PWM DC Motor Speed Controller",
                    description = "Variable-speed 12V DC motor workbench controller driven by Arduino Uno PWM and L298N H-bridge.",
                    objectives = "Regulate motor RPM smoothly from 0 to 100% duty cycle with flyback protection and tachometer feedback.",
                    componentsSummary = "Arduino Uno, L298N Dual H-Bridge, 12V DC Geared Motor, 10kΩ Potentiometer, 12V 2A Power Supply",
                    estimatedCostUsd = 28.50,
                    pinAssignments = "D9 (PWM) -> L298N ENA\nD8 -> L298N IN1\nD7 -> L298N IN2\nA0 -> 10kΩ Pot Wiper\nGND -> Common Ground Rail",
                    codeContent = """// Arduino PWM DC Motor Control
const int PIN_ENA = 9;
const int PIN_IN1 = 8;
const int PIN_IN2 = 7;
const int PIN_POT = A0;

void setup() {
  pinMode(PIN_ENA, OUTPUT);
  pinMode(PIN_IN1, OUTPUT);
  pinMode(PIN_IN2, OUTPUT);
  digitalWrite(PIN_IN1, HIGH);
  digitalWrite(PIN_IN2, LOW);
}

void loop() {
  int raw = analogRead(PIN_POT);
  int duty = map(raw, 0, 1023, 0, 255);
  analogWrite(PIN_ENA, duty);
  delay(20);
}""",
                    calculationsLog = "Supply: 12.0 V | L298N Vdrop ≈ 2.0 V -> Motor Vmax = 10.0 V\nPWM Freq (Timer1) = 490 Hz | Stall Current = 1.4 A (< 2A L298N channel limit)",
                    simulationNotes = "Verified linear speed curve from 25% to 100% duty cycle; deadband below 18% due to static brush friction.",
                    debuggingHistory = "v1: Motor stuttered -> Linked Arduino GND to 12V battery GND to establish common logic reference.",
                    checklistSerialized = "done|Select L298N and verify 2A limit;;done|Map PWM pin D9 and common GND;;todo|Add optical encoder for closed-loop PID"
                )
            )
        }
        if (dao.circuitCount() == 0) {
            dao.upsertCircuit(
                SavedCircuitEntity(
                    name = "5V LED Current Limiter Starter",
                    viewMode = "SCHEMATIC",
                    componentsJson = "v1|DC_SOURCE|V1|5.0|120|220;;r1|RESISTOR|R1|220.0|300|140;;led1|LED|D1|2.0|480|220;;gnd1|GROUND|GND|0.0|300|320",
                    wiresJson = "v1:POS->r1:A|POWER;;r1:B->led1:ANODE|ANALOG;;led1:CATHODE->gnd1:GND|GROUND;;v1:NEG->gnd1:GND|GROUND",
                    validationSummary = "Nominal: 13.6 mA through LED D1 (within 20 mA safe rating)."
                )
            )
        }
    }

    suspend fun getProjectsOnce(): List<ProjectEntity> = dao.getProjectsOnce()

    suspend fun appendCalculationToProject(
        projectId: Long?,
        formattedEntry: String
    ): Pair<Long, String> {
        val target = (projectId?.let { dao.getProjectByIdOnce(it) })
            ?: dao.getProjectsOnce().firstOrNull()
        return if (target != null) {
            val updatedLog = if (target.calculationsLog.isBlank()) {
                formattedEntry
            } else {
                "${target.calculationsLog}\n\n$formattedEntry"
            }
            dao.upsertProject(target.copy(calculationsLog = updatedLog, updatedAt = System.currentTimeMillis()))
            target.id to target.title
        } else {
            val fresh = ProjectEntity(
                title = "Electronics Workbench",
                description = "Saved calculations and circuit design notes from Electronics Lab.",
                objectives = "Track component sizing and bench measurements.",
                componentsSummary = "Resistors, Capacitors, LEDs, Power Supply",
                estimatedCostUsd = 15.0,
                pinAssignments = "VCC -> +5V | GND -> Common Ground",
                codeContent = "// Add firmware notes here",
                calculationsLog = formattedEntry,
                simulationNotes = "Created automatically when saving from Electronics Lab.",
                debuggingHistory = "",
                checklistSerialized = "todo|Verify calculated component values"
            )
            val newId = dao.upsertProject(fresh)
            newId to fresh.title
        }
    }

    suspend fun saveProject(project: ProjectEntity): Long = dao.upsertProject(project.copy(updatedAt = System.currentTimeMillis()))

    suspend fun duplicateProject(project: ProjectEntity): Long = dao.upsertProject(
        project.copy(
            id = 0L,
            title = "${project.title} (v${project.versionNumber + 1})",
            versionNumber = project.versionNumber + 1,
            updatedAt = System.currentTimeMillis()
        )
    )

    suspend fun deleteProject(id: Long) = dao.deleteProject(id)

    suspend fun saveCircuit(circuit: SavedCircuitEntity): Long = dao.upsertCircuit(circuit.copy(updatedAt = System.currentTimeMillis()))
    suspend fun deleteCircuit(id: Long) = dao.deleteCircuit(id)

    suspend fun recordLessonProgress(lessonId: String, subjectId: String, completed: Boolean, quizScore: Int) {
        dao.upsertLessonProgress(
            LessonProgressEntity(
                lessonId = lessonId,
                subjectId = subjectId,
                completed = completed,
                bestQuizScorePercent = quizScore,
                timeSpentMinutes = 5
            )
        )
        addXp(if (completed) 40 else 15, incrementQuiz = quizScore > 0)
    }

    suspend fun reviewFlashcard(card: FlashcardEntity, quality: Int) {
        // SM-2 spaced repetition algorithm (quality 0..5)
        val q = quality.coerceIn(0, 5)
        val newReps = if (q < 3) 0 else card.repetitions + 1
        val newInterval = when {
            q < 3 -> 1
            newReps == 1 -> 1
            newReps == 2 -> 6
            else -> (card.intervalDays * card.easeFactor).roundToInt().coerceAtLeast(1)
        }
        val newEase = (card.easeFactor + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))).coerceAtLeast(1.3)
        val nextDue = System.currentTimeMillis() + newInterval * 86_400_000L
        dao.updateFlashcard(
            card.copy(
                repetitions = newReps,
                intervalDays = newInterval,
                easeFactor = newEase,
                nextReviewAt = nextDue
            )
        )
        addXp(10)
    }

    suspend fun saveFlashcard(card: FlashcardEntity): Long = dao.upsertFlashcard(card)
    suspend fun deleteFlashcard(id: Long) = dao.deleteFlashcard(id)

    suspend fun saveRoadmap(roadmap: RoadmapEntity): Long = dao.upsertRoadmap(roadmap.copy(updatedAt = System.currentTimeMillis()))
    suspend fun deleteRoadmap(id: Long) = dao.deleteRoadmap(id)

    suspend fun saveCodeSnippet(snippet: CodeSnippetEntity): Long = dao.upsertCodeSnippet(snippet.copy(updatedAt = System.currentTimeMillis()))
    suspend fun deleteCodeSnippet(id: Long) = dao.deleteCodeSnippet(id)

    suspend fun addXp(delta: Int, incrementQuiz: Boolean = false, incrementSim: Boolean = false) {
        val current = dao.getUserStatsOnce() ?: UserStatsEntity()
        val today = System.currentTimeMillis() / 86_400_000L
        // Non-punitive streak: only increments on a new active day, never destroys past XP/progress
        val updatedStreak = when {
            today == current.lastActiveDayEpoch -> current.streakDays
            today == current.lastActiveDayEpoch + 1L -> current.streakDays + 1
            else -> current.streakDays.coerceAtLeast(1)
        }
        dao.upsertUserStats(
            current.copy(
                totalXp = current.totalXp + delta,
                streakDays = updatedStreak,
                todayMinutes = current.todayMinutes + 2,
                quizzesSolved = current.quizzesSolved + if (incrementQuiz) 1 else 0,
                simulationsRun = current.simulationsRun + if (incrementSim) 1 else 0,
                lastActiveDayEpoch = today
            )
        )
    }
}
