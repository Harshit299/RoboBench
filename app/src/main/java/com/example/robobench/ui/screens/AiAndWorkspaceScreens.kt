package com.example.robobench.ui.screens

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.robobench.data.ai.AiAssistantMode
import com.example.robobench.data.ai.AiChatMessage
import com.example.robobench.data.local.ProjectEntity
import com.example.robobench.ui.RoboBenchViewModel
import com.example.robobench.ui.components.BenchPanelCard
import com.example.robobench.ui.components.CrispOutlinedPillButton
import com.example.robobench.ui.components.CrispPillButton
import com.example.robobench.ui.components.FidelityBadge
import com.example.robobench.ui.components.ModernSectionHeader
import com.example.robobench.ui.components.SegmentedPillBar
import com.example.robobench.ui.components.StudioBadgeTile
import com.example.robobench.ui.components.StudioDeleteTileButton
import com.example.robobench.ui.components.StudioFilterPill
import com.example.robobench.ui.components.TelemetryMetricBox
import com.example.ui.theme.LightAmber
import com.example.ui.theme.LightEmerald
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoMetricStyle
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.StudioIndigoContainer

@Composable
fun AiAssistantScreen(
    vm: RoboBenchViewModel,
    onNavigate: (String) -> Unit
) {
    val state by vm.aiState.collectAsStateWithLifecycle()
    val notice = vm.aiRepository.requiresFirebaseNotice
    var promptText by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = remember(state.mode) {
        when (state.mode) {
            AiAssistantMode.LEARNING -> listOf(
                "Explain Ohm's Law & LED sizing",
                "How does PWM control DC speed?",
                "What causes PID overshoot?"
            )
            AiAssistantMode.CIRCUIT -> listOf(
                "5V Red LED resistor & wattage",
                "Why add a flyback diode?",
                "Divide 5V HC-SR04 ECHO to 3.3V"
            )
            AiAssistantMode.EMBEDDED -> listOf(
                "I2C pull-ups for MPU6050",
                "UART vs I2C vs SPI wiring",
                "STM32 PWM PSC & ARR formula"
            )
            AiAssistantMode.ROBOTICS -> listOf(
                "2-link FK & singularities",
                "Tune Kp, Ki, Kd for overshoot",
                "A* vs RRT path planning"
            )
            AiAssistantMode.CODE_DEBUGGER -> listOf(
                "ISR counter not updating",
                "Fix 12-bit ADC integer math",
                "Debug Arduino PWM pin"
            )
            AiAssistantMode.PROJECT -> listOf(
                "PID line-follower BOM plan",
                "ESP32 + L298N power isolation",
                "Ultrasonic rover bring-up"
            )
        }
    }

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (notice != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = LightAmber.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, LightAmber.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(LightAmber.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Offline sample AI mode notice",
                            tint = LightAmber,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Offline Sample AI Mode",
                            style = MaterialTheme.typography.labelLarge,
                            color = LightAmber
                        )
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AiAssistantMode.entries) { mode ->
                StudioFilterPill(
                    label = mode.label,
                    selected = state.mode == mode,
                    onClick = { vm.setAiMode(mode) },
                    modifier = Modifier.testTag("ai_mode_${mode.name.lowercase()}")
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = state.mode.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            FidelityBadge(label = state.activeContext, accent = StudioIndigo)
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickPrompts) { sample ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.clickable { vm.sendAiPrompt(sample) }
                ) {
                    Text(
                        text = sample,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(state.messages, key = { it.id }) { msg ->
                AiMessageBubble(msg = msg)
            }
            if (state.isLoading) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(
                            text = "Analyzing…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 3.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = promptText,
                    onValueChange = { promptText = it },
                    placeholder = { Text("Ask about circuits, STM32, PID…") },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input"),
                    maxLines = 3
                )
                Button(
                    onClick = {
                        if (promptText.isNotBlank()) {
                            vm.sendAiPrompt(promptText)
                            promptText = ""
                        }
                    },
                    enabled = !state.isLoading && promptText.isNotBlank(),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("ai_send_button"),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send prompt", modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun AiMessageBubble(msg: AiChatMessage) {
    val bubbleShape = if (msg.isUser) {
        RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp)
    } else {
        RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.9f),
            shape = bubbleShape,
            color = if (msg.isUser) StudioIndigo.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                1.dp,
                if (msg.isUser) StudioIndigo.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
            ),
            shadowElevation = if (msg.isUser) 0.dp else 2.dp
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!msg.isUser) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = StudioIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = if (msg.isUser) "You" else msg.mode.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (msg.isUser) StudioIndigo else LightAmber
                        )
                    }
                    if (!msg.isUser && msg.isPlaceholderResponse) {
                        FidelityBadge("Sample", LightAmber)
                    }
                }
                Text(
                    text = msg.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * Project Workspace matching Screenshot 2:
 * - "Your projects" clean white cards with pastel monogram tile, relative timestamp + calc count,
 *   indigo active border, and always-visible soft rose delete button on EVERY project.
 * - Live "<Project> · calculation log" card with recessed monospace calculation history.
 * - Full expandable Overview, Checklist, Code & Logs, and Export tabs below.
 */
@Composable
fun ProjectWorkspaceScreen(
    vm: RoboBenchViewModel,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val projects by vm.projects.collectAsStateWithLifecycle()
    val savedCircuits by vm.savedCircuits.collectAsStateWithLifecycle()
    val selectedProjectId by vm.selectedWorkspaceProjectId.collectAsStateWithLifecycle()

    var statusBanner by rememberSaveable { mutableStateOf("") }
    var newTaskTitle by rememberSaveable { mutableStateOf("") }
    var activeSection by rememberSaveable { mutableIntStateOf(0) }

    val activeProject = remember(projects, selectedProjectId) {
        projects.firstOrNull { it.id == selectedProjectId } ?: projects.firstOrNull()
    }

    // Key by id + updatedAt so any newly pinned calculation from Electronics Lab reflects immediately!
    var title by remember(activeProject?.id, activeProject?.updatedAt) { mutableStateOf(activeProject?.title ?: "") }
    var description by remember(activeProject?.id, activeProject?.updatedAt) { mutableStateOf(activeProject?.description ?: "") }
    var objectives by remember(activeProject?.id, activeProject?.updatedAt) { mutableStateOf(activeProject?.objectives ?: "") }
    var bom by remember(activeProject?.id, activeProject?.updatedAt) { mutableStateOf(activeProject?.componentsSummary ?: "") }
    var costStr by remember(activeProject?.id, activeProject?.updatedAt) { mutableStateOf(activeProject?.estimatedCostUsd?.toString() ?: "0.0") }
    var pins by remember(activeProject?.id, activeProject?.updatedAt) { mutableStateOf(activeProject?.pinAssignments ?: "") }
    var code by remember(activeProject?.id, activeProject?.updatedAt) { mutableStateOf(activeProject?.codeContent ?: "") }
    var calcs by remember(activeProject?.id, activeProject?.updatedAt) { mutableStateOf(activeProject?.calculationsLog ?: "") }
    var simNotes by remember(activeProject?.id, activeProject?.updatedAt) { mutableStateOf(activeProject?.simulationNotes ?: "") }
    var debugLog by remember(activeProject?.id, activeProject?.updatedAt) { mutableStateOf(activeProject?.debuggingHistory ?: "") }
    var checklistRaw by remember(activeProject?.id, activeProject?.updatedAt) { mutableStateOf(activeProject?.checklistSerialized ?: "") }

    val jsonExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val p = activeProject ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            runCatching {
                val json = buildProjectJson(
                    p.copy(
                        title = title, description = description, objectives = objectives,
                        componentsSummary = bom, estimatedCostUsd = costStr.toDoubleOrNull() ?: p.estimatedCostUsd,
                        pinAssignments = pins, codeContent = code, calculationsLog = calcs,
                        simulationNotes = simNotes, debuggingHistory = debugLog, checklistSerialized = checklistRaw
                    )
                )
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                statusBanner = "Exported JSON report for \"${title.ifBlank { p.title }}\"."
            }.onFailure { statusBanner = "JSON export failed: ${it.message}" }
        }
    }

    val pdfExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val p = activeProject ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            runCatching {
                val snapshot = p.copy(
                    title = title, description = description, objectives = objectives,
                    componentsSummary = bom, estimatedCostUsd = costStr.toDoubleOrNull() ?: p.estimatedCostUsd,
                    pinAssignments = pins, codeContent = code, calculationsLog = calcs,
                    simulationNotes = simNotes, debuggingHistory = debugLog, checklistSerialized = checklistRaw
                )
                context.contentResolver.openOutputStream(uri)?.use { writeProjectPdf(snapshot, it) }
                statusBanner = "Exported PDF dossier for \"${snapshot.title}\"."
            }.onFailure { statusBanner = "PDF export failed: ${it.message}" }
        }
    }

    fun buildCurrentEntity(): ProjectEntity? {
        val base = activeProject ?: return null
        return base.copy(
            title = title.ifBlank { "Untitled Project" },
            description = description,
            objectives = objectives,
            componentsSummary = bom,
            estimatedCostUsd = costStr.toDoubleOrNull() ?: base.estimatedCostUsd,
            pinAssignments = pins,
            codeContent = code,
            calculationsLog = calcs,
            simulationNotes = simNotes,
            debuggingHistory = debugLog,
            checklistSerialized = checklistRaw,
            updatedAt = System.currentTimeMillis()
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("project_workspace_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header: "Your projects" + "+ New" pill CTA
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your projects",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                CrispPillButton(
                    text = "New",
                    icon = Icons.Default.Add,
                    onClick = {
                        vm.saveProject(
                            ProjectEntity(
                                title = "Robotics Build #${projects.size + 1}",
                                description = "Custom hardware & firmware engineering build.",
                                objectives = "1. Verify rails\n2. Validate sensors\n3. Tune controller",
                                componentsSummary = "ESP32 DevKit ($8), Motor Driver ($5), Li-Ion Pack ($14)",
                                estimatedCostUsd = 27.0,
                                pinAssignments = "GPIO18 -> PWM | GPIO21 -> SDA | GPIO22 -> SCL",
                                codeContent = "// Starter firmware loop\nvoid setup() {}\nvoid loop() {}",
                                calculationsLog = "",
                                simulationNotes = "Initial baseline created.",
                                debuggingHistory = "Ready for first bench test.",
                                checklistSerialized = "todo|Verify 3.3V vs 5V levels;;todo|Run ERC in Circuit Studio;;todo|Check rail under load"
                            )
                        )
                        statusBanner = "Created new project."
                    },
                    modifier = Modifier.testTag("workspace_new_project_button")
                )
            }
        }

        if (statusBanner.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = LightEmerald.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, LightEmerald.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LightEmerald, modifier = Modifier.size(18.dp))
                        Text(statusBanner, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // 2. Vertical list of clean white Project Cards with Monogram & Rose Delete Tile (Screenshot 2)
        if (projects.isEmpty()) {
            item {
                BenchPanelCard {
                    Text(
                        "No projects yet. Tap \"New\" above or save any calculation from Electronics Lab to start one automatically.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(projects, key = { it.id }) { proj ->
                val isSelected = proj.id == activeProject?.id
                val monogram = proj.title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
                val calcCount = countProjectCalculations(proj.calculationsLog)
                Surface(
                    onClick = {
                        vm.selectWorkspaceProject(proj.id)
                        statusBanner = ""
                    },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = if (isSelected) {
                        BorderStroke(1.8.dp, StudioIndigo)
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    },
                    shadowElevation = if (isSelected) 4.dp else 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workspace_project_${proj.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(13.dp)
                    ) {
                        StudioBadgeTile(
                            monogram = monogram,
                            bgColor = StudioIndigoContainer,
                            fgColor = StudioIndigo,
                            size = 44.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = proj.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatRelativeTime(proj.updatedAt)} · $calcCount ${if (calcCount == 1) "calc" else "calcs"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        StudioDeleteTileButton(
                            onClick = {
                                val deletedTitle = proj.title
                                vm.deleteProject(proj.id)
                                if (selectedProjectId == proj.id) {
                                    vm.selectWorkspaceProject(projects.firstOrNull { it.id != proj.id }?.id)
                                }
                                statusBanner = "Deleted \"$deletedTitle\"."
                            },
                            contentDescription = "Delete ${proj.title}",
                            modifier = Modifier.testTag("workspace_delete_project_${proj.id}")
                        )
                    }
                }
            }
        }

        // 3. Selected Project Live Calculation Log Card (Screenshot 2 bottom card)
        if (activeProject != null) {
            item {
                BenchPanelCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${activeProject.title} · calculation log",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "+ Add calc",
                            style = MaterialTheme.typography.labelLarge,
                            color = StudioIndigo,
                            modifier = Modifier.clickable { onNavigate("electronics_lab") }
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = activeProject.calculationsLog.ifBlank {
                                "No calculations saved yet. Use Electronics Lab and tap \"Save to Project\"."
                            },
                            style = MonoCodeStyle,
                            color = if (activeProject.calculationsLog.isBlank()) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            item {
                val tasks = checklistRaw.split(";;").filter { it.isNotBlank() }
                val doneCount = tasks.count { it.startsWith("done|") }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TelemetryMetricBox("Version", "v${activeProject.versionNumber}", StudioIndigo, Modifier.weight(1f))
                    TelemetryMetricBox("Est. BOM", "$${"%.2f".format(costStr.toDoubleOrNull() ?: activeProject.estimatedCostUsd)}", LightAmber, Modifier.weight(1f))
                    TelemetryMetricBox("Checklist", "$doneCount/${tasks.size}", LightEmerald, Modifier.weight(1f))
                }
            }

            item {
                SegmentedPillBar(
                    items = listOf("Overview", "Checklist", "Code & Logs", "Export"),
                    selectedIndex = activeSection,
                    onSelect = { activeSection = it }
                )
            }

            if (activeSection == 0) {
                item {
                    BenchPanelCard {
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Project Title") }, shape = RoundedCornerShape(14.dp), singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Summary & Architecture") }, shape = RoundedCornerShape(14.dp), minLines = 2, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = objectives, onValueChange = { objectives = it }, label = { Text("Engineering Objectives") }, shape = RoundedCornerShape(14.dp), minLines = 2, modifier = Modifier.fillMaxWidth())
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = bom, onValueChange = { bom = it }, label = { Text("Components / BOM") }, shape = RoundedCornerShape(14.dp), minLines = 2, modifier = Modifier.weight(1.7f))
                            OutlinedTextField(value = costStr, onValueChange = { costStr = it }, label = { Text("Cost ($)") }, shape = RoundedCornerShape(14.dp), singleLine = true, textStyle = MonoMetricStyle, modifier = Modifier.weight(0.9f))
                        }
                        OutlinedTextField(value = pins, onValueChange = { pins = it }, label = { Text("Pin Assignments") }, shape = RoundedCornerShape(14.dp), textStyle = MonoCodeStyle, minLines = 2, modifier = Modifier.fillMaxWidth())
                        CrispPillButton(
                            text = "Save Changes",
                            icon = Icons.Default.Save,
                            onClick = { buildCurrentEntity()?.let { vm.saveProject(it); statusBanner = "Saved \"${it.title}\"." } },
                            modifier = Modifier.fillMaxWidth().testTag("workspace_save_button")
                        )
                    }
                }
            }

            if (activeSection == 1) {
                item {
                    val itemsList = checklistRaw.split(";;").filter { it.isNotBlank() }
                    BenchPanelCard {
                        ModernSectionHeader(title = "Bring-Up Checklist")
                        itemsList.forEachIndexed { idx, entry ->
                            val parts = entry.split("|", limit = 2)
                            val isDone = parts.firstOrNull() == "done"
                            val label = parts.getOrNull(1) ?: entry
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isDone,
                                        onCheckedChange = { checked ->
                                            val mutable = itemsList.toMutableList()
                                            mutable[idx] = "${if (checked) "done" else "todo"}|$label"
                                            checklistRaw = mutable.joinToString(";;")
                                            buildCurrentEntity()?.let { vm.saveProject(it) }
                                        }
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            val mutable = itemsList.toMutableList()
                                            mutable.removeAt(idx)
                                            checklistRaw = mutable.joinToString(";;")
                                            buildCurrentEntity()?.let { vm.saveProject(it) }
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove task", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                        HorizontalDivider()
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newTaskTitle,
                                onValueChange = { newTaskTitle = it },
                                placeholder = { Text("Add milestone…") },
                                shape = RoundedCornerShape(14.dp),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            CrispPillButton(
                                text = "Add",
                                onClick = {
                                    val cleaned = newTaskTitle.trim().replace("|", "-").replace(";;", " ")
                                    if (cleaned.isNotEmpty()) {
                                        checklistRaw = if (checklistRaw.isBlank()) "todo|$cleaned" else "$checklistRaw;;todo|$cleaned"
                                        newTaskTitle = ""
                                        buildCurrentEntity()?.let { vm.saveProject(it) }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            if (activeSection == 2) {
                item {
                    BenchPanelCard {
                        ModernSectionHeader(title = "Firmware & Bench Logs")
                        OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Firmware / Control Code") }, shape = RoundedCornerShape(14.dp), textStyle = MonoCodeStyle, minLines = 4, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = calcs, onValueChange = { calcs = it }, label = { Text("Pinned Calculations Log") }, shape = RoundedCornerShape(14.dp), textStyle = MonoCodeStyle, minLines = 3, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = simNotes, onValueChange = { simNotes = it }, label = { Text("Simulation Notes") }, shape = RoundedCornerShape(14.dp), minLines = 2, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = debugLog, onValueChange = { debugLog = it }, label = { Text("Debugging History") }, shape = RoundedCornerShape(14.dp), minLines = 2, modifier = Modifier.fillMaxWidth())
                        CrispPillButton(
                            text = "Save Logs",
                            onClick = { buildCurrentEntity()?.let { vm.saveProject(it); statusBanner = "Saved logs & firmware." } },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (activeSection == 3) {
                item {
                    BenchPanelCard {
                        ModernSectionHeader(title = "Versioning & Export")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CrispPillButton(
                                text = "Save",
                                icon = Icons.Default.Save,
                                onClick = { buildCurrentEntity()?.let { vm.saveProject(it); statusBanner = "Saved \"${it.title}\"." } },
                                modifier = Modifier.weight(1f)
                            )
                            CrispOutlinedPillButton(
                                text = "Version +1",
                                icon = Icons.Default.ContentCopy,
                                onClick = { buildCurrentEntity()?.let { vm.duplicateProject(it); statusBanner = "Created v${it.versionNumber + 1}." } },
                                modifier = Modifier.weight(1f).testTag("workspace_duplicate_button")
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CrispOutlinedPillButton(
                                text = "Export JSON",
                                icon = Icons.Default.Description,
                                onClick = {
                                    val safeName = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").ifBlank { "robobench_project" }
                                    jsonExportLauncher.launch("${safeName}_v${activeProject.versionNumber}.json")
                                },
                                modifier = Modifier.weight(1f).testTag("workspace_export_json")
                            )
                            CrispOutlinedPillButton(
                                text = "Export PDF",
                                icon = Icons.Default.PictureAsPdf,
                                onClick = {
                                    val safeName = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").ifBlank { "robobench_project" }
                                    pdfExportLauncher.launch("${safeName}_v${activeProject.versionNumber}.pdf")
                                },
                                modifier = Modifier.weight(1f).testTag("workspace_export_pdf")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TextButton(onClick = { onNavigate("circuit_builder") }) { Text("Circuits (${savedCircuits.size})") }
                                TextButton(onClick = { onNavigate("electronics_lab") }) { Text("Calculators") }
                            }
                            TextButton(
                                onClick = {
                                    val delTitle = activeProject.title
                                    vm.deleteProject(activeProject.id)
                                    vm.selectWorkspaceProject(projects.firstOrNull { it.id != activeProject.id }?.id)
                                    statusBanner = "Deleted \"$delTitle\"."
                                },
                                modifier = Modifier.testTag("workspace_export_delete_button")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete project", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Delete Project", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun escapeJson(raw: String): String =
    raw.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "")

private fun buildProjectJson(p: ProjectEntity): String = buildString {
    appendLine("{")
    appendLine("  \"app\": \"RoboBench\",")
    appendLine("  \"version\": ${p.versionNumber},")
    appendLine("  \"title\": \"${escapeJson(p.title)}\",")
    appendLine("  \"description\": \"${escapeJson(p.description)}\",")
    appendLine("  \"objectives\": \"${escapeJson(p.objectives)}\",")
    appendLine("  \"componentsSummary\": \"${escapeJson(p.componentsSummary)}\",")
    appendLine("  \"estimatedCostUsd\": ${"%.2f".format(p.estimatedCostUsd)},")
    appendLine("  \"pinAssignments\": \"${escapeJson(p.pinAssignments)}\",")
    appendLine("  \"calculationsLog\": \"${escapeJson(p.calculationsLog)}\",")
    appendLine("  \"simulationNotes\": \"${escapeJson(p.simulationNotes)}\",")
    appendLine("  \"debuggingHistory\": \"${escapeJson(p.debuggingHistory)}\",")
    appendLine("  \"codeContent\": \"${escapeJson(p.codeContent)}\",")
    appendLine("  \"checklist\": \"${escapeJson(p.checklistSerialized)}\"")
    append("}")
}

private fun writeProjectPdf(p: ProjectEntity, out: java.io.OutputStream) {
    val doc = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = doc.startPage(pageInfo)
    val canvas = page.canvas

    val titlePaint = Paint().apply { textSize = 18f; isFakeBoldText = true }
    val headingPaint = Paint().apply { textSize = 12f; isFakeBoldText = true }
    val bodyPaint = Paint().apply { textSize = 10f }

    var y = 44f
    canvas.drawText("RoboBench Engineering Dossier — ${p.title} (v${p.versionNumber})", 36f, y, titlePaint)
    y += 24f

    fun drawSection(heading: String, text: String) {
        if (y > 780f) return
        canvas.drawText(heading, 36f, y, headingPaint)
        y += 14f
        text.lines().take(8).forEach { line ->
            if (y > 800f) return
            val clipped = if (line.length > 88) line.take(85) + "…" else line
            canvas.drawText(clipped, 42f, y, bodyPaint)
            y += 13f
        }
        y += 8f
    }

    drawSection("Summary", p.description)
    drawSection("Objectives", p.objectives)
    drawSection("BOM (Est. $${"%.2f".format(p.estimatedCostUsd)})", p.componentsSummary)
    drawSection("Pin Assignments", p.pinAssignments)
    drawSection("Calculations Log", p.calculationsLog)
    drawSection("Simulation Notes", p.simulationNotes)
    drawSection("Debugging History", p.debuggingHistory)
    drawSection(
        "Checklist",
        p.checklistSerialized.split(";;").filter { it.isNotBlank() }.joinToString("\n") {
            val parts = it.split("|", limit = 2)
            val mark = if (parts.firstOrNull() == "done") "[x]" else "[ ]"
            "$mark ${parts.getOrNull(1) ?: it}"
        }
    )

    doc.finishPage(page)
    doc.writeTo(out)
    doc.close()
}
