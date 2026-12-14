package com.example.robobench.domain.engine

import java.util.PriorityQueue
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class ArmFkResult(
    val x1: Double,
    val y1: Double,
    val x2: Double,
    val y2: Double,
    val endX: Double,
    val endY: Double,
    val endThetaDeg: Double,
    val jacobianDet: Double,
    val isNearSingularity: Boolean
)

data class ArmIkResult(
    val reachable: Boolean,
    val theta1Deg: Double,
    val theta2Deg: Double,
    val message: String
)

data class Quaternion(val w: Double, val x: Double, val y: Double, val z: Double)

data class DiffDriveResult(
    val linearVelMs: Double,
    val angularVelRadS: Double,
    val turningRadiusM: Double?
)

enum class PathAlgorithm(val label: String) {
    A_STAR("A* Search"),
    DIJKSTRA("Dijkstra"),
    RRT("RRT Sampling")
}

data class GridCell(val row: Int, val col: Int)

data class PathPlanResult(
    val found: Boolean,
    val path: List<GridCell>,
    val visitedOrder: List<GridCell>,
    val pathLengthCells: Double,
    val nodesExplored: Int
)

object RoboticsEngine {

    fun forwardKinematics2Link(l1: Double, l2: Double, theta1Deg: Double, theta2Deg: Double): ArmFkResult {
        val t1 = Math.toRadians(theta1Deg)
        val t2 = Math.toRadians(theta2Deg)
        val x1 = l1 * cos(t1)
        val y1 = l1 * sin(t1)
        val x2 = x1 + l2 * cos(t1 + t2)
        val y2 = y1 + l2 * sin(t1 + t2)
        // 2-link planar manipulator Jacobian determinant: det(J) = L1 * L2 * sin(theta2)
        val detJ = l1 * l2 * sin(t2)
        return ArmFkResult(
            x1 = x1, y1 = y1,
            x2 = x2, y2 = y2,
            endX = x2, endY = y2,
            endThetaDeg = theta1Deg + theta2Deg,
            jacobianDet = detJ,
            isNearSingularity = abs(detJ) < (0.08 * l1 * l2)
        )
    }

    fun inverseKinematics2Link(l1: Double, l2: Double, targetX: Double, targetY: Double, elbowUp: Boolean = false): ArmIkResult {
        val dist = hypot(targetX, targetY)
        val maxReach = l1 + l2
        val minReach = abs(l1 - l2)
        if (dist > maxReach + 1e-6 || dist < minReach - 1e-6 || dist < 1e-6) {
            return ArmIkResult(
                reachable = false,
                theta1Deg = 0.0,
                theta2Deg = 0.0,
                message = "Target (${String.format("%.2f", targetX)}, ${String.format("%.2f", targetY)}) lies outside workspace [${String.format("%.2f", minReach)}..${String.format("%.2f", maxReach)}]."
            )
        }
        val cosT2 = ((targetX * targetX + targetY * targetY - l1 * l1 - l2 * l2) / (2.0 * l1 * l2)).coerceIn(-1.0, 1.0)
        val t2Raw = acos(cosT2)
        val t2 = if (elbowUp) -t2Raw else t2Raw
        val k1 = l1 + l2 * cos(t2)
        val k2 = l2 * sin(t2)
        val t1 = atan2(targetY, targetX) - atan2(k2, k1)
        return ArmIkResult(
            reachable = true,
            theta1Deg = Math.toDegrees(t1),
            theta2Deg = Math.toDegrees(t2),
            message = "Analytical IK converged (${if (elbowUp) "Elbow-Up" else "Elbow-Down"})."
        )
    }

    fun eulerToQuaternion(rollDeg: Double, pitchDeg: Double, yawDeg: Double): Quaternion {
        val cr = cos(Math.toRadians(rollDeg) * 0.5)
        val sr = sin(Math.toRadians(rollDeg) * 0.5)
        val cp = cos(Math.toRadians(pitchDeg) * 0.5)
        val sp = sin(Math.toRadians(pitchDeg) * 0.5)
        val cy = cos(Math.toRadians(yawDeg) * 0.5)
        val sy = sin(Math.toRadians(yawDeg) * 0.5)
        return Quaternion(
            w = cr * cp * cy + sr * sp * sy,
            x = sr * cp * cy - cr * sp * sy,
            y = cr * sp * cy + sr * cp * sy,
            z = cr * cp * sy - sr * sp * cy
        )
    }

