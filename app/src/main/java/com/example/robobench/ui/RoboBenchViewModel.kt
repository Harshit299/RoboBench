package com.example.robobench.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.robobench.data.ai.AiAssistantMode
import com.example.robobench.data.ai.AiChatMessage
import com.example.robobench.data.ai.EngineeringAiRepository
import com.example.robobench.data.ai.LocalPlaceholderAiRepository
import com.example.robobench.data.local.AppMode
import com.example.robobench.data.local.CodeSnippetEntity
import com.example.robobench.data.local.FlashcardEntity
import com.example.robobench.data.local.LessonProgressEntity
import com.example.robobench.data.local.ProjectEntity
import com.example.robobench.data.local.RoadmapEntity
import com.example.robobench.data.local.RoboBenchDatabase
import com.example.robobench.data.local.RoboBenchRepository
import com.example.robobench.data.local.SavedCircuitEntity
import com.example.robobench.data.local.UserPreferences
import com.example.robobench.data.local.UserPreferencesRepository
import com.example.robobench.data.local.UserStatsEntity
import com.example.robobench.domain.engine.CircuitComponentType
import com.example.robobench.domain.engine.CircuitEngine
import com.example.robobench.domain.engine.CircuitWire
import com.example.robobench.domain.engine.ControlEngine
import com.example.robobench.domain.engine.ControlPlantType
import com.example.robobench.domain.engine.GridCell
import com.example.robobench.domain.engine.PathAlgorithm
import com.example.robobench.domain.engine.PlacedComponent
import com.example.robobench.domain.engine.SimulationResult
import com.example.robobench.domain.engine.WireSignalKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CircuitViewMode(val label: String) {
    SCHEMATIC("Schematic"),
    BREADBOARD("Breadboard"),
    MODULE("Module")
}

data class CircuitBuilderState(
    val circuitName: String = "LED Limiter Workbench",
    val viewMode: CircuitViewMode = CircuitViewMode.SCHEMATIC,
    val components: List<PlacedComponent> = listOf(
        PlacedComponent("v1", CircuitComponentType.DC_SOURCE, "V1", 5.0, 0.18f, 0.45f),
        PlacedComponent("r1", CircuitComponentType.RESISTOR, "R1", 220.0, 0.48f, 0.28f),
        PlacedComponent("led1", CircuitComponentType.LED, "D1", 2.0, 0.78f, 0.45f),
        PlacedComponent("gnd1", CircuitComponentType.GROUND, "GND", 0.0, 0.48f, 0.76f)
    ),
    val wires: List<CircuitWire> = listOf(
        CircuitWire("w1", "v1", "POS", "r1", "A", WireSignalKind.POWER),
        CircuitWire("w2", "r1", "B", "led1", "ANODE", WireSignalKind.ANALOG),
        CircuitWire("w3", "led1", "CATHODE", "gnd1", "GND", WireSignalKind.GROUND),
        CircuitWire("w4", "v1", "NEG", "gnd1", "GND", WireSignalKind.GROUND)
    ),
    val selectedComponentId: String? = "r1",
    val pendingWireFrom: Pair<String, String>? = null, // compId to pin
    val selectedProbeNode: String? = null, // "compId:pin" for oscilloscope CH1 probe
    val simulationRunCount: Int = 0,
    val simulationResult: SimulationResult? = null
)

data class PidUiState(
    val plant: ControlPlantType = ControlPlantType.DC_MOTOR_SPEED,
    val kp: Float = ControlPlantType.DC_MOTOR_SPEED.defaultKp.toFloat(),
    val ki: Float = ControlPlantType.DC_MOTOR_SPEED.defaultKi.toFloat(),
    val kd: Float = ControlPlantType.DC_MOTOR_SPEED.defaultKd.toFloat(),
    val setpoint: Float = ControlPlantType.DC_MOTOR_SPEED.defaultSetpoint.toFloat(),
    val kalmanQ: Float = 1.2f,
    val kalmanR: Float = 4.0f
)

