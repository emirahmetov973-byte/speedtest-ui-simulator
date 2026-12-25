package com.example.speedtestsim

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

enum class Phase { IDLE, CONNECTING, PING, DOWNLOAD, UPLOAD, RESULT }

private class FreezeState {
    var active = false
    var untilMs = 0.0
    var startMs = 0.0
    var factor = 1f
}

class SimController {
    var config by mutableStateOf(AppConfig())
    private var runCfg: AppConfig = AppConfig()

    var phase by mutableStateOf(Phase.IDLE)
        private set
    var phaseElapsed by mutableStateOf(0f)
        private set
    var phaseDuration by mutableStateOf(0f)
        private set

    var needleValue by mutableStateOf(0f)
    var needleTarget by mutableStateOf(0f)
    var resultDownload by mutableStateOf<Float?>(null)
    var resultUpload by mutableStateOf<Float?>(null)
    var lastSample by mutableStateOf(0f)

    val samplesDown = mutableStateListOf<Float>()
    val samplesUp = mutableStateListOf<Float>()

    var idlePing by mutableStateOf(14f)
    var pingDown by mutableStateOf(14f)
    var pingUp by mutableStateOf(14f)
    var jitter by mutableStateOf(1.2f)
    var loss by mutableStateOf(0f)

    private var accSum = 0.0
    private var accCount = 0
    private var lastSampleMs = 0.0
    private val noisePhaseDown = floatArrayOf(Random.nextFloat() * 6f, Random.nextFloat() * 6f, Random.nextFloat() * 6f)
    private val noisePhaseUp = floatArrayOf(Random.nextFloat() * 6f, Random.nextFloat() * 6f, Random.nextFloat() * 6f)
    private val freezeDown = FreezeState()
    private val freezeUp = FreezeState()
    private val rnd = Random(System.nanoTime())

    private fun randomSigned(): Float = rnd.nextFloat() * 2f - 1f

    fun start() {
        runCfg = config.deepCopy()
        needleValue = 0f
        needleTarget = 0f
        resultDownload = null
        resultUpload = null
        samplesDown.clear()
        samplesUp.clear()
        idlePing = runCfg.network.ping
        pingDown = runCfg.network.ping
        pingUp = runCfg.network.ping
        jitter = runCfg.network.jitter
        loss = runCfg.network.loss
        accSum = 0.0; accCount = 0; lastSample = 0f
        freezeDown.active = false; freezeUp.active = false
        phaseElapsed = 0f
        if (runCfg.connectDuration <= 0f) {
            startPhase(Phase.PING, 1.6f)
        } else {
            startPhase(Phase.CONNECTING, runCfg.connectDuration)
        }
    }

    fun reset() {
        phase = Phase.IDLE
        phaseElapsed = 0f
        phaseDuration = 0f
        needleValue = 0f
        needleTarget = 0f
        resultDownload = null
        resultUpload = null
        samplesDown.clear()
        samplesUp.clear()
    }

    private fun startPhase(p: Phase, duration: Float) {
        phase = p
        phaseElapsed = 0f
        phaseDuration = duration
        if (p == Phase.DOWNLOAD || p == Phase.UPLOAD) {
            accSum = 0.0; accCount = 0; lastSample = 0f
            lastSampleMs = 0.0
        }
    }

    private fun updatePing(dt: Float) {
        val n = runCfg.network
        val noise = randomSigned()
        val idle = idlePing + (n.ping - idlePing) * min(1f, dt * 3f) + noise * n.pingRange * 0.35f * min(1f, dt * 6f)
        idlePing = max(0.5f, idle)
        val bloat = when (phase) {
            Phase.DOWNLOAD -> n.bloatDown
            Phase.UPLOAD -> n.bloatUp
            else -> 0f
        }
        pingDown = max(0.5f, idlePing + (if (phase == Phase.DOWNLOAD) bloat else 0f) + randomSigned() * n.pingRange * 0.5f)
        pingUp = max(0.5f, idlePing + (if (phase == Phase.UPLOAD) bloat else 0f) + randomSigned() * n.pingRange * 0.5f)
        if (phase == Phase.PING) { pingDown = idlePing; pingUp = idlePing }
        jitter = max(0f, n.jitter + randomSigned() * min(n.jitter * 0.4f, 1.2f))
        loss = max(0f, n.loss + if (n.loss > 0f) randomSigned() * n.loss * 0.15f else 0f)
    }

