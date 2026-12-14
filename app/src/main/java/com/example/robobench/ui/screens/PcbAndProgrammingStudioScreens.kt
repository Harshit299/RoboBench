package com.example.robobench.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.robobench.data.ai.AiAssistantMode
import com.example.robobench.data.catalog.ProjectAndCodeCatalog
import com.example.robobench.domain.engine.EngineeringCalculators
import com.example.robobench.ui.RoboBenchViewModel
import com.example.robobench.ui.components.BenchPanelCard
import com.example.robobench.ui.components.CrispOutlinedPillButton
import com.example.robobench.ui.components.CrispPillButton
import com.example.robobench.ui.components.FidelityBadge
import com.example.robobench.ui.components.SegmentedPillBar
import com.example.robobench.ui.components.TelemetryMetricBox
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.TraceChannelA
import com.example.ui.theme.TraceChannelB
import com.example.ui.theme.TraceChannelC

@Composable
fun PcbDesignLabScreen(
    onNavigate: (String) -> Unit
) {
    var currentAmps by rememberSaveable { mutableFloatStateOf(2.0f) }
    var tempRiseC by rememberSaveable { mutableFloatStateOf(10f) }
    var fourLayer by rememberSaveable { mutableStateOf(true) }
    var checkedRules by rememberSaveable { mutableStateOf(setOf(0, 1)) }

    val traceCalc = remember(currentAmps, tempRiseC) {
        EngineeringCalculators.ipc2221TraceWidth(currentAmps.toDouble(), tempRiseC.toDouble(), 1.0, true)
    }

    val drcChecklist = listOf(
        "100 nF decoupling caps placed < 3 mm from every MCU VCC/GND pair",
        "Continuous solid ground plane on Layer 2 with no split beneath high-speed SPI/USB",
        "Trace clearance ≥ 6 mil (0.15 mm) and annular ring ≥ 5 mil for fab rules",
        "Power traces (motor / battery) sized via IPC-2221 with thermal relief vias",
        "Silkscreen labels verified: pin-1 dots, polarity (+/−), and connector names",
        "Export RS-274X Gerber layers + Excellon NC Drill + BOM/CPL for assembly"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("pcb_lab_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BenchPanelCard(accentColor = MaterialTheme.colorScheme.primary) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "PCB Stackup Lab",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    FidelityBadge("IPC-2221", MaterialTheme.colorScheme.tertiary)
                }
                Text("Plan KiCad / EasyEDA schematics, size high-current copper traces, inspect layer stackups, and verify DRC before generating Gerber files.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                SegmentedPillBar(
                    items = listOf("2-Layer FR4", "4-Layer Stackup"),
                    selectedIndex = if (fourLayer) 1 else 0,
                    onSelect = { fourLayer = (it == 1) }
                )

                // Stackup Cross-Section Diagram
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                ) {
                    val w = size.width
                    val h = size.height
                    if (!fourLayer) {
                        drawRect(Color(0xFF10B981), Offset(16f, 14f), Size(w - 32f, 10f)) // Top mask
                        drawRect(Color(0xFFF59E0B), Offset(16f, 24f), Size(w - 32f, 12f)) // Top Cu
                        drawRect(Color(0xFF334155), Offset(16f, 36f), Size(w - 32f, 38f)) // FR4 Core
                        drawRect(Color(0xFFF59E0B), Offset(16f, 74f), Size(w - 32f, 12f)) // Bottom Cu (GND)
                        drawRect(Color(0xFF10B981), Offset(16f, 86f), Size(w - 32f, 10f)) // Bottom mask
                    } else {
                        drawRect(Color(0xFFF59E0B), Offset(16f, 12f), Size(w - 32f, 10f)) // L1 Signal
                        drawRect(Color(0xFF475569), Offset(16f, 22f), Size(w - 32f, 12f)) // Prepreg
                        drawRect(Color(0xFF22D3EE), Offset(16f, 34f), Size(w - 32f, 10f)) // L2 Solid GND
                        drawRect(Color(0xFF334155), Offset(16f, 44f), Size(w - 32f, 22f)) // FR4 Core
                        drawRect(Color(0xFFF43F5E), Offset(16f, 66f), Size(w - 32f, 10f)) // L3 Power Plane
                        drawRect(Color(0xFF475569), Offset(16f, 76f), Size(w - 32f, 12f)) // Prepreg
                        drawRect(Color(0xFFF59E0B), Offset(16f, 88f), Size(w - 32f, 10f)) // L4 Signal
                    }
                }
                Text(
                    if (fourLayer) "L1: Signals (Amber) · L2: Solid GND Plane (Cyan) · L3: Power (Crimson) · L4: Signals" else "Top Copper (Signals/Power) · 1.6mm FR4 Core · Bottom Copper (Ground Pour)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            BenchPanelCard {
                Text("Live Trace Width Sizing (1 oz Copper, Outer Layer)", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TelemetryMetricBox("Min Trace Width", traceCalc.primaryValue, TraceChannelA, Modifier.weight(1f))
                    TelemetryMetricBox("Current / ΔT", "${String.format("%.1f", currentAmps)}A / +${tempRiseC.toInt()}°C", TraceChannelB, Modifier.weight(1f))
                }
                Text("Carry Current: ${String.format("%.1f", currentAmps)} A", style = MaterialTheme.typography.labelSmall)
                Slider(value = currentAmps, onValueChange = { currentAmps = it }, valueRange = 0.2f..10.0f)
                Text("Max Temperature Rise ΔT: ${tempRiseC.toInt()} °C", style = MaterialTheme.typography.labelSmall)
                Slider(value = tempRiseC, onValueChange = { tempRiseC = it }, valueRange = 5f..30f)
            }
        }

        item {
            BenchPanelCard {
                Text("Pre-Manufacturing DRC & Gerber Checklist (${checkedRules.size}/${drcChecklist.size})", style = MaterialTheme.typography.titleMedium)
                drcChecklist.forEachIndexed { idx, rule ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = idx in checkedRules,
                            onCheckedChange = { checkedRules = if (idx in checkedRules) checkedRules - idx else checkedRules + idx }
                        )
                        Text(rule, style = MaterialTheme.typography.bodySmall)
                    }
                }
                CrispOutlinedPillButton(
                    text = "PCB Foundations Lesson",
                    onClick = { onNavigate("lesson/pcb_foundations") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun ProgrammingStudioScreen(
    vm: RoboBenchViewModel,
    onNavigate: (String) -> Unit
) {
    val snippets by vm.codeSnippets.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current

    var selectedTemplateId by rememberSaveable { mutableStateOf(ProjectAndCodeCatalog.codeTemplates.first().id) }
    val activeTemplate = ProjectAndCodeCatalog.codeTemplates.firstOrNull { it.id == selectedTemplateId } ?: ProjectAndCodeCatalog.codeTemplates.first()

    var editorTitle by rememberSaveable(selectedTemplateId) { mutableStateOf(activeTemplate.title) }
    var editorCode by rememberSaveable(selectedTemplateId) { mutableStateOf(activeTemplate.code) }
    var actionNotice by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("programming_studio_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Programming Studio & Firmware Generator", style = MaterialTheme.typography.headlineSmall)
            Text("Generate, customize, copy, save, and debug Arduino, ESP32, STM32 HAL, MicroPython, and ROS 2 code.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ProjectAndCodeCatalog.codeTemplates) { tpl ->
                    FilterChip(
                        selected = tpl.id == selectedTemplateId,
                        onClick = { selectedTemplateId = tpl.id; actionNotice = null },
                        label = { Text("${tpl.platform}: ${tpl.title.take(18)}") }
                    )
                }
            }
        }

        item {
            BenchPanelCard(accentColor = MaterialTheme.colorScheme.primary) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    FidelityBadge(activeTemplate.platform, MaterialTheme.colorScheme.primary)
                    Text(activeTemplate.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
                Text(activeTemplate.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = editorTitle,
                    onValueChange = { editorTitle = it },
                    label = { Text("Snippet Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editorCode,
                    onValueChange = { editorCode = it },
                    label = { Text("Source Code Editor") },
                    textStyle = MonoCodeStyle,
                    minLines = 10,
                    maxLines = 18,
                    modifier = Modifier.fillMaxWidth().testTag("code_editor_field")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    CrispPillButton(
                        text = "Save",
                        onClick = {
                            vm.saveCodeSnippet(editorTitle.ifBlank { activeTemplate.title }, activeTemplate.platform, editorCode)
                            actionNotice = "Saved snippet locally (+15 XP)."
                        },
                        modifier = Modifier.weight(1f).testTag("save_code_snippet_btn")
                    )
                    CrispOutlinedPillButton(
                        text = "Copy",
                        onClick = {
                            clipboard.setText(AnnotatedString(editorCode))
                            actionNotice = "Copied code to clipboard."
                        },
                        modifier = Modifier.weight(1f)
                    )
                    CrispOutlinedPillButton(
                        text = "AI Debug",
                        onClick = {
                            vm.setAiMode(AiAssistantMode.CODE_DEBUGGER, "Code: $editorTitle (${activeTemplate.platform})")
                            onNavigate("ai_assistant")
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                actionNotice?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary) }
            }
        }

        if (snippets.isNotEmpty()) {
            item {
                BenchPanelCard {
                    Text("Saved Snippets (${snippets.size})", style = MaterialTheme.typography.titleMedium)
                    snippets.forEach { sn ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sn.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(sn.targetPlatform, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                CrispOutlinedPillButton(text = "Load", onClick = { editorTitle = sn.title; editorCode = sn.code })
                            }
                        }
                    }
                }
            }
        }
    }
}