data class RoboticsUiState(
    val l1: Float = 1.2f,
    val l2: Float = 0.9f,
    val theta1Deg: Float = 35f,
    val theta2Deg: Float = 45f,
    val leftRpm: Float = 75f,
    val rightRpm: Float = 55f,
    val wheelRadiusCm: Float = 3.25f,
    val wheelBaseCm: Float = 18.0f,
    val gridRows: Int = 8,
    val gridCols: Int = 10,
    val cellSizeLevel: Int = 3, // 1 = Smallest (12x15) .. 5 = Largest (5x6)
    val startCell: GridCell = GridCell(1, 1),
    val goalCell: GridCell = GridCell(6, 8),
    val obstacles: Set<GridCell> = setOf(
        GridCell(2, 4), GridCell(3, 4), GridCell(4, 4), GridCell(5, 4),
        GridCell(4, 6), GridCell(5, 6), GridCell(1, 6), GridCell(2, 6)
    ),
    val pathAlgorithm: PathAlgorithm = PathAlgorithm.A_STAR
)

data class AiUiState(
    val mode: AiAssistantMode = AiAssistantMode.LEARNING,
    val activeContext: String = "RoboBench Workbench",
    val isLoading: Boolean = false,
    val messages: List<AiChatMessage> = listOf(
        AiChatMessage(
            id = 1L,
            isUser = false,
            mode = AiAssistantMode.LEARNING,
            content = "Welcome to the RoboBench Engineering Assistant. Select a specialist mode above and ask about circuits, Ohm's law, STM32/ESP32 peripherals, kinematics, PID tuning, or firmware debugging.",
            isPlaceholderResponse = true
        )
    )
)

