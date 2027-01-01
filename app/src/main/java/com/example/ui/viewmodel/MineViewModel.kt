package com.example.ui.viewmodel

import android.app.Application
import androidx.activity.result.ActivityResultRegistry
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MineAudioEngine
import com.example.billing.BazaarBillingManager
import com.example.billing.BazaarConnectionState
import com.example.billing.BazaarStoreCatalog
import com.example.data.local.GameProfileEntity
import com.example.data.local.LedgerEntryEntity
import com.example.data.local.MachineEntity
import com.example.data.local.MissionEntity
import com.example.data.local.OreStockEntity
import com.example.data.local.QuarryBlockEntity
import com.example.data.local.SultanMineDatabase
import com.example.data.local.WorkerEntity
import com.example.data.local.ExplorationSiteEntity
import com.example.data.model.ContractSpec
import com.example.data.model.ExplorationCatalog
import com.example.data.model.ExplorationStep
import com.example.data.model.GameCatalog
import com.example.data.model.MachineType
import com.example.data.model.MissionType
import com.example.data.model.OreType
import com.example.data.model.ScreenRoute
import com.example.data.model.StageSpec
import com.example.data.model.WeatherMode
import com.example.data.model.WorkerRole
import com.example.data.repository.GameRepository
import com.example.util.PersianFormat
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

data class FloatingTextEvent(
    val id: Long,
    val text: String,
    val blockId: Int,
    val colorHex: Long,
    val createdAt: Long = System.currentTimeMillis(),
)

data class MineMetrics(
    val extractionPerSec: Double = 0.0,
    val haulPerSec: Double = 0.0,
    val processPerSec: Double = 0.0,
    val effectiveProductionPerSec: Double = 0.0,
    val fuelPerMin: Double = 0.0,
    val totalMachines: Int = 0,
    val totalWorkers: Int = 0,
    val dailyWages: Long = 0L,
    val totalOreReserveTons: Double = 0.0,
    val warehouseCapacityTons: Double = 5_000.0,
    val estimatedDailyRevenue: Long = 0L,
    val estimatedDailyExpense: Long = 0L,
    val isBoostActive: Boolean = false,
    val boostRemainingSec: Int = 0,
    val boostCooldownSec: Int = 0,
    val crateReadyInSec: Int = 0,
)

data class MineUiState(
    val isReady: Boolean = false,
    val currentRoute: ScreenRoute = ScreenRoute.MAIN_MENU,
    val backStack: List<ScreenRoute> = listOf(ScreenRoute.MAIN_MENU),
    val profile: GameProfileEntity = GameProfileEntity(),
    val machines: List<MachineEntity> = emptyList(),
    val oreStock: List<OreStockEntity> = emptyList(),
    val missions: List<MissionEntity> = emptyList(),
    val ledger: List<LedgerEntryEntity> = emptyList(),
    val blocks: List<QuarryBlockEntity> = emptyList(),
    val workers: List<WorkerEntity> = emptyList(),
    val explorationSites: List<ExplorationSiteEntity> = emptyList(),
    val metrics: MineMetrics = MineMetrics(),
    val selectedBlockId: Int? = null,
    val statusMessage: String? = null,
    val offlineEarnedText: String? = null,
    val floatingEvents: List<FloatingTextEvent> = emptyList(),
    val lastHitTimestamp: Long = 0L,
    val lastHitBlockId: Int = -1,
    val activeStage: StageSpec = GameCatalog.stages.first(),
    val activeContract: ContractSpec = GameCatalog.contracts.first(),
    val lastAutoSaveText: String = "ذخیره خودکار فعال",
    val bazaarState: BazaarConnectionState = BazaarConnectionState.Idle,
)

class MineViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SultanMineDatabase.getInstance(application)
    private val repo = GameRepository(db.sultanMineDao())
    val audio = MineAudioEngine()
    val bazaarBilling = BazaarBillingManager(application)

    private val _uiState = MutableStateFlow(MineUiState())
    val uiState: StateFlow<MineUiState> = _uiState.asStateFlow()

    private var simJob: Job? = null
    private var eventSeq = 1L
    private var tickAccumulator = 0
    private var truckProgressAccum = 0.0
    private var autoSellLedgerAccum = 0L
    private var isInForeground = true
    private var offlineChecked = false

    init {
        viewModelScope.launch {
            repo.ensureInitialized()
            observeDatabase()
            startSimulationLoop()
        }
        viewModelScope.launch {
            bazaarBilling.connectionState.collect { bState ->
                _uiState.update { it.copy(bazaarState = bState) }
            }
        }
        bazaarBilling.connect()
    }

    private fun observeDatabase() {
        viewModelScope.launch {
            combine(
                repo.profileFlow,
                repo.machinesFlow,
                repo.oreStockFlow,
                repo.missionsFlow,
                repo.ledgerFlow,
            ) { profile, machines, stock, missions, ledger ->
                Tuple5(profile, machines, stock, missions, ledger)
            }.combine(
                combine(repo.blocksFlow, repo.workersFlow, repo.explorationSitesFlow) { blocks, workers, expSites ->
                    Triple(blocks, workers, expSites)
                }
            ) { t5, (blocks, workers, expSites) ->
                val p = t5.a ?: GameProfileEntity()
                audio.soundEnabled = p.soundEnabled
                audio.musicEnabled = p.musicEnabled
                val metrics = calculateMetrics(p, t5.b, t5.c, workers)
                val stage = GameCatalog.stageFor(p.stageLevel)
                val contract = GameCatalog.contracts.firstOrNull { it.id == p.activeContractId }
                    ?: GameCatalog.contracts.first()
                _uiState.update { prev ->
                    prev.copy(
                        isReady = true,
                        profile = p,
                        machines = t5.b,
                        oreStock = t5.c,
                        missions = t5.d,
                        ledger = t5.e,
                        blocks = blocks,
                        workers = workers,
                        explorationSites = expSites,
                        metrics = metrics,
                        activeStage = stage,
                        activeContract = contract,
                    )
                }
                if (!offlineChecked && t5.b.isNotEmpty()) {
                    offlineChecked = true
                    applyOfflineEarningsIfNeeded(p, t5.b, workers)
                }
            }.collect { }
        }
    }

    private suspend fun applyOfflineEarningsIfNeeded(
        profile: GameProfileEntity,
        machines: List<MachineEntity>,
        workers: List<WorkerEntity>,
    ) {
        val elapsedSec = ((System.currentTimeMillis() - profile.lastSavedAt) / 1000L).toInt()
        if (elapsedSec < 45) return
        val cappedSec = elapsedSec.coerceAtMost(7200)
        val m = calculateMetrics(profile, machines, emptyList(), workers)
        if (m.effectiveProductionPerSec <= 0.0) return
        val gainedTons = (m.effectiveProductionPerSec * cappedSec * 0.25).coerceAtMost(85.0)
        if (gainedTons < 0.8) return
        val stageOre = GameCatalog.stageFor(profile.stageLevel).ores.firstOrNull() ?: OreType.LIMESTONE
        val cashBonus = (gainedTons * stageOre.baseRawPrice * 0.45).toLong()
        val updated = profile.copy(
            money = profile.money + cashBonus,
            totalExtractedTons = profile.totalExtractedTons + gainedTons,
            lifetimeRevenue = profile.lifetimeRevenue + cashBonus,
            lastSavedAt = System.currentTimeMillis(),
        )
        repo.saveProfile(updated)
        repo.addLedger(updated.dayNumber, "تولید خودکار زمان خروج", "درآمد آفلاین", cashBonus, true)
        _uiState.update {
            it.copy(
                offlineEarnedText = "در زمان نبود شما ${PersianFormat.tons(gainedTons)} استخراج و ${PersianFormat.compactTomanFull(cashBonus)} درآمد کسب شد!",
            )
        }
    }

    fun dismissOfflineBanner() {
        _uiState.update { it.copy(offlineEarnedText = null) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun postMessage(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    fun navigateTo(route: ScreenRoute) {
        _uiState.update { state ->
            if (state.currentRoute == route) state
            else state.copy(
                currentRoute = route,
                backStack = if (route == ScreenRoute.MAIN_MENU) listOf(ScreenRoute.MAIN_MENU)
                else state.backStack + route,
            )
        }
        val state = _uiState.value
        audio.setAmbientActive(state.currentRoute != ScreenRoute.MAIN_MENU && state.profile.musicEnabled && isInForeground)
    }

    fun navigateBack(): Boolean {
        val state = _uiState.value
        if (state.currentRoute == ScreenRoute.MAIN_MENU) return false
        val newStack = if (state.backStack.size > 1) state.backStack.dropLast(1) else listOf(ScreenRoute.MAIN_MENU)
        val target = newStack.last()
        _uiState.update { it.copy(currentRoute = target, backStack = newStack) }
        audio.setAmbientActive(target != ScreenRoute.MAIN_MENU && state.profile.musicEnabled && isInForeground)
        return true
    }

    fun onAppResumed() {
        isInForeground = true
        val state = _uiState.value
        audio.setAmbientActive(state.currentRoute != ScreenRoute.MAIN_MENU && state.profile.musicEnabled)
    }

    fun onAppPaused() {
        isInForeground = false
        audio.setAmbientActive(false)
        viewModelScope.launch {
            repo.getProfileOnce()?.let { p ->
                repo.saveProfile(p.copy(lastSavedAt = System.currentTimeMillis()))
            }
        }
    }

    private fun startSimulationLoop() {
        simJob?.cancel()
        simJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                if (!isInForeground) continue
                val state = _uiState.value
                if (!state.isReady || state.currentRoute == ScreenRoute.MAIN_MENU) continue
                runGameTick()
            }
        }
    }

    private suspend fun runGameTick() {
        tickAccumulator++
        var profile = repo.getProfileOnce() ?: return
        val machines = repo.getMachinesOnce().toMutableList()
        val stockList = repo.getOreStockOnce().toMutableList()
        val workers = repo.getWorkersOnce()
        val metrics = calculateMetrics(profile, machines, stockList, workers)
        val now = System.currentTimeMillis()

        // Day/night progression (1 full day ~ 160 ticks)
        var newTime = profile.timeOfDay
        var newDay = profile.dayNumber
        var dailyRev = profile.dailyRevenue
        var dailyExp = profile.dailyExpense
        var dailyExt = profile.dailyExtracted
        if (profile.dayNightEnabled) {
            newTime += 1f / 160f
            if (newTime >= 1f) {
                newTime -= 1f
                newDay += 1
                // Charge daily worker wages & rotate market prices
                val wages = metrics.dailyWages
                if (wages > 0L) {
                    profile = profile.copy(money = (profile.money - wages).coerceAtLeast(0L))
                    dailyExp += wages
                    repo.addLedger(newDay, "حقوق روزانه کارگران معدن", "حقوق", wages, false)
                }
                rotateMarketPrices(stockList, profile.stageLevel)
                repo.saveOreStock(stockList)
                dailyRev = 0L
                dailyExp = 0L
                dailyExt = 0.0
            }
        }

        // Auto mining when fuel > 0
        var newFuel = profile.fuelReserve
        var totalExtracted = profile.totalExtractedTons
        var trucksLoaded = profile.trucksLoaded
        var processedTotal = profile.processedTotalTons
        var contractProg = profile.activeContractProgress
        var contractId = profile.activeContractId
        var money = profile.money
        var lifetimeRev = profile.lifetimeRevenue
        var xp = profile.xp

        val fuelConsumption = metrics.fuelPerMin / 60.0
        val hasFuel = newFuel > 0.2 || fuelConsumption <= 0.0
        val efficiencyFactor = if (hasFuel) 1.0 else 0.18 // Reduced limp mode if fuel empties
        val prod = metrics.effectiveProductionPerSec * efficiencyFactor

        if (prod > 0.0) {
            val stageOres = GameCatalog.stageFor(profile.stageLevel).ores
            val primaryOre = stageOres[(tickAccumulator / 4) % stageOres.size]
            val idx = stockList.indexOfFirst { it.oreName == primaryOre.name }
            if (idx >= 0) {
                val room = (metrics.warehouseCapacityTons - metrics.totalOreReserveTons).coerceAtLeast(0.0)
                val added = min(prod, room)
                if (added > 0.0) {
                    val cur = stockList[idx]
                    stockList[idx] = cur.copy(
                        rawTons = cur.rawTons + added,
                        totalExtractedTons = cur.totalExtractedTons + added,
                    )
                    totalExtracted += added
                    dailyExt += added
                    truckProgressAccum += added
                    if (truckProgressAccum >= 3.2) {
                        val trips = (truckProgressAccum / 3.2).toInt()
                        truckProgressAccum -= trips * 3.2
                        trucksLoaded += trips
                    }
                    val activeContract = GameCatalog.contracts.firstOrNull { it.id == contractId }
                    if (activeContract != null && activeContract.oreType == primaryOre) {
                        contractProg += added
                    } else if (activeContract != null) {
                        contractProg += added * 0.25
                    }
                }
            }
            newFuel = (newFuel - fuelConsumption).coerceAtLeast(0.0)
        }

        // Auto-process via Crusher/Conveyor
        if (profile.autoProcessEnabled && metrics.processPerSec > 0.0) {
            var remainingProc = metrics.processPerSec * efficiencyFactor
            for (i in stockList.indices) {
                if (remainingProc <= 0.0) break
                val item = stockList[i]
                if (item.rawTons > 0.05) {
                    val amount = min(item.rawTons, remainingProc)
                    stockList[i] = item.copy(
                        rawTons = item.rawTons - amount,
                        processedTons = item.processedTons + amount,
                    )
                    remainingProc -= amount
                    processedTotal += amount
                }
            }
        }

        // Auto-sell accumulated ore stock when enabled
        if (profile.autoSellEnabled) {
            var tickEarned = 0L
            for (i in stockList.indices) {
                val item = stockList[i]
                val ore = OreType.valueOf(item.oreName)
                var newRaw = item.rawTons
                var newProc = item.processedTons
                if (newProc >= 0.5) {
                    val unitPrice = GameCatalog.oreUnitPrice(ore, profile.stageLevel, item.marketMultiplier, true)
                    tickEarned += (newProc * unitPrice).toLong()
                    newProc = 0.0
                }
                if (!profile.autoProcessEnabled && newRaw >= 0.5) {
                    val unitPrice = GameCatalog.oreUnitPrice(ore, profile.stageLevel, item.marketMultiplier, false)
                    tickEarned += (newRaw * unitPrice).toLong()
                    newRaw = 0.0
                }
                if (newRaw != item.rawTons || newProc != item.processedTons) {
                    stockList[i] = item.copy(rawTons = newRaw, processedTons = newProc)
                }
            }
            if (tickEarned > 0L) {
                money += tickEarned
                lifetimeRev += tickEarned
                dailyRev += tickEarned
                xp += 2
                autoSellLedgerAccum += tickEarned
            }
            if (autoSellLedgerAccum > 0L && tickAccumulator % 10 == 0) {
                repo.addLedger(newDay, "فروش خودکار مواد معدنی انبار", "فروش خودکار", autoSellLedgerAccum, true)
                autoSellLedgerAccum = 0L
            }
        }

        // Gentle machine wear
        val engineerSave = workerBonus(workers, WorkerRole.ENGINEER, true) + (profile.garageLevel - 1) * 0.07
        val wearFactor = (1.0 - engineerSave).coerceIn(0.35, 1.0)
        if (tickAccumulator % 5 == 0) {
            for (i in machines.indices) {
                val m = machines[i]
                if (m.ownedCount > 0) {
                    val spec = MachineType.valueOf(m.typeName)
                    val drop = (spec.wearPerMin / 12.0 * wearFactor).toFloat()
                    machines[i] = m.copy(condition = (m.condition - drop).coerceAtLeast(18f))
                }
            }
            repo.saveMachines(machines)
        }

        // Check active contract completion
        val curContract = GameCatalog.contracts.firstOrNull { it.id == contractId }
        if (curContract != null && contractProg >= curContract.targetTons) {
            val mgrBonus = 1.0 + workerBonus(workers, WorkerRole.MANAGER, false)
            val payout = (curContract.rewardMoney * mgrBonus).toLong()
            money += payout
            lifetimeRev += payout
            dailyRev += payout
            xp += curContract.rewardXp
            repo.addLedger(newDay, "تکمیل قرارداد: ${curContract.titleFa}", "قرارداد", payout, true)
            postMessage("قرارداد «${curContract.titleFa}» تکمیل شد! +${PersianFormat.compactTomanFull(payout)}")
            audio.playLevelUpFanfare()
            val available = GameCatalog.contracts.filter { it.minStage <= profile.stageLevel }
            val nextIdx = (available.indexOfFirst { it.id == contractId } + 1) % available.size
            contractId = available[nextIdx].id
            contractProg = 0.0
        }

        val updatedProfile = profile.copy(
            money = money,
            lifetimeRevenue = lifetimeRev,
            xp = xp,
            totalExtractedTons = totalExtracted,
            trucksLoaded = trucksLoaded,
            processedTotalTons = processedTotal,
            dayNumber = newDay,
            timeOfDay = newTime,
            fuelReserve = newFuel,
            dailyRevenue = dailyRev,
            dailyExpense = dailyExp,
            dailyExtracted = dailyExt,
            activeContractId = contractId,
            activeContractProgress = contractProg,
            lastSavedAt = now,
        )

        repo.saveProfile(updatedProfile)
        repo.saveOreStock(stockList)
        updateMissionsProgress(updatedProfile, machines, stockList)

        if (tickAccumulator % 10 == 0) {
            _uiState.update { it.copy(lastAutoSaveText = "آخرین ذخیره خودکار: همین الان") }
        }
        // Clean up expired floating events
        _uiState.update { st ->
            st.copy(floatingEvents = st.floatingEvents.filter { now - it.createdAt < 1400L })
        }
    }

    private fun rotateMarketPrices(stockList: MutableList<OreStockEntity>, stageLevel: Int) {
        val rng = Random(System.currentTimeMillis())
        for (i in stockList.indices) {
            val item = stockList[i]
            val delta = rng.nextDouble(-0.14, 0.16)
            val nextMult = (item.marketMultiplier + delta).coerceIn(0.78, 1.38 + (stageLevel - 1) * 0.04)
            stockList[i] = item.copy(
                previousMultiplier = item.marketMultiplier,
                marketMultiplier = nextMult,
            )
        }
    }

    fun tapQuarryBlock(blockId: Int) {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            val blocks = repo.getBlocksOnce().toMutableList()
            val idx = blocks.indexOfFirst { it.id == blockId }
            if (idx < 0) return@launch
            val block = blocks[idx]
            if (!block.isUnlocked) {
                _uiState.update { it.copy(selectedBlockId = blockId) }
                postMessage("این پله قفل است! برای دسترسی، دکمه «باطله‌برداری» را بزنید.")
                return@launch
            }

            val machines = repo.getMachinesOnce()
            val workers = repo.getWorkersOnce()
            val excPower = machines.filter { it.ownedCount > 0 }.sumOf {
                val t = MachineType.valueOf(it.typeName)
                (t.power * 0.18 * it.ownedCount * (1 + (it.upgradeLevel - 1) * 0.22)).toInt()
            }
            val boostMult = if (System.currentTimeMillis() < profile.boostEndTimestamp) 2.0 else 1.0
            val vipMult = if (profile.goldenRigOwned) 1.35 else 1.0
            val damage = ((10 + excPower * 0.45) * boostMult * vipMult).toInt().coerceAtLeast(10)
            val newHp = (block.currentHp - damage).coerceAtLeast(0)
            val ore = OreType.valueOf(block.oreName)

            val now = System.currentTimeMillis()
            _uiState.update {
                it.copy(
                    selectedBlockId = blockId,
                    lastHitTimestamp = now,
                    lastHitBlockId = blockId,
                )
            }

            if (newHp > 0) {
                blocks[idx] = block.copy(currentHp = newHp)
                repo.saveBlock(blocks[idx])
                audio.playRockHit()
                spawnFloatingText(blockId, "-${PersianFormat.integer(damage)}", 0xFFF5B335)
            } else {
                // Block shattered -> extract ore!
                audio.playRockBreak()
                val geoBoost = 1.0 + workerBonus(workers, WorkerRole.GEOLOGIST, false)
                val gradeBonus = block.gradePercent / 65.0
                val gainedTons = (1.6 + block.benchLevel * 0.55) * gradeBonus * geoBoost * vipMult * boostMult
                val stockList = repo.getOreStockOnce().toMutableList()
                val sIdx = stockList.indexOfFirst { it.oreName == ore.name }
                if (sIdx >= 0) {
                    val cur = stockList[sIdx]
                    stockList[sIdx] = cur.copy(
                        rawTons = cur.rawTons + gainedTons,
                        totalExtractedTons = cur.totalExtractedTons + gainedTons,
                    )
                    repo.saveOreItem(stockList[sIdx])
                }
                val bonusCoins = (gainedTons * ore.baseRawPrice * 0.14).toLong()
                val updatedProfile = profile.copy(
                    money = profile.money + bonusCoins,
                    lifetimeRevenue = profile.lifetimeRevenue + bonusCoins,
                    dailyRevenue = profile.dailyRevenue + bonusCoins,
                    totalExtractedTons = profile.totalExtractedTons + gainedTons,
                    dailyExtracted = profile.dailyExtracted + gainedTons,
                    trucksLoaded = profile.trucksLoaded + 1,
                    xp = profile.xp + 14,
                    activeContractProgress = profile.activeContractProgress + gainedTons * 0.6,
                    lastSavedAt = now,
                )
                repo.saveProfile(updatedProfile)
                val respawned = repo.respawnBlock(block, profile.stageLevel)
                repo.saveBlock(respawned)
                updateMissionsProgress(updatedProfile, machines, stockList)
                spawnFloatingText(
                    blockId,
                    "+${PersianFormat.tons(gainedTons)} ${ore.titleFa}",
                    ore.color.value.toLong()
                )
            }
        }
    }

    private fun spawnFloatingText(blockId: Int, text: String, colorHex: Long) {
        val ev = FloatingTextEvent(id = eventSeq++, text = text, blockId = blockId, colorHex = colorHex)
        _uiState.update { st -> st.copy(floatingEvents = (st.floatingEvents + ev).takeLast(12)) }
    }

    fun clearOverburdenBench() {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            if (profile.benchesUnlocked >= 4) {
                postMessage("همه پله‌های این منطقه باز شده‌اند! معدن را در نقشه ارتقا دهید.")
                return@launch
            }
            val cost = when (profile.benchesUnlocked) {
                1 -> 3_500_000_000L
                2 -> 12_000_000_000L
                else -> 32_000_000_000L
            }
            if (profile.money < cost) {
                postMessage("برای باطله‌برداری به ${PersianFormat.compactTomanFull(cost)} نیاز دارید.")
                return@launch
            }
            val nextBench = profile.benchesUnlocked + 1
            val blocks = repo.getBlocksOnce().map { b ->
                if (b.benchLevel <= nextBench) b.copy(isUnlocked = true) else b
            }
            repo.saveBlocks(blocks)
            val updated = profile.copy(
                money = profile.money - cost,
                dailyExpense = profile.dailyExpense + cost,
                benchesUnlocked = nextBench,
                xp = profile.xp + 120,
                lastSavedAt = System.currentTimeMillis(),
            )
            repo.saveProfile(updated)
            repo.addLedger(updated.dayNumber, "باطله‌برداری و باز کردن پله ${PersianFormat.integer(nextBench)}", "توسعه معدن", cost, false)
            audio.playLevelUpFanfare()
            postMessage("پله ${PersianFormat.integer(nextBench)} معدن با عیار بالاتر آزاد شد!")
            updateMissionsProgress(updated, repo.getMachinesOnce(), repo.getOreStockOnce())
        }
    }

    fun buyMachine(type: MachineType) {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            if (type.unlockStage > profile.stageLevel) {
                postMessage("برای خرید ${type.titleFa} ابتدا به مرحله ${PersianFormat.integer(type.unlockStage)} برسید.")
                return@launch
            }
            val machines = repo.getMachinesOnce().toMutableList()
            val idx = machines.indexOfFirst { it.typeName == type.name }
            if (idx < 0) return@launch
            val cur = machines[idx]
            val price = GameCatalog.machineBuyPrice(type, cur.ownedCount)
            if (profile.money < price) {
                postMessage("موجودی کافی نیست! قیمت: ${PersianFormat.compactTomanFull(price)}")
                return@launch
            }
            machines[idx] = cur.copy(ownedCount = cur.ownedCount + 1, condition = 100f)
            repo.saveMachine(machines[idx])
            val updated = profile.copy(
                money = profile.money - price,
                dailyExpense = profile.dailyExpense + price,
                xp = profile.xp + 90,
                lastSavedAt = System.currentTimeMillis(),
            )
            repo.saveProfile(updated)
            repo.addLedger(updated.dayNumber, "خرید ${type.titleFa}", "تجهیزات", price, false)
            audio.playCoinChime()
            postMessage("${type.titleFa} جدید به ناوگان معدن اضافه شد!")
            updateMissionsProgress(updated, machines, repo.getOreStockOnce())
        }
    }

    fun upgradeMachine(type: MachineType) {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            val machines = repo.getMachinesOnce().toMutableList()
            val idx = machines.indexOfFirst { it.typeName == type.name }
            if (idx < 0 || machines[idx].ownedCount == 0) return@launch
            val cur = machines[idx]
            val cost = GameCatalog.machineUpgradePrice(type, cur.upgradeLevel)
            if (profile.money < cost) {
                postMessage("برای ارتقا به ${PersianFormat.compactTomanFull(cost)} نیاز دارید.")
                return@launch
            }
            machines[idx] = cur.copy(upgradeLevel = cur.upgradeLevel + 1, condition = 100f)
            repo.saveMachine(machines[idx])
            val updated = profile.copy(
                money = profile.money - cost,
                dailyExpense = profile.dailyExpense + cost,
                xp = profile.xp + 60,
                lastSavedAt = System.currentTimeMillis(),
            )
            repo.saveProfile(updated)
            repo.addLedger(updated.dayNumber, "ارتقا ${type.titleFa} به سطح ${PersianFormat.integer(cur.upgradeLevel + 1)}", "تجهیزات", cost, false)
            audio.playLevelUpFanfare()
            postMessage("${type.titleFa} به سطح ${PersianFormat.integer(cur.upgradeLevel + 1)} ارتقا یافت!")
        }
    }

    fun repairMachine(type: MachineType) {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            val machines = repo.getMachinesOnce().toMutableList()
            val workers = repo.getWorkersOnce()
            val idx = machines.indexOfFirst { it.typeName == type.name }
            if (idx < 0 || machines[idx].ownedCount == 0) return@launch
            val cur = machines[idx]
            if (cur.condition >= 99f) {
                postMessage("${type.titleFa} کاملاً سالم است!")
                return@launch
            }
            val discount = (workerBonus(workers, WorkerRole.ENGINEER, true) + (profile.garageLevel - 1) * 0.08).coerceAtMost(0.45)
            val missing = ((100f - cur.condition) / 100f).coerceAtLeast(0.2f)
            val cost = (type.repairCost * cur.ownedCount * missing * (1.0 - discount)).toLong().coerceAtLeast(20_000_000L)
            if (profile.money < cost) {
                postMessage("برای تعمیر به ${PersianFormat.compactTomanFull(cost)} نیاز دارید.")
                return@launch
            }
            machines[idx] = cur.copy(condition = 100f)
            repo.saveMachine(machines[idx])
            val updated = profile.copy(
                money = profile.money - cost,
                dailyExpense = profile.dailyExpense + cost,
                repairsDone = profile.repairsDone + 1,
                xp = profile.xp + 30,
                lastSavedAt = System.currentTimeMillis(),
            )
            repo.saveProfile(updated)
            repo.addLedger(updated.dayNumber, "تعمیر ${type.titleFa}", "تعمیرات", cost, false)
            audio.playRepairWrench()
            postMessage("${type.titleFa} با موفقیت سرویس و تعمیر شد.")
            updateMissionsProgress(updated, machines, repo.getOreStockOnce())
        }
    }

    fun refuelTank() {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            val missing = (profile.maxFuel - profile.fuelReserve).coerceAtLeast(0.0)
            if (missing < 1.0) {
                postMessage("مخزن سوخت معدن کاملاً پر است.")
                return@launch
            }
            val cost = (missing * 6_500_000L).toLong().coerceAtLeast(25_000_000L)
            if (profile.money < cost) {
                postMessage("موجودی کافی برای سوخت‌گیری نیست (${PersianFormat.compactTomanFull(cost)}).")
                return@launch
            }
            val updated = profile.copy(
                money = profile.money - cost,
                dailyExpense = profile.dailyExpense + cost,
                fuelReserve = profile.maxFuel,
                lastSavedAt = System.currentTimeMillis(),
            )
            repo.saveProfile(updated)
            repo.addLedger(updated.dayNumber, "تأمین سوخت ناوگان معدن", "سوخت", cost, false)
            audio.playRepairWrench()
            postMessage("مخزن سوخت تا ۱۰۰٪ شارژ شد!")
        }
    }

    fun processOreNow(oreType: OreType) {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            val stockList = repo.getOreStockOnce().toMutableList()
            val idx = stockList.indexOfFirst { it.oreName == oreType.name }
            if (idx < 0) return@launch
            val item = stockList[idx]
            if (item.rawTons < 0.5) {
                postMessage("سنگ خام کافی برای فرآوری در انبار نیست.")
                return@launch
            }
            val cost = (item.rawTons * oreType.baseRawPrice * 0.14).toLong().coerceAtLeast(20_000_000L)
            if (profile.money < cost) {
                postMessage("هزینه فرآوری: ${PersianFormat.compactTomanFull(cost)}")
                return@launch
            }
            val amount = item.rawTons
            stockList[idx] = item.copy(rawTons = 0.0, processedTons = item.processedTons + amount)
            repo.saveOreItem(stockList[idx])
            val updated = profile.copy(
                money = profile.money - cost,
                dailyExpense = profile.dailyExpense + cost,
                processedTotalTons = profile.processedTotalTons + amount,
                xp = profile.xp + 25,
                lastSavedAt = System.currentTimeMillis(),
            )
            repo.saveProfile(updated)
            repo.addLedger(updated.dayNumber, "فرآوری ${PersianFormat.tons(amount)} ${oreType.titleFa}", "فرآوری", cost, false)
            audio.playRockBreak()
            postMessage("${PersianFormat.tons(amount)} ${oreType.titleFa} با موفقیت فرآوری شد!")
            updateMissionsProgress(updated, repo.getMachinesOnce(), stockList)
        }
    }

    fun sellOre(oreType: OreType, processed: Boolean) {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            val stockList = repo.getOreStockOnce().toMutableList()
            val idx = stockList.indexOfFirst { it.oreName == oreType.name }
            if (idx < 0) return@launch
            val item = stockList[idx]
            val qty = if (processed) item.processedTons else item.rawTons
            if (qty < 0.2) {
                postMessage("موجودی کافی برای فروش وجود ندارد.")
                return@launch
            }
            val unitPrice = GameCatalog.oreUnitPrice(oreType, profile.stageLevel, item.marketMultiplier, processed)
            val totalEarned = (qty * unitPrice).toLong()
            stockList[idx] = if (processed) item.copy(processedTons = 0.0) else item.copy(rawTons = 0.0)
            repo.saveOreItem(stockList[idx])
            val updated = profile.copy(
                money = profile.money + totalEarned,
                lifetimeRevenue = profile.lifetimeRevenue + totalEarned,
                dailyRevenue = profile.dailyRevenue + totalEarned,
                xp = profile.xp + (qty * 2).toInt().coerceAtLeast(10),
                lastSavedAt = System.currentTimeMillis(),
            )
            repo.saveProfile(updated)
            val label = if (processed) "فروش ${oreType.titleFa} فرآوری‌شده" else "فروش ${oreType.titleFa} خام"
            repo.addLedger(updated.dayNumber, label, "فروش", totalEarned, true)
            audio.playCoinChime()
            postMessage("+${PersianFormat.compactTomanFull(totalEarned)} از فروش ${PersianFormat.tons(qty)} ${oreType.titleFa}!")
            updateMissionsProgress(updated, repo.getMachinesOnce(), stockList)
        }
    }

    fun sellAllOres() {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            val stockList = repo.getOreStockOnce().toMutableList()
            var total = 0L
            for (i in stockList.indices) {
                val item = stockList[i]
                val ore = OreType.valueOf(item.oreName)
                if (item.rawTons >= 0.2) {
                    total += (item.rawTons * GameCatalog.oreUnitPrice(ore, profile.stageLevel, item.marketMultiplier, false)).toLong()
                }
                if (item.processedTons >= 0.2) {
                    total += (item.processedTons * GameCatalog.oreUnitPrice(ore, profile.stageLevel, item.marketMultiplier, true)).toLong()
                }
                stockList[i] = item.copy(rawTons = 0.0, processedTons = 0.0)
            }
            if (total <= 0L) {
                postMessage("انبار خالی است!")
                return@launch
            }
            repo.saveOreStock(stockList)
            val updated = profile.copy(
                money = profile.money + total,
                lifetimeRevenue = profile.lifetimeRevenue + total,
                dailyRevenue = profile.dailyRevenue + total,
                xp = profile.xp + 45,
                lastSavedAt = System.currentTimeMillis(),
            )
            repo.saveProfile(updated)
            repo.addLedger(updated.dayNumber, "فروش یکجای موجودی انبار", "فروش", total, true)
            audio.playCoinChime()
            postMessage("کل انبار به مبلغ ${PersianFormat.compactTomanFull(total)} فروخته شد!")
            updateMissionsProgress(updated, repo.getMachinesOnce(), stockList)
        }
    }

    fun hireWorker(role: WorkerRole) {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            val workers = repo.getWorkersOnce().toMutableList()
            val idx = workers.indexOfFirst { it.roleName == role.name }
            if (idx < 0) return@launch
            val cost = (role.hireCost * (1.0 + workers[idx].count * 0.28)).toLong()
            if (profile.money < cost) {
                postMessage("هزینه استخدام: ${PersianFormat.compactTomanFull(cost)}")
                return@launch
            }
            workers[idx] = workers[idx].copy(count = workers[idx].count + 1)
            repo.saveWorker(workers[idx])
            val updated = profile.copy(
                money = profile.money - cost,
                dailyExpense = profile.dailyExpense + cost,
                workerMorale = (profile.workerMorale + 2).coerceAtMost(100),
                xp = profile.xp + 35,
            )
            repo.saveProfile(updated)
            repo.addLedger(updated.dayNumber, "استخدام ${role.titleFa}", "کارگران", cost, false)
            audio.playCoinChime()
            postMessage("${role.titleFa} جدید به تیم معدن پیوست.")
        }
    }

    fun trainWorker(role: WorkerRole) {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            val workers = repo.getWorkersOnce().toMutableList()
            val idx = workers.indexOfFirst { it.roleName == role.name }
            if (idx < 0 || workers[idx].count == 0) return@launch
            val cost = (role.hireCost * 1.15 * workers[idx].trainingLevel).toLong()
            if (profile.money < cost) {
                postMessage("هزینه آموزش: ${PersianFormat.compactTomanFull(cost)}")
                return@launch
            }
            workers[idx] = workers[idx].copy(trainingLevel = workers[idx].trainingLevel + 1)
            repo.saveWorker(workers[idx])
            val updated = profile.copy(
                money = profile.money - cost,
                dailyExpense = profile.dailyExpense + cost,
                workerMorale = (profile.workerMorale + 4).coerceAtMost(100),
                xp = profile.xp + 45,
            )
            repo.saveProfile(updated)
            repo.addLedger(updated.dayNumber, "آموزش تخصصی ${role.titleFa}", "کارگران", cost, false)
            audio.playLevelUpFanfare()
            postMessage("مهارت ${role.titleFa} ارتقا یافت!")
        }
    }

    fun dismissWorker(role: WorkerRole) {
        viewModelScope.launch {
            val workers = repo.getWorkersOnce().toMutableList()
            val idx = workers.indexOfFirst { it.roleName == role.name }
            if (idx < 0 || workers[idx].count <= 0) return@launch
            workers[idx] = workers[idx].copy(count = workers[idx].count - 1)
            repo.saveWorker(workers[idx])
            postMessage("یک نفر از بخش ${role.titleFa} مرخص شد.")
        }
    }

    fun upgradeBuilding(buildingKey: String) {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            val (label, curLvl, baseCost) = when (buildingKey) {
                "CRUSHER" -> Triple("کارخانه سنگ‌شکن", profile.crusherLevel, 8_000_000_000L)
                "OFFICE" -> Triple("ساختمان اداری", profile.officeLevel, 6_000_000_000L)
                "WAREHOUSE" -> Triple("انبار مواد معدنی", profile.warehouseLevel, 4_500_000_000L)
                "GARAGE" -> Triple("تعمیرگاه", profile.garageLevel, 5_500_000_000L)
                else -> Triple("پارکینگ ماشین‌آلات", profile.parkingLevel, 4_000_000_000L)
            }
            val cost = GameCatalog.buildingUpgradeCost(baseCost, curLvl)
            if (profile.money < cost) {
                postMessage("هزینه ارتقای $label: ${PersianFormat.compactTomanFull(cost)}")
                return@launch
            }
            val updated = when (buildingKey) {
                "CRUSHER" -> profile.copy(crusherLevel = curLvl + 1)
                "OFFICE" -> profile.copy(officeLevel = curLvl + 1)
                "WAREHOUSE" -> profile.copy(warehouseLevel = curLvl + 1)
                "GARAGE" -> profile.copy(garageLevel = curLvl + 1)
                else -> profile.copy(parkingLevel = curLvl + 1)
            }.copy(
                money = profile.money - cost,
                dailyExpense = profile.dailyExpense + cost,
                xp = profile.xp + 75,
                maxFuel = if (buildingKey == "PARKING") profile.maxFuel + 35.0 else profile.maxFuel,
            )
            repo.saveProfile(updated)
            repo.addLedger(updated.dayNumber, "ارتقای $label به سطح ${PersianFormat.integer(curLvl + 1)}", "ساختمان‌ها", cost, false)
            audio.playLevelUpFanfare()
            postMessage("$label به سطح ${PersianFormat.integer(curLvl + 1)} ارتقا یافت!")
        }
    }

    fun expandToStage(targetStage: Int) {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            if (targetStage <= profile.stageLevel || targetStage > 5) return@launch
            val spec = GameCatalog.stageFor(targetStage)
            if (profile.totalExtractedTons < spec.requiredExtractedTons) {
                postMessage("برای ورود به «${spec.titleFa}» ابتدا باید ${PersianFormat.tons(spec.requiredExtractedTons)} استخراج کنید.")
                return@launch
            }
            if (profile.money < spec.unlockCost) {
                postMessage("هزینه توسعه به «${spec.titleFa}»: ${PersianFormat.compactTomanFull(spec.unlockCost)}")
                return@launch
            }
            val updated = profile.copy(
                money = profile.money - spec.unlockCost,
                dailyExpense = profile.dailyExpense + spec.unlockCost,
                stageLevel = targetStage,
                benchesUnlocked = max(profile.benchesUnlocked, 2),
                xp = profile.xp + targetStage * 250,
                maxFuel = profile.maxFuel + 40.0,
                fuelReserve = profile.maxFuel + 40.0,
            )
            repo.saveProfile(updated)
            repo.saveBlocks(repo.generateQuarryGrid(targetStage, updated.benchesUnlocked))
            repo.addLedger(updated.dayNumber, "گسترش به مرحله ${PersianFormat.integer(targetStage)}: ${spec.titleFa}", "توسعه", spec.unlockCost, false)
            audio.playLevelUpFanfare()
            postMessage("تبریک! «${spec.titleFa}» (${spec.regionFa}) باز شد!")
        }
    }

    fun claimMission(missionId: String) {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            val missions = repo.getMissionsOnce().toMutableList()
            val idx = missions.indexOfFirst { it.id == missionId }
            if (idx < 0) return@launch
            val m = missions[idx]
            if (m.isClaimed || m.currentValue < m.targetValue) return@launch
            missions[idx] = m.copy(isClaimed = true)
            repo.saveMission(missions[idx])
            val updated = profile.copy(
                money = profile.money + m.rewardMoney,
                lifetimeRevenue = profile.lifetimeRevenue + m.rewardMoney,
                dailyRevenue = profile.dailyRevenue + m.rewardMoney,
                xp = profile.xp + m.rewardXp,
            )
            repo.saveProfile(updated)
            repo.addLedger(updated.dayNumber, "پاداش مأموریت: ${m.titleFa}", "مأموریت", m.rewardMoney, true)
            audio.playLevelUpFanfare()
            postMessage("پاداش مأموریت دریافت شد! +${PersianFormat.compactTomanFull(m.rewardMoney)}")
        }
    }

    // Compliant in-game shift boost (no ad SDKs!)
    fun activateShiftTurboBoost() {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            val now = System.currentTimeMillis()
            if (now < profile.boostCooldownEndTimestamp) {
                val rem = ((profile.boostCooldownEndTimestamp - now) / 1000L).toInt()
                postMessage("شیفت توربو تا ${PersianFormat.timer(rem)} دیگر آماده می‌شود.")
                return@launch
            }
            val updated = profile.copy(
                boostEndTimestamp = now + 90_000L,
                boostCooldownEndTimestamp = now + 210_000L,
            )
            repo.saveProfile(updated)
            audio.playLevelUpFanfare()
            postMessage("شیفت توربو فعال شد! سرعت استخراج ۲ برابر به مدت ۹۰ ثانیه.")
        }
    }

    // Compliant daily/timed supply crate (no ad SDKs!)
    fun claimBonusSupplyCrate() {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            val now = System.currentTimeMillis()
            if (now < profile.bonusCrateReadyAt) {
                val rem = ((profile.bonusCrateReadyAt - now) / 1000L).toInt()
                postMessage("صندوق تدارکات تا ${PersianFormat.timer(rem)} دیگر آماده است.")
                return@launch
            }
            val reward = 2_500_000_000L * profile.stageLevel
            val updated = profile.copy(
                money = profile.money + reward,
                lifetimeRevenue = profile.lifetimeRevenue + reward,
                dailyRevenue = profile.dailyRevenue + reward,
                fuelReserve = profile.maxFuel,
                bonusCrateReadyAt = now + 180_000L,
                xp = profile.xp + 50,
            )
            repo.saveProfile(updated)
            repo.addLedger(updated.dayNumber, "صندوق تدارکات و پاداش شیفت", "پاداش", reward, true)
            audio.playCoinChime()
            postMessage("صندوق تدارکات باز شد! +${PersianFormat.compactTomanFull(reward)} و سوخت کامل")
        }
    }

    fun buySpecialPack(packKey: String) {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            when (packKey) {
                "GOLDEN_RIG" -> {
                    val cost = 25_000_000_000L
                    if (profile.goldenRigOwned) return@launch
                    if (profile.money < cost) {
                        postMessage("موجودی کافی نیست (${PersianFormat.compactTomanFull(cost)}).")
                        return@launch
                    }
                    repo.saveProfile(profile.copy(money = profile.money - cost, goldenRigOwned = true))
                    repo.addLedger(profile.dayNumber, "بسته بیل ویژه زرین", "بسته ویژه", cost, false)
                    audio.playLevelUpFanfare()
                    postMessage("بیل ویژه زرین فعال شد! +۳۵٪ قدرت استخراج دستی")
                }
                "FUEL_TANK" -> {
                    val cost = 12_000_000_000L
                    if (profile.premiumFuelTankOwned) return@launch
                    if (profile.money < cost) {
                        postMessage("موجودی کافی نیست (${PersianFormat.compactTomanFull(cost)}).")
                        return@launch
                    }
                    repo.saveProfile(
                        profile.copy(
                            money = profile.money - cost,
                            premiumFuelTankOwned = true,
                            maxFuel = profile.maxFuel + 120.0,
                            fuelReserve = profile.maxFuel + 120.0,
                        )
                    )
                    repo.addLedger(profile.dayNumber, "مخزن سوخت صنعتی اضافه", "بسته ویژه", cost, false)
                    audio.playLevelUpFanfare()
                    postMessage("مخزن سوخت صنعتی (+۱۲۰ لیتر ظرفیت) نصب شد!")
                }
                "VIP_MANAGEMENT" -> {
                    val cost = 40_000_000_000L
                    if (profile.vipManagementOwned) return@launch
                    if (profile.money < cost) {
                        postMessage("موجودی کافی نیست (${PersianFormat.compactTomanFull(cost)}).")
                        return@launch
                    }
                    repo.saveProfile(profile.copy(money = profile.money - cost, vipManagementOwned = true))
                    repo.addLedger(profile.dayNumber, "بسته مدیریت پیشرفته بدون وقفه", "بسته ویژه", cost, false)
                    audio.playLevelUpFanfare()
                    postMessage("مدیریت پیشرفته فعال شد! +۲۵٪ بهره‌وری کل و حذف وقفه‌ها.")
                }
            }
        }
    }

    fun toggleDayNight() {
        viewModelScope.launch {
            val p = repo.getProfileOnce() ?: return@launch
            repo.saveProfile(p.copy(dayNightEnabled = !p.dayNightEnabled))
        }
    }

    fun cycleWeather() {
        viewModelScope.launch {
            val p = repo.getProfileOnce() ?: return@launch
            val modes = WeatherMode.entries
            val curIdx = modes.indexOfFirst { it.name == p.weatherMode }.coerceAtLeast(0)
            val next = modes[(curIdx + 1) % modes.size]
            repo.saveProfile(p.copy(weatherMode = next.name, weatherEnabled = true))
            postMessage("آب‌وهوای معدن: ${next.titleFa}")
        }
    }

    fun setWeather(mode: WeatherMode) {
        viewModelScope.launch {
            val p = repo.getProfileOnce() ?: return@launch
            repo.saveProfile(p.copy(weatherMode = mode.name))
        }
    }

    fun toggleWeatherEnabled() {
        viewModelScope.launch {
            val p = repo.getProfileOnce() ?: return@launch
            repo.saveProfile(p.copy(weatherEnabled = !p.weatherEnabled))
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            val p = repo.getProfileOnce() ?: return@launch
            val next = !p.soundEnabled
            audio.soundEnabled = next
            repo.saveProfile(p.copy(soundEnabled = next))
        }
    }

    fun toggleMusic() {
        viewModelScope.launch {
            val p = repo.getProfileOnce() ?: return@launch
            val next = !p.musicEnabled
            audio.musicEnabled = next
            audio.setAmbientActive(next && _uiState.value.currentRoute != ScreenRoute.MAIN_MENU && isInForeground)
            repo.saveProfile(p.copy(musicEnabled = next))
        }
    }

    fun toggleAutoProcess() {
        viewModelScope.launch {
            val p = repo.getProfileOnce() ?: return@launch
            repo.saveProfile(p.copy(autoProcessEnabled = !p.autoProcessEnabled))
        }
    }

    fun toggleAutoSell() {
        viewModelScope.launch {
            val p = repo.getProfileOnce() ?: return@launch
            val next = !p.autoSellEnabled
            repo.saveProfile(p.copy(autoSellEnabled = next))
            postMessage(
                if (next) "فروش خودکار انبار فعال شد؛ مواد معدنی به‌صورت اتوماتیک فروخته می‌شوند."
                else "فروش خودکار غیرفعال شد."
            )
        }
    }

    fun manualSave() {
        viewModelScope.launch {
            val p = repo.getProfileOnce() ?: return@launch
            repo.saveProfile(p.copy(lastSavedAt = System.currentTimeMillis()))
            _uiState.update { it.copy(lastAutoSaveText = "همه اطلاعات معدن با موفقیت ذخیره شد!") }
            postMessage("پیشرفت بازی به‌طور کامل ذخیره شد.")
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repo.resetGame()
            _uiState.update { it.copy(selectedBlockId = null, currentRoute = ScreenRoute.MINE, backStack = listOf(ScreenRoute.MAIN_MENU, ScreenRoute.MINE)) }
            postMessage("بازی جدید آغاز شد!")
        }
    }

    private suspend fun updateMissionsProgress(
        profile: GameProfileEntity,
        machines: List<MachineEntity>,
        stockList: List<OreStockEntity>,
    ) {
        val missions = repo.getMissionsOnce().toMutableList()
        var changed = false
        val excCount = machines.firstOrNull { it.typeName == MachineType.EXCAVATOR.name }?.ownedCount ?: 1
        val ironTons = stockList.firstOrNull { it.oreName == OreType.IRON.name }?.totalExtractedTons ?: 0.0
        val copperTons = stockList.firstOrNull { it.oreName == OreType.COPPER.name }?.totalExtractedTons ?: 0.0

        for (i in missions.indices) {
            val m = missions[i]
            if (m.isClaimed) continue
            val newVal = when (MissionType.valueOf(m.missionType)) {
                MissionType.BUY_EXCAVATOR -> (excCount - 1).coerceAtLeast(0).toDouble()
                MissionType.LOAD_TRUCKS -> profile.trucksLoaded.toDouble()
                MissionType.UNLOCK_BENCH -> (profile.benchesUnlocked - 1).coerceAtLeast(0).toDouble()
                MissionType.EARN_MONEY -> profile.lifetimeRevenue.toDouble()
                MissionType.REPAIR_MACHINES -> profile.repairsDone.toDouble()
                MissionType.EXTRACT_IRON -> ironTons
                MissionType.PROCESS_ORE -> profile.processedTotalTons
                MissionType.PRODUCE_COPPER -> copperTons
                MissionType.EXTRACT_TOTAL -> profile.totalExtractedTons
            }.coerceAtMost(m.targetValue)
            if (newVal != m.currentValue) {
                missions[i] = m.copy(currentValue = newVal)
                changed = true
            }
        }
        if (changed) repo.saveMissions(missions)
    }

    private fun workerBonus(workers: List<WorkerEntity>, role: WorkerRole, isRepair: Boolean): Double {
        val w = workers.firstOrNull { it.roleName == role.name } ?: return 0.0
        val base = if (isRepair) role.repairSaveBoost else role.productionBoost
        val levelMult = 1.0 + (w.trainingLevel - 1) * 0.25
        return w.count * base * levelMult
    }

    private fun calculateMetrics(
        profile: GameProfileEntity,
        machines: List<MachineEntity>,
        stockList: List<OreStockEntity>,
        workers: List<WorkerEntity>,
    ): MineMetrics {
        var ext = 0.0
        var haul = 0.0
        var proc = 0.0
        var fuel = 0.0
        var count = 0
        for (m in machines) {
            if (m.ownedCount <= 0) continue
            val t = MachineType.valueOf(m.typeName)
            val lvlMult = 1.0 + (m.upgradeLevel - 1) * 0.28
            val condMult = (0.45 + (m.condition / 100.0) * 0.55)
            ext += t.extractionRatePerSec * m.ownedCount * lvlMult * condMult
            haul += t.haulRatePerSec * m.ownedCount * lvlMult * condMult
            proc += t.processingRatePerSec * m.ownedCount * lvlMult * condMult
            fuel += t.fuelPerMin * m.ownedCount
            count += m.ownedCount
        }
        val workerProdMult = 1.0 + workers.sumOf {
            val r = WorkerRole.valueOf(it.roleName)
            it.count * r.productionBoost * (1.0 + (it.trainingLevel - 1) * 0.2)
        }
        val fuelSave = workers.sumOf {
            val r = WorkerRole.valueOf(it.roleName)
            it.count * r.fuelSaveBoost
        }.coerceAtMost(0.45)

        val now = System.currentTimeMillis()
        val boostActive = now < profile.boostEndTimestamp
        val boostMult = if (boostActive) 2.0 else 1.0
        val vipMult = if (profile.vipManagementOwned) 1.25 else 1.0
        val officeBonus = 1.0 + (profile.officeLevel - 1) * 0.08
        val crusherBonus = 1.0 + (profile.crusherLevel - 1) * 0.35

        val effectiveExt = ext * workerProdMult * boostMult * vipMult * officeBonus
        val effectiveHaul = (haul + 0.3) * workerProdMult * boostMult
        val effectiveProd = min(effectiveExt, max(effectiveExt * 0.6, effectiveHaul))
        val effectiveProc = (proc + (profile.crusherLevel - 1) * 0.45) * crusherBonus * boostMult

        val totalWorkers = workers.sumOf { it.count }
        val dailyWages = workers.sumOf {
            val r = WorkerRole.valueOf(it.roleName)
            it.count * r.dailyWage
        }
        val totalReserve = stockList.sumOf { it.rawTons + it.processedTons }
        val warehouseCap = 5_000.0 + (profile.warehouseLevel - 1) * 2_500.0 + (profile.stageLevel - 1) * 2_000.0
        val avgOrePrice = GameCatalog.stageFor(profile.stageLevel).ores.map { it.baseRawPrice }.average()
        val estDailyRev = (effectiveProd * 160.0 * avgOrePrice * 0.55).toLong()
        val estDailyExp = dailyWages + (fuel * 2.5 * 6_500_000.0).toLong()

        return MineMetrics(
            extractionPerSec = effectiveExt,
            haulPerSec = effectiveHaul,
            processPerSec = effectiveProc,
            effectiveProductionPerSec = effectiveProd,
            fuelPerMin = fuel * (1.0 - fuelSave),
            totalMachines = count,
            totalWorkers = totalWorkers,
            dailyWages = dailyWages,
            totalOreReserveTons = totalReserve,
            warehouseCapacityTons = warehouseCap,
            estimatedDailyRevenue = estDailyRev,
            estimatedDailyExpense = estDailyExp,
            isBoostActive = boostActive,
            boostRemainingSec = ((profile.boostEndTimestamp - now) / 1000L).toInt().coerceAtLeast(0),
            boostCooldownSec = ((profile.boostCooldownEndTimestamp - now) / 1000L).toInt().coerceAtLeast(0),
            crateReadyInSec = ((profile.bonusCrateReadyAt - now) / 1000L).toInt().coerceAtLeast(0),
        )
    }

    fun performExplorationStep(zoneId: String, step: ExplorationStep) {
        viewModelScope.launch {
            val profile = repo.getProfileOnce() ?: return@launch
            val zone = ExplorationCatalog.zoneFor(zoneId)
            if (profile.stageLevel < zone.minStage) {
                postMessage("برای اکتشاف «${zone.titleFa}» به مرحله ${PersianFormat.integer(zone.minStage)} نیاز دارید.")
                return@launch
            }
            val sites = repo.getExplorationSitesOnce()
            val curSite = sites.firstOrNull { it.zoneId == zoneId } ?: ExplorationSiteEntity(zoneId = zoneId)

            val alreadyDone = when (step) {
                ExplorationStep.GEOLOGY -> curSite.geologyDone
                ExplorationStep.ROAD_BUILDING -> curSite.roadDone
                ExplorationStep.TRENCHING -> curSite.trenchDone
                ExplorationStep.DRILLING -> curSite.drillingDone
                ExplorationStep.ASSAY_RESERVE -> curSite.assayDone
            }
            if (alreadyDone) return@launch

            val prereqMet = when (step) {
                ExplorationStep.GEOLOGY -> true
                ExplorationStep.ROAD_BUILDING -> curSite.geologyDone
                ExplorationStep.TRENCHING -> curSite.roadDone
                ExplorationStep.DRILLING -> curSite.trenchDone
                ExplorationStep.ASSAY_RESERVE -> curSite.drillingDone
            }
            if (!prereqMet) {
                postMessage("ابتدا مرحله قبلی اکتشاف را تکمیل کنید.")
                return@launch
            }

            val cost = ExplorationCatalog.stepCost(zone, step)
            if (profile.money < cost) {
                postMessage("هزینه ${step.shortTitleFa}: ${PersianFormat.compactTomanFull(cost)}")
                return@launch
            }
            if (profile.fuelReserve < step.fuelCost) {
                postMessage("سوخت کافی برای ${step.shortTitleFa} نیست (${PersianFormat.integer(step.fuelCost.toInt())} لیتر).")
                return@launch
            }

            val workers = repo.getWorkersOnce()
            val geoBonus = workerBonus(workers, WorkerRole.GEOLOGIST, false)
            val discoveredGrade = if (step == ExplorationStep.GEOLOGY || step == ExplorationStep.ASSAY_RESERVE) {
                (zone.expectedGradePercent + (geoBonus * 45).toInt() + Random.nextInt(-3, 7)).coerceIn(48, 99)
            } else {
                curSite.discoveredGradePercent
            }

            var updatedSite = when (step) {
                ExplorationStep.GEOLOGY -> curSite.copy(geologyDone = true, discoveredGradePercent = discoveredGrade)
                ExplorationStep.ROAD_BUILDING -> curSite.copy(roadDone = true)
                ExplorationStep.TRENCHING -> curSite.copy(trenchDone = true, coreSamplesCollected = curSite.coreSamplesCollected + 2)
                ExplorationStep.DRILLING -> curSite.copy(drillingDone = true, coreSamplesCollected = curSite.coreSamplesCollected + 4)
                ExplorationStep.ASSAY_RESERVE -> curSite.copy(assayDone = true, bonusClaimed = true, discoveredGradePercent = discoveredGrade)
            }
            repo.saveExplorationSite(updatedSite)

            var moneyAfter = profile.money - cost
            var revAdded = 0L
            var tonsAdded = 0.0
            val stockList = repo.getOreStockOnce().toMutableList()

            if (step.sampleOreFactor > 0.0) {
                val sampleTons = (zone.reserveTons * step.sampleOreFactor * 0.45).coerceAtLeast(2.0)
                val sIdx = stockList.indexOfFirst { it.oreName == zone.oreType.name }
                if (sIdx >= 0) {
                    val cur = stockList[sIdx]
                    stockList[sIdx] = cur.copy(
                        rawTons = cur.rawTons + sampleTons,
                        totalExtractedTons = cur.totalExtractedTons + sampleTons,
                    )
                    repo.saveOreItem(stockList[sIdx])
                    tonsAdded = sampleTons
                }
            }

            if (step == ExplorationStep.ASSAY_RESERVE) {
                revAdded = (zone.discoveryBonusMoney * (1.0 + geoBonus)).toLong()
                moneyAfter += revAdded
                repo.addLedger(profile.dayNumber, "پاداش کشف ذخیره: ${zone.titleFa}", "اکتشاف", revAdded, true)
                audio.playLevelUpFanfare()
            } else {
                audio.playRockBreak()
            }

            val updatedProfile = profile.copy(
                money = moneyAfter,
                fuelReserve = (profile.fuelReserve - step.fuelCost).coerceAtLeast(0.0),
                dailyExpense = profile.dailyExpense + cost,
                dailyRevenue = profile.dailyRevenue + revAdded,
                lifetimeRevenue = profile.lifetimeRevenue + revAdded,
                totalExtractedTons = profile.totalExtractedTons + tonsAdded,
                xp = profile.xp + step.rewardXp,
                lastSavedAt = System.currentTimeMillis(),
            )
            repo.saveProfile(updatedProfile)
            repo.addLedger(updatedProfile.dayNumber, "${step.shortTitleFa} در ${zone.titleFa}", "اکتشاف", cost, false)
            updateMissionsProgress(updatedProfile, repo.getMachinesOnce(), stockList)

            val msg = if (step == ExplorationStep.ASSAY_RESERVE) {
                "ذخیره «${zone.titleFa}» ثبت شد! +${PersianFormat.compactTomanFull(revAdded)} و +${PersianFormat.tons(tonsAdded)} ${zone.oreType.titleFa}"
            } else if (tonsAdded > 0.0) {
                "${step.titleFa} تکمیل شد! +${PersianFormat.tons(tonsAdded)} نمونه ${zone.oreType.titleFa}"
            } else {
                "${step.titleFa} با موفقیت انجام شد! +${PersianFormat.integer(step.rewardXp)} XP"
            }
            postMessage(msg)
        }
    }

    fun reconnectBazaar() {
        bazaarBilling.connect()
        postMessage("در حال بررسی اتصال به سرویس پرداخت کافه‌بازار...")
    }

    fun buyCoinPackViaBazaar(registry: ActivityResultRegistry, sku: String) {
        bazaarBilling.purchaseCoinPack(registry, sku) { success, messageFa, grantedCoins, _ ->
            postMessage(messageFa)
            if (success && grantedCoins > 0) {
                viewModelScope.launch {
                    val profile = repo.getProfileOnce() ?: return@launch
                    val updated = profile.copy(
                        coins = profile.coins + grantedCoins,
                        xp = profile.xp + 60,
                        lastSavedAt = System.currentTimeMillis(),
                    )
                    repo.saveProfile(updated)
                    repo.addLedger(updated.dayNumber, "خرید ${PersianFormat.integer(grantedCoins)} سکه از کافه‌بازار", "کافه‌بازار", grantedCoins.toLong(), true)
                    audio.playLevelUpFanfare()
                }
            }
        }
    }

    fun exchangeCoinsForMoney(exchangeId: String) {
        viewModelScope.launch {
            val ex = BazaarStoreCatalog.exchanges.firstOrNull { it.id == exchangeId } ?: return@launch
            val profile = repo.getProfileOnce() ?: return@launch
            if (profile.coins < ex.coinsCost) {
                postMessage("سکه کافی ندارید! به ${PersianFormat.integer(ex.coinsCost)} سکه نیاز است.")
                return@launch
            }
            val updated = profile.copy(
                coins = profile.coins - ex.coinsCost,
                money = profile.money + ex.moneyReward,
                dailyRevenue = profile.dailyRevenue + ex.moneyReward,
                lifetimeRevenue = profile.lifetimeRevenue + ex.moneyReward,
                lastSavedAt = System.currentTimeMillis(),
            )
            repo.saveProfile(updated)
            repo.addLedger(updated.dayNumber, "تبدیل ${PersianFormat.integer(ex.coinsCost)} سکه به سرمایه معدن", "تبدیل ارز", ex.moneyReward, true)
            audio.playCoinChime()
            postMessage("+${PersianFormat.compactTomanFull(ex.moneyReward)} به سرمایه خرید ماشین‌آلات اضافه شد!")
        }
    }

    override fun onCleared() {
        bazaarBilling.disconnect()
        audio.release()
        super.onCleared()
    }

    private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
}
