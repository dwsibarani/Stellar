package com.stellar.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.stellar.app.core.database.entity.PaydayCycleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaydayCycleDao {

    @Query("SELECT * FROM payday_cycles WHERE is_active = 1 ORDER BY id DESC LIMIT 1")
    fun observeActiveCycle(): Flow<PaydayCycleEntity?>

    @Query("SELECT * FROM payday_cycles WHERE is_active = 1 ORDER BY id DESC LIMIT 1")
    suspend fun getActiveCycle(): PaydayCycleEntity?

    @Query("SELECT * FROM payday_cycles ORDER BY start_epoch_millis DESC, id DESC")
    fun observeAllCycles(): Flow<List<PaydayCycleEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCycle(cycle: PaydayCycleEntity): Long

    @Query(
        """
        UPDATE payday_cycles
        SET is_active = 0,
            actual_end_epoch_millis = :actualEndEpochMillis
        WHERE is_active = 1
        """
    )
    suspend fun closeActiveCycles(actualEndEpochMillis: Long): Int

    @Query(
        """
        UPDATE payday_cycles
        SET monthly_budget_idr = :monthlyBudgetIdr
        WHERE id = :cycleId
        """
    )
    suspend fun updateCycleBudget(
        cycleId: Long,
        monthlyBudgetIdr: Long
    ): Int

    @Query(
        """
        UPDATE payday_cycles
        SET label = :label,
            target_end_epoch_millis = :targetEndEpochMillis,
            monthly_budget_idr = :monthlyBudgetIdr
        WHERE id = :cycleId
        """
    )
    suspend fun updateCycleConfig(
        cycleId: Long,
        label: String,
        targetEndEpochMillis: Long,
        monthlyBudgetIdr: Long
    ): Int
}
