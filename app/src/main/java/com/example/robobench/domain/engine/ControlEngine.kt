package com.example.robobench.domain.engine

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt

enum class ControlPlantType(
    val label: String,
    val unit: String,
    val defaultSetpoint: Double,
    val defaultKp: Double,
    val defaultKi: Double,
    val defaultKd: Double
) {
    DC_MOTOR_SPEED("DC Motor Speed", "RPM", 100.0, 1.4, 2.2, 0.06),
    MOTOR_POSITION("Servo / Motor Position", "deg", 90.0, 2.5, 0.4, 0.35),
    SELF_BALANCING("Self-Balancing Tilt", "deg", 0.0, 4.2, 1.0, 0.55),
    TEMPERATURE("Thermal Chamber", "°C", 60.0, 1.8, 0.9, 0.15)
}

data class PidSample(
    val timeS: Double,
    val setpoint: Double,
    val output: Double,
    val error: Double,
    val controlEffort: Double
)

data class PidSimulationResult(
    val samples: List<PidSample>,
    val riseTimeS: Double?,
    val overshootPercent: Double,
    val settlingTimeS: Double?,
    val steadyStateError: Double
)

data class FilterSample(
    val timeS: Double,
    val noisyRaw: Double,
    val trueSignal: Double,
    val filtered: Double
)

object ControlEngine {

    fun simulatePid(
        plant: ControlPlantType,
        kp: Double,
        ki: Double,
        kd: Double,
        setpoint: Double = plant.defaultSetpoint,
        durationS: Double = 4.0,
        dt: Double = 0.02
    ): PidSimulationResult {
        val steps = (durationS / dt).toInt().coerceIn(50, 400)
        var y = if (plant == ControlPlantType.SELF_BALANCING) 18.0 else 0.0 // initial tilt disturbance for balancing
        var v = 0.0
        var integral = 0.0
        var prevErr = setpoint - y
        val samples = mutableListOf<PidSample>()

        // Plant dynamics parameters: y'' + 2*zeta*wn*y' + a0*y = gain * u
        val (damping, stiffness, gain, uClamp) = when (plant) {
            ControlPlantType.DC_MOTOR_SPEED -> Quad(3.2, 1.8, 3.8, 250.0)
            ControlPlantType.MOTOR_POSITION -> Quad(2.4, 0.0, 4.5, 220.0)
            ControlPlantType.SELF_BALANCING -> Quad(1.2, -3.5, 5.2, 180.0)
            ControlPlantType.TEMPERATURE -> Quad(1.6, 0.9, 1.8, 160.0)
        }

        for (i in 0..steps) {
            val t = i * dt
            val err = setpoint - y
            integral = (integral + err * dt).coerceIn(-150.0, 150.0)
            val deriv = (err - prevErr) / dt
            val u = (kp * err + ki * integral + kd * deriv).coerceIn(-uClamp, uClamp)

            samples.add(PidSample(t, setpoint, y, err, u))

            // Semi-implicit Euler / RK2 step
            val accel = gain * u - damping * v - stiffness * y
            val vMid = v + 0.5 * accel * dt
            val yMid = y + 0.5 * v * dt
            val accelMid = gain * u - damping * vMid - stiffness * yMid
            v += accelMid * dt
            y += vMid * dt
            y = y.coerceIn(-500.0, 500.0)
            prevErr = err
        }

        val initialY = samples.first().output
        val stepDelta = setpoint - initialY
        val absDelta = abs(stepDelta).coerceAtLeast(1e-6)

        // Rise time (10% to 90%)
        val t10 = samples.firstOrNull { (it.output - initialY) / stepDelta >= 0.1 }?.timeS
        val t90 = samples.firstOrNull { (it.output - initialY) / stepDelta >= 0.9 }?.timeS
        val riseTime = if (t10 != null && t90 != null && t90 >= t10) t90 - t10 else null

        // Overshoot %
        val peakProgress = samples.maxOf { (it.output - initialY) / stepDelta }
        val overshoot = ((peakProgress - 1.0) * 100.0).coerceAtLeast(0.0)

        // Settling time (stays within ±2% of step delta)
        val band = 0.02 * absDelta
        val lastOutsideIdx = samples.indexOfLast { abs(it.output - setpoint) > band }
        val settlingTime = if (lastOutsideIdx < samples.lastIndex) samples[(lastOutsideIdx + 1).coerceAtMost(samples.lastIndex)].timeS else null

        val ssErr = abs(samples.last().error)

        return PidSimulationResult(
            samples = samples,
            riseTimeS = riseTime,
            overshootPercent = overshoot,
            settlingTimeS = settlingTime,
            steadyStateError = ssErr
        )
    }

    // First-order Bode Magnitude (dB) and Phase (deg) for H(s) = 1 / (1 + s/wc)
    fun firstOrderBode(cutoffHz: Double): List<Triple<Double, Double, Double>> {
        val fc = cutoffHz.coerceAtLeast(0.1)
        return (0..24).map { idx ->
            val expVal = -1.0 + (idx / 24.0) * 3.0 // 0.1*fc to 100*fc
            val ratio = Math.pow(10.0, expVal)
            val f = fc * ratio
            val magDb = -20.0 * log10(sqrt(1.0 + ratio * ratio))
            val phaseDeg = -atan2(ratio, 1.0) * 180.0 / PI
            Triple(f, magDb, phaseDeg)
        }
    }

    // 1D Kalman Filter demonstration smoothing noisy IMU/sensor signal
    fun kalmanFilterDemo(processNoiseQ: Double, measurementNoiseR: Double): List<FilterSample> {
        val q = processNoiseQ.coerceAtLeast(1e-4)
        val r = measurementNoiseR.coerceAtLeast(1e-3)
        var xEst = 0.0
        var pEst = 1.0
        val out = mutableListOf<FilterSample>()
        for (i in 0..60) {
            val t = i * 0.1
            val truth = 25.0 * sin(t * 0.9) + 10.0
            // Deterministic pseudo-noise for repeatable education comparison
            val noise = 6.5 * sin(i * 12.7) + 3.2 * sin(i * 29.3)
            val z = truth + noise

            // Predict
            pEst += q
            // Update
            val k = pEst / (pEst + r)
            xEst += k * (z - xEst)
            pEst *= (1.0 - k)

            out.add(FilterSample(t, z, truth, xEst))
        }
        return out
    }

    private data class Quad(val a: Double, val b: Double, val c: Double, val d: Double)
}
