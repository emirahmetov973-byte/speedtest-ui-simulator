package com.example.speedtestsim

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    cfg: AppConfig,
    onChange: (AppConfig) -> Unit,
    onDismiss: () -> Unit,
    onSavePreset: () -> Unit,
    onLoadPreset: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeDir by remember { mutableStateOf("download") }
    val dirCfg = if (activeDir == "download") cfg.download else cfg.upload
    fun updateDir(block: (DirConfig) -> DirConfig) {
        onChange(
            if (activeDir == "download") cfg.copy(download = block(cfg.download))
            else cfg.copy(upload = block(cfg.upload))
        )
    }
    fun updateNet(block: (NetConfig) -> NetConfig) {
        onChange(cfg.copy(network = block(cfg.network)))
    }
    fun updateMeta(block: (MetaConfig) -> MetaConfig) {
        onChange(cfg.copy(meta = block(cfg.meta)))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF10182A),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 28.dp)
        ) {
            Text("Simulation Control", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text("Настройки сохраняются автоматически", color = TextDim, fontSize = 9.sp)

            SectionTitle("Пресеты сценариев")
            val scenarioKeys = SCENARIOS.keys.toList()
            for (row in scenarioKeys.chunked(2)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    row.forEach { key ->
                        val (label, factory) = SCENARIOS[key]!!
                        SmallButton(label, Modifier.weight(1f)) {
                            val sc = factory().Config
                            val merged = sc.copy(connectDuration = cfg.connectDuration)
                            onChange(merged)
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                SmallButton("Сохранить свой пресет", Modifier.weight(1f)) { onSavePreset() }
                SmallButton("Загрузить свой пресет", Modifier.weight(1f)) { onLoadPreset() }
            }
            Spacer(Modifier.height(6.dp))

            SectionTitle("Расширенные настройки")
            Text("QoE-точки и формат Ping", color = TextDim, fontSize = 9.sp)
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                SegButton("QoE Авто", cfg.qoeAuto, Modifier.weight(1f), false) { onChange(cfg.copy(qoeAuto = true)) }
                SegButton("QoE Ручной", !cfg.qoeAuto, Modifier.weight(1f), true) { onChange(cfg.copy(qoeAuto = false)) }
            }
            if (!cfg.qoeAuto) {
                Spacer(Modifier.height(4.dp))
                SliderRow("Браузер, точек", cfg.qoeBrowser.toFloat(), 0f..5f) { v -> onChange(cfg.copy(qoeBrowser = v.toInt())) }
                SliderRow("Игры, точек", cfg.qoeGames.toFloat(), 0f..5f) { v -> onChange(cfg.copy(qoeGames = v.toInt())) }
                SliderRow("Видео, точек", cfg.qoeVideo.toFloat(), 0f..5f) { v -> onChange(cfg.copy(qoeVideo = v.toInt())) }
                SliderRow("Видеозвонки, точек", cfg.qoeCalls.toFloat(), 0f..5f) { v -> onChange(cfg.copy(qoeCalls = v.toInt())) }
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                SegButton("Ping целый", !cfg.fractionalPing, Modifier.weight(1f), false) { onChange(cfg.copy(fractionalPing = false)) }
                SegButton("Ping дробный", cfg.fractionalPing, Modifier.weight(1f), true) { onChange(cfg.copy(fractionalPing = true)) }
            }
            Spacer(Modifier.height(4.dp))

            SectionTitle("Направление")
            Row(
                Modifier.fillMaxWidth().background(Color(0xFF141B2E), RoundedCornerShape(10.dp)).padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                SegButton("Download", activeDir == "download", Modifier.weight(1f), false) { activeDir = "download" }
                SegButton("Upload", activeDir == "upload", Modifier.weight(1f), true) { activeDir = "upload" }
            }

            SectionTitle("Скорость и фаза")
            FieldRow("Целевая скорость, Мбит/с", dirCfg.target.toString()) { v ->
                v.toFloatOrNull()?.let { updateDir { d -> d.copy(target = it.coerceIn(0.1f, 1_000_000_000f)) } }
            }
            FieldRow("Длительность фазы, сек", dirCfg.duration.toString()) { v ->
                v.toFloatOrNull()?.let { updateDir { d -> d.copy(duration = it.coerceIn(2f, 60f)) } }
            }
            FieldRow("Фаза подключения, сек", cfg.connectDuration.toString()) { v ->
                v.toFloatOrNull()?.let { onChange(cfg.copy(connectDuration = it.coerceIn(0f, 5f))) }
            }
            Text("Шкала: 0 — 1000 Мбит/с (9 отметок, стрелка упирается в 1k).\nЛимит подкрутки скорости: 0.1 — 1 000 000 000 Мбит/с; счётчик идёт дальше 1k.", color = TextDim, fontSize = 9.5.sp, lineHeight = 14.sp)

            Spacer(Modifier.height(6.dp))
            FieldRow("Свой Ping, мс", cfg.network.ping.toString()) { v ->
                v.toFloatOrNull()?.let { x -> updateNet { it.copy(ping = x.coerceIn(1f, 2000f)) } }
            }
            FieldRow("Ping колеблется, ± мс", cfg.network.pingRange.toString()) { v ->
                v.toFloatOrNull()?.let { x -> updateNet { it.copy(pingRange = x.coerceIn(0f, 500f)) } }
            }
            Text("Пресеты Ping", color = TextMuted, fontSize = 10.sp)
            Spacer(Modifier.height(5.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SmallButton("Оптика 4", Modifier.weight(1f)) {
                    updateNet { it.copy(ping = 4f, pingRange = 1f, jitter = 0.3f, bloatDown = 2f, bloatUp = 3f) }
                }
                SmallButton("Кабель 14", Modifier.weight(1f)) {
                    updateNet { it.copy(ping = 14f, pingRange = 2f, jitter = 1.2f, bloatDown = 25f, bloatUp = 35f) }
                }
                SmallButton("LTE 45", Modifier.weight(1f)) {
                    updateNet { it.copy(ping = 45f, pingRange = 12f, jitter = 8.5f, bloatDown = 110f, bloatUp = 85f) }
                }
                SmallButton("ADSL 60", Modifier.weight(1f)) {
                    updateNet { it.copy(ping = 60f, pingRange = 8f, jitter = 5f, bloatDown = 130f, bloatUp = 100f) }
                }
            }

            SectionTitle("Кривая разгона (Bezier)")
            val presetKeys = CURVE_PRESETS.keys.toList()
            for (row in presetKeys.chunked(2)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    row.forEach { key ->
                        val (label, curve) = CURVE_PRESETS[key]!!
                        SmallButton(label, Modifier.weight(1f)) {
                            updateDir { it.copy(curve = curve.copyDeep()) }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
            }
            BezierEditor(
                curve = dirCfg.curve,
                onChange = { newCurve -> updateDir { it.copy(curve = newCurve) } },
                modifier = Modifier.fillMaxWidth().height(190.dp)
            )
            Text("Тяните точки P1, P2, P3 пальцем. X — время, Y — % скорости.", color = TextDim, fontSize = 9.sp)

            SectionTitle("Колебания и шум")
            FieldRow("Амплитуда", dirCfg.amp.toString()) { v ->
                v.toFloatOrNull()?.let { a -> updateDir { it.copy(amp = a.coerceIn(0f, 100f)) } }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                SegButton("%", dirCfg.ampUnit == "pct", Modifier.weight(1f), false) { updateDir { it.copy(ampUnit = "pct") } }
                SegButton("Мбит/с", dirCfg.ampUnit == "mbps", Modifier.weight(1f), false) { updateDir { it.copy(ampUnit = "mbps") } }
            }
            FieldRow("Частота колебаний, Гц", dirCfg.freq.toString()) { v ->
                v.toFloatOrNull()?.let { f -> updateDir { it.copy(freq = f.coerceIn(0.1f, 30f)) } }
            }
            FieldRow("Микрофризы, %/с", dirCfg.freeze.toString()) { v ->
                v.toFloatOrNull()?.let { f -> updateDir { it.copy(freeze = f.coerceIn(0f, 100f)) } }
            }
            SliderRow("Инерция стрелки", dirCfg.damping, 0.05f..0.99f) { v ->
                updateDir { it.copy(damping = v) }
            }

            SectionTitle("Пинг и сеть")
            FieldRow("Idle Ping, мс", cfg.network.ping.toString()) { v ->
                v.toFloatOrNull()?.let { x -> updateNet { it.copy(ping = x.coerceIn(1f, 2000f)) } }
            }
            FieldRow("Download Ping, мс", cfg.network.bloatDown.toString()) { v ->
                v.toFloatOrNull()?.let { x -> updateNet { it.copy(bloatDown = x.coerceIn(0f, 2000f)) } }
            }
            FieldRow("Upload Ping, мс", cfg.network.bloatUp.toString()) { v ->
                v.toFloatOrNull()?.let { x -> updateNet { it.copy(bloatUp = x.coerceIn(0f, 2000f)) } }
            }
            FieldRow("Колебания Ping, ± мс", cfg.network.pingRange.toString()) { v ->
                v.toFloatOrNull()?.let { x -> updateNet { it.copy(pingRange = x.coerceIn(0f, 500f)) } }
            }
            FieldRow("Jitter, мс", cfg.network.jitter.toString()) { v ->
                v.toFloatOrNull()?.let { x -> updateNet { it.copy(jitter = x.coerceIn(0f, 500f)) } }
            }

            SectionTitle("Липовые данные (кастом)")
            Text("Любой текст ниже — выдуманные провайдер, сервер, устройство и город. Сохраняется в настройках.", color = TextDim, fontSize = 9.sp, lineHeight = 13.sp)
            Spacer(Modifier.height(4.dp))
            FieldRow("Кастомный провайдер", cfg.meta.provider) { v -> updateMeta { it.copy(provider = v) } }
            FieldRow("Модель / IP", cfg.meta.device) { v -> updateMeta { it.copy(device = v) } }
            FieldRow("Кастомный сервер", cfg.meta.server) { v -> updateMeta { it.copy(server = v) } }
            FieldRow("Город", cfg.meta.city) { v -> updateMeta { it.copy(city = v) } }
            FieldRow("Заголовок финала", cfg.meta.finishTitle) { v -> updateMeta { it.copy(finishTitle = v) } }
            Spacer(Modifier.height(5.dp))
            SmallButton("Сгенерировать другие липовые данные", Modifier.fillMaxWidth()) {
                updateMeta {
                    it.copy(
                        provider = listOf("FakeNet ISP", "MegaLink Telecom", "SpeedWave", "FiberOne", "SkyLine Networks").random(),
                        device = "Demo Phone " + listOf("4G", "5G", "Lite", "Pro").random(),
                        server = listOf("Test Server #1", "Demo Edge Node", "Local Speed Node", "Cloud Rack 7").random(),
                        city = listOf("Test City", "Demo Town", "Sample Region").random()
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Spacer(Modifier.height(14.dp))
    Text(text.uppercase(), color = TealAccent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun SmallButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .background(Color(0xFF171E33), RoundedCornerShape(9.dp))
            .border(1.dp, LineColor, RoundedCornerShape(9.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 9.dp)
    ) {
        Text(label, color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Medium, lineHeight = 12.sp)
    }
}

@Composable
private fun SegButton(label: String, active: Boolean, modifier: Modifier = Modifier, uploadStyle: Boolean, onClick: () -> Unit) {
    val bg = if (active) {
        if (uploadStyle) Brush.horizontalGradient(listOf(Color(0xFF8B3FD6), Color(0xFFE97BCE)))
        else Brush.horizontalGradient(listOf(Color(0xFF1FA4E9), Color(0xFF2EE6C8)))
    } else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
    Box(
        modifier = modifier
            .background(bg, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (active) Color.White else TextMuted, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FieldRow(label: String, value: String, onValueChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextMuted, fontSize = 10.5.sp, modifier = Modifier.weight(1f))
        var text by remember(value) { mutableStateOf(value) }
        BasicTextField(
            value = text,
            onValueChange = { text = it; onValueChange(it) },
            singleLine = true,
            textStyle = TextStyle(color = Color.White, fontSize = 11.sp, fontFamily = GaugeMono, fontWeight = FontWeight.Normal),
            modifier = Modifier
                .width(130.dp)
                .background(Color(0xFF161D31), RoundedCornerShape(8.dp))
                .border(1.dp, LineColor, RoundedCornerShape(8.dp))
                .padding(horizontal = 9.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun SliderRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Row(Modifier.fillMaxWidth()) {
            Text(label, color = TextMuted, fontSize = 10.5.sp, modifier = Modifier.weight(1f))
            Text(String.format(java.util.Locale.US, "%.2f", value), color = TealAccent, fontSize = 10.5.sp, fontFamily = GaugeMono)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = TealAccent,
                activeTrackColor = TealAccent,
                inactiveTrackColor = LineColor
            )
        )
    }
}

@Composable
private fun BezierEditor(
    curve: Curve,
    onChange: (Curve) -> Unit,
    modifier: Modifier = Modifier
) {
    val curveState = rememberUpdatedState(curve)
    val onChangeState = rememberUpdatedState(onChange)
    var activeHandle by remember { mutableStateOf(0) }
    val yMax = 1.12f

    Canvas(
        modifier = modifier
            .background(Color(0xFF0C1222), RoundedCornerShape(11.dp))
            .border(1.dp, LineColor, RoundedCornerShape(11.dp))
            .padding(6.dp)
            .pointerInput(Unit) {
                fun toPx(p: Pair<Float, Float>): Offset {
                    val padL = 26.dp.toPx(); val padR = 10.dp.toPx(); val padT = 10.dp.toPx(); val padB = 18.dp.toPx()
                    val gw = size.width - padL - padR
                    val gh = size.height - padT - padB
                    return Offset(padL + p.first * gw, padT + (1f - p.second / yMax) * gh)
                }
                fun toNorm(o: Offset): Pair<Float, Float> {
                    val padL = 26.dp.toPx(); val padR = 10.dp.toPx(); val padT = 10.dp.toPx(); val padB = 18.dp.toPx()
                    val gw = size.width - padL - padR
                    val gh = size.height - padT - padB
                    return Pair(((o.x - padL) / gw), (1f - (o.y - padT) / gh) * yMax)
                }
                detectDragGestures(
                    onDragStart = { start ->
                        val c = curveState.value
                        val handles = listOf(Pair(c.p1x, c.p1y), Pair(c.p2x, c.p2y), Pair(c.p3x, c.p3y))
                        var best = 0; var bestD = Float.MAX_VALUE
                        handles.forEachIndexed { i, p ->
                            val px = toPx(p)
                            val d = (px - start).getDistanceSquared()
                            if (d < bestD) { bestD = d; best = i + 1 }
                        }
                        activeHandle = if (bestD < (32.dp.toPx() * 32.dp.toPx())) best else 0
                    },
                    onDrag = { change, _ ->
                        if (activeHandle == 0) return@detectDragGestures
                        val p = toNorm(change.position)
                        val c = curveState.value.copyDeep()
                        val x = p.first.coerceIn(if (activeHandle == 3) 1f else 0.001f, if (activeHandle == 3) 1f else 0.999f)
                        val y = p.second.coerceIn(0f, yMax)
                        when (activeHandle) {
                            1 -> { c.p1x = x; c.p1y = y }
                            2 -> { c.p2x = x; c.p2y = y }
                            3 -> { c.p3y = y; c.p3x = 1f }
                        }
                        c.mode = "bezier"
                        onChangeState.value(c)
                    }
                )
            }
    ) {
        val padL = 26.dp.toPx(); val padR = 10.dp.toPx(); val padT = 10.dp.toPx(); val padB = 18.dp.toPx()
        val gw = size.width - padL - padR
        val gh = size.height - padT - padB
        // grid
        for (i in 0..4) {
            val y = padT + gh * (1f - i / 4f)
            drawLine(Color(0xFF1C1F33), Offset(padL, y), Offset(padL + gw, y), strokeWidth = 1f)
            val x = padL + gw * i / 4f
            drawLine(Color(0xFF1C1F33), Offset(x, padT), Offset(x, padT + gh), strokeWidth = 1f)
        }
        // curve
        val path = Path()
        val steps = 100
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val yv = evalCurve(curve, t)
            val x = padL + t * gw
            val y = padT + (1f - yv / yMax) * gh
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path,
            brush = Brush.horizontalGradient(listOf(Color(0xFF2DE5D1), Color(0xFF1FA4E9)), startX = padL, endX = padL + gw),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        // handles
        val pts = listOf(Pair(curve.p1x, curve.p1y), Pair(curve.p2x, curve.p2y), Pair(curve.p3x, curve.p3y))
        pts.forEachIndexed { i, p ->
            val px = padL + p.first * gw
            val py = padT + (1f - p.second / yMax) * gh
            drawCircle(Color(0xFF1CBFFF).copy(alpha = if (i == 2) 0.8f else 0.2f), if (i == 2) 7.dp.toPx() else 6.dp.toPx(), Offset(px, py))
            drawCircle(if (i == 2) PurpleAccent else Color(0xFF1CBFFF), if (i == 2) 7.dp.toPx() else 6.dp.toPx(), Offset(px, py), style = Stroke(1.8.dp.toPx()))
            drawCircle(Color.White, 2.dp.toPx(), Offset(px, py))
        }
    }
}
