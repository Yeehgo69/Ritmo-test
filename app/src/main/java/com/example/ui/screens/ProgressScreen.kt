package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AchievementCategory
import com.example.data.DateUtils
import com.example.data.GamificationCatalog
import com.example.data.MissionDef
import com.example.ui.RitmoUiState
import com.example.ui.components.RitmoCompanion
import com.example.ui.theme.AvailableThemes

@Composable
fun ProgressScreen(
    state: RitmoUiState,
    onClaimMission: (missionId: String, periodKey: String, rewardXp: Int, rewardCoins: Int) -> Unit,
    onBuyFreeze: () -> Unit,
    onSelectOrUnlockTheme: (themeId: String, cost: Int) -> Unit
) {
    val (xpCur, xpNeed) = state.levelProgress
    val today = DateUtils.todayIso()
    val week = DateUtils.currentWeekKey()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Progreso", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Logros, misiones, escudos de racha y temas desbloqueables",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Level & Companion Card
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                    MaterialTheme.colorScheme.surfaceContainer
                                )
                            )
                        )
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    RitmoCompanion(streak = state.profile.currentStreak, level = state.level, size = 76.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Nivel ${state.level}", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold))
                        Text(
                            "${state.profile.totalXp} XP total · ${state.profile.weatherCoins} monedas",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LinearProgressIndicator(
                            progress = { (xpCur.toFloat() / xpNeed).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                        Text(
                            "$xpCur / $xpNeed XP para el nivel ${state.level + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Daily & Weekly Missions
        item {
            Text("Misiones activas", style = MaterialTheme.typography.titleLarge)
        }
        items(GamificationCatalog.dailyMissions + GamificationCatalog.weeklyMissions, key = { it.id }) { m ->
            val pKey = if (m.isWeekly) week else today
            val rec = state.missions.firstOrNull { it.key == "${m.id}_$pKey" }
            MissionCard(
                mission = m,
                progress = rec?.progress ?: 0,
                claimed = rec?.claimed ?: false,
                onClaim = { onClaimMission(m.id, pKey, m.rewardXp, m.rewardCoins) }
            )
        }

        // Shop: Streak Freezes & Expressive Themes
        item {
            Text("Tienda de progreso (solo monedas)", style = MaterialTheme.typography.titleLarge)
        }
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Shield, null, tint = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Escudo de racha", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Tienes ${state.profile.streakFreezes}. Salva tu racha si olvidas 1 día.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = onBuyFreeze,
                        shape = CircleShape,
                        modifier = Modifier.testTag("buy_streak_freeze_btn")
                    ) {
                        Text("45 mon.")
                    }
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AvailableThemes.forEach { t ->
                    val unlocked = t.id in state.unlockedThemes || t.costCoins == 0
                    val active = state.profile.themeId == t.id
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .width(146.dp)
                            .then(
                                if (active) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(22.dp))
                                else Modifier
                            )
                            .clickable { onSelectOrUnlockTheme(t.id, t.costCoins) }
                            .testTag("theme_card_${t.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(Modifier.size(22.dp).clip(CircleShape).background(t.previewBg).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape))
                                Box(Modifier.size(22.dp).clip(CircleShape).background(t.previewPrimary))
                                Box(Modifier.size(22.dp).clip(CircleShape).background(t.previewSecondary))
                            }
                            Text(t.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                when {
                                    active -> "Activo ✓"
                                    unlocked -> "Desbloqueado"
                                    else -> "${t.costCoins} monedas"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Achievements Gallery
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Logros", style = MaterialTheme.typography.titleLarge)
                Text(
                    "${state.unlockedAchievements.size} / ${GamificationCatalog.achievements.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        AchievementCategory.entries.forEach { cat ->
            val list = GamificationCatalog.achievements.filter { it.category == cat }
            item {
                Text(
                    cat.title.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(list, key = { it.id }) { ach ->
                val unlocked = ach.id in state.unlockedAchievements
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (unlocked) MaterialTheme.colorScheme.surfaceContainerHigh
                    else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = if (unlocked) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (unlocked) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (ach.isSecret && !unlocked) "Logro secreto" else ach.title,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (ach.isSecret && !unlocked) "Sigue explorando Ritmo para descubrirlo" else ach.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(color = MaterialTheme.colorScheme.surfaceContainerHighest, shape = CircleShape) {
                            Text(
                                "+${ach.rewardXp}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MissionCard(
    mission: MissionDef,
    progress: Int,
    claimed: Boolean,
    onClaim: () -> Unit
) {
    val complete = progress >= mission.target
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (mission.isWeekly) "SEMANAL" else "DIARIA",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (mission.isWeekly) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    )
                    Text(mission.title, style = MaterialTheme.typography.titleSmall)
                    Text(mission.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (claimed) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Reclamada", tint = MaterialTheme.colorScheme.primary)
                } else if (complete) {
                    Button(onClick = onClaim, shape = CircleShape) {
                        Text("+${mission.rewardXp} XP")
                    }
                } else {
                    Text(
                        "${progress.coerceAtMost(mission.target)}/${mission.target}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            LinearProgressIndicator(
                progress = { (progress.toFloat() / mission.target.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = if (mission.isWeekly) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        }
    }
}
