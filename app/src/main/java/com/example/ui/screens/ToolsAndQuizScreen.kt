package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.IslamicLearningSeed
import com.example.model.PrayerSchedule
import com.example.model.QuizScore
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.IslamicGreenDark
import com.example.ui.theme.IslamicGreenPrimary
import com.example.util.AzanAlarmScheduler
import com.example.util.QiblaCompassSensor
import com.example.util.QiblaMath
import com.google.android.gms.location.LocationServices
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun ToolsAndQuizScreen(
    initialSubTab: Int,
    prayerSchedule: PrayerSchedule,
    azanAlertsEnabled: Boolean,
    quizPoints: Long,
    quizScores: List<QuizScore>,
    onRefreshLocation: (Double, Double, String) -> Unit,
    onToggleAzanAlerts: (Boolean) -> Unit,
    onSaveQuizScore: (category: String, correct: Int, total: Int) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var selectedTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab.coerceIn(0, 2)) }
    val tabs = listOf("নামাজের সময়", "কিবলা কম্পাস", "ইসলামিক কুইজ")

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal) }
                )
            }
        }

        when (selectedTab) {
            0 -> PrayerTimesTab(
                schedule = prayerSchedule,
                azanAlertsEnabled = azanAlertsEnabled,
                onRefreshLocation = onRefreshLocation,
                onToggleAzanAlerts = onToggleAzanAlerts,
                onShowMessage = onShowMessage
            )
            1 -> QiblaCompassTab(schedule = prayerSchedule)
            2 -> IslamicQuizTab(
                totalPoints = quizPoints,
                pastScores = quizScores,
                onSaveScore = onSaveQuizScore
            )
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun PrayerTimesTab(
    schedule: PrayerSchedule,
    azanAlertsEnabled: Boolean,
    onRefreshLocation: (Double, Double, String) -> Unit,
    onToggleAzanAlerts: (Boolean) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val fusedClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val fetchGps = {
        fusedClient.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                onRefreshLocation(loc.latitude, loc.longitude, "বর্তমান অবস্থান (${"%.2f".format(loc.latitude)}, ${"%.2f".format(loc.longitude)})")
                onShowMessage("অবস্থান অনুযায়ী সময়সূচি আপডেট হয়েছে")
            } else {
                onRefreshLocation(23.8103, 90.4125, "ঢাকা, বাংলাদেশ")
                onShowMessage("জিপিএস পাওয়া যায়নি, ঢাকার সময়সূচি দেখানো হচ্ছে")
            }
        }.addOnFailureListener {
            onRefreshLocation(23.8103, 90.4125, "ঢাকা, বাংলাদেশ")
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) fetchGps() else onShowMessage("লোকেশন অনুমতি ছাড়া ঢাকার সময়সূচি ব্যবহৃত হচ্ছে")
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleAzanAlerts(true)
            AzanAlarmScheduler.scheduleAll(context, schedule)
            onShowMessage("আজানের সময় নোটিফিকেশন চালু হয়েছে")
        } else {
            onToggleAzanAlerts(false)
            onShowMessage("নোটিফিকেশন অনুমতি দেওয়া হয়নি")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 115.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = IslamicGreenPrimary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = ChampagneGoldBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(schedule.locationLabel, color = Color.White, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            if (hasFine || hasCoarse) fetchGps()
                            else locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
                        }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "অবস্থান আপডেট", tint = ChampagneGoldBright)
                        }
                    }
                    Text(schedule.hijriDateBn, color = ChampagneGoldBright, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Text("${schedule.dateText} • ${schedule.sourceLabel}", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("পরবর্তী নামাজ", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium)
                                Text(schedule.nextPrayerNameBn, color = Color.White, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                            }
                            Text(schedule.nextPrayerTime, color = ChampagneGoldBright, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick City Selector for instant live Aladhan Prayer Times & Qibla Bearing
        item {
            val presetCities = listOf(
                Triple("ঢাকা", 23.8103, 90.4125),
                Triple("চট্টগ্রাম", 22.3569, 91.7832),
                Triple("সিলেট", 24.8949, 91.8687),
                Triple("রাজশাহী", 24.3745, 88.6042),
                Triple("খুলনা", 22.8456, 89.5403),
                Triple("বরিশাল", 22.7010, 90.3535),
                Triple("মক্কা", 21.4225, 39.8262),
                Triple("মদিনা", 24.4672, 39.6112)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(presetCities) { (cityBn, lat, lng) ->
                    val label = if (cityBn == "মক্কা" || cityBn == "মদিনা") "$cityBn, সৌদি আরব" else "$cityBn, বাংলাদেশ"
                    FilterChip(
                        selected = schedule.locationLabel.startsWith(cityBn),
                        onClick = {
                            onRefreshLocation(lat, lng, label)
                            onShowMessage("$cityBn-এর সময়সূচি আপডেট হয়েছে")
                        },
                        label = { Text(cityBn) }
                    )
                }
            }
        }

        // Ramadan Sehri & Iftar Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("রমজান সেহরি শেষ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(schedule.sehriEnd, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = IslamicGreenPrimary)
                    }
                    Box(modifier = Modifier.width(1.dp).height(44.dp).background(ChampagneGold.copy(alpha = 0.5f)))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ইফতারের সময়", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(schedule.iftar, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = IslamicGreenPrimary)
                    }
                }
            }
        }

        val timings = listOf(
            "ফজর (Fajr)" to schedule.fajr,
            "সূর্যোদয় (Sunrise)" to schedule.sunrise,
            "যোহর (Dhuhr)" to schedule.dhuhr,
            "আসর (Asr)" to schedule.asr,
            "মাগরিব (Maghrib)" to schedule.maghrib,
            "এশা (Isha)" to schedule.isha
        )
        items(timings) { (name, time) ->
            val isNext = name.startsWith(schedule.nextPrayerNameBn)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isNext) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(if (isNext) 1.5.dp else 1.dp, if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium))
                    Text(time, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Azan Notification Controls
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = ChampagneGold)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("আজানের সময় নোটিফিকেশন", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("প্রতিটি ওয়াক্তে অ্যালার্ট পান", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = azanAlertsEnabled,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onToggleAzanAlerts(true)
                                        AzanAlarmScheduler.scheduleAll(context, schedule)
                                        onShowMessage("আজানের অ্যালার্ট নির্ধারিত হয়েছে")
                                    }
                                } else {
                                    onToggleAzanAlerts(false)
                                    AzanAlarmScheduler.cancelAll(context)
                                    onShowMessage("আজানের অ্যালার্ট বন্ধ হয়েছে")
                                }
                            }
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                AzanAlarmScheduler.showImmediateTestNotification(context, schedule.nextPrayerNameBn, schedule.nextPrayerTime)
                                onShowMessage("টেস্ট আজান নোটিফিকেশন পাঠানো হয়েছে")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("টেস্ট আজান নোটিফিকেশন পাঠান")
                    }
                }
            }
        }
    }
}

