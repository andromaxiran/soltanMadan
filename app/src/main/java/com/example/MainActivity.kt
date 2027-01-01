package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import com.example.data.model.ScreenRoute
import com.example.ui.components.MineBottomBar
import com.example.ui.components.MineSideRail
import com.example.ui.screens.ExplorationScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MineMapScreen
import com.example.ui.screens.MineScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.WarehouseScreen
import com.example.ui.screens.WorkersScreen
import com.example.ui.theme.BasaltBg
import com.example.ui.theme.BasaltSurfaceElevated
import com.example.ui.theme.OchreGold
import com.example.ui.theme.SultanMineTheme
import com.example.ui.theme.WarmIvory
import com.example.ui.viewmodel.MineViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MineViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SultanMineTheme {
                SultanMineApp(
                    viewModel = viewModel,
                    activityResultRegistry = activityResultRegistry,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResumed()
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppPaused()
    }
}

@Composable
private fun SultanMineApp(
    viewModel: MineViewModel,
    activityResultRegistry: ActivityResultRegistry,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var lastShownMessage by remember { mutableStateOf("") }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (!msg.isNullOrBlank()) {
            lastShownMessage = msg
            delay(2400L)
            viewModel.clearStatusMessage()
        }
    }

    if (!state.isReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BasaltBg),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = OchreGold)
        }
        return
    }

    // Full-bleed Main Menu without bottom chrome
    if (state.currentRoute == ScreenRoute.MAIN_MENU) {
        MainMenuScreen(
            state = state,
            onPlay = { viewModel.navigateTo(ScreenRoute.MINE) },
            onNavigate = { viewModel.navigateTo(it) },
            onToggleSound = { viewModel.toggleSound() },
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = BasaltBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!isExpanded) {
                    MineBottomBar(
                        currentRoute = state.currentRoute,
                        onSelect = { viewModel.navigateTo(it) },
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isExpanded) {
                    MineSideRail(
                        currentRoute = state.currentRoute,
                        onSelect = { viewModel.navigateTo(it) },
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Crossfade(
                        targetState = state.currentRoute,
                        animationSpec = tween(220),
                        modifier = Modifier.fillMaxSize(),
                        label = "screen_crossfade",
                    ) { route ->
                    when (route) {
                        ScreenRoute.MAIN_MENU -> Unit
                        ScreenRoute.MINE -> MineScreen(
                            state = state,
                            onBlockTap = { viewModel.tapQuarryBlock(it) },
                            onClearOverburden = { viewModel.clearOverburdenBench() },
                            onRefuel = { viewModel.refuelTank() },
                            onBoost = { viewModel.activateShiftTurboBoost() },
                            onClaimCrate = { viewModel.claimBonusSupplyCrate() },
                            onCycleWeather = { viewModel.cycleWeather() },
                            onToggleDayNight = { viewModel.toggleDayNight() },
                            onNavigate = { viewModel.navigateTo(it) },
                            onDismissOffline = { viewModel.dismissOfflineBanner() },
                        )
                        ScreenRoute.EXPLORATION -> ExplorationScreen(
                            state = state,
                            onPerformStep = { zoneId, step -> viewModel.performExplorationStep(zoneId, step) },
                            onBack = { viewModel.navigateBack() },
                        )
                        ScreenRoute.SHOP -> ShopScreen(
                            state = state,
                            onBuy = { viewModel.buyMachine(it) },
                            onUpgrade = { viewModel.upgradeMachine(it) },
                            onRepair = { viewModel.repairMachine(it) },
                            onBuySpecialPack = { viewModel.buySpecialPack(it) },
                            onBuyCoinPackBazaar = { sku -> viewModel.buyCoinPackViaBazaar(activityResultRegistry, sku) },
                            onReconnectBazaar = { viewModel.reconnectBazaar() },
                            onExchangeCoins = { exId -> viewModel.exchangeCoinsForMoney(exId) },
                            onBack = { viewModel.navigateBack() },
                        )
                        ScreenRoute.WORKERS -> WorkersScreen(
                            state = state,
                            onHire = { viewModel.hireWorker(it) },
                            onTrain = { viewModel.trainWorker(it) },
                            onDismiss = { viewModel.dismissWorker(it) },
                            onBack = { viewModel.navigateBack() },
                        )
                        ScreenRoute.WAREHOUSE -> WarehouseScreen(
                            state = state,
                            onProcessOre = { viewModel.processOreNow(it) },
                            onSellOre = { ore, proc -> viewModel.sellOre(ore, proc) },
                            onSellAll = { viewModel.sellAllOres() },
                            onToggleAutoProcess = { viewModel.toggleAutoProcess() },
                            onToggleAutoSell = { viewModel.toggleAutoSell() },
                            onBack = { viewModel.navigateBack() },
                        )
                        ScreenRoute.FINANCE -> FinanceScreen(
                            state = state,
                            onBack = { viewModel.navigateBack() },
                        )
                        ScreenRoute.MISSIONS -> MissionsScreen(
                            state = state,
                            onClaimMission = { viewModel.claimMission(it) },
                            onClaimCrate = { viewModel.claimBonusSupplyCrate() },
                            onBack = { viewModel.navigateBack() },
                        )
                        ScreenRoute.MAP -> MineMapScreen(
                            state = state,
                            onExpandStage = { viewModel.expandToStage(it) },
                            onUpgradeBuilding = { viewModel.upgradeBuilding(it) },
                            onBack = { viewModel.navigateBack() },
                        )
                        ScreenRoute.SETTINGS -> SettingsScreen(
                            state = state,
                            onToggleDayNight = { viewModel.toggleDayNight() },
                            onToggleWeatherEnabled = { viewModel.toggleWeatherEnabled() },
                            onSelectWeather = { viewModel.setWeather(it) },
                            onToggleSound = { viewModel.toggleSound() },
                            onToggleMusic = { viewModel.toggleMusic() },
                            onToggleAutoProcess = { viewModel.toggleAutoProcess() },
                            onManualSave = { viewModel.manualSave() },
                            onResetGame = { viewModel.resetAllProgress() },
                            onBack = { viewModel.navigateBack() },
                        )
                        }
                    }

                    val topOffset = if (state.currentRoute == ScreenRoute.MINE) 132.dp else 72.dp
                    androidx.compose.animation.AnimatedVisibility(
                        visible = !state.statusMessage.isNullOrBlank(),
                        enter = slideInVertically(animationSpec = tween(220)) { -it / 2 } + fadeIn(tween(180)),
                        exit = slideOutVertically(animationSpec = tween(180)) { -it / 2 } + fadeOut(tween(160)),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = topOffset, start = 14.dp, end = 14.dp),
                    ) {
                        Surface(
                            onClick = { viewModel.clearStatusMessage() },
                            color = BasaltSurfaceElevated.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, OchreGold.copy(alpha = 0.65f)),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .widthIn(max = 520.dp)
                                .fillMaxWidth()
                                .testTag("top_status_banner"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = null,
                                    tint = OchreGold,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = state.statusMessage ?: lastShownMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmIvory,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "بستن پیام",
                                    tint = WarmIvory.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
