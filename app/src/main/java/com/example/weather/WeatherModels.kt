package com.example.weather

enum class WeatherMood(val key: String, val label: String) {
    SUNNY("sunny", "Despejado"),
    PARTLY_CLOUDY("partly_cloudy", "Parcial"),
    CLOUDY("cloudy", "Nublado"),
    FOG("fog", "Neblina"),
    RAIN("rain", "Lluvia"),
    STORM("storm", "Tormenta"),
    SNOW("snow", "Nieve"),
    SUNSET("sunset", "Atardecer"),
    NIGHT_CLEAR("night", "Noche clara"),
    NIGHT_CLOUDY("night_cloudy", "Noche nublada")
}

data class WeatherState(
    val cityName: String = "Ciudad de México",
    val temperatureC: Double = 21.0,
    val weatherCode: Int = 1,
    val isDay: Boolean = true,
    val windKmh: Double = 9.5,
    val humidity: Int = 52,
    val updatedAtMillis: Long = 0L,
    val overrideMood: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val mood: WeatherMood
        get() = when (overrideMood) {
            "sunny" -> WeatherMood.SUNNY
            "rain" -> WeatherMood.RAIN
            "storm" -> WeatherMood.STORM
            "snow" -> WeatherMood.SNOW
            "sunset" -> WeatherMood.SUNSET
            "night" -> WeatherMood.NIGHT_CLEAR
            "cloudy" -> WeatherMood.CLOUDY
            "fog" -> WeatherMood.FOG
            else -> WeatherMoodMapper.fromWmo(weatherCode, isDay)
        }

    val conditionLabel: String
        get() = if (overrideMood != null) mood.label else WeatherMoodMapper.labelFromWmo(weatherCode, isDay)

    val tempRounded: Int
        get() = Math.round(temperatureC).toInt()
}

data class CityResult(
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    val displayLabel: String
        get() = listOf(name, region, country).filter { it.isNotBlank() }.distinct().joinToString(", ")
}

object WeatherMoodMapper {
    fun fromWmo(code: Int, isDay: Boolean): WeatherMood = when (code) {
        0 -> if (isDay) WeatherMood.SUNNY else WeatherMood.NIGHT_CLEAR
        1, 2 -> if (isDay) WeatherMood.PARTLY_CLOUDY else WeatherMood.NIGHT_CLOUDY
        3 -> if (isDay) WeatherMood.CLOUDY else WeatherMood.NIGHT_CLOUDY
        45, 48 -> WeatherMood.FOG
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherMood.RAIN
        71, 73, 75, 77, 85, 86 -> WeatherMood.SNOW
        95, 96, 99 -> WeatherMood.STORM
        else -> if (isDay) WeatherMood.PARTLY_CLOUDY else WeatherMood.NIGHT_CLOUDY
    }

    fun labelFromWmo(code: Int, isDay: Boolean): String = when (code) {
        0 -> if (isDay) "Despejado" else "Cielo estrellado"
        1 -> if (isDay) "Mayormente claro" else "Noche serena"
        2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Neblina"
        51, 53, 55 -> "Llovizna"
        61, 63, 65 -> "Lluvia"
        56, 57, 66, 67 -> "Lluvia helada"
        71, 73, 75, 77, 85, 86 -> "Nieve"
        80, 81, 82 -> "Chubascos"
        95, 96, 99 -> "Tormenta"
        else -> if (isDay) "Templado" else "Noche tranquila"
    }
}
