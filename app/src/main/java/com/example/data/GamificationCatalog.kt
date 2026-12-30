package com.example.data

import kotlin.math.max
import kotlin.math.roundToInt

enum class AchievementCategory(val title: String) {
    CONSTANCIA("Constancia"),
    ANALISTA("Analista"),
    EXPLORACION("Exploración"),
    SECRETO("Secretos")
}

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val category: AchievementCategory,
    val rewardXp: Int,
    val rewardCoins: Int,
    val isSecret: Boolean = false
)

data class MissionDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val isWeekly: Boolean,
    val target: Int,
    val rewardXp: Int,
    val rewardCoins: Int
)

object GamificationCatalog {
    val achievements = listOf(
        // Constancia
        AchievementDef("first_entry", "Primer paso", "Guarda tu primer registro en Ritmo", AchievementCategory.CONSTANCIA, 40, 15),
        AchievementDef("streak_3", "Agarrando ritmo", "Mantén una racha de 3 días seguidos", AchievementCategory.CONSTANCIA, 60, 20),
        AchievementDef("streak_7", "Primera semana", "7 días consecutivos registrando", AchievementCategory.CONSTANCIA, 100, 30),
        AchievementDef("streak_14", "Constancia real", "14 días sin perder tu racha", AchievementCategory.CONSTANCIA, 160, 45),
        AchievementDef("streak_30", "Mes completo", "30 días de constancia total", AchievementCategory.CONSTANCIA, 280, 75),
        AchievementDef("streak_60", "Hábito de acero", "60 días manteniendo tu diario", AchievementCategory.CONSTANCIA, 420, 100),
        AchievementDef("streak_121", "Más allá de 4 meses", "Supera la barrera de los 121 días", AchievementCategory.CONSTANCIA, 800, 200),
        AchievementDef("streak_365", "Leyenda anual", "365 días de constancia", AchievementCategory.CONSTANCIA, 1500, 500),
        AchievementDef("rest_5", "Equilibrio consciente", "Registra 5 días de descanso (Día 0)", AchievementCategory.CONSTANCIA, 90, 25),
        AchievementDef("rest_20", "Maestro de pausas", "Registra 20 días de descanso consciente", AchievementCategory.CONSTANCIA, 200, 60),
        AchievementDef("entries_10", "Coleccionista", "Alcanza 10 registros totales", AchievementCategory.CONSTANCIA, 80, 20),
        AchievementDef("entries_50", "Archivo vivo", "Alcanza 50 registros totales", AchievementCategory.CONSTANCIA, 220, 65),
        AchievementDef("entries_100", "Centenario", "Alcanza 100 registros totales", AchievementCategory.CONSTANCIA, 450, 120),

        // Analista
        AchievementDef("stats_3", "Curioso de datos", "Consulta Estadísticas en 3 días distintos", AchievementCategory.ANALISTA, 60, 20),
        AchievementDef("stats_10", "Analista nato", "Consulta Estadísticas en 10 días distintos", AchievementCategory.ANALISTA, 150, 45),
        AchievementDef("wrapped_1", "Primera historia", "Abre tu resumen Wrapped", AchievementCategory.ANALISTA, 75, 20),
        AchievementDef("mood_10", "Autoconocimiento", "Registra ánimo antes y después 10 veces", AchievementCategory.ANALISTA, 120, 35),
        AchievementDef("notes_5", "Diario reflexivo", "Añade notas en 5 registros distintos", AchievementCategory.ANALISTA, 90, 25),
        AchievementDef("backup_1", "Datos a salvo", "Crea tu primera copia de seguridad cifrada", AchievementCategory.ANALISTA, 120, 40),

        // Exploración
        AchievementDef("timer_1", "En tiempo real", "Usa el cronómetro en vivo por primera vez", AchievementCategory.EXPLORACION, 55, 15),
        AchievementDef("timer_10", "Precisión de reloj", "Completa 10 sesiones con cronómetro", AchievementCategory.EXPLORACION, 160, 45),
        AchievementDef("custom_tag", "A tu medida", "Crea al menos 2 etiquetas personalizadas", AchievementCategory.EXPLORACION, 65, 20),
        AchievementDef("vault_1", "Bóveda activa", "Guarda tu primera foto privada", AchievementCategory.EXPLORACION, 70, 20),
        AchievementDef("weather_orbs_10", "Cazador del clima", "Recolecta 10 orbes en tu pueblo 3D", AchievementCategory.EXPLORACION, 85, 30),
        AchievementDef("clouds_20", "Cielo despejado", "Dispersa 20 nubes en tu diorama interactivo", AchievementCategory.EXPLORACION, 110, 35),
        AchievementDef("town_lvl_3", "Villa iluminada", "Evoluciona tu localidad del clima al nivel 3", AchievementCategory.EXPLORACION, 180, 60),

        // Secretos
        AchievementDef("secret_night", "Búho nocturno", "Registra una sesión entre 1:00 y 5:00", AchievementCategory.SECRETO, 100, 30, isSecret = true),
        AchievementDef("secret_ten", "Cumbre perfecta", "Registra una sesión con placer 10/10", AchievementCategory.SECRETO, 120, 35, isSecret = true),
        AchievementDef("secret_marathon", "Sin prisas", "Registra una sesión de 30 minutos o más", AchievementCategory.SECRETO, 130, 40, isSecret = true)
    )

