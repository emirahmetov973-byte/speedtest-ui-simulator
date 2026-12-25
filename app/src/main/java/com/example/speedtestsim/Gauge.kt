package com.example.speedtestsim

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DownloadStart = Color(0xFF00A8FF)
private val DownloadEnd = Color(0xFF00E5FF)
private val UploadStart = Color(0xFFC77DFF)
private val UploadEnd = Color(0xFF7B2CBF)
private val TrackColor = Color(0xFF243562)

@Composable
fun GaugeView(
    value: Float,
    isUpload: Boolean,
    scale: IntArray = GAUGE_SCALE,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(820f / 700f)
        ) {
            val w = size.width
            val h = size.height
            val s = minOf(w, h) - 14f
            val cx = w / 2f
            val cy = h / 2f + s * 0.05f
            val r = s * 0.48f
            val stroke = s / 11.5f
            val startDeg = 135f
            val sweepDeg = 270f
            val startCol = if (isUpload) UploadStart else DownloadStart
            val endCol = if (isUpload) UploadEnd else DownloadEnd
            val glowCol = if (isUpload) Color(0xFFC77DFF) else Color(0xFF00E5FF)

            val frac = valueToFraction(value, scale)
            // inner radial glow only inside the circle and only in the swept sector
            if (frac > 0.001f) {
                val sector = Path().apply {
                    moveTo(cx, cy)
                    arcTo(Rect(cx - r, cy - r, cx + r, cy + r), startDeg, sweepDeg * frac, false)
                    close()
                }
                clipPath(sector) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.78f to Color.Transparent,
                                1.0f to glowCol.copy(alpha = 0.18f)
                            ),
                            center = Offset(cx, cy),
                            radius = r
                        ),
                        radius = r,
                        center = Offset(cx, cy)
                    )
                }
            }

            // track arc
            drawArc(
                color = TrackColor,
                startAngle = startDeg,
                sweepAngle = sweepDeg,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2, r * 2),
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )

            // filled arc with a sweep gradient, rotated to the 135deg start
            if (frac > 0.001f) {
                withTransform({ rotate(startDeg, Offset(cx, cy)) }) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colorStops = arrayOf(
                                0.0f to startCol,
                                0.75f to endCol,
                                1.0f to endCol
                            ),
                            center = Offset(cx, cy)
                        ),
                        startAngle = 0f,
                        sweepAngle = sweepDeg * frac,
                        useCenter = false,
                        topLeft = Offset(cx - r, cy - r),
                        size = Size(r * 2, r * 2),
                        style = Stroke(width = stroke, cap = StrokeCap.Butt)
                    )
                }
            }
            // wide tapered needle, stopped inside the number ring
            val headDeg = startDeg + sweepDeg * frac
            val tailR = 3.dp.toPx()
            val labelR = r - stroke * 1.18f - 5.dp.toPx()
            val tipR = labelR - 12.dp.toPx()
            val wTail = 8.05.dp.toPx()
            val wTip = 2.3.dp.toPx()
            val path = Path().apply {
                moveTo(cx + tailR, cy - wTail)
                lineTo(cx + tipR, cy - wTip)
                lineTo(cx + tipR, cy + wTip)
                lineTo(cx + tailR, cy + wTail)
                close()
            }
            withTransform({ rotate(headDeg, Offset(cx, cy)) }) {
                drawPath(
                    path = path,
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to Color.White.copy(alpha = 0.22f),
                            0.45f to Color.White.copy(alpha = 0.55f),
                            0.80f to Color.White.copy(alpha = 0.88f),
                            1.0f to Color.White.copy(alpha = 1f)
                        ),
                        start = Offset(cx + tailR, cy),
                        end = Offset(cx + tipR, cy)
                    )
                )
            }

            // scale labels: wide bold sans; passed labels glow white, remaining stay muted
            for (i in scale.indices) {
                val t = i.toFloat() / (scale.size - 1)
                val passed = t <= frac + 0.0005f
                val style = TextStyle(
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    fontSize = (s * 0.043f).toSp(),
                    color = if (passed) Color.White else Color(0xFF8A93B2),
                    shadow = if (passed) Shadow(glowCol.copy(alpha = 0.9f), Offset.Zero, blurRadius = 14f) else null
                )
                val ang = Math.toRadians((startDeg + sweepDeg * t).toDouble())
                val lx = cx + kotlin.math.cos(ang).toFloat() * labelR
                val ly = cy + kotlin.math.sin(ang).toFloat() * labelR
                val text = scaleLabel(scale[i])
                val layout = textMeasurer.measure(text, style)
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(lx - layout.size.width / 2f, ly - layout.size.height / 2f)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(y = 96.dp)
        ) {
            val valueStr = fmtSpeed(value)
            val speedFont = when {
                valueStr.length >= 10 -> 22.sp
                valueStr.length >= 8 -> 28.sp
                valueStr.length >= 6 -> 34.sp
                valueStr.length >= 4 -> 42.sp
                else -> 48.sp
            }
            Text(
                text = valueStr,
                style = ValueStyle,
                fontSize = speedFont,
                color = Color.White,
                maxLines = 1
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(if (isUpload) R.drawable.ic_upload else R.drawable.ic_download),
                    contentDescription = null,
                    tint = if (isUpload) PurpleAccent else TealAccent,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(text = "Mbps", color = TextMuted, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

fun lerpColor(a: Color, b: Color, t: Float): Color {
    val tt = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * tt,
        green = a.green + (b.green - a.green) * tt,
        blue = a.blue + (b.blue - a.blue) * tt,
        alpha = 1f
    )
}

@Composable
fun ConnectingIndicator(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "connect")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(770, easing = LinearEasing), RepeatMode.Restart),
        label = "angle"
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension * 0.40f
            val stroke = 3.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)
            rotate(angle, center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(Color.Transparent, CyanAccent.copy(alpha = 0.15f), CyanAccent.copy(alpha = 0.9f), Color.Transparent),
                        center = center
                    ),
                    startAngle = 0f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Text(
            text = "Подключение...",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun Sparkline(
    samples: List<Float>,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (samples.size < 2) {
            drawLine(color.copy(alpha = 0.22f), Offset(0f, size.height - 2f), Offset(size.width, size.height - 2f), strokeWidth = 1.dp.toPx())
            return@Canvas
        }
        val maxV = (samples.maxOrNull() ?: 1f).coerceAtLeast(1f) * 1.1f
        val w = size.width
        val h = size.height
        val path = Path()
        samples.forEachIndexed { i, v ->
            val x = i.toFloat() / (samples.size - 1) * w
            val y = 2f + (1f - v / maxV) * (h - 4f)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color = color, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        val fill = Path().apply {
            addPath(path)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(
            fill,
            brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.26f), Color.Transparent), startY = 0f, endY = h)
        )
    }
}
