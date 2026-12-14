package com.example.robobench.ui.screens

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.robobench.domain.engine.Arm3DFkResult
import com.example.robobench.domain.engine.ControlEngine
import com.example.robobench.domain.engine.ControlPlantType
import com.example.robobench.domain.engine.GridCell
import com.example.robobench.domain.engine.PathAlgorithm
import com.example.robobench.domain.engine.RoboticsEngine
import com.example.robobench.domain.engine.TrajectoryProfileType
import com.example.robobench.domain.engine.Vec3
import com.example.robobench.ui.RoboBenchViewModel
import com.example.robobench.ui.components.BenchPanelCard
import com.example.robobench.ui.components.CalloutInsightCard
import com.example.robobench.ui.components.CrispOutlinedPillButton
import com.example.robobench.ui.components.CrispPillButton
import com.example.robobench.ui.components.FidelityBadge
import com.example.robobench.ui.components.ModernSectionHeader
import com.example.robobench.ui.components.OscilloscopePlot
import com.example.robobench.ui.components.PlotSeries
import com.example.robobench.ui.components.SegmentedPillBar
import com.example.robobench.ui.components.TelemetryMetricBox
import com.example.ui.theme.BenchAmber
import com.example.ui.theme.InstrumentDarkBg
import com.example.ui.theme.InstrumentGridLine
import com.example.ui.theme.PhosphorCyan
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.TraceChannelA
import com.example.ui.theme.TraceChannelB
import com.example.ui.theme.TraceChannelC
import com.example.ui.theme.TraceChannelD
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RoboticsLabScreen(
    vm: RoboBenchViewModel,
    onNavigate: (String) -> Unit
) {
    val state by vm.roboticsState.collectAsStateWithLifecycle()

    // 0 = Arm FK/IK, 1 = Trajectory Planner (2D 2-DOF & 3D 3-DOF), 2 = Mobile & Path
    var activeTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val safeTab = activeTabIndex.coerceIn(0, 2)

    // Trajectory Planner state — separate presets & sliders for 2-DOF (2D) and 3-DOF (3D) arms
    var trajDofIndex by rememberSaveable { mutableIntStateOf(0) } // 0 = 2-DOF (2D), 1 = 3-DOF (3D)
    var trajProfileIndex by rememberSaveable { mutableIntStateOf(1) } // 0 = Linear, 1 = Cubic, 2 = Quintic
    var trajDurationS by rememberSaveable { mutableFloatStateOf(2.0f) }
    var trajPlayProgress by rememberSaveable { mutableFloatStateOf(0.5f) } // 0f..1f
    var trajPlaying by rememberSaveable { mutableStateOf(false) }

    // 3D Orbit Camera angles for 3-DOF spatial arm
    var camYawDeg by rememberSaveable { mutableFloatStateOf(38f) }
    var camPitchDeg by rememberSaveable { mutableFloatStateOf(26f) }

    // Separate joint angle configs for 2-DOF planar arm
    var dof2Start1 by rememberSaveable { mutableFloatStateOf(15f) }
    var dof2Target1 by rememberSaveable { mutableFloatStateOf(95f) }
    var dof2Start2 by rememberSaveable { mutableFloatStateOf(-25f) }
    var dof2Target2 by rememberSaveable { mutableFloatStateOf(65f) }

    // Separate joint angle configs for 3-DOF spatial arm:
    // θ1 = Horizontal Base Yaw, θ2 = Vertical Shoulder Pitch, θ3 = Vertical Elbow Pitch
    var dof3Start1 by rememberSaveable { mutableFloatStateOf(-45f) }
    var dof3Target1 by rememberSaveable { mutableFloatStateOf(70f) }
    var dof3Start2 by rememberSaveable { mutableFloatStateOf(20f) }
    var dof3Target2 by rememberSaveable { mutableFloatStateOf(68f) }
    var dof3Start3 by rememberSaveable { mutableFloatStateOf(-15f) }
    var dof3Target3 by rememberSaveable { mutableFloatStateOf(-60f) }

    LaunchedEffect(trajPlaying, trajDurationS) {
        while (trajPlaying) {
            delay(33L)
            val step = 0.033f / trajDurationS.coerceAtLeast(0.5f)
            val next = trajPlayProgress + step
            trajPlayProgress = if (next > 1f) 0f else next
        }
    }

    val fk = remember(state.l1, state.l2, state.theta1Deg, state.theta2Deg) {
        RoboticsEngine.forwardKinematics2Link(
            state.l1.toDouble(), state.l2.toDouble(),
            state.theta1Deg.toDouble(), state.theta2Deg.toDouble()
        )
    }
    var ikNotice by remember { mutableStateOf<String?>(null) }

    val diffRes = remember(state.wheelRadiusCm, state.wheelBaseCm, state.leftRpm, state.rightRpm) {
        RoboticsEngine.differentialDrive(
            state.wheelRadiusCm / 100.0, state.wheelBaseCm / 100.0,
            state.leftRpm.toDouble(), state.rightRpm.toDouble()
        )
    }
    val pathRes = remember(
        state.gridRows, state.gridCols, state.obstacles,
        state.pathAlgorithm, state.startCell, state.goalCell
    ) {
        RoboticsEngine.planPath(
            state.gridRows, state.gridCols, state.obstacles,
            state.startCell, state.goalCell, state.pathAlgorithm
        )
    }

    val activeDof = if (trajDofIndex == 0) 2 else 3
    val activeProfile = TrajectoryProfileType.entries[trajProfileIndex]
    val trajStartList = if (activeDof == 2) {
        listOf(dof2Start1.toDouble(), dof2Start2.toDouble())
    } else {
        listOf(dof3Start1.toDouble(), dof3Start2.toDouble(), dof3Start3.toDouble())
    }
    val trajTargetList = if (activeDof == 2) {
        listOf(dof2Target1.toDouble(), dof2Target2.toDouble())
    } else {
        listOf(dof3Target1.toDouble(), dof3Target2.toDouble(), dof3Target3.toDouble())
    }
    val trajResult = remember(activeDof, activeProfile, trajStartList, trajTargetList, trajDurationS) {
        RoboticsEngine.planArmTrajectory(
            dof = activeDof,
            profile = activeProfile,
            startAnglesDeg = trajStartList,
            targetAnglesDeg = trajTargetList,
            durationS = trajDurationS.toDouble(),
            steps = 60
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("robotics_lab_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SegmentedPillBar(
                items = listOf("FK / IK", "Trajectory", "Mobile"),
                selectedIndex = safeTab,
                onSelect = { activeTabIndex = it },
                modifier = Modifier.testTag("robotics_tab_bar")
            )
        }

        // TAB 0: 2-Link Manipulator FK / IK (with independent L1 and L2 sliders)
        if (safeTab == 0) {
            item {
                BenchPanelCard(accentColor = MaterialTheme.colorScheme.primary) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "2-DOF Planar Arm",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        FidelityBadge("2D FK / IK", MaterialTheme.colorScheme.tertiary)
                    }
                    val gridCol = InstrumentGridLine
                    val primaryCol = TraceChannelA
                    val secondaryCol = TraceChannelB
                    val tertiaryCol = TraceChannelC
                    val errCol = MaterialTheme.colorScheme.error

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(225.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(InstrumentDarkBg)
                            .pointerInput(state.l1, state.l2) {
                                detectTapGestures { offset ->
                                    val cx = size.width * 0.5f
                                    val cy = size.height * 0.65f
                                    val maxR = (state.l1 + state.l2).coerceAtLeast(1.2f)
                                    val scale = (minOf(size.width * 0.42f, size.height * 0.54f)) / maxR
                                    val tx = (offset.x - cx) / scale
                                    val ty = (cy - offset.y) / scale
                                    val ik = RoboticsEngine.inverseKinematics2Link(
                                        state.l1.toDouble(), state.l2.toDouble(), tx.toDouble(), ty.toDouble()
                                    )
                                    if (ik.reachable) {
                                        vm.updateRoboticsArm(t1 = ik.theta1Deg.toFloat(), t2 = ik.theta2Deg.toFloat())
                                    }
                                    ikNotice = ik.message
                                }
                            }
                    ) {
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.65f
                        val maxR = (state.l1 + state.l2).coerceAtLeast(1.2f)
                        val scale = (minOf(size.width * 0.42f, size.height * 0.54f)) / maxR

                        drawLine(gridCol, Offset(0f, cy), Offset(size.width, cy), 1.5f)
                        drawLine(gridCol, Offset(cx, 0f), Offset(cx, size.height), 1.5f)
                        // Outer reach boundary (L1 + L2)
                        drawCircle(
                            gridCol.copy(alpha = 0.65f),
                            radius = (state.l1 + state.l2) * scale,
                            center = Offset(cx, cy),
                            style = Stroke(1.5f)
                        )
                        // Inner dead-zone boundary (|L1 - L2|)
                        val innerR = abs(state.l1 - state.l2)
                        if (innerR > 0.05f) {
                            drawCircle(
                                errCol.copy(alpha = 0.45f),
                                radius = innerR * scale,
                                center = Offset(cx, cy),
                                style = Stroke(
                                    width = 1.5f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                                )
                            )
                        }

                        val p0 = Offset(cx, cy)
                        val p1 = Offset(cx + (fk.x1 * scale).toFloat(), cy - (fk.y1 * scale).toFloat())
                        val p2 = Offset(cx + (fk.x2 * scale).toFloat(), cy - (fk.y2 * scale).toFloat())

                        drawLine(primaryCol, p0, p1, strokeWidth = 10f, cap = StrokeCap.Round)
                        drawLine(secondaryCol, p1, p2, strokeWidth = 8f, cap = StrokeCap.Round)
                        drawCircle(tertiaryCol, 10f, p0)
                        drawCircle(primaryCol, 8f, p1)
                        drawCircle(if (fk.isNearSingularity) errCol else secondaryCol, 9f, p2)
                    }
                    Text(
                        "Tap inside the reach ring to solve analytical Inverse Kinematics (IK).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    ikNotice?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary) }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TelemetryMetricBox("End (X, Y)", "${String.format("%.2f", fk.endX)}, ${String.format("%.2f", fk.endY)} m", TraceChannelA, Modifier.weight(1f))
                        TelemetryMetricBox("det(J)", String.format("%.2f", fk.jacobianDet), if (fk.isNearSingularity) MaterialTheme.colorScheme.error else TraceChannelC, Modifier.weight(1f))
                    }
                    if (fk.isNearSingularity) {
                        CalloutInsightCard(
                            label = "Singularity Alert",
                            body = "Near kinematic singularity (θ₂ ≈ 0° or 180°): Jacobian loses rank.",
                            accent = MaterialTheme.colorScheme.error
                        )
                    }

                    Text("Joint θ₁: ${state.theta1Deg.toInt()}°", style = MaterialTheme.typography.labelMedium, color = TraceChannelA)
                    Slider(value = state.theta1Deg, onValueChange = { vm.updateRoboticsArm(t1 = it) }, valueRange = -150f..150f)

                    Text("Joint θ₂: ${state.theta2Deg.toInt()}°", style = MaterialTheme.typography.labelMedium, color = TraceChannelB)
                    Slider(value = state.theta2Deg, onValueChange = { vm.updateRoboticsArm(t2 = it) }, valueRange = -165f..165f)

                    Text("Link 1 Length L₁ = ${String.format("%.2f", state.l1)} m", style = MaterialTheme.typography.labelMedium, color = PhosphorCyan)
                    Slider(
                        value = state.l1,
                        onValueChange = { vm.updateRoboticsArm(l1 = it) },
                        valueRange = 0.4f..1.8f,
                        modifier = Modifier.testTag("arm_l1_slider")
                    )

                    Text("Link 2 Length L₂ = ${String.format("%.2f", state.l2)} m", style = MaterialTheme.typography.labelMedium, color = BenchAmber)
                    Slider(
                        value = state.l2,
                        onValueChange = { vm.updateRoboticsArm(l2 = it) },
                        valueRange = 0.4f..1.8f,
                        modifier = Modifier.testTag("arm_l2_slider")
                    )

                    CrispPillButton(
                        text = "Open 2D / 3D Trajectory Planner",
                        onClick = { activeTabIndex = 1 },
                        modifier = Modifier.fillMaxWidth().testTag("open_trajectory_planner_cta")
                    )
                }
            }
        }

        // TAB 1: Dedicated 2-DOF (2D) & 3-DOF (3D) Trajectory Planner (Linear, Cubic, Quintic)
        if (safeTab == 1) {
            item {
                BenchPanelCard(accentColor = PhosphorCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Arm Trajectory Planner",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        FidelityBadge(
                            if (activeDof == 2) "2-DOF 2D · ${activeProfile.label}" else "3-DOF 3D · ${activeProfile.label}",
                            BenchAmber
                        )
                    }

                    Text("Manipulator Configuration", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    SegmentedPillBar(
                        items = listOf("2-DOF (2D)", "3-DOF (3D)"),
                        selectedIndex = trajDofIndex,
                        onSelect = { trajDofIndex = it },
                        modifier = Modifier.testTag("trajectory_dof_selector")
                    )

                    Text("Interpolation Law", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    SegmentedPillBar(
                        items = listOf("Linear", "Cubic", "Quintic"),
                        selectedIndex = trajProfileIndex,
                        onSelect = { trajProfileIndex = it },
                        modifier = Modifier.testTag("trajectory_profile_selector")
                    )

                    val sampleIdx = (trajPlayProgress * 60).toInt().coerceIn(0, 60)
                    val curTimeS = trajPlayProgress * trajDurationS
                    val curAngles = trajResult.joints.map { it.position[sampleIdx].second }

                    if (activeDof == 2) {
                        // 2-DOF Arm visualized in 2D
                        val gridCol = InstrumentGridLine
                        val link1Col = TraceChannelA
                        val link2Col = TraceChannelB

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(215.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(InstrumentDarkBg)
                        ) {
                            val cx = size.width * 0.5f
                            val cy = size.height * 0.70f
                            val scale = size.height * 0.25f
                            val l1 = state.l1.toDouble().coerceIn(0.6, 1.4)
                            val l2 = state.l2.toDouble().coerceIn(0.5, 1.2)
                            val dashed = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))

                            drawLine(gridCol, Offset(0f, cy), Offset(size.width, cy), 1.5f)
                            drawLine(gridCol, Offset(cx, 0f), Offset(cx, size.height), 1.5f)

                            fun pt(x: Double, y: Double) = Offset(cx + (x * scale).toFloat(), cy - (y * scale).toFloat())
                            val p0 = Offset(cx, cy)

                            // Ghost target pose
                            val tgtFk = RoboticsEngine.forwardKinematics2Link(l1, l2, trajTargetList[0], trajTargetList[1])
                            val t1p = pt(tgtFk.x1, tgtFk.y1)
                            val t2p = pt(tgtFk.x2, tgtFk.y2)
                            drawLine(gridCol, p0, t1p, strokeWidth = 3f)
                            drawLine(gridCol, t1p, t2p, strokeWidth = 3f)
                            drawCircle(link2Col.copy(alpha = 0.4f), 8f, t2p, style = dashed)

                            // Live interpolated 2-DOF arm
                            val liveFk = RoboticsEngine.forwardKinematics2Link(l1, l2, curAngles[0], curAngles[1])
                            val p1 = pt(liveFk.x1, liveFk.y1)
                            val p2 = pt(liveFk.x2, liveFk.y2)
                            drawLine(link1Col, p0, p1, strokeWidth = 10f, cap = StrokeCap.Round)
                            drawLine(link2Col, p1, p2, strokeWidth = 8f, cap = StrokeCap.Round)
                            drawCircle(Color.White, 8f, p0)
                            drawCircle(link1Col, 7f, p1)
                            drawCircle(link2Col, 8f, p2)
                        }
                    } else {
                        // 3-DOF Arm visualized in TRUE 3D:
                        // 1 horizontal rotating base link (Yaw θ1) + 2 vertical rotating links (Pitch θ2, θ3)
                        val baseH = 0.48
                        val link1Len = 1.05
                        val link2Len = 0.90
                        val live3D = RoboticsEngine.forwardKinematics3DofSpatial(
                            baseHeight = baseH,
                            l1 = link1Len,
                            l2 = link2Len,
                            baseYawDeg = curAngles[0],
                            shoulderPitchDeg = curAngles[1],
                            elbowPitchDeg = curAngles[2]
                        )
                        val target3D = RoboticsEngine.forwardKinematics3DofSpatial(
                            baseHeight = baseH,
                            l1 = link1Len,
                            l2 = link2Len,
                            baseYawDeg = trajTargetList[0],
                            shoulderPitchDeg = trajTargetList[1],
                            elbowPitchDeg = trajTargetList[2]
                        )

                        Arm3DSpatialCanvas(
                            livePose = live3D,
                            targetPose = target3D,
                            camYawDeg = camYawDeg,
                            camPitchDeg = camPitchDeg,
                            onOrbitDrag = { dYaw, dPitch ->
                                camYawDeg = (camYawDeg + dYaw) % 360f
                                camPitchDeg = (camPitchDeg + dPitch).coerceIn(8f, 72f)
                            },
                            modifier = Modifier.testTag("arm_3d_viewport_canvas")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Drag 3D viewport to orbit · Base rotates horizontally, 2 links pitch vertically",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                            CrispOutlinedPillButton(
                                text = "Reset Cam",
                                onClick = { camYawDeg = 38f; camPitchDeg = 26f }
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            TelemetryMetricBox("X (m)", String.format("%.2f", live3D.endEffector.x), Color(0xFFF43F5E), Modifier.weight(1f))
                            TelemetryMetricBox("Y (m)", String.format("%.2f", live3D.endEffector.y), SignalEmerald, Modifier.weight(1f))
                            TelemetryMetricBox("Z (m)", String.format("%.2f", live3D.endEffector.z), PhosphorCyan, Modifier.weight(1f))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CrispPillButton(
                            text = if (trajPlaying) "Pause" else "Animate",
                            onClick = { trajPlaying = !trajPlaying },
                            icon = if (trajPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            modifier = Modifier.weight(1f).testTag("trajectory_play_button")
                        )
                        CrispOutlinedPillButton(
                            text = "Reset t=0",
                            onClick = { trajPlaying = false; trajPlayProgress = 0f },
                            icon = Icons.Default.Refresh,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "Time Scrub: t = ${String.format("%.2f", curTimeS)} s / ${String.format("%.1f", trajDurationS)} s",
                        style = MaterialTheme.typography.labelMedium,
                        color = PhosphorCyan
                    )
                    Slider(
                        value = trajPlayProgress,
                        onValueChange = { trajPlaying = false; trajPlayProgress = it },
                        valueRange = 0f..1f
                    )

                    Text(
                        text = "Total Duration T = ${String.format("%.1f", trajDurationS)} s",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = trajDurationS,
                        onValueChange = { trajDurationS = it },
                        valueRange = 0.5f..5.0f
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TelemetryMetricBox(
                            label = "Peak |q̇|",
                            value = String.format("%.1f °/s", trajResult.maxVelocityDegS),
                            accent = TraceChannelB,
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryMetricBox(
                            label = "Peak |q̈|",
                            value = String.format("%.1f °/s²", trajResult.maxAccelerationDegS2),
                            accent = TraceChannelC,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    CalloutInsightCard(
                        label = "${activeProfile.label} Profile Law",
                        body = activeProfile.formulaSummary,
                        accent = PhosphorCyan
                    )
                }
            }

            // Separate Joint Start & Target Sliders Card
            item {
                BenchPanelCard(accentColor = BenchAmber) {
                    ModernSectionHeader(
                        title = if (activeDof == 2) "2-DOF Joint Targets" else "3-DOF Spatial Joint Targets",
                        subtitle = if (activeDof == 2) {
                            "Configure start q₀ and goal qf angles independently"
                        } else {
                            "θ₁ horizontal base yaw · θ₂, θ₃ vertical link pitch"
                        },
                        accent = BenchAmber
                    )
                    if (activeDof == 2) {
                        JointAnglePairSliders(
                            jointLabel = "Joint 1 (θ₁)",
                            accent = TraceChannelA,
                            startDeg = dof2Start1,
                            targetDeg = dof2Target1,
                            range = -135f..135f,
                            onStartChange = { dof2Start1 = it },
                            onTargetChange = { dof2Target1 = it }
                        )
                        JointAnglePairSliders(
                            jointLabel = "Joint 2 (θ₂)",
                            accent = TraceChannelB,
                            startDeg = dof2Start2,
                            targetDeg = dof2Target2,
                            range = -135f..135f,
                            onStartChange = { dof2Start2 = it },
                            onTargetChange = { dof2Target2 = it }
                        )
                    } else {
                        JointAnglePairSliders(
                            jointLabel = "Base Link θ₁ (Horizontal Yaw)",
                            accent = TraceChannelC,
                            startDeg = dof3Start1,
                            targetDeg = dof3Target1,
                            range = -180f..180f,
                            onStartChange = { dof3Start1 = it },
                            onTargetChange = { dof3Target1 = it }
                        )
                        JointAnglePairSliders(
                            jointLabel = "Link 1 θ₂ (Vertical Shoulder)",
                            accent = TraceChannelA,
                            startDeg = dof3Start2,
                            targetDeg = dof3Target2,
                            range = -20f..135f,
                            onStartChange = { dof3Start2 = it },
                            onTargetChange = { dof3Target2 = it }
                        )
                        JointAnglePairSliders(
                            jointLabel = "Link 2 θ₃ (Vertical Elbow)",
                            accent = TraceChannelB,
                            startDeg = dof3Start3,
                            targetDeg = dof3Target3,
                            range = -135f..135f,
                            onStartChange = { dof3Start3 = it },
                            onTargetChange = { dof3Target3 = it }
                        )
                    }
                }
            }

            // Plot 1: Position Profile q(t) vs Time
            item {
                val jointColors = listOf(TraceChannelA, TraceChannelB, TraceChannelC)
                BenchPanelCard {
                    ModernSectionHeader(
                        title = "Position Profile q(t)",
                        subtitle = "${activeDof}-DOF ${activeProfile.label} · Degrees vs Time (s)",
                        accent = TraceChannelA
                    )
                    OscilloscopePlot(
                        series = trajResult.joints.mapIndexed { idx, j ->
                            PlotSeries(j.shortLabel, jointColors[idx], j.position)
                        },
                        xLabel = "Time (s)",
                        yLabel = "Position q(t) [deg]",
                        modifier = Modifier.fillMaxWidth().height(175.dp)
                    )
                }
            }

            // Plot 2: Velocity Profile q'(t) vs Time
            item {
                val jointColors = listOf(TraceChannelA, TraceChannelB, TraceChannelC)
                BenchPanelCard {
                    ModernSectionHeader(
                        title = "Velocity Profile q̇(t)",
                        subtitle = "${activeDof}-DOF ${activeProfile.label} · deg/s vs Time (s)",
                        accent = TraceChannelB
                    )
                    OscilloscopePlot(
                        series = trajResult.joints.mapIndexed { idx, j ->
                            PlotSeries("${j.shortLabel}̇", jointColors[idx], j.velocity)
                        },
                        xLabel = "Time (s)",
                        yLabel = "Velocity q̇(t) [deg/s]",
                        modifier = Modifier.fillMaxWidth().height(175.dp)
                    )
                }
            }

            // Plot 3: Acceleration Profile q''(t) vs Time
            item {
                val jointColors = listOf(TraceChannelA, TraceChannelB, TraceChannelC)
                BenchPanelCard {
                    ModernSectionHeader(
                        title = "Acceleration Profile q̈(t)",
                        subtitle = "${activeDof}-DOF ${activeProfile.label} · deg/s² vs Time (s)",
                        accent = TraceChannelC
                    )
                    OscilloscopePlot(
                        series = trajResult.joints.mapIndexed { idx, j ->
                            PlotSeries("${j.shortLabel}̈", jointColors[idx], j.acceleration)
                        },
                        xLabel = "Time (s)",
                        yLabel = "Accel q̈(t) [deg/s²]",
                        modifier = Modifier.fillMaxWidth().height(175.dp)
                    )
                    if (activeProfile == TrajectoryProfileType.LINEAR) {
                        Text(
                            text = "Note: Linear interpolation has zero interior acceleration with theoretical Dirac impulses at t = 0 and t = T.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // TAB 2: Mobile Robot & Adjustable Cell-Size 2D Path Planning
        if (safeTab == 2) {
            item {
                val cellSizeName = when (state.cellSizeLevel) {
                    1 -> "Fine (Smallest)"
                    2 -> "Small"
                    3 -> "Medium"
                    4 -> "Large"
                    else -> "Extra Large"
                }

                BenchPanelCard(accentColor = MaterialTheme.colorScheme.primary) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "2D Path Planning",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        FidelityBadge(state.pathAlgorithm.label, MaterialTheme.colorScheme.tertiary)
                    }
                    SegmentedPillBar(
                        items = PathAlgorithm.entries.map { it.label },
                        selectedIndex = PathAlgorithm.entries.indexOf(state.pathAlgorithm),
                        onSelect = { idx -> vm.setPathAlgorithm(PathAlgorithm.entries[idx]) }
                    )

                    // Adjustable Environment Cell Size Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Cell Size: $cellSizeName (${state.gridRows}×${state.gridCols})",
                            style = MaterialTheme.typography.labelMedium,
                            color = PhosphorCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CrispOutlinedPillButton(
                            text = "Smaller",
                            icon = Icons.Default.Remove,
                            onClick = { vm.setPathGridCellSize(state.cellSizeLevel - 1) },
                            modifier = Modifier.testTag("path_cell_smaller_btn")
                        )
                        Slider(
                            value = state.cellSizeLevel.toFloat(),
                            onValueChange = { vm.setPathGridCellSize(it.toInt()) },
                            valueRange = 1f..5f,
                            steps = 3,
                            modifier = Modifier.weight(1f).testTag("path_cell_size_slider")
                        )
                        CrispOutlinedPillButton(
                            text = "Larger",
                            icon = Icons.Default.Add,
                            onClick = { vm.setPathGridCellSize(state.cellSizeLevel + 1) },
                            modifier = Modifier.testTag("path_cell_larger_btn")
                        )
                    }

                    val visitedSet = pathRes.visitedOrder.toSet()
                    val pathSet = pathRes.path.toSet()
                    val outlineCol = MaterialTheme.colorScheme.outlineVariant
                    val obsCol = MaterialTheme.colorScheme.surfaceContainerHigh
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(235.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .pointerInput(state.gridRows, state.gridCols) {
                                detectTapGestures { offset ->
                                    val col = (offset.x / (size.width.toFloat() / state.gridCols)).toInt().coerceIn(0, state.gridCols - 1)
                                    val row = (offset.y / (size.height.toFloat() / state.gridRows)).toInt().coerceIn(0, state.gridRows - 1)
                                    vm.toggleObstacle(GridCell(row, col))
                                }
                            }
                    ) {
                        val cw = size.width / state.gridCols
                        val ch = size.height / state.gridRows
                        for (r in 0 until state.gridRows) {
                            for (c in 0 until state.gridCols) {
                                val cell = GridCell(r, c)
                                val color = when {
                                    cell == state.startCell -> TraceChannelC
                                    cell == state.goalCell -> Color(0xFFF43F5E)
                                    cell in state.obstacles -> obsCol
                                    cell in pathSet -> TraceChannelB
                                    cell in visitedSet -> TraceChannelA.copy(alpha = 0.25f)
                                    else -> Color.Transparent
                                }
                                if (color != Color.Transparent) {
                                    drawRect(color, Offset(c * cw + 2f, r * ch + 2f), Size(cw - 4f, ch - 4f))
                                }
                                drawRect(outlineCol, Offset(c * cw, r * ch), Size(cw, ch), style = Stroke(1f))
                            }
                        }
                    }
                    Text(
                        "Tap grid cells to toggle obstacles (Green = Start, Red = Goal, Amber = Path).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TelemetryMetricBox("Status", if (pathRes.found) "FOUND" else "BLOCKED", if (pathRes.found) TraceChannelC else MaterialTheme.colorScheme.error, Modifier.weight(1f))
                        TelemetryMetricBox("Steps", "${pathRes.pathLengthCells.toInt()}", TraceChannelB, Modifier.weight(1f))
                        TelemetryMetricBox("Explored", "${pathRes.nodesExplored}", TraceChannelA, Modifier.weight(1f))
                    }
                    CrispOutlinedPillButton(
                        text = "Clear Obstacles",
                        onClick = { vm.clearObstacles() }
                    )
                }
            }

            item {
                BenchPanelCard {
                    Text("Differential-Drive Kinematics", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TelemetryMetricBox("Linear v", String.format("%.2f m/s", diffRes.linearVelMs), TraceChannelA, Modifier.weight(1f))
                        TelemetryMetricBox("Yaw ω", String.format("%.2f rad/s", diffRes.angularVelRadS), TraceChannelB, Modifier.weight(1f))
                        TelemetryMetricBox("ICC R", diffRes.turningRadiusM?.let { String.format("%.2f m", it) } ?: "∞", TraceChannelC, Modifier.weight(1f))
                    }
                    Text("Left Wheel: ${state.leftRpm.toInt()} RPM  ·  Right Wheel: ${state.rightRpm.toInt()} RPM", style = MaterialTheme.typography.labelMedium)
                    Slider(value = state.leftRpm, onValueChange = { vm.updateDiffDrive(leftRpm = it) }, valueRange = -120f..120f)
                    Slider(value = state.rightRpm, onValueChange = { vm.updateDiffDrive(rightRpm = it) }, valueRange = -120f..120f)
                }
            }
        }
    }
}

/**
 * Interactive 3D Viewport for the 3-DOF Spatial Robotic Arm:
 * - Orbit-drag 3D perspective camera (camYawDeg, camPitchDeg)
 * - 3D XY floor grid and X/Y/Z axes with labels
 * - Horizontal rotating base turntable link (θ1) with yaw pointer
 * - Two vertical pitching links (L1 shoulder θ2, L2 elbow θ3) + vertical ground drop-shadow
 * - Ghost target 3D pose
 */
@Composable
private fun Arm3DSpatialCanvas(
    livePose: Arm3DFkResult,
    targetPose: Arm3DFkResult,
    camYawDeg: Float,
    camPitchDeg: Float,
    onOrbitDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val gridCol = InstrumentGridLine
    val bgCol = InstrumentDarkBg
    val borderCol = InstrumentGridLine
    val labelCol = Color(0xFFCBD5E1)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(255.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bgCol)
            .border(1.dp, borderCol, RoundedCornerShape(18.dp))
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onOrbitDrag(dragAmount.x * 0.45f, dragAmount.y * 0.35f)
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.68f
        val scale = minOf(w, h) * 0.25f

        val yawRad = Math.toRadians(camYawDeg.toDouble())
        val pitchRad = Math.toRadians(camPitchDeg.toDouble())
        val cosY = cos(yawRad)
        val sinY = sin(yawRad)
        val cosP = cos(pitchRad)
        val sinP = sin(pitchRad)

        // Perspective-enhanced 3D → 2D projection
        fun project(v: Vec3): Offset {
            val rx = v.x * cosY - v.y * sinY
            val ry = v.x * sinY + v.y * cosY
            val persp = (5.8 / (5.8 + ry * 0.45)).coerceIn(0.65, 1.45)
            val sx = cx + (rx * scale * persp).toFloat()
            val sy = cy - ((v.z * cosP - ry * sinP) * scale * persp).toFloat()
            return Offset(sx, sy)
        }

        // 1. 3D XY Ground Grid (-2..2)
        for (i in -2..2) {
            val d = i * 0.8
            drawLine(
                gridCol.copy(alpha = 0.45f),
                project(Vec3(d, -1.6, 0.0)),
                project(Vec3(d, 1.6, 0.0)),
                strokeWidth = 1.2f
            )
            drawLine(
                gridCol.copy(alpha = 0.45f),
                project(Vec3(-1.6, d, 0.0)),
                project(Vec3(1.6, d, 0.0)),
                strokeWidth = 1.2f
            )
        }

        // 2. Coordinate Axes (X = Red, Y = Green, Z = Cyan)
        val origin = project(Vec3(0.0, 0.0, 0.0))
        val xEnd = project(Vec3(1.75, 0.0, 0.0))
        val yEnd = project(Vec3(0.0, 1.75, 0.0))
        val zEnd = project(Vec3(0.0, 0.0, 1.75))
        drawLine(Color(0xFFF43F5E).copy(alpha = 0.85f), origin, xEnd, strokeWidth = 2.5f)
        drawLine(SignalEmerald.copy(alpha = 0.85f), origin, yEnd, strokeWidth = 2.5f)
        drawLine(PhosphorCyan.copy(alpha = 0.85f), origin, zEnd, strokeWidth = 2.5f)

        // 3. Rotating Horizontal Base Turntable Ring (at z = 0 and z = baseHeight)
        val baseRadius = 0.46
        val baseBottomPath = Path()
        val baseTopPath = Path()
        val ringSteps = 32
        for (i in 0..ringSteps) {
            val ang = (2.0 * PI * i) / ringSteps
            val px = baseRadius * cos(ang)
            val py = baseRadius * sin(ang)
            val pb = project(Vec3(px, py, 0.0))
            val pt = project(Vec3(px, py, livePose.turret.z))
            if (i == 0) {
                baseBottomPath.moveTo(pb.x, pb.y)
                baseTopPath.moveTo(pt.x, pt.y)
            } else {
                baseBottomPath.lineTo(pb.x, pb.y)
                baseTopPath.lineTo(pt.x, pt.y)
            }
        }
        drawPath(baseBottomPath, TraceChannelC.copy(alpha = 0.16f))
        drawPath(baseBottomPath, TraceChannelC.copy(alpha = 0.7f), style = Stroke(2f))
        drawPath(baseTopPath, TraceChannelC.copy(alpha = 0.28f))
        drawPath(baseTopPath, TraceChannelC, style = Stroke(2.8f))

        // Yaw indicator needle on horizontal rotating turret
        val yawRadArm = Math.toRadians(livePose.baseYawDeg)
        val yawTip = project(Vec3(baseRadius * 1.15 * cos(yawRadArm), baseRadius * 1.15 * sin(yawRadArm), livePose.turret.z))
        val turretPt = project(livePose.turret)
        drawLine(TraceChannelC, turretPt, yawTip, strokeWidth = 4.5f, cap = StrokeCap.Round)

        // 4. Ghost Target 3D Arm Pose
        val dashed = Stroke(width = 2.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
        val tgtTurret = project(targetPose.turret)
        val tgtElbow = project(targetPose.elbow)
        val tgtEe = project(targetPose.endEffector)
        val tgtShadow = project(Vec3(targetPose.endEffector.x, targetPose.endEffector.y, 0.0))
        drawLine(gridCol.copy(alpha = 0.65f), tgtTurret, tgtElbow, strokeWidth = 3f)
        drawLine(gridCol.copy(alpha = 0.65f), tgtElbow, tgtEe, strokeWidth = 3f)
        drawLine(gridCol.copy(alpha = 0.45f), tgtEe, tgtShadow, strokeWidth = 2f)
        drawCircle(TraceChannelB.copy(alpha = 0.55f), 7f, tgtEe, style = dashed)

        // 5. Live 3D Arm Ground Projection Shadow (gives unmistakable 3D depth perception)
        val elbowFloor = project(Vec3(livePose.elbow.x, livePose.elbow.y, 0.0))
        val eeFloor = project(Vec3(livePose.endEffector.x, livePose.endEffector.y, 0.0))
        drawLine(Color.White.copy(alpha = 0.18f), origin, elbowFloor, strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.18f), elbowFloor, eeFloor, strokeWidth = 4f, cap = StrokeCap.Round)
        drawCircle(Color.White.copy(alpha = 0.25f), 5.5f, eeFloor)

        // Vertical drop-line from End-Effector to XY plane
        val elbowPt = project(livePose.elbow)
        val eePt = project(livePose.endEffector)
        drawLine(
            color = BenchAmber.copy(alpha = 0.65f),
            start = eePt,
            end = eeFloor,
            strokeWidth = 2.2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 6f))
        )

        // 6. Live 3D Manipulator Links:
        // Base column (vertical stem supporting horizontal rotating base)
        drawLine(TraceChannelC, origin, turretPt, strokeWidth = 11f, cap = StrokeCap.Round)
        // Vertical Link 1 (Shoulder → Elbow)
        drawLine(TraceChannelA, turretPt, elbowPt, strokeWidth = 10f, cap = StrokeCap.Round)
        // Vertical Link 2 (Elbow → End-Effector)
        drawLine(TraceChannelB, elbowPt, eePt, strokeWidth = 8.5f, cap = StrokeCap.Round)

        // Joint spheres
        drawCircle(Color.White, 7.5f, turretPt)
        drawCircle(TraceChannelA, 7f, elbowPt)
        drawCircle(TraceChannelB, 8.5f, eePt)
        drawCircle(Color.White, 3.2f, eePt)

        // 7. Crisp 3D Axis & Joint Annotations via nativeCanvas
        drawIntoCanvas { canvas ->
            val paint = Paint().apply {
                isAntiAlias = true
                textSize = 26f
                isFakeBoldText = true
            }
            paint.color = Color(0xFFF43F5E).toArgb()
            canvas.nativeCanvas.drawText("X", xEnd.x + 6f, xEnd.y + 6f, paint)
            paint.color = SignalEmerald.toArgb()
            canvas.nativeCanvas.drawText("Y", yEnd.x + 6f, yEnd.y + 6f, paint)
            paint.color = PhosphorCyan.toArgb()
            canvas.nativeCanvas.drawText("Z", zEnd.x + 6f, zEnd.y - 4f, paint)

            paint.textSize = 23f
            paint.color = labelCol.toArgb()
            canvas.nativeCanvas.drawText(
                "3D VIEW · Yaw θ₁=${livePose.baseYawDeg.toInt()}° · Pitch θ₂=${livePose.shoulderPitchDeg.toInt()}° · θ₃=${livePose.elbowPitchDeg.toInt()}°",
                18f,
                32f,
                paint
            )
        }
    }
}

@Composable
private fun JointAnglePairSliders(
    jointLabel: String,
    accent: Color,
    startDeg: Float,
    targetDeg: Float,
    range: ClosedFloatingPointRange<Float> = -135f..135f,
    onStartChange: (Float) -> Unit,
    onTargetChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(jointLabel, style = MaterialTheme.typography.titleSmall, color = accent)
            Text(
                "${startDeg.toInt()}°  →  ${targetDeg.toInt()}°",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Start q₀", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(value = startDeg, onValueChange = onStartChange, valueRange = range)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Target qf", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(value = targetDeg, onValueChange = onTargetChange, valueRange = range)
            }
        }
    }
}