    val dailyMissions = listOf(
        MissionDef("d_log_today", "Mantén el ritmo hoy", "Registra una sesión o un Día 0", false, 1, 30, 10),
        MissionDef("d_mood_check", "Chequeo emocional", "Guarda ánimo antes y después en un registro", false, 1, 35, 12),
        MissionDef("d_orbs", "Brisa del refugio", "Recolecta 3 orbes en tu pueblo del clima", false, 3, 25, 15)
    )

    val weeklyMissions = listOf(
        MissionDef("w_five_days", "Semana constante", "Registra al menos 5 días esta semana", true, 5, 110, 35),
        MissionDef("w_details", "Nivel detalle", "Añade notas o etiquetas en 3 registros", true, 3, 95, 30),
        MissionDef("w_stats", "Mente curiosa", "Abre tu Wrapped o Estadísticas esta semana", true, 1, 60, 20)
    )

    fun levelFromXp(xp: Int): Int {
        var lvl = 1
        var threshold = 100
        var remaining = xp
        while (remaining >= threshold) {
            remaining -= threshold
            lvl++
            threshold = 100 + (lvl - 1) * 60
        }
        return lvl
    }

    fun xpProgressInLevel(xp: Int): Pair<Int, Int> {
        var lvl = 1
        var threshold = 100
        var remaining = xp
        while (remaining >= threshold) {
            remaining -= threshold
            lvl++
            threshold = 100 + (lvl - 1) * 60
        }
        return remaining to threshold
    }

    fun townLevelFromEnergy(energy: Int): Int = when {
        energy < 10 -> 1
        energy < 25 -> 2
        energy < 50 -> 3
        energy < 90 -> 4
        else -> 5
    }

    fun townTitle(level: Int): String = when (level) {
        1 -> "Aldea Tranquila"
        2 -> "Pueblo de Niebla"
        3 -> "Villa Iluminada"
        4 -> "Valle Sereno"
        else -> "Santuario Celeste"
    }

