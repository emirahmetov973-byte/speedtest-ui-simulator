package com.example.speedtestsim

import android.content.Context
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color(0xFF141526).toArgb()
        window.navigationBarColor = Color(0xFF070A13).toArgb()
        setContent {
            SpeedtestTheme { AppRoot() }
        }
    }
}

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val controller = remember { SimController() }
    var showSettings by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        controller.config = loadConfig(context)
        initialized = true
    }
    LaunchedEffect(initialized) {
        if (!initialized) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                val dt = if (last == 0L) 0f else ((now - last) / 1_000_000_000f).coerceAtMost(0.1f)
                last = now
                controller.tick(dt, now / 1_000_000.0)
            }
        }
    }

    fun updateConfig(cfg: AppConfig) {
        controller.config = cfg
        saveConfig(context, cfg)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .onPreviewKeyEvent { ev ->
                if (ev.type == KeyEventType.KeyUp && ev.key == Key.H) {
                    showSettings = !showSettings
                    true
                } else false
            }
    ) {
        val screenKey = when (controller.phase) {
            Phase.IDLE -> "start"
            Phase.RESULT -> "result"
            else -> "test"
        }
        Crossfade(targetState = screenKey, animationSpec = tween(260), label = "screens") { key ->
            when (key) {
                "start" -> StartScreen(
                    cfg = controller.config,
                    onStart = { controller.start() },
                    onLogo = { showSettings = true },
                    onMenu = { showSettings = true }
                )
                "result" -> ResultScreen(
                    controller = controller,
                    onContinue = { controller.reset() },
                    onLogo = { showSettings = true },
                    onMenu = { showSettings = true }
                )
                else -> TestScreen(
                    controller = controller,
                    onClose = { controller.reset() },
                    onLogo = { showSettings = true },
                    onMenu = { showSettings = true }
                )
            }
        }
        if (showSettings) {
            SettingsSheet(
                cfg = controller.config,
                onChange = { updateConfig(it) },
                onDismiss = { showSettings = false },
                onSavePreset = { saveCustomPreset(context, controller.config) },
                onLoadPreset = { loadCustomPreset(context)?.let { updateConfig(it) } }
            )
        }
    }

    BackHandler(enabled = showSettings || controller.phase != Phase.IDLE) {
        if (showSettings) showSettings = false else controller.reset()
    }
}

private fun saveConfig(context: Context, cfg: AppConfig) {
    val prefs = context.getSharedPreferences("speedtest_sim", Context.MODE_PRIVATE)
    val j = JSONObject()
    j.put("connectDuration", cfg.connectDuration.toDouble())
    j.put("qoeAuto", cfg.qoeAuto)
    j.put("qoeBrowser", cfg.qoeBrowser); j.put("qoeGames", cfg.qoeGames)
    j.put("qoeVideo", cfg.qoeVideo); j.put("qoeCalls", cfg.qoeCalls)
    j.put("fractionalPing", cfg.fractionalPing)
    j.put("download", dirJson(cfg.download))
    j.put("upload", dirJson(cfg.upload))
    j.put("network", JSONObject().apply {
        put("ping", cfg.network.ping.toDouble()); put("pingRange", cfg.network.pingRange.toDouble())
        put("bloatDown", cfg.network.bloatDown.toDouble()); put("bloatUp", cfg.network.bloatUp.toDouble())
        put("jitter", cfg.network.jitter.toDouble()); put("loss", cfg.network.loss.toDouble())
    })
    j.put("meta", JSONObject().apply {
        put("provider", cfg.meta.provider); put("device", cfg.meta.device)
        put("server", cfg.meta.server); put("city", cfg.meta.city); put("finishTitle", cfg.meta.finishTitle)
    })
    prefs.edit().putString("config", j.toString()).apply()
}

private fun dirJson(d: DirConfig): JSONObject = JSONObject().apply {
    put("target", d.target.toDouble()); put("duration", d.duration.toDouble())
    put("amp", d.amp.toDouble()); put("ampUnit", d.ampUnit)
    put("freq", d.freq.toDouble()); put("freeze", d.freeze.toDouble()); put("damping", d.damping.toDouble())
    put("curve", JSONObject().apply {
        put("mode", d.curve.mode); put("p1x", d.curve.p1x.toDouble()); put("p1y", d.curve.p1y.toDouble())
        put("p2x", d.curve.p2x.toDouble()); put("p2y", d.curve.p2y.toDouble())
        put("p3x", d.curve.p3x.toDouble()); put("p3y", d.curve.p3y.toDouble()); put("steps", d.curve.steps)
    })
}

private fun loadConfig(context: Context): AppConfig {
    val prefs = context.getSharedPreferences("speedtest_sim", Context.MODE_PRIVATE)
    val raw = prefs.getString("config", null) ?: return AppConfig()
    return try {
        val j = JSONObject(raw)
        val cfg = AppConfig()
        cfg.connectDuration = j.optDouble("connectDuration", 1.2).toFloat()
        cfg.qoeAuto = j.optBoolean("qoeAuto", true)
        cfg.qoeBrowser = j.optInt("qoeBrowser", 4); cfg.qoeGames = j.optInt("qoeGames", 4)
        cfg.qoeVideo = j.optInt("qoeVideo", 4); cfg.qoeCalls = j.optInt("qoeCalls", 4)
        cfg.fractionalPing = j.optBoolean("fractionalPing", false)
        cfg.download = readDir(j.getJSONObject("download"))
        cfg.upload = readDir(j.getJSONObject("upload"))
        j.getJSONObject("network").let { n ->
            cfg.network.ping = n.optDouble("ping", 14.0).toFloat()
            cfg.network.pingRange = n.optDouble("pingRange", 2.0).toFloat()
            cfg.network.bloatDown = n.optDouble("bloatDown", 35.0).toFloat()
            cfg.network.bloatUp = n.optDouble("bloatUp", 45.0).toFloat()
            cfg.network.jitter = n.optDouble("jitter", 1.2).toFloat()
            cfg.network.loss = n.optDouble("loss", 0.0).toFloat()
        }
        j.getJSONObject("meta").let { m ->
            cfg.meta.provider = m.optString("provider", cfg.meta.provider)
            cfg.meta.device = m.optString("device", cfg.meta.device)
            cfg.meta.server = m.optString("server", cfg.meta.server)
            cfg.meta.city = m.optString("city", cfg.meta.city)
            cfg.meta.finishTitle = m.optString("finishTitle", cfg.meta.finishTitle)
        }
        cfg
    } catch (e: Exception) {
        AppConfig()
    }
}

