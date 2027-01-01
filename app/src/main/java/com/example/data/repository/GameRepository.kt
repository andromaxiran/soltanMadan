package com.example.data.repository

import com.example.data.local.GameProfileEntity
import com.example.data.local.LedgerEntryEntity
import com.example.data.local.MachineEntity
import com.example.data.local.MissionEntity
import com.example.data.local.OreStockEntity
import com.example.data.local.QuarryBlockEntity
import com.example.data.local.SultanMineDao
import com.example.data.local.WorkerEntity
import com.example.data.local.ExplorationSiteEntity
import com.example.data.model.ExplorationCatalog
import com.example.data.model.MachineType
import com.example.data.model.MissionType
import com.example.data.model.OreType
import com.example.data.model.WorkerRole
import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

class GameRepository(private val dao: SultanMineDao) {
    val profileFlow: Flow<GameProfileEntity?> = dao.observeProfile()
    val machinesFlow: Flow<List<MachineEntity>> = dao.observeMachines()
    val oreStockFlow: Flow<List<OreStockEntity>> = dao.observeOreStock()
    val missionsFlow: Flow<List<MissionEntity>> = dao.observeMissions()
    val ledgerFlow: Flow<List<LedgerEntryEntity>> = dao.observeLedger()
    val blocksFlow: Flow<List<QuarryBlockEntity>> = dao.observeBlocks()
    val workersFlow: Flow<List<WorkerEntity>> = dao.observeWorkers()
    val explorationSitesFlow: Flow<List<ExplorationSiteEntity>> = dao.observeExplorationSites()

    suspend fun ensureInitialized() {
        if (dao.getProfileOnce() == null) {
            seedFreshGame()
        } else {
            val existingZones = dao.getExplorationSitesOnce().map { it.zoneId }.toSet()
            val missingZones = ExplorationCatalog.zones.filter { it.id !in existingZones }
            if (missingZones.isNotEmpty()) {
                dao.saveExplorationSites(missingZones.map { ExplorationSiteEntity(zoneId = it.id) })
            }
            val existingOres = dao.getOreStockOnce().map { it.oreName }.toSet()
            val missingOres = OreType.entries.filter { it.name !in existingOres }
            if (missingOres.isNotEmpty()) {
                dao.saveOreStock(missingOres.map { OreStockEntity(oreName = it.name) })
            }
        }
    }

    suspend fun resetGame() {
        dao.clearProfile()
        dao.clearMachines()
        dao.clearOreStock()
        dao.clearMissions()
        dao.clearLedger()
        dao.clearBlocks()
        dao.clearWorkers()
        dao.clearExplorationSites()
        seedFreshGame()
    }

    private suspend fun seedFreshGame() {
        val now = System.currentTimeMillis()
        dao.saveProfile(
            GameProfileEntity(
                id = 1,
                money = 8_500_000_000L,
                lastSavedAt = now,
                bonusCrateReadyAt = now + 15_000L,
            )
        )

        val initialMachines = MachineType.entries.map { type ->
            val starterCount = when (type) {
                MachineType.EXCAVATOR -> 1
                MachineType.CARGO_TRUCK -> 1
                else -> 0
            }
            val starterCondition = when (type) {
                MachineType.EXCAVATOR -> 86f
                MachineType.CARGO_TRUCK -> 92f
                else -> 100f
            }
            MachineEntity(
                typeName = type.name,
                ownedCount = starterCount,
                upgradeLevel = 1,
                condition = starterCondition,
            )
        }
        dao.saveMachines(initialMachines)

        val initialStock = OreType.entries.map { ore ->
            OreStockEntity(
                oreName = ore.name,
                rawTons = when (ore) {
                    OreType.LIMESTONE -> 25.0
                    OreType.GRANITE -> 15.0
                    else -> 0.0
                },
                processedTons = 0.0,
                totalExtractedTons = 0.0,
                marketMultiplier = 1.0,
                previousMultiplier = 1.0,
            )
        }
        dao.saveOreStock(initialStock)

        val initialWorkers = WorkerRole.entries.map { role ->
            WorkerEntity(
                roleName = role.name,
                count = when (role) {
                    WorkerRole.OPERATOR -> 1
                    WorkerRole.DRIVER -> 1
                    else -> 0
                },
                trainingLevel = 1,
            )
        }
        dao.saveWorkers(initialWorkers)

        dao.saveMissions(defaultMissions())
        dao.saveBlocks(generateQuarryGrid(stageLevel = 1, benchesUnlocked = 1))
        dao.saveExplorationSites(ExplorationCatalog.zones.map { ExplorationSiteEntity(zoneId = it.id) })

        dao.insertLedgerEntry(
            LedgerEntryEntity(
                dayNumber = 1,
                titleFa = "سرمایه اولیه معدن کوچک",
                categoryFa = "سرمایه",
                amount = 8_500_000_000L,
                isIncome = true,
            )
        )
    }

