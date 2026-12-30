package com.example.weather

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.LocationManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

data class FetchedWeather(
    val temperatureC: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val windKmh: Double,
    val humidity: Int
)

object WeatherService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun fetchCurrentWeather(lat: Double, lon: Double): Result<FetchedWeather> =
        withContext(Dispatchers.IO) {
            try {
                val url = "https://api.open-meteo.com/v1/forecast" +
                    "?latitude=$lat&longitude=$lon" +
                    "&current=temperature_2m,relative_humidity_2m,is_day,weather_code,wind_speed_10m" +
                    "&timezone=auto"
                val req = Request.Builder().url(url).build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        return@withContext Result.failure(Exception("Clima no disponible (${resp.code})"))
                    }
                    val body = resp.body?.string() ?: return@withContext Result.failure(Exception("Respuesta vacía"))
                    val current = JSONObject(body).getJSONObject("current")
                    Result.success(
                        FetchedWeather(
                            temperatureC = current.optDouble("temperature_2m", 20.0),
                            weatherCode = current.optInt("weather_code", 1),
                            isDay = current.optInt("is_day", 1) == 1,
                            windKmh = current.optDouble("wind_speed_10m", 8.0),
                            humidity = current.optInt("relative_humidity_2m", 50)
                        )
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun searchCities(query: String): List<CityResult> = withContext(Dispatchers.IO) {
        if (query.trim().length < 2) return@withContext emptyList()
        try {
            val encoded = URLEncoder.encode(query.trim(), "UTF-8")
            val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=6&language=es&format=json"
            val req = Request.Builder().url(url).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                val body = resp.body?.string() ?: return@withContext emptyList()
                val arr = JSONObject(body).optJSONArray("results") ?: return@withContext emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            CityResult(
                                name = o.optString("name"),
                                region = o.optString("admin1"),
                                country = o.optString("country"),
                                latitude = o.optDouble("latitude"),
                                longitude = o.optDouble("longitude")
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun readApproxLocation(context: Context): Triple<Double, Double, String>? =
        withContext(Dispatchers.IO) {
            try {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                    ?: return@withContext null
                val loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                    ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: return@withContext null

                var cityName = "Mi ubicación"
                if (Geocoder.isPresent()) {
                    try {
                        val geocoder = Geocoder(context, Locale.forLanguageTag("es-ES"))
                        @Suppress("DEPRECATION")
                        val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
                        } else {
                            geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
                        }
                        val first = addresses?.firstOrNull()
                        val resolved = first?.locality ?: first?.subAdminArea ?: first?.adminArea
                        if (!resolved.isNullOrBlank()) cityName = resolved
                    } catch (_: Exception) {
                    }
                }
                Triple(loc.latitude, loc.longitude, cityName)
            } catch (_: Exception) {
                null
            }
        }
}
