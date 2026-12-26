package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameIQScoreGauge(
    score: Int,
    label: String = "GAMEIQ SCORE",
    accentColor: Color = CyberCyan,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (score.coerceIn(0, 100) / 100f),
        animationSpec = tween(durationMillis = 800),
        label = "scoreGauge"
    )
    Box(
        modifier = modifier.size(136.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 12.dp.toPx()
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

            drawArc(
                color = Color.White.copy(alpha = 0.08f),
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(NeonPurple, ElectricBlue, accentColor, CyberCyan)
                ),
                startAngle = 140f,
                sweepAngle = 260f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (score > 0) "$score" else "--",
                style = MaterialTheme.typography.displayLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor
            )
        }
    }
}

@Composable
fun PerformanceLineChart(
    points: List<Pair<String, Float>>,
    accentColor: Color = CyberCyan,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(150.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Log matches to render trend telemetry",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }
        return
    }

    val safePoints = if (points.size == 1) listOf(points.first(), points.first()) else points
    val minVal = (safePoints.minOf { it.second } - 10f).coerceAtLeast(0f)
    val maxVal = (safePoints.maxOf { it.second } + 10f).coerceAtLeast(minVal + 20f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .padding(horizontal = 6.dp, vertical = 8.dp)
        ) {
            val w = size.width
            val h = size.height
            val stepX = if (safePoints.size > 1) w / (safePoints.size - 1) else w

            // Horizontal subtle grid lines
            for (i in 0..3) {
                val y = h * (i / 3f)
                drawLine(
                    color = Color.White.copy(alpha = 0.06f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = safePoints.mapIndexed { index, pair ->
                val x = index * stepX
                val normalized = (pair.second - minVal) / (maxVal - minVal)
                val y = h - (normalized * h)
                Offset(x, y)
            }

            val linePath = Path().apply {
                coords.forEachIndexed { index, pt ->
                    if (index == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, h)
                lineTo(coords.first().x, h)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(accentColor.copy(alpha = 0.34f), Color.Transparent)
                )
            )
            drawPath(
                path = linePath,
                brush = Brush.horizontalGradient(listOf(NeonPurple, ElectricBlue, accentColor)),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            coords.forEach { pt ->
                drawCircle(color = accentColor, radius = 4.5.dp.toPx(), center = pt)
                drawCircle(color = Color(0xFF070910), radius = 2.dp.toPx(), center = pt)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val labels = if (points.size <= 5) points else listOf(points.first(), points[points.size / 2], points.last())
            labels.forEach { (lbl, _) ->
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
fun ComparisonBarChart(
    bars: List<Pair<String, Float>>,
    maxReference: Float = 100f,
    modifier: Modifier = Modifier
) {
    if (bars.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .padding(vertical = 8.dp)
        ) {
            val count = bars.size
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.45f).coerceAtMost(28.dp.toPx())
            val maxH = size.height

            bars.forEachIndexed { index, (_, value) ->
                val ratio = (value / maxReference.coerceAtLeast(1f)).coerceIn(0.04f, 1f)
                val barH = maxH * ratio
                val x = index * slotWidth + (slotWidth - barWidth) / 2f
                val y = maxH - barH
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.05f),
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, maxH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(CyberCyan, NeonPurple)),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            bars.forEach { (label, valFloat) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${valFloat.toInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun SkillRadarChart(
    axes: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    if (axes.size < 3) return
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .size(190.dp)
                .padding(8.dp)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = size.minDimension / 2f * 0.85f
            val n = axes.size

            // Web rings
            for (ring in 1..4) {
                val r = radius * (ring / 4f)
                val ringPath = Path()
                for (i in 0 until n) {
                    val angle = (-PI / 2.0) + (2.0 * PI * i / n)
                    val px = cx + (r * cos(angle)).toFloat()
                    val py = cy + (r * sin(angle)).toFloat()
                    if (i == 0) ringPath.moveTo(px, py) else ringPath.lineTo(px, py)
                }
                ringPath.close()
                drawPath(ringPath, color = Color.White.copy(alpha = 0.08f), style = Stroke(1.dp.toPx()))
            }

            // Spokes
            for (i in 0 until n) {
                val angle = (-PI / 2.0) + (2.0 * PI * i / n)
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(cx, cy),
                    end = Offset(cx + (radius * cos(angle)).toFloat(), cy + (radius * sin(angle)).toFloat()),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Value polygon
            val dataPath = Path()
            axes.forEachIndexed { i, (_, score) ->
                val ratio = (score.coerceIn(10, 100) / 100f)
                val angle = (-PI / 2.0) + (2.0 * PI * i / n)
                val px = cx + (radius * ratio * cos(angle)).toFloat()
                val py = cy + (radius * ratio * sin(angle)).toFloat()
                if (i == 0) dataPath.moveTo(px, py) else dataPath.lineTo(px, py)
            }
            dataPath.close()

            drawPath(
                path = dataPath,
                brush = Brush.radialGradient(
                    colors = listOf(CyberCyan.copy(alpha = 0.42f), NeonPurple.copy(alpha = 0.28f))
                )
            )
            drawPath(
                path = dataPath,
                color = CyberCyan,
                style = Stroke(width = 2.dp.toPx())
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            axes.forEach { (label, score) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text("$score", style = MaterialTheme.typography.labelMedium, color = CyberCyan)
                }
            }
        }
    }
}
