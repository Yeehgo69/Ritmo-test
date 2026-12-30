package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DateUtils
import com.example.data.GamificationCatalog
import com.example.ui.RitmoUiState

private data class WrappedSlide(
    val eyebrow: String,
    val bigValue: String,
    val title: String,
    val subtitle: String,
    val gradTop: Color,
    val gradBottom: Color
)

@Composable
fun WrappedStoryScreen(
    state: RitmoUiState,
    onClose: () -> Unit
) {
    val s = state.stats
    val slides = remember(state) {
        listOf(
            WrappedSlide(
                eyebrow = "TU RESUMEN WRAPPED",
                bigValue = "${s.totalEntries}",
                title = "registros acumulados",
                subtitle = "${s.totalSessions} sesiones · ${s.totalRestDays} días de descanso consciente.",
                gradTop = Color(0xFF144839),
                gradBottom = Color(0xFF0E1118)
            ),
            WrappedSlide(
                eyebrow = "TIEMPO Y CALIDAD",
                bigValue = if (s.avgPleasure > 0f) "${String.format("%.1f", s.avgPleasure)}/10" else "—",
                title = "tu placer promedio",
                subtitle = if (s.totalDurationSec > 0) "Tiempo total registrado: ${DateUtils.formatDurationSeconds(s.totalDurationSec)} (promedio ${DateUtils.formatDurationSeconds(s.avgDurationSec)})."
                else "Registra sesiones para desbloquear tu promedio.",
                gradTop = Color(0xFF5A2516),
                gradBottom = Color(0xFF130E1A)
            ),
            WrappedSlide(
                eyebrow = "TU HORARIO ESTRELLA",
                bigValue = s.peakHour?.let { String.format("%02d:00", it) } ?: "—",
                title = s.peakDayLabel?.let { "el día más activo es $it" } ?: "descubriendo tu ritmo",
                subtitle = s.contentBreakdown.firstOrNull()?.let { "Tu categoría con mayor placer es «${it.first}»." }
                    ?: "Añade tipo de contenido para ver correlaciones.",
                gradTop = Color(0xFF362E75),
                gradBottom = Color(0xFF0E1118)
            ),
            WrappedSlide(
                eyebrow = "TU TÍTULO DEL PERIODO",
                bigValue = "★",
                title = s.wrappedTitle,
                subtitle = "Racha máxima: ${state.profile.longestStreak} días · Pueblo Nv.${state.profile.townLevel} (${GamificationCatalog.townTitle(state.profile.townLevel)}).",
                gradTop = Color(0xFF1F4E5F),
                gradBottom = Color(0xFF0D141F)
            )
        )
    }

    var idx by remember { mutableIntStateOf(0) }
    val cur = slides[idx]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(cur.gradTop, cur.gradBottom)))
            .clickable {
                if (idx < slides.lastIndex) idx++ else onClose()
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        // Progress segments
        Column(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                slides.indices.forEach { i ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (i <= idx) Color.White else Color.White.copy(alpha = 0.25f))
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                }
            }
        }

        AnimatedContent(
            targetState = cur,
            modifier = Modifier.align(Alignment.Center),
            label = "wrappedAnim"
        ) { slide ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                Surface(color = Color.White.copy(alpha = 0.14f), shape = CircleShape) {
                    Text(
                        slide.eyebrow,
                        style = MaterialTheme.typography.labelMedium.copy(color = Color.White),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Text(
                    slide.bigValue,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 64.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    ),
                    textAlign = TextAlign.Center
                )
                Text(
                    slide.title,
                    style = MaterialTheme.typography.headlineMedium.copy(color = Color.White),
                    textAlign = TextAlign.Center
                )
                Text(
                    slide.subtitle,
                    style = MaterialTheme.typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.82f)),
                    textAlign = TextAlign.Center
                )
            }
        }

        Button(
            onClick = { if (idx < slides.lastIndex) idx++ else onClose() },
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(54.dp)
        ) {
            Text(if (idx < slides.lastIndex) "Siguiente historia" else "Volver a Ritmo")
        }
    }
}
