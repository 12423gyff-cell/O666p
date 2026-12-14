package com.example.ui

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.prayer.PrayerState
import com.example.prayer.PrayerUiState
import com.example.ui.theme.KhalidArtFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

/**
 * Six authentic Mosque Clock Board themes backed by high-resolution Mihrab arch artwork
 * and automatic switching by prayer time.
 */
enum class MosqueBoardTheme(
    val id: String,
    val labelAr: String,
    val backgroundResId: Int,
    val bgTop: Color,
    val bgBottom: Color,
    val spandrelBg: Color,
    val spandrelPattern: Color,
    val archBorder: Color,
    val primaryText: Color,
    val timeAccent: Color,
    val highlightRowBg: Color,
    val headerMuted: Color
) {
    ROYAL_BLUE(
        id = "royal_blue",
        labelAr = "الأزرق الملكي",
        backgroundResId = R.drawable.img_mosque_board_royal_blue_1796837409539,
        bgTop = Color(0xFF0A4D92),
        bgBottom = Color(0xFF031F42),
        spandrelBg = Color(0xFFEAF0F7),
        spandrelPattern = Color(0xFFC7D6E8),
        archBorder = Color(0xFFF3C969),
        primaryText = Color(0xFFFFFFFF),
        timeAccent = Color(0xFFFFD66B),
        highlightRowBg = Color(0x38FFD166),
        headerMuted = Color(0xFFDCEBFA)
    ),
    EMERALD_TEAL(
        id = "emerald_teal",
        labelAr = "الزمردي المسجدي",
        backgroundResId = R.drawable.img_mosque_board_emerald_teal_1796837411336,
        bgTop = Color(0xFF0E4F49),
        bgBottom = Color(0xFF05211F),
        spandrelBg = Color(0xFFE9EFEE),
        spandrelPattern = Color(0xFFC4D4D2),
        archBorder = Color(0xFFE7C26B),
        primaryText = Color(0xFFFAF8F2),
        timeAccent = Color(0xFFF7D479),
        highlightRowBg = Color(0x36F3CD72),
        headerMuted = Color(0xFFD5EBE8)
    ),
    CRIMSON_ROYAL(
        id = "crimson_royal",
        labelAr = "العنابي الدافئ",
        backgroundResId = R.drawable.img_mosque_board_crimson_gold_1796837411752,
        bgTop = Color(0xFF6B121D),
        bgBottom = Color(0xFF2D050A),
        spandrelBg = Color(0xFFF5EFE6),
        spandrelPattern = Color(0xFFDECBB9),
        archBorder = Color(0xFFF4D078),
        primaryText = Color(0xFFFFFBF4),
        timeAccent = Color(0xFFFBD985),
        highlightRowBg = Color(0x38F9D47E),
        headerMuted = Color(0xFFF5DADF)
    ),
    MIDNIGHT_OBSIDIAN(
        id = "midnight_obsidian",
        labelAr = "الأسود الفاخر",
        backgroundResId = R.drawable.img_mosque_board_midnight_black_1796837415801,
        bgTop = Color(0xFF151E24),
        bgBottom = Color(0xFF070B0E),
        spandrelBg = Color(0xFF1F2B30),
        spandrelPattern = Color(0xFF34444C),
        archBorder = Color(0xFFEEC462),
        primaryText = Color(0xFFFFFFFF),
        timeAccent = Color(0xFFF7CE68),
        highlightRowBg = Color(0x33F5C963),
        headerMuted = Color(0xFFCAD6DC)
    ),
    IVORY_GOLD(
        id = "ivory_gold",
        labelAr = "الكريمي الذهبي",
        backgroundResId = R.drawable.img_mosque_board_ivory_gold_1796837415784,
        bgTop = Color(0xFFFBF5E6),
        bgBottom = Color(0xFFE9DEC3),
        spandrelBg = Color(0xFF473A26),
        spandrelPattern = Color(0xFF6C5A3D),
        archBorder = Color(0xFFB88928),
        primaryText = Color(0xFF241A0B),
        timeAccent = Color(0xFF8C5D0B),
        highlightRowBg = Color(0x30B88928),
        headerMuted = Color(0xFF59462B)
    ),
    ROYAL_NAVY(
        id = "royal_navy",
        labelAr = "الكحلي الفجري",
        backgroundResId = R.drawable.img_mosque_board_royal_blue_1796837409539,
        bgTop = Color(0xFF0D2E5C),
        bgBottom = Color(0xFF041226),
        spandrelBg = Color(0xFFE5ECF5),
        spandrelPattern = Color(0xFFB8C9DF),
        archBorder = Color(0xFFF0C768),
        primaryText = Color(0xFFFFFFFF),
        timeAccent = Color(0xFFFFD470),
        highlightRowBg = Color(0x33F6CC6B),
        headerMuted = Color(0xFFCEE0F5)
    );

    companion object {
        private const val PREFS_NAME = "prayer_settings"
        private const val KEY_THEME_ID = "mosque_board_theme_id"
        private const val KEY_AUTO_THEME = "mosque_board_auto_theme"

        fun fromId(id: String?): MosqueBoardTheme {
            return entries.find { it.id == id } ?: ROYAL_BLUE
        }

        /**
         * Automatically maps the active or upcoming prayer time to its matching Mosque Board theme.
         */
        fun resolveForPrayer(prayerName: String?): MosqueBoardTheme {
            val clean = prayerName?.trim().orEmpty()
            return when {
                clean.contains("الفجر") -> ROYAL_NAVY
                clean.contains("الشروق") -> IVORY_GOLD
                clean.contains("الظهر") -> ROYAL_BLUE
                clean.contains("العصر") -> EMERALD_TEAL
                clean.contains("المغرب") -> CRIMSON_ROYAL
                clean.contains("العشاء") -> MIDNIGHT_OBSIDIAN
                else -> ROYAL_BLUE
            }
        }

        fun isAutoThemeEnabled(context: Context): Boolean {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getBoolean(KEY_AUTO_THEME, true)
        }

        fun setAutoThemeEnabled(context: Context, enabled: Boolean) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_AUTO_THEME, enabled)
                .apply()
            notifyWidgetSync(context)
        }

        fun loadSaved(context: Context, activePrayerName: String? = null): MosqueBoardTheme {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val auto = prefs.getBoolean(KEY_AUTO_THEME, true)
            if (auto && !activePrayerName.isNullOrBlank()) {
                return resolveForPrayer(activePrayerName)
            }
            return fromId(prefs.getString(KEY_THEME_ID, ROYAL_BLUE.id))
        }

        fun save(context: Context, theme: MosqueBoardTheme, isAuto: Boolean = false) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_THEME_ID, theme.id)
                .putBoolean(KEY_AUTO_THEME, isAuto)
                .apply()
            notifyWidgetSync(context)
        }

        private fun notifyWidgetSync(context: Context) {
            try {
                val intent = android.content.Intent("com.example.widget.ACTION_PRAYER_SYNC").apply {
                    setPackage(context.packageName)
                }
                context.sendBroadcast(intent)
            } catch (_: Exception) {}
        }
    }
}

