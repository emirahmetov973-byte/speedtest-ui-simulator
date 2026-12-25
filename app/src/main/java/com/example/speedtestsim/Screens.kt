package com.example.speedtestsim

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun TopBar(onClose: (() -> Unit)?, onLogo: () -> Unit, onMenu: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onClose != null) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).clickable { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_close), null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        } else {
            Spacer(Modifier.width(44.dp))
        }
        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.Center) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onLogo() }
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painterResource(R.drawable.ic_gauge_tiny), null, tint = Color(0xFF6C7689), modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text("SPEEDTEST", color = Color(0xFF8B95A8), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
            }
        }
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape).clickable { onMenu() },
            contentAlignment = Alignment.Center
        ) {
            Icon(painterResource(R.drawable.ic_menu), null, tint = Color.White, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun BottomNav(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().background(Color(0xFF070A13)).padding(top = 12.dp, bottom = 10.dp, start = 8.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val items = listOf(
            Triple(R.drawable.ic_gauge_tiny, "Скорость", true),
            Triple(R.drawable.ic_video, "Видео", false),
            Triple(R.drawable.ic_nav_dd, "Downdetector", false),
            Triple(R.drawable.ic_nav_map, "Карта", false)
        )
        items.forEach { (icon, label, active) ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painterResource(icon), null,
                    tint = if (active) Color.White else Color(0xFF8A92A6),
                    modifier = Modifier.size(23.dp)
                )
                Spacer(Modifier.height(3.dp))
                Text(label, color = if (active) Color.White else Color(0xFF8A92A6), fontSize = 8.5.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun AppScreenContainer(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(BgColor), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.widthIn(max = 412.dp).fillMaxHeight().fillMaxWidth().systemBarsPadding()
        ) { content() }
    }
}

@Composable
fun StartScreen(cfg: AppConfig, onStart: () -> Unit, onLogo: () -> Unit, onMenu: () -> Unit) {
    AppScreenContainer {
        TopBar(null, onLogo, onMenu)
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                startButtonWithWaves(onStart)
                Spacer(Modifier.height(22.dp))
                Text("Вы подключены к Интернету", color = GreenAccent, fontSize = 14.sp, fontWeight = FontWeight.Normal)
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().background(CardColor, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .padding(top = 8.dp, start = 14.dp, end = 14.dp, bottom = 12.dp)
        ) {
            Box(Modifier.size(34.dp, 3.dp).background(Color(0xFF3A4260), RoundedCornerShape(2.dp)).align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(38.dp).border(1.5.dp, Color(0xFF5A6472), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(painterResource(R.drawable.ic_wifi_inner), null, tint = Color(0xFFA7B1C7), modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(11.dp))
                Column {
                    Text(cfg.meta.provider, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                    Text(cfg.meta.device, color = TextDim, fontSize = 9.5.sp)
                }
            }
        }
        BottomNav()
    }
}

@Composable
private fun startButtonWithWaves(onStart: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "waves")
    val wave by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Restart),
        label = "wave"
    )
    Box(modifier = Modifier.size(280.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val baseR = 92.5.dp.toPx()
            // static outer ring
            drawCircle(
                color = GreenAccent.copy(alpha = 0.20f),
                radius = baseR + 22.5.dp.toPx(),
                center = c,
                style = Stroke(width = 1.5.dp.toPx())
            )
            // two staggered expanding waves
            for (offset in listOf(0f, 0.5f)) {
                val w = (wave + offset) % 1f
                drawCircle(
                    color = GreenAccent.copy(alpha = (1f - w) * 0.30f),
                    radius = baseR + 22.5.dp.toPx() + w * 38.dp.toPx(),
                    center = c,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }
        Box(
            modifier = Modifier
                .size(185.dp)
                .clip(CircleShape)
                .background(Color.Transparent)
                .border(2.dp, GreenAccent, CircleShape)
                .clickable { onStart() },
            contentAlignment = Alignment.Center
        ) {
            Text("Начать", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun TestScreen(
    controller: SimController,
    onClose: () -> Unit,
    onLogo: () -> Unit,
    onMenu: () -> Unit
) {
    AppScreenContainer {
        TopBar(onClose, onLogo, onMenu)
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f)
                .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 6.dp)
                .background(Color(0xFF191C2E), RoundedCornerShape(20.dp))
                .border(1.dp, Color(0xFF232741), RoundedCornerShape(20.dp))
                .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val downDone = controller.phase == Phase.UPLOAD || controller.phase == Phase.RESULT
                val upDone = controller.phase == Phase.RESULT
                val downValue: Float? = when {
                    downDone -> controller.resultDownload ?: 0f
                    controller.phase == Phase.DOWNLOAD -> controller.needleValue
                    else -> null
                }
                val upValue: Float? = when {
                    upDone -> controller.resultUpload ?: 0f
                    controller.phase == Phase.UPLOAD -> controller.needleValue
                    else -> null
                }
                TransferCard(
                    modifier = Modifier.weight(1f),
                    label = "Скачать",
                    isUpload = false,
                    done = downDone,
                    value = downValue
                )
                TransferCard(
                    modifier = Modifier.weight(1f),
                    label = "Загрузить",
                    isUpload = true,
                    done = upDone,
                    value = upValue
                )
            }
            MetricsRow(
                idle = controller.idlePing,
                down = controller.pingDown,
                up = controller.pingUp,
                jitter = controller.jitter,
                active = controller.phase != Phase.CONNECTING,
                fractional = controller.config.fractionalPing
            )
            QoeRow(controller)
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (controller.phase == Phase.CONNECTING) {
                        ConnectingIndicator(Modifier.size(230.dp))
                    } else {
                        val scaleTarget = if (controller.phase == Phase.UPLOAD || controller.phase == Phase.RESULT)
                            controller.config.upload.target else controller.config.download.target
                        GaugeView(
                            value = if (controller.phase == Phase.RESULT) (controller.resultUpload ?: 0f) else controller.needleValue,
                            isUpload = controller.phase == Phase.UPLOAD,
                            scale = gaugeScaleFor(scaleTarget),
                            modifier = Modifier.fillMaxWidth(0.85f)
                        )
                    }
                }
            }
            ServerBlock(controller.config.meta, Modifier.fillMaxWidth())
            TestProgressBar(controller)
        }
        FeedbackCard(controller.config.meta.provider)
        BottomNav()
    }
}

@Composable
private fun TestProgressBar(controller: SimController) {
    val frac = when (controller.phase) {
        Phase.CONNECTING -> (controller.phaseElapsed / controller.config.connectDuration.coerceAtLeast(0.01f) * 0.04f).coerceIn(0f, 0.04f)
        Phase.PING -> 0.04f + (controller.phaseElapsed / 1.6f * 0.04f).coerceIn(0f, 0.04f)
        Phase.DOWNLOAD -> 0.08f + (controller.phaseElapsed / controller.config.download.duration.coerceAtLeast(0.01f) * 0.45f).coerceIn(0f, 0.45f)
        Phase.UPLOAD -> 0.53f + (controller.phaseElapsed / controller.config.upload.duration.coerceAtLeast(0.01f) * 0.45f).coerceIn(0f, 0.45f)
        Phase.RESULT -> 1f
        Phase.IDLE -> 0f
    }
    Box(
        modifier = Modifier.fillMaxWidth().height(2.dp)
            .background(Color(0xFF223055), RoundedCornerShape(2.dp))
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(frac.coerceIn(0f, 1f)).height(2.dp)
                .background(Brush.horizontalGradient(listOf(Color(0xFF00E5A0), Color(0xFF00B4FF))), RoundedCornerShape(2.dp))
        )
    }
}

@Composable
private fun TransferCard(
    modifier: Modifier,
    label: String,
    isUpload: Boolean,
    done: Boolean,
    value: Float?,
    compact: Boolean = false
) {
    val accent = if (isUpload) PurpleAccent else TealAccent
    Column(
        modifier = modifier
            .height(if (compact) 68.dp else 82.dp)
            .background(CardDark, RoundedCornerShape(8.dp))
            .border(if (done) 1.6.dp else 1.dp, if (done) accent else Color(0xFF3A4358), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Icon(
                painterResource(if (done) R.drawable.ic_trophy else if (isUpload) R.drawable.ic_upload else R.drawable.ic_download),
                null, tint = accent, modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.weight(1f))
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
            Text(
                if (value == null) "—" else fmtSpeed(value),
                color = Color.White, style = ValueStyle,
                fontSize = if (value != null && value >= 1_000_000f) 14.sp else 24.sp,
                lineHeight = 24.sp, maxLines = 1
            )
            Text("Mbps", color = TextDim, fontSize = 8.5.sp, lineHeight = 10.sp)
        }
    }
}

@Composable
private fun MetricsRow(idle: Float, down: Float, up: Float, jitter: Float, active: Boolean, fractional: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Ping", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(2.dp))
        Text("мс", color = TextDim, fontSize = 9.sp)
        Spacer(Modifier.width(6.dp))
        MetricItem(R.drawable.ic_ping_gauge, AmberAccent, idle, active, fractional)
        Spacer(Modifier.width(6.dp))
        MetricItem(R.drawable.ic_ping_gauge, TealAccent, down, active, fractional)
        Spacer(Modifier.width(6.dp))
        MetricItem(R.drawable.ic_ping_gauge, PurpleAccent, up, active, fractional)
        Spacer(Modifier.weight(1f))
        Icon(painterResource(R.drawable.ic_wave), null, tint = TextDim, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(3.dp))
        Text("Jitter", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(2.dp))
        Text("мс", color = TextDim, fontSize = 9.sp)
        Spacer(Modifier.width(4.dp))
        Text(if (active) fmtPingValue(jitter, fractional) else "—", color = Color.White, style = ValueStyle, fontSize = 13.5.sp)
    }
}

