package com.example.weather

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class DioramaParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    var color: Color,
    var radius: Float
)

private data class FloatingOrb(
    val id: Int,
    var xFrac: Float,
    var yFrac: Float,
    val phase: Float
)

private data class DriftingCloud(
    val id: Int,
    var xFrac: Float,
    var yFrac: Float,
    val scale: Float,
    val speed: Float,
    var respawnTimer: Float = 0f
)

private data class ShootingStar(
    var x: Float,
    var y: Float,
    var life: Float
)

private data class DioramaPalette(
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val mountainFar: Color,
    val mountainNearLight: Color,
    val mountainNearDark: Color,
    val terrainTop: Color,
    val terrainTopHighlight: Color,
    val cliffLeft: Color,
    val cliffRight: Color,
    val houseWallLight: Color,
    val houseWallDark: Color,
    val roofColor: Color,
    val roofHighlight: Color,
    val treeLight: Color,
    val treeDark: Color,
    val pondColor: Color,
    val windowGlow: Color,
    val sunMoonColor: Color,
    val cloudColor: Color,
    val isSnowy: Boolean,
    val isDark: Boolean,
    val isRainy: Boolean,
    val isStormy: Boolean,
    val isFoggy: Boolean
)

private fun paletteForMood(mood: WeatherMood): DioramaPalette = when (mood) {
    WeatherMood.SUNNY -> DioramaPalette(
        skyTop = Color(0xFF3E8EE0),
        skyMid = Color(0xFF72C0F7),
        skyBottom = Color(0xFFCDEEFF),
        mountainFar = Color(0xFF8AB5D6),
        mountainNearLight = Color(0xFF6B9FC2),
        mountainNearDark = Color(0xFF477494),
        terrainTop = Color(0xFF7ED99A),
        terrainTopHighlight = Color(0xFF9BE8B1),
        cliffLeft = Color(0xFFB58A68),
        cliffRight = Color(0xFF8A654A),
        houseWallLight = Color(0xFFFFFAF2),
        houseWallDark = Color(0xFFE3D8CA),
        roofColor = Color(0xFFE86F51),
        roofHighlight = Color(0xFFFF8F70),
        treeLight = Color(0xFF4BC487),
        treeDark = Color(0xFF2B8F60),
        pondColor = Color(0xFF56C3E8),
        windowGlow = Color(0xFF9ADDFB),
        sunMoonColor = Color(0xFFFFE57F),
        cloudColor = Color(0xFFFFFFFF),
        isSnowy = false, isDark = false, isRainy = false, isStormy = false, isFoggy = false
    )
    WeatherMood.PARTLY_CLOUDY -> DioramaPalette(
        skyTop = Color(0xFF4B84C2),
        skyMid = Color(0xFF8CBCE0),
        skyBottom = Color(0xFFDCEBF5),
        mountainFar = Color(0xFF88A4BC),
        mountainNearLight = Color(0xFF688AA6),
        mountainNearDark = Color(0xFF45627B),
        terrainTop = Color(0xFF73C991),
        terrainTopHighlight = Color(0xFF93DCAB),
        cliffLeft = Color(0xFFA88367),
        cliffRight = Color(0xFF7F5E47),
        houseWallLight = Color(0xFFFBF6EE),
        houseWallDark = Color(0xFFDCD2C6),
        roofColor = Color(0xFFD96D55),
        roofHighlight = Color(0xFFF08D73),
        treeLight = Color(0xFF47B37E),
        treeDark = Color(0xFF297F56),
        pondColor = Color(0xFF5BAFD4),
        windowGlow = Color(0xFFBCE3F5),
        sunMoonColor = Color(0xFFFFDF80),
        cloudColor = Color(0xFFF4F8FC),
        isSnowy = false, isDark = false, isRainy = false, isStormy = false, isFoggy = false
    )
    WeatherMood.CLOUDY -> DioramaPalette(
        skyTop = Color(0xFF596A80),
        skyMid = Color(0xFF8193A8),
        skyBottom = Color(0xFFBDCAD9),
        mountainFar = Color(0xFF78889A),
        mountainNearLight = Color(0xFF5D6D80),
        mountainNearDark = Color(0xFF3E4C5E),
        terrainTop = Color(0xFF67A885),
        terrainTopHighlight = Color(0xFF7DBA98),
        cliffLeft = Color(0xFF8C7463),
        cliffRight = Color(0xFF655246),
        houseWallLight = Color(0xFFECEAE6),
        houseWallDark = Color(0xFFC9C6C1),
        roofColor = Color(0xFFAE5F54),
        roofHighlight = Color(0xFFC9786B),
        treeLight = Color(0xFF448F6C),
        treeDark = Color(0xFF29664A),
        pondColor = Color(0xFF5E8CA8),
        windowGlow = Color(0xFFFFD885),
        sunMoonColor = Color(0xFFE0E6EE),
        cloudColor = Color(0xFFDCE3EB),
        isSnowy = false, isDark = false, isRainy = false, isStormy = false, isFoggy = false
    )
    WeatherMood.FOG -> DioramaPalette(
        skyTop = Color(0xFF6F8091),
        skyMid = Color(0xFFA0B1BF),
        skyBottom = Color(0xFFD9E3EB),
        mountainFar = Color(0xFF9EB0BF),
        mountainNearLight = Color(0xFF7D91A1),
        mountainNearDark = Color(0xFF5B6E7D),
        terrainTop = Color(0xFF72AB93),
        terrainTopHighlight = Color(0xFF8FC2AC),
        cliffLeft = Color(0xFF8D7B6E),
        cliffRight = Color(0xFF685950),
        houseWallLight = Color(0xFFF0EFEA),
        houseWallDark = Color(0xFFD1CFC9),
        roofColor = Color(0xFF7D6B68),
        roofHighlight = Color(0xFF998480),
        treeLight = Color(0xFF4D8A76),
        treeDark = Color(0xFF316152),
        pondColor = Color(0xFF7DA2B5),
        windowGlow = Color(0xFFFFD67A),
        sunMoonColor = Color(0xFFF5F3E6),
        cloudColor = Color(0xFFEAF0F5),
        isSnowy = false, isDark = false, isRainy = false, isStormy = false, isFoggy = true
    )
    WeatherMood.RAIN -> DioramaPalette(
        skyTop = Color(0xFF1F2D42),
        skyMid = Color(0xFF334966),
        skyBottom = Color(0xFF577294),
        mountainFar = Color(0xFF3B516E),
        mountainNearLight = Color(0xFF2B3F59),
        mountainNearDark = Color(0xFF1C293B),
        terrainTop = Color(0xFF397D67),
        terrainTopHighlight = Color(0xFF4A967C),
        cliffLeft = Color(0xFF5E4E43),
        cliffRight = Color(0xFF3F332C),
        houseWallLight = Color(0xFFCFD8E3),
        houseWallDark = Color(0xFF9AA8BA),
        roofColor = Color(0xFF804B4B),
        roofHighlight = Color(0xFFA16060),
        treeLight = Color(0xFF2E6E59),
        treeDark = Color(0xFF1B4739),
        pondColor = Color(0xFF386F94),
        windowGlow = Color(0xFFFFCA62),
        sunMoonColor = Color(0xFFB5CCE6),
        cloudColor = Color(0xFF60748E),
        isSnowy = false, isDark = true, isRainy = true, isStormy = false, isFoggy = false
    )
    WeatherMood.STORM -> DioramaPalette(
        skyTop = Color(0xFF0E1321),
        skyMid = Color(0xFF1F283D),
        skyBottom = Color(0xFF394461),
        mountainFar = Color(0xFF252D45),
        mountainNearLight = Color(0xFF1A2133),
        mountainNearDark = Color(0xFF101524),
        terrainTop = Color(0xFF2A5C4D),
        terrainTopHighlight = Color(0xFF37705E),
        cliffLeft = Color(0xFF4A3D36),
        cliffRight = Color(0xFF2E2622),
        houseWallLight = Color(0xFFB6C0CF),
        houseWallDark = Color(0xFF7D889C),
        roofColor = Color(0xFF633A42),
        roofHighlight = Color(0xFF804D57),
        treeLight = Color(0xFF204D40),
        treeDark = Color(0xFF133028),
        pondColor = Color(0xFF284F6E),
        windowGlow = Color(0xFFFFC84F),
        sunMoonColor = Color(0xFF9BA7C4),
        cloudColor = Color(0xFF3C4761),
        isSnowy = false, isDark = true, isRainy = true, isStormy = true, isFoggy = false
    )
    WeatherMood.SNOW -> DioramaPalette(
        skyTop = Color(0xFF3B5170),
        skyMid = Color(0xFF7692B5),
        skyBottom = Color(0xFFDCE8F5),
        mountainFar = Color(0xFFAEC3D9),
        mountainNearLight = Color(0xFFCDE0F0),
        mountainNearDark = Color(0xFF7C95B0),
        terrainTop = Color(0xFFEAF3FA),
        terrainTopHighlight = Color(0xFFFFFFFF),
        cliffLeft = Color(0xFF8F837B),
        cliffRight = Color(0xFF665D57),
        houseWallLight = Color(0xFFFAF6F0),
        houseWallDark = Color(0xFFD5D7DC),
        roofColor = Color(0xFFC75E5E),
        roofHighlight = Color(0xFFFFFFFF),
        treeLight = Color(0xFF3F7A70),
        treeDark = Color(0xFF26524B),
        pondColor = Color(0xFF9CD4ED),
        windowGlow = Color(0xFFFFD06B),
        sunMoonColor = Color(0xFFF5F8FC),
        cloudColor = Color(0xFFEAF2FA),
        isSnowy = true, isDark = false, isRainy = false, isStormy = false, isFoggy = false
    )
    WeatherMood.SUNSET -> DioramaPalette(
        skyTop = Color(0xFF33265E),
        skyMid = Color(0xFFBA5670),
        skyBottom = Color(0xFFFFB270),
        mountainFar = Color(0xFF7C4A78),
        mountainNearLight = Color(0xFF9C546B),
        mountainNearDark = Color(0xFF472A54),
        terrainTop = Color(0xFF5D9672),
        terrainTopHighlight = Color(0xFF94BA7E),
        cliffLeft = Color(0xFF8A594B),
        cliffRight = Color(0xFF593836),
        houseWallLight = Color(0xFFFFE5CC),
        houseWallDark = Color(0xFFC99D93),
        roofColor = Color(0xFFC94B57),
        roofHighlight = Color(0xFFFF7D6B),
        treeLight = Color(0xFF3D7D5C),
        treeDark = Color(0xFF244D3D),
        pondColor = Color(0xFFCC7D94),
        windowGlow = Color(0xFFFFDA75),
        sunMoonColor = Color(0xFFFFD275),
        cloudColor = Color(0xFFFFB89E),
        isSnowy = false, isDark = false, isRainy = false, isStormy = false, isFoggy = false
    )
    WeatherMood.NIGHT_CLEAR, WeatherMood.NIGHT_CLOUDY -> DioramaPalette(
        skyTop = Color(0xFF0A0F24),
        skyMid = Color(0xFF162145),
        skyBottom = Color(0xFF2B3A6B),
        mountainFar = Color(0xFF222E54),
        mountainNearLight = Color(0xFF2E3D6B),
        mountainNearDark = Color(0xFF141C36),
        terrainTop = Color(0xFF225750),
        terrainTopHighlight = Color(0xFF2E7368),
        cliffLeft = Color(0xFF3D3645),
        cliffRight = Color(0xFF25202E),
        houseWallLight = Color(0xFF8F9FC2),
        houseWallDark = Color(0xFF536080),
        roofColor = Color(0xFF7D3D50),
        roofHighlight = Color(0xFF9E5167),
        treeLight = Color(0xFF1E524B),
        treeDark = Color(0xFF10332F),
        pondColor = Color(0xFF2A4D7D),
        windowGlow = Color(0xFFFFD166),
        sunMoonColor = Color(0xFF9CF7DC),
        cloudColor = Color(0xFF3B4B75),
        isSnowy = false, isDark = true, isRainy = false, isStormy = false, isFoggy = false
    )
}