    private fun noiseFor(dir: DirConfig, phases: FloatArray, freeze: FreezeState, t: Float, dt: Float, nowMs: Double): Pair<Float, Float> {
        val f = dir.freq
        val a = sin(2.0 * PI * f * t * 1.0 + phases[0]).toFloat() * 0.55f +
                sin(2.0 * PI * f * t * 1.73 + phases[1]).toFloat() * 0.28f +
                sin(2.0 * PI * f * t * 2.91 + phases[2]).toFloat() * 0.17f
        if (!freeze.active && dir.freeze > 0f) {
            val pPerSec = dir.freeze / 100f
            if (rnd.nextFloat() < pPerSec * dt) {
                freeze.active = true
                freeze.untilMs = nowMs + 250.0 + rnd.nextDouble() * 550.0
                freeze.factor = 0.60f + rnd.nextFloat() * 0.25f
                freeze.startMs = nowMs
            }
        }
        var mul = 1f
        if (freeze.active) {
            if (nowMs > freeze.untilMs) {
                val rec = min(1f, ((nowMs - freeze.untilMs) / 250.0).toFloat())
                mul = 1f - (1f - freeze.factor) * (1f - rec)
                if (rec >= 1f) freeze.active = false
            } else {
                val settle = min(1f, ((nowMs - freeze.startMs) / 90.0).toFloat())
                mul = 1f - (1f - freeze.factor) * settle
            }
        }
        val amp = if (dir.ampUnit == "pct") dir.target * (dir.amp / 100f) else dir.amp
        return Pair(a * amp, mul)
    }

    private fun sampleValue(dir: DirConfig, phases: FloatArray, freeze: FreezeState, x: Float, t: Float, dt: Float, nowMs: Double): Float {
        val curveY = evalCurve(dir.curve, x)
        val (noise, freezeMul) = noiseFor(dir, phases, freeze, t, dt, nowMs)
        val v = max(0f, dir.target * curveY * freezeMul + noise)
        if (x >= 0.22f) {
            accSum += v
            accCount += 1
        }
        lastSample = v
        return v
    }

    fun tick(dt: Float, nowMs: Double) {
        when (phase) {
            Phase.IDLE, Phase.RESULT -> {
                if (phase == Phase.RESULT && resultUpload != null) {
                    needleValue += (resultUpload!! - needleValue) * 0.08f
                }
            }
            Phase.CONNECTING -> {
                phaseElapsed += dt
                if (phaseElapsed >= phaseDuration) startPhase(Phase.PING, 1.6f)
            }
            Phase.PING -> {
                phaseElapsed += dt
                updatePing(dt)
                needleTarget = 0f
                needleValue += (0f - needleValue) * 0.2f
                if (phaseElapsed >= phaseDuration) startPhase(Phase.DOWNLOAD, runCfg.download.duration)
            }
            Phase.DOWNLOAD, Phase.UPLOAD -> {
                phaseElapsed += dt
                updatePing(dt)
                val isDown = phase == Phase.DOWNLOAD
                val dir = if (isDown) runCfg.download else runCfg.upload
                val x = (phaseElapsed / max(0.001f, dir.duration)).coerceIn(0f, 1f)
                val valSample = sampleValue(dir, if (isDown) noisePhaseDown else noisePhaseUp, if (isDown) freezeDown else freezeUp, x, phaseElapsed, dt, nowMs)
                needleTarget = valSample
                val alpha = 1f - dir.damping.coerceIn(0.001f, 0.995f).pow(dt * 60f)
                needleValue += (needleTarget - needleValue) * alpha
                if (nowMs - lastSampleMs >= 40) {
                    lastSampleMs = nowMs
                    val list = if (isDown) samplesDown else samplesUp
                    list.add(valSample)
                    if (list.size > 160) list.removeAt(0)
                }
                if (phaseElapsed >= dir.duration) {
                    val avg = if (accCount > 0) (accSum / accCount).toFloat() else 0f
                    if (isDown) {
                        resultDownload = avg
                        startPhase(Phase.UPLOAD, runCfg.upload.duration)
                    } else {
                        resultUpload = avg
                        startPhase(Phase.RESULT, 0f)
                    }
                }
            }
        }
    }

    fun activeDirConfig(): DirConfig = if (phase == Phase.UPLOAD || phase == Phase.RESULT) runCfg.upload else runCfg.download
    fun currentDisplayDir(): Boolean = phase == Phase.UPLOAD
    fun displayedSamples(): List<Float> = samplesDown
    fun gaugeTarget(): Float = when {
        phase == Phase.UPLOAD || phase == Phase.RESULT -> if (phase == Phase.RESULT) runCfg.upload.target else runCfg.upload.target
        else -> runCfg.download.target
    }
}
