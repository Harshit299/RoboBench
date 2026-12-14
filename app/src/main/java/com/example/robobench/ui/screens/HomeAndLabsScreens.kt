package com.example.robobench.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.PrecisionManufacturing
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.robobench.data.catalog.CourseCatalog
import com.example.robobench.ui.RoboBenchViewModel
import com.example.robobench.ui.components.AccentIconTile
import com.example.robobench.ui.components.BenchPanelCard
import com.example.robobench.ui.components.CrispOutlinedPillButton
import com.example.robobench.ui.components.ModernSectionHeader
import com.example.robobench.ui.components.StudioBadgeTile
import com.example.robobench.ui.components.StudioDeleteTileButton
import com.example.robobench.ui.components.StudioFilterPill
import com.example.robobench.ui.components.StudioSearchField
import com.example.robobench.ui.components.TelemetryMetricBox
import com.example.ui.theme.LightAmber
import com.example.ui.theme.LightAmberContainer
import com.example.ui.theme.LightCyan
import com.example.ui.theme.LightCyanContainer
import com.example.ui.theme.LightEmerald
import com.example.ui.theme.LightEmeraldContainer
import com.example.ui.theme.MonoMetricStyle
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.StudioIndigoContainer
import com.example.ui.theme.StudioViolet
import com.example.ui.theme.StudioVioletContainer

data class LabDirectoryEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val group: String, // "Electronics", "Robotics", "Control", "Embedded", "Learning", "Build"
    val route: String,
    val icon: ImageVector,
    val badgeSymbol: String,
    val badgeBg: Color,
    val badgeFg: Color
)

