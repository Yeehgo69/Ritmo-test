package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateUtils
import com.example.ui.RitmoUiState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StatsScreen(
    state: RitmoUiState,
    onSelectDaysFilter: (Int?) -> Unit,
    onOpenWrapped: () -> Unit,
    onStatsVisited: () -> Unit
) {
    LaunchedEffect(Unit) { onStatsVisited() }
    val stats = state.stats
    val filterOptions = listOf(
        7 to "7 días",
        30 to "30 días",
        120 to "4 meses",
        365 to "1 año",
        null to "Todo"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Estadísticas", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "Análisis real 100% local",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape,
                    modifier = Modifier.clickable(onClick = onOpenWrapped).testTag("stats_wrapped_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.PlayCircleOutline, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                        Text("Wrapped", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }

        // Filter chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filterOptions.forEach { (days, label) ->
                    FilterChip(
                        selected = state.selectedStatsDays == days,
                        onClick = { onSelectDaysFilter(days) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("stats_filter_${days ?: "all"}")
                    )
                }
            }
        }

        // Insights carousel / stack
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text("Insights automáticos", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    stats.insights.forEach { line ->
                        Text("• $line", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Key Metrics 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMiniCard("Sesiones", "${stats.totalSessions}", "${stats.totalRestDays} Días 0", Modifier.weight(1f))
                    StatMiniCard(
                        "Placer medio",
                        if (stats.avgPleasure > 0f) String.format("%.1f", stats.avgPleasure) else "—",
                        "de 10 puntos",
                        Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMiniCard(
                        "Duración media",
                        if (stats.avgDurationSec > 0) DateUtils.formatDurationSeconds(stats.avgDurationSec) else "—",
                        "Máx ${if (stats.longestSessionSec > 0) DateUtils.formatDurationSeconds(stats.longestSessionSec) else "—"}",
                        Modifier.weight(1f)
                    )
                    StatMiniCard(
                        "Tiempo total",
                        if (stats.totalDurationSec > 0) DateUtils.formatDurationSeconds(stats.totalDurationSec) else "—",
                        stats.peakHour?.let { String.format("Hora pico %02d:00", it) } ?: "Sin pico aún",
                        Modifier.weight(1f)
                    )
                }
            }
        }

        // 84-day GitHub-style Contribution Heatmap
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Mapa de calor (últimos 84 días)", style = MaterialTheme.typography.titleMedium)
                    val last84 = remember { DateUtils.lastNDates(84) }
                    val primary = MaterialTheme.colorScheme.primary
                    val secondary = MaterialTheme.colorScheme.secondary
                    val tertiary = MaterialTheme.colorScheme.tertiary
                    val emptyCol = MaterialTheme.colorScheme.surfaceContainerHigh
                    Canvas(modifier = Modifier.fillMaxWidth().height(98.dp)) {
                        val cols = 12
                        val rows = 7
                        val gap = 6f
                        val cellW = (size.width - gap * (cols - 1)) / cols
                        val cellH = (size.height - gap * (rows - 1)) / rows
                        last84.forEachIndexed { idx, iso ->
                            val c = idx / rows
                            val r = idx % rows
                            val count = stats.heatmapMap[iso]
                            val col = when {
                                count == null -> emptyCol
                                count == 0 -> tertiary.copy(alpha = 0.55f)
                                count == 1 -> primary.copy(alpha = 0.45f)
                                count == 2 -> primary
                                else -> secondary
                            }
                            drawRoundRect(
                                color = col,
                                topLeft = Offset(c * (cellW + gap), r * (cellH + gap)),
                                size = Size(cellW, cellH),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                    }
                    Text(
                        "Morado = Día 0 · Menta = 1-2 · Coral = 3+",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Daily Trend Bar Chart
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tendencia diaria", style = MaterialTheme.typography.titleMedium)
                    val points = stats.dailyTrendPoints
                    val maxVal = (points.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                    val barColor = MaterialTheme.colorScheme.primary
                    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                        val count = points.size.coerceAtLeast(1)
                        val gap = 4f
                        val bw = (size.width - gap * (count - 1)) / count
                        points.forEachIndexed { idx, (_, v) ->
                            val x = idx * (bw + gap)
                            drawRoundRect(
                                color = trackColor,
                                topLeft = Offset(x, 0f),
                                size = Size(bw, size.height),
                                cornerRadius = CornerRadius(bw / 2f, bw / 2f)
                            )
                            if (v > 0) {
                                val bh = (v.toFloat() / maxVal.toFloat()) * size.height
                                drawRoundRect(
                                    brush = Brush.verticalGradient(listOf(barColor, barColor.copy(alpha = 0.55f))),
                                    topLeft = Offset(x, size.height - bh),
                                    size = Size(bw, bh),
                                    cornerRadius = CornerRadius(bw / 2f, bw / 2f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 24-Hour Radial Activity Clock
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Reloj de actividad (24 h)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            stats.peakHour?.let { String.format("Pico: %02dh", it) } ?: "—",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    val counts = stats.hourlyCounts
                    val maxH = (counts.maxOrNull() ?: 1).coerceAtLeast(1)
                    val primary = MaterialTheme.colorScheme.primary
                    val secondary = MaterialTheme.colorScheme.secondary
                    val track = MaterialTheme.colorScheme.surfaceContainerHigh
                    Box(modifier = Modifier.size(190.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val innerR = size.minDimension * 0.22f
                            val maxOut = size.minDimension * 0.24f
                            drawCircle(track, radius = innerR, center = center, style = Stroke(2f))
                            drawCircle(track, radius = innerR + maxOut, center = center, style = Stroke(2f))
                            for (h in 0 until 24) {
                                val angle = ((h / 24f) * 2f * PI - PI / 2f).toFloat()
                                val frac = counts[h].toFloat() / maxH.toFloat()
                                val outerR = innerR + 6f + frac * maxOut
                                drawLine(
                                    color = if (counts[h] == maxH && counts[h] > 0) secondary
                                    else if (counts[h] > 0) primary
                                    else track,
                                    start = Offset(center.x + cos(angle) * innerR, center.y + sin(angle) * innerR),
                                    end = Offset(center.x + cos(angle) * outerR, center.y + sin(angle) * outerR),
                                    strokeWidth = if (counts[h] > 0) 9f else 5f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("00h ↑", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("12h ↓", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Weekday Distribution
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Actividad por día de la semana", style = MaterialTheme.typography.titleMedium)
                    val maxW = (stats.weekdayCounts.maxOrNull() ?: 1).coerceAtLeast(1)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(92.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        stats.weekdayCounts.forEachIndexed { idx, c ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                                Text("$c", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(((c.toFloat() / maxW) * 52f).coerceAtLeast(6f).dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (c == maxW && c > 0) MaterialTheme.colorScheme.secondary
                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                                        )
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(DateUtils.getDayOfWeekLabel(idx), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Correlations: Duration vs Pleasure
        if (stats.durationBucketsPleasure.isNotEmpty()) {
            item {
                BreakdownBarCard(
                    title = "Correlación: Duración vs. Placer",
                    items = stats.durationBucketsPleasure.map { (k, v) -> k to "${String.format("%.1f", v)}/10" to (v / 10f) },
                    barColor = MaterialTheme.colorScheme.secondary
                )
            }
        }

        // Content Type vs Avg Pleasure
        if (stats.contentBreakdown.isNotEmpty()) {
            item {
                BreakdownBarCard(
                    title = "Contenido vs. Placer promedio",
                    items = stats.contentBreakdown.take(6).map { (k, v) -> k to "${String.format("%.1f", v)}/10" to (v / 10f) },
                    barColor = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Location Breakdown
        if (stats.locationCounts.isNotEmpty()) {
            item {
                val maxL = stats.locationCounts.maxOf { it.second }.coerceAtLeast(1)
                BreakdownBarCard(
                    title = "Lugares más frecuentes",
                    items = stats.locationCounts.take(6).map { (k, v) -> k to "$v" to (v.toFloat() / maxL) },
                    barColor = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@Composable
private fun StatMiniCard(title: String, value: String, subtitle: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BreakdownBarCard(
    title: String,
    items: List<Pair<Pair<String, String>, Float>>,
    barColor: Color
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            items.forEach { (labels, frac) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(labels.first, style = MaterialTheme.typography.bodyMedium)
                        Text(labels.second, style = MaterialTheme.typography.labelMedium, color = barColor)
                    }
                    LinearProgressIndicator(
                        progress = { frac.coerceIn(0.04f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = barColor,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                }
            }
        }
    }
}
