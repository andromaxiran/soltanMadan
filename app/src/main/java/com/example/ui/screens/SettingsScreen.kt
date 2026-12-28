package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.WeatherMode
import com.example.ui.components.MineSubScreenHeader
import com.example.ui.theme.BasaltBg
import com.example.ui.theme.BasaltBorder
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.OchreGold
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.TurquoiseCopper
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSandMuted
import com.example.ui.theme.WarningRed
import com.example.ui.viewmodel.MineUiState

@Composable
fun SettingsScreen(
    state: MineUiState,
    onToggleDayNight: () -> Unit,
    onToggleWeatherEnabled: () -> Unit,
    onSelectWeather: (WeatherMode) -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleAutoProcess: () -> Unit,
    onManualSave: () -> Unit,
    onResetGame: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var showResetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BasaltBg),
    ) {
        MineSubScreenHeader(
            title = "تنظیمات بازی",
            subtitle = "سلطان معدن • ذخیره خودکار و تنظیمات گرافیکی",
            money = state.profile.money,
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    color = BasaltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, BasaltBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("محیط و آب‌وهوای معدن", style = MaterialTheme.typography.titleMedium, color = OchreGold)
                        SettingSwitchRow("چرخه شب و روز", "تغییر نورپردازی کوهستان و نورافکن‌های شبانه", state.profile.dayNightEnabled, onToggleDayNight, "setting_day_night")
                        SettingSwitchRow("تغییرات آب‌وهوایی", "نمایش گردوغبار و بارندگی کوهستانی", state.profile.weatherEnabled, onToggleWeatherEnabled, "setting_weather")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            WeatherMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = state.profile.weatherMode == mode.name,
                                    onClick = { onSelectWeather(mode) },
                                    label = { Text(mode.titleFa) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TurquoiseCopper,
                                        selectedLabelColor = BasaltBg,
                                    ),
                                    modifier = Modifier.testTag("weather_${mode.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    color = BasaltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, BasaltBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("صدا و گیم‌پلی", style = MaterialTheme.typography.titleMedium, color = OchreGold)
                        SettingSwitchRow("افکت‌های صوتی", "صدای خرد شدن سنگ، فروش و تعمیر ماشین‌آلات", state.profile.soundEnabled, onToggleSound, "setting_sound")
                        SettingSwitchRow("موسیقی صنعتی آرام", "فضای صوتی پس‌زمینه معدن", state.profile.musicEnabled, onToggleMusic, "setting_music")
                        SettingSwitchRow("فرآوری خودکار سنگ‌شکن", "تبدیل خودکار سنگ خام به ماده فرآوری‌شده", state.profile.autoProcessEnabled, onToggleAutoProcess, "setting_auto_process")
                    }
                }
            }

            item {
                Surface(
                    color = BasaltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, ProfitGreen.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("ذخیره‌سازی خودکار", style = MaterialTheme.typography.titleMedium, color = ProfitGreen)
                        Text(state.lastAutoSaveText, style = MaterialTheme.typography.bodySmall, color = WarmSandMuted)
                        Button(
                            onClick = onManualSave,
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoiseCopper, contentColor = BasaltBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("manual_save_button"),
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("ذخیره دستی همین الان", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { showResetDialog = true },
                            border = BorderStroke(1.dp, WarningRed.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_game_button"),
                        ) {
                            Icon(Icons.Filled.RestartAlt, contentDescription = null, tint = WarningRed)
                            Spacer(Modifier.width(6.dp))
                            Text("شروع مجدد از صفر", style = MaterialTheme.typography.labelLarge, color = WarningRed)
                        }
                    }
                }
            }

            item {
                Surface(
                    color = BasaltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, BasaltBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("راهنمای سریع سلطان معدن", style = MaterialTheme.typography.titleSmall, color = OchreGold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "۱. روی بلوک‌های سنگی ضربه بزنید تا عیار سنگ مشخص و استخراج شود.\n" +
                                "۲. سنگ‌های خام را در انبار فرآوری کنید تا با قیمت بسیار بالاتر بفروشید.\n" +
                                "۳. از فروشگاه، ماشین‌آلات سنگین جدید بخرید و وضعیت سلامت آن‌ها را تعمیر کنید.\n" +
                                "۴. با باطله‌برداری، پله‌های غنی‌تر را باز کنید و به امپراتوری معدنی ایران برسید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandMuted,
                        )
                    }
                }
            }

            item {
                Surface(
                    color = BasaltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, OchreGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth().testTag("about_us_card"),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = OchreGold)
                            Spacer(Modifier.width(8.dp))
                            Text("درباره ما", style = MaterialTheme.typography.titleMedium, color = OchreGold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "بازی «سلطان معدن» یک شبیه‌ساز مدیریت، استخراج و اکتشاف معادن ایران است.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmSandMuted,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = TurquoiseCopper)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("سازنده", style = MaterialTheme.typography.labelSmall, color = WarmSandMuted)
                                Text("احمد شمسایی", style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("شروع بازی جدید؟") },
            text = { Text("تمام سرمایه، ماشین‌آلات، انبار و مأموریت‌های ذخیره‌شده پاک می‌شوند و بازی از معدن کوچک آغاز خواهد شد.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetGame()
                    }
                ) {
                    Text("بله، پاک شود", color = WarningRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("انصراف", color = WarmIvory)
                }
            },
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = WarmIvory)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = WarmSandMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            modifier = Modifier.testTag(tag),
        )
    }
}
