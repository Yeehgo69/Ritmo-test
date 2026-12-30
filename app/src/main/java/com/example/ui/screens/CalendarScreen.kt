package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.ui.RitmoUiState

@Composable
fun CalendarScreen(
    state: RitmoUiState,
    onAddForDate: (String) -> Unit,
    onDeleteEntry: (Long) -> Unit
) {
    val (curY, curM) = remember { DateUtils.currentYearMonth() }
    var year by remember { mutableIntStateOf(curY) }
    var month by remember { mutableIntStateOf(curM) }
    var selectedDate by remember { mutableStateOf(DateUtils.todayIso()) }

    val monthDays = remember(year, month) { DateUtils.daysInMonth(year, month) }
    val firstOffset = remember(year, month) {
        if (monthDays.isNotEmpty()) DateUtils.getDayOfWeekMonFirst(monthDays.first()) else 0
    }
    val byDate = remember(state.entries) { state.entries.groupBy { it.dateIso } }
    val selectedEntries = byDate[selectedDate].orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Calendario", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Explora tu constancia día a día o añade registros pasados",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (month == 0) {
                                month = 11; year--
                            } else month--
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Mes anterior")
                        }
                        Text(
                            text = DateUtils.formatMonthYear(year, month),
                            style = MaterialTheme.typography.titleLarge
                        )
                        IconButton(onClick = {
                            if (month == 11) {
                                month = 0; year++
                            } else month++
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Mes siguiente")
                        }
                    }

                    // Weekday headers
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("L", "M", "X", "J", "V", "S", "D").forEach { d ->
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                Text(
                                    d,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Calendar cells grid
                    val totalCells = firstOffset + monthDays.size
                    val rows = (totalCells + 6) / 7
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (c in 0 until 7) {
                                    val idx = r * 7 + c - firstOffset
                                    if (idx < 0 || idx >= monthDays.size) {
                                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                    } else {
                                        val iso = monthDays[idx]
                                        val dayNum = idx + 1
                                        val dayEntries = byDate[iso].orEmpty()
                                        val sessions = dayEntries.count { !it.isRestDay }
                                        val hasRest = dayEntries.any { it.isRestDay }
                                        val isSelected = iso == selectedDate
                                        val isToday = iso == DateUtils.todayIso()

                                        val bgColor = when {
                                            sessions >= 3 -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)
                                            sessions == 2 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                                            sessions == 1 -> MaterialTheme.colorScheme.primaryContainer
                                            hasRest -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                        }
                                        val textColor = when {
                                            sessions >= 2 -> MaterialTheme.colorScheme.onPrimary
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(bgColor)
                                                .then(
                                                    if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                                                    else if (isToday) Modifier.border(1.5.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(14.dp))
                                                    else Modifier
                                                )
                                                .clickable { selectedDate = iso },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = "$dayNum",
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = if (isSelected || isToday) FontWeight.ExtraBold else FontWeight.Medium,
                                                        color = textColor
                                                    )
                                                )
                                                if (sessions > 0 || hasRest) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (sessions > 0) textColor
                                                                else MaterialTheme.colorScheme.tertiary
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Legend
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendChip(MaterialTheme.colorScheme.primaryContainer, "1")
                        LegendChip(MaterialTheme.colorScheme.primary.copy(alpha = 0.72f), "2")
                        LegendChip(MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f), "3+")
                        LegendChip(MaterialTheme.colorScheme.tertiaryContainer, "Día 0")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(DateUtils.formatReadableDate(selectedDate), style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${selectedEntries.size} registro(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = { onAddForDate(selectedDate) },
                    shape = CircleShape,
                    modifier = Modifier.testTag("calendar_add_date_btn")
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Text(" Añadir")
                }
            }
        }

        if (selectedEntries.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Sin registros en esta fecha. Usa «Añadir» si quieres registrar una sesión o un Día 0.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(selectedEntries, key = { it.id }) { entry ->
                EntryItemCard(entry = entry, onDelete = { onDeleteEntry(entry.id) })
            }
        }
    }
}

@Composable
private fun LegendChip(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(4.dp)).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