@Composable
private fun fmtPingValue(v: Float, fractional: Boolean): String =
    if (fractional) fmtComma(v, 1) else kotlin.math.round(v).toInt().toString()

@Composable
private fun MetricItem(icon: Int, tint: Color, value: Float, active: Boolean, fractional: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(icon), null, tint = tint, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(2.dp))
        Text(if (active) fmtPingValue(value, fractional) else "—", color = Color.White, style = ValueStyle, fontSize = 13.5.sp)
    }
}

@Composable
private fun QoeRow(controller: SimController) {
    val cfg = controller.config
    val down = controller.resultDownload ?: when {
        controller.phase == Phase.DOWNLOAD && controller.needleValue > 0f -> controller.needleValue
        else -> cfg.download.target
    }
    val up = controller.resultUpload ?: cfg.upload.target
    val ping = controller.idlePing
    val jit = controller.jitter
    val autoScores = intArrayOf(
        when {
            down < 1f -> 1
            down >= 15f && ping < 80f -> 5
            down >= 5f -> 4
            down >= 2f -> 3
            else -> 2
        },
        when {
            down < 1f -> 1
            ping <= 35f && jit <= 10f -> 5
            ping <= 60f -> 4
            ping <= 100f -> 3
            down < 2f -> 2
            else -> 2
        },
        when {
            down < 1f -> 1
            down >= 35f -> 5
            down >= 15f -> 4
            down >= 5f -> 3
            else -> 2
        },
        when {
            down < 1f -> 1
            down >= 10f && up >= 5f && ping <= 50f -> 5
            up >= 5f -> 4
            down >= 10f -> 3
            else -> 2
        }
    )
    val manual = intArrayOf(cfg.qoeBrowser, cfg.qoeGames, cfg.qoeVideo, cfg.qoeCalls)
    val scores = if (cfg.qoeAuto) autoScores else manual
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val icons = listOf(R.drawable.ic_browser, R.drawable.ic_gaming, R.drawable.ic_video, R.drawable.ic_videochat)
        icons.forEachIndexed { idx, icon ->
            val dotsOn = scores[idx].coerceIn(0, 5)
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(painterResource(icon), null, tint = QoeColor, modifier = Modifier.size(width = 30.dp, height = 24.dp))
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(5) { index ->
                        Box(
                            Modifier.size(4.dp).background(
                                if (index < dotsOn) TealAccent else Color(0xFF2B3350), CircleShape
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServerBlock(meta: MetaConfig, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // left block: provider + device, phone/wifi icon immediately to its right
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    meta.provider, color = Color(0xFFE0E6F4), fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    meta.device, color = Color(0xFF8C96AE), fontSize = 12.5.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            Icon(
                painterResource(R.drawable.ic_device_wifi), null,
                tint = Color(0xFF5A647A),
                modifier = Modifier.size(width = 24.dp, height = 42.dp)
            )
        }
        // right block: server icon immediately before server + city
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(R.drawable.ic_server), null,
                tint = Color(0xFF5A647A),
                modifier = Modifier.size(width = 24.dp, height = 42.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    meta.server, color = Color(0xFFE0E6F4), fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    meta.city, color = Color(0xFF8C96AE), fontSize = 12.5.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FeedbackCard(provider: String) {
    var selected by remember { mutableStateOf(0) }
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .background(Color(0xFF191C2E), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF232741), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(24.dp).border(1.4.dp, Color(0xFF5A6472), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_chat), null, tint = Color(0xFF8A92A6), modifier = Modifier.size(13.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text("Отзыв", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(7.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF2B2E4A)))
        Spacer(Modifier.height(8.dp))
        Text(
            "Как бы вы оценили $provider?",
            color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(5) { i ->
                Text(
                    "★",
                    fontSize = 25.sp,
                    color = if (i < selected) Color(0xFFFFB834) else Color(0xFF6E7691),
                    modifier = Modifier.clickable { selected = i + 1 }
                )
            }
        }
    }
}

@Composable
fun ResultScreen(
    controller: SimController,
    onContinue: () -> Unit,
    onLogo: () -> Unit,
    onMenu: () -> Unit
) {
    AppScreenContainer {
        TopBar(null, onLogo, onMenu)
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).padding(start = 14.dp, end = 14.dp, top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier.size(56.dp).border(2.dp, TealAccent.copy(alpha = 0.75f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_wifi_inner), null, tint = TealAccent, modifier = Modifier.size(30.dp))
            }
            Text(
                controller.config.meta.finishTitle,
                color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TransferCard(
                    modifier = Modifier.weight(1f), label = "Скачать", isUpload = false, done = true,
                    value = controller.resultDownload ?: 0f, compact = true
                )
                TransferCard(
                    modifier = Modifier.weight(1f), label = "Загрузить", isUpload = true, done = true,
                    value = controller.resultUpload ?: 0f, compact = true
                )
            }
            MetricsRow(
                idle = controller.idlePing, down = controller.pingDown, up = controller.pingUp,
                jitter = controller.jitter, active = true,
                fractional = controller.config.fractionalPing
            )
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BlueAccent)
                    .clickable { onContinue() },
                contentAlignment = Alignment.Center
            ) {
                Text("Продолжить", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(10.dp))
        }
        BottomNav()
    }
}