class RoboBenchViewModel(application: Application) : AndroidViewModel(application) {
    private val db = RoboBenchDatabase.getInstance(application)
    private val repository = RoboBenchRepository(db.dao())
    private val prefsRepo = UserPreferencesRepository(application)
    val aiRepository: EngineeringAiRepository = LocalPlaceholderAiRepository()

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences()
    )
    val projects: StateFlow<List<ProjectEntity>> = repository.projects.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )
    private val _selectedWorkspaceProjectId = MutableStateFlow<Long?>(null)
    val selectedWorkspaceProjectId: StateFlow<Long?> = _selectedWorkspaceProjectId.asStateFlow()

    fun selectWorkspaceProject(projectId: Long?) {
        _selectedWorkspaceProjectId.value = projectId
    }
    val savedCircuits: StateFlow<List<SavedCircuitEntity>> = repository.circuits.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val lessonProgress: StateFlow<List<LessonProgressEntity>> = repository.lessonProgress.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val flashcards: StateFlow<List<FlashcardEntity>> = repository.flashcards.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val roadmaps: StateFlow<List<RoadmapEntity>> = repository.roadmaps.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val userStats: StateFlow<UserStatsEntity> = repository.userStats.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), UserStatsEntity()
    ).let { flow ->
        val mapped = MutableStateFlow(UserStatsEntity())
        viewModelScope.launch {
            flow.collect { if (it != null) mapped.value = it }
        }
        mapped.asStateFlow()
    }
    val codeSnippets: StateFlow<List<CodeSnippetEntity>> = repository.codeSnippets.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Preserved state across Back Navigation & Mode Switches
    private val _calcInputs = MutableStateFlow<Map<String, String>>(
        mapOf(
            "ohm_v" to "5.0", "ohm_i" to "", "ohm_r" to "220",
            "led_vs" to "5.0", "led_vf" to "2.0", "led_ma" to "15",
            "div_vin" to "5.0", "div_r1" to "1000", "div_r2" to "2000",
            "sp_r1" to "1000", "sp_r2" to "2200",
            "rc_r" to "10000", "rc_c" to "100", "rc_v" to "5.0",
            "bat_mah" to "2200", "bat_ma" to "350", "bat_vin" to "12.0", "bat_vout" to "5.0",
            "rlc_r" to "100", "rlc_l" to "10", "rlc_c" to "10", "rlc_f" to "500",
            "op_rin" to "10000", "op_rf" to "40000", "op_vin" to "0.5",
            "t555_r1" to "1000", "t555_r2" to "10000", "t555_c" to "10",
            "num_in" to "0x68",
            "adc_raw" to "2048", "adc_bits" to "12", "adc_vref" to "3.3",
            "pwm_clk" to "72", "pwm_psc" to "72", "pwm_arr" to "999", "pwm_duty" to "60",
            "enc_pps" to "1200", "enc_ppr" to "20", "enc_gear" to "30",
            "pcb_i" to "2.5", "pcb_dt" to "10", "pcb_oz" to "1.0"
        )
    )
    val calcInputs: StateFlow<Map<String, String>> = _calcInputs.asStateFlow()

    private val _circuitState = MutableStateFlow(CircuitBuilderState())
    val circuitState: StateFlow<CircuitBuilderState> = _circuitState.asStateFlow()

    private val _simParams = MutableStateFlow<Map<String, Map<String, Float>>>(emptyMap())
    val simParams: StateFlow<Map<String, Map<String, Float>>> = _simParams.asStateFlow()

    private val _pidState = MutableStateFlow(PidUiState())
    val pidState: StateFlow<PidUiState> = _pidState.asStateFlow()

    private val _roboticsState = MutableStateFlow(RoboticsUiState())
    val roboticsState: StateFlow<RoboticsUiState> = _roboticsState.asStateFlow()

    private val _aiState = MutableStateFlow(AiUiState())
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _sensorCsvData = MutableStateFlow(
        listOf(
            listOf(0.0, 22.1, 0.2),
            listOf(1.0, 22.8, 1.5),
            listOf(2.0, 24.5, 4.1),
            listOf(3.0, 27.0, 8.3),
            listOf(4.0, 29.4, 11.9),
            listOf(5.0, 31.2, 13.6),
            listOf(6.0, 32.0, 14.0),
            listOf(7.0, 31.7, 13.4)
        )
    )
    val sensorCsvData: StateFlow<List<List<Double>>> = _sensorCsvData.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            runCircuitSimulation()
        }
    }

    // Preferences
    fun setDarkTheme(isDark: Boolean) = viewModelScope.launch { prefsRepo.setDarkTheme(isDark) }
    fun setAppMode(mode: AppMode) = viewModelScope.launch { prefsRepo.setAppMode(mode) }
    fun setTtsSpeed(speed: Float) = viewModelScope.launch { prefsRepo.setTtsSpeed(speed) }

    // Calculator preserved inputs
    fun updateCalcInput(key: String, value: String) {
        _calcInputs.update { it + (key to value) }
    }

    fun pinCalculationToLatestProject(
        summaryLine: String,
        targetProjectId: Long? = _selectedWorkspaceProjectId.value,
        onSaved: (String) -> Unit = {}
    ) = viewModelScope.launch {
        val stamp = java.text.SimpleDateFormat("dd MMM HH:mm", java.util.Locale.getDefault())
            .format(java.util.Date())
        val entry = "$stamp · $summaryLine"
        val (savedId, savedTitle) = repository.appendCalculationToProject(targetProjectId, entry)
        _selectedWorkspaceProjectId.value = savedId
        onSaved(savedTitle)
    }

    // Learning & Flashcards & Roadmaps
    fun recordLessonCompletion(lessonId: String, subjectId: String, quizScore: Int) = viewModelScope.launch {
        repository.recordLessonProgress(lessonId, subjectId, true, quizScore)
    }

    fun reviewFlashcard(card: FlashcardEntity, quality: Int) = viewModelScope.launch {
        repository.reviewFlashcard(card, quality)
    }

    fun addFlashcard(deck: String, front: String, back: String, formula: String) = viewModelScope.launch {
        repository.saveFlashcard(FlashcardEntity(deckName = deck, front = front, back = back, formula = formula))
    }

    fun deleteFlashcard(id: Long) = viewModelScope.launch { repository.deleteFlashcard(id) }

    fun toggleRoadmapStep(roadmap: RoadmapEntity, stepIndex: Int) = viewModelScope.launch {
        val parts = roadmap.stepsSerialized.split(";;").filter { it.isNotBlank() }.toMutableList()
        if (stepIndex in parts.indices) {
            val tokens = parts[stepIndex].split("|")
            if (tokens.size >= 3) {
                val toggled = if (tokens[0] == "done") "todo" else "done"
                parts[stepIndex] = "$toggled|${tokens[1]}|${tokens[2]}"
                repository.saveRoadmap(roadmap.copy(stepsSerialized = parts.joinToString(";;")))
                if (toggled == "done") repository.addXp(25)
            }
        }
    }

    fun createCustomRoadmap(goal: String, desc: String, steps: List<Pair<String, String>>) = viewModelScope.launch {
        val serialized = steps.joinToString(";;") { (title, route) -> "todo|$title|$route" }
        repository.saveRoadmap(RoadmapEntity(goalTitle = goal, description = desc, stepsSerialized = serialized))
    }

    // Circuit Builder mutations
    fun setCircuitViewMode(mode: CircuitViewMode) {
        _circuitState.update { it.copy(viewMode = mode) }
    }

    fun updateCircuitName(name: String) {
        _circuitState.update { it.copy(circuitName = name) }
    }

    fun addCircuitComponent(type: CircuitComponentType) {
        _circuitState.update { s ->
            val idx = s.components.count { it.type == type } + 1
            val id = "${type.defaultPrefix.lowercase()}_${System.currentTimeMillis() % 10000}"
            val comp = PlacedComponent(
                id = id,
                type = type,
                label = "${type.defaultPrefix}$idx",
                value = type.defaultValue,
                x = (0.22f + ((s.components.size * 0.17f) % 0.58f)),
                y = (0.25f + ((s.components.size * 0.19f) % 0.52f))
            )
            s.copy(components = s.components + comp, selectedComponentId = id)
        }
        runCircuitSimulation()
    }

    fun selectCircuitComponent(id: String?) {
        _circuitState.update { it.copy(selectedComponentId = id) }
    }

    fun moveCircuitComponent(id: String, dxFraction: Float, dyFraction: Float) {
        _circuitState.update { s ->
            s.copy(components = s.components.map {
                if (it.id == id) it.copy(
                    x = (it.x + dxFraction).coerceIn(0.08f, 0.92f),
                    y = (it.y + dyFraction).coerceIn(0.10f, 0.88f)
                ) else it
            })
        }
    }

    fun updateSelectedComponentValue(newValue: Double) {
        _circuitState.update { s ->
            val id = s.selectedComponentId ?: return@update s
            s.copy(components = s.components.map { if (it.id == id) it.copy(value = newValue) else it })
        }
        runCircuitSimulation()
    }

    fun rotateSelectedComponent() {
        _circuitState.update { s ->
            val id = s.selectedComponentId ?: return@update s
            s.copy(components = s.components.map { if (it.id == id) it.copy(rotationDeg = (it.rotationDeg + 90) % 360) else it })
        }
    }

    fun duplicateSelectedComponent() {
        _circuitState.update { s ->
            val orig = s.components.firstOrNull { it.id == s.selectedComponentId } ?: return@update s
            val copyId = "${orig.type.defaultPrefix.lowercase()}_${System.currentTimeMillis() % 10000}"
            val copy = orig.copy(
                id = copyId,
                label = "${orig.label}_2",
                x = (orig.x + 0.08f).coerceAtMost(0.9f),
                y = (orig.y + 0.08f).coerceAtMost(0.86f)
            )
            s.copy(components = s.components + copy, selectedComponentId = copyId)
        }
        runCircuitSimulation()
    }

    fun deleteSelectedComponent() {
        _circuitState.update { s ->
            val id = s.selectedComponentId ?: return@update s
            s.copy(
                components = s.components.filterNot { it.id == id },
                wires = s.wires.filterNot { it.fromCompId == id || it.toCompId == id },
                selectedComponentId = null,
                pendingWireFrom = if (s.pendingWireFrom?.first == id) null else s.pendingWireFrom
            )
        }
        runCircuitSimulation()
    }

    private var wireSeqCounter: Int = 100

    fun clearPendingWire() {
        _circuitState.update { it.copy(pendingWireFrom = null) }
    }

    fun connectWire(fromCompId: String, fromPin: String, toCompId: String, toPin: String): Boolean {
        if (fromCompId == toCompId && fromPin == toPin) {
            _circuitState.update { it.copy(pendingWireFrom = null) }
            return false
        }
        val existing = _circuitState.value.wires.any { w ->
            (w.fromCompId == fromCompId && w.fromPin == fromPin && w.toCompId == toCompId && w.toPin == toPin) ||
                (w.fromCompId == toCompId && w.fromPin == toPin && w.toCompId == fromCompId && w.toPin == fromPin)
        }
        if (existing) {
            _circuitState.update { it.copy(pendingWireFrom = null) }
            return false
        }
        val kind = when {
            toPin.contains("GND") || fromPin.contains("GND") -> WireSignalKind.GROUND
            toPin.contains("5V") || toPin.contains("3V3") || toPin == "POS" || fromPin == "POS" || fromPin.contains("5V") || fromPin.contains("3V3") -> WireSignalKind.POWER
            toPin.contains("PWM") || toPin.contains("TRIG") || toPin.contains("ECHO") || fromPin.contains("PWM") || fromPin.contains("TRIG") || fromPin.contains("ECHO") -> WireSignalKind.DIGITAL
            else -> WireSignalKind.ANALOG
        }
        wireSeqCounter += 1
        val wire = CircuitWire(
            id = "w_${System.currentTimeMillis() % 100000}_$wireSeqCounter",
            fromCompId = fromCompId,
            fromPin = fromPin,
            toCompId = toCompId,
            toPin = toPin,
            signalKind = kind
        )
        _circuitState.update { it.copy(wires = it.wires + wire, pendingWireFrom = null) }
        runCircuitSimulation()
        return true
    }

    fun tapPinForWiring(compId: String, pin: String) {
        val current = _circuitState.value.pendingWireFrom
        if (current == null) {
            _circuitState.update { it.copy(pendingWireFrom = compId to pin) }
        } else if (current.first == compId && current.second == pin) {
            _circuitState.update { it.copy(pendingWireFrom = null) }
        } else {
            connectWire(current.first, current.second, compId, pin)
        }
    }

    fun deleteWire(wireId: String) {
        _circuitState.update { it.copy(wires = it.wires.filterNot { w -> w.id == wireId }) }
        runCircuitSimulation()
    }

    fun selectCircuitProbeNode(pinKey: String?) {
        _circuitState.update { it.copy(selectedProbeNode = pinKey) }
        runCircuitSimulation()
    }

    fun runCircuitSimulation() {
        val s = _circuitState.value
        val result = CircuitEngine.validateAndSimulate(s.components, s.wires, s.selectedProbeNode)
        _circuitState.update {
            it.copy(
                simulationResult = result,
                simulationRunCount = it.simulationRunCount + 1
            )
        }
        viewModelScope.launch { repository.addXp(5, incrementSim = true) }
    }

    fun saveCurrentCircuitToRoom() = viewModelScope.launch {
        val s = _circuitState.value
        val compsSer = s.components.joinToString(";;") { c ->
            "${c.id}|${c.type.name}|${c.label}|${c.value}|${(c.x * 1000).toInt()}|${(c.y * 1000).toInt()}"
        }
        val wiresSer = s.wires.joinToString(";;") { w ->
            "${w.fromCompId}:${w.fromPin}->${w.toCompId}:${w.toPin}|${w.signalKind.name}"
        }
        repository.saveCircuit(
            SavedCircuitEntity(
                name = s.circuitName.ifBlank { "Untitled Circuit" },
                viewMode = s.viewMode.name,
                componentsJson = compsSer,
                wiresJson = wiresSer,
                validationSummary = s.simulationResult?.summary ?: "Saved"
            )
        )
    }

    fun loadSavedCircuit(entity: SavedCircuitEntity) {
        val comps = entity.componentsJson.split(";;").mapNotNull { row ->
            val p = row.split("|")
            if (p.size < 6) return@mapNotNull null
            val type = runCatching { CircuitComponentType.valueOf(p[1]) }.getOrNull() ?: return@mapNotNull null
            val rawX = p[4].toFloatOrNull() ?: 300f
            val rawY = p[5].toFloatOrNull() ?: 220f
            PlacedComponent(
                id = p[0],
                type = type,
                label = p[2],
                value = p[3].toDoubleOrNull() ?: type.defaultValue,
                x = if (rawX > 1f) (rawX / 620f).coerceIn(0.1f, 0.9f) else rawX,
                y = if (rawY > 1f) (rawY / 420f).coerceIn(0.1f, 0.88f) else rawY
            )
        }
        val wires = entity.wiresJson.split(";;").mapIndexedNotNull { idx, row ->
            val parts = row.split("|")
            val endpoints = parts.firstOrNull()?.split("->") ?: return@mapIndexedNotNull null
            if (endpoints.size < 2) return@mapIndexedNotNull null
            val a = endpoints[0].split(":")
            val b = endpoints[1].split(":")
            if (a.size < 2 || b.size < 2) return@mapIndexedNotNull null
            val kind = parts.getOrNull(1)?.let { runCatching { WireSignalKind.valueOf(it) }.getOrNull() } ?: WireSignalKind.ANALOG
            CircuitWire("wl_$idx", a[0], a[1], b[0], b[1], kind)
        }
        _circuitState.update {
            it.copy(
                circuitName = entity.name,
                viewMode = runCatching { CircuitViewMode.valueOf(entity.viewMode) }.getOrDefault(CircuitViewMode.SCHEMATIC),
                components = comps,
                wires = wires,
                selectedComponentId = comps.firstOrNull()?.id,
                pendingWireFrom = null
            )
        }
        runCircuitSimulation()
    }

    fun deleteSavedCircuit(id: Long) = viewModelScope.launch { repository.deleteCircuit(id) }

    // Project Simulator parameters preserved per project
    fun updateSimParam(projectId: String, paramKey: String, value: Float) {
        _simParams.update { map ->
            val curr = map[projectId].orEmpty()
            map + (projectId to (curr + (paramKey to value)))
        }
    }

    fun resetSimParams(projectId: String) {
        _simParams.update { it - projectId }
    }

    // Control Systems Lab
    fun selectPidPlant(plant: ControlPlantType) {
        _pidState.update {
            it.copy(
                plant = plant,
                kp = plant.defaultKp.toFloat(),
                ki = plant.defaultKi.toFloat(),
                kd = plant.defaultKd.toFloat(),
                setpoint = plant.defaultSetpoint.toFloat()
            )
        }
    }

    fun updatePidGains(kp: Float? = null, ki: Float? = null, kd: Float? = null, setpoint: Float? = null) {
        _pidState.update {
            it.copy(
                kp = kp ?: it.kp,
                ki = ki ?: it.ki,
                kd = kd ?: it.kd,
                setpoint = setpoint ?: it.setpoint
            )
        }
    }

    fun updateKalmanParams(q: Float? = null, r: Float? = null) {
        _pidState.update { it.copy(kalmanQ = q ?: it.kalmanQ, kalmanR = r ?: it.kalmanR) }
    }

    // Robotics Lab
    fun updateRoboticsArm(l1: Float? = null, l2: Float? = null, t1: Float? = null, t2: Float? = null) {
        _roboticsState.update {
            it.copy(
                l1 = l1 ?: it.l1,
                l2 = l2 ?: it.l2,
                theta1Deg = t1 ?: it.theta1Deg,
                theta2Deg = t2 ?: it.theta2Deg
            )
        }
    }

    fun updateDiffDrive(leftRpm: Float? = null, rightRpm: Float? = null, radiusCm: Float? = null, baseCm: Float? = null) {
        _roboticsState.update {
            it.copy(
                leftRpm = leftRpm ?: it.leftRpm,
                rightRpm = rightRpm ?: it.rightRpm,
                wheelRadiusCm = radiusCm ?: it.wheelRadiusCm,
                wheelBaseCm = baseCm ?: it.wheelBaseCm
            )
        }
    }

    fun toggleObstacle(cell: GridCell) {
        _roboticsState.update { s ->
            if (cell == s.startCell || cell == s.goalCell) return@update s
            val updated = if (cell in s.obstacles) s.obstacles - cell else s.obstacles + cell
            s.copy(obstacles = updated)
        }
    }

    fun setPathAlgorithm(algo: PathAlgorithm) {
        _roboticsState.update { it.copy(pathAlgorithm = algo) }
    }

    fun clearObstacles() {
        _roboticsState.update { it.copy(obstacles = emptySet()) }
    }

    fun setPathGridCellSize(level: Int) {
        val clamped = level.coerceIn(1, 5)
        val (newRows, newCols) = when (clamped) {
            1 -> 12 to 15 // Smallest cells (high resolution)
            2 -> 10 to 12
            3 -> 8 to 10  // Medium (default)
            4 -> 6 to 8
            else -> 5 to 6 // Largest cells (coarse grid)
        }
        _roboticsState.update { s ->
            val newStart = GridCell(
                row = 1.coerceAtMost(newRows - 1),
                col = 1.coerceAtMost(newCols - 1)
            )
            val newGoal = GridCell(
                row = (newRows - 2).coerceAtLeast(0),
                col = (newCols - 2).coerceAtLeast(0)
            ).let { g -> if (g == newStart) GridCell(newRows - 1, newCols - 1) else g }
            val preservedObstacles = s.obstacles.filter { c ->
                c.row in 0 until newRows && c.col in 0 until newCols && c != newStart && c != newGoal
            }.toSet()
            s.copy(
                cellSizeLevel = clamped,
                gridRows = newRows,
                gridCols = newCols,
                startCell = newStart,
                goalCell = newGoal,
                obstacles = preservedObstacles
            )
        }
    }

    // Sensor Data Playground CSV
    fun loadSensorCsv(csvText: String): Boolean {
        val parsed = csvText.lines().mapNotNull { line ->
            val cols = line.split(",", ";", "\t").mapNotNull { it.trim().toDoubleOrNull() }
            if (cols.size >= 2) cols else null
        }
        if (parsed.isEmpty()) return false
        _sensorCsvData.value = parsed
        return true
    }

    fun appendSensorDataPoint(timeS: Double, ch1: Double, ch2: Double) {
        _sensorCsvData.update { it + listOf(listOf(timeS, ch1, ch2)) }
    }

    // Programming Studio
    fun saveCodeSnippet(title: String, platform: String, code: String) = viewModelScope.launch {
        repository.saveCodeSnippet(CodeSnippetEntity(title = title, targetPlatform = platform, code = code))
        repository.addXp(15)
    }

    // Project Workspace
    fun saveProject(project: ProjectEntity) = viewModelScope.launch { repository.saveProject(project) }
    fun duplicateProject(project: ProjectEntity) = viewModelScope.launch { repository.duplicateProject(project) }
    fun deleteProject(id: Long) = viewModelScope.launch { repository.deleteProject(id) }

    // AI Engineering Assistant
    fun setAiMode(mode: AiAssistantMode, contextLabel: String? = null) {
        _aiState.update { it.copy(mode = mode, activeContext = contextLabel ?: it.activeContext) }
    }

    fun sendAiPrompt(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return
        val currentMode = _aiState.value.mode
        val context = _aiState.value.activeContext
        val userMsg = AiChatMessage(System.currentTimeMillis(), true, currentMode, trimmed)
        _aiState.update { it.copy(messages = it.messages + userMsg, isLoading = true) }
        viewModelScope.launch {
            val reply = aiRepository.ask(currentMode, trimmed, context)
            val aiMsg = AiChatMessage(
                id = System.currentTimeMillis() + 1L,
                isUser = false,
                mode = currentMode,
                content = reply,
                isPlaceholderResponse = aiRepository.requiresFirebaseNotice != null
            )
            _aiState.update { it.copy(messages = it.messages + aiMsg, isLoading = false) }
        }
    }
}
