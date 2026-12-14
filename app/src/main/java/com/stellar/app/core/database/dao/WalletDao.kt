package com.stellar.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.stellar.app.core.database.entity.WalletEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {

    @Query("SELECT * FROM wallets ORDER BY sort_order ASC")
    fun observeAllWallets(): Flow<List<WalletEntity>>

    @Query("SELECT * FROM wallets ORDER BY sort_order ASC")
    suspend fun getAllWallets(): List<WalletEntity>

    @Query("SELECT * FROM wallets WHERE id = :walletId LIMIT 1")
    fun observeWalletById(walletId: String): Flow<WalletEntity?>

    @Query("SELECT * FROM wallets WHERE id = :walletId LIMIT 1")
    suspend fun getWalletById(walletId: String): WalletEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWalletsIgnore(wallets: List<WalletEntity>)

    @Query(
        """
        UPDATE wallets
        SET balance_idr = balance_idr + :deltaIdr,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE id = :walletId
        """
    )
    suspend fun adjustBalance(
        walletId: String,
        deltaIdr: Long,
        updatedAtEpochMillis: Long
    ): Int

    @Query(
        """
        UPDATE wallets
        SET balance_idr = :balanceIdr,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE id = :walletId
        """
    )
    suspend fun setBalance(
        walletId: String,
        balanceIdr: Long,
        updatedAtEpochMillis: Long
    ): Int

    @Query(
        """
        UPDATE wallets
        SET target_amount_idr = :targetAmountIdr,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE id = :walletId
        """
    )
    suspend fun updateTargetAmount(
        walletId: String,
        targetAmountIdr: Long?,
        updatedAtEpochMillis: Long
    ): Int

    @Query("SELECT COUNT(*) FROM wallets")
    suspend fun countWallets(): Int
}
