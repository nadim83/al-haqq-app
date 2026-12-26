package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.location.LocationManager
import android.view.Display
import android.view.Surface
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AlHaqqDatabase
import com.example.data.CachedResearchEntity
import com.example.data.islamic.CityCoord
import com.example.data.islamic.IslamicToolsDatasets
import com.example.data.prayer.PrayerTimesRepository
import com.example.data.prayer.PrayerTimesResult
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun PrayerQiblaScreen(
    onBack: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember { AlHaqqDatabase.getInstance(context).alHaqqDao() }
    val cities = IslamicToolsDatasets.presetCities

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCity by remember { mutableStateOf<CityCoord?>(cities.first()) }
    var activeLat by remember { mutableStateOf(cities.first().lat) }
    var activeLon by remember { mutableStateOf(cities.first().lon) }
    var activeLocationLabel by remember { mutableStateOf("${cities.first().nameBn}, ${cities.first().countryBn}") }

    var timings by remember { mutableStateOf<PrayerTimesResult?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    @SuppressLint("MissingPermission")
    fun useLastKnownLocation() {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: run {
            onToast("লোকেশন সার্ভিস পাওয়া যায়নি")
            return
        }
        val loc = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }

        if (loc != null) {
            selectedCity = null
            activeLat = loc.latitude
            activeLon = loc.longitude
            activeLocationLabel = "আপনার বর্তমান অবস্থান (GPS)"
            onToast("GPS অবস্থান আপডেট হয়েছে")
        } else {
            onToast("সর্বশেষ GPS অবস্থান পাওয়া যায়নি; শহর তালিকা থেকে নির্বাচন করুন")
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            useLastKnownLocation()
        } else {
            onToast("লোকেশন অনুমতি না দেওয়ায় নির্বাচিত শহরের সময় দেখানো হচ্ছে")
        }
    }

    fun requestGpsOrLoad() {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            useLastKnownLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    fun loadTimings(forceRefresh: Boolean = false) {
        scope.launch {
            isLoading = true
            errorMsg = null
            val dateKey = PrayerTimesRepository.todayKey()
            val cacheKey = "PRAYER_${String.format("%.2f", activeLat)}_${String.format("%.2f", activeLon)}_$dateKey"
            if (!forceRefresh) {
                val cached = dao.getCachedResearch(cacheKey)
                if (!cached.isNullOrBlank()) {
                    val parsed = PrayerTimesRepository.parseTimingsJson(cached)
                    if (parsed != null) {
                        timings = parsed
                        isLoading = false
                        return@launch
                    }
                }
            }
            val raw = PrayerTimesRepository.fetchTimingsJson(activeLat, activeLon, dateKey)
            if (!raw.isNullOrBlank()) {
                val parsed = PrayerTimesRepository.parseTimingsJson(raw)
                if (parsed != null) {
                    dao.putCachedResearch(CachedResearchEntity(cacheKey, raw))
                    timings = parsed
                    isLoading = false
                    return@launch
                }
            }
            errorMsg = "নামাযের সময়সূচি লোড করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।"
            isLoading = false
        }
    }

    LaunchedEffect(activeLat, activeLon) { loadTimings(false) }

    BackHandler { onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 780.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("prayer_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(Modifier.weight(1f)) {
                Text("নামায ও কিবলা কম্পাস", style = MaterialTheme.typography.headlineSmall)
                Text(activeLocationLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = { requestGpsOrLoad() }, modifier = Modifier.testTag("prayer_gps_button")) {
                Icon(Icons.Rounded.MyLocation, contentDescription = "GPS অবস্থান ব্যবহার করুন", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = { loadTimings(true) }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "রিফ্রেশ করুন")
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(cities, key = { it.id }) { city ->
                FilterChip(
                    selected = selectedCity?.id == city.id,
                    onClick = {
                        selectedCity = city
                        activeLat = city.lat
                        activeLon = city.lon
                        activeLocationLabel = "${city.nameBn}, ${city.countryBn}"
                    },
                    label = { Text(city.nameBn) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("নামায ও সেহরি-ইফতার", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("কিবলা কম্পাস", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
        }

        if (selectedTab == 0) {
            PrayerTimesTab(
                timings = timings,
                isLoading = isLoading,
                errorMsg = errorMsg,
                onRetry = { loadTimings(true) }
            )
        } else {
            QiblaCompassTab(
                lat = activeLat,
                lon = activeLon,
                locationLabel = activeLocationLabel
            )
        }
    }
}

@Composable
private fun PrayerTimesTab(
    timings: PrayerTimesResult?,
    isLoading: Boolean,
    errorMsg: String?,
    onRetry: () -> Unit
) {
    when {
        isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        errorMsg != null || timings == null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(errorMsg ?: "তথ্য পাওয়া যায়নি", textAlign = TextAlign.Center)
                Button(onClick = onRetry) { Text("আবার চেষ্টা করুন") }
            }
        }
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(timings.hijriDate.ifBlank { "আজকের হিজরী তারিখ" }, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(timings.gregorianDate, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("সেহরির শেষ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(timings.fajr, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("ইফতার (মাগরিব)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(timings.maghrib, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            val rows = listOf(
                "ফজর (Fajr)" to timings.fajr,
                "সূর্যোদয় (Sunrise)" to timings.sunrise,
                "যোহর (Dhuhr)" to timings.dhuhr,
                "আসর (Asr)" to timings.asr,
                "মাগরিব (Maghrib)" to timings.maghrib,
                "এশা (Isha)" to timings.isha
            )
            items(rows) { (name, time) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = time,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item {
                Text(
                    text = "উৎস: Aladhan API (করাচি মেথড • ১)। স্থানীয় মসজিদের জামাতের সময়ের সাথে সামান্য পার্থক্য হতে পারে।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun QiblaCompassTab(
    lat: Double,
    lon: Double,
    locationLabel: String
) {
    val context = LocalContext.current
    val qiblaBearing = remember(lat, lon) { PrayerTimesRepository.calculateQiblaBearing(lat, lon) }
    val distanceKm = remember(lat, lon) { PrayerTimesRepository.calculateDistanceToKaabaKm(lat, lon) }

    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null || (rotSensor == null && (accelSensor == null || magSensor == null))) {
            sensorAvailable = false
            return@DisposableEffect onDispose {}
        }

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rMat = FloatArray(9)
        val remappedMat = FloatArray(9)
        val orientation = FloatArray(3)

        fun applyDisplayRemap() {
            val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
            when (rotation) {
                Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(rMat, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, remappedMat)
                Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(rMat, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, remappedMat)
                Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(rMat, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, remappedMat)
                else -> System.arraycopy(rMat, 0, remappedMat, 0, 9)
            }
            SensorManager.getOrientation(remappedMat, orientation)
            val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
            deviceAzimuth = deg
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rMat, event.values)
                        applyDisplayRemap()
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        if (SensorManager.getRotationMatrix(rMat, null, gravity, geomagnetic)) {
                            applyDisplayRemap()
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        if (SensorManager.getRotationMatrix(rMat, null, gravity, geomagnetic)) {
                            applyDisplayRemap()
                        }
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (rotSensor != null) {
            sensorManager.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }

        onDispose { sensorManager.unregisterListener(listener) }
    }

    val diff = remember(qiblaBearing, deviceAzimuth) {
        val raw = (qiblaBearing - deviceAzimuth + 360f) % 360f
        if (raw > 180f) raw - 360f else raw
    }
    val aligned = abs(diff) <= 8f
    val animatedDialAngle by animateFloatAsState(targetValue = -deviceAzimuth, label = "dial_angle")
    val animatedQiblaNeedle by animateFloatAsState(targetValue = qiblaBearing - deviceAzimuth, label = "qibla_needle")

    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val emeraldGreen = Color(0xFF34D399)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (aligned) emeraldGreen.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, if (aligned) emeraldGreen else primaryColor.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (aligned && sensorAvailable) "আপনি এখন কিবলামুখী!" else "কিবলার দিক: ${qiblaBearing.roundToInt()}° উত্তর থেকে",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (aligned && sensorAvailable) emeraldGreen else primaryColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$locationLabel • কাবা শরীফ থেকে প্রায় $distanceKm কিমি",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension * 0.45f

                drawCircle(
                    color = primaryColor.copy(alpha = 0.28f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 4.dp.toPx())
                )
                drawCircle(
                    color = primaryColor.copy(alpha = 0.08f),
                    radius = radius * 0.88f,
                    center = center
                )

                // Rotating degree ticks
                rotate(degrees = animatedDialAngle, pivot = center) {
                    for (deg in 0 until 360 step 15) {
                        val rad = Math.toRadians(deg.toDouble() - 90.0)
                        val isCardinal = deg % 90 == 0
                        val tickInner = if (isCardinal) radius * 0.84f else radius * 0.90f
                        val start = Offset(
                            center.x + (tickInner * cos(rad)).toFloat(),
                            center.y + (tickInner * sin(rad)).toFloat()
                        )
                        val end = Offset(
                            center.x + (radius * cos(rad)).toFloat(),
                            center.y + (radius * sin(rad)).toFloat()
                        )
                        drawLine(
                            color = if (deg == 0) Color(0xFFEF4444) else primaryColor.copy(alpha = if (isCardinal) 0.9f else 0.4f),
                            start = start,
                            end = end,
                            strokeWidth = if (isCardinal) 4.dp.toPx() else 2.dp.toPx()
                        )
                    }
                }

                // Qibla pointer arrow
                rotate(degrees = animatedQiblaNeedle, pivot = center) {
                    val path = Path().apply {
                        moveTo(center.x, center.y - radius * 0.78f)
                        lineTo(center.x - 16.dp.toPx(), center.y)
                        lineTo(center.x + 16.dp.toPx(), center.y)
                        close()
                    }
                    drawPath(path = path, color = if (aligned) emeraldGreen else primaryColor)
                    drawCircle(color = onSurface, radius = 8.dp.toPx(), center = center)
                }
            }
            Text(
                text = "N ↑",
                color = Color(0xFFEF4444),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp)
            )
        }

        if (!sensorAvailable) {
            Text(
                text = "এই ডিভাইসে কম্পাস সেন্সর নেই। উপরোক্ত ডিগ্রি অনুযায়ী উত্তর দিক থেকে ${qiblaBearing.roundToInt()}° কোণে কিবলা নির্ধারণ করুন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        } else {
            Text(
                text = "ফোনটি সমতল রাখুন এবং সোনালী তীরটি উপরের দিকে আনুন। ধাতব বস্তু বা চুম্বক থেকে দূরে রাখুন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