    fun calculateStreaks(entries: List<JournalEntry>, availableFreezes: Int): Triple<Int, Int, Int> {
        val dates = entries.map { it.dateIso }.toSet()
        if (dates.isEmpty()) return Triple(0, 0, availableFreezes)

        val sorted = dates.sorted()
        var longest = 1
        var run = 1
        for (i in 1 until sorted.size) {
            val diff = DateUtils.dayDiff(sorted[i - 1], sorted[i])
            if (diff == 1) {
                run++
                if (run > longest) longest = run
            } else if (diff > 1) {
                run = 1
            }
        }

        val today = DateUtils.todayIso()
        val yesterday = DateUtils.addDays(today, -1)
        var freezesLeft = availableFreezes
        var current = 0

        var cursor = when {
            dates.contains(today) -> today
            dates.contains(yesterday) -> yesterday
            dates.contains(DateUtils.addDays(today, -2)) && freezesLeft > 0 -> {
                freezesLeft -= 1
                DateUtils.addDays(today, -2)
            }
            else -> return Triple(0, longest, availableFreezes)
        }

        while (dates.contains(cursor)) {
            current++
            cursor = DateUtils.addDays(cursor, -1)
        }

        return Triple(current, max(longest, current), freezesLeft)
    }

    fun computeUnlockedAchievements(
        entries: List<JournalEntry>,
        profile: UserProfile,
        customTagsCount: Int,
        vaultCount: Int,
        alreadyUnlocked: Set<String>
    ): List<String> {
        val sessions = entries.filter { !it.isRestDay }
        val restDays = entries.count { it.isRestDay }
        val moodPairs = entries.count { it.moodBefore.isNotBlank() && it.moodAfter.isNotBlank() }
        val withNotes = entries.count { it.notes.isNotBlank() }
        val statsDays = profile.statsOpenDaysCsv.split(",").filter { it.isNotBlank() }.toSet().size
        val hasNight = sessions.any { DateUtils.getHourOfDay(it.timestampMillis) in 1..4 }
        val hasTen = sessions.any { it.pleasureRating >= 10 }
        val hasMarathon = sessions.any { it.durationSeconds >= 30 * 60 }

        val candidates = mutableListOf<String>()
        fun check(id: String, condition: Boolean) {
            if (condition && id !in alreadyUnlocked) candidates.add(id)
        }

        check("first_entry", entries.isNotEmpty())
        check("streak_3", profile.longestStreak >= 3)
        check("streak_7", profile.longestStreak >= 7)
        check("streak_14", profile.longestStreak >= 14)
        check("streak_30", profile.longestStreak >= 30)
        check("streak_60", profile.longestStreak >= 60)
        check("streak_121", profile.longestStreak >= 121)
        check("streak_365", profile.longestStreak >= 365)
        check("rest_5", restDays >= 5)
        check("rest_20", restDays >= 20)
        check("entries_10", entries.size >= 10)
        check("entries_50", entries.size >= 50)
        check("entries_100", entries.size >= 100)
        check("stats_3", statsDays >= 3)
        check("stats_10", statsDays >= 10)
        check("wrapped_1", profile.wrappedOpens >= 1)
        check("mood_10", moodPairs >= 10)
        check("notes_5", withNotes >= 5)
        check("backup_1", profile.lastBackupAtMillis > 0L)
        check("timer_1", profile.timerUsedCount >= 1)
        check("timer_10", profile.timerUsedCount >= 10)
        check("custom_tag", customTagsCount >= 2)
        check("vault_1", vaultCount >= 1)
        check("weather_orbs_10", profile.orbsCollected >= 10)
        check("clouds_20", profile.cloudsPopped >= 20)
        check("town_lvl_3", profile.townLevel >= 3)
        check("secret_night", hasNight)
        check("secret_ten", hasTen)
        check("secret_marathon", hasMarathon)
        return candidates
    }
}

