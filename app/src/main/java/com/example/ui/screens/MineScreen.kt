package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.OreType
import com.example.data.model.ScreenRoute
import com.example.data.model.WeatherMode
import com.example.ui.components.MineHudStrip
import com.example.ui.mine.MineQuarryCanvas
import com.example.ui.theme.BasaltBg
import com.example.ui.theme.BasaltBorder
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.BasaltSurfaceElevated
import com.example.ui.theme.FuelAmber
import com.example.ui.theme.OchreGold
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.TurquoiseCopper
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSandMuted
import com.example.ui.viewmodel.MineUiState
import com.example.util.PersianFormat

@Composable
fun MineScreen(
    state: MineUiState,
    onBlockTap: (Int) -> Unit,
    onClearOverburden: () -> Unit,
    onRefuel: () -> Unit,
    onBoost: () -> Unit,
    onClaimCrate: () -> Unit,
    onCycleWeather: () -> Unit,
    onToggleDayNight: () -> Unit,
    onNavigate: (ScreenRoute) -> Unit,
    onDismissOffline: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val weatherMode = runCatching { WeatherMode.valueOf(state.profile.weatherMode) }.getOrDefault(WeatherMode.CLEAR)
    val selectedBlock = state.blocks.firstOrNull { it.id == state.selectedBlockId }
    val reserveRatio = (state.metrics.totalOreReserveTons / state.metrics.warehouseCapacityTons.coerceAtLeast(1.0)).toFloat()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BasaltBg),
    ) {
        // Full-bleed interactive 3D-projected isometric quarry canvas
        MineQuarryCanvas(
            blocks = state.blocks,
            machines = state.machines,
            stageLevel = state.profile.stageLevel,
            timeOfDay = state.profile.timeOfDay,
            weatherMode = weatherMode,
            weatherEnabled = state.profile.weatherEnabled,
            crusherLevel = state.profile.crusherLevel,
            officeLevel = state.profile.officeLevel,
            warehouseReserveRatio = reserveRatio,
            selectedBlockId = state.selectedBlockId,
            floatingEvents = state.floatingEvents,
            lastHitBlockId = state.lastHitBlockId,
            lastHitTimestamp = state.lastHitTimestamp,
            onBlockTap = { id ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onBlockTap(id)
            },
            modifier = Modifier.fillMaxSize(),
        )

        // Top HUD Overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MineHudStrip(profile = state.profile, metrics = state.metrics)

            // Offline earnings welcome chip
            if (state.offlineEarnedText != null) {
                Surface(
                    onClick = onDismissOffline,
                    color = ProfitGreen.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ProfitGreen.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth().testTag("offline_earnings_banner"),
                ) {
                    Text(
                        text = state.offlineEarnedText,
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmIvory,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            // Stage title + quick Weather/Time/Settings controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = BasaltSurface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BasaltBorder),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
                        Text(
                            text = "مرحله ${PersianFormat.integer(state.activeStage.level)}: ${state.activeStage.titleFa}",
                            style = MaterialTheme.typography.labelMedium,
                            color = OchreGold,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${state.activeStage.regionFa} • روز ${PersianFormat.integer(state.profile.dayNumber)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmSandMuted,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OverlayIconButton(
                        icon = if (state.profile.dayNightEnabled) Icons.Filled.WbSunny else Icons.Filled.NightsStay,
                        cd = stringResource(R.string.cd_day_night_toggle),
                        tint = OchreGold,
                        onClick = onToggleDayNight,
                        tag = "toggle_day_night_button",
                    )
                    OverlayIconButton(
                        icon = Icons.Filled.Cloud,
                        cd = stringResource(R.string.cd_weather_toggle),
                        tint = if (weatherMode == WeatherMode.CLEAR) WarmIvory else TurquoiseCopper,
                        onClick = onCycleWeather,
                        tag = "cycle_weather_button",
                    )
                    OverlayIconButton(
                        icon = Icons.Filled.Settings,
                        cd = "تنظیمات",
                        tint = WarmIvory,
                        onClick = { onNavigate(ScreenRoute.SETTINGS) },
                        tag = "mine_settings_button",
                    )
                }
            }
        }

        // Bottom Interactive Action Panel (Selected block inspector + Actions + Contract)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Selected Rock Block Inspector chip OR Tap instruction hint
            if (selectedBlock != null) {
                val ore = OreType.valueOf(selectedBlock.oreName)
                Surface(
                    color = BasaltSurface.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (selectedBlock.isUnlocked) ore.color.copy(alpha = 0.7f) else BasaltBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(if (selectedBlock.isUnlocked) ore.color else WarmSandMuted),
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (selectedBlock.isUnlocked) {
                                        "${ore.titleFa} • پله ${PersianFormat.integer(selectedBlock.benchLevel)}"
                                    } else {
                                        "پله قفل‌شده ${PersianFormat.integer(selectedBlock.benchLevel)} (نیازمند باطله‌برداری)"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmIvory,
                                )
                                Text(
                                    text = if (selectedBlock.isUnlocked) {
                                        "عیار: ${PersianFormat.percent(selectedBlock.gradePercent)} • مقاومت: ${PersianFormat.integer(selectedBlock.currentHp)}/${PersianFormat.integer(selectedBlock.maxHp)}"
                                    } else {
                                        "برای آزاد کردن بلوک‌های غنی‌تر، باطله‌برداری کنید"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmSandMuted,
                                )
                            }
                        }
                        if (!selectedBlock.isUnlocked) {
                            Button(
                                onClick = onClearOverburden,
                                colors = ButtonDefaults.buttonColors(containerColor = OchreGold, contentColor = BasaltBg),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("clear_overburden_inline_button"),
                            ) {
                                Text("باطله‌برداری", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            } else {
                Surface(
                    color = BasaltSurface.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BasaltBorder),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(
                        text = "روی بلوک‌های سنگی ضربه بزنید تا استخراج و عیارسنجی شوند",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmIvory,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            // Active contract mini-bar
            val contract = state.activeContract
            val cProg = (state.profile.activeContractProgress / contract.targetTons).toFloat().coerceIn(0f, 1f)
            Surface(
                onClick = { onNavigate(ScreenRoute.FINANCE) },
                color = BasaltSurface.copy(alpha = 0.90f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, TurquoiseCopper.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().testTag("active_contract_card"),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "قرارداد فعال: ${contract.titleFa}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TurquoiseCopper,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${PersianFormat.tons(state.profile.activeContractProgress)} / ${PersianFormat.tons(contract.targetTons)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmIvory,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { cProg },
                        color = TurquoiseCopper,
                        trackColor = BasaltSurfaceElevated,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                    )
                }
            }

            // Horizontally scrollable action pills (all >= 48dp height!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActionPill(
                    icon = Icons.Filled.Bolt,
                    label = when {
                        state.metrics.isBoostActive -> "توربو ${PersianFormat.timer(state.metrics.boostRemainingSec)}"
                        state.metrics.boostCooldownSec > 0 -> "توربو (${PersianFormat.timer(state.metrics.boostCooldownSec)})"
                        else -> "شیفت توربو ۲x"
                    },
                    tint = if (state.metrics.isBoostActive) ProfitGreen else OchreGold,
                    onClick = onBoost,
                    tag = "turbo_boost_button",
                )
                ActionPill(
                    icon = Icons.Filled.CardGiftcard,
                    label = if (state.metrics.crateReadyInSec <= 0) "صندوق تدارکات" else "صندوق (${PersianFormat.timer(state.metrics.crateReadyInSec)})",
                    tint = if (state.metrics.crateReadyInSec <= 0) ProfitGreen else WarmSandMuted,
                    onClick = onClaimCrate,
                    tag = "bonus_crate_button",
                )
                ActionPill(
                    icon = Icons.Filled.LocalGasStation,
                    label = "سوخت‌گیری",
                    tint = FuelAmber,
                    onClick = onRefuel,
                    tag = "refuel_button",
                )
                if (state.profile.benchesUnlocked < 4) {
                    ActionPill(
                        icon = Icons.Filled.ExpandMore,
                        label = "باطله‌برداری",
                        tint = OchreGold,
                        onClick = onClearOverburden,
                        tag = "clear_overburden_button",
                    )
                }
                ActionPill(
                    icon = Icons.Filled.Groups,
                    label = "کارگران (${PersianFormat.integer(state.metrics.totalWorkers)})",
                    tint = TurquoiseCopper,
                    onClick = { onNavigate(ScreenRoute.WORKERS) },
                    tag = "quick_workers_button",
                )
                ActionPill(
                    icon = Icons.Filled.AccountBalance,
                    label = "حساب مالی",
                    tint = WarmIvory,
                    onClick = { onNavigate(ScreenRoute.FINANCE) },
                    tag = "quick_finance_button",
                )
                ActionPill(
                    icon = Icons.Filled.TaskAlt,
                    label = "مأموریت‌ها",
                    tint = OchreGold,
                    onClick = { onNavigate(ScreenRoute.MISSIONS) },
                    tag = "quick_missions_button",
                )
                ActionPill(
                    icon = Icons.Filled.Explore,
                    label = "اکتشاف",
                    tint = TurquoiseCopper,
                    onClick = { onNavigate(ScreenRoute.EXPLORATION) },
                    tag = "quick_exploration_button",
                )
            }
        }
    }
}

@Composable
private fun OverlayIconButton(
    icon: ImageVector,
    cd: String,
    tint: Color,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        color = BasaltSurface.copy(alpha = 0.76f),
        shape = CircleShape,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        shadowElevation = 4.dp,
    ) {
        IconButton(onClick = onClick, modifier = Modifier.testTag(tag)) {
            Icon(icon, contentDescription = cd, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun ActionPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        onClick = onClick,
        color = BasaltSurface.copy(alpha = 0.80f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.60f)),
        shadowElevation = 4.dp,
        modifier = Modifier.height(48.dp).testTag(tag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = WarmIvory,
                maxLines = 1,
            )
        }
    }
}
