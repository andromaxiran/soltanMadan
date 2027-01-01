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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.GameCatalog
import com.example.ui.components.MineSubScreenHeader
import com.example.ui.theme.BasaltBg
import com.example.ui.theme.BasaltBorder
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.OchreGold
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.TurquoiseCopper
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSandMuted
import com.example.ui.viewmodel.MineUiState
import com.example.util.PersianFormat

@Composable
fun MineMapScreen(
    state: MineUiState,
    onExpandStage: (Int) -> Unit,
    onUpgradeBuilding: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val bannerModel = if (state.profile.stageLevel >= 3) {
        R.drawable.img_stage_metal_mine_1798397615065
    } else {
        R.drawable.img_stage_quarry_1798397615143
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(bannerModel) else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BasaltBg),
    ) {
        MineSubScreenHeader(
            title = "نقشه معدن و توسعه",
            subtitle = "مرحله فعلی: ${state.activeStage.titleFa} (${state.activeStage.regionFa})",
            money = state.profile.money,
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 8f)
                        .clip(RoundedCornerShape(20.dp)),
                ) {
                    AsyncImage(
                        model = bannerModel,
                        contentDescription = if (state.profile.stageLevel >= 3) {
                            stringResource(R.string.cd_stage_metal_mine)
                        } else {
                            stringResource(R.string.cd_stage_quarry)
                        },
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, BasaltBg.copy(alpha = 0.88f)))),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp),
                    ) {
                        Text(state.activeStage.titleFa, style = MaterialTheme.typography.titleLarge, color = OchreGold)
                        Text(state.activeStage.descriptionFa, style = MaterialTheme.typography.bodySmall, color = WarmIvory)
                    }
                }
            }

            item {
                Text("مراحل پنج‌گانه امپراتوری معدنی ایران", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
            }

            items(GameCatalog.stages, key = { it.level }) { stage ->
                val unlocked = state.profile.stageLevel >= stage.level
                val isNext = state.profile.stageLevel + 1 == stage.level
                val canExpand = isNext &&
                    state.profile.totalExtractedTons >= stage.requiredExtractedTons &&
                    state.profile.money >= stage.unlockCost

                Surface(
                    color = BasaltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        1.dp,
                        when {
                            state.profile.stageLevel == stage.level -> OchreGold
                            unlocked -> ProfitGreen.copy(alpha = 0.55f)
                            else -> BasaltBorder
                        }
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when {
                                    unlocked -> Icons.Filled.CheckCircle
                                    isNext -> Icons.Filled.Place
                                    else -> Icons.Filled.Lock
                                },
                                contentDescription = null,
                                tint = when {
                                    unlocked -> ProfitGreen
                                    isNext -> OchreGold
                                    else -> WarmSandMuted
                                },
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("مرحله ${PersianFormat.integer(stage.level)}: ${stage.titleFa}", style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                                Text(stage.regionFa, style = MaterialTheme.typography.labelSmall, color = TurquoiseCopper)
                            }
                            Text(
                                text = "ضریب قیمت ×${PersianFormat.decimal(stage.priceMultiplier, 2)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = OchreGold,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(stage.descriptionFa, style = MaterialTheme.typography.bodySmall, color = WarmSandMuted)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "کانی‌ها: ${stage.ores.joinToString("، ") { it.titleFa }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmIvory,
                        )
                        if (!unlocked) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "شرط بازگشایی: ${PersianFormat.tons(stage.requiredExtractedTons)} استخراج + ${PersianFormat.compactTomanFull(stage.unlockCost)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmSandMuted,
                            )
                            if (isNext) {
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = { onExpandStage(stage.level) },
                                    enabled = canExpand,
                                    colors = ButtonDefaults.buttonColors(containerColor = OchreGold, contentColor = BasaltBg),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("expand_stage_${stage.level}"),
                                ) {
                                    Text("گسترش به ${stage.titleFa}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "تأسیسات و ساختمان‌های معدن",
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmIvory,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BuildingUpgradeRow("CRUSHER", "کارخانه سنگ‌شکن", "افزایش سرعت فرآوری سنگ خام", Icons.Filled.Factory, state.profile.crusherLevel, 8_000_000_000L, onUpgradeBuilding)
                    BuildingUpgradeRow("OFFICE", "ساختمان اداری", "+۸٪ بهره‌وری و قراردادهای بزرگ‌تر", Icons.Filled.Place, state.profile.officeLevel, 6_000_000_000L, onUpgradeBuilding)
                    BuildingUpgradeRow("WAREHOUSE", "انبار مواد معدنی", "+۲٬۵۰۰ تن ظرفیت ذخیره کانی‌ها", Icons.Filled.Inventory2, state.profile.warehouseLevel, 4_500_000_000L, onUpgradeBuilding)
                    BuildingUpgradeRow("GARAGE", "تعمیرگاه", "−۸٪ هزینه تعمیر و استهلاک ماشین‌ها", Icons.Filled.Build, state.profile.garageLevel, 5_500_000_000L, onUpgradeBuilding)
                    BuildingUpgradeRow("PARKING", "پارکینگ ماشین‌آلات", "+۳۵ لیتر مخزن سوخت ناوگان", Icons.Filled.LocalParking, state.profile.parkingLevel, 4_000_000_000L, onUpgradeBuilding)
                }
            }
        }
    }
}

@Composable
private fun BuildingUpgradeRow(
    key: String,
    title: String,
    benefit: String,
    icon: ImageVector,
    level: Int,
    baseCost: Long,
    onUpgrade: (String) -> Unit,
) {
    val cost = GameCatalog.buildingUpgradeCost(baseCost, level)
    Surface(
        color = BasaltSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BasaltBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = title, tint = OchreGold, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("$title (سطح ${PersianFormat.integer(level)})", style = MaterialTheme.typography.titleSmall, color = WarmIvory)
                Text(benefit, style = MaterialTheme.typography.labelSmall, color = WarmSandMuted)
            }
            OutlinedButton(
                onClick = { onUpgrade(key) },
                border = BorderStroke(1.dp, TurquoiseCopper),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp).testTag("upgrade_building_${key.lowercase()}"),
            ) {
                Icon(Icons.Filled.Upgrade, contentDescription = null, tint = TurquoiseCopper, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(PersianFormat.compactToman(cost), style = MaterialTheme.typography.labelSmall, color = TurquoiseCopper)
            }
        }
    }
}