@Composable
private fun QiblaCompassTab(schedule: PrayerSchedule) {
    val context = LocalContext.current
    var azimuth by remember { mutableFloatStateOf(0f) }
    val qiblaBearing = remember(schedule.latitude, schedule.longitude) {
        QiblaMath.qiblaBearingDegrees(schedule.latitude, schedule.longitude).toFloat()
    }
    var hasSensor by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sensor = QiblaCompassSensor(context) { deg -> azimuth = deg }
        hasSensor = sensor.hasHardwareCompass
        if (hasSensor) sensor.start()
        onDispose { sensor.stop() }
    }

    val diffToQibla = ((qiblaBearing - azimuth + 540f) % 360f) - 180f
    val aligned = abs(diffToQibla) <= 8f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("কিবলা কম্পাস", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
        Text(schedule.locationLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        Surface(
            shape = RoundedCornerShape(100.dp),
            color = if (aligned) IslamicGreenPrimary else MaterialTheme.colorScheme.secondaryContainer
        ) {
            Text(
                text = if (aligned) "আপনি কিবলামুখী আছেন!" else "কিবলার দিক: ${qiblaBearing.roundToInt()}° (উত্তর থেকে)",
                style = MaterialTheme.typography.labelLarge,
                color = if (aligned) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        Spacer(Modifier.height(28.dp))

        Box(modifier = Modifier.size(280.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)

                drawCircle(
                    brush = Brush.radialGradient(listOf(IslamicGreenPrimary.copy(alpha = 0.08f), IslamicGreenDark.copy(alpha = 0.22f))),
                    radius = r,
                    center = center
                )
                drawCircle(color = ChampagneGold, radius = r - 6.dp.toPx(), center = center, style = Stroke(width = 4.dp.toPx()))
                drawCircle(color = IslamicGreenPrimary.copy(alpha = 0.35f), radius = r - 24.dp.toPx(), center = center, style = Stroke(width = 1.5.dp.toPx()))

                rotate(-azimuth, pivot = center) {
                    for (deg in 0 until 360 step 15) {
                        val isMajor = deg % 90 == 0
                        rotate(deg.toFloat(), pivot = center) {
                            drawLine(
                                color = if (deg == 0) Color(0xFFD32F2F) else ChampagneGold,
                                start = Offset(center.x, 16.dp.toPx()),
                                end = Offset(center.x, if (isMajor) 36.dp.toPx() else 26.dp.toPx()),
                                strokeWidth = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx()
                            )
                        }
                    }

                    // Qibla Needle pointing toward Kaaba
                    rotate(qiblaBearing, pivot = center) {
                        val needle = Path().apply {
                            moveTo(center.x, center.y - r + 40.dp.toPx())
                            lineTo(center.x - 14.dp.toPx(), center.y + 8.dp.toPx())
                            lineTo(center.x + 14.dp.toPx(), center.y + 8.dp.toPx())
                            close()
                        }
                        drawPath(needle, color = if (aligned) IslamicGreenPrimary else ChampagneGold)
                    }
                }
                drawCircle(color = IslamicGreenDark, radius = 10.dp.toPx(), center = center)
                drawCircle(color = ChampagneGoldBright, radius = 5.dp.toPx(), center = center)
            }
        }

        Spacer(Modifier.height(22.dp))
        Text(
            text = if (hasSensor) "ফোনটি সমতল রেখে সোনালি তীরটি উপরের দিকে আনুন। বর্তমান দিক: ${azimuth.roundToInt()}°"
            else "এই ডিভাইসে ম্যাগনেটোমিটার সেন্সর নেই। গণনাকৃত কিবলা দিক: ${qiblaBearing.roundToInt()}°",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(80.dp))
    }
}

@Composable
private fun IslamicQuizTab(
    totalPoints: Long,
    pastScores: List<QuizScore>,
    onSaveScore: (category: String, correct: Int, total: Int) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("সব বিষয়") }
    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }
    var finished by remember { mutableStateOf(false) }

    val questions = remember(selectedCategory) {
        if (selectedCategory == "সব বিষয়") IslamicLearningSeed.quizQuestions
        else IslamicLearningSeed.quizQuestions.filter { it.categoryBn == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 115.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = IslamicGreenPrimary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = CircleShape, color = ChampagneGoldBright.copy(alpha = 0.25f), modifier = Modifier.size(48.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ChampagneGoldBright)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("মোট কুইজ পয়েন্ট", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
                        Text("$totalPoints পয়েন্ট", color = ChampagneGoldBright, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                    }
                    Text("${pastScores.size} বার খেলা হয়েছে", color = Color.White, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IslamicLearningSeed.quizCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            selectedCategory = cat
                            currentIndex = 0
                            correctCount = 0
                            selectedAnswer = null
                            finished = false
                        },
                        label = { Text(cat) }
                    )
                }
            }
        }

        if (finished) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, ChampagneGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = IslamicGreenPrimary, modifier = Modifier.size(56.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("মাশাআল্লাহ! কুইজ সম্পন্ন হয়েছে", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                        Text("সঠিক উত্তর: $correctCount / ${questions.size} (+${correctCount * 10} পয়েন্ট)", style = MaterialTheme.typography.titleMedium, color = IslamicGreenPrimary)
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = {
                            currentIndex = 0
                            correctCount = 0
                            selectedAnswer = null
                            finished = false
                        }) {
                            Text("আবার খেলুন")
                        }
                    }
                }
            }
        } else if (questions.isNotEmpty()) {
            val q = questions[currentIndex.coerceIn(0, questions.lastIndex)]
            item {
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = ChampagneGold
                )
            }
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("প্রশ্ন ${currentIndex + 1} / ${questions.size} • ${q.categoryBn}", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                        Text(q.questionBn, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                        Spacer(Modifier.height(4.dp))
                        q.optionsBn.forEachIndexed { idx, opt ->
                            val isChosen = selectedAnswer == idx
                            val isCorrect = idx == q.correctIndex
                            val bg = when {
                                selectedAnswer == null -> MaterialTheme.colorScheme.surfaceContainerLow
                                isCorrect -> Color(0xFFD5EDE1)
                                isChosen -> Color(0xFFFFDAD6)
                                else -> MaterialTheme.colorScheme.surfaceContainerLow
                            }
                            val borderColor = when {
                                selectedAnswer == null -> MaterialTheme.colorScheme.outlineVariant
                                isCorrect -> IslamicGreenPrimary
                                isChosen -> Color(0xFFBA1A1A)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bg,
                                border = BorderStroke(1.5.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = selectedAnswer == null) {
                                        selectedAnswer = idx
                                        if (idx == q.correctIndex) correctCount++
                                    }
                            ) {
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (isChosen || (selectedAnswer != null && isCorrect)) FontWeight.Bold else FontWeight.Normal),
                                    color = if (selectedAnswer != null && (isCorrect || isChosen)) Color(0xFF102018) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                )
                            }
                        }

                        if (selectedAnswer != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = q.explanationBn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Button(
                                onClick = {
                                    if (currentIndex >= questions.lastIndex) {
                                        finished = true
                                        onSaveScore(selectedCategory, correctCount, questions.size)
                                    } else {
                                        currentIndex++
                                        selectedAnswer = null
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = IslamicGreenPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("quiz_next_btn")
                            ) {
                                Text(if (currentIndex >= questions.lastIndex) "ফলাফল দেখুন" else "পরবর্তী প্রশ্ন")
                            }
                        }
                    }
                }
            }
        }
    }
}