@Composable
fun WeatherCornerWidget(
    weather: WeatherState,
    townLevel: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = paletteForMood(weather.mood)
    val glowPulse by rememberInfiniteTransition(label = "orb_dot").animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .width(156.dp)
            .height(114.dp)
            .shadow(14.dp, RoundedCornerShape(26.dp), ambientColor = palette.skyMid.copy(alpha = 0.45f))
            .clip(RoundedCornerShape(26.dp))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .testTag("weather_corner_widget")
            .semantics {
                contentDescription = "Clima actual en ${weather.cityName}: ${weather.tempRounded} grados, ${weather.conditionLabel}. Toca para abrir el refugio interactivo."
            }
    ) {
        WeatherDioramaScene(
            mood = weather.mood,
            windKmh = weather.windKmh,
            townLevel = townLevel,
            interactive = false,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle dark gradient scrim at top for crisp temp readability
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent)
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = "${weather.tempRounded}°",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                )
                Text(
                    text = weather.conditionLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f * glowPulse)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        // City pill at bottom
        Surface(
            color = Color.Black.copy(alpha = 0.32f),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(9.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = weather.cityName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.5.sp,
                        color = Color.White.copy(alpha = 0.92f)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun WeatherDioramaScene(
    mood: WeatherMood,
    windKmh: Double,
    townLevel: Int,
    interactive: Boolean,
    modifier: Modifier = Modifier,
    onCollectOrb: () -> Unit = {},
    onPopCloud: () -> Unit = {},
    onInteractHouse: () -> Unit = {}
) {
    val palette = remember(mood) { paletteForMood(mood) }
    val haptic = LocalHapticFeedback.current

    var tiltXTarget by remember { mutableFloatStateOf(0f) }
    var tiltYTarget by remember { mutableFloatStateOf(0f) }
    val tiltX by animateFloatAsState(
        tiltXTarget,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "tiltX"
    )
    val tiltY by animateFloatAsState(
        tiltYTarget,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "tiltY"
    )

    val lightsLit = remember { mutableStateListOf(true, true, false, true) }
    val houseBounce = remember { mutableStateListOf(0f, 0f, 0f, 0f) }
    var treeShake by remember { mutableFloatStateOf(0f) }
    var lightningFlash by remember { mutableFloatStateOf(0f) }
    var sunBurst by remember { mutableFloatStateOf(0f) }

    val particles = remember { mutableStateListOf<DioramaParticle>() }
    val shootingStars = remember { mutableStateListOf<ShootingStar>() }
    val clouds = remember {
        mutableStateListOf(
            DriftingCloud(0, 0.16f, 0.22f, 1.0f, 0.012f),
            DriftingCloud(1, 0.56f, 0.17f, 1.25f, 0.008f),
            DriftingCloud(2, 0.84f, 0.27f, 0.85f, 0.015f)
        )
    }
    var nextOrbId by remember { mutableIntStateOf(1) }
    val orbs = remember {
        mutableStateListOf(
            FloatingOrb(1, 0.30f, 0.44f, 0f),
            FloatingOrb(2, 0.68f, 0.38f, 2.1f)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "diorama_clock")
    val timePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Restart),
        label = "timePhase"
    )

    // Pre-seeded stars & rain/snow drops for silky 60fps Canvas
    val starSeeds = remember {
        List(28) { Triple(Random.nextFloat(), Random.nextFloat() * 0.58f, Random.nextFloat() * 6.28f) }
    }
    val precipSeeds = remember {
        List(44) { Triple(Random.nextFloat(), Random.nextFloat(), 0.6f + Random.nextFloat() * 0.8f) }
    }

    // Physics tick loop for interactive particles & clouds
    LaunchedEffect(interactive, mood) {
        while (true) {
            delay(33L)
            val windFactor = (windKmh / 14.0).toFloat().coerceIn(0.4f, 2.4f)
            for (i in clouds.indices) {
                val c = clouds[i]
                if (c.respawnTimer > 0f) {
                    clouds[i] = c.copy(respawnTimer = (c.respawnTimer - 0.033f).coerceAtLeast(0f))
                } else {
                    var nx = c.xFrac + c.speed * windFactor * 0.033f * 3f
                    if (nx > 1.25f) nx = -0.25f
                    clouds[i] = c.copy(xFrac = nx)
                }
            }
            if (treeShake > 0f) treeShake = (treeShake - 0.045f).coerceAtLeast(0f)
            if (lightningFlash > 0f) lightningFlash = (lightningFlash - 0.07f).coerceAtLeast(0f)
            if (sunBurst > 0f) sunBurst = (sunBurst - 0.03f).coerceAtLeast(0f)
            for (i in houseBounce.indices) {
                if (houseBounce[i] > 0f) houseBounce[i] = (houseBounce[i] - 0.08f).coerceAtLeast(0f)
            }
            if (palette.isStormy && Random.nextFloat() < 0.008f && lightningFlash <= 0f) {
                lightningFlash = 1f
            }
            if (interactive && orbs.size < 3 && Random.nextFloat() < 0.015f) {
                nextOrbId++
                orbs.add(
                    FloatingOrb(
                        id = nextOrbId,
                        xFrac = 0.2f + Random.nextFloat() * 0.6f,
                        yFrac = 0.28f + Random.nextFloat() * 0.28f,
                        phase = Random.nextFloat() * 6.28f
                    )
                )
            }
            val pIter = particles.listIterator()
            while (pIter.hasNext()) {
                val p = pIter.next()
                p.x += p.vx
                p.y += p.vy
                p.vy += 0.0004f
                p.life -= 0.032f
                if (p.life <= 0f) pIter.remove()
            }
            val sIter = shootingStars.listIterator()
            while (sIter.hasNext()) {
                val s = sIter.next()
                s.x += 0.022f
                s.y += 0.012f
                s.life -= 0.04f
                if (s.life <= 0f) sIter.remove()
            }
        }
    }

    fun spawnBurst(xFrac: Float, yFrac: Float, color: Color, count: Int = 10) {
        repeat(count) {
            val angle = Random.nextFloat() * (2f * PI).toFloat()
            val spd = 0.003f + Random.nextFloat() * 0.009f
            particles.add(
                DioramaParticle(
                    x = xFrac,
                    y = yFrac,
                    vx = cos(angle) * spd,
                    vy = sin(angle) * spd - 0.003f,
                    life = 1f,
                    color = color,
                    radius = 4f + Random.nextFloat() * 5f
                )
            )
        }
    }

    var gestureModifier: Modifier = Modifier
    if (interactive) {
        gestureModifier = gestureModifier
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        tiltXTarget = 0f
                        tiltYTarget = 0f
                    },
                    onDragCancel = {
                        tiltXTarget = 0f
                        tiltYTarget = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        tiltXTarget = (tiltXTarget + dragAmount.x / size.width.toFloat() * 2.2f).coerceIn(-1f, 1f)
                        tiltYTarget = (tiltYTarget + dragAmount.y / size.height.toFloat() * 2.2f).coerceIn(-1f, 1f)
                    }
                )
            }
            .pointerInput(mood, townLevel) {
                detectTapGestures { offset ->
                    val fx = offset.x / size.width.toFloat()
                    val fy = offset.y / size.height.toFloat()

                    // 1. Check floating collectible orbs first
                    val orbIdx = orbs.indexOfFirst { orb ->
                        val oy = orb.yFrac + sin(timePhase * 2f * PI + orb.phase).toFloat() * 0.02f
                        hypot(fx - orb.xFrac, fy - oy) < 0.095f
                    }
                    if (orbIdx >= 0) {
                        val hit = orbs.removeAt(orbIdx)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        spawnBurst(hit.xFrac, hit.yFrac, Color(0xFFFFE57F), 14)
                        onCollectOrb()
                        return@detectTapGestures
                    }

                    // 2. Check clouds
                    val showClouds = mood != WeatherMood.SUNNY && mood != WeatherMood.NIGHT_CLEAR
                    if (showClouds) {
                        val cloudIdx = clouds.indexOfFirst { c ->
                            c.respawnTimer <= 0f && hypot(fx - c.xFrac, fy - c.yFrac) < 0.13f * c.scale
                        }
                        if (cloudIdx >= 0) {
                            val c = clouds[cloudIdx]
                            clouds[cloudIdx] = c.copy(respawnTimer = 4.5f)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            spawnBurst(c.xFrac, c.yFrac, palette.cloudColor, 14)
                            onPopCloud()
                            return@detectTapGestures
                        }
                    }

                    // 3. Houses zone (toggle warm lights + heart/smoke burst)
                    if (fy in 0.45f..0.78f && fx in 0.2f..0.8f) {
                        val hIdx = when {
                            fx < 0.39f -> 0
                            fx < 0.52f -> 1
                            fx < 0.65f -> 2
                            else -> 3
                        }
                        lightsLit[hIdx] = !lightsLit[hIdx]
                        houseBounce[hIdx] = 1f
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        spawnBurst(fx, fy - 0.04f, Color(0xFFFFD166), 9)
                        onInteractHouse()
                        return@detectTapGestures
                    }

                    // 4. Trees / island rim
                    if (fy > 0.58f) {
                        treeShake = 1f
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        spawnBurst(fx, fy, if (palette.isSnowy) Color.White else palette.treeLight, 8)
                        return@detectTapGestures
                    }

                    // 5. Sky / sun / moon
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (palette.isStormy) {
                        lightningFlash = 1f
                        spawnBurst(fx, fy, Color(0xFFFFF59D), 12)
                    } else if (palette.isDark) {
                        shootingStars.add(ShootingStar(fx - 0.12f, fy - 0.05f, 1f))
                        spawnBurst(fx, fy, Color(0xFF9CF7DC), 7)
                    } else {
                        sunBurst = 1f
                        spawnBurst(fx, fy, Color(0xFFFFE57F), 10)
                    }
                }
            }
    }

    Canvas(modifier = modifier.then(gestureModifier)) {
        val w = size.width
        val h = size.height
        val px = tiltX * w * 0.045f
        val py = tiltY * h * 0.03f
        val twoPi = (2.0 * PI).toFloat()

        // 1. Sky Gradient
        drawRect(
            brush = Brush.verticalGradient(
                0f to palette.skyTop,
                0.55f to palette.skyMid,
                1f to palette.skyBottom
            )
        )

        // Stars at night / rain-dark
        if (palette.isDark && !palette.isStormy) {
            starSeeds.forEach { (sx, sy, sp) ->
                val twinkle = 0.35f + 0.65f * ((sin(timePhase * twoPi * 2f + sp) + 1f) / 2f)
                drawCircle(
                    color = Color.White.copy(alpha = twinkle * 0.85f),
                    radius = (1.1f + (sp % 1.4f)) * (if (interactive) 1.3f else 0.85f),
                    center = Offset(sx * w + px * 0.2f, sy * h + py * 0.2f)
                )
            }
        }

        // Shooting stars
        shootingStars.forEach { s ->
            val sx = s.x * w
            val sy = s.y * h
            drawLine(
                brush = Brush.linearGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = s.life)),
                    start = Offset(sx - w * 0.12f, sy - h * 0.06f),
                    end = Offset(sx, sy)
                ),
                start = Offset(sx - w * 0.12f, sy - h * 0.06f),
                end = Offset(sx, sy),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }

        // 2. Sun or Crescent Moon
        val celestialX = w * 0.24f + px * 0.25f
        val celestialY = (if (mood == WeatherMood.SUNSET) h * 0.42f else h * 0.24f) + py * 0.25f
        val cRad = (minOf(w, h) * 0.11f).coerceIn(10f, 44f)
        val haloScale = 1f + sin(timePhase * twoPi) * 0.08f + sunBurst * 0.35f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(palette.sunMoonColor.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(celestialX, celestialY),
                radius = cRad * 2.5f * haloScale
            ),
            radius = cRad * 2.5f * haloScale,
            center = Offset(celestialX, celestialY)
        )
        drawCircle(
            color = palette.sunMoonColor,
            radius = cRad,
            center = Offset(celestialX, celestialY)
        )
        if (mood == WeatherMood.NIGHT_CLEAR || mood == WeatherMood.NIGHT_CLOUDY) {
            drawCircle(
                color = palette.skyTop,
                radius = cRad * 0.86f,
                center = Offset(celestialX + cRad * 0.38f, celestialY - cRad * 0.2f)
            )
        }

        // 3. Hot Air Balloon (Town Level 5 unlock!)
        if (townLevel >= 5 && !palette.isStormy) {
            val bx = w * (0.72f + sin(timePhase * twoPi) * 0.04f) + px * 0.4f
            val by = h * (0.28f + cos(timePhase * twoPi) * 0.03f) + py * 0.35f
            val br = minOf(w, h) * 0.055f
            drawCircle(Color(0xFFFF8F70), radius = br, center = Offset(bx, by))
            drawArc(Color(0xFFFFD166), startAngle = -60f, sweepAngle = 120f, useCenter = true, topLeft = Offset(bx - br, by - br), size = Size(br * 2, br * 2))
            drawRect(Color(0xFF8C624A), topLeft = Offset(bx - br * 0.3f, by + br * 1.15f), size = Size(br * 0.6f, br * 0.42f))
            drawLine(Color.White.copy(alpha = 0.6f), Offset(bx - br * 0.35f, by + br * 0.85f), Offset(bx - br * 0.25f, by + br * 1.15f), 1.5f)
            drawLine(Color.White.copy(alpha = 0.6f), Offset(bx + br * 0.35f, by + br * 0.85f), Offset(bx + br * 0.25f, by + br * 1.15f), 1.5f)
        }

        // 4. Layered 3D Minimalist Clouds
        if (mood != WeatherMood.SUNNY && mood != WeatherMood.NIGHT_CLEAR) {
            clouds.forEach { c ->
                if (c.respawnTimer <= 0f) {
                    val cx = c.xFrac * w + px * 0.5f
                    val cy = c.yFrac * h + py * 0.3f
                    val s = minOf(w, h) * 0.085f * c.scale
                    drawFluffyCloud(Offset(cx, cy), s, palette.cloudColor)
                }
            }
        }

        // 5. Floating Isometric Island & Mountains
        val cx = w * 0.5f + px * 0.9f
        val islandCenterY = h * 0.64f + py * 0.7f
        val islandRx = w * (if (interactive) 0.43f else 0.48f)
        val islandRy = h * (if (interactive) 0.14f else 0.16f)
        val cliffDepth = h * (if (interactive) 0.14f else 0.16f)

        // Floating shadow underneath island
        drawOval(
            color = Color.Black.copy(alpha = 0.18f),
            topLeft = Offset(cx - islandRx * 0.76f, islandCenterY + cliffDepth + h * 0.025f),
            size = Size(islandRx * 1.52f, islandRy * 0.55f)
        )

        // Distant faceted mountain ridge
        drawFacetedMountain(
            peakX = cx - islandRx * 0.35f - px * 0.25f,
            peakY = islandCenterY - h * 0.28f,
            baseY = islandCenterY + islandRy * 0.1f,
            halfWidth = islandRx * 0.42f,
            lightColor = palette.mountainFar,
            darkColor = palette.mountainNearDark,
            snowCap = palette.isSnowy
        )
        drawFacetedMountain(
            peakX = cx + islandRx * 0.32f - px * 0.2f,
            peakY = islandCenterY - h * 0.32f,
            baseY = islandCenterY + islandRy * 0.15f,
            halfWidth = islandRx * 0.46f,
            lightColor = palette.mountainNearLight,
            darkColor = palette.mountainNearDark,
            snowCap = palette.isSnowy
        )
        drawFacetedMountain(
            peakX = cx - islandRx * 0.02f - px * 0.18f,
            peakY = islandCenterY - h * 0.23f,
            baseY = islandCenterY + islandRy * 0.08f,
            halfWidth = islandRx * 0.36f,
            lightColor = palette.mountainNearLight.copy(alpha = 0.94f),
            darkColor = palette.mountainNearDark,
            snowCap = palette.isSnowy
        )

        // Isometric cliff slab (left shaded + right deeper shaded)
        val leftPt = Offset(cx - islandRx, islandCenterY)
        val rightPt = Offset(cx + islandRx, islandCenterY)
        val frontPt = Offset(cx, islandCenterY + islandRy)
        val backPt = Offset(cx, islandCenterY - islandRy * 0.85f)

        val leftCliff = Path().apply {
            moveTo(leftPt.x, leftPt.y)
            lineTo(frontPt.x, frontPt.y)
            lineTo(frontPt.x, frontPt.y + cliffDepth)
            lineTo(leftPt.x + islandRx * 0.08f, leftPt.y + cliffDepth * 0.72f)
            close()
        }
        drawPath(leftCliff, palette.cliffLeft)

        val rightCliff = Path().apply {
            moveTo(frontPt.x, frontPt.y)
            lineTo(rightPt.x, rightPt.y)
            lineTo(rightPt.x - islandRx * 0.08f, rightPt.y + cliffDepth * 0.72f)
            lineTo(frontPt.x, frontPt.y + cliffDepth)
            close()
        }
        drawPath(rightCliff, palette.cliffRight)

        // Isometric meadow diamond top surface
        val topSlab = Path().apply {
            moveTo(backPt.x, backPt.y)
            lineTo(rightPt.x, rightPt.y)
            lineTo(frontPt.x, frontPt.y)
            lineTo(leftPt.x, leftPt.y)
            close()
        }
        drawPath(
            topSlab,
            Brush.linearGradient(
                listOf(palette.terrainTopHighlight, palette.terrainTop),
                start = backPt,
                end = frontPt
            )
        )

        // Winding shimmering pond / stream on the right-front corner
        val pondCx = cx + islandRx * 0.24f
        val pondCy = islandCenterY + islandRy * 0.22f
        val pondRx = islandRx * 0.24f
        val pondRy = islandRy * 0.30f
        drawOval(
            color = palette.pondColor,
            topLeft = Offset(pondCx - pondRx, pondCy - pondRy),
            size = Size(pondRx * 2f, pondRy * 2f)
        )
        // Shimmer / rain ripple in pond
        val shimmer = (timePhase * 2f) % 1f
        if (palette.isRainy) {
            drawOval(
                color = Color.White.copy(alpha = (1f - shimmer) * 0.55f),
                topLeft = Offset(pondCx - pondRx * shimmer * 0.6f, pondCy - pondRy * shimmer * 0.5f),
                size = Size(pondRx * shimmer * 1.2f, pondRy * shimmer),
                style = Stroke(width = 1.6f)
            )
        } else {
            drawLine(
                Color.White.copy(alpha = 0.45f),
                start = Offset(pondCx - pondRx * 0.4f, pondCy - pondRy * 0.15f),
                end = Offset(pondCx + pondRx * 0.25f, pondCy - pondRy * 0.15f),
                strokeWidth = 2f,
                cap = StrokeCap.Round
            )
        }

        // 6. Cozy Minimalist 3D Houses + Chimneys + Smoke
        val houseScale = minOf(w, h) * (if (interactive) 0.088f else 0.092f)
        val housePositions = listOf(
            Triple(cx - islandRx * 0.36f, islandCenterY - islandRy * 0.05f, 1.0f),
            Triple(cx - islandRx * 0.08f, islandCenterY - islandRy * 0.22f, 1.15f),
            Triple(cx + islandRx * 0.18f, islandCenterY - islandRy * 0.18f, 0.92f),
            Triple(cx - islandRx * 0.16f, islandCenterY + islandRy * 0.20f, 0.85f)
        )
        val maxHouses = if (townLevel >= 2) 4 else 3
        for (i in 0 until maxHouses) {
            val (hx, hy, hs) = housePositions[i]
            val bounceOffset = -sin(houseBounce[i] * PI).toFloat() * houseScale * 0.35f
            val isLit = lightsLit[i] || palette.isDark
            drawIsometricHouse(
                baseCenter = Offset(hx, hy + bounceOffset),
                unit = houseScale * hs,
                wallLight = palette.houseWallLight,
                wallDark = palette.houseWallDark,
                roofColor = palette.roofColor,
                roofHighlight = palette.roofHighlight,
                windowColor = if (isLit) palette.windowGlow else Color(0xFF4C5B70),
                isLit = isLit && palette.isDark,
                smokePhase = (timePhase + i * 0.27f) % 1f
            )
        }

        // Level 2+: Glowing warm street lanterns
        if (townLevel >= 2) {
            val lPositions = listOf(
                Offset(cx - islandRx * 0.26f, islandCenterY + islandRy * 0.16f),
                Offset(cx + islandRx * 0.05f, islandCenterY + islandRy * 0.04f)
            )
            lPositions.forEach { lp ->
                drawLine(Color(0xFF2B313D), lp, Offset(lp.x, lp.y - houseScale * 0.6f), 2.5f)
                if (palette.isDark) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFFFFD166).copy(alpha = 0.7f), Color.Transparent),
                            center = Offset(lp.x, lp.y - houseScale * 0.62f),
                            radius = houseScale * 0.7f
                        ),
                        radius = houseScale * 0.7f,
                        center = Offset(lp.x, lp.y - houseScale * 0.62f)
                    )
                }
                drawCircle(Color(0xFFFFE599), radius = 3.2f, center = Offset(lp.x, lp.y - houseScale * 0.62f))
            }
        }

        // Level 3+: Rotating minimalist Windmill
        if (townLevel >= 3) {
            val wx = cx + islandRx * 0.42f
            val wy = islandCenterY - islandRy * 0.08f
            val wu = houseScale * 0.75f
            val tower = Path().apply {
                moveTo(wx - wu * 0.3f, wy)
                lineTo(wx + wu * 0.3f, wy)
                lineTo(wx + wu * 0.16f, wy - wu * 1.45f)
                lineTo(wx - wu * 0.16f, wy - wu * 1.45f)
                close()
            }
            drawPath(tower, palette.houseWallLight)
            val hub = Offset(wx, wy - wu * 1.32f)
            val rotAngle = timePhase * twoPi * 2f
            for (b in 0 until 4) {
                val a = rotAngle + b * (PI / 2.0).toFloat()
                val ex = hub.x + cos(a) * wu * 0.95f
                val ey = hub.y + sin(a) * wu * 0.95f
                drawLine(Color(0xFFF5EFE6), hub, Offset(ex, ey), strokeWidth = 3.2f, cap = StrokeCap.Round)
            }
            drawCircle(palette.roofColor, radius = 3.8f, center = hub)
        }

        // Level 4+: Cozy campfire near the pond
        if (townLevel >= 4) {
            val fx = cx + islandRx * 0.02f
            val fy = islandCenterY + islandRy * 0.36f
            val flicker = 0.85f + sin(timePhase * twoPi * 6f) * 0.15f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFF9800).copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(fx, fy - 4f),
                    radius = houseScale * 0.75f * flicker
                ),
                radius = houseScale * 0.75f * flicker,
                center = Offset(fx, fy - 4f)
            )
            drawCircle(Color(0xFFFF9F43), radius = 5f * flicker, center = Offset(fx, fy - 4f))
            drawCircle(Color(0xFFFFE57F), radius = 2.8f * flicker, center = Offset(fx, fy - 3f))
        }

        // 7. Swaying Minimalist Pine Trees
        val windSway = sin(timePhase * twoPi * 2f) * (windKmh.toFloat() * 0.08f).coerceIn(0.4f, 3.2f) +
            sin(treeShake * PI * 4).toFloat() * 5f * treeShake
        val treeSpots = listOf(
            Triple(cx - islandRx * 0.56f, islandCenterY - islandRy * 0.02f, 0.9f),
            Triple(cx - islandRx * 0.48f, islandCenterY + islandRy * 0.18f, 0.75f),
            Triple(cx + islandRx * 0.02f, islandCenterY - islandRy * 0.32f, 0.78f),
            Triple(cx + islandRx * 0.52f, islandCenterY + islandRy * 0.05f, 0.85f),
            Triple(cx - islandRx * 0.31f, islandCenterY + islandRy * 0.34f, 0.70f)
        )
        treeSpots.forEach { (tx, ty, ts) ->
            drawMinimalPine(
                base = Offset(tx, ty),
                size = houseScale * ts * 1.15f,
                lightColor = palette.treeLight,
                darkColor = palette.treeDark,
                snowTop = palette.isSnowy,
                swayPx = windSway
            )
        }

        // 8. Fog ribbons
        if (palette.isFoggy) {
            for (r in 0..2) {
                val ry = h * (0.44f + r * 0.10f)
                val rxShift = sin(timePhase * twoPi + r * 1.6f) * w * 0.08f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.24f),
                    topLeft = Offset(w * 0.05f + rxShift, ry),
                    size = Size(w * 0.9f, h * 0.045f),
                    cornerRadius = CornerRadius(40f, 40f)
                )
            }
        }

        // 9. Live Weather Precipitation (Rain / Snow / Fireflies)
        if (palette.isRainy) {
            val dropColor = if (palette.isStormy) Color(0xFFAAD2F5).copy(alpha = 0.72f) else Color(0xFFC5E3FF).copy(alpha = 0.65f)
            precipSeeds.forEach { (sx, sy, speed) ->
                val yPos = ((sy + timePhase * 5.2f * speed) % 1.0f) * h
                val xPos = ((sx - timePhase * 1.4f * speed + 2f) % 1.0f) * w
                drawLine(
                    color = dropColor,
                    start = Offset(xPos, yPos),
                    end = Offset(xPos - 7f, yPos + 18f * speed),
                    strokeWidth = if (interactive) 2.2f else 1.5f,
                    cap = StrokeCap.Round
                )
            }
        } else if (palette.isSnowy) {
            precipSeeds.forEach { (sx, sy, speed) ->
                val yPos = ((sy + timePhase * 1.4f * speed) % 1.0f) * h
                val xPos = ((sx + sin(timePhase * twoPi + sy * 8f) * 0.025f + 1f) % 1.0f) * w
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = (2.2f + speed * 2.0f) * (if (interactive) 1.15f else 0.75f),
                    center = Offset(xPos, yPos)
                )
            }
        } else if (palette.isDark) {
            // Drifting golden fireflies at clear night
            for (f in 0 until 8) {
                val fx = cx + cos(timePhase * twoPi + f * 1.1f) * islandRx * (0.3f + (f % 3) * 0.16f)
                val fy = islandCenterY + sin(timePhase * twoPi * 1.3f + f * 2.1f) * islandRy * 0.9f
                val alpha = 0.3f + 0.7f * ((sin(timePhase * twoPi * 3f + f) + 1f) / 2f)
                drawCircle(
                    color = Color(0xFFFFE57F).copy(alpha = alpha),
                    radius = if (interactive) 3.6f else 2.2f,
                    center = Offset(fx, fy)
                )
            }
        }

        // 10. Dramatic Lightning Flash
        if (lightningFlash > 0.1f) {
            drawRect(color = Color.White.copy(alpha = lightningFlash * 0.42f))
            val bolt = Path().apply {
                val bx = w * 0.62f
                moveTo(bx, h * 0.14f)
                lineTo(bx - 18f, h * 0.30f)
                lineTo(bx + 8f, h * 0.32f)
                lineTo(bx - 16f, h * 0.50f)
            }
            drawPath(bolt, Color(0xFFFFF8B0).copy(alpha = lightningFlash), style = Stroke(width = 4.5f, cap = StrokeCap.Round))
        }

        // 11. Interactive Collectible Weather Orbs (Mini-game!)
        if (interactive) {
            orbs.forEach { orb ->
                val ox = orb.xFrac * w
                val oy = (orb.yFrac + sin(timePhase * twoPi * 2f + orb.phase) * 0.02f) * h
                val oColor = when (mood) {
                    WeatherMood.RAIN, WeatherMood.STORM -> Color(0xFF7BE8FF)
                    WeatherMood.SNOW -> Color(0xFFE3F7FF)
                    WeatherMood.NIGHT_CLEAR, WeatherMood.NIGHT_CLOUDY -> Color(0xFF6EF7D2)
                    else -> Color(0xFFFFE066)
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(oColor.copy(alpha = 0.65f), Color.Transparent),
                        center = Offset(ox, oy),
                        radius = 28f
                    ),
                    radius = 28f,
                    center = Offset(ox, oy)
                )
                drawCircle(color = oColor, radius = 11f, center = Offset(ox, oy))
                drawCircle(color = Color.White.copy(alpha = 0.9f), radius = 4f, center = Offset(ox - 3f, oy - 3f))
            }
        }

        // 12. Burst Particles
        particles.forEach { p ->
            drawCircle(
                color = p.color.copy(alpha = p.life.coerceIn(0f, 1f)),
                radius = p.radius * p.life,
                center = Offset(p.x * w, p.y * h)
            )
        }
    }
}

