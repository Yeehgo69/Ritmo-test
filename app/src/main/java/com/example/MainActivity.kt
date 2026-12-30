package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DateUtils
import com.example.ui.RitmoViewModel
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LogEntrySheet
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.VaultSettingsScreen
import com.example.ui.screens.WrappedStoryScreen
import com.example.ui.theme.RitmoTheme
import com.example.weather.WeatherSanctuaryScreen

private enum class RitmoTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Hoy", Icons.Rounded.Home, Icons.Outlined.Home),
    CALENDAR("calendar", "Mes", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    STATS("stats", "Stats", Icons.Rounded.BarChart, Icons.Outlined.BarChart),
    PROGRESS("progress", "Logros", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
    VAULT("vault", "Bóveda", Icons.Rounded.Lock, Icons.Outlined.Lock)
}

class MainActivity : ComponentActivity() {
    private val viewModel: RitmoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(state.profile.hideInRecents) {
                if (state.profile.hideInRecents) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            RitmoTheme(themeId = state.profile.themeId) {
                if (state.isAppLocked) {
                    PinLockScreen(onVerifyPin = { viewModel.unlockWithPin(it) })
                } else {
                    RitmoMainShell(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun RitmoMainShell(viewModel: RitmoViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(RitmoTab.HOME) }
    var showLogSheet by remember { mutableStateOf(false) }
    var logInitialMode by remember { mutableIntStateOf(0) }
    var logInitialDate by remember { mutableStateOf(DateUtils.todayIso()) }
    var showWeatherSanctuary by remember { mutableStateOf(false) }
    var showWrapped by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Handle back navigation gracefully for secondary tabs and overlays
    BackHandler(enabled = showWeatherSanctuary || showWrapped || currentTab != RitmoTab.HOME) {
        when {
            showWeatherSanctuary -> showWeatherSanctuary = false
            showWrapped -> showWrapped = false
            currentTab != RitmoTab.HOME -> currentTab = RitmoTab.HOME
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Main Tab Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tabTransition"
            ) { tab ->
                when (tab) {
                    RitmoTab.HOME -> HomeScreen(
                        state = state,
                        onOpenWeatherSanctuary = { showWeatherSanctuary = true },
                        onOpenLogMode = { mode ->
                            logInitialDate = DateUtils.todayIso()
                            logInitialMode = mode
                            showLogSheet = true
                        },
                        onDeleteEntry = { viewModel.deleteEntry(it) },
                        onOpenWrapped = {
                            viewModel.recordWrappedOpen()
                            showWrapped = true
                        },
                        onOpenProgress = { currentTab = RitmoTab.PROGRESS }
                    )

                    RitmoTab.CALENDAR -> CalendarScreen(
                        state = state,
                        onAddForDate = { iso ->
                            logInitialDate = iso
                            logInitialMode = 1
                            showLogSheet = true
                        },
                        onDeleteEntry = { viewModel.deleteEntry(it) }
                    )

                    RitmoTab.STATS -> StatsScreen(
                        state = state,
                        onSelectDaysFilter = { viewModel.setStatsDays(it) },
                        onOpenWrapped = {
                            viewModel.recordWrappedOpen()
                            showWrapped = true
                        },
                        onStatsVisited = { viewModel.recordStatsVisit() }
                    )

                    RitmoTab.PROGRESS -> ProgressScreen(
                        state = state,
                        onClaimMission = { id, key, xp, coins ->
                            viewModel.claimMission(id, key, xp, coins)
                        },
                        onBuyFreeze = { viewModel.buyStreakFreeze() },
                        onSelectOrUnlockTheme = { id, cost ->
                            viewModel.selectOrUnlockTheme(id, cost)
                        }
                    )

                    RitmoTab.VAULT -> VaultSettingsScreen(
                        state = state,
                        onAddVaultPhoto = { uri, note -> viewModel.addVaultPhoto(uri, note) },
                        onDeleteVaultMedia = { viewModel.deleteVaultMedia(it) },
                        onAddTag = { cat, lbl -> viewModel.addCustomTag(cat, lbl) },
                        onDeleteTag = { viewModel.deleteCustomTag(it) },
                        onUpdateNotifications = { en, mode, hr, min ->
                            viewModel.updateNotificationSettings(en, mode, hr, min)
                        },
                        onTestNotification = { viewModel.sendTestNotification() },
                        onSetPin = { viewModel.setPin(it) },
                        onSetHideInRecents = { viewModel.setHideInRecents(it) },
                        onLockNow = { viewModel.lockNow() },
                        onExportBackup = { uri, pw, photos -> viewModel.exportBackup(uri, pw, photos) },
                        onImportBackup = { uri, pw -> viewModel.importBackup(uri, pw) },
                        onExportCsv = { uri -> viewModel.exportCsv(uri) }
                    )
                }
            }
        }

        // Snackbar Host above bottom floating dock
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 94.dp, start = 16.dp, end = 16.dp)
        )

        // Material 3 Expressive Floating Dock + FAB
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
                shape = RoundedCornerShape(32.dp),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(66.dp)
                    .shadow(14.dp, RoundedCornerShape(32.dp))
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    RitmoTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                    else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0f)
                                )
                                .clickable { currentTab = tab }
                                .testTag("nav_${tab.route}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp)
                            )
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Expressive Morphing FAB
            FloatingActionButton(
                onClick = {
                    logInitialDate = DateUtils.todayIso()
                    logInitialMode = 0
                    showLogSheet = true
                },
                shape = RoundedCornerShape(22.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .size(62.dp)
                    .testTag("fab_add_entry")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_add_entry),
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Full-Screen Interactive 3D Weather Sanctuary Mini-Game Overlay
        if (showWeatherSanctuary) {
            WeatherSanctuaryScreen(
                weather = state.weather,
                townLevel = state.profile.townLevel,
                townEnergy = state.profile.townEnergy,
                orbsCollected = state.profile.orbsCollected,
                cloudsPopped = state.profile.cloudsPopped,
                weatherCoins = state.profile.weatherCoins,
                onClose = { showWeatherSanctuary = false },
                onRefreshWeather = { useGps -> viewModel.refreshWeather(useGps) },
                onSelectCity = { city -> viewModel.selectCity(city) },
                onSetOverrideMood = { key -> viewModel.setWeatherOverride(key) },
                onCollectOrb = { viewModel.collectWeatherOrb() },
                onPopCloud = { viewModel.popWeatherCloud() },
                onInteractHouse = { viewModel.interactWithHouse() }
            )
        }

        // Full-Screen Animated Wrapped Story Deck
        if (showWrapped) {
            WrappedStoryScreen(
                state = state,
                onClose = { showWrapped = false }
            )
        }
    }

    if (showLogSheet) {
        LogEntrySheet(
            initialDateIso = logInitialDate,
            contentTags = state.contentTags,
            locationTags = state.locationTags,
            extraTags = state.customExtraTags,
            initialMode = logInitialMode,
            onDismiss = { showLogSheet = false },
            onSave = { dateIso, isRest, durSec, pleasure, content, loc, moodB, moodA, tags, notes, photoUri, usedTimer ->
                viewModel.saveEntry(
                    dateIso = dateIso,
                    isRestDay = isRest,
                    durationSeconds = durSec,
                    pleasureRating = pleasure,
                    contentType = content,
                    location = loc,
                    moodBefore = moodB,
                    moodAfter = moodA,
                    tagsCsv = tags,
                    notes = notes,
                    pickedPhotoUri = photoUri,
                    usedLiveTimer = usedTimer
                )
                showLogSheet = false
            }
        )
    }
}
