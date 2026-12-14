package com.stellar.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.stellar.app.core.database.entity.SinkingGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SinkingGoalDao {

    @Query(
        """
        SELECT * FROM sinking_goals
        WHERE wallet_id = :walletId
        ORDER BY is_purchased ASC, created_at_epoch_millis DESC, id DESC
        """
    )
    fun observeGoalsForWallet(walletId: String): Flow<List<SinkingGoalEntity>>

    @Query(
        """
        SELECT * FROM sinking_goals
        ORDER BY is_purchased ASC, created_at_epoch_millis DESC, id DESC
        """
    )
    fun observeAllGoals(): Flow<List<SinkingGoalEntity>>

    @Query("SELECT * FROM sinking_goals WHERE id = :goalId LIMIT 1")
    suspend fun getGoalById(goalId: Long): SinkingGoalEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertGoal(goal: SinkingGoalEntity): Long

    @Update
    suspend fun updateGoal(goal: SinkingGoalEntity): Int

    @Query(
        """
        UPDATE sinking_goals
        SET is_purchased = 1,
            purchased_amount_idr = :purchasedAmountIdr,
            purchased_at_epoch_millis = :purchasedAtEpochMillis
        WHERE id = :goalId AND is_purchased = 0
        """
    )
    suspend fun markAsPurchased(
        goalId: Long,
        purchasedAmountIdr: Long,
        purchasedAtEpochMillis: Long
    ): Int

    @Query("DELETE FROM sinking_goals WHERE id = :goalId")
    suspend fun deleteGoalById(goalId: Long): Int
}
