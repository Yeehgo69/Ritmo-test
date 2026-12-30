package com.example.weather

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.GamificationCatalog
import kotlinx.coroutines.launch

@Composable
fun WeatherSanctuaryScreen(
    weather: WeatherState,
    townLevel: Int,
    townEnergy: Int,
    orbsCollected: Int,
    cloudsPopped: Int,
    weatherCoins: Int,
    onClose: () -> Unit,
    onRefreshWeather: (useDeviceGps: Boolean) -> Unit,
    onSelectCity: (CityResult) -> Unit,
    onSetOverrideMood: (String?) -> Unit,
    onCollectOrb: () -> Unit,
    onPopCloud: () -> Unit,
    onInteractHouse: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showCityDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<CityResult>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onRefreshWeather(true)
        else feedbackBanner = "Puedes buscar tu ciudad manualmente con la lupa."
    }

    val nextThreshold = when (townLevel) {
        1 -> 10
        2 -> 25
        3 -> 50
        4 -> 90
        else -> 120
    }
    val progressFrac = (townEnergy.toFloat() / nextThreshold.toFloat()).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-screen interactive 3D diorama
        WeatherDioramaScene(
            mood = weather.mood,
            windKmh = weather.windKmh,
            townLevel = townLevel,
            interactive = true,
            modifier = Modifier.fillMaxSize(),
            onCollectOrb = {
                onCollectOrb()
                feedbackBanner = "+8 XP · +5 Monedas · +1 Energía ✨"
            },
            onPopCloud = {
                onPopCloud()
                feedbackBanner = "¡Nube dispersada! +3 XP"
            },
            onInteractHouse = {
                onInteractHouse()
            }
        )

        // Top translucent header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.36f),
                shape = CircleShape
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${weather.cityName} · ${weather.tempRounded}°C",
                        style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(color = Color.Black.copy(alpha = 0.36f), shape = CircleShape) {
                    IconButton(
                        onClick = { showCityDialog = true },
                        modifier = Modifier.testTag("weather_search_city_btn")
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Buscar ciudad", tint = Color.White)
                    }
                }
                Surface(color = Color.Black.copy(alpha = 0.36f), shape = CircleShape) {
                    IconButton(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) onRefreshWeather(true)
                            else locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                        modifier = Modifier.testTag("weather_gps_btn")
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = "Usar mi ubicación", tint = Color.White)
                    }
                }
                Surface(color = Color.Black.copy(alpha = 0.36f), shape = CircleShape) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("weather_close_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                    }
                }
            }
        }

        // Interaction hint / reward toast floating pill
        AnimatedVisibility(
            visible = feedbackBanner != null,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 74.dp)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.55f),
                shape = CircleShape
            ) {
                Text(
                    text = feedbackBanner.orEmpty(),
                    color = Color(0xFFFFE57F),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }
        }

        // Bottom glass control & mini-game panel
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.68f), Color.Black.copy(alpha = 0.85f))
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Arrastra para girar · Toca orbes, nubes, casas y cielo",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.82f))
                )

                // Town Evolution card
                Surface(
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Nv. $townLevel · ${GamificationCatalog.townTitle(townLevel)}",
                                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                                )
                                val nextUnlock = when (townLevel) {
                                    1 -> "Próx. desbloqueo: Faroles + 4.ª casa"
                                    2 -> "Próx. desbloqueo: Molino giratorio"
                                    3 -> "Próx. desbloqueo: Fogata nocturna"
                                    4 -> "Próx. desbloqueo: Globo aerostático"
                                    else -> "Localidad al máximo nivel ✨"
                                }
                                Text(
                                    text = nextUnlock,
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.72f))
                                )
                            }
                            Surface(color = Color(0xFFFFD166).copy(alpha = 0.22f), shape = CircleShape) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, null, tint = Color(0xFFFFD166), modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("$weatherCoins", color = Color(0xFFFFE599), style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progressFrac },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = Color(0xFF4BE3B5),
                            trackColor = Color.White.copy(alpha = 0.16f)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MiniStatPill(Icons.Rounded.WaterDrop, "${weather.humidity}% Humedad")
                            MiniStatPill(Icons.Rounded.Air, "${weather.windKmh.toInt()} km/h")
                            MiniStatPill(Icons.Rounded.Cloud, "$orbsCollected orbes · $cloudsPopped nubes")
                        }
                    }
                }

                // Mood / Weather Override selector chips
                val moodOptions = listOf(
                    null to "Real",
                    "sunny" to "Sol",
                    "rain" to "Lluvia",
                    "storm" to "Tormenta",
                    "snow" to "Nieve",
                    "sunset" to "Atardecer",
                    "night" to "Noche",
                    "fog" to "Niebla"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    moodOptions.forEach { (key, label) ->
                        val selected = weather.overrideMood == key
                        FilterChip(
                            selected = selected,
                            onClick = { onSetOverrideMood(key) },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White.copy(alpha = 0.12f),
                                labelColor = Color.White,
                                selectedContainerColor = Color(0xFF4BE3B5),
                                selectedLabelColor = Color(0xFF062E22)
                            ),
                            border = null,
                            modifier = Modifier.testTag("weather_mood_${key ?: "real"}")
                        )
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = CircleShape,
                        modifier = Modifier.clickable { onRefreshWeather(false) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (weather.isLoading) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.cd_refresh_weather), tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(4.dp))
                            Text("Actualizar", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("Buscar ciudad") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { q ->
                            searchQuery = q
                            if (q.trim().length >= 2) {
                                scope.launch {
                                    searching = true
                                    searchResults = WeatherService.searchCities(q)
                                    searching = false
                                }
                            } else {
                                searchResults = emptyList()
                            }
                        },
                        label = { Text("Ej. Madrid, CDMX, Buenos Aires") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("city_search_input")
                    )
                    if (searching) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp).align(Alignment.CenterHorizontally))
                    }
                    searchResults.forEach { city ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCity(city)
                                    showCityDialog = false
                                    feedbackBanner = "Clima actualizado a ${city.name}"
                                }
                        ) {
                            Text(
                                text = city.displayLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) { Text("Cerrar") }
            }
        )
    }
}

@Composable
private fun MiniStatPill(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.78f), modifier = Modifier.size(13.dp))
        Text(text, style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.85f)))
    }
}
