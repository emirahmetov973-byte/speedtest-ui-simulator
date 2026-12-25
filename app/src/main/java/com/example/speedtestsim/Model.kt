package com.example.speedtestsim

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

data class Curve(
    var mode: String = "bezier", // bezier | stepped
    var p1x: Float = 0.10f, var p1y: Float = 0.85f,
    var p2x: Float = 0.35f, var p2y: Float = 1.00f,
    var p3x: Float = 1.00f, var p3y: Float = 1.00f,
    var steps: Int = 5
) {
    fun copyDeep() = copy()
}

data class DirConfig(
    var target: Float = 120f,
    var duration: Float = 10f,
    var curve: Curve = Curve(),
    var amp: Float = 3f,
    var ampUnit: String = "pct",
    var freq: Float = 2.5f,
    var freeze: Float = 3f,
    var damping: Float = 0.82f
)

data class NetConfig(
    var ping: Float = 14f,
    var pingRange: Float = 2f,
    var bloatDown: Float = 35f,
    var bloatUp: Float = 45f,
    var jitter: Float = 1.2f,
    var loss: Float = 0f
)

data class MetaConfig(
    var provider: String = "Your Provider",
    var device: String = "Device Model",
    var server: String = "Test Server",
    var city: String = "City",
    var finishTitle: String = "РЕЗУЛЬТАТ"
)

data class AppConfig(
    var download: DirConfig = DirConfig(target = 120f, duration = 10f),
    var upload: DirConfig = DirConfig(target = 40f, duration = 10f, curve = Curve(p1x = 0.10f, p1y = 0.85f, p2x = 0.35f, p2y = 1f, p3x = 1f, p3y = 1f)),
    var network: NetConfig = NetConfig(),
    var meta: MetaConfig = MetaConfig(),
    var connectDuration: Float = 1.2f,
    var qoeAuto: Boolean = true,
    var qoeBrowser: Int = 4,
    var qoeGames: Int = 4,
    var qoeVideo: Int = 4,
    var qoeCalls: Int = 4,
    var fractionalPing: Boolean = false
)

val CURVE_PRESETS = linkedMapOf(
    "linear" to ("Линейный" to Curve(p1x = 0.33f, p1y = 0.33f, p2x = 0.66f, p2y = 0.66f, p3x = 1f, p3y = 1f)),
    "easeIn" to ("Плавный старт" to Curve(p1x = 0.62f, p1y = 0.05f, p2x = 0.85f, p2y = 0.35f, p3x = 1f, p3y = 1f)),
    "easeOut" to ("Резкий старт + плато" to Curve(p1x = 0.10f, p1y = 0.85f, p2x = 0.35f, p2y = 1f, p3x = 1f, p3y = 1f)),
    "sCurve" to ("S-кривая" to Curve(p1x = 0.65f, p1y = 0f, p2x = 0.35f, p2y = 1f, p3x = 1f, p3y = 1f)),
    "stepped" to ("Ступенчатый TCP" to Curve(p1x = 0.30f, p1y = 0.30f, p2x = 0.70f, p2y = 0.70f, p3x = 1f, p3y = 1f, steps = 5).also { it.mode = "stepped" })
)

