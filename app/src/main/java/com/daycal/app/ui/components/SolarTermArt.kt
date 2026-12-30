package com.daycal.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daycal.app.data.SolarTerm
import com.daycal.app.data.TermArt
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 每个节气一张专属「图片」：季节渐变底色 + 该节气专属矢量图案 + 代表符号。
 * 全部由代码绘制，离线可用、无需下载资源，24 张各不相同。
 */
@Composable
fun TermIllustration(
    term: SolarTerm,
    modifier: Modifier = Modifier,
    emojiSize: Dp = 44.dp,
    showName: Boolean = false
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(term.colorA), Color(term.colorB))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawTermPattern(term.art, size.width, size.height)
        }
        Text(
            text = term.emoji,
            fontSize = (emojiSize.value * 0.72f).sp,
            modifier = Modifier.align(Alignment.Center)
        )
        if (showName) {
            Text(
                text = term.name,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.92f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.18f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

private fun DrawScope.drawTermPattern(art: TermArt, w: Float, h: Float) {
    val ink = Color.White.copy(alpha = 0.46f)
    val soft = Color.White.copy(alpha = 0.20f)
    val cx = w / 2f
    val cy = h / 2f
    val s = min(w, h)
    val line = s * 0.016f + 2f
    val stroke = Stroke(width = line)

    when (art) {
        TermArt.SUN, TermArt.HEAT -> {
            drawCircle(soft, radius = s * 0.36f, center = Offset(cx, cy))
            drawCircle(ink, radius = s * 0.18f, center = Offset(cx, cy), style = stroke)
            for (i in 0 until 12) {
                val a = (Math.PI * 2.0 * i / 12.0)
                val c = cos(a).toFloat()
                val sn = sin(a).toFloat()
                drawLine(
                    ink,
                    Offset(cx + c * s * 0.23f, cy + sn * s * 0.23f),
                    Offset(cx + c * s * 0.33f, cy + sn * s * 0.33f),
                    line
                )
            }
            if (art == TermArt.HEAT) {
                for (i in 0 until 3) {
                    val y = h * 0.76f + i * s * 0.07f
                    val path = Path().apply {
                        moveTo(w * 0.12f, y)
                        quadraticBezierTo(w * 0.3f, y - s * 0.05f, w * 0.5f, y)
                        quadraticBezierTo(w * 0.7f, y + s * 0.05f, w * 0.88f, y)
                    }
                    drawPath(path, ink, style = stroke)
                }
            }
        }
        TermArt.RAIN -> {
            drawCloud(ink, soft, cx, cy - s * 0.14f, s)
            for (i in 0 until 5) {
                val x = w * 0.2f + i * w * 0.15f
                drawLine(
                    ink,
                    Offset(x, h * 0.6f),
                    Offset(x - s * 0.06f, h * 0.82f),
                    line
                )
            }
        }
        TermArt.THUNDER -> {
            drawCloud(ink, soft, cx, cy - s * 0.18f, s)
            val bolt = Path().apply {
                moveTo(cx + s * 0.02f, cy + s * 0.02f)
                lineTo(cx - s * 0.1f, cy + s * 0.22f)
                lineTo(cx + s * 0.01f, cy + s * 0.22f)
                lineTo(cx - s * 0.08f, cy + s * 0.44f)
                lineTo(cx + s * 0.16f, cy + s * 0.16f)
                lineTo(cx + s * 0.03f, cy + s * 0.16f)
                close()
            }
            drawPath(bolt, ink)
        }
        TermArt.SPROUT -> {
            drawLine(ink, Offset(w * 0.12f, h * 0.78f), Offset(w * 0.88f, h * 0.78f), line)
            drawLine(ink, Offset(cx, h * 0.78f), Offset(cx, cy + s * 0.06f), line)
            drawLeaf(ink, stroke, cx, cy + s * 0.12f, s * 0.20f, true)
            drawLeaf(ink, stroke, cx, cy + s * 0.12f, s * 0.20f, false)
        }
        TermArt.FLOWER -> {
            for (i in 0 until 6) {
                val a = (Math.PI * 2.0 * i / 6.0)
                val px = cx + cos(a).toFloat() * s * 0.17f
                val py = cy + sin(a).toFloat() * s * 0.17f
                drawOval(
                    ink,
                    topLeft = Offset(px - s * 0.09f, py - s * 0.05f),
                    size = Size(s * 0.18f, s * 0.10f),
                    style = stroke
                )
            }
            drawCircle(soft, radius = s * 0.08f, center = Offset(cx, cy))
            drawCircle(ink, radius = s * 0.08f, center = Offset(cx, cy), style = stroke)
        }
        TermArt.WHEAT -> {
            drawLine(ink, Offset(cx, h * 0.84f), Offset(cx, h * 0.18f), line)
            for (i in 0 until 6) {
                val y = h * 0.26f + i * h * 0.09f
                drawLine(ink, Offset(cx, y), Offset(cx - s * 0.13f, y - s * 0.06f), line)
                drawLine(ink, Offset(cx, y), Offset(cx + s * 0.13f, y - s * 0.06f), line)
            }
        }
        TermArt.LEAF -> {
            val leaf = Path().apply {
                moveTo(w * 0.22f, h * 0.76f)
                quadraticBezierTo(w * 0.26f, h * 0.2f, w * 0.8f, h * 0.22f)
                quadraticBezierTo(w * 0.76f, h * 0.78f, w * 0.22f, h * 0.76f)
                close()
            }
            drawPath(leaf, ink, style = stroke)
            drawLine(ink, Offset(w * 0.24f, h * 0.74f), Offset(w * 0.76f, h * 0.26f), line)
            for (i in 1..3) {
                val t = i / 4f
                val x = w * 0.24f + t * w * 0.52f
                val y = h * 0.74f - t * h * 0.48f
                drawLine(ink, Offset(x, y), Offset(x + s * 0.02f, y - s * 0.12f), line)
            }
        }
        TermArt.WIND -> {
            for (i in 0 until 3) {
                val y = h * 0.32f + i * h * 0.18f
                drawArc(
                    color = ink,
                    startAngle = 200f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f, y - s * 0.18f),
                    size = Size(w * 0.7f, s * 0.36f),
                    style = stroke
                )
                drawLine(
                    ink,
                    Offset(w * 0.12f + w * 0.7f * 0.06f, y + s * 0.01f),
                    Offset(w * 0.12f + w * 0.7f * 0.36f, y + s * 0.06f),
                    line
                )
            }
        }
        TermArt.DEW -> {
            val leaf = Path().apply {
                moveTo(w * 0.18f, h * 0.72f)
                quadraticBezierTo(w * 0.45f, h * 0.34f, w * 0.84f, h * 0.38f)
                quadraticBezierTo(w * 0.72f, h * 0.8f, w * 0.18f, h * 0.72f)
                close()
            }
            drawPath(leaf, ink, style = stroke)
            drawCircle(soft, radius = s * 0.13f, center = Offset(w * 0.64f, h * 0.3f))
            drawCircle(ink, radius = s * 0.13f, center = Offset(w * 0.64f, h * 0.3f), style = stroke)
            drawCircle(soft, radius = s * 0.06f, center = Offset(w * 0.36f, h * 0.26f))
        }
        TermArt.MOON -> {
            drawArc(
                color = ink,
                startAngle = 60f,
                sweepAngle = 300f,
                useCenter = false,
                topLeft = Offset(cx - s * 0.26f, cy - s * 0.26f),
                size = Size(s * 0.52f, s * 0.52f),
                style = Stroke(width = line * 2.4f)
            )
            drawCircle(soft, radius = s * 0.3f, center = Offset(cx, cy))
            for (i in 0 until 5) {
                val a = (Math.PI * 2.0 * i / 5.0 + 0.4)
                val px = cx + cos(a).toFloat() * s * 0.38f
                val py = cy + sin(a).toFloat() * s * 0.38f
                drawLine(ink, Offset(px - s * 0.025f, py), Offset(px + s * 0.025f, py), line)
                drawLine(ink, Offset(px, py - s * 0.025f), Offset(px, py + s * 0.025f), line)
            }
        }
        TermArt.FROST, TermArt.SNOW -> {
            for (i in 0 until 6) {
                val a = (Math.PI * 2.0 * i / 6.0)
                val c = cos(a).toFloat()
                val sn = sin(a).toFloat()
                val r = s * if (art == TermArt.SNOW) 0.34f else 0.28f
                drawLine(ink, Offset(cx, cy), Offset(cx + c * r, cy + sn * r), line)
                val bx = cx + c * r * 0.66f
                val by = cy + sn * r * 0.66f
                val branch = s * 0.07f
                drawLine(ink, Offset(bx, by), Offset(bx - c * branch - sn * branch * 0.6f, by - sn * branch + c * branch * 0.6f), line)
                drawLine(ink, Offset(bx, by), Offset(bx - c * branch + sn * branch * 0.6f, by - sn * branch - c * branch * 0.6f), line)
            }
            drawCircle(soft, radius = s * 0.09f, center = Offset(cx, cy))
        }
        TermArt.CLOUD -> {
            drawCloud(ink, soft, cx, cy, s * 1.25f)
            drawArc(
                color = ink,
                startAngle = 10f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(w * 0.1f, h * 0.16f),
                size = Size(w * 0.8f, s * 0.4f),
                style = stroke
            )
        }
    }
}

private fun DrawScope.drawCloud(ink: Color, soft: Color, cx: Float, cy: Float, s: Float) {
    val r = s * 0.14f
    drawCircle(soft, radius = r * 1.5f, center = Offset(cx - r * 1.1f, cy + r * 0.2f))
    drawCircle(soft, radius = r * 1.9f, center = Offset(cx, cy - r * 0.3f))
    drawCircle(soft, radius = r * 1.4f, center = Offset(cx + r * 1.3f, cy + r * 0.25f))
    drawCircle(ink, radius = r * 1.5f, center = Offset(cx - r * 1.1f, cy + r * 0.2f), style = Stroke(width = s * 0.018f + 2f))
    drawCircle(ink, radius = r * 1.9f, center = Offset(cx, cy - r * 0.3f), style = Stroke(width = s * 0.018f + 2f))
    drawCircle(ink, radius = r * 1.4f, center = Offset(cx + r * 1.3f, cy + r * 0.25f), style = Stroke(width = s * 0.018f + 2f))
}

private fun DrawScope.drawLeaf(ink: Color, stroke: Stroke, cx: Float, cy: Float, size: Float, left: Boolean) {
    val dir = if (left) -1f else 1f
    val path = Path().apply {
        moveTo(cx, cy)
        quadraticBezierTo(cx + dir * size, cy - size * 1.3f, cx + dir * size * 1.7f, cy - size * 0.4f)
        quadraticBezierTo(cx + dir * size, cy + size * 0.35f, cx, cy)
        close()
    }
    drawPath(path, ink, style = stroke)
}