/**
 * Pure helper computing 12-hour formatted Iqamah time (`h:mm`) by adding `offsetMinutes`
 * to a 24-hour `HH:mm` Adhan time string.
 */
fun computeIqamahTime12Hour(adhanTime24: String, offsetMinutes: Int): String {
    val clean = adhanTime24
        .replace("٠", "0").replace("١", "1")
        .replace("٢", "2").replace("٣", "3").replace("٤", "4")
        .replace("٥", "5").replace("٦", "6").replace("٧", "7")
        .replace("٨", "8").replace("٩", "9").trim()
    val parts = clean.split(":")
    if (parts.size < 2) return adhanTime24
    val h = parts[0].toIntOrNull() ?: return adhanTime24
    val m = parts[1].take(2).toIntOrNull() ?: return adhanTime24
    val total = ((h * 60 + m + offsetMinutes) % 1440 + 1440) % 1440
    val newH24 = total / 60
    val newM = total % 60
    val h12 = if (newH24 % 12 == 0) 12 else newH24 % 12
    return String.format(Locale.US, "%d:%02d", h12, newM)
}

fun formatAdhanTime12Hour(adhanTime24: String): String = computeIqamahTime12Hour(adhanTime24, 0)

private val MosqueVerses = listOf(
    "يَا أَيُّهَا الَّذِينَ آمَنُوا إِن تَنصُرُوا اللَّهَ يَنصُرْكُمْ",
    "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا",
    "وَذَكِّرْ فَإِنَّ الذِّكْرَىٰ تَنفَعُ الْمُؤْمِنِينَ",
    "رَبِّ إِنِّي ظَلَمْتُ نَفْسِي فَاغْفِرْ لِي",
    "وَمَن يُؤْمِن بِاللَّهِ يَهْدِ قَلْبَهُ",
    "فَاصْبِرْ صَبْرًا جَمِيلًا"
)