val SCENARIOS: Map<String, Pair<String, () -> Snapshot>> = linkedMapOf(
    "mobile4g" to ("Мобильный 4G (Vodafone)" to {
        val c = AppConfig().apply {
            download.target = 78f; upload.target = 26f
            download.duration = 10f; upload.duration = 10f
            download.amp = 6f; upload.amp = 7f
            download.freq = 3.2f; upload.freq = 3.4f
            download.freeze = 5f; upload.freeze = 6f
            download.damping = 0.74f; upload.damping = 0.72f
            download.curve = Curve(p1x = 0.18f, p1y = 0.8f, p2x = 0.5f, p2y = 0.92f, p3x = 1f, p3y = 0.94f)
            upload.curve = Curve(p1x = 0.18f, p1y = 0.8f, p2x = 0.5f, p2y = 0.92f, p3x = 1f, p3y = 0.94f)
            network.ping = 21f; network.pingRange = 4f; network.bloatDown = 48f; network.bloatUp = 39f
            network.jitter = 4f; network.loss = 0f
            meta.provider = "Vodafone Ukraine"; meta.device = "24115RA8EG"
            meta.server = "Test Server"; meta.city = "City"
        }
        Snapshot(Config = c)
    }),
    "gpon" to ("Оптика GPON (1 Гбит)" to {
        val c = AppConfig().apply {
            download.target = 924f; upload.target = 912f
            download.duration = 10f; upload.duration = 10f
            download.amp = 1.4f; upload.amp = 1.4f
            download.freq = 2.8f; upload.freq = 2.8f
            download.freeze = 0f; upload.freeze = 0f
            download.damping = 0.86f; upload.damping = 0.86f
            download.curve = Curve(p1x = 0.1f, p1y = 0.88f, p2x = 0.32f, p2y = 1f, p3x = 1f, p3y = 1f)
            upload.curve = Curve(p1x = 0.1f, p1y = 0.88f, p2x = 0.32f, p2y = 1f, p3x = 1f, p3y = 1f)
            network.ping = 3f; network.pingRange = 1f; network.bloatDown = 6f; network.bloatUp = 5f
            network.jitter = 1f; network.loss = 0f
            meta.provider = "Kyivstar Home Internet"; meta.device = "GPON ONT"; meta.server = "Test Server"; meta.city = "City"
        }
        Snapshot(Config = c)
    }),
    "wifi5" to ("Wi-Fi 5 ГГц (Тариф 300)" to {
        val c = AppConfig().apply {
            download.target = 276f; upload.target = 268f
            download.duration = 10f; upload.duration = 10f
            download.amp = 2.5f; upload.amp = 2.5f
            download.freq = 3.5f; upload.freq = 3.5f
            download.freeze = 1f; upload.freeze = 1f
            download.damping = 0.82f; upload.damping = 0.82f
            download.curve = Curve(p1x = 0.12f, p1y = 0.82f, p2x = 0.4f, p2y = 1f, p3x = 1f, p3y = 1f)
            upload.curve = Curve(p1x = 0.12f, p1y = 0.82f, p2x = 0.4f, p2y = 1f, p3x = 1f, p3y = 1f)
            network.ping = 7f; network.pingRange = 2f; network.bloatDown = 14f; network.bloatUp = 12f
            network.jitter = 2f; network.loss = 0f
        }
        Snapshot(Config = c)
    }),
    "10g" to ("Экстрим 10G (Серверный)" to {
        val c = AppConfig().apply {
            download.target = 8420f; upload.target = 7890f
            download.duration = 11f; upload.duration = 11f
            download.amp = 2f; upload.amp = 2f
            download.freq = 4f; upload.freq = 4f
            download.freeze = 0f; upload.freeze = 0f
            download.damping = 0.84f; upload.damping = 0.84f
            download.curve = Curve(p1x = 0.12f, p1y = 0.85f, p2x = 0.35f, p2y = 1f, p3x = 1f, p3y = 1f)
            upload.curve = Curve(p1x = 0.12f, p1y = 0.85f, p2x = 0.35f, p2y = 1f, p3x = 1f, p3y = 1f)
            network.ping = 1f; network.pingRange = 1f; network.bloatDown = 2f; network.bloatUp = 2f
            network.jitter = 1f; network.loss = 0f
            qoeAuto = true
        }
        Snapshot(Config = c)
    }),
    "100g" to ("Гипер-канал 100G (Лаборатория)" to {
        val c = AppConfig().apply {
            download.target = 64500f; upload.target = 58200f
            download.duration = 12f; upload.duration = 12f
            download.amp = 1.5f; upload.amp = 1.5f
            download.freq = 4f; upload.freq = 4f
            download.freeze = 0f; upload.freeze = 0f
            download.damping = 0.85f; upload.damping = 0.85f
            download.curve = Curve(p1x = 0.30f, p1y = 0.30f, p2x = 0.70f, p2y = 0.70f, p3x = 1f, p3y = 1f, steps = 5).also { it.mode = "stepped" }
            upload.curve = Curve(p1x = 0.30f, p1y = 0.30f, p2x = 0.70f, p2y = 0.70f, p3x = 1f, p3y = 1f, steps = 5).also { it.mode = "stepped" }
            network.ping = 1f; network.pingRange = 0f; network.bloatDown = 1f; network.bloatUp = 1f
            network.jitter = 0f; network.loss = 0f
            qoeAuto = true
        }
        Snapshot(Config = c)
    })
)

