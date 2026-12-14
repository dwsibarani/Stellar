package com.stellar.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.stellar.app.core.database.entity.TransactionEntity
import com.stellar.app.feature.finance.domain.TransactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query(
        """
        SELECT * FROM transactions
        ORDER BY occurred_at_epoch_millis DESC, id DESC
        LIMIT :limit
        """
    )
    fun observeRecentTransactions(limit: Int = 50): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE cycle_id = :cycleId
        ORDER BY occurred_at_epoch_millis DESC, id DESC
        """
    )
    fun observeTransactionsForCycle(cycleId: Long): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT COALESCE(SUM(amount_idr), 0) FROM transactions
        WHERE cycle_id = :cycleId AND type = :type
        """
    )
    fun observeTotalExpenseForCycle(
        cycleId: Long,
        type: TransactionType = TransactionType.EXPENSE
    ): Flow<Long>

    @Query(
        """
        SELECT COALESCE(SUM(amount_idr), 0) FROM transactions
        WHERE cycle_id = :cycleId AND type = :type
        """
    )
    suspend fun getTotalExpenseForCycle(
        cycleId: Long,
        type: TransactionType = TransactionType.EXPENSE
    ): Long

    @Query(
        """
        SELECT * FROM transactions
        WHERE wallet_id = :walletId OR counterparty_wallet_id = :walletId
        ORDER BY occurred_at_epoch_millis DESC, id DESC
        LIMIT :limit
        """
    )
    fun observeTransactionsForWallet(
        walletId: String,
        limit: Int = 50
    ): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :transactionId LIMIT 1")
    suspend fun getTransactionById(transactionId: Long): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE external_ref_id = :externalRefId LIMIT 1")
    suspend fun getTransactionByExternalRefId(externalRefId: String): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Query("DELETE FROM transactions WHERE id = :transactionId")
    suspend fun deleteTransactionById(transactionId: Long): Int
}
