package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SultanMineDao {
    @Query("SELECT * FROM game_profile WHERE id = 1")
    fun observeProfile(): Flow<GameProfileEntity?>

    @Query("SELECT * FROM game_profile WHERE id = 1")
    suspend fun getProfileOnce(): GameProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: GameProfileEntity)

    @Query("SELECT * FROM machines")
    fun observeMachines(): Flow<List<MachineEntity>>

    @Query("SELECT * FROM machines")
    suspend fun getMachinesOnce(): List<MachineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMachines(machines: List<MachineEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMachine(machine: MachineEntity)

    @Query("SELECT * FROM ore_stock")
    fun observeOreStock(): Flow<List<OreStockEntity>>

    @Query("SELECT * FROM ore_stock")
    suspend fun getOreStockOnce(): List<OreStockEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveOreStock(items: List<OreStockEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveOreItem(item: OreStockEntity)

    @Query("SELECT * FROM missions ORDER BY orderIndex ASC")
    fun observeMissions(): Flow<List<MissionEntity>>

    @Query("SELECT * FROM missions ORDER BY orderIndex ASC")
    suspend fun getMissionsOnce(): List<MissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMissions(missions: List<MissionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMission(mission: MissionEntity)

    @Query("SELECT * FROM ledger_entries ORDER BY id DESC LIMIT 40")
    fun observeLedger(): Flow<List<LedgerEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerEntry(entry: LedgerEntryEntity)

    @Query("DELETE FROM ledger_entries")
    suspend fun clearLedger()

    @Query("SELECT * FROM quarry_blocks ORDER BY row ASC, col ASC")
    fun observeBlocks(): Flow<List<QuarryBlockEntity>>

    @Query("SELECT * FROM quarry_blocks ORDER BY row ASC, col ASC")
    suspend fun getBlocksOnce(): List<QuarryBlockEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBlocks(blocks: List<QuarryBlockEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBlock(block: QuarryBlockEntity)

    @Query("SELECT * FROM workers")
    fun observeWorkers(): Flow<List<WorkerEntity>>

    @Query("SELECT * FROM workers")
    suspend fun getWorkersOnce(): List<WorkerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWorkers(workers: List<WorkerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWorker(worker: WorkerEntity)

    @Query("SELECT * FROM exploration_sites")
    fun observeExplorationSites(): Flow<List<ExplorationSiteEntity>>

    @Query("SELECT * FROM exploration_sites")
    suspend fun getExplorationSitesOnce(): List<ExplorationSiteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveExplorationSites(sites: List<ExplorationSiteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveExplorationSite(site: ExplorationSiteEntity)

    @Query("DELETE FROM game_profile")
    suspend fun clearProfile()

    @Query("DELETE FROM machines")
    suspend fun clearMachines()

    @Query("DELETE FROM ore_stock")
    suspend fun clearOreStock()

    @Query("DELETE FROM missions")
    suspend fun clearMissions()

    @Query("DELETE FROM quarry_blocks")
    suspend fun clearBlocks()

    @Query("DELETE FROM workers")
    suspend fun clearWorkers()

    @Query("DELETE FROM exploration_sites")
    suspend fun clearExplorationSites()
}