data class Snapshot(val Config: AppConfig)

private fun bezierPoint(c: Curve, t: Float): Pair<Float, Float> {
    val u = 1f - t
    val x = 3 * u * u * t * c.p1x + 3 * u * t * t * c.p2x + t * t * t * c.p3x
    val y = 3 * u * u * t * c.p1y + 3 * u * t * t * c.p2y + t * t * t * c.p3y
    return Pair(x, y)
}

fun bezierY(c: Curve, x: Float): Float {
    if (x <= 0f) return 0f
    if (x >= 1f) return c.p3y
    var lo = 0f; var hi = 1f
    repeat(24) {
        val mid = (lo + hi) * 0.5f
        val px = bezierPoint(c, mid).first
        if (px < x) lo = mid else hi = mid
    }
    return bezierPoint(c, (lo + hi) * 0.5f).second
}

fun evalCurve(c: Curve, xIn: Float): Float {
    val x = xIn.coerceIn(0f, 1f)
    var y = bezierY(c, x)
    if (c.mode == "stepped") {
        val n = max(1, c.steps)
        val scaled = y * n
        val k = kotlin.math.floor(scaled.toDouble()).toFloat()
        val f = scaled - k
        val s = ((f - 0.72f) / 0.28f).coerceIn(0f, 1f)
        val eased = s * s * (3 - 2 * s)
        y = if (k >= n) 1f else (k + eased) / n
    }
    return max(0f, y)
}

val GAUGE_SCALE = intArrayOf(0, 5, 10, 50, 100, 250, 500, 750, 1000)

fun gaugeScaleFor(target: Float): IntArray {
    var mult = 1
    while (target > 1000f * mult && mult < 1_000_000) mult *= 10
    return intArrayOf(0, 5 * mult, 10 * mult, 50 * mult, 100 * mult, 250 * mult, 500 * mult, 750 * mult, 1000 * mult)
}

fun valueToFraction(value: Float, scale: IntArray = GAUGE_SCALE): Float {
    val last = scale.size - 1
    var seg = 0
    for (i in 1 until scale.size) {
        if (scale[i] <= value) seg = i else break
    }
    if (seg == last) return 1f
    return ((seg + (value - scale[seg]) / (scale[seg + 1] - scale[seg])) / last).coerceIn(0f, 1f)
}

fun fmtComma(v: Float, d: Int = 1): String {
    if (v.isNaN()) return "—"
    val k = 10f.pow(d)
    val rounded = (v * k).roundToInt() / k
    return String.format(java.util.Locale.US, "%.${d}f", rounded).replace('.', ',')
}

fun scaleLabel(v: Int): String {
    fun fmt(x: Float): String {
        val s = if (x == x.toInt().toFloat()) x.toInt().toString() else String.format(java.util.Locale.US, "%.1f", x).trimEnd('0').trimEnd('.')
        return s
    }
    return when {
        v >= 1_000_000 -> fmt(v / 1_000_000f) + "M"
        v >= 1000 -> fmt(v / 1000f) + "k"
        else -> v.toString()
    }
}

fun fmtSpeed(v: Float): String = when {
    v >= 1000f -> String.format(java.util.Locale.US, "%.0f", v)
    v >= 100f -> fmtComma(v, 1)
    else -> fmtComma(v, 2)
}

fun Curve.deepCopy() = copy()
fun DirConfig.deepCopy() = copy(curve = curve.deepCopy())
fun NetConfig.deepCopy() = copy()
fun MetaConfig.deepCopy() = copy()
fun AppConfig.deepCopy() = AppConfig(
    download = download.deepCopy(),
    upload = upload.deepCopy(),
    network = network.deepCopy(),
    meta = meta.deepCopy(),
    connectDuration = connectDuration,
    qoeAuto = qoeAuto,
    qoeBrowser = qoeBrowser,
    qoeGames = qoeGames,
    qoeVideo = qoeVideo,
    qoeCalls = qoeCalls,
    fractionalPing = fractionalPing
)
