package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GameProfileEntity
import com.example.data.model.MachineType
import com.example.data.model.ScreenRoute
import com.example.ui.theme.BasaltBorder
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.BasaltSurfaceElevated
import com.example.ui.theme.FuelAmber
import com.example.ui.theme.OchreGold
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.TurquoiseCopper
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSandMuted
import com.example.ui.viewmodel.MineMetrics
import com.example.util.PersianFormat

@Composable
fun MineSubScreenHeader(
    title: String,
    subtitle: String? = null,
    money: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = BasaltSurface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, BasaltBorder.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("header_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_navigate_back),
                    tint = WarmIvory,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmSandMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Surface(
                color = BasaltSurfaceElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, OchreGold.copy(alpha = 0.5f)),
                modifier = Modifier.padding(end = 8.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = "موجودی پول",
                        tint = OchreGold,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = PersianFormat.compactToman(money),
                        style = MaterialTheme.typography.labelMedium,
                        color = OchreGold,
                    )
                }
            }
        }
    }
}

@Composable
fun MineHudStrip(
    profile: GameProfileEntity,
    metrics: MineMetrics,
    modifier: Modifier = Modifier,
) {
    val fuelPct = ((profile.fuelReserve / profile.maxFuel.coerceAtLeast(1.0)) * 100).toInt().coerceIn(0, 100)
    Surface(
        color = BasaltSurface.copy(alpha = 0.78f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                listOf(OchreGold.copy(alpha = 0.55f), BasaltBorder, TurquoiseCopper.copy(alpha = 0.45f)),
            ),
        ),
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HudPill(
                    icon = Icons.Filled.AccountBalanceWallet,
                    value = PersianFormat.compactToman(profile.money),
                    label = "موجودی",
                    tint = OchreGold,
                )
                HudPill(
                    icon = Icons.Filled.Speed,
                    value = "${PersianFormat.decimal(metrics.effectiveProductionPerSec, 1)}/ث",
                    label = "تولید",
                    tint = TurquoiseCopper,
                )
                HudPill(
                    icon = Icons.Filled.LocalGasStation,
                    value = PersianFormat.percent(fuelPct),
                    label = "سوخت",
                    tint = if (fuelPct < 25) MaterialTheme.colorScheme.error else FuelAmber,
                )
                HudPill(
                    icon = Icons.Filled.PrecisionManufacturing,
                    value = PersianFormat.integer(metrics.totalMachines),
                    label = "ماشین",
                    tint = WarmIvory,
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "درآمد روز: +${PersianFormat.compactToman(profile.dailyRevenue)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ProfitGreen,
                    maxLines = 1,
                )
                Text(
                    text = "ذخیره: ${PersianFormat.tons(metrics.totalOreReserveTons)} • سکه: ${PersianFormat.integer(profile.coins)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = OchreGold,
                    maxLines = 1,
                )
                Text(
                    text = "هزینه روز: −${PersianFormat.compactToman(profile.dailyExpense)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun HudPill(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(15.dp))
        }
        Spacer(Modifier.width(5.dp))
        Column {
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = WarmIvory,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = WarmSandMuted,
                maxLines = 1,
            )
        }
    }
}

data class NavTab(
    val route: ScreenRoute,
    val label: String,
    val icon: ImageVector,
    val tag: String,
)

val PrimaryNavTabs = listOf(
    NavTab(ScreenRoute.MINE, "معدن", Icons.Filled.Landscape, "nav_mine"),
    NavTab(ScreenRoute.EXPLORATION, "اکتشاف", Icons.Filled.Explore, "nav_exploration"),
    NavTab(ScreenRoute.SHOP, "فروشگاه", Icons.Filled.ShoppingCart, "nav_shop"),
    NavTab(ScreenRoute.WAREHOUSE, "انبار", Icons.Filled.Inventory2, "nav_warehouse"),
    NavTab(ScreenRoute.MAP, "نقشه", Icons.Filled.Map, "nav_map"),
)

@Composable
fun MineBottomBar(
    currentRoute: ScreenRoute,
    onSelect: (ScreenRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        containerColor = BasaltSurface,
        tonalElevation = 4.dp,
        modifier = modifier,
    ) {
        PrimaryNavTabs.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(tab.route) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    selectedTextColor = OchreGold,
                    indicatorColor = OchreGold,
                    unselectedIconColor = WarmSandMuted,
                    unselectedTextColor = WarmSandMuted,
                ),
                modifier = Modifier.testTag(tab.tag),
            )
        }
    }
}

@Composable
fun MineSideRail(
    currentRoute: ScreenRoute,
    onSelect: (ScreenRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationRail(
        containerColor = BasaltSurface,
        modifier = modifier,
    ) {
        Spacer(Modifier.height(12.dp))
        PrimaryNavTabs.forEach { tab ->
            NavigationRailItem(
                selected = currentRoute == tab.route,
                onClick = { onSelect(tab.route) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.testTag("${tab.tag}_rail"),
            )
        }
        Spacer(Modifier.weight(1f))
        NavigationRailItem(
            selected = currentRoute == ScreenRoute.WORKERS,
            onClick = { onSelect(ScreenRoute.WORKERS) },
            icon = { Icon(Icons.Filled.Groups, contentDescription = "کارگران") },
            label = { Text("کارگران", style = MaterialTheme.typography.labelSmall) },
        )
        NavigationRailItem(
            selected = currentRoute == ScreenRoute.SETTINGS,
            onClick = { onSelect(ScreenRoute.SETTINGS) },
            icon = { Icon(Icons.Filled.Settings, contentDescription = "تنظیمات") },
            label = { Text("تنظیمات", style = MaterialTheme.typography.labelSmall) },
        )
    }
}

@Composable
fun StatBarRow(
    label: String,
    value: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = WarmSandMuted,
            modifier = Modifier.width(66.dp),
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(BasaltSurface.copy(alpha = 0.95f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((value / 100f).coerceIn(0.05f, 1f))
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(color.copy(alpha = 0.72f), color),
                        ),
                    ),
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = PersianFormat.integer(value),
            style = MaterialTheme.typography.labelSmall,
            color = WarmIvory,
            modifier = Modifier.width(28.dp),
        )
    }
}

fun machineIconFor(type: MachineType): ImageVector = when (type) {
    MachineType.EXCAVATOR -> Icons.Filled.Hardware
    MachineType.CARGO_TRUCK, MachineType.DUMP_TRUCK -> Icons.Filled.PrecisionManufacturing
    MachineType.LOADER, MachineType.DOZER -> Icons.Filled.Build
    MachineType.CRUSHER -> Icons.Filled.Factory
    MachineType.CONVEYOR -> Icons.Filled.Speed
    MachineType.DRILL_RIG -> Icons.Filled.Landscape
    MachineType.CRANE -> Icons.Filled.Star
}
