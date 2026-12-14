package com.example

import com.example.robobench.data.catalog.ComponentAndBoardCatalog
import com.example.robobench.domain.engine.CircuitComponentType
import com.example.robobench.domain.engine.CircuitEngine
import com.example.robobench.domain.engine.CircuitWire
import com.example.robobench.domain.engine.CompatibilityEngine
import com.example.robobench.domain.engine.CompatibilityStatus
import com.example.robobench.domain.engine.ControlEngine
import com.example.robobench.domain.engine.ControlPlantType
import com.example.robobench.domain.engine.EngineeringCalculators
import com.example.robobench.domain.engine.ErcSeverity
import com.example.robobench.domain.engine.GridCell
import com.example.robobench.domain.engine.PathAlgorithm
import com.example.robobench.domain.engine.PlacedComponent
import com.example.robobench.domain.engine.ProtocolEngine
import com.example.robobench.domain.engine.RoboticsEngine
import com.example.robobench.domain.engine.WireSignalKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class RoboBenchEnginesTest {

    @Test
    fun ohmsLawAndValidation_behavesAccurately() {
        val solveI = EngineeringCalculators.ohmsLaw(voltage = 5.0, current = null, resistance = 250.0)
        assertTrue(solveI.isValid)
        assertTrue(solveI.primaryValue.contains("20.000 mA"))

        val divByZero = EngineeringCalculators.ohmsLaw(voltage = 5.0, current = null, resistance = 0.0)
        assertFalse(divByZero.isValid)
    }

    @Test
    fun ledVoltageDividerRcAndEmbeddedCalculators_returnExpectedValues() {
        val led = EngineeringCalculators.ledResistor(supplyV = 5.0, forwardV = 2.0, targetCurrentMa = 15.0)
        assertTrue(led.isValid)
        assertTrue(led.primaryValue.contains("200.000 Ω"))

        val div = EngineeringCalculators.voltageDivider(vin = 5.0, r1 = 1000.0, r2 = 2000.0)
        assertTrue(div.isValid)
        assertTrue(div.primaryValue.contains("3.333 V"))

        val rc = EngineeringCalculators.rcTimeConstant(rOhms = 10_000.0, cMicroFarads = 100.0, supplyV = 5.0)
        assertTrue(rc.isValid)
        assertTrue(rc.primaryValue.contains("1.000 s"))

        val adc = EngineeringCalculators.adcVoltage(rawCount = 4095, resolutionBits = 12, vRef = 3.3)
        assertTrue(adc.isValid)
        assertTrue(adc.primaryValue.contains("3.300 V"))

        val pwm = EngineeringCalculators.pwmTimerPrescaler(clockMhz = 72.0, prescaler = 72, arrPeriod = 999, dutyPercent = 50.0)
        assertTrue(pwm.isValid)
        assertTrue(pwm.primaryValue.contains("1.000 kHz"))

        val pcb = EngineeringCalculators.ipc2221TraceWidth(currentAmps = 2.0, tempRiseC = 10.0, copperOz = 1.0, externalLayer = true)
        assertTrue(pcb.isValid)
    }

    @Test
    fun circuitEngine_solvesDcCircuitAndDetectsErcFaults() {
        // Valid 5V -> 220 Ohm -> LED (Vf=2V) -> GND
        val comps = listOf(
            PlacedComponent("v1", CircuitComponentType.DC_SOURCE, "V1", 5.0, 0.2f, 0.4f),
            PlacedComponent("r1", CircuitComponentType.RESISTOR, "R1", 220.0, 0.5f, 0.3f),
            PlacedComponent("d1", CircuitComponentType.LED, "D1", 2.0, 0.8f, 0.4f),
            PlacedComponent("g1", CircuitComponentType.GROUND, "GND", 0.0, 0.5f, 0.8f)
        )
        val wires = listOf(
            CircuitWire("w1", "v1", "POS", "r1", "A", WireSignalKind.POWER),
            CircuitWire("w2", "r1", "B", "d1", "ANODE", WireSignalKind.ANALOG),
            CircuitWire("w3", "d1", "CATHODE", "g1", "GND", WireSignalKind.GROUND),
            CircuitWire("w4", "v1", "NEG", "g1", "GND", WireSignalKind.GROUND)
        )
        val res = CircuitEngine.validateAndSimulate(comps, wires)
        assertTrue(res.ercFindings.none { it.severity == ErcSeverity.ERROR })
        val vPos = res.nodeVoltages["v1:POS"] ?: 0.0
        assertEquals(5.0, vPos, 0.05)
        val iResMa = abs(res.componentCurrentsMa["r1"] ?: 0.0)
        // With R=220 + LED dynamic R=15 => (5 - 2)/235 ≈ 12.76 mA
        assertTrue("Expected resistor current around 12.8 mA, got $iResMa", iResMa in 11.0..15.0)

        // Direct short circuit detection
        val shortWires = listOf(CircuitWire("ws", "v1", "POS", "v1", "NEG", WireSignalKind.POWER))
        val shortRes = CircuitEngine.validateAndSimulate(listOf(comps[0], comps[3]), shortWires)
        assertTrue(shortRes.ercFindings.any { it.severity == ErcSeverity.ERROR && it.title.contains("Short Circuit") })
    }

    @Test
    fun roboticsEngine_fkIkRoundTripSingularityAndPathPlanning() {
        val fk = RoboticsEngine.forwardKinematics2Link(1.2, 0.9, 35.0, 45.0)
        assertFalse(fk.isNearSingularity)

        val ik = RoboticsEngine.inverseKinematics2Link(1.2, 0.9, fk.endX, fk.endY, elbowUp = false)
        assertTrue(ik.reachable)
        val fkVerify = RoboticsEngine.forwardKinematics2Link(1.2, 0.9, ik.theta1Deg, ik.theta2Deg)
        assertEquals(fk.endX, fkVerify.endX, 1e-3)
        assertEquals(fk.endY, fkVerify.endY, 1e-3)

        val singularFk = RoboticsEngine.forwardKinematics2Link(1.0, 1.0, 30.0, 0.0)
        assertTrue(singularFk.isNearSingularity)

        val plan = RoboticsEngine.planPath(
            rows = 6,
            cols = 6,
            obstacles = setOf(GridCell(1, 2), GridCell(2, 2), GridCell(3, 2)),
            start = GridCell(0, 0),
            goal = GridCell(5, 5),
            algorithm = PathAlgorithm.A_STAR
        )
        assertTrue(plan.found)
        assertEquals(GridCell(0, 0), plan.path.first())
        assertEquals(GridCell(5, 5), plan.path.last())
    }

    @Test
    fun controlEngine_pidConvergesAndKalmanSmooths() {
        val pid = ControlEngine.simulatePid(
            plant = ControlPlantType.DC_MOTOR_SPEED,
            kp = 1.4,
            ki = 2.2,
            kd = 0.06,
            setpoint = 100.0
        )
        assertTrue(pid.samples.size > 100)
        assertTrue("Expected steady-state error < 5 RPM, got ${pid.steadyStateError}", pid.steadyStateError < 5.0)

        val kalman = ControlEngine.kalmanFilterDemo(1.2, 4.0)
        assertTrue(kalman.isNotEmpty())
        val rawMae = kalman.drop(10).map { abs(it.noisyRaw - it.trueSignal) }.average()
        val filtMae = kalman.drop(10).map { abs(it.filtered - it.trueSignal) }.average()
        assertTrue("Expected Kalman MAE ($filtMae) < raw MAE ($rawMae)", filtMae < rawMae)
    }

    @Test
    fun protocolAndCompatibilityEngines_workCorrectly() {
        val uart = ProtocolEngine.buildUartFrame(byteValue = 0x55, baudRate = 115200)
        assertTrue(uart.channels.isNotEmpty())
        val i2c = ProtocolEngine.buildI2cFrame(address7Bit = 0x68, dataByte = 0x75, isRead = false)
        assertEquals(2, i2c.channels.size)

        val specs = ComponentAndBoardCatalog.compatibilitySpecs
        val esp32 = specs.first { it.id == "esp32_spec" }
        val hcsr04 = specs.first { it.id == "hc_sr04" }
        val dcMotor = specs.first { it.id == "dc_motor" }

        val mixedReport = CompatibilityEngine.checkCompatibility(listOf(esp32, hcsr04))
        assertEquals(CompatibilityStatus.COMPATIBLE_WITH_CONDITIONS, mixedReport.status)

        val noDriverReport = CompatibilityEngine.checkCompatibility(listOf(esp32, dcMotor))
        assertEquals(CompatibilityStatus.INCOMPATIBLE, noDriverReport.status)
    }

    @Test
    fun roboticsEngine_2dofAnd3dofLinearCubicQuinticTrajectories_meetBoundaryConditions() {
        // 2-DOF Linear: constant velocity, zero acceleration
        val lin2 = RoboticsEngine.planArmTrajectory(
            dof = 2,
            profile = com.example.robobench.domain.engine.TrajectoryProfileType.LINEAR,
            startAnglesDeg = listOf(10.0, -20.0),
            targetAnglesDeg = listOf(90.0, 60.0),
            durationS = 2.0,
            steps = 40
        )
        assertEquals(2, lin2.joints.size)
        assertEquals(10.0, lin2.joints[0].position.first().second, 1e-6)
        assertEquals(90.0, lin2.joints[0].position.last().second, 1e-6)
        assertEquals(40.0, lin2.joints[0].velocity[20].second, 1e-6)
        assertEquals(0.0, lin2.joints[0].acceleration[20].second, 1e-6)

        // 2-DOF Cubic: zero start/end velocity
        val cub2 = RoboticsEngine.planArmTrajectory(
            dof = 2,
            profile = com.example.robobench.domain.engine.TrajectoryProfileType.CUBIC,
            startAnglesDeg = listOf(0.0, 15.0),
            targetAnglesDeg = listOf(100.0, -45.0),
            durationS = 2.0,
            steps = 40
        )
        assertEquals(2, cub2.joints.size)
        assertEquals(0.0, cub2.joints[0].velocity.first().second, 1e-6)
        assertEquals(0.0, cub2.joints[0].velocity.last().second, 1e-6)
        assertEquals(75.0, cub2.joints[0].velocity[20].second, 1e-6) // 1.5 * dq / T = 1.5 * 100 / 2 = 75

        // 3-DOF Quintic: zero start/end velocity AND zero start/end acceleration on all 3 joints
        val quin3 = RoboticsEngine.planArmTrajectory(
            dof = 3,
            profile = com.example.robobench.domain.engine.TrajectoryProfileType.QUINTIC,
            startAnglesDeg = listOf(0.0, -30.0, 20.0),
            targetAnglesDeg = listOf(80.0, 50.0, -60.0),
            durationS = 2.0,
            steps = 60
        )
        assertEquals(3, quin3.joints.size)
        quin3.joints.forEach { j ->
            assertEquals(0.0, j.velocity.first().second, 1e-6)
            assertEquals(0.0, j.velocity.last().second, 1e-6)
            assertEquals(0.0, j.acceleration.first().second, 1e-6)
            assertEquals(0.0, j.acceleration.last().second, 1e-6)
        }
        assertEquals(-60.0, quin3.joints[2].position.last().second, 1e-6)
    }

    @Test
    fun resistorCalculators_4bandAnd5bandDecodeAccurately() {
        // 4-Band: Red(2) Red(2) Brown(x10) Gold(5%) = 220 Ohm ±5%
        val r4 = EngineeringCalculators.resistorColorCode(2, 2, 1, 5.0)
        assertTrue(r4.isValid)
        assertTrue(r4.primaryValue.contains("220.000 Ω"))
        assertTrue(r4.primaryValue.contains("±5%"))

        // 4-Band sub-ohm Gold multiplier: Red(2) Red(2) Gold(x0.1) = 2.2 Ohm
        val r4Gold = EngineeringCalculators.resistorColorCode(2, 2, -1, 5.0)
        assertTrue(r4Gold.isValid)
        assertTrue(r4Gold.primaryValue.contains("2.200 Ω"))

        // 5-Band: Yellow(4) Violet(7) Black(0) Brown(x10) Brown(1%) = 4.70 kOhm ±1%
        val r5 = EngineeringCalculators.resistor5BandColorCode(4, 7, 0, 1, 1.0)
        assertTrue(r5.isValid)
        assertTrue(r5.primaryValue.contains("4.700 kΩ"))
        assertTrue(r5.primaryValue.contains("±1%"))
    }

    @Test
    fun roboticsEngine_3dofSpatialKinematics_rotatesBaseHorizontallyAndLinksVertically() {
        // Horizontal base yaw = 0° (along +X), vertical links horizontal (0°, 0°) => X = L1+L2, Y = 0, Z = baseHeight
        val pose0 = RoboticsEngine.forwardKinematics3DofSpatial(
            baseHeight = 0.5, l1 = 1.0, l2 = 0.8,
            baseYawDeg = 0.0, shoulderPitchDeg = 0.0, elbowPitchDeg = 0.0
        )
        assertEquals(1.8, pose0.endEffector.x, 1e-6)
        assertEquals(0.0, pose0.endEffector.y, 1e-6)
        assertEquals(0.5, pose0.endEffector.z, 1e-6)

        // Rotating base horizontally to 90° swings arm to +Y while preserving Z
        val pose90 = RoboticsEngine.forwardKinematics3DofSpatial(
            baseHeight = 0.5, l1 = 1.0, l2 = 0.8,
            baseYawDeg = 90.0, shoulderPitchDeg = 0.0, elbowPitchDeg = 0.0
        )
        assertEquals(0.0, pose90.endEffector.x, 1e-6)
        assertEquals(1.8, pose90.endEffector.y, 1e-6)
        assertEquals(0.5, pose90.endEffector.z, 1e-6)

        // Pitching shoulder straight up (90°) and elbow straight (0°) elevates end effector along +Z
        val poseUp = RoboticsEngine.forwardKinematics3DofSpatial(
            baseHeight = 0.5, l1 = 1.0, l2 = 0.8,
            baseYawDeg = 45.0, shoulderPitchDeg = 90.0, elbowPitchDeg = 0.0
        )
        assertEquals(0.0, poseUp.endEffector.x, 1e-6)
        assertEquals(0.0, poseUp.endEffector.y, 1e-6)
        assertEquals(2.3, poseUp.endEffector.z, 1e-6)
    }

    @Test
    fun circuitEngine_generatesDualChannelScopeAndHonorsProbeNode() {
        val comps = listOf(
            PlacedComponent("v1", CircuitComponentType.DC_SOURCE, "V1", 5.0, 0.2f, 0.4f),
            PlacedComponent("r1", CircuitComponentType.RESISTOR, "R1", 220.0, 0.5f, 0.3f),
            PlacedComponent("d1", CircuitComponentType.LED, "D1", 2.0, 0.8f, 0.4f),
            PlacedComponent("g1", CircuitComponentType.GROUND, "GND", 0.0, 0.5f, 0.8f)
        )
        val wires = listOf(
            CircuitWire("w1", "v1", "POS", "r1", "A", WireSignalKind.POWER),
            CircuitWire("w2", "r1", "B", "d1", "ANODE", WireSignalKind.ANALOG),
            CircuitWire("w3", "d1", "CATHODE", "g1", "GND", WireSignalKind.GROUND),
            CircuitWire("w4", "v1", "NEG", "g1", "GND", WireSignalKind.GROUND)
        )
        val res = CircuitEngine.validateAndSimulate(comps, wires, probePinKey = "r1:B")
        assertTrue(res.scopeSamples.size >= 40)
        assertTrue(res.scopeCurrentSamples.size >= 40)
        assertEquals("R1:B", res.probeNodeLabel)
        // Final sample should approach LED anode voltage (~2.2V)
        val finalV = res.scopeSamples.last().second
        assertTrue("Expected final probe voltage ~2.2V, got $finalV", finalV in 1.8..2.6)
    }

    @Test
    fun logicBitwiseEngine_gatesBitwiseShiftsAndBooleanExpressions_areAccurate() {
        // Gates
        assertTrue(com.example.robobench.domain.engine.LogicBitwiseEngine.evalGate(com.example.robobench.domain.engine.LogicGateType.AND, true, true))
        assertFalse(com.example.robobench.domain.engine.LogicBitwiseEngine.evalGate(com.example.robobench.domain.engine.LogicGateType.NAND, true, true))
        assertTrue(com.example.robobench.domain.engine.LogicBitwiseEngine.evalGate(com.example.robobench.domain.engine.LogicGateType.XOR, true, false))
        assertTrue(com.example.robobench.domain.engine.LogicBitwiseEngine.evalGate(com.example.robobench.domain.engine.LogicGateType.XNOR, false, false))
        assertFalse(com.example.robobench.domain.engine.LogicBitwiseEngine.evalGate(com.example.robobench.domain.engine.LogicGateType.NOT, true))

        // Bitwise 8-bit ops
        val andRes = com.example.robobench.domain.engine.LogicBitwiseEngine.evalBitwise(0xA5, 0x0F, com.example.robobench.domain.engine.BitwiseOpType.AND, 8)
        assertEquals(0x05, andRes.resultMasked)

        val xorRes = com.example.robobench.domain.engine.LogicBitwiseEngine.evalBitwise(0xA5, 0xFF, com.example.robobench.domain.engine.BitwiseOpType.XOR, 8)
        assertEquals(0x5A, xorRes.resultMasked)

        val notRes = com.example.robobench.domain.engine.LogicBitwiseEngine.evalBitwise(0xA5, 0, com.example.robobench.domain.engine.BitwiseOpType.NOT, 8)
        assertEquals(0x5A, notRes.resultMasked)

        // Shifts & Rotates
        val asrRes = com.example.robobench.domain.engine.LogicBitwiseEngine.evalBitwise(0x80, 2, com.example.robobench.domain.engine.BitwiseOpType.SHR_ARITH, 8)
        assertEquals(0xE0, asrRes.resultMasked)
        assertEquals(-32, asrRes.signedResult)

        val lsrRes = com.example.robobench.domain.engine.LogicBitwiseEngine.evalBitwise(0x80, 2, com.example.robobench.domain.engine.BitwiseOpType.SHR_LOGICAL, 8)
        assertEquals(0x20, lsrRes.resultMasked)

        val rolRes = com.example.robobench.domain.engine.LogicBitwiseEngine.evalBitwise(0xA5, 4, com.example.robobench.domain.engine.BitwiseOpType.ROL, 8)
        assertEquals(0x5A, rolRes.resultMasked)

        // Combinational Full Adder: 1 + 1 + 1 = Sum 1, Cout 1
        val fa = com.example.robobench.domain.engine.LogicBitwiseEngine.evalFullAdder(true, true, true)
        assertTrue(fa.sum)
        assertTrue(fa.carryOut)

        // Boolean Expression Truth Table: (A & B) | (!A & C)
        val table = com.example.robobench.domain.engine.LogicBitwiseEngine.generateExpressionTruthTable("(A & B) | (!A & C)")
        assertTrue(table != null)
        assertEquals(listOf('A', 'B', 'C'), table!!.variables)
        assertEquals(8, table.rows.size)
        // When A=0, B=0, C=1 -> true
        val row001 = table.rows.first { it.first == listOf(false, false, true) }
        assertTrue(row001.second)
        // When A=1, B=0, C=1 -> false
        val row101 = table.rows.first { it.first == listOf(true, false, true) }
        assertFalse(row101.second)
    }

    @Test
    fun courseCatalog_everyLessonHasTenValidMcqs() {
        val lessons = com.example.robobench.data.catalog.CourseCatalog.allLessons
        assertTrue("Expected at least 13 lessons", lessons.size >= 13)
        val seenIds = mutableSetOf<String>()
        lessons.forEach { lesson ->
            assertEquals("Lesson ${lesson.id} should have 10 MCQs", 10, lesson.quizzes.size)
            lesson.quizzes.forEach { q ->
                assertTrue("Duplicate quiz id ${q.id}", seenIds.add(q.id))
                assertEquals("Quiz ${q.id} should have 4 options", 4, q.options.size)
                assertTrue("Quiz ${q.id} correctIndex out of bounds", q.correctIndex in 0..3)
                assertTrue("Quiz ${q.id} prompt blank", q.prompt.isNotBlank())
                assertTrue("Quiz ${q.id} explanation blank", q.explanation.isNotBlank())
            }
        }
    }
}