    fun generateQuarryGrid(stageLevel: Int, benchesUnlocked: Int): List<QuarryBlockEntity> {
        val rows = 4
        val cols = 4
        val blocks = mutableListOf<QuarryBlockEntity>()
        val rng = Random(stageLevel * 913 + benchesUnlocked * 37)

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val id = r * cols + c
                val bench = r + 1
                val unlocked = bench <= benchesUnlocked.coerceAtLeast(1)
                val ore = pickOreForBench(stageLevel, bench, rng)
                val hp = (36 * ore.hardness * (1f + (bench - 1) * 0.25f)).toInt()
                val grade = (42 + bench * 8 + rng.nextInt(0, 32)).coerceIn(38, 99)
                blocks.add(
                    QuarryBlockEntity(
                        id = id,
                        row = r,
                        col = c,
                        benchLevel = bench,
                        oreName = ore.name,
                        maxHp = hp,
                        currentHp = hp,
                        gradePercent = grade,
                        isUnlocked = unlocked,
                        isCleared = false,
                    )
                )
            }
        }
        return blocks
    }

    fun respawnBlock(block: QuarryBlockEntity, stageLevel: Int): QuarryBlockEntity {
        val rng = Random(System.nanoTime())
        val ore = pickOreForBench(stageLevel, block.benchLevel, rng)
        val hp = (36 * ore.hardness * (1f + (block.benchLevel - 1) * 0.25f)).toInt()
        val grade = (46 + block.benchLevel * 8 + rng.nextInt(0, 34)).coerceIn(40, 99)
        return block.copy(
            oreName = ore.name,
            maxHp = hp,
            currentHp = hp,
            gradePercent = grade,
            isCleared = false,
        )
    }

    private fun pickOreForBench(stageLevel: Int, bench: Int, rng: Random): OreType {
        val roll = rng.nextInt(100)
        return when {
            stageLevel >= 5 && bench >= 3 && roll < 20 -> OreType.GOLD
            stageLevel >= 5 && roll < 44 -> OreType.COPPER
            stageLevel >= 5 && roll < 64 -> OreType.MANGANESE
            stageLevel >= 5 && roll < 82 -> OreType.IRON
            stageLevel >= 5 -> OreType.LEAD_ZINC

            stageLevel == 4 && bench >= 3 && roll < 10 -> OreType.GOLD
            stageLevel == 4 && roll < 40 -> OreType.COPPER
            stageLevel == 4 && roll < 62 -> OreType.MANGANESE
            stageLevel == 4 && roll < 82 -> OreType.LEAD_ZINC
            stageLevel == 4 -> OreType.IRON

            stageLevel == 3 && roll < 38 -> OreType.IRON
            stageLevel == 3 && roll < 60 -> OreType.MANGANESE
            stageLevel == 3 && roll < 82 -> OreType.LEAD_ZINC
            stageLevel == 3 && roll < 92 -> OreType.COPPER
            stageLevel == 3 -> OreType.GRANITE

            stageLevel == 2 && roll < 40 -> OreType.IRON
            stageLevel == 2 && roll < 70 -> OreType.GRANITE
            stageLevel == 2 -> OreType.LIMESTONE

            else -> when {
                bench >= 3 && roll < 22 -> OreType.IRON
                roll < 55 -> OreType.LIMESTONE
                else -> OreType.GRANITE
            }
        }
    }

    private fun defaultMissions(): List<MissionEntity> = listOf(
        MissionEntity(
            id = "m_buy_excavator",
            titleFa = "خرید یک بیل مکانیکی جدید",
            descriptionFa = "تعداد بیل‌های مکانیکی ناوگان خود را به ۲ دستگاه برسانید.",
            missionType = MissionType.BUY_EXCAVATOR.name,
            targetValue = 1.0,
            rewardMoney = 8_000_000_000L,
            rewardXp = 180,
            orderIndex = 1,
        ),
        MissionEntity(
            id = "m_load_trucks",
            titleFa = "بارگیری ۲۰ کامیون",
            descriptionFa = "سنگ‌های استخراجی را با ۲۰ سرویس کامیون به سنگ‌شکن برسانید.",
            missionType = MissionType.LOAD_TRUCKS.name,
            targetValue = 20.0,
            rewardMoney = 6_500_000_000L,
            rewardXp = 220,
            orderIndex = 2,
        ),
        MissionEntity(
            id = "m_unlock_bench",
            titleFa = "توسعه یک پله جدید معدن",
            descriptionFa = "عملیات باطله‌برداری را انجام دهید و پله دوم استخراج را باز کنید.",
            missionType = MissionType.UNLOCK_BENCH.name,
            targetValue = 1.0,
            rewardMoney = 9_500_000_000L,
            rewardXp = 260,
            orderIndex = 3,
        ),
        MissionEntity(
            id = "m_earn_1m",
            titleFa = "کسب ۱۰۰ میلیارد تومان درآمد بازی",
            descriptionFa = "مجموع درآمد فروش سنگ و قراردادها را به ۱۰۰ میلیارد تومان برسانید.",
            missionType = MissionType.EARN_MONEY.name,
            targetValue = 100_000_000_000.0,
            rewardMoney = 14_000_000_000L,
            rewardXp = 280,
            orderIndex = 4,
        ),
        MissionEntity(
            id = "m_repair_3",
            titleFa = "تعمیر سه ماشین",
            descriptionFa = "سرویس و تعمیر ۳ دستگاه از ماشین‌آلات معدن را در تعمیرگاه انجام دهید.",
            missionType = MissionType.REPAIR_MACHINES.name,
            targetValue = 3.0,
            rewardMoney = 6_000_000_000L,
            rewardXp = 200,
            orderIndex = 5,
        ),
        MissionEntity(
            id = "m_iron_100",
            titleFa = "استخراج ۱۰۰ تن سنگ آهن",
            descriptionFa = "در مجموع ۱۰۰ تن سنگ آهن باعیار از پله‌های معدنی استخراج کنید.",
            missionType = MissionType.EXTRACT_IRON.name,
            targetValue = 100.0,
            rewardMoney = 20_000_000_000L,
            rewardXp = 520,
            orderIndex = 6,
        ),
        MissionEntity(
            id = "m_process_80",
            titleFa = "فرآوری ۸۰ تن ماده معدنی",
            descriptionFa = "با سنگ‌شکن، ۸۰ تن سنگ خام را به محصول فرآوری‌شده تبدیل کنید.",
            missionType = MissionType.PROCESS_ORE.name,
            targetValue = 80.0,
            rewardMoney = 16_000_000_000L,
            rewardXp = 440,
            orderIndex = 7,
        ),
        MissionEntity(
            id = "m_copper_50",
            titleFa = "تولید ۵۰ تن مس",
            descriptionFa = "مجموعاً ۵۰ تن مس استخراج و به انبار معدن منتقل کنید.",
            missionType = MissionType.PRODUCE_COPPER.name,
            targetValue = 50.0,
            rewardMoney = 40_000_000_000L,
            rewardXp = 850,
            orderIndex = 8,
        ),
    )

    suspend fun saveProfile(profile: GameProfileEntity) = dao.saveProfile(profile)
    suspend fun saveMachine(machine: MachineEntity) = dao.saveMachine(machine)
    suspend fun saveMachines(machines: List<MachineEntity>) = dao.saveMachines(machines)
    suspend fun saveOreItem(item: OreStockEntity) = dao.saveOreItem(item)
    suspend fun saveOreStock(items: List<OreStockEntity>) = dao.saveOreStock(items)
    suspend fun saveMission(mission: MissionEntity) = dao.saveMission(mission)
    suspend fun saveMissions(missions: List<MissionEntity>) = dao.saveMissions(missions)
    suspend fun saveBlock(block: QuarryBlockEntity) = dao.saveBlock(block)
    suspend fun saveBlocks(blocks: List<QuarryBlockEntity>) = dao.saveBlocks(blocks)
    suspend fun saveWorker(worker: WorkerEntity) = dao.saveWorker(worker)
    suspend fun addLedger(
        dayNumber: Int,
        titleFa: String,
        categoryFa: String,
        amount: Long,
        isIncome: Boolean,
    ) {
        dao.insertLedgerEntry(
            LedgerEntryEntity(
                dayNumber = dayNumber,
                titleFa = titleFa,
                categoryFa = categoryFa,
                amount = amount,
                isIncome = isIncome,
            )
        )
    }

    suspend fun getProfileOnce(): GameProfileEntity? = dao.getProfileOnce()
    suspend fun getMachinesOnce(): List<MachineEntity> = dao.getMachinesOnce()
    suspend fun getOreStockOnce(): List<OreStockEntity> = dao.getOreStockOnce()
    suspend fun getMissionsOnce(): List<MissionEntity> = dao.getMissionsOnce()
    suspend fun getBlocksOnce(): List<QuarryBlockEntity> = dao.getBlocksOnce()
    suspend fun getWorkersOnce(): List<WorkerEntity> = dao.getWorkersOnce()
    suspend fun getExplorationSitesOnce(): List<ExplorationSiteEntity> = dao.getExplorationSitesOnce()
    suspend fun saveExplorationSite(site: ExplorationSiteEntity) = dao.saveExplorationSite(site)
}