data class StatsSnapshot(
    val totalEntries: Int = 0,
    val totalSessions: Int = 0,
    val totalRestDays: Int = 0,
    val totalDurationSec: Int = 0,
    val avgDurationSec: Int = 0,
    val longestSessionSec: Int = 0,
    val avgPleasure: Float = 0f,
    val peakHour: Int? = null,
    val peakDayLabel: String? = null,
    val hourlyCounts: List<Int> = List(24) { 0 },
    val weekdayCounts: List<Int> = List(7) { 0 },
    val contentBreakdown: List<Pair<String, Float>> = emptyList(), // label -> avg pleasure
    val contentCounts: List<Pair<String, Int>> = emptyList(),
    val locationCounts: List<Pair<String, Int>> = emptyList(),
    val moodBeforeCounts: List<Pair<String, Int>> = emptyList(),
    val moodAfterCounts: List<Pair<String, Int>> = emptyList(),
    val durationBucketsPleasure: List<Pair<String, Float>> = emptyList(),
    val dailyTrendPoints: List<Pair<String, Int>> = emptyList(), // dateIso -> session count
    val heatmapMap: Map<String, Int> = emptyMap(), // dateIso -> count (0 rest, >0 sessions)
    val insights: List<String> = emptyList(),
    val wrappedTitle: String = "En construcción"
)