private fun DrawScope.drawFluffyCloud(center: Offset, size: Float, color: Color) {
    drawRoundRect(
        color = color.copy(alpha = 0.92f),
        topLeft = Offset(center.x - size * 1.4f, center.y - size * 0.25f),
        size = Size(size * 2.8f, size * 0.85f),
        cornerRadius = CornerRadius(size, size)
    )
    drawCircle(color = color, radius = size * 0.62f, center = Offset(center.x - size * 0.5f, center.y - size * 0.35f))
    drawCircle(color = color, radius = size * 0.78f, center = Offset(center.x + size * 0.1f, center.y - size * 0.52f))
    drawCircle(color = color, radius = size * 0.54f, center = Offset(center.x + size * 0.75f, center.y - size * 0.28f))
}

private fun DrawScope.drawFacetedMountain(
    peakX: Float,
    peakY: Float,
    baseY: Float,
    halfWidth: Float,
    lightColor: Color,
    darkColor: Color,
    snowCap: Boolean
) {
    val leftFace = Path().apply {
        moveTo(peakX, peakY)
        lineTo(peakX - halfWidth, baseY)
        lineTo(peakX + halfWidth * 0.08f, baseY)
        close()
    }
    val rightFace = Path().apply {
        moveTo(peakX, peakY)
        lineTo(peakX + halfWidth * 0.08f, baseY)
        lineTo(peakX + halfWidth, baseY)
        close()
    }
    drawPath(leftFace, lightColor)
    drawPath(rightFace, darkColor)

    if (snowCap) {
        val capY = peakY + (baseY - peakY) * 0.32f
        val capW = halfWidth * 0.32f
        val capLeft = Path().apply {
            moveTo(peakX, peakY)
            lineTo(peakX - capW, capY)
            lineTo(peakX + capW * 0.08f, capY - (baseY - peakY) * 0.03f)
            close()
        }
        val capRight = Path().apply {
            moveTo(peakX, peakY)
            lineTo(peakX + capW * 0.08f, capY - (baseY - peakY) * 0.03f)
            lineTo(peakX + capW, capY)
            close()
        }
        drawPath(capLeft, Color(0xFFF7FAFF))
        drawPath(capRight, Color(0xFFD0DFEE))
    }
}

