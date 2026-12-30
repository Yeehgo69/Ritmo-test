package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomTag
import com.example.data.DateUtils
import com.example.data.RitmoDatabase
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class LogMode(val label: String) {
    EXPRESS("Express"),
    DETAIL("Detallado"),
    TIMER("En vivo"),
    REST("Día 0")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogEntrySheet(
    initialDateIso: String = DateUtils.todayIso(),
    contentTags: List<CustomTag>,
    locationTags: List<CustomTag>,
    extraTags: List<CustomTag>,
    initialMode: Int = 0, // 0=Express, 1=Detail, 2=Timer, 3=Rest
    onDismiss: () -> Unit,
    onSave: (
        dateIso: String,
        isRestDay: Boolean,
        durationSeconds: Int,
        pleasureRating: Int,
        contentType: String,
        location: String,
        moodBefore: String,
        moodAfter: String,
        tagsCsv: String,
        notes: String,
        pickedPhotoUri: Uri?,
        usedLiveTimer: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current

    var mode by remember {
        mutableStateOf(
            when (initialMode) {
                1 -> LogMode.DETAIL
                2 -> LogMode.TIMER
                3 -> LogMode.REST
                else -> LogMode.EXPRESS
            }
        )
    }
    var durationMinutes by remember { mutableIntStateOf(10) }
    var exactTimerSeconds by remember { mutableIntStateOf(0) }
    var usedTimer by remember { mutableStateOf(false) }
    var timerRunning by remember { mutableStateOf(false) }

    var pleasure by remember { mutableIntStateOf(7) }
    var selectedContent by remember { mutableStateOf(contentTags.firstOrNull()?.label ?: "") }
    var selectedLocation by remember { mutableStateOf(locationTags.firstOrNull()?.label ?: "") }
    var moodBefore by remember { mutableStateOf("") }
    var moodAfter by remember { mutableStateOf("") }
    var selectedExtras by remember { mutableStateOf(setOf<String>()) }
    var notes by remember { mutableStateOf("") }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedPhotoUri = uri
    }

    LaunchedEffect(timerRunning) {
        while (timerRunning) {
            delay(1000L)
            exactTimerSeconds++
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (mode == LogMode.REST) "Día de descanso" else "Nuevo registro",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = DateUtils.formatReadableDate(initialDateIso),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Mode selector pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LogMode.entries.forEach { m ->
                    val icon = when (m) {
                        LogMode.EXPRESS -> Icons.Rounded.Bolt
                        LogMode.DETAIL -> Icons.Rounded.Tune
                        LogMode.TIMER -> Icons.Rounded.Timer
                        LogMode.REST -> Icons.Rounded.SelfImprovement
                    }
                    FilterChip(
                        selected = mode == m,
                        onClick = { mode = m },
                        leadingIcon = { Icon(icon, null, modifier = Modifier.size(16.dp)) },
                        label = { Text(m.label) },
                        modifier = Modifier.testTag("log_mode_${m.name.lowercase()}")
                    )
                }
            }

            AnimatedContent(targetState = mode, label = "logModeAnim") { curMode ->
                when (curMode) {
                    LogMode.TIMER -> {
                        LiveStopwatchSection(
                            elapsedSeconds = exactTimerSeconds,
                            isRunning = timerRunning,
                            onToggle = {
                                timerRunning = !timerRunning
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onReset = {
                                timerRunning = false
                                exactTimerSeconds = 0
                            },
                            onFinishToDetail = {
                                timerRunning = false
                                usedTimer = true
                                durationMinutes = maxOf(1, exactTimerSeconds / 60)
                                mode = LogMode.DETAIL
                            }
                        )
                    }

                    LogMode.REST -> {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.SelfImprovement,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Column {
                                        Text(
                                            "Tu racha sigue intacta",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            "Marcar un Día 0 también suma constancia, XP y te acerca a medallas de equilibrio.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Text("¿Cómo te sientes hoy?", style = MaterialTheme.typography.titleSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                RitmoDatabase.defaultMoods.forEach { mood ->
                                    FilterChip(
                                        selected = moodAfter == mood,
                                        onClick = { moodAfter = if (moodAfter == mood) "" else mood },
                                        label = { Text(mood) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Reflexión opcional") },
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 3
                            )
                            Button(
                                onClick = {
                                    onSave(
                                        initialDateIso, true, 0, 0, "", "", moodBefore, moodAfter,
                                        "", notes, null, false
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("save_rest_day_button"),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Icon(Icons.Rounded.Check, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Guardar Día 0 (+18 XP)")
                            }
                        }
                    }

                    LogMode.EXPRESS, LogMode.DETAIL -> {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            // Duration card
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Duración", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = if (usedTimer && exactTimerSeconds > 0)
                                                DateUtils.formatDurationSeconds(exactTimerSeconds)
                                            else "$durationMinutes min",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Slider(
                                        value = durationMinutes.toFloat(),
                                        onValueChange = {
                                            durationMinutes = it.roundToInt()
                                            usedTimer = false
                                        },
                                        valueRange = 1f..60f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            // Pleasure rating 1..10 expressive selector
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Nivel de placer", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "$pleasure / 10",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    (1..10).forEach { rating ->
                                        val selected = pleasure == rating
                                        Surface(
                                            color = if (selected) MaterialTheme.colorScheme.secondary
                                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    pleasure = rating
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                .testTag("pleasure_rating_$rating")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "$rating",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (selected) MaterialTheme.colorScheme.onSecondary
                                                        else MaterialTheme.colorScheme.onSurface
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (curMode == LogMode.DETAIL) {
                                // Content type
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Tipo de contenido", style = MaterialTheme.typography.titleSmall)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        contentTags.forEach { tag ->
                                            FilterChip(
                                                selected = selectedContent == tag.label,
                                                onClick = { selectedContent = tag.label },
                                                label = { Text(tag.label) }
                                            )
                                        }
                                    }
                                }
                                // Location
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Lugar", style = MaterialTheme.typography.titleSmall)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        locationTags.forEach { tag ->
                                            FilterChip(
                                                selected = selectedLocation == tag.label,
                                                onClick = { selectedLocation = tag.label },
                                                label = { Text(tag.label) }
                                            )
                                        }
                                    }
                                }
                                // Mood before & after
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Ánimo antes", style = MaterialTheme.typography.titleSmall)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        RitmoDatabase.defaultMoods.forEach { m ->
                                            FilterChip(
                                                selected = moodBefore == m,
                                                onClick = { moodBefore = if (moodBefore == m) "" else m },
                                                label = { Text(m) }
                                            )
                                        }
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Ánimo después", style = MaterialTheme.typography.titleSmall)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        RitmoDatabase.defaultMoods.forEach { m ->
                                            FilterChip(
                                                selected = moodAfter == m,
                                                onClick = { moodAfter = if (moodAfter == m) "" else m },
                                                label = { Text(m) }
                                            )
                                        }
                                    }
                                }
                                if (extraTags.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Tus etiquetas", style = MaterialTheme.typography.titleSmall)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            extraTags.forEach { tag ->
                                                val sel = tag.label in selectedExtras
                                                FilterChip(
                                                    selected = sel,
                                                    onClick = {
                                                        selectedExtras = if (sel) selectedExtras - tag.label else selectedExtras + tag.label
                                                    },
                                                    label = { Text(tag.label) }
                                                )
                                            }
                                        }
                                    }
                                }
                                // Private photo proof via zero-permission Android Photo Picker
                                FilledTonalButton(
                                    onClick = {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pick_photo_button")
                                ) {
                                    Icon(Icons.Rounded.AddPhotoAlternate, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        if (pickedPhotoUri != null) "Foto privada adjunta ✓ (cambiar)"
                                        else "Adjuntar foto a tu bóveda privada"
                                    )
                                }
                                OutlinedTextField(
                                    value = notes,
                                    onValueChange = { notes = it },
                                    label = { Text("Notas breves (opcional)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    maxLines = 3
                                )
                            }

                            val finalDurationSec = if (usedTimer && exactTimerSeconds > 0) exactTimerSeconds else durationMinutes * 60
                            Button(
                                onClick = {
                                    onSave(
                                        initialDateIso,
                                        false,
                                        finalDurationSec,
                                        pleasure,
                                        if (curMode == LogMode.DETAIL) selectedContent else "",
                                        if (curMode == LogMode.DETAIL) selectedLocation else "",
                                        if (curMode == LogMode.DETAIL) moodBefore else "",
                                        if (curMode == LogMode.DETAIL) moodAfter else "",
                                        selectedExtras.joinToString(","),
                                        notes,
                                        pickedPhotoUri,
                                        usedTimer
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("save_entry_button"),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Icon(Icons.Rounded.Check, null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (curMode == LogMode.EXPRESS) "Guardar rápido" else "Guardar registro completo")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveStopwatchSection(
    elapsedSeconds: Int,
    isRunning: Boolean,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    onFinishToDetail: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val pulse by rememberInfiniteTransition(label = "timerWave").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse"
    )
    val mins = elapsedSeconds / 60
    val secs = elapsedSeconds % 60

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(modifier = Modifier.size(196.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(196.dp)) {
                val r = size.minDimension * 0.42f
                val c = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    color = primary.copy(alpha = 0.14f),
                    radius = r,
                    center = c,
                    style = Stroke(width = 14f)
                )
                val sweep = ((elapsedSeconds % 60) / 60f) * 360f
                drawArc(
                    brush = Brush.sweepGradient(listOf(primary, secondary, primary)),
                    startAngle = -90f,
                    sweepAngle = sweep.coerceAtLeast(if (isRunning) 8f else 0f),
                    useCenter = false,
                    style = Stroke(width = 16f, cap = StrokeCap.Round)
                )
                if (isRunning) {
                    val rippleR = r + pulse * 18f
                    drawCircle(
                        color = primary.copy(alpha = (1f - pulse) * 0.35f),
                        radius = rippleR,
                        center = c,
                        style = Stroke(width = 3f)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("%02d:%02d", mins, secs),
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 40.sp)
                )
                Text(
                    text = if (isRunning) "En curso" else if (elapsedSeconds > 0) "En pausa" else "Listo",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            FilledTonalButton(
                onClick = onReset,
                shape = CircleShape,
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reiniciar")
            }
            Button(
                onClick = onToggle,
                shape = CircleShape,
                modifier = Modifier.height(58.dp).width(140.dp).testTag("stopwatch_toggle_button")
            ) {
                Icon(if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null)
                Spacer(Modifier.width(6.dp))
                Text(if (isRunning) "Pausar" else "Iniciar")
            }
        }

        if (elapsedSeconds > 0) {
            FilledTonalButton(
                onClick = onFinishToDetail,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("stopwatch_finish_button")
            ) {
                Icon(Icons.Rounded.Check, null)
                Spacer(Modifier.width(8.dp))
                Text("Finalizar y registrar detalles")
            }
        }
    }
}
