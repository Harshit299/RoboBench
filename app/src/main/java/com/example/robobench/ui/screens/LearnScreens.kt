package com.example.robobench.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.robobench.data.ai.AiAssistantMode
import com.example.robobench.data.catalog.CourseCatalog
import com.example.robobench.data.catalog.Difficulty
import com.example.robobench.data.catalog.VisualizerType
import com.example.robobench.domain.engine.ControlEngine
import com.example.robobench.domain.engine.ControlPlantType
import com.example.robobench.domain.engine.RoboticsEngine
import com.example.robobench.ui.RoboBenchViewModel
import com.example.robobench.ui.components.AccentIconTile
import com.example.robobench.ui.components.BenchPanelCard
import com.example.robobench.ui.components.CalloutInsightCard
import com.example.robobench.ui.components.CrispOutlinedPillButton
import com.example.robobench.ui.components.CrispPillButton
import com.example.robobench.ui.components.FidelityBadge
import com.example.robobench.ui.components.HeroBannerCard
import com.example.robobench.ui.components.ModernSectionHeader
import com.example.robobench.ui.components.OscilloscopePlot
import com.example.robobench.ui.components.PlotSeries
import com.example.robobench.ui.components.SegmentedPillBar
import com.example.robobench.ui.components.TelemetryMetricBox
import com.example.ui.theme.BenchAmber
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.MonoMetricStyle
import com.example.ui.theme.PhosphorCyan
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.TraceChannelA
import com.example.ui.theme.TraceChannelB
import com.example.ui.theme.TraceChannelC
import java.util.Locale
import kotlin.math.exp