    fun differentialDrive(wheelRadiusM: Double, wheelBaseM: Double, leftRpm: Double, rightRpm: Double): DiffDriveResult {
        val vL = (leftRpm * 2.0 * PI / 60.0) * wheelRadiusM
        val vR = (rightRpm * 2.0 * PI / 60.0) * wheelRadiusM
        val v = 0.5 * (vR + vL)
        val omega = if (wheelBaseM > 1e-6) (vR - vL) / wheelBaseM else 0.0
        val iccRadius = if (abs(omega) > 1e-6) v / omega else null
        return DiffDriveResult(linearVelMs = v, angularVelRadS = omega, turningRadiusM = iccRadius)
    }

    fun planPath(
        rows: Int,
        cols: Int,
        obstacles: Set<GridCell>,
        start: GridCell,
        goal: GridCell,
        algorithm: PathAlgorithm
    ): PathPlanResult {
        return when (algorithm) {
            PathAlgorithm.A_STAR -> runGridSearch(rows, cols, obstacles, start, goal, useHeuristic = true)
            PathAlgorithm.DIJKSTRA -> runGridSearch(rows, cols, obstacles, start, goal, useHeuristic = false)
            PathAlgorithm.RRT -> runRrtGrid(rows, cols, obstacles, start, goal)
        }
    }

    private fun runGridSearch(
        rows: Int,
        cols: Int,
        obstacles: Set<GridCell>,
        start: GridCell,
        goal: GridCell,
        useHeuristic: Boolean
    ): PathPlanResult {
        data class Node(val cell: GridCell, val g: Double, val f: Double)
        val open = PriorityQueue<Node>(compareBy { it.f })
        val gScore = mutableMapOf(start to 0.0)
        val cameFrom = mutableMapOf<GridCell, GridCell>()
        val visited = mutableListOf<GridCell>()
        val closed = mutableSetOf<GridCell>()

        fun h(c: GridCell) = if (useHeuristic) hypot((c.row - goal.row).toDouble(), (c.col - goal.col).toDouble()) else 0.0
        open.add(Node(start, 0.0, h(start)))

        val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        while (open.isNotEmpty()) {
            val curr = open.poll() ?: break
            if (curr.cell in closed) continue
            closed.add(curr.cell)
            visited.add(curr.cell)
            if (curr.cell == goal) {
                val path = reconstruct(cameFrom, goal)
                return PathPlanResult(true, path, visited, (path.size - 1).coerceAtLeast(0).toDouble(), visited.size)
            }
            for ((dr, dc) in dirs) {
                val next = GridCell(curr.cell.row + dr, curr.cell.col + dc)
                if (next.row !in 0 until rows || next.col !in 0 until cols) continue
                if (next in obstacles || next in closed) continue
                val tentativeG = curr.g + 1.0
                if (tentativeG < gScore.getOrDefault(next, Double.POSITIVE_INFINITY)) {
                    cameFrom[next] = curr.cell
                    gScore[next] = tentativeG
                    open.add(Node(next, tentativeG, tentativeG + h(next)))
                }
            }
        }
        return PathPlanResult(false, emptyList(), visited, 0.0, visited.size)
    }

    private fun runRrtGrid(
        rows: Int,
        cols: Int,
        obstacles: Set<GridCell>,
        start: GridCell,
        goal: GridCell
    ): PathPlanResult {
        val rng = Random(42)
        val tree = mutableListOf(start)
        val parent = mutableMapOf<GridCell, GridCell>()
        val visited = mutableListOf(start)

        repeat(450) {
            val sample = if (rng.nextDouble() < 0.18) goal else GridCell(rng.nextInt(rows), rng.nextInt(cols))
            val nearest = tree.minBy { hypot((it.row - sample.row).toDouble(), (it.col - sample.col).toDouble()) }
            val dr = (sample.row - nearest.row).coerceIn(-1, 1)
            val dc = (sample.col - nearest.col).coerceIn(-1, 1)
            val next = if (dr != 0 && dc != 0) GridCell(nearest.row + dr, nearest.col) else GridCell(nearest.row + dr, nearest.col + dc)
            if (next.row in 0 until rows && next.col in 0 until cols && next !in obstacles && next !in parent && next != start) {
                parent[next] = nearest
                tree.add(next)
                visited.add(next)
                if (next == goal) {
                    val path = reconstruct(parent, goal)
                    return PathPlanResult(true, path, visited, (path.size - 1).toDouble(), visited.size)
                }
            }
        }
        return PathPlanResult(false, emptyList(), visited, 0.0, visited.size)
    }