private fun DrawScope.drawIsometricHouse(
    baseCenter: Offset,
    unit: Float,
    wallLight: Color,
    wallDark: Color,
    roofColor: Color,
    roofHighlight: Color,
    windowColor: Color,
    isLit: Boolean,
    smokePhase: Float
) {
    val w = unit * 0.85f
    val wallH = unit * 0.72f
    val roofH = unit * 0.62f

    // Ground soft shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.16f),
        topLeft = Offset(baseCenter.x - w * 1.1f, baseCenter.y - unit * 0.14f),
        size = Size(w * 2.2f, unit * 0.36f)
    )

    // Left sunlit wall
    val leftWall = Path().apply {
        moveTo(baseCenter.x - w, baseCenter.y - unit * 0.18f)
        lineTo(baseCenter.x, baseCenter.y)
        lineTo(baseCenter.x, baseCenter.y - wallH)
        lineTo(baseCenter.x - w, baseCenter.y - wallH - unit * 0.18f)
        close()
    }
    drawPath(leftWall, wallLight)

    // Right shaded wall
    val rightWall = Path().apply {
        moveTo(baseCenter.x, baseCenter.y)
        lineTo(baseCenter.x + w, baseCenter.y - unit * 0.18f)
        lineTo(baseCenter.x + w, baseCenter.y - wallH - unit * 0.18f)
        lineTo(baseCenter.x, baseCenter.y - wallH)
        close()
    }
    drawPath(rightWall, wallDark)

    // Chimney
    val chX = baseCenter.x + w * 0.42f
    val chTopY = baseCenter.y - wallH - roofH - unit * 0.1f
    drawRect(
        color = wallDark,
        topLeft = Offset(chX - unit * 0.12f, chTopY),
        size = Size(unit * 0.24f, unit * 0.45f)
    )

    // Animated curling chimney smoke puffs
    for (s in 0..2) {
        val sp = (smokePhase + s * 0.33f) % 1f
        val sx = chX + sin(sp * PI.toFloat() * 2f) * unit * 0.18f + sp * unit * 0.22f
        val sy = chTopY - sp * unit * 0.95f
        drawCircle(
            color = Color.White.copy(alpha = (1f - sp) * 0.45f),
            radius = unit * (0.09f + sp * 0.16f),
            center = Offset(sx, sy)
        )
    }

    // Left roof slope
    val roofLeft = Path().apply {
        moveTo(baseCenter.x, baseCenter.y - wallH - roofH)
        lineTo(baseCenter.x - w * 1.15f, baseCenter.y - wallH - unit * 0.12f)
        lineTo(baseCenter.x, baseCenter.y - wallH + unit * 0.06f)
        close()
    }
    drawPath(roofLeft, roofHighlight)

    // Right roof slope
    val roofRight = Path().apply {
        moveTo(baseCenter.x, baseCenter.y - wallH - roofH)
        lineTo(baseCenter.x, baseCenter.y - wallH + unit * 0.06f)
        lineTo(baseCenter.x + w * 1.15f, baseCenter.y - wallH - unit * 0.12f)
        close()
    }
    drawPath(roofRight, roofColor)

    // Door
    drawRect(
        color = roofColor.copy(alpha = 0.85f),
        topLeft = Offset(baseCenter.x + w * 0.22f, baseCenter.y - unit * 0.44f),
        size = Size(unit * 0.22f, unit * 0.32f)
    )

    // Glowing windows
    val winPos = Offset(baseCenter.x - w * 0.48f, baseCenter.y - wallH * 0.56f)
    if (isLit) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(windowColor.copy(alpha = 0.55f), Color.Transparent),
                center = winPos,
                radius = unit * 0.45f
            ),
            radius = unit * 0.45f,
            center = winPos
        )
    }
    drawRoundRect(
        color = windowColor,
        topLeft = Offset(winPos.x - unit * 0.14f, winPos.y - unit * 0.14f),
        size = Size(unit * 0.28f, unit * 0.26f),
        cornerRadius = CornerRadius(3f, 3f)
    )
}

