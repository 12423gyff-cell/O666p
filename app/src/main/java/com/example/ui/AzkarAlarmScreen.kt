package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alarm.AlarmItem
import com.example.alarm.AlarmSoundType
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AzkarAlarmScreen(
    state: MainAppState,
    onBack: () -> Unit,
    onAddOrUpdateAlarm: (AlarmItem) -> Unit,
    onToggleAlarm: (Int, Boolean) -> Unit,
    onDeleteAlarm: (Int) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedPresetMinutes by remember { mutableIntStateOf(15) }
    var remainingSeconds by remember { mutableLongStateOf(15L * 60L) }
    var totalSeconds by remember { mutableLongStateOf(15L * 60L) }
    var isTimerRunning by remember { mutableStateOf(false) }
    var showAddAlarmDialog by remember { mutableStateOf(false) }

    val palette = LocalAppPalette.current
    val isDark = LocalIsDarkTheme.current
    val primary = MaterialTheme.colorScheme.primary
    val accent = palette.accent
    val glow = palette.counterGlow
    val cardColor = if (isDark) palette.cardDark else palette.cardLight
    val pillOuter = if (isDark) palette.counterOuterDark else palette.counterOuterLight
    val topBarBg = if (isDark) palette.surfaceDark.copy(alpha = 0.94f) else palette.surfaceLight.copy(alpha = 0.94f)

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(isTimerRunning) {
        while (isTimerRunning && remainingSeconds > 0L) {
            delay(1000L)
            remainingSeconds = (remainingSeconds - 1L).coerceAtLeast(0L)
            if (remainingSeconds == 0L) {
                isTimerRunning = false
            }
        }
    }

    val progress = if (totalSeconds > 0L) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formattedTimer = String.format(Locale.US, "%02d:%02d", mins, secs)

    WallpaperBackdrop(wallpaper = state.selectedWallpaper) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "ساعة ومؤقت الأذكار",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("alarm_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع",
                                tint = primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = topBarBg
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddAlarmDialog = true },
                    containerColor = primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                    modifier = Modifier.testTag("alarm_add_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "إضافة منبه أذكار")
                }
            }
        ) { pad ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(pad),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cohesive Theme-Matched Glowing Countdown Ring
                item {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = cardColor,
                        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(216.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val stroke = 14.dp.toPx()
                                    val inset = stroke / 2f + 4f
                                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                                    drawArc(
                                        color = glow.copy(alpha = 0.22f),
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = Offset(inset, inset),
                                        size = arcSize,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        brush = Brush.sweepGradient(
                                            listOf(glow, accent, primary, glow)
                                        ),
                                        startAngle = -90f,
                                        sweepAngle = 360f * progress,
                                        useCenter = false,
                                        topLeft = Offset(inset, inset),
                                        size = arcSize,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = formattedTimer,
                                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isTimerRunning) "جلسة ذكر نشطة" else "مؤقت الذكر والتسبيح",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = primary
                                    )
                                }
                            }

                            // Preset Duration Pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(5, 10, 15, 30).forEach { m ->
                                    val active = selectedPresetMinutes == m
                                    Surface(
                                        onClick = {
                                            selectedPresetMinutes = m
                                            totalSeconds = m * 60L
                                            remainingSeconds = m * 60L
                                            isTimerRunning = false
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (active) glow.copy(alpha = 0.22f) else pillOuter,
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) glow else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$m د",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (active) primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            // Cohesive Circular Start / Reset Controls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        isTimerRunning = false
                                        remainingSeconds = totalSeconds
                                    },
                                    shape = CircleShape,
                                    color = pillOuter,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .size(62.dp)
                                        .testTag("timer_reset_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "إعادة",
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                val activeColor = if (isTimerRunning) accent else glow
                                Surface(
                                    onClick = {
                                        if (remainingSeconds == 0L) remainingSeconds = totalSeconds
                                        isTimerRunning = !isTimerRunning
                                    },
                                    shape = CircleShape,
                                    color = activeColor.copy(alpha = 0.22f),
                                    border = BorderStroke(2.dp, activeColor),
                                    modifier = Modifier
                                        .size(74.dp)
                                        .testTag("timer_play_pause_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = if (isTimerRunning) "إيقاف مؤقت" else "بدء",
                                            tint = activeColor,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Recurring Azkar Alarms Section
                item {
                    Text(
                        text = "منبّهات الأذكار اليومية",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(state.alarms, key = { it.id }) { alarm ->
                    val h12 = when {
                        alarm.hour == 0 -> 12
                        alarm.hour > 12 -> alarm.hour - 12
                        else -> alarm.hour
                    }
                    val period = if (alarm.hour < 12) "ص" else "م"
                    val timeStr = String.format(Locale.US, "%02d:%02d", h12, alarm.minute)

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = cardColor,
                        border = BorderStroke(
                            1.2.dp,
                            if (alarm.enabled) accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = timeStr,
                                        style = MaterialTheme.typography.displaySmall,
                                        color = if (alarm.enabled) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = period,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (alarm.enabled) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                                Text(
                                    text = "${alarm.label} • ${if (alarm.repeatDaily) "يومياً" else "مرة واحدة"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            IconButton(onClick = { onDeleteAlarm(alarm.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "حذف المنبه",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = alarm.enabled,
                                onCheckedChange = { onToggleAlarm(alarm.id, it) },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = glow,
                                    checkedThumbColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddAlarmDialog) {
        var label by remember { mutableStateOf("تذكير بالذكر") }
        var hour by remember { mutableStateOf(8f) }
        var minute by remember { mutableStateOf(0f) }

        AlertDialog(
            onDismissRequest = { showAddAlarmDialog = false },
            title = { Text("إضافة منبه أذكار جديد") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text("اسم التذكير") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "الوقت: %02d:%02d",
                            hour.toInt(),
                            minute.toInt()
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("الساعة", style = MaterialTheme.typography.labelMedium)
                    Slider(value = hour, onValueChange = { hour = it }, valueRange = 0f..23f)
                    Text("الدقيقة", style = MaterialTheme.typography.labelMedium)
                    Slider(value = minute, onValueChange = { minute = it }, valueRange = 0f..59f)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val newId = (state.alarms.maxOfOrNull { it.id } ?: 100) + 1
                    onAddOrUpdateAlarm(
                        AlarmItem(
                            id = newId,
                            label = label.ifBlank { "تذكير بالأذكار" },
                            hour = hour.toInt(),
                            minute = minute.toInt(),
                            enabled = true,
                            repeatDaily = true,
                            soundId = AlarmSoundType.GENTLE.id
                        )
                    )
                    showAddAlarmDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showAddAlarmDialog = false }) { Text("إلغاء") }
            }
        )
    }
}