    private fun reconstruct(cameFrom: Map<GridCell, GridCell>, end: GridCell): List<GridCell> {
        val path = mutableListOf(end)
        var curr = end
        while (curr in cameFrom) {
            curr = cameFrom[curr]!!
            path.add(curr)
        }
        return path.reversed()
    }

    // Cubic trajectory polynomial from q0 to qf over duration T
    fun cubicTrajectory(q0: Double, qf: Double, durationS: Double, steps: Int = 40): List<Pair<Double, Double>> {
        val tTotal = durationS.coerceAtLeast(0.1)
        val a0 = q0
        val a2 = 3.0 * (qf - q0) / (tTotal * tTotal)
        val a3 = -2.0 * (qf - q0) / (tTotal * tTotal * tTotal)
        return (0..steps).map { i ->
            val t = tTotal * i / steps
            val q = a0 + a2 * t * t + a3 * t * t * t
            t to q
        }
    }

    fun forwardKinematics3Link(
        l1: Double,
        l2: Double,
        l3: Double,
        theta1Deg: Double,
        theta2Deg: Double,
        theta3Deg: Double
    ): Arm3FkResult {
        val t1 = Math.toRadians(theta1Deg)
        val t12 = Math.toRadians(theta1Deg + theta2Deg)
        val t123 = Math.toRadians(theta1Deg + theta2Deg + theta3Deg)
        val x1 = l1 * cos(t1)
        val y1 = l1 * sin(t1)
        val x2 = x1 + l2 * cos(t12)
        val y2 = y1 + l2 * sin(t12)
        val x3 = x2 + l3 * cos(t123)
        val y3 = y2 + l3 * sin(t123)
        return Arm3FkResult(
            x1 = x1, y1 = y1,
            x2 = x2, y2 = y2,
            x3 = x3, y3 = y3,
            endThetaDeg = theta1Deg + theta2Deg + theta3Deg
        )
    }

    /**
     * 3-DOF spatial robotic arm:
     * - Base link rotates horizontally (yaw θ1 around vertical Z-axis)
     * - Upper link L1 rotates vertically (shoulder pitch θ2)
     * - Forearm link L2 rotates vertically (elbow pitch θ3)
     */
    fun forwardKinematics3DofSpatial(
        baseHeight: Double,
        l1: Double,
        l2: Double,
        baseYawDeg: Double,
        shoulderPitchDeg: Double,
        elbowPitchDeg: Double
    ): Arm3DFkResult {
        val yaw = Math.toRadians(baseYawDeg)
        val p1 = Math.toRadians(shoulderPitchDeg)
        val p12 = Math.toRadians(shoulderPitchDeg + elbowPitchDeg)

        val cosYaw = cos(yaw)
        val sinYaw = sin(yaw)

        val r1 = l1 * cos(p1)
        val z1 = baseHeight + l1 * sin(p1)

        val r2 = r1 + l2 * cos(p12)
        val z2 = z1 + l2 * sin(p12)

        return Arm3DFkResult(
            base = Vec3(0.0, 0.0, 0.0),
            turret = Vec3(0.0, 0.0, baseHeight),
            elbow = Vec3(r1 * cosYaw, r1 * sinYaw, z1),
            endEffector = Vec3(r2 * cosYaw, r2 * sinYaw, z2),
            baseYawDeg = baseYawDeg,
            shoulderPitchDeg = shoulderPitchDeg,
            elbowPitchDeg = elbowPitchDeg
        )
    }