@Composable
fun LearnCoursesScreen(
    vm: RoboBenchViewModel,
    onNavigate: (String) -> Unit
) {
    val progress by vm.lessonProgress.collectAsStateWithLifecycle()
    val completedIds = progress.filter { it.completed }.map { it.lessonId }.toSet()
    var filterDiff by rememberSaveable { mutableStateOf("All") }

    val filteredSubjects = CourseCatalog.subjects.filter {
        filterDiff == "All" || it.difficulty.label == filterDiff
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("learn_courses_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeroBannerCard(
                imageRes = R.drawable.img_banner_learn_1797157142073,
                eyebrow = "13 Interactive Tracks",
                title = "Engineering Academy",
                subtitle = "Visual concept labs, voice narration, and active recall drills.",
                accentColor = PhosphorCyan,
                height = 196.dp,
                footer = {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = PhosphorCyan.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, PhosphorCyan.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .clickable { onNavigate("roadmaps") }
                                .testTag("open_roadmaps_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Outlined.Route, contentDescription = null, tint = PhosphorCyan, modifier = Modifier.size(16.dp))
                                Text("Roadmaps", style = MaterialTheme.typography.labelMedium, color = Color(0xFFF8FAFC))
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = BenchAmber.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, BenchAmber.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .clickable { onNavigate("flashcards") }
                                .testTag("open_flashcards_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Outlined.Style, contentDescription = null, tint = BenchAmber, modifier = Modifier.size(16.dp))
                                Text("Flashcards", style = MaterialTheme.typography.labelMedium, color = Color(0xFFF8FAFC))
                            }
                        }
                    }
                }
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", Difficulty.BEGINNER.label, Difficulty.INTERMEDIATE.label, Difficulty.ADVANCED.label)) { d ->
                    FilterChip(
                        selected = filterDiff == d,
                        onClick = { filterDiff = d },
                        label = { Text(d) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PhosphorCyan.copy(alpha = 0.2f),
                            selectedLabelColor = PhosphorCyan
                        )
                    )
                }
            }
        }

        itemsIndexed(filteredSubjects, key = { _, s -> s.id }) { idx, subject ->
            val trackAccent = when (idx % 4) {
                0 -> PhosphorCyan
                1 -> BenchAmber
                2 -> SignalEmerald
                else -> ElectricViolet
            }
            val doneCount = subject.lessons.count { it.id in completedIds }
            val ratio = doneCount.toFloat() / subject.lessons.size.coerceAtLeast(1)

            BenchPanelCard(accentColor = trackAccent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(trackAccent.copy(alpha = 0.18f))
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = subject.code,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = trackAccent
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = subject.difficulty.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                color = trackAccent
                            )
                            Text(
                                text = "•  $doneCount/${subject.lessons.size} done",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = subject.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                    color = trackAccent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(subject.topicsCovered.take(4)) { topic ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                        ) {
                            Text(
                                text = topic,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                subject.lessons.forEach { lesson ->
                    val done = lesson.id in completedIds
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate("lesson/${lesson.id}") }
                            .testTag("lesson_card_${lesson.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            1.dp,
                            if (done) SignalEmerald.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${lesson.durationMinutes} min · ${lesson.visualizer.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            if (done) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = SignalEmerald,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(trackAccent.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.PlayArrow,
                                        contentDescription = "Start lesson",
                                        tint = trackAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveLessonScreen(
    lessonId: String,
    vm: RoboBenchViewModel,
    onNavigate: (String) -> Unit
) {
    val lesson = remember(lessonId) { CourseCatalog.findLesson(lessonId) }
    val prefs by vm.preferences.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var activeTab by rememberSaveable(lessonId) { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Live Lab", "Practice", "Quiz")

    // On-device Text-To-Speech narration
    var isSpeaking by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                ttsReady = true
            }
        }
        engine
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    // Quiz state
    var quizIndex by rememberSaveable(lessonId) { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable(lessonId) { mutableStateOf<Int?>(null) }
    var showHint by rememberSaveable(lessonId) { mutableStateOf(false) }
    var correctCount by rememberSaveable(lessonId) { mutableIntStateOf(0) }
    var quizFinished by rememberSaveable(lessonId) { mutableStateOf(false) }
    var flashcardSaved by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("lesson_detail_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sleek Compact Lesson Header
        item {
            BenchPanelCard(accentColor = PhosphorCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FidelityBadge("${lesson.difficulty.label} · ${lesson.durationMinutes} min", PhosphorCyan)
                    Surface(
                        shape = CircleShape,
                        color = if (isSpeaking) BenchAmber.copy(alpha = 0.22f) else PhosphorCyan.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, if (isSpeaking) BenchAmber else PhosphorCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .clickable {
                                if (isSpeaking) {
                                    tts.stop()
                                    isSpeaking = false
                                } else if (ttsReady) {
                                    tts.setSpeechRate(prefs.ttsSpeed)
                                    tts.speak(
                                        "${lesson.title}. ${lesson.explanation}. Practical example: ${lesson.practicalExample}",
                                        TextToSpeech.QUEUE_FLUSH,
                                        null,
                                        lesson.id
                                    )
                                    isSpeaking = true
                                }
                            }
                            .testTag("lesson_tts_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = "Narrate lesson",
                                tint = if (isSpeaking) BenchAmber else PhosphorCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isSpeaking) "Stop" else "Listen ${prefs.ttsSpeed}x",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSpeaking) BenchAmber else PhosphorCyan
                            )
                        }
                    }
                }
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                SegmentedPillBar(
                    items = tabs,
                    selectedIndex = activeTab,
                    onSelect = { activeTab = it }
                )
            }
        }

        // Tab 0: Overview (bite-sized visual concept, objectives & formula chips)
        if (activeTab == 0) {
            item {
                CalloutInsightCard(
                    label = "Core Concept",
                    body = lesson.explanation,
                    accent = PhosphorCyan,
                    icon = Icons.Default.Lightbulb
                )
            }
            item {
                BenchPanelCard {
                    ModernSectionHeader(title = "What You'll Master", accent = BenchAmber)
                    lesson.objectives.forEachIndexed { idx, obj ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(BenchAmber.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${idx + 1}",
                                    style = MonoMetricStyle.copy(fontSize = 11.sp),
                                    color = BenchAmber
                                )
                            }
                            Text(obj, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            item {
                BenchPanelCard(accentColor = ElectricViolet) {
                    ModernSectionHeader(title = "Key Equations", accent = ElectricViolet)
                    lesson.equations.forEach { (eq, desc) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = eq,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PhosphorCyan
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    CrispPillButton(
                        text = "Try Interactive Visualizer",
                        onClick = { activeTab = 1 },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Tab 1: Live Lab Visualizer
        if (activeTab == 1) {
            item {
                LessonInteractiveVisualizerCard(lesson.visualizer)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CrispOutlinedPillButton(
                        text = "Calculators",
                        icon = Icons.Outlined.Calculate,
                        onClick = { onNavigate("electronics_lab") },
                        modifier = Modifier.weight(1f)
                    )
                    CrispPillButton(
                        text = "Full Lab",
                        icon = Icons.Outlined.Science,
                        onClick = { onNavigate(lesson.relatedSimRoute) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Tab 2: Practical Example & AI Tutor
        if (activeTab == 2) {
            item {
                CalloutInsightCard(
                    label = "Real-World Engineering",
                    body = lesson.practicalExample,
                    accent = BenchAmber,
                    icon = Icons.Default.Bolt
                )
            }
            item {
                CalloutInsightCard(
                    label = "Key Takeaway",
                    body = lesson.summary,
                    accent = SignalEmerald,
                    icon = Icons.Default.AutoAwesome
                )
            }
            item {
                BenchPanelCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        CrispOutlinedPillButton(
                            text = if (flashcardSaved) "Saved ✓" else "+ Flashcard",
                            onClick = {
                                val firstEq = lesson.equations.firstOrNull()
                                vm.addFlashcard(
                                    deck = lesson.title,
                                    front = "Explain: ${lesson.title}",
                                    back = lesson.summary,
                                    formula = firstEq?.first ?: ""
                                )
                                flashcardSaved = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_lesson_flashcard")
                        )
                        CrispPillButton(
                            text = "Ask Tutor",
                            icon = Icons.Outlined.Psychology,
                            onClick = {
                                vm.setAiMode(AiAssistantMode.LEARNING, "Lesson: ${lesson.title}")
                                onNavigate("ai_assistant")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ask_ai_tutor_btn")
                        )
                    }
                }
            }
        }

        // Tab 3: Interactive 10-MCQ Quiz
        if (activeTab == 3 && lesson.quizzes.isNotEmpty()) {
            item {
                if (quizFinished) {
                    val pct = ((correctCount.toFloat() / lesson.quizzes.size.coerceAtLeast(1)) * 100f).toInt()
                    BenchPanelCard(accentColor = SignalEmerald) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Quiz Completed!", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                            FidelityBadge("+40 XP Earned", SignalEmerald)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            TelemetryMetricBox("Score", "$correctCount / ${lesson.quizzes.size}", SignalEmerald, Modifier.weight(1f))
                            TelemetryMetricBox("Accuracy", "$pct%", PhosphorCyan, Modifier.weight(1f))
                        }
                        CalloutInsightCard(
                            label = if (pct >= 70) "Strong Mastery" else "Keep Practicing",
                            body = if (pct >= 70) {
                                "Great work! You mastered ${lesson.title} with $correctCount out of ${lesson.quizzes.size} correct answers."
                            } else {
                                "Review the Core Concept and Live Lab tabs, then retake the quiz to aim for 70%+."
                            },
                            accent = if (pct >= 70) SignalEmerald else BenchAmber
                        )
                        CrispPillButton(
                            text = "Retake 10-Question Quiz",
                            onClick = {
                                quizIndex = 0
                                selectedOption = null
                                showHint = false
                                correctCount = 0
                                quizFinished = false
                            },
                            modifier = Modifier.fillMaxWidth().testTag("quiz_retake_btn")
                        )
                    }
                } else {
                    val q = lesson.quizzes[quizIndex.coerceIn(0, lesson.quizzes.lastIndex)]
                    BenchPanelCard(accentColor = SignalEmerald) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Question ${quizIndex + 1} of ${lesson.quizzes.size}",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            FidelityBadge("Score $correctCount/${lesson.quizzes.size} · ${q.typeLabel}", BenchAmber)
                        }
                        LinearProgressIndicator(
                            progress = { (quizIndex + 1).toFloat() / lesson.quizzes.size.coerceAtLeast(1) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = SignalEmerald,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Text(
                            text = q.prompt,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                        q.options.forEachIndexed { idx, opt ->
                            val isChosen = selectedOption == idx
                            val isCorrect = idx == q.correctIndex
                            val borderColor = when {
                                selectedOption == null -> MaterialTheme.colorScheme.outline
                                isCorrect -> SignalEmerald
                                isChosen -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            val letter = ('A' + idx).toString()
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = selectedOption == null) {
                                        selectedOption = idx
                                        if (idx == q.correctIndex) correctCount++
                                    }
                                    .testTag("quiz_option_$idx"),
                                shape = RoundedCornerShape(16.dp),
                                color = when {
                                    selectedOption != null && isCorrect -> SignalEmerald.copy(alpha = 0.14f)
                                    selectedOption != null && isChosen -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                },
                                border = BorderStroke(1.5.dp, borderColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(13.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(borderColor.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(letter, style = MaterialTheme.typography.labelMedium, color = borderColor)
                                    }
                                    Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        if (selectedOption == null) {
                            OutlinedButton(onClick = { showHint = !showHint }, shape = CircleShape) {
                                Text(if (showHint) "Hide Hint" else "Need a Hint?")
                            }
                            AnimatedVisibility(visible = showHint) {
                                CalloutInsightCard(label = "Hint", body = q.hint, accent = BenchAmber)
                            }
                        } else {
                            val right = selectedOption == q.correctIndex
                            CalloutInsightCard(
                                label = if (right) "Correct!" else "Explanation",
                                body = q.explanation,
                                accent = if (right) SignalEmerald else MaterialTheme.colorScheme.error
                            )
                            Button(
                                onClick = {
                                    if (quizIndex < lesson.quizzes.lastIndex) {
                                        quizIndex++
                                        selectedOption = null
                                        showHint = false
                                    } else {
                                        val score = ((correctCount.toFloat() / lesson.quizzes.size) * 100f).toInt()
                                        vm.recordLessonCompletion(lesson.id, lesson.subjectId, score)
                                        quizFinished = true
                                    }
                                },
                                shape = CircleShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_next_or_complete")
                            ) {
                                Text(if (quizIndex < lesson.quizzes.lastIndex) "Next Question →" else "Finish Quiz & Claim +40 XP")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonInteractiveVisualizerCard(type: VisualizerType) {
    var paramA by rememberSaveable(type) { mutableFloatStateOf(5.0f) }
    var paramB by rememberSaveable(type) { mutableFloatStateOf(50.0f) }
    var supplyVolts by rememberSaveable(type) { mutableFloatStateOf(5.0f) }
    var rcDischarging by rememberSaveable(type) { mutableStateOf(false) }
    var gateA by rememberSaveable(type) { mutableStateOf(true) }
    var gateB by rememberSaveable(type) { mutableStateOf(false) }

    BenchPanelCard(accentColor = PhosphorCyan) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = type.label,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            FidelityBadge("Interactive", PhosphorCyan)
        }
        when (type) {
            VisualizerType.OHMS_CURRENT -> {
                val r = (paramB * 10f).coerceAtLeast(50f)
                val currentMa = (paramA / r) * 1000f
                val powerMw = paramA * currentMa
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TelemetryMetricBox("Voltage", String.format("%.1f V", paramA), TraceChannelA, Modifier.weight(1f))
                    TelemetryMetricBox("Resistance", "${r.toInt()} Ω", TraceChannelB, Modifier.weight(1f))
                    TelemetryMetricBox("Current", String.format("%.1f mA", currentMa), TraceChannelC, Modifier.weight(1f))
                }
                Text("Supply Voltage: ${String.format("%.1f V", paramA)} · Power: ${String.format("%.1f mW", powerMw)}", style = MaterialTheme.typography.bodySmall)
                Slider(value = paramA, onValueChange = { paramA = it }, valueRange = 1f..12f)
                Text("Resistance: ${r.toInt()} Ω", style = MaterialTheme.typography.bodySmall)
                Slider(value = paramB, onValueChange = { paramB = it }, valueRange = 5f..100f)
            }
            VisualizerType.RC_TRANSIENT -> {
                val vs = supplyVolts.toDouble().coerceAtLeast(1.0)
                val rKohm = paramA.toDouble().coerceAtLeast(0.5)
                val cUf = paramB.toDouble().coerceAtLeast(5.0)
                val tauMs = rKohm * cUf // (kΩ * µF = ms)
                val peakCurrentMa = vs / rKohm
                val tFullMs = 5.0 * tauMs
                val voltageSamples = (0..60).map { i ->
                    val t = tFullMs * i / 60.0
                    val vc = if (rcDischarging) {
                        vs * exp(-t / tauMs.coerceAtLeast(1.0))
                    } else {
                        vs * (1.0 - exp(-t / tauMs.coerceAtLeast(1.0)))
                    }
                    t to vc
                }
                val currentSamples = (0..60).map { i ->
                    val t = tFullMs * i / 60.0
                    val iMa = peakCurrentMa * exp(-t / tauMs.coerceAtLeast(1.0))
                    t to iMa
                }

                SegmentedPillBar(
                    items = listOf("Charging", "Discharging"),
                    selectedIndex = if (rcDischarging) 1 else 0,
                    onSelect = { rcDischarging = (it == 1) }
                )

                OscilloscopePlot(
                    series = listOf(
                        PlotSeries("Vc(V)", TraceChannelA, voltageSamples),
                        PlotSeries("I(mA)", TraceChannelB, currentSamples)
                    ),
                    xLabel = "Time (ms)",
                    yLabel = "Vc (0–${String.format("%.1f", vs)}V) & I (mA)",
                    dualYAxis = true,
                    yAxisMin = 0.0,
                    yAxisMax = vs,
                    secondaryYAxisMax = peakCurrentMa
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TelemetryMetricBox("τ = RC", "${tauMs.toInt()} ms", TraceChannelA, Modifier.weight(1f))
                    TelemetryMetricBox("Peak I", String.format("%.2f mA", peakCurrentMa), TraceChannelB, Modifier.weight(1f))
                    TelemetryMetricBox("5τ (99%)", "${tFullMs.toInt()} ms", TraceChannelC, Modifier.weight(1f))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Supply voltage (Vs)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${String.format("%.1f", vs)} V", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Slider(value = supplyVolts, onValueChange = { supplyVolts = it }, valueRange = 1f..24f)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Resistance (R)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${String.format("%.1f", rKohm)} kΩ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Slider(value = paramA, onValueChange = { paramA = it }, valueRange = 0.5f..20f)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Capacitance (C)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${cUf.toInt()} µF", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Slider(value = paramB, onValueChange = { paramB = it }, valueRange = 10f..100f)
            }
            VisualizerType.PWM_WAVEFORM -> {
                val duty = paramB.coerceIn(5f, 95f)
                val points = mutableListOf<Pair<Double, Double>>()
                for (cycle in 0..2) {
                    val base = cycle * 100.0
                    points.add(base to 0.0)
                    points.add(base to 5.0)
                    points.add(base + duty to 5.0)
                    points.add(base + duty to 0.0)
                    points.add(base + 100.0 to 0.0)
                }
                val avgV = 5.0 * duty / 100.0
                OscilloscopePlot(
                    series = listOf(
                        PlotSeries("PWM", TraceChannelA, points),
                        PlotSeries("Vavg", TraceChannelB, listOf(0.0 to avgV, 300.0 to avgV))
                    ),
                    xLabel = "3 Periods",
                    yLabel = "Logic 0–5V"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TelemetryMetricBox("Duty", "${duty.toInt()}%", TraceChannelA, Modifier.weight(1f))
                    TelemetryMetricBox("Avg Voltage", String.format("%.2f V", avgV), TraceChannelB, Modifier.weight(1f))
                }
                Slider(value = paramB, onValueChange = { paramB = it }, valueRange = 5f..95f)
            }
            VisualizerType.LOGIC_GATES -> {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(selected = gateA, onClick = { gateA = !gateA }, shape = CircleShape, label = { Text("Input A = ${if (gateA) 1 else 0}") })
                    FilterChip(selected = gateB, onClick = { gateB = !gateB }, shape = CircleShape, label = { Text("Input B = ${if (gateB) 1 else 0}") })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TelemetryMetricBox("AND", if (gateA && gateB) "HIGH" else "LOW", TraceChannelA, Modifier.weight(1f))
                    TelemetryMetricBox("OR", if (gateA || gateB) "HIGH" else "LOW", TraceChannelB, Modifier.weight(1f))
                    TelemetryMetricBox("XOR", if (gateA xor gateB) "HIGH" else "LOW", TraceChannelC, Modifier.weight(1f))
                }
            }
            VisualizerType.OP_AMP_GAIN -> {
                val gain = 1.0 + (paramB / paramA.coerceAtLeast(1f))
                val vOut = (0.5 * gain).coerceAtMost(12.0)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TelemetryMetricBox("Gain Av", String.format("%.2f×", gain), TraceChannelA, Modifier.weight(1f))
                    TelemetryMetricBox("Vout (0.5V)", String.format("%.2f V", vOut), if (vOut >= 12.0) MaterialTheme.colorScheme.error else TraceChannelC, Modifier.weight(1f))
                }
                Text("Feedback Rf: ${paramB.toInt()} kΩ  /  Rin: ${paramA.toInt()} kΩ", style = MaterialTheme.typography.bodySmall)
                Slider(value = paramB, onValueChange = { paramB = it }, valueRange = 5f..100f)
            }
            VisualizerType.DIODE_CONDUCTION -> {
                val vApplied = paramA.coerceIn(0f, 5f)
                val iMa = if (vApplied > 0.7f) ((vApplied - 0.7f) / 0.1f) else 0f
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TelemetryMetricBox("V_anode", String.format("%.2f V", vApplied), TraceChannelA, Modifier.weight(1f))
                    TelemetryMetricBox("State", if (vApplied > 0.7f) "ON" else "OFF", if (vApplied > 0.7f) TraceChannelC else TraceChannelB, Modifier.weight(1f))
                    TelemetryMetricBox("Current", String.format("%.1f mA", iMa), TraceChannelA, Modifier.weight(1f))
                }
                Slider(value = paramA, onValueChange = { paramA = it }, valueRange = 0f..5f)
            }
            VisualizerType.PID_STEP -> {
                val sim = ControlEngine.simulatePid(ControlPlantType.DC_MOTOR_SPEED, kp = (paramA * 0.5).coerceAtLeast(0.2), ki = 1.8, kd = 0.08)
                OscilloscopePlot(
                    series = listOf(
                        PlotSeries("Setpoint", TraceChannelB, sim.samples.map { it.timeS to it.setpoint }),
                        PlotSeries("Response", TraceChannelA, sim.samples.map { it.timeS to it.output })
                    ),
                    xLabel = "Time (s)",
                    yLabel = "RPM"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TelemetryMetricBox("Kp Gain", String.format("%.2f", paramA * 0.5), TraceChannelA, Modifier.weight(1f))
                    TelemetryMetricBox("Overshoot", String.format("%.1f%%", sim.overshootPercent), TraceChannelB, Modifier.weight(1f))
                }
                Slider(value = paramA, onValueChange = { paramA = it }, valueRange = 0.5f..8f)
            }
            VisualizerType.ARM_KINEMATICS -> {
                val fk = RoboticsEngine.forwardKinematics2Link(1.0, 0.8, paramA * 10.0, paramB.toDouble())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TelemetryMetricBox("End X", String.format("%.2f m", fk.endX), TraceChannelA, Modifier.weight(1f))
                    TelemetryMetricBox("End Y", String.format("%.2f m", fk.endY), TraceChannelB, Modifier.weight(1f))
                    TelemetryMetricBox("det(J)", String.format("%.2f", fk.jacobianDet), if (fk.isNearSingularity) MaterialTheme.colorScheme.error else TraceChannelC, Modifier.weight(1f))
                }
                Slider(value = paramB, onValueChange = { paramB = it }, valueRange = 0f..170f)
            }
        }
    }
}

@Composable
fun FlashcardsScreen(vm: RoboBenchViewModel) {
    val cards by vm.flashcards.collectAsStateWithLifecycle()
    var currentIdx by rememberSaveable { mutableIntStateOf(0) }
    var revealed by rememberSaveable { mutableStateOf(false) }
    var newFront by rememberSaveable { mutableStateOf("") }
    var newBack by rememberSaveable { mutableStateOf("") }
    var newFormula by rememberSaveable { mutableStateOf("") }

    val card = cards.getOrNull(currentIdx.coerceIn(0, (cards.size - 1).coerceAtLeast(0)))

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("flashcards_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ModernSectionHeader(
                title = "Active Recall Flashcards",
                subtitle = "${cards.size} cards · SM-2 Spaced Repetition",
                accent = PhosphorCyan
            )
        }

        if (card != null) {
            item {
                BenchPanelCard(accentColor = PhosphorCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FidelityBadge(card.deckName, PhosphorCyan)
                        Text(
                            "${currentIdx + 1} / ${cards.size}  ·  Rep ${card.repetitions}",
                            style = MonoMetricStyle.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (currentIdx + 1).toFloat() / cards.size.coerceAtLeast(1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape),
                        color = PhosphorCyan,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = card.front,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    AnimatedVisibility(visible = revealed) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (card.formula.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = BenchAmber.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, BenchAmber.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = card.formula,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = BenchAmber,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            CalloutInsightCard(label = "Answer", body = card.back, accent = SignalEmerald)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                CrispOutlinedPillButton(
                                    text = "Hard (1d)",
                                    onClick = {
                                        vm.reviewFlashcard(card, 2)
                                        revealed = false
                                        currentIdx = (currentIdx + 1) % cards.size
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                CrispPillButton(
                                    text = "Got It (+10 XP)",
                                    onClick = {
                                        vm.reviewFlashcard(card, 4)
                                        revealed = false
                                        currentIdx = (currentIdx + 1) % cards.size
                                    },
                                    containerColor = SignalEmerald,
                                    contentColor = Color(0xFF011F16),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("flashcard_good_btn")
                                )
                            }
                        }
                    }
                    if (!revealed) {
                        Button(
                            onClick = { revealed = true },
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("flashcard_reveal_btn")
                        ) { Text("Flip Card") }
                    }
                }
            }
        }

        item {
            BenchPanelCard {
                ModernSectionHeader(title = "Create Custom Card", accent = BenchAmber)
                OutlinedTextField(value = newFront, onValueChange = { newFront = it }, label = { Text("Question / Concept") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = newFormula, onValueChange = { newFormula = it }, label = { Text("Formula (Optional)") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = newBack, onValueChange = { newBack = it }, label = { Text("Answer") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (newFront.isNotBlank() && newBack.isNotBlank()) {
                            vm.addFlashcard("Custom Engineering", newFront.trim(), newBack.trim(), newFormula.trim())
                            newFront = ""; newBack = ""; newFormula = ""
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_flashcard_btn")
                ) { Text("Save to Deck") }
            }
        }
    }
}

@Composable
fun LearningRoadmapsScreen(
    vm: RoboBenchViewModel,
    onNavigate: (String) -> Unit
) {
    val roadmaps by vm.roadmaps.collectAsStateWithLifecycle()
    var customGoal by rememberSaveable { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("roadmaps_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            BenchPanelCard(accentColor = BenchAmber) {
                ModernSectionHeader(
                    title = "Build a Custom Roadmap",
                    subtitle = "Generate a step-by-step lab sequence for any goal",
                    accent = BenchAmber
                )
                OutlinedTextField(
                    value = customGoal,
                    onValueChange = { customGoal = it },
                    label = { Text("Goal (e.g. Self-Balancing Robot or STM32)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (customGoal.isNotBlank()) {
                            vm.createCustomRoadmap(
                                goal = customGoal.trim(),
                                desc = "Structured multi-lab engineering path tailored to ${customGoal.trim()}.",
                                steps = listOf(
                                    "Review Core Electrical & Signal Foundations" to "lesson/ee_ohms_law",
                                    "Verify Component Specs & Logic Levels" to "component_lib",
                                    "Calculate Power, Timing & Sensor Parameters" to "electronics_lab",
                                    "Build & Validate Circuit in Studio" to "circuit_builder",
                                    "Tune Control Loop & Export Firmware" to "control_lab"
                                )
                            )
                            customGoal = ""
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_roadmap_btn")
                ) { Text("Generate Roadmap") }
            }
        }

        items(roadmaps, key = { it.id }) { roadmap ->
            val steps = roadmap.stepsSerialized.split(";;").filter { it.isNotBlank() }.map { it.split("|") }
            val done = steps.count { it.firstOrNull() == "done" }
            BenchPanelCard(accentColor = PhosphorCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(roadmap.goalTitle, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    FidelityBadge("$done/${steps.size}", SignalEmerald)
                }
                LinearProgressIndicator(
                    progress = { done.toFloat() / steps.size.coerceAtLeast(1) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = SignalEmerald,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                steps.forEachIndexed { idx, tokens ->
                    if (tokens.size >= 3) {
                        val isDone = tokens[0] == "done"
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = isDone, onCheckedChange = { vm.toggleRoadmapStep(roadmap, idx) })
                                Text(
                                    text = tokens[1],
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onNavigate(tokens[2]) }
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = PhosphorCyan.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .clickable { onNavigate(tokens[2]) }
                                        .padding(end = 6.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Open step",
                                        tint = PhosphorCyan,
                                        modifier = Modifier.padding(6.dp).size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
