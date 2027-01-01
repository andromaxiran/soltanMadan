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
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.billing.BazaarConnectionState
import com.example.billing.BazaarStoreCatalog
import com.example.billing.CoinExchangeSpec
import com.example.billing.CoinPackSpec
import com.example.data.local.MachineEntity
import com.example.data.model.GameCatalog
import com.example.data.model.MachineType
import com.example.ui.components.MineSubScreenHeader
import com.example.ui.components.StatBarRow
import com.example.ui.components.machineIconFor
import com.example.ui.theme.BasaltBg
import com.example.ui.theme.BasaltBorder
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.BasaltSurfaceElevated
import com.example.ui.theme.FuelAmber
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.OchreGold
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.TerracottaIron
import com.example.ui.theme.TurquoiseCopper
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSandMuted
import com.example.ui.theme.WarningRed
import com.example.ui.viewmodel.MineUiState
import com.example.util.PersianFormat

@Composable
fun ShopScreen(
    state: MineUiState,
    onBuy: (MachineType) -> Unit,
    onUpgrade: (MachineType) -> Unit,
    onRepair: (MachineType) -> Unit,
    onBuySpecialPack: (String) -> Unit,
    onBuyCoinPackBazaar: (String) -> Unit,
    onReconnectBazaar: () -> Unit,
    onExchangeCoins: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableIntStateOf(0) }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_shop_machinery_1798397615878) else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BasaltBg),
    ) {
        MineSubScreenHeader(
            title = "فروشگاه ماشین‌آلات و سکه",
            subtitle = "${PersianFormat.integer(state.metrics.totalMachines)} ماشین فعال • ${PersianFormat.integer(state.profile.coins)} سکه طلایی",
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
                        .aspectRatio(16f / 7.5f)
                        .clip(RoundedCornerShape(20.dp)),
                ) {
                    AsyncImage(
                        model = R.drawable.img_shop_machinery_1798397615878,
                        contentDescription = stringResource(R.string.cd_shop_machinery),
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
                        Text("ناوگان سنگین معدن‌داری", style = MaterialTheme.typography.titleLarge, color = WarmIvory)
                        Text("خرید، ارتقا و تعمیر ۹ نوع ماشین‌آلات تخصصی", style = MaterialTheme.typography.bodySmall, color = WarmSandMuted)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = { Text("ماشین‌آلات (۹)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OchreGold,
                            selectedLabelColor = BasaltBg,
                        ),
                        modifier = Modifier.testTag("shop_tab_machines"),
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = { Text("بسته‌ها") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TurquoiseCopper,
                            selectedLabelColor = BasaltBg,
                        ),
                        modifier = Modifier.testTag("shop_tab_special"),
                    )
                    FilterChip(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        label = { Text("سکه (کافه‌بازار)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ProfitGreen,
                            selectedLabelColor = BasaltBg,
                        ),
                        modifier = Modifier.testTag("shop_tab_bazaar_coins"),
                    )
                }
            }

            if (selectedTab == 0) {
                items(MachineType.entries, key = { it.name }) { type ->
                    val entity = state.machines.firstOrNull { it.typeName == type.name }
                        ?: MachineEntity(type.name, 0, 1, 100f)
                    MachineShopCard(
                        type = type,
                        entity = entity,
                        stageLevel = state.profile.stageLevel,
                        money = state.profile.money,
                        onBuy = { onBuy(type) },
                        onUpgrade = { onUpgrade(type) },
                        onRepair = { onRepair(type) },
                    )
                }
            } else if (selectedTab == 1) {
                item {
                    SpecialPackCard(
                        title = "بیل ویژه زرین «کاوه»",
                        description = "افزایش ۳۵ درصدی قدرت استخراج دستی و تناژ کشف‌شده از هر بلوک سنگی.",
                        price = 25_000_000_000L,
                        owned = state.profile.goldenRigOwned,
                        accent = OchreGold,
                        onBuy = { onBuySpecialPack("GOLDEN_RIG") },
                        tag = "pack_golden_rig",
                    )
                }
                item {
                    SpecialPackCard(
                        title = "مخزن سوخت صنعتی اضافه",
                        description = "افزایش ۱۲۰ لیتری ظرفیت مخزن سوخت و پر کردن فوری کل ذخیره سوخت.",
                        price = 12_000_000_000L,
                        owned = state.profile.premiumFuelTankOwned,
                        accent = FuelAmber,
                        onBuy = { onBuySpecialPack("FUEL_TANK") },
                        tag = "pack_fuel_tank",
                    )
                }
                item {
                    SpecialPackCard(
                        title = "بسته مدیریت پیشرفته معدن",
                        description = "افزایش ۲۵ درصدی بهره‌وری کل ماشین‌آلات و تجربه مدیریتی بدون وقفه.",
                        price = 40_000_000_000L,
                        owned = state.profile.vipManagementOwned,
                        accent = TurquoiseCopper,
                        onBuy = { onBuySpecialPack("VIP_MANAGEMENT") },
                        tag = "pack_vip_management",
                    )
                }
            } else {
                item {
                    BazaarStatusCard(
                        bazaarState = state.bazaarState,
                        coins = state.profile.coins,
                        onReconnect = onReconnectBazaar,
                    )
                }
                item {
                    Text(
                        text = "خرید سکه از پرداخت درون‌برنامه‌ای کافه‌بازار",
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmIvory,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                items(BazaarStoreCatalog.coinPacks, key = { it.sku }) { pack ->
                    BazaarCoinPackCard(
                        pack = pack,
                        onBuy = { onBuyCoinPackBazaar(pack.sku) },
                    )
                }
                item {
                    Text(
                        text = "تبدیل سکه به پول معدن برای خرید ماشین‌آلات",
                        style = MaterialTheme.typography.titleMedium,
                        color = OchreGold,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                items(BazaarStoreCatalog.exchanges, key = { it.id }) { ex ->
                    CoinExchangeCard(
                        exchange = ex,
                        currentCoins = state.profile.coins,
                        onExchange = { onExchangeCoins(ex.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MachineShopCard(
    type: MachineType,
    entity: MachineEntity,
    stageLevel: Int,
    money: Long,
    onBuy: () -> Unit,
    onUpgrade: () -> Unit,
    onRepair: () -> Unit,
) {
    val unlocked = stageLevel >= type.unlockStage
    val buyPrice = GameCatalog.machineBuyPrice(type, entity.ownedCount)
    val upgradePrice = GameCatalog.machineUpgradePrice(type, entity.upgradeLevel)
    val condColor = when {
        entity.condition >= 70f -> ProfitGreen
        entity.condition >= 40f -> FuelAmber
        else -> WarningRed
    }

    Surface(
        color = BasaltSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = if (unlocked) {
                Brush.linearGradient(listOf(OchreGold.copy(alpha = 0.45f), BasaltBorder, TurquoiseCopper.copy(alpha = 0.30f)))
            } else {
                Brush.linearGradient(listOf(BasaltBorder.copy(alpha = 0.35f), BasaltBorder.copy(alpha = 0.25f)))
            },
        ),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (unlocked) OchreGold.copy(alpha = 0.55f) else BasaltBorder.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            brush = if (unlocked) {
                                Brush.radialGradient(listOf(OchreGold.copy(alpha = 0.28f), BasaltSurfaceElevated))
                            } else {
                                Brush.radialGradient(listOf(BasaltSurfaceElevated, BasaltBg))
                            },
                            shape = RoundedCornerShape(16.dp),
                        ),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (unlocked) machineIconFor(type) else Icons.Filled.Lock,
                            contentDescription = type.titleFa,
                            tint = if (unlocked) OchreGold else WarmSandMuted,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(type.titleFa, style = MaterialTheme.typography.titleMedium, color = WarmIvory)
                    Text(type.roleFa, style = MaterialTheme.typography.bodySmall, color = WarmSandMuted)
                }
                Surface(
                    color = if (entity.ownedCount > 0) TurquoiseCopper.copy(alpha = 0.18f) else BasaltSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(
                        text = if (unlocked) {
                            "${PersianFormat.integer(entity.ownedCount)} عدد • س${PersianFormat.integer(entity.upgradeLevel)}"
                        } else {
                            "مرحله ${PersianFormat.integer(type.unlockStage)}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (entity.ownedCount > 0) TurquoiseCopper else WarmSandMuted,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // 7 Specs cleanly visualized
            StatBarRow("قدرت", type.power, OchreGold)
            Spacer(Modifier.height(3.dp))
            StatBarRow("ظرفیت بار", type.capacity, TurquoiseCopper)
            Spacer(Modifier.height(3.dp))
            StatBarRow("سرعت", type.speed, InfoBlue)
            Spacer(Modifier.height(3.dp))
            StatBarRow("بهره‌وری", type.efficiency, ProfitGreen)

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("مصرف سوخت: ${PersianFormat.decimal(type.fuelPerMin, 1)} لیتر/دقیقه", style = MaterialTheme.typography.labelSmall, color = WarmSandMuted)
                Text("هزینه تعمیر پایه: ${PersianFormat.compactToman(type.repairCost)}", style = MaterialTheme.typography.labelSmall, color = TerracottaIron)
            }

            if (entity.ownedCount > 0) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("سلامت ناوگان:", style = MaterialTheme.typography.labelSmall, color = WarmSandMuted)
                    Spacer(Modifier.width(8.dp))
                    LinearProgressIndicator(
                        progress = { (entity.condition / 100f).coerceIn(0f, 1f) },
                        color = condColor,
                        trackColor = BasaltSurfaceElevated,
                        modifier = Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(4.dp)),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(PersianFormat.percent(entity.condition.toInt()), style = MaterialTheme.typography.labelSmall, color = condColor)
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onBuy,
                    enabled = unlocked,
                    colors = ButtonDefaults.buttonColors(containerColor = OchreGold, contentColor = BasaltBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1.2f).height(48.dp).testTag("buy_${type.name.lowercase()}"),
                ) {
                    Text(
                        text = if (unlocked) "خرید (${PersianFormat.compactToman(buyPrice)})" else "قفل مرحله ${PersianFormat.integer(type.unlockStage)}",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                    )
                }
                if (entity.ownedCount > 0) {
                    OutlinedButton(
                        onClick = onUpgrade,
                        border = BorderStroke(1.dp, if (money >= upgradePrice) TurquoiseCopper else BasaltBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("upgrade_${type.name.lowercase()}"),
                    ) {
                        Icon(Icons.Filled.Upgrade, contentDescription = null, modifier = Modifier.size(16.dp), tint = TurquoiseCopper)
                        Spacer(Modifier.width(3.dp))
                        Text(PersianFormat.compactToman(upgradePrice), style = MaterialTheme.typography.labelSmall, color = TurquoiseCopper, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onRepair,
                        border = BorderStroke(1.dp, if (entity.condition < 99f) FuelAmber else BasaltBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp).testTag("repair_${type.name.lowercase()}"),
                    ) {
                        Icon(Icons.Filled.Build, contentDescription = "تعمیر", modifier = Modifier.size(16.dp), tint = FuelAmber)
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecialPackCard(
    title: String,
    description: String,
    price: Long,
    owned: Boolean,
    accent: Color,
    onBuy: () -> Unit,
    tag: String,
) {
    Surface(
        color = BasaltSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, color = WarmIvory, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = WarmSandMuted)
            Spacer(Modifier.height(10.dp))
            if (owned) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ProfitGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("فعال و خریداری‌شده", style = MaterialTheme.typography.labelMedium, color = ProfitGreen)
                }
            } else {
                Button(
                    onClick = onBuy,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = BasaltBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag(tag),
                ) {
                    Text("فعال‌سازی (${PersianFormat.compactTomanFull(price)})", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun BazaarStatusCard(
    bazaarState: BazaarConnectionState,
    coins: Int,
    onReconnect: () -> Unit,
) {
    val (statusText, statusColor) = when (bazaarState) {
        is BazaarConnectionState.Connected -> "متصل به درگاه پرداخت کافه‌بازار" to ProfitGreen
        is BazaarConnectionState.Connecting -> "در حال اتصال به کافه‌بازار..." to OchreGold
        is BazaarConnectionState.KeyMissing -> "کلید RSA کافه‌بازار در تنظیمات Secrets وارد نشده است" to FuelAmber
        is BazaarConnectionState.BazaarNotInstalled -> "اپلیکیشن کافه‌بازار روی این دستگاه نصب نیست" to WarningRed
        is BazaarConnectionState.Failed -> "خطای اتصال: ${bazaarState.reasonFa}" to WarningRed
        is BazaarConnectionState.Idle -> "آماده اتصال به پرداخت کافه‌بازار" to WarmSandMuted
    }

    Surface(
        color = BasaltSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = OchreGold, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("موجودی سکه: ${PersianFormat.integer(coins)} سکه", style = MaterialTheme.typography.titleMedium, color = OchreGold, fontWeight = FontWeight.Bold)
                        Text(statusText, style = MaterialTheme.typography.labelSmall, color = statusColor)
                    }
                }
                OutlinedButton(
                    onClick = onReconnect,
                    border = BorderStroke(1.dp, statusColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("bazaar_reconnect_button"),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "اتصال مجدد", tint = statusColor, modifier = Modifier.size(16.dp))
                }
            }
            Text(
                text = "با پول حاصل از فروش سنگ معدن می‌توانید مستقیم ماشین‌آلات بخرید، یا برای تسریع رشد، از پرداخت امن درون‌برنامه‌ای کافه‌بازار سکه تهیه کنید.",
                style = MaterialTheme.typography.bodySmall,
                color = WarmSandMuted,
            )
        }
    }
}

@Composable
private fun BazaarCoinPackCard(
    pack: CoinPackSpec,
    onBuy: () -> Unit,
) {
    Surface(
        color = BasaltSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, OchreGold.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = OchreGold.copy(alpha = 0.16f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(50.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = OchreGold, modifier = Modifier.size(26.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(pack.titleFa, style = MaterialTheme.typography.titleSmall, color = WarmIvory, fontWeight = FontWeight.Bold)
                    if (pack.badgeFa != null) {
                        Spacer(Modifier.width(6.dp))
                        Surface(color = ProfitGreen.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                            Text(pack.badgeFa, style = MaterialTheme.typography.labelSmall, color = ProfitGreen, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
                Text("کد محصول کافه‌بازار: ${pack.sku}", style = MaterialTheme.typography.labelSmall, color = WarmSandMuted)
            }
            Button(
                onClick = onBuy,
                colors = ButtonDefaults.buttonColors(containerColor = ProfitGreen, contentColor = BasaltBg),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp).testTag("buy_coin_${pack.sku}"),
            ) {
                Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(pack.priceLabelFa, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
    }
}

@Composable
private fun CoinExchangeCard(
    exchange: CoinExchangeSpec,
    currentCoins: Int,
    onExchange: () -> Unit,
) {
    val canAfford = currentCoins >= exchange.coinsCost
    Surface(
        color = BasaltSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (canAfford) TurquoiseCopper.copy(alpha = 0.6f) else BasaltBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.CurrencyExchange, contentDescription = null, tint = TurquoiseCopper, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(exchange.labelFa, style = MaterialTheme.typography.bodySmall, color = WarmIvory, modifier = Modifier.weight(1f))
            OutlinedButton(
                onClick = onExchange,
                enabled = canAfford,
                border = BorderStroke(1.dp, if (canAfford) TurquoiseCopper else BasaltBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp).testTag("exchange_${exchange.id}"),
            ) {
                Text("تبدیل", style = MaterialTheme.typography.labelMedium, color = if (canAfford) TurquoiseCopper else WarmSandMuted)
            }
        }
    }
}