val AllRoboBenchSections = listOf(
    LabDirectoryEntry("electronics_lab", "Electronics Lab", "Ohm, dividers, RC, LEDs", "Electronics", "electronics_lab", Icons.Outlined.Calculate, "Ω", LightCyanContainer, LightCyan),
    LabDirectoryEntry("circuit_builder", "Circuit Studio", "Schematics, ERC & scope", "Electronics", "circuit_builder", Icons.Outlined.Hub, "CS", StudioIndigoContainer, StudioIndigo),
    LabDirectoryEntry("logic_lab", "Logic & Bits", "Gates, adders, bitwise", "Electronics", "logic_lab", Icons.Outlined.Memory, "01", StudioVioletContainer, StudioViolet),
    LabDirectoryEntry("robotics_lab", "3D Arm", "FK/IK & trajectories", "Robotics", "robotics_lab", Icons.Outlined.PrecisionManufacturing, "AR", LightAmberContainer, LightAmber),

    LabDirectoryEntry("control_lab", "Control Systems", "Live PID, Bode & Kalman", "Control", "control_lab", Icons.Outlined.Tune, "PID", LightEmeraldContainer, LightEmerald),
    LabDirectoryEntry("embedded_lab", "Embedded Lab", "MCU pinouts, I2C, SPI", "Embedded", "embedded_lab", Icons.Outlined.DeveloperBoard, "IO", StudioIndigoContainer, StudioIndigo),
    LabDirectoryEntry("project_sim", "Project Simulator", "Live hardware models", "Electronics", "project_sim", Icons.Outlined.PlayCircle, "SIM", LightCyanContainer, LightCyan),
    LabDirectoryEntry("sensors_lab", "Sensors & Motors", "IMU 3D, encoder & CSV", "Embedded", "sensors_lab", Icons.Outlined.Sensors, "IMU", LightAmberContainer, LightAmber),

    LabDirectoryEntry("workspace", "Project Workspace", "Saved calcs, BOM & PDF", "Build", "workspace", Icons.Outlined.FolderCopy, "PR", StudioIndigoContainer, StudioIndigo),
    LabDirectoryEntry("pcb_lab", "PCB Design Lab", "IPC-2221 trace & DRC", "Electronics", "pcb_lab", Icons.Outlined.Layers, "PCB", LightEmeraldContainer, LightEmerald),
    LabDirectoryEntry("programming_studio", "Code Studio", "Arduino, ESP32 & STM32", "Embedded", "programming_studio", Icons.Outlined.Code, "</>", StudioVioletContainer, StudioViolet),
    LabDirectoryEntry("how_it_works", "How It Works", "Signal flow & fault labs", "Electronics", "how_it_works/pwm_dc_motor", Icons.Outlined.AutoAwesome, "FX", LightAmberContainer, LightAmber),

    LabDirectoryEntry("module_explorer", "Module Explorer", "Inside sensors & pins", "Embedded", "module_explorer", Icons.Outlined.Memory, "MD", LightCyanContainer, LightCyan),
    LabDirectoryEntry("component_lib", "Compatibility Lab", "Datasheets & part check", "Electronics", "component_lib", Icons.Outlined.GridView, "CK", LightEmeraldContainer, LightEmerald),
    LabDirectoryEntry("learn", "Academy Courses", "13 tracks & visualizers", "Learning", "learn", Icons.Outlined.School, "AC", StudioIndigoContainer, StudioIndigo),
    LabDirectoryEntry("roadmaps", "Roadmaps", "Goal paths & milestones", "Learning", "roadmaps", Icons.Outlined.Route, "RM", LightCyanContainer, LightCyan),

    LabDirectoryEntry("flashcards", "Flashcards", "SM-2 active recall", "Learning", "flashcards", Icons.Outlined.Style, "FC", StudioVioletContainer, StudioViolet),
    LabDirectoryEntry("ai_assistant", "AI Assistant", "6 engineering modes", "Build", "ai_assistant", Icons.Outlined.Quiz, "AI", LightAmberContainer, LightAmber),
    LabDirectoryEntry("profile", "Profile & Mastery", "XP, streaks & settings", "Learning", "profile", Icons.Outlined.Person, "ME", LightEmeraldContainer, LightEmerald)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeDashboardScreen(
    vm: RoboBenchViewModel,
    onNavigate: (String) -> Unit
) {
    val stats by vm.userStats.collectAsStateWithLifecycle()
    val projects by vm.projects.collectAsStateWithLifecycle()
    val progress by vm.lessonProgress.collectAsStateWithLifecycle()
    val selectedProjectId by vm.selectedWorkspaceProjectId.collectAsStateWithLifecycle()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }

    val categories = listOf("All", "Electronics", "Robotics", "Control", "Embedded")
    val filteredLabs = remember(searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        AllRoboBenchSections.filter { entry ->
            val matchesCat = selectedCategory == "All" || entry.group == selectedCategory
            val matchesQuery = q.isEmpty() ||
                entry.title.lowercase().contains(q) ||
                entry.subtitle.lowercase().contains(q) ||
                entry.group.lowercase().contains(q) ||
                entry.badgeSymbol.lowercase().contains(q)
            matchesCat && matchesQuery
        }.let { list ->
            if (q.isEmpty() && selectedCategory == "All") list.take(8) else list
        }
    }

    val completedLessons = progress.count { it.completed }
    val totalLessons = CourseCatalog.allLessons.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Clean Pill Search Bar (exact match to Screenshot 1)
        item {
            StudioSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search e.g. PID, resistor, I2C, arm...",
                modifier = Modifier.testTag("home_search_field")
            )
        }

        // 2. Clean Wrapping Filter Pills (solid dark active pill + white unselected pills)
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                categories.forEach { cat ->
                    StudioFilterPill(
                        label = cat,
                        selected = cat == selectedCategory,
                        onClick = { selectedCategory = cat },
                        modifier = Modifier.testTag("home_filter_${cat.lowercase()}")
                    )
                }
            }
        }

        // 3. 2-Column Clean White Bento Lab Grid (matching Screenshot 1)
        items(filteredLabs.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { entry ->
                    LabBentoCard(
                        entry = entry,
                        onClick = { onNavigate(entry.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        if (filteredLabs.isEmpty()) {
            item {
                BenchPanelCard {
                    Text(
                        "No labs matched \"$searchQuery\". Try \"resistor\", \"PID\", \"I2C\", or \"arm\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4. "Your projects" Live Preview with Monogram & Delete Button (matching Screenshot 2)
        item {
            ModernSectionHeader(
                title = "Your projects",
                actionLabel = "Workspace",
                accent = StudioIndigo,
                onActionClick = { onNavigate("workspace") }
            )
        }

        if (projects.isEmpty()) {
            item {
                BenchPanelCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "No saved projects yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        CrispOutlinedPillButton(
                            text = "Open Workspace",
                            onClick = { onNavigate("workspace") }
                        )
                    }
                }
            }
        } else {
            items(projects.take(3), key = { it.id }) { proj ->
                val isSelected = (selectedProjectId == proj.id) || (selectedProjectId == null && proj.id == projects.first().id)
                val calcCount = countProjectCalculations(proj.calculationsLog)
                val monogram = proj.title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
                Surface(
                    onClick = {
                        vm.selectWorkspaceProject(proj.id)
                        onNavigate("workspace")
                    },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = if (isSelected) {
                        BorderStroke(1.8.dp, StudioIndigo)
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    },
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_project_card_${proj.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                            onClick = { vm.deleteProject(proj.id) },
                            contentDescription = "Delete ${proj.title}",
                            modifier = Modifier.testTag("home_delete_project_${proj.id}")
                        )
                    }
                }
            }
        }

        // 5. Compact Bench Progress Summary
        item {
            BenchPanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Progress & Mastery",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        "View profile",
                        style = MaterialTheme.typography.labelLarge,
                        color = StudioIndigo,
                        modifier = Modifier.clickable { onNavigate("profile") }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TelemetryMetricBox("XP Earned", "${stats.totalXp}", StudioIndigo, Modifier.weight(1f))
                    TelemetryMetricBox("Streak", "${stats.streakDays}d", LightAmber, Modifier.weight(1f))
                    TelemetryMetricBox("Lessons", "$completedLessons/$totalLessons", LightEmerald, Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabsHubScreen(
    vm: RoboBenchViewModel,
    onNavigate: (String) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedGroup by rememberSaveable { mutableStateOf("All") }
    val groups = listOf("All", "Electronics", "Robotics", "Control", "Embedded", "Learning", "Build")

    val filtered = remember(searchQuery, selectedGroup) {
        val q = searchQuery.trim().lowercase()
        AllRoboBenchSections.filter { entry ->
            val matchGroup = selectedGroup == "All" || entry.group == selectedGroup
            val matchQuery = q.isEmpty() ||
                entry.title.lowercase().contains(q) ||
                entry.subtitle.lowercase().contains(q) ||
                entry.group.lowercase().contains(q)
            matchGroup && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("labs_hub_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            StudioSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search e.g. PID, resistor, I2C, arm...",
                modifier = Modifier.testTag("labs_search_field")
            )
        }
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                groups.forEach { g ->
                    StudioFilterPill(
                        label = g,
                        selected = g == selectedGroup,
                        onClick = { selectedGroup = g },
                        modifier = Modifier.testTag("labs_filter_${g.lowercase()}")
                    )
                }
            }
        }
        items(filtered.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { entry ->
                    LabBentoCard(
                        entry = entry,
                        onClick = { onNavigate(entry.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/**
 * Clean elevated white 2-column Bento Card matching Screenshot 1:
 * Pastel square badge top-left, clean airy breathing space, crisp bold title & muted subtitle.
 */
@Composable
private fun LabBentoCard(
    entry: LabDirectoryEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.testTag("lab_card_${entry.id}"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(26.dp)
        ) {
            StudioBadgeTile(
                monogram = entry.badgeSymbol,
                bgColor = entry.badgeBg,
                fgColor = entry.badgeFg,
                size = 44.dp
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = entry.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

fun countProjectCalculations(log: String): Int {
    if (log.isBlank()) return 0
    val blocks = log.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
    return if (blocks.size > 1) blocks.size else log.lines().count { it.isNotBlank() }
}

fun formatRelativeTime(timestampMs: Long): String {
    val diffMs = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    val hours = mins / 60L
    val days = hours / 24L
    return when {
        mins < 2L -> "just now"
        mins < 60L -> "${mins}m ago"
        hours < 24L -> "${hours} h ago"
        days == 1L -> "yesterday"
        else -> "$days days ago"
    }
}

@Composable
fun ProfileAndProgressScreen(
    vm: RoboBenchViewModel,
    onNavigate: (String) -> Unit
) {
    val prefs by vm.preferences.collectAsStateWithLifecycle()
    val stats by vm.userStats.collectAsStateWithLifecycle()
    val progress by vm.lessonProgress.collectAsStateWithLifecycle()
    val projects by vm.projects.collectAsStateWithLifecycle()
    val circuits by vm.savedCircuits.collectAsStateWithLifecycle()

    val avgQuiz = progress.filter { it.bestQuizScorePercent > 0 }.map { it.bestQuizScorePercent }.average().takeIf { !it.isNaN() } ?: 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_progress_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            BenchPanelCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AccentIconTile(
                        icon = Icons.Default.Bolt,
                        contentDescription = null,
                        accent = StudioIndigo,
                        size = 46.dp
                    )
                    Column {
                        Text("Engineer Mastery", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Streaks never erase earned mastery",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TelemetryMetricBox("Total XP", "${stats.totalXp}", StudioIndigo, Modifier.weight(1f))
                    TelemetryMetricBox("Streak", "${stats.streakDays}d", LightAmber, Modifier.weight(1f))
                    TelemetryMetricBox("Avg Quiz", "${avgQuiz.toInt()}%", LightEmerald, Modifier.weight(1f))
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Daily Bench Goal", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "${stats.todayMinutes} / ${stats.dailyGoalMinutes} min",
                            style = MonoMetricStyle.copy(fontSize = 12.sp),
                            color = StudioIndigo
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (stats.todayMinutes.toFloat() / stats.dailyGoalMinutes.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = StudioIndigo,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        item {
            BenchPanelCard {
                ModernSectionHeader(title = "Track Mastery")
                CourseCatalog.subjects.forEachIndexed { idx, subj ->
                    val doneInSubj = progress.count { it.subjectId == subj.id && it.completed }
                    val ratio = doneInSubj.toFloat() / subj.lessons.size.coerceAtLeast(1)
                    val trackColor = when (idx % 4) {
                        0 -> StudioIndigo
                        1 -> LightCyan
                        2 -> LightEmerald
                        else -> LightAmber
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${subj.code} · ${subj.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "$doneInSubj/${subj.lessons.size}",
                                style = MonoMetricStyle.copy(fontSize = 12.sp),
                                color = trackColor
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = trackColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        item {
            BenchPanelCard {
                ModernSectionHeader(title = "Bench Activity")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TelemetryMetricBox("Quizzes", "${stats.quizzesSolved}", StudioIndigo, Modifier.weight(1f))
                    TelemetryMetricBox("Sims Run", "${stats.simulationsRun}", LightAmber, Modifier.weight(1f))
                    TelemetryMetricBox("Saved", "${projects.size + circuits.size}", LightEmerald, Modifier.weight(1f))
                }
            }
        }

        item {
            BenchPanelCard {
                ModernSectionHeader(title = "Workbench Settings")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dark Mode", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Daylight Precision Studio vs Dark Slate",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = prefs.isDarkTheme,
                        onCheckedChange = { vm.setDarkTheme(it) },
                        modifier = Modifier.testTag("settings_dark_theme_switch")
                    )
                }
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Lesson Voice Speed", style = MaterialTheme.typography.titleSmall)
                        Text(
                            String.format("%.2fx", prefs.ttsSpeed),
                            style = MonoMetricStyle.copy(fontSize = 13.sp),
                            color = StudioIndigo
                        )
                    }
                    Slider(
                        value = prefs.ttsSpeed,
                        onValueChange = { vm.setTtsSpeed(it) },
                        valueRange = 0.75f..1.5f,
                        steps = 2
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CrispOutlinedPillButton(
                        text = "Roadmaps",
                        onClick = { onNavigate("roadmaps") },
                        modifier = Modifier.weight(1f)
                    )
                    CrispOutlinedPillButton(
                        text = "Flashcards",
                        onClick = { onNavigate("flashcards") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
