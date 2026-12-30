package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val localeEs = Locale.forLanguageTag("es-ES")

    fun todayIso(): String = formatIso(System.currentTimeMillis())

    fun formatIso(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(millis))
    }

    fun parseIsoToMillis(dateIso: String): Long {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            sdf.parse(dateIso)?.time ?: System.currentTimeMillis()
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }

    fun addDays(dateIso: String, days: Int): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = parseIsoToMillis(dateIso)
        cal.add(Calendar.DAY_OF_YEAR, days)
        return formatIso(cal.timeInMillis)
    }

    fun dayDiff(fromIso: String, toIso: String): Int {
        val c1 = Calendar.getInstance().apply {
            timeInMillis = parseIsoToMillis(fromIso)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val c2 = Calendar.getInstance().apply {
            timeInMillis = parseIsoToMillis(toIso)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return ((c2.timeInMillis - c1.timeInMillis) / (24L * 60L * 60L * 1000L)).toInt()
    }

    fun currentWeekKey(): String {
        val cal = Calendar.getInstance()
        return "${cal.get(Calendar.YEAR)}-W${cal.get(Calendar.WEEK_OF_YEAR)}"
    }

    fun currentMonthKey(): String {
        val cal = Calendar.getInstance()
        return String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun formatTime(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.US)
        return sdf.format(Date(millis))
    }

    fun formatReadableDate(dateIso: String): String {
        val millis = parseIsoToMillis(dateIso)
        val sdf = SimpleDateFormat("EEE d 'de' MMM", localeEs)
        return sdf.format(Date(millis)).replaceFirstChar { it.uppercase(localeEs) }
    }

    fun formatMonthYear(year: Int, monthZeroIndexed: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val sdf = SimpleDateFormat("MMMM yyyy", localeEs)
        return sdf.format(cal.time).replaceFirstChar { it.uppercase(localeEs) }
    }

    fun getHourOfDay(millis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.HOUR_OF_DAY)
    }

    fun getDayOfWeekMonFirst(dateIso: String): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = parseIsoToMillis(dateIso) }
        val dow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1..Sat=7
        return if (dow == Calendar.SUNDAY) 6 else dow - 2 // Mon=0..Sun=6
    }

    fun getDayOfWeekLabel(indexMonFirst: Int): String = when (indexMonFirst) {
        0 -> "Lun"
        1 -> "Mar"
        2 -> "Mié"
        3 -> "Jue"
        4 -> "Vie"
        5 -> "Sáb"
        else -> "Dom"
    }

    fun timeSlotLabel(millis: Long): String = when (getHourOfDay(millis)) {
        in 0..5 -> "Madrugada"
        in 6..11 -> "Mañana"
        in 12..18 -> "Tarde"
        else -> "Noche"
    }

    fun greetingForNow(): String = when (getHourOfDay(System.currentTimeMillis())) {
        in 5..11 -> "Buenos días"
        in 12..19 -> "Buenas tardes"
        else -> "Buenas noches"
    }

    fun formatDurationSeconds(totalSeconds: Int): String {
        val mins = totalSeconds / 60
        val secs = totalSeconds % 60
        return if (mins >= 60) {
            val h = mins / 60
            val m = mins % 60
            "${h}h ${m}m"
        } else if (mins == 0) {
            "${secs}s"
        } else if (secs == 0) {
            "${mins} min"
        } else {
            String.format(Locale.US, "%d:%02d", mins, secs)
        }
    }

    fun daysInMonth(year: Int, monthZeroIndexed: Int): List<String> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..maxDay).map { day ->
            String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroIndexed + 1, day)
        }
    }

    fun currentYearMonth(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    fun lastNDates(n: Int): List<String> {
        val today = todayIso()
        return (n - 1 downTo 0).map { offset -> addDays(today, -offset) }
    }
}