object AnalyticsEngine {
    fun buildSnapshot(entries: List<JournalEntry>, daysFilter: Int?): StatsSnapshot {
        val filtered = if (daysFilter == null) entries else {
            val cutoff = DateUtils.addDays(DateUtils.todayIso(), -(daysFilter - 1))
            entries.filter { it.dateIso >= cutoff }
        }
        val sessions = filtered.filter { !it.isRestDay }
        val restDays = filtered.count { it.isRestDay }

        val totalDur = sessions.sumOf { it.durationSeconds }
        val avgDur = if (sessions.isNotEmpty()) totalDur / sessions.size else 0
        val longestDur = sessions.maxOfOrNull { it.durationSeconds } ?: 0
        val avgPleasure = if (sessions.isNotEmpty()) {
            sessions.filter { it.pleasureRating > 0 }.map { it.pleasureRating }.average().toFloat().let {
                if (it.isNaN()) 0f else it
            }
        } else 0f

        val hourly = IntArray(24)
        val weekday = IntArray(7)
        sessions.forEach {
            hourly[DateUtils.getHourOfDay(it.timestampMillis)]++
            weekday[DateUtils.getDayOfWeekMonFirst(it.dateIso)]++
        }
        val peakHour = if (sessions.isNotEmpty()) hourly.indices.maxByOrNull { hourly[it] } else null
        val peakWeekday = if (sessions.isNotEmpty()) weekday.indices.maxByOrNull { weekday[it] } else null

        val contentGroups = sessions.filter { it.contentType.isNotBlank() }.groupBy { it.contentType }
        val contentCounts = contentGroups.map { it.key to it.value.size }.sortedByDescending { it.second }
        val contentAvgPleasure = contentGroups.map { (k, list) ->
            val rated = list.filter { it.pleasureRating > 0 }
            k to (if (rated.isNotEmpty()) rated.map { it.pleasureRating }.average().toFloat() else 0f)
        }.sortedByDescending { it.second }

        val locationCounts = sessions.filter { it.location.isNotBlank() }
            .groupBy { it.location }
            .map { it.key to it.value.size }
            .sortedByDescending { it.second }

        val moodBefore = sessions.filter { it.moodBefore.isNotBlank() }
            .groupBy { it.moodBefore }.map { it.key to it.value.size }.sortedByDescending { it.second }
        val moodAfter = sessions.filter { it.moodAfter.isNotBlank() }
            .groupBy { it.moodAfter }.map { it.key to it.value.size }.sortedByDescending { it.second }

        val short = sessions.filter { it.durationSeconds in 1..299 && it.pleasureRating > 0 }
        val medium = sessions.filter { it.durationSeconds in 300..899 && it.pleasureRating > 0 }
        val long = sessions.filter { it.durationSeconds >= 900 && it.pleasureRating > 0 }
        val buckets = listOfNotNull(
            if (short.isNotEmpty()) "<5 min" to short.map { it.pleasureRating }.average().toFloat() else null,
            if (medium.isNotEmpty()) "5-15 min" to medium.map { it.pleasureRating }.average().toFloat() else null,
            if (long.isNotEmpty()) "15+ min" to long.map { it.pleasureRating }.average().toFloat() else null
        )

        val trendDates = DateUtils.lastNDates(daysFilter?.coerceAtMost(30) ?: 30)
        val trendPoints = trendDates.map { d -> d to sessions.count { it.dateIso == d } }

        val heatmap = mutableMapOf<String, Int>()
        entries.forEach { entry ->
            val prev = heatmap[entry.dateIso] ?: 0
            heatmap[entry.dateIso] = if (entry.isRestDay && prev == 0) 0 else prev + if (entry.isRestDay) 0 else 1
        }

        // Insights
        val insights = mutableListOf<String>()
        if (sessions.isEmpty() && restDays == 0) {
            insights.add("Empieza con tu primer registro o un Día 0 para desbloquear análisis y patrones reales.")
        } else {
            if (contentAvgPleasure.isNotEmpty() && contentAvgPleasure.first().second > 0f) {
                val top = contentAvgPleasure.first()
                insights.add("Tu mejor promedio de placer (${String.format("%.1f", top.second)}/10) se da con «${top.first}».")
            }
            if (peakHour != null) {
                insights.add(String.format("Tu franja más habitual ronda las %02d:00 h.", peakHour))
            }
            val weekend = sessions.filter { DateUtils.getDayOfWeekMonFirst(it.dateIso) >= 5 }
            val week = sessions.filter { DateUtils.getDayOfWeekMonFirst(it.dateIso) < 5 }
            if (weekend.isNotEmpty() && week.isNotEmpty()) {
                val weAvg = weekend.map { it.durationSeconds }.average()
                val wdAvg = week.map { it.durationSeconds }.average()
                if (wdAvg > 0) {
                    val pct = (((weAvg - wdAvg) / wdAvg) * 100).roundToInt()
                    if (pct >= 10) insights.add("En fin de semana promedias un ${pct}% más de duración.")
                    else if (pct <= -10) insights.add("Entre semana tus sesiones son un ${-pct}% más largas en promedio.")
                }
            }
            if (restDays > 0 && sessions.isNotEmpty()) {
                val ratio = ((restDays.toFloat() / (restDays + sessions.size)) * 100).roundToInt()
                insights.add("Has marcado un ${ratio}% de días de descanso consciente en este periodo.")
            }
            if (moodAfter.isNotEmpty()) {
                insights.add("Después de registrar, tu estado más frecuente es «${moodAfter.first().first}».")
            }
        }

        val wrappedTitle = when {
            sessions.isEmpty() && restDays > 0 -> "Guardián de la Calma"
            avgPleasure >= 8.5f -> "Arquitecto del Placer"
            peakHour != null && peakHour in 0..5 -> "Explorador Nocturno"
            restDays >= sessions.size && restDays > 0 -> "Equilibrio Zen"
            avgDur >= 15 * 60 -> "Sin Prisas"
            sessions.size >= 20 -> "Constancia Pura"
            sessions.isNotEmpty() -> "Buscando tu Ritmo"
            else -> "Primer Capítulo"
        }

        return StatsSnapshot(
            totalEntries = filtered.size,
            totalSessions = sessions.size,
            totalRestDays = restDays,
            totalDurationSec = totalDur,
            avgDurationSec = avgDur,
            longestSessionSec = longestDur,
            avgPleasure = avgPleasure,
            peakHour = peakHour,
            peakDayLabel = peakWeekday?.let { DateUtils.getDayOfWeekLabel(it) },
            hourlyCounts = hourly.toList(),
            weekdayCounts = weekday.toList(),
            contentBreakdown = contentAvgPleasure,
            contentCounts = contentCounts,
            locationCounts = locationCounts,
            moodBeforeCounts = moodBefore,
            moodAfterCounts = moodAfter,
            durationBucketsPleasure = buckets,
            dailyTrendPoints = trendPoints,
            heatmapMap = heatmap,
            insights = insights,
            wrappedTitle = wrappedTitle
        )
    }
}