private fun readDir(j: JSONObject): DirConfig {
    val d = DirConfig()
    d.target = j.optDouble("target", 120.0).toFloat()
    d.duration = j.optDouble("duration", 10.0).toFloat()
    d.amp = j.optDouble("amp", 3.0).toFloat()
    d.ampUnit = j.optString("ampUnit", "pct")
    d.freq = j.optDouble("freq", 2.5).toFloat()
    d.freeze = j.optDouble("freeze", 3.0).toFloat()
    d.damping = j.optDouble("damping", 0.82).toFloat()
    j.optJSONObject("curve")?.let { c ->
        d.curve = Curve(
            mode = c.optString("mode", "bezier"),
            p1x = c.optDouble("p1x", 0.10).toFloat(), p1y = c.optDouble("p1y", 0.85).toFloat(),
            p2x = c.optDouble("p2x", 0.35).toFloat(), p2y = c.optDouble("p2y", 1.0).toFloat(),
            p3x = c.optDouble("p3x", 1.0).toFloat(), p3y = c.optDouble("p3y", 1.0).toFloat(),
            steps = c.optInt("steps", 5)
        )
    }
    return d
}

private fun saveCustomPreset(context: Context, cfg: AppConfig) {
    val prefs = context.getSharedPreferences("speedtest_sim", Context.MODE_PRIVATE)
    val j = configToJson(cfg)
    prefs.edit().putString("custom_preset", j.toString()).apply()
}

private fun loadCustomPreset(context: Context): AppConfig? {
    val prefs = context.getSharedPreferences("speedtest_sim", Context.MODE_PRIVATE)
    val raw = prefs.getString("custom_preset", null) ?: return null
    return try { configFromJson(JSONObject(raw)) } catch (e: Exception) { null }
}

private fun configToJson(cfg: AppConfig): JSONObject = JSONObject().apply {
    put("connectDuration", cfg.connectDuration.toDouble())
    put("qoeAuto", cfg.qoeAuto)
    put("qoeBrowser", cfg.qoeBrowser); put("qoeGames", cfg.qoeGames)
    put("qoeVideo", cfg.qoeVideo); put("qoeCalls", cfg.qoeCalls)
    put("fractionalPing", cfg.fractionalPing)
    put("download", dirJson(cfg.download))
    put("upload", dirJson(cfg.upload))
    put("network", JSONObject().apply {
        put("ping", cfg.network.ping.toDouble()); put("pingRange", cfg.network.pingRange.toDouble())
        put("bloatDown", cfg.network.bloatDown.toDouble()); put("bloatUp", cfg.network.bloatUp.toDouble())
        put("jitter", cfg.network.jitter.toDouble()); put("loss", cfg.network.loss.toDouble())
    })
    put("meta", JSONObject().apply {
        put("provider", cfg.meta.provider); put("device", cfg.meta.device)
        put("server", cfg.meta.server); put("city", cfg.meta.city); put("finishTitle", cfg.meta.finishTitle)
    })
}

private fun configFromJson(j: JSONObject): AppConfig {
    val cfg = AppConfig()
    cfg.connectDuration = j.optDouble("connectDuration", 1.2).toFloat()
    cfg.qoeAuto = j.optBoolean("qoeAuto", true)
    cfg.qoeBrowser = j.optInt("qoeBrowser", 4); cfg.qoeGames = j.optInt("qoeGames", 4)
    cfg.qoeVideo = j.optInt("qoeVideo", 4); cfg.qoeCalls = j.optInt("qoeCalls", 4)
    cfg.fractionalPing = j.optBoolean("fractionalPing", false)
    cfg.download = readDir(j.getJSONObject("download"))
    cfg.upload = readDir(j.getJSONObject("upload"))
    j.getJSONObject("network").let { n ->
        cfg.network.ping = n.optDouble("ping", 14.0).toFloat()
        cfg.network.pingRange = n.optDouble("pingRange", 2.0).toFloat()
        cfg.network.bloatDown = n.optDouble("bloatDown", 35.0).toFloat()
        cfg.network.bloatUp = n.optDouble("bloatUp", 45.0).toFloat()
        cfg.network.jitter = n.optDouble("jitter", 1.2).toFloat()
        cfg.network.loss = n.optDouble("loss", 0.0).toFloat()
    }
    j.getJSONObject("meta").let { m ->
        cfg.meta.provider = m.optString("provider", cfg.meta.provider)
        cfg.meta.device = m.optString("device", cfg.meta.device)
        cfg.meta.server = m.optString("server", cfg.meta.server)
        cfg.meta.city = m.optString("city", cfg.meta.city)
        cfg.meta.finishTitle = m.optString("finishTitle", cfg.meta.finishTitle)
    }
    return cfg
}