    /**
     * Multi-joint trajectory planner supporting Linear, Cubic, and Quintic interpolation
     * returning Position q(t), Velocity q'(t), and Acceleration q''(t) profiles w.r.t. time
     * for 2-DOF and 3-DOF robotic manipulators.
     */
    fun planArmTrajectory(
        dof: Int,
        profile: TrajectoryProfileType,
        startAnglesDeg: List<Double>,
        targetAnglesDeg: List<Double>,
        durationS: Double,
        steps: Int = 60
    ): ArmTrajectoryResult {
        val safeDof = dof.coerceIn(2, 3)
        val tTotal = durationS.coerceAtLeast(0.2)
        val safeSteps = steps.coerceAtLeast(10)

        val joints = (0 until safeDof).map { idx ->
            val q0 = startAnglesDeg.getOrElse(idx) { 0.0 }
            val qf = targetAnglesDeg.getOrElse(idx) { 0.0 }
            val dq = qf - q0

            val pos = ArrayList<Pair<Double, Double>>(safeSteps + 1)
            val vel = ArrayList<Pair<Double, Double>>(safeSteps + 1)
            val acc = ArrayList<Pair<Double, Double>>(safeSteps + 1)

            for (i in 0..safeSteps) {
                val s = i.toDouble() / safeSteps.toDouble()
                val t = s * tTotal
                val (q, qDot, qDDot) = when (profile) {
                    TrajectoryProfileType.LINEAR -> {
                        val p = q0 + dq * s
                        val v = dq / tTotal
                        val a = 0.0
                        Triple(p, v, a)
                    }
                    TrajectoryProfileType.CUBIC -> {
                        val s2 = s * s
                        val s3 = s2 * s
                        val p = q0 + dq * (3.0 * s2 - 2.0 * s3)
                        val v = (dq / tTotal) * (6.0 * s - 6.0 * s2)
                        val a = (dq / (tTotal * tTotal)) * (6.0 - 12.0 * s)
                        Triple(p, v, a)
                    }
                    TrajectoryProfileType.QUINTIC -> {
                        val s2 = s * s
                        val s3 = s2 * s
                        val s4 = s3 * s
                        val s5 = s4 * s
                        val p = q0 + dq * (10.0 * s3 - 15.0 * s4 + 6.0 * s5)
                        val v = (dq / tTotal) * (30.0 * s2 - 60.0 * s3 + 30.0 * s4)
                        val a = (dq / (tTotal * tTotal)) * (60.0 * s - 180.0 * s2 + 120.0 * s3)
                        Triple(p, v, a)
                    }
                }
                pos.add(t to q)
                vel.add(t to qDot)
                acc.add(t to qDDot)
            }

            JointTrajectorySeries(
                jointName = "Joint ${idx + 1} (θ${idx + 1})",
                shortLabel = "θ${idx + 1}",
                position = pos,
                velocity = vel,
                acceleration = acc,
                peakVelocityDegS = vel.maxOf { abs(it.second) },
                peakAccelerationDegS2 = acc.maxOf { abs(it.second) }
            )
        }

        return ArmTrajectoryResult(
            dof = safeDof,
            profile = profile,
            durationS = tTotal,
            joints = joints,
            maxVelocityDegS = joints.maxOf { it.peakVelocityDegS },
            maxAccelerationDegS2 = joints.maxOf { it.peakAccelerationDegS2 }
        )
    }
}

enum class TrajectoryProfileType(val label: String, val formulaSummary: String) {
    LINEAR(
        label = "Linear",
        formulaSummary = "q(t) = q₀ + Δq·(t/T)  |  q̇ = Δq/T  |  q̈ = 0 (infinite jerk at boundaries)"
    ),
    CUBIC(
        label = "Cubic",
        formulaSummary = "q(s) = q₀ + Δq(3s² − 2s³)  |  q̇(0)=q̇(T)=0  |  linear acceleration profile"
    ),
    QUINTIC(
        label = "Quintic",
        formulaSummary = "q(s) = q₀ + Δq(10s³ − 15s⁴ + 6s⁵)  |  q̇(0)=q̇(T)=0 and q̈(0)=q̈(T)=0 (minimum jerk)"
    )
}

data class JointTrajectorySeries(
    val jointName: String,
    val shortLabel: String,
    val position: List<Pair<Double, Double>>,
    val velocity: List<Pair<Double, Double>>,
    val acceleration: List<Pair<Double, Double>>,
    val peakVelocityDegS: Double,
    val peakAccelerationDegS2: Double
)

data class ArmTrajectoryResult(
    val dof: Int,
    val profile: TrajectoryProfileType,
    val durationS: Double,
    val joints: List<JointTrajectorySeries>,
    val maxVelocityDegS: Double,
    val maxAccelerationDegS2: Double
)

data class Arm3FkResult(
    val x1: Double,
    val y1: Double,
    val x2: Double,
    val y2: Double,
    val x3: Double,
    val y3: Double,
    val endThetaDeg: Double
)

data class Vec3(
    val x: Double,
    val y: Double,
    val z: Double
)

data class Arm3DFkResult(
    val base: Vec3,
    val turret: Vec3,
    val elbow: Vec3,
    val endEffector: Vec3,
    val baseYawDeg: Double,
    val shoulderPitchDeg: Double,
    val elbowPitchDeg: Double
)