/**
 * Full Mosque Clock Board composable powered by high-resolution generated Mihrab arch artwork,
 * automatic prayer-time theme switching, live digital clock with seconds, dramatic Iqamah countdown,
 * and 3-column (الأذان | الصلاة | الإقامة) schedule.
 */
@Composable
fun MosqueClockPrayerBoard(
    state: PrayerUiState.Success,
    iqamahDurations: Map<String, Int>,
    selectedTheme: MosqueBoardTheme,
    isAutoTheme: Boolean = true,
    onCycleThemeMode: () -> Unit = {},
    onSelectTheme: (MosqueBoardTheme) -> Unit = {},
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
    val dayOfWeekAr = remember(cal.get(Calendar.DAY_OF_WEEK)) {
        when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> "السبت"
            Calendar.SUNDAY -> "الأحد"
            Calendar.MONDAY -> "الإثنين"
            Calendar.TUESDAY -> "الثلاثاء"
            Calendar.WEDNESDAY -> "الأربعاء"
            Calendar.THURSDAY -> "الخميس"
            else -> "الجمعة"
        }
    }
    val gregorianDateAr = remember(cal.get(Calendar.DAY_OF_YEAR)) {
        try {
            SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("ar")).format(cal.time)
        } catch (_: Exception) {
            SimpleDateFormat("yyyy/MM/dd", Locale.US).format(cal.time)
        }
    }
    val (clockH12, isPm) = from24Hour(cal.get(Calendar.HOUR_OF_DAY))
    val clockMin = String.format(Locale.US, "%02d", cal.get(Calendar.MINUTE))
    val clockSec = String.format(Locale.US, "%02d", cal.get(Calendar.SECOND))
    val amPmText = if (isPm) "مساءً" else "صباحاً"

    val verseIndex = remember(cal.get(Calendar.HOUR_OF_DAY)) {
        cal.get(Calendar.HOUR_OF_DAY) % MosqueVerses.size
    }

    val countdown = state.countdownState
    val isIqamahActive = countdown.state == PrayerState.IQAMAH
    val isIvory = selectedTheme == MosqueBoardTheme.IVORY_GOLD

    val prayerRows = remember(state.timings, iqamahDurations) {
        listOf(
            Triple("الفجر", state.timings.fajr, iqamahDurations["الفجر"] ?: 20),
            Triple("الشروق", state.timings.sunrise, 15),
            Triple("الظهر", state.timings.dhuhr, iqamahDurations["الظهر"] ?: 15),
            Triple("العصر", state.timings.asr, iqamahDurations["العصر"] ?: 15),
            Triple("المغرب", state.timings.maghrib, iqamahDurations["المغرب"] ?: 10),
            Triple("العشاء", state.timings.isha, iqamahDurations["العشاء"] ?: 15)
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mosque_prayer_board"),
        shape = RoundedCornerShape(30.dp),
        shadowElevation = 14.dp,
        border = BorderStroke(2.dp, selectedTheme.archBorder.copy(alpha = 0.85f)),
        color = selectedTheme.bgBottom
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // 1. High-Resolution Mosque Mihrab Arch Artwork Background
            Image(
                painter = painterResource(id = selectedTheme.backgroundResId),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.FillBounds
            )

            // 2. Subtle readability veil so the golden Mihrab arch shines at the top while text & times pop with razor-sharp contrast
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to (if (isIvory) Color(0x18FFFDF7) else Color(0x28000000)),
                            0.24f to (if (isIvory) Color(0x45FBF5E6) else selectedTheme.bgTop.copy(alpha = 0.52f)),
                            0.55f to (if (isIvory) Color(0x88F4EBD4) else selectedTheme.bgBottom.copy(alpha = 0.72f)),
                            1.0f to (if (isIvory) Color(0xB8ECE1C6) else selectedTheme.bgBottom.copy(alpha = 0.86f))
                        )
                    )
            )

            // 3. Foreground Mosque Clock Board Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Row: City Badge + Auto/Theme Switcher Pill + Iqamah Settings Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isIvory) Color(0xD83D2E18) else Color(0xB8050D1A),
                        border = BorderStroke(1.dp, selectedTheme.archBorder.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = state.selectedCityNameAr,
                            color = Color(0xFFFFF8E7),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = KhalidArtFontFamily,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // One-tap Auto / Theme Mode button inside the board header
                        Surface(
                            onClick = onCycleThemeMode,
                            shape = RoundedCornerShape(14.dp),
                            color = if (isIvory) Color(0xD83D2E18) else Color(0xB8050D1A),
                            border = BorderStroke(1.dp, selectedTheme.archBorder.copy(alpha = 0.7f)),
                            modifier = Modifier.testTag("mosque_theme_mode_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isAutoTheme) Icons.Default.AutoAwesome else Icons.Default.Palette,
                                    contentDescription = "تبديل مظهر اللوحة",
                                    tint = Color(0xFFFFD66B),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isAutoTheme) "تلقائي" else selectedTheme.labelAr,
                                    color = Color(0xFFFFF8E7),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = KhalidArtFontFamily
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenSettings,
                            shape = CircleShape,
                            color = if (isIvory) Color(0xD83D2E18) else Color(0xB8050D1A),
                            border = BorderStroke(1.dp, selectedTheme.archBorder.copy(alpha = 0.7f)),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "تعديل أوقات الإقامة والأذان",
                                    tint = Color(0xFFFFD66B),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(34.dp))

                // Day of Week + Hijri & Gregorian Dates centered inside the Mihrab Arch crown
                Text(
                    text = dayOfWeekAr,
                    color = selectedTheme.timeAccent,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = KhalidArtFontFamily
                )
                if (state.timings.hijriDate.isNotBlank()) {
                    Text(
                        text = state.timings.hijriDate,
                        color = selectedTheme.primaryText,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = KhalidArtFontFamily,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = gregorianDateAr,
                    color = selectedTheme.headerMuted,
                    fontSize = 14.sp,
                    fontFamily = KhalidArtFontFamily,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                // HUGE Live Digital Clock with Seconds & AM/PM (exact Mosque Clock display)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$clockH12:$clockMin",
                            color = selectedTheme.primaryText,
                            fontSize = 58.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-1).sp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = clockSec,
                                color = selectedTheme.primaryText.copy(alpha = 0.92f),
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = selectedTheme.timeAccent.copy(alpha = 0.22f),
                                border = BorderStroke(0.8.dp, selectedTheme.archBorder.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = amPmText,
                                    color = selectedTheme.timeAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = KhalidArtFontFamily,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quranic Verse / Supplication Banner framed in ornate brackets
                Text(
                    text = if (isIqamahActive) {
                        "« الدعاء بين الأذان والإقامة لا يُرد »"
                    } else {
                        "﴿ ${MosqueVerses[verseIndex]} ﴾"
                    },
                    color = selectedTheme.primaryText.copy(alpha = 0.96f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = KhalidArtFontFamily,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Dramatic Live Iqamah Countdown Banner OR Next Prayer Countdown Strip
                if (isIqamahActive) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = if (isIvory) Color(0x268C5D0B) else Color.Black.copy(alpha = 0.42f),
                        border = BorderStroke(1.5.dp, selectedTheme.timeAccent)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "المتبقي لإقامة صلاة ${countdown.currentPrayerName}",
                                color = selectedTheme.timeAccent,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = KhalidArtFontFamily
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = countdown.countdownText,
                                    color = selectedTheme.timeAccent,
                                    fontSize = 60.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = selectedTheme.highlightRowBg,
                        border = BorderStroke(1.dp, selectedTheme.archBorder.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (countdown.state == PrayerState.PRAYING) {
                                    "أُقيمت صلاة ${countdown.currentPrayerName}"
                                } else {
                                    "المتبقي لصلاة ${countdown.nextPrayerName}"
                                },
                                color = selectedTheme.primaryText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = KhalidArtFontFamily
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = countdown.countdownText,
                                    color = selectedTheme.timeAccent,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // 4. Iconic 3-Column Mosque Table Header: الأذان | الصلاة | الإقامة
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الأذان",
                        color = selectedTheme.headerMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = KhalidArtFontFamily,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "الصلاة",
                        color = selectedTheme.headerMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = KhalidArtFontFamily,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1.1f)
                    )
                    Text(
                        text = "الإقامة",
                        color = selectedTheme.headerMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = KhalidArtFontFamily,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(color = selectedTheme.archBorder.copy(alpha = 0.45f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(6.dp))

                // 5. Six Mosque Prayer Rows (Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha)
                prayerRows.forEachIndexed { idx, (name, adhanTime24, iqamahOffset) ->
                    val isHighlighted = when (countdown.state) {
                        PrayerState.IQAMAH, PrayerState.PRAYING -> countdown.currentPrayerName == name
                        PrayerState.COUNTDOWN -> countdown.nextPrayerName == name
                    }
                    val adhan12 = formatAdhanTime12Hour(adhanTime24)
                    val iqamah12 = computeIqamahTime12Hour(adhanTime24, iqamahOffset)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isHighlighted) selectedTheme.highlightRowBg else Color.Transparent)
                            .then(
                                if (isHighlighted) {
                                    Modifier.border(
                                        1.2.dp,
                                        selectedTheme.timeAccent.copy(alpha = 0.75f),
                                        RoundedCornerShape(14.dp)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable(onClick = onOpenSettings)
                            .padding(horizontal = 8.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Adhan Time
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = adhan12,
                                color = selectedTheme.timeAccent,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Prayer Name
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1.1f)
                        ) {
                            Text(
                                text = name,
                                color = selectedTheme.primaryText,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = KhalidArtFontFamily,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Iqamah Time (+ minute offset badge)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = iqamah12,
                                    color = selectedTheme.timeAccent,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Text(
                                text = if (name == "الشروق") "الضحى +$iqamahOffset د" else "+$iqamahOffset د",
                                color = selectedTheme.headerMuted.copy(alpha = 0.88f),
                                fontSize = 10.5.sp,
                                fontFamily = KhalidArtFontFamily
                            )
                        }
                    }

                    if (idx < prayerRows.lastIndex) {
                        HorizontalDivider(
                            color = selectedTheme.primaryText.copy(alpha = 0.10f),
                            thickness = 0.7.dp,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = selectedTheme.archBorder.copy(alpha = 0.45f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(8.dp))

                // Bottom Mosque Dhikr Strip
                Text(
                    text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                    color = selectedTheme.primaryText.copy(alpha = 0.92f),
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = KhalidArtFontFamily,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