@Composable
fun ControlSystemsLabScreen(
    vm: RoboBenchViewModel
) {
    val state by vm.pidState.collectAsStateWithLifecycle()
    var cutoffHz by rememberSaveable { mutableFloatStateOf(10f) }

    val pidRes = remember(state.plant, state.kp, state.ki, state.kd, state.setpoint) {
        ControlEngine.simulatePid(
            plant = state.plant,
            kp = state.kp.toDouble(),
            ki = state.ki.toDouble(),
            kd = state.kd.toDouble(),
            setpoint = state.setpoint.toDouble()
        )
    }
    val bodePoints = remember(cutoffHz) { ControlEngine.firstOrderBode(cutoffHz.toDouble()) }
    val kalmanSamples = remember(state.kalmanQ, state.kalmanR) {
        ControlEngine.kalmanFilterDemo(state.kalmanQ.toDouble(), state.kalmanR.toDouble())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("control_lab_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BenchPanelCard(accentColor = MaterialTheme.colorScheme.primary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PID Controller Lab",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    FidelityBadge("RK2 Solver", MaterialTheme.colorScheme.tertiary)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ControlPlantType.entries) { p ->
                        FilterChip(
                            selected = state.plant == p,
                            onClick = { vm.selectPidPlant(p) },
                            label = { Text(p.label, maxLines = 1, softWrap = false) },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PhosphorCyan.copy(alpha = 0.22f),
                                selectedLabelColor = PhosphorCyan
                            ),
                            modifier = Modifier.testTag("pid_plant_${p.name.lowercase()}")
                        )
                    }
                }

                OscilloscopePlot(
                    series = listOf(
                        PlotSeries("Setpoint", TraceChannelB, pidRes.samples.map { it.timeS to it.setpoint }),
                        PlotSeries("Out (${state.plant.unit})", TraceChannelA, pidRes.samples.map { it.timeS to it.output }),
                        PlotSeries("Error", Color(0xFFF43F5E), pidRes.samples.map { it.timeS to it.error })
                    ),
                    xLabel = "Time (s)",
                    yLabel = "Step Response"
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TelemetryMetricBox("Rise Time", pidRes.riseTimeS?.let { String.format("%.2f s", it) } ?: "—", TraceChannelA, Modifier.weight(1f))
                    TelemetryMetricBox("Overshoot", String.format("%.1f%%", pidRes.overshootPercent), if (pidRes.overshootPercent > 20.0) MaterialTheme.colorScheme.error else TraceChannelB, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TelemetryMetricBox("Settling", pidRes.settlingTimeS?.let { String.format("%.2f s", it) } ?: ">4.0 s", TraceChannelC, Modifier.weight(1f))
                    TelemetryMetricBox("SS Error", String.format("%.2f", pidRes.steadyStateError), TraceChannelD, Modifier.weight(1f))
                }

                Text("Proportional Kp = ${String.format("%.2f", state.kp)}", style = MaterialTheme.typography.labelMedium, color = TraceChannelA)
                Slider(value = state.kp, onValueChange = { vm.updatePidGains(kp = it) }, valueRange = 0f..10f)

                Text("Integral Ki = ${String.format("%.2f", state.ki)}", style = MaterialTheme.typography.labelMedium, color = TraceChannelB)
                Slider(value = state.ki, onValueChange = { vm.updatePidGains(ki = it) }, valueRange = 0f..8f)

                Text("Derivative Kd = ${String.format("%.2f", state.kd)}", style = MaterialTheme.typography.labelMedium, color = TraceChannelC)
                Slider(value = state.kd, onValueChange = { vm.updatePidGains(kd = it) }, valueRange = 0f..2f)

                CalloutInsightCard(
                    label = "PID Tuning Guide",
                    body = "Increase Kp for faster rise time, add Kd to damp overshoot, and use Ki to eliminate steady-state error.",
                    accent = SignalEmerald
                )

                OscilloscopePlot(
                    series = listOf(PlotSeries("Control u(t)", TraceChannelD, pidRes.samples.map { it.timeS to it.controlEffort })),
                    xLabel = "Time (s)",
                    yLabel = "Actuator Effort u(t)",
                    modifier = Modifier.fillMaxWidth().height(130.dp)
                )
            }
        }

        item {
            BenchPanelCard(accentColor = MaterialTheme.colorScheme.secondary) {
                Text("1D Kalman Filter (Noise Rejection)", style = MaterialTheme.typography.titleMedium)
                OscilloscopePlot(
                    series = listOf(
                        PlotSeries("Raw", Color(0xFF64748B), kalmanSamples.map { it.timeS to it.noisyRaw }),
                        PlotSeries("Kalman", TraceChannelA, kalmanSamples.map { it.timeS to it.filtered }),
                        PlotSeries("True", TraceChannelC, kalmanSamples.map { it.timeS to it.trueSignal })
                    ),
                    xLabel = "Time (s)",
                    yLabel = "Filtered Estimate"
                )
                Text(
                    "Process Q = ${String.format("%.3f", state.kalmanQ)}  ·  Measurement R = ${String.format("%.1f", state.kalmanR)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(value = state.kalmanQ, onValueChange = { vm.updateKalmanParams(q = it) }, valueRange = 0.005f..1.0f)
                Slider(value = state.kalmanR, onValueChange = { vm.updateKalmanParams(r = it) }, valueRange = 0.2f..15.0f)
            }
        }

        item {
            BenchPanelCard {
                Text("Low-Pass Bode Magnitude (fc = ${cutoffHz.toInt()} Hz)", style = MaterialTheme.typography.titleMedium)
                OscilloscopePlot(
                    series = listOf(PlotSeries("|H(jω)| dB", TraceChannelB, bodePoints.mapIndexed { i, p -> i.toDouble() to p.second })),
                    xLabel = "Log Frequency Decade",
                    yLabel = "Magnitude (dB)",
                    modifier = Modifier.fillMaxWidth().height(145.dp)
                )
                Slider(value = cutoffHz, onValueChange = { cutoffHz = it }, valueRange = 1f..200f)
            }
        }
    }
}