private fun DrawScope.drawMinimalPine(
    base: Offset,
    size: Float,
    lightColor: Color,
    darkColor: Color,
    snowTop: Boolean,
    swayPx: Float
) {
    // Trunk
    drawRect(
        color = Color(0xFF5C4638),
        topLeft = Offset(base.x - size * 0.07f, base.y - size * 0.2f),
        size = Size(size * 0.14f, size * 0.22f)
    )
    // Layered triangle cone (left light / right dark for 3D look)
    val tip = Offset(base.x + swayPx, base.y - size * 0.98f)
    val leftPath = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(base.x - size * 0.36f, base.y - size * 0.16f)
        lineTo(base.x, base.y - size * 0.12f)
        close()
    }
    val rightPath = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(base.x, base.y - size * 0.12f)
        lineTo(base.x + size * 0.36f, base.y - size * 0.16f)
        close()
    }
    drawPath(leftPath, lightColor)
    drawPath(rightPath, darkColor)
    if (snowTop) {
        val snowTip = Path().apply {
            moveTo(tip.x, tip.y)
            lineTo(base.x - size * 0.16f + swayPx * 0.4f, base.y - size * 0.56f)
            lineTo(base.x + size * 0.16f + swayPx * 0.4f, base.y - size * 0.56f)
            close()
        }
        drawPath(snowTip, Color.White.copy(alpha = 0.92f))
    }
}
