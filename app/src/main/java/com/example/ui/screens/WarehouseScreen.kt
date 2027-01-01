package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.OreStockEntity
import com.example.data.model.GameCatalog
import com.example.data.model.OreType
import com.example.ui.components.MineSubScreenHeader
import com.example.ui.theme.BasaltBg
import com.example.ui.theme.BasaltBorder
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.BasaltSurfaceElevated
import com.example.ui.theme.OchreGold
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.TurquoiseCopper
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSandMuted
import com.example.ui.theme.WarningRed
import com.example.ui.viewmodel.MineUiState
import com.example.util.PersianFormat

@Composable
fun WarehouseScreen(
    state: MineUiState,
    onProcessOre: (OreType) -> Unit,
    onSellOre: (OreType, Boolean) -> Unit,
    onSellAll: () -> Unit,
    onToggleAutoProcess: () -> Unit,
    onToggleAutoSell: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val capRatio = (state.metrics.totalOreReserveTons / state.metrics.warehouseCapacityTons.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BasaltBg),
    ) {
        MineSubScreenHeader(
            title = "انبار مواد معدنی",
            subtitle = "ذخیره: ${PersianFormat.tons(state.metrics.totalOreReserveTons)} از ${PersianFormat.tons(state.metrics.warehouseCapacityTons)}",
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
                    border = BorderStroke(1.dp, OchreGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Inventory2, contentDescription = null, tint = OchreGold)
                                Spacer(Modifier.width(8.dp))
                                Text("ظرفیت کل انبار", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                            }
                            Text(PersianFormat.percent((capRatio * 100).toInt()), style = MaterialTheme.typography.labelLarge, color = OchreGold)
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { capRatio },
                            color = if (capRatio > 0.85f) WarningRed else OchreGold,
                            trackColor = BasaltSurfaceElevated,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                color = BasaltSurfaceElevated,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (state.profile.autoProcessEnabled) TurquoiseCopper.copy(alpha = 0.6f) else BasaltBorder,
                                ),
                                modifier = Modifier.weight(1f),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "فرآوری خودکار",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.profile.autoProcessEnabled) TurquoiseCopper else WarmIvory,
                                        maxLines = 2,
                                        modifier = Modifier.weight(1f).padding(end = 4.dp),
                                    )
                                    Switch(
                                        checked = state.profile.autoProcessEnabled,
                                        onCheckedChange = { onToggleAutoProcess() },
                                        modifier = Modifier.testTag("auto_process_switch"),
                                    )
                                }
                            }
                            Surface(
                                color = BasaltSurfaceElevated,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (state.profile.autoSellEnabled) ProfitGreen.copy(alpha = 0.6f) else BasaltBorder,
                                ),
                                modifier = Modifier.weight(1f),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "فروش خودکار",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.profile.autoSellEnabled) ProfitGreen else WarmIvory,
                                        maxLines = 2,
                                        modifier = Modifier.weight(1f).padding(end = 4.dp),
                                    )
                                    Switch(
                                        checked = state.profile.autoSellEnabled,
                                        onCheckedChange = { onToggleAutoSell() },
                                        modifier = Modifier.testTag("auto_sell_switch"),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = onSellAll,
                            colors = ButtonDefaults.buttonColors(containerColor = ProfitGreen, contentColor = BasaltBg),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sell_all_ores_button"),
                        ) {
                            Icon(Icons.Filled.Sell, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("فروش یکجای تمام موجودی انبار", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            items(OreType.entries, key = { it.name }) { ore ->
                val stock = state.oreStock.firstOrNull { it.oreName == ore.name } ?: OreStockEntity(ore.name)
                val rawPrice = GameCatalog.oreUnitPrice(ore, state.profile.stageLevel, stock.marketMultiplier, false)
                val procPrice = GameCatalog.oreUnitPrice(ore, state.profile.stageLevel, stock.marketMultiplier, true)
                val trendingUp = stock.marketMultiplier >= stock.previousMultiplier

                Surface(
                    color = BasaltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, ore.color.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(ore.color),
                                )
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(ore.titleFa, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                                    Text(ore.regionNoteFa, style = MaterialTheme.typography.labelSmall, color = WarmSandMuted)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (trendingUp) Icons.Filled.TrendingUp else Icons.Filled.TrendingDown,
                                    contentDescription = "روند قیمت",
                                    tint = if (trendingUp) ProfitGreen else WarningRed,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = PersianFormat.percent((stock.marketMultiplier * 100).toInt()),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (trendingUp) ProfitGreen else WarningRed,
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Surface(
                                color = BasaltSurfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("ماده خام", style = MaterialTheme.typography.labelSmall, color = WarmSandMuted)
                                    Text(PersianFormat.tons(stock.rawTons), style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                                    Text("${PersianFormat.compactToman(rawPrice)} / تن", style = MaterialTheme.typography.labelSmall, color = OchreGold)
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = BasaltSurfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("فرآوری‌شده", style = MaterialTheme.typography.labelSmall, color = TurquoiseCopper)
                                    Text(PersianFormat.tons(stock.processedTons), style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                                    Text("${PersianFormat.compactToman(procPrice)} / تن", style = MaterialTheme.typography.labelSmall, color = ProfitGreen)
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onProcessOre(ore) },
                                enabled = stock.rawTons >= 0.5,
                                border = BorderStroke(1.dp, TurquoiseCopper),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("process_${ore.name.lowercase()}"),
                            ) {
                                Icon(Icons.Filled.Factory, contentDescription = null, modifier = Modifier.size(15.dp), tint = TurquoiseCopper)
                                Spacer(Modifier.width(4.dp))
                                Text("فرآوری", style = MaterialTheme.typography.labelSmall, color = TurquoiseCopper, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onSellOre(ore, false) },
                                enabled = stock.rawTons >= 0.2,
                                border = BorderStroke(1.dp, OchreGold),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("sell_raw_${ore.name.lowercase()}"),
                            ) {
                                Text("فروش خام", style = MaterialTheme.typography.labelSmall, color = OchreGold, maxLines = 1)
                            }
                            Button(
                                onClick = { onSellOre(ore, true) },
                                enabled = stock.processedTons >= 0.2,
                                colors = ButtonDefaults.buttonColors(containerColor = ProfitGreen, contentColor = BasaltBg),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.1f).height(48.dp).testTag("sell_proc_${ore.name.lowercase()}"),
                            ) {
                                Text("فروش ویژه", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}
