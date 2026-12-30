package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.RitmoApp
import com.example.data.AchievementRecord
import com.example.data.AnalyticsEngine
import com.example.data.BackupManager
import com.example.data.CustomTag
import com.example.data.DateUtils
import com.example.data.GamificationCatalog
import com.example.data.JournalEntry
import com.example.data.MissionRecord
import com.example.data.StatsSnapshot
import com.example.data.UserProfile
import com.example.data.VaultMedia
import com.example.notifications.ReminderScheduler
import com.example.weather.CityResult
import com.example.weather.WeatherService
import com.example.weather.WeatherState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class RitmoUiState(
    val entries: List<JournalEntry> = emptyList(),
    val tags: List<CustomTag> = emptyList(),
    val vaultMedia: List<VaultMedia> = emptyList(),
    val unlockedAchievements: Set<String> = emptySet(),
    val missions: List<MissionRecord> = emptyList(),
    val profile: UserProfile = UserProfile(),
    val weather: WeatherState = WeatherState(),
    val isAppLocked: Boolean = false,
    val selectedStatsDays: Int? = 30
) {
    val contentTags: List<CustomTag> get() = tags.filter { it.category == "CONTENT" }
    val locationTags: List<CustomTag> get() = tags.filter { it.category == "LOCATION" }
    val customExtraTags: List<CustomTag> get() = tags.filter { it.category == "TAG" }
    val todayEntries: List<JournalEntry> get() = entries.filter { it.dateIso == DateUtils.todayIso() }
    val hasLoggedToday: Boolean get() = todayEntries.isNotEmpty()
    val stats: StatsSnapshot get() = AnalyticsEngine.buildSnapshot(entries, selectedStatsDays)
    val level: Int get() = GamificationCatalog.levelFromXp(profile.totalXp)
    val levelProgress: Pair<Int, Int> get() = GamificationCatalog.xpProgressInLevel(profile.totalXp)
    val unlockedThemes: Set<String> get() = profile.unlockedThemesCsv.split(",").filter { it.isNotBlank() }.toSet()
}

class RitmoViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = (application as RitmoApp).database.dao()
    private val appContext = application.applicationContext

    private val _weatherLoading = MutableStateFlow(false)
    private val _weatherError = MutableStateFlow<String?>(null)
    private val _appLocked = MutableStateFlow(false)
    private val _statsDays = MutableStateFlow<Int?>(30)
    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents = _toastEvents.asSharedFlow()

    val uiState: StateFlow<RitmoUiState> = combine(
        dao.observeAllEntries(),
        dao.observeTags(),
        dao.observeVaultMedia(),
        dao.observeAchievements(),
        dao.observeMissions(),
        dao.observeProfile(),
        _weatherLoading,
        _weatherError,
        _appLocked,
        _statsDays
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val entries = values[0] as List<JournalEntry>
        @Suppress("UNCHECKED_CAST")
        val tags = values[1] as List<CustomTag>
        @Suppress("UNCHECKED_CAST")
        val vault = values[2] as List<VaultMedia>
        @Suppress("UNCHECKED_CAST")
        val achievements = values[3] as List<AchievementRecord>
        @Suppress("UNCHECKED_CAST")
        val missions = values[4] as List<MissionRecord>
        val profile = (values[5] as UserProfile?) ?: UserProfile()
        val wLoading = values[6] as Boolean
        val wError = values[7] as String?
        val locked = values[8] as Boolean
        val sDays = values[9] as Int?

        val weather = WeatherState(
            cityName = profile.cityName,
            temperatureC = profile.lastWeatherTemp,
            weatherCode = profile.lastWeatherCode,
            isDay = profile.lastWeatherIsDay,
            windKmh = profile.lastWeatherWind,
            humidity = profile.lastWeatherHumidity,
            updatedAtMillis = profile.lastWeatherUpdatedAt,
            overrideMood = profile.weatherOverride,
            isLoading = wLoading,
            errorMessage = wError
        )
        RitmoUiState(
            entries = entries,
            tags = tags,
            vaultMedia = vault,
            unlockedAchievements = achievements.map { it.id }.toSet(),
            missions = missions,
            profile = profile,
            weather = weather,
            isAppLocked = locked,
            selectedStatsDays = sDays
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RitmoUiState()
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val profile = dao.getProfileSync() ?: UserProfile().also { dao.upsertProfile(it) }
            if (dao.getTagsSync().isEmpty()) {
                dao.insertTags(com.example.data.RitmoDatabase.defaultTags)
            }
            if (!profile.pinHash.isNullOrBlank()) {
                _appLocked.value = true
            }
            // Fetch live weather if stale (>30 min) or never fetched
            if (System.currentTimeMillis() - profile.lastWeatherUpdatedAt > 30 * 60 * 1000L) {
                refreshWeather(useDeviceGps = false)
            }
            recomputeStreaksAndAchievements()
        }
    }

    fun unlockWithPin(pin: String): Boolean {
        val hash = uiState.value.profile.pinHash ?: return true
        val ok = BackupManager.hashPin(pin) == hash
        if (ok) _appLocked.value = false
        return ok
    }

    fun lockNow() {
        if (!uiState.value.profile.pinHash.isNullOrBlank()) {
            _appLocked.value = true
        }
    }

    fun setPin(newPin: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val p = dao.getProfileSync() ?: UserProfile()
            val hash = newPin?.takeIf { it.length == 4 }?.let { BackupManager.hashPin(it) }
            dao.upsertProfile(p.copy(pinHash = hash))
            _toastEvents.tryEmit(if (hash != null) "Bloqueo PIN activado" else "Bloqueo PIN desactivado")
        }
    }

    fun setHideInRecents(hide: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val p = dao.getProfileSync() ?: UserProfile()
            dao.upsertProfile(p.copy(hideInRecents = hide))
        }
    }

    fun setStatsDays(days: Int?) {
        _statsDays.value = days
    }

    fun recordStatsVisit() {
        viewModelScope.launch(Dispatchers.IO) {
            val p = dao.getProfileSync() ?: UserProfile()
            val today = DateUtils.todayIso()
            val days = p.statsOpenDaysCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
            if (days.add(today)) {
                dao.upsertProfile(p.copy(statsOpenDaysCsv = days.joinToString(",")))
            }
            updateMissionProgress("w_stats", DateUtils.currentWeekKey(), 1, isIncrement = false)
            recomputeStreaksAndAchievements()
        }
    }

    fun recordWrappedOpen() {
        viewModelScope.launch(Dispatchers.IO) {
            val p = dao.getProfileSync() ?: UserProfile()
            dao.upsertProfile(p.copy(wrappedOpens = p.wrappedOpens + 1))
            updateMissionProgress("w_stats", DateUtils.currentWeekKey(), 1, isIncrement = false)
            recomputeStreaksAndAchievements()
        }
    }

    fun saveEntry(
        existingId: Long = 0,
        dateIso: String = DateUtils.todayIso(),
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
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val savedPhotoPath = pickedPhotoUri?.let {
                try {
                    BackupManager.copyUriToVault(appContext, it)
                } catch (_: Exception) {
                    null
                }
            }

            val bonusXp = (if (notes.isNotBlank()) 10 else 0) +
                (if (moodBefore.isNotBlank() && moodAfter.isNotBlank()) 12 else 0) +
                (if (contentType.isNotBlank() || location.isNotBlank()) 8 else 0) +
                (if (savedPhotoPath != null) 15 else 0) +
                (if (usedLiveTimer) 10 else 0)
            val xp = (if (isRestDay) 18 else 25) + bonusXp
            val coins = if (isRestDay) 6 else 10

            val entry = JournalEntry(
                id = existingId,
                timestampMillis = if (dateIso == DateUtils.todayIso()) System.currentTimeMillis() else DateUtils.parseIsoToMillis(dateIso) + 12 * 3600 * 1000L,
                dateIso = dateIso,
                isRestDay = isRestDay,
                durationSeconds = if (isRestDay) 0 else durationSeconds,
                pleasureRating = if (isRestDay) 0 else pleasureRating,
                contentType = if (isRestDay) "" else contentType,
                location = if (isRestDay) "" else location,
                moodBefore = moodBefore,
                moodAfter = moodAfter,
                tagsCsv = tagsCsv,
                notes = notes,
                photoPath = savedPhotoPath,
                xpEarned = xp
            )
            val id = dao.insertEntry(entry)

            if (savedPhotoPath != null) {
                dao.insertVaultMedia(
                    VaultMedia(
                        entryId = id,
                        filePath = savedPhotoPath,
                        note = notes.ifBlank { if (isRestDay) "Día 0" else contentType.ifBlank { "Evidencia privada" } },
                        dateIso = dateIso
                    )
                )
            }

            val p = dao.getProfileSync() ?: UserProfile()
            dao.upsertProfile(
                p.copy(
                    totalXp = p.totalXp + xp,
                    weatherCoins = p.weatherCoins + coins,
                    timerUsedCount = p.timerUsedCount + if (usedLiveTimer) 1 else 0
                )
            )

            val today = DateUtils.todayIso()
            val week = DateUtils.currentWeekKey()
            updateMissionProgress("d_log_today", today, 1, isIncrement = false)
            if (moodBefore.isNotBlank() && moodAfter.isNotBlank()) {
                updateMissionProgress("d_mood_check", today, 1, isIncrement = false)
            }
            if (notes.isNotBlank() || tagsCsv.isNotBlank()) {
                updateMissionProgress("w_details", week, 1, isIncrement = true)
            }
            val weekDates = dao.getAllEntriesSync().filter {
                DateUtils.dayDiff(it.dateIso, today) in 0..6
            }.map { it.dateIso }.toSet().size
            updateMissionProgress("w_five_days", week, weekDates, isIncrement = false)

            recomputeStreaksAndAchievements()
            _toastEvents.tryEmit(
                if (isRestDay) "Día 0 guardado · Racha protegida (+$xp XP)" else "Registro guardado (+$xp XP · +$coins monedas)"
            )
        }
    }

    fun deleteEntry(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteEntryById(id)
            recomputeStreaksAndAchievements()
            _toastEvents.tryEmit("Registro eliminado")
        }
    }

    fun addCustomTag(category: String, label: String) {
        val clean = label.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertTag(CustomTag(category = category, label = clean))
            recomputeStreaksAndAchievements()
            _toastEvents.tryEmit("Etiqueta «$clean» añadida")
        }
    }

    fun deleteCustomTag(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteTagById(id)
        }
    }

    fun addVaultPhoto(uri: Uri, note: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val path = BackupManager.copyUriToVault(appContext, uri)
                dao.insertVaultMedia(
                    VaultMedia(
                        filePath = path,
                        note = note.trim().ifBlank { "Foto privada" },
                        dateIso = DateUtils.todayIso()
                    )
                )
                recomputeStreaksAndAchievements()
                _toastEvents.tryEmit("Guardada en tu bóveda privada")
            } catch (e: Exception) {
                _toastEvents.tryEmit("No se pudo guardar la foto")
            }
        }
    }

    fun deleteVaultMedia(media: VaultMedia) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                File(media.filePath).delete()
            } catch (_: Exception) {
            }
            dao.deleteVaultMediaById(media.id)
            _toastEvents.tryEmit("Foto eliminada permanentemente")
        }
    }

    // Weather & Interactive 3D Village Mini-Game
    fun refreshWeather(useDeviceGps: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            _weatherLoading.value = true
            _weatherError.value = null
            val p = dao.getProfileSync() ?: UserProfile()
            var lat = p.latitude
            var lon = p.longitude
            var city = p.cityName

            if (useDeviceGps) {
                val loc = WeatherService.readApproxLocation(appContext)
                if (loc != null) {
                    lat = loc.first
                    lon = loc.second
                    city = loc.third
                } else {
                    _toastEvents.tryEmit("No se obtuvo GPS aproximado; usando $city")
                }
            }

            WeatherService.fetchCurrentWeather(lat, lon).onSuccess { fw ->
                dao.upsertProfile(
                    p.copy(
                        cityName = city,
                        latitude = lat,
                        longitude = lon,
                        useDeviceLocation = useDeviceGps || p.useDeviceLocation,
                        lastWeatherTemp = fw.temperatureC,
                        lastWeatherCode = fw.weatherCode,
                        lastWeatherIsDay = fw.isDay,
                        lastWeatherWind = fw.windKmh,
                        lastWeatherHumidity = fw.humidity,
                        lastWeatherUpdatedAt = System.currentTimeMillis()
                    )
                )
            }.onFailure {
                _weatherError.value = "Sin conexión al clima"
            }
            _weatherLoading.value = false
        }
    }

    fun selectCity(city: CityResult) {
        viewModelScope.launch(Dispatchers.IO) {
            val p = dao.getProfileSync() ?: UserProfile()
            dao.upsertProfile(
                p.copy(
                    cityName = city.name,
                    latitude = city.latitude,
                    longitude = city.longitude,
                    weatherOverride = null
                )
            )
            refreshWeather(useDeviceGps = false)
        }
    }

    // Small helper avoided; inline properly below
    private fun UserProfile.overrideModeClearPlaceholder(): String = this.cityName

    fun setWeatherOverride(moodKey: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val p = dao.getProfileSync() ?: UserProfile()
            dao.upsertProfile(p.copy(weatherOverride = moodKey))
        }
    }

    fun collectWeatherOrb() {
        viewModelScope.launch(Dispatchers.IO) {
            val p = dao.getProfileSync() ?: UserProfile()
            val newEnergy = p.townEnergy + 1
            val newLevel = GamificationCatalog.townLevelFromEnergy(newEnergy)
            val leveledUp = newLevel > p.townLevel
            dao.upsertProfile(
                p.copy(
                    totalXp = p.totalXp + 8,
                    weatherCoins = p.weatherCoins + 5,
                    townEnergy = newEnergy,
                    townLevel = newLevel,
                    orbsCollected = p.orbsCollected + 1
                )
            )
            updateMissionProgress("d_orbs", DateUtils.todayIso(), 1, isIncrement = true)
            if (leveledUp) {
                _toastEvents.tryEmit("¡Tu localidad subió a Nv. $newLevel: ${GamificationCatalog.townTitle(newLevel)}!")
            }
            recomputeStreaksAndAchievements()
        }
    }

    fun popWeatherCloud() {
        viewModelScope.launch(Dispatchers.IO) {
            val p = dao.getProfileSync() ?: UserProfile()
            dao.upsertProfile(
                p.copy(
                    totalXp = p.totalXp + 3,
                    cloudsPopped = p.cloudsPopped + 1
                )
            )
            recomputeStreaksAndAchievements()
        }
    }

    fun interactWithHouse() {
        viewModelScope.launch(Dispatchers.IO) {
            val p = dao.getProfileSync() ?: UserProfile()
            dao.upsertProfile(p.copy(totalXp = p.totalXp + 1))
        }
    }

    // Gamification Shop & Missions
    fun claimMission(missionId: String, periodKey: String, rewardXp: Int, rewardCoins: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val key = "${missionId}_${periodKey}"
            val current = dao.getMissionsSync().firstOrNull { it.key == key } ?: return@launch
            if (current.claimed) return@launch
            dao.upsertMission(current.copy(claimed = true))
            val p = dao.getProfileSync() ?: UserProfile()
            dao.upsertProfile(p.copy(totalXp = p.totalXp + rewardXp, weatherCoins = p.weatherCoins + rewardCoins))
            _toastEvents.tryEmit("Misión reclamada: +$rewardXp XP · +$rewardCoins monedas")
        }
    }

    fun buyStreakFreeze() {
        viewModelScope.launch(Dispatchers.IO) {
            val p = dao.getProfileSync() ?: UserProfile()
            val cost = 45
            if (p.weatherCoins < cost) {
                _toastEvents.tryEmit("Necesitas $cost monedas")
                return@launch
            }
            dao.upsertProfile(p.copy(weatherCoins = p.weatherCoins - cost, streakFreezes = p.streakFreezes + 1))
            _toastEvents.tryEmit("¡Escudo de racha añadido!")
        }
    }

    fun selectOrUnlockTheme(themeId: String, cost: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val p = dao.getProfileSync() ?: UserProfile()
            val unlocked = p.unlockedThemesCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
            if (themeId in unlocked || cost == 0) {
                unlocked.add(themeId)
                dao.upsertProfile(p.copy(themeId = themeId, unlockedThemesCsv = unlocked.joinToString(",")))
                _toastEvents.tryEmit("Tema activado")
            } else if (p.weatherCoins >= cost) {
                unlocked.add(themeId)
                dao.upsertProfile(
                    p.copy(
                        themeId = themeId,
                        weatherCoins = p.weatherCoins - cost,
                        unlockedThemesCsv = unlocked.joinToString(",")
                    )
                )
                _toastEvents.tryEmit("¡Nuevo tema desbloqueado!")
            } else {
                _toastEvents.tryEmit("Necesitas $cost monedas")
            }
        }
    }

    // Notifications
    fun updateNotificationSettings(enabled: Boolean, mode: String, hour: Int, minute: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val p = dao.getProfileSync() ?: UserProfile()
            dao.upsertProfile(
                p.copy(
                    notificationsEnabled = enabled,
                    notificationMode = mode,
                    reminderHour = hour,
                    reminderMinute = minute
                )
            )
            ReminderScheduler.scheduleDaily(appContext, enabled, hour, minute)
            _toastEvents.tryEmit(if (enabled) "Recordatorios activados (${String.format("%02d:%02d", hour, minute)})" else "Recordatorios pausados")
        }
    }

    fun sendTestNotification() {
        val p = uiState.value.profile
        ReminderScheduler.showNotification(appContext, p.notificationMode, p.currentStreak)
        _toastEvents.tryEmit("Notificación de prueba enviada")
    }

    // Encrypted Backup & CSV Export
    fun exportBackup(uri: Uri, password: String, includePhotos: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                BackupManager.exportEncryptedBackup(appContext, dao, uri, password, includePhotos)
                val p = dao.getProfileSync() ?: UserProfile()
                dao.upsertProfile(p.copy(lastBackupAtMillis = System.currentTimeMillis()))
                recomputeStreaksAndAchievements()
                _toastEvents.tryEmit("Copia cifrada guardada con éxito")
            } catch (e: Exception) {
                _toastEvents.tryEmit("Error al exportar: ${e.message ?: "fallo desconocido"}")
            }
        }
    }

    fun importBackup(uri: Uri, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val count = BackupManager.importEncryptedBackup(appContext, dao, uri, password)
                recomputeStreaksAndAchievements()
                _toastEvents.tryEmit("Copia restaurada: $count registros")
            } catch (e: Exception) {
                _toastEvents.tryEmit(e.message ?: "No se pudo restaurar la copia")
            }
        }
    }

    fun exportCsv(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val count = BackupManager.exportCsv(appContext, dao, uri)
                _toastEvents.tryEmit("CSV exportado ($count filas)")
            } catch (e: Exception) {
                _toastEvents.tryEmit("Error al exportar CSV")
            }
        }
    }

    private suspend fun updateMissionProgress(
        missionId: String,
        periodKey: String,
        value: Int,
        isIncrement: Boolean
    ) {
        val key = "${missionId}_${periodKey}"
        val existing = dao.getMissionsSync().firstOrNull { it.key == key }
        val newProg = if (isIncrement) (existing?.progress ?: 0) + value else maxOf(existing?.progress ?: 0, value)
        dao.upsertMission(
            MissionRecord(
                key = key,
                missionId = missionId,
                periodKey = periodKey,
                progress = newProg,
                claimed = existing?.claimed ?: false
            )
        )
    }

    private suspend fun recomputeStreaksAndAchievements() {
        val entries = dao.getAllEntriesSync()
        val p = dao.getProfileSync() ?: UserProfile()
        val (cur, best, freezes) = GamificationCatalog.calculateStreaks(entries, p.streakFreezes)
        val updatedProfile = p.copy(
            currentStreak = cur,
            longestStreak = best,
            streakFreezes = freezes,
            lastLoggedDateIso = entries.maxOfOrNull { it.dateIso }
        )
        dao.upsertProfile(updatedProfile)

        val customTagsCount = dao.getTagsSync().count { it.category == "TAG" }
        val vaultCount = dao.getVaultMediaSync().size
        val already = dao.getAchievementsSync().map { it.id }.toSet()
        val newlyUnlocked = GamificationCatalog.computeUnlockedAchievements(
            entries, updatedProfile, customTagsCount, vaultCount, already
        )
        if (newlyUnlocked.isNotEmpty()) {
            var bonusXp = 0
            var bonusCoins = 0
            newlyUnlocked.forEach { id ->
                dao.insertAchievement(AchievementRecord(id))
                GamificationCatalog.achievements.firstOrNull { it.id == id }?.let { def ->
                    bonusXp += def.rewardXp
                    bonusCoins += def.rewardCoins
                    _toastEvents.tryEmit("Logro desbloqueado: ${def.title} (+${def.rewardXp} XP)")
                }
            }
            dao.upsertProfile(
                updatedProfile.copy(
                    totalXp = updatedProfile.totalXp + bonusXp,
                    weatherCoins = updatedProfile.weatherCoins + bonusCoins
                )
            )
        }
    }
}
