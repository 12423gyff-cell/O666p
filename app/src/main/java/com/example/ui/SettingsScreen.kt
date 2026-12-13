package com.example.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prayer.CalculationMethodOption
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.AppColorHarmony
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.resolveFontPair

@Composable
fun SettingsScreen(
    state: MainAppState,
    onSetThemeMode: (String) -> Unit,
    onSetColorHarmony: (AppColorHarmony) -> Unit,
    onSetFontOption: (AppFontOption) -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSetVibration: (Boolean) -> Unit,
    onSetCalcMethod: (CalculationMethodOption) -> Unit,
    onSetHanafiAsr: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "الإعدادات والمظهر",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "خصّص الألوان الملكية والخط وحساب مواقيت الصلاة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Theme Mode & Royal Color Harmony
        item {
            SettingsSectionCard(title = "المظهر والألوان الملكية") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("dark" to "ليلي", "light" to "نهاري", "system" to "تلقائي").forEach { (id, label) ->
                            FilterChip(
                                selected = state.themeMode == id,
                                onClick = { onSetThemeMode(id) },
                                label = { Text(label) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_mode_$id")
                            )
                        }
                    }

                    Text(
                        text = "نسق الألوان:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    AppColorHarmony.entries.forEach { harmony ->
                        val selected = state.colorHarmony == harmony
                        Surface(
                            onClick = { onSetColorHarmony(harmony) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) harmony.accent else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("harmony_${harmony.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { onSetColorHarmony(harmony) }
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(harmony.primaryLight)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(harmony.primaryDark)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(harmony.accent)
                                    )
                                }
                                Text(
                                    text = harmony.arabicName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Unified App Font Selector (Default: Uthmani Quranic Script)
        item {
            SettingsSectionCard(title = "خط التطبيق الموحّد") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppFontOption.entries.forEach { option ->
                        val selected = state.fontOption == option
                        val (_, previewFamily) = resolveFontPair(option)
                        Surface(
                            onClick = { onSetFontOption(option) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) AntiqueGold else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("font_option_${option.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selected, onClick = { onSetFontOption(option) })
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = option.arabicName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = option.previewSample,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = previewFamily,
                                            fontSize = 17.sp
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Font Size Control
        item {
            SettingsSectionCard(title = "حجم خط القراءة (${state.fontSizeSp.toInt()} نقطة)") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = state.fontSizeSp.sp,
                            lineHeight = (state.fontSizeSp * 1.7f).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Slider(
                        value = state.fontSizeSp,
                        onValueChange = onSetFontSize,
                        valueRange = 16f..34f,
                        modifier = Modifier.testTag("settings_font_size_slider")
                    )
                }
            }
        }

        // Haptics
        item {
            SettingsSectionCard(title = "التفاعل الحسي") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("الاهتزاز عند التسبيح والعدّ", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "تغذية لمسية لطيفة عند نقر الأذكار والخرزات",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.vibrationEnabled,
                        onCheckedChange = onSetVibration,
                        modifier = Modifier.testTag("settings_vibration_switch")
                    )
                }
            }
        }

        // Prayer Calculation Method
        item {
            SettingsSectionCard(title = "حساب مواقيت الصلاة") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CalculationMethodOption.entries.forEach { method ->
                        val selected = state.calculationMethod == method
                        Surface(
                            onClick = { onSetCalcMethod(method) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selected, onClick = { onSetCalcMethod(method) })
                                Text(method.arabicName, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("المذهب الحنفي لصلاة العصر", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "عند التفعيل يُحسب العصر بظل المثلين",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = state.hanafiAsr, onCheckedChange = onSetHanafiAsr)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}
