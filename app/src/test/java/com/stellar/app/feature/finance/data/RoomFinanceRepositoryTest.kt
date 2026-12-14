package com.stellar.app.feature.finance.data

import com.stellar.app.core.database.dao.PaydayCycleDao
import com.stellar.app.core.database.dao.SinkingGoalDao
import com.stellar.app.core.database.dao.TransactionDao
import com.stellar.app.core.database.dao.WalletDao
import com.stellar.app.core.database.entity.PaydayCycleEntity
import com.stellar.app.core.database.entity.SinkingGoalEntity
import com.stellar.app.core.database.entity.TransactionEntity
import com.stellar.app.core.database.entity.WalletEntity
import com.stellar.app.feature.finance.domain.ExpenseCategory
import com.stellar.app.feature.finance.domain.TransactionType
import com.stellar.app.feature.finance.domain.WalletId
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class RoomFinanceRepositoryTest {

    private val jakartaZone: ZoneId = ZoneId.of("Asia/Jakarta")

    private lateinit var walletDao: FakeWalletDao
    private lateinit var paydayCycleDao: FakePaydayCycleDao
    private lateinit var sinkingGoalDao: FakeSinkingGoalDao
    private lateinit var transactionDao: FakeTransactionDao
    private lateinit var repository: RoomFinanceRepository

    @Before
    fun setUp() {
        walletDao = FakeWalletDao()
        paydayCycleDao = FakePaydayCycleDao()
        sinkingGoalDao = FakeSinkingGoalDao()
        transactionDao = FakeTransactionDao()
        repository = RoomFinanceRepository(
            walletDao = walletDao,
            paydayCycleDao = paydayCycleDao,
            sinkingGoalDao = sinkingGoalDao,
            transactionDao = transactionDao,
            transactionRunner = PassthroughTransactionRunner(),
            zoneId = jakartaZone
        )
    }

    private fun epochAt(year: Int, month: Int, day: Int, hour: Int = 9): Long =
        LocalDate.of(year, month, day)
            .atTime(hour, 0)
            .atZone(jakartaZone)
            .toInstant()
            .toEpochMilli()

    @Test
    fun ensureInitialized_isIdempotentAndSeedsFiveCanonicalWalletsAndOneActiveCycle() = runTest {
        val now = epochAt(2026, 12, 1)

        repository.ensureInitialized(now)
        repository.ensureInitialized(now + 10_000L)

        val wallets = repository.observeWallets().first()
        assertEquals(
            listOf(
                WalletId.SHOPEEPAY,
                WalletId.DANA,
                WalletId.CASH,
                WalletId.SUPERBANK,
                WalletId.SEABANK
            ),
            wallets.map { it.id }
        )
        assertTrue(wallets.all { it.balanceIdr == 0L })

        val activeCycle = repository.observeActiveCycle().first()
        assertNotNull(activeCycle)
        assertEquals(0L, activeCycle!!.monthlyBudgetIdr)
        assertTrue(activeCycle.isActive)
        assertEquals(1, repository.observeAllCycles().first().size)
    }

    @Test
    fun recordExpense_essentialAndNonEssential_updateWalletBalanceStreakFlagAndCycleExpense() = runTest {
        val now = epochAt(2026, 12, 2)
        repository.recordIncome(
            walletId = WalletId.SHOPEEPAY,
            amountIdr = 1_000_000L,
            occurredAtEpochMillis = now
        )

        repository.recordExpense(
            walletId = WalletId.SHOPEEPAY,
            amountIdr = 120_000L,
            category = ExpenseCategory.ELECTRICITY,
            note = "PLN Token",
            occurredAtEpochMillis = now + 1_000L
        )
        repository.recordExpense(
            walletId = WalletId.SHOPEEPAY,
            amountIdr = 45_000L,
            category = ExpenseCategory.SNACKS_COFFEE,
            note = "Iced Latte",
            occurredAtEpochMillis = now + 2_000L
        )

        val shopeePay = repository.observeWallets().first().first { it.id == WalletId.SHOPEEPAY }
        assertEquals(835_000L, shopeePay.balanceIdr)

        val activeCycleId = repository.observeActiveCycle().first()!!.id
        assertEquals(165_000L, repository.observeTotalExpenseForCycle(activeCycleId).first())

        val transactions = repository.observeRecentTransactions().first()
        val snackTx = transactions.first { it.category == ExpenseCategory.SNACKS_COFFEE }
        val electricityTx = transactions.first { it.category == ExpenseCategory.ELECTRICITY }

        assertFalse(snackTx.isEssentialExpense)
        assertTrue(snackTx.breaksNoSpendStreak)
        assertTrue(electricityTx.isEssentialExpense)
        assertFalse(electricityTx.breaksNoSpendStreak)
    }

    @Test
    fun recordIncome_increasesWalletBalanceWithoutIncreasingCycleExpense() = runTest {
        val now = epochAt(2026, 12, 3)

        repository.recordIncome(
            walletId = WalletId.SHOPEEPAY,
            amountIdr = 4_500_000L,
            externalSource = "Krom",
            note = "Monthly Salary",
            occurredAtEpochMillis = now
        )

        val shopeePay = repository.observeWallets().first().first { it.id == WalletId.SHOPEEPAY }
        assertEquals(4_500_000L, shopeePay.balanceIdr)

        val activeCycleId = repository.observeActiveCycle().first()!!.id
        assertEquals(0L, repository.observeTotalExpenseForCycle(activeCycleId).first())

        val tx = repository.observeRecentTransactions().first().single()
        assertEquals(TransactionType.INCOME, tx.type)
        assertEquals("Krom", tx.externalDestination)
        assertEquals(activeCycleId, tx.cycleId)
        assertFalse(tx.breaksNoSpendStreak)
    }

    @Test
    fun recordInternalTransfer_movesBalanceBetweenWalletsWithoutCountingAsExpenseAndRejectsSameWallet() =
        runTest {
            val now = epochAt(2026, 12, 4)
            repository.recordIncome(
                walletId = WalletId.SHOPEEPAY,
                amountIdr = 2_000_000L,
                occurredAtEpochMillis = now
            )

            repository.recordInternalTransfer(
                fromWalletId = WalletId.SHOPEEPAY,
                toWalletId = WalletId.DANA,
                amountIdr = 300_000L,
                note = "Daily lunch buffer",
                occurredAtEpochMillis = now + 1_000L
            )
            repository.recordInternalTransfer(
                fromWalletId = WalletId.SHOPEEPAY,
                toWalletId = WalletId.SUPERBANK,
                amountIdr = 500_000L,
                occurredAtEpochMillis = now + 2_000L
            )
            repository.recordInternalTransfer(
                fromWalletId = WalletId.SHOPEEPAY,
                toWalletId = WalletId.SEABANK,
                amountIdr = 400_000L,
                occurredAtEpochMillis = now + 3_000L
            )

            val wallets = repository.observeWallets().first().associateBy { it.id }
            assertEquals(800_000L, wallets.getValue(WalletId.SHOPEEPAY).balanceIdr)
            assertEquals(300_000L, wallets.getValue(WalletId.DANA).balanceIdr)
            assertEquals(500_000L, wallets.getValue(WalletId.SUPERBANK).balanceIdr)
            assertEquals(400_000L, wallets.getValue(WalletId.SEABANK).balanceIdr)

            val activeCycleId = repository.observeActiveCycle().first()!!.id
            assertEquals(0L, repository.observeTotalExpenseForCycle(activeCycleId).first())

            assertThrowsIllegalArgument {
                repository.recordInternalTransfer(
                    fromWalletId = WalletId.SHOPEEPAY,
                    toWalletId = WalletId.SHOPEEPAY,
                    amountIdr = 100_000L,
                    occurredAtEpochMillis = now + 4_000L
                )
            }
        }

    @Test
    fun recordInvestmentTransfer_deductsSourceWalletAndDoesNotAffectCycleExpenseOrNoSpendStreak() =
        runTest {
            val now = epochAt(2026, 12, 5)
            repository.recordIncome(
                walletId = WalletId.SHOPEEPAY,
                amountIdr = 3_000_000L,
                occurredAtEpochMillis = now
            )

            repository.recordInvestmentTransfer(
                fromWalletId = WalletId.SHOPEEPAY,
                amountIdr = 1_000_000L,
                externalDestination = "Bank Jago",
                note = "Monthly DCA",
                occurredAtEpochMillis = now + 1_000L
            )

            val shopeePay = repository.observeWallets().first().first { it.id == WalletId.SHOPEEPAY }
            assertEquals(2_000_000L, shopeePay.balanceIdr)

            val activeCycleId = repository.observeActiveCycle().first()!!.id
            assertEquals(0L, repository.observeTotalExpenseForCycle(activeCycleId).first())

            val investTx = repository.observeRecentTransactions().first()
                .first { it.type == TransactionType.INVESTMENT_TRANSFER }
            assertEquals("Bank Jago", investTx.externalDestination)
            assertFalse(investTx.breaksNoSpendStreak)
        }

    @Test
    fun superbankTargetAndReconcile_handlesTargetUpdatesZeroDeltaAndSignedAdjustments() = runTest {
        val now = epochAt(2026, 12, 6)
        repository.ensureInitialized(now)

        repository.updateWalletTarget(
            walletId = WalletId.SUPERBANK,
            targetAmountIdr = 15_000_000L,
            nowEpochMillis = now + 1_000L
        )
        assertEquals(
            15_000_000L,
            repository.observeWallets().first().first { it.id == WalletId.SUPERBANK }.targetAmountIdr
        )

        repository.updateWalletTarget(
            walletId = WalletId.SUPERBANK,
            targetAmountIdr = null,
            nowEpochMillis = now + 2_000L
        )
        assertNull(
            repository.observeWallets().first().first { it.id == WalletId.SUPERBANK }.targetAmountIdr
        )

        // Zero delta -> no transaction created
        val noOpTxId = repository.reconcileWalletBalance(
            walletId = WalletId.SUPERBANK,
            actualBalanceIdr = 0L,
            note = "Already accurate",
            nowEpochMillis = now + 3_000L
        )
        assertNull(noOpTxId)
        assertTrue(repository.observeRecentTransactions().first().isEmpty())

        // Positive delta (interest)
        val positiveTxId = repository.reconcileWalletBalance(
            walletId = WalletId.SUPERBANK,
            actualBalanceIdr = 5_025_000L,
            note = "Monthly interest",
            nowEpochMillis = now + 4_000L
        )
        assertNotNull(positiveTxId)

        // Negative delta (fee/correction)
        val negativeTxId = repository.reconcileWalletBalance(
            walletId = WalletId.SUPERBANK,
            actualBalanceIdr = 5_000_000L,
            note = "Adjustment",
            nowEpochMillis = now + 5_000L
        )
        assertNotNull(negativeTxId)

        val superbank = repository.observeWallets().first().first { it.id == WalletId.SUPERBANK }
        assertEquals(5_000_000L, superbank.balanceIdr)

        val activeCycleId = repository.observeActiveCycle().first()!!.id
        assertEquals(0L, repository.observeTotalExpenseForCycle(activeCycleId).first())

        val recent = repository.observeRecentTransactions().first()
        val positiveTx = recent.first { it.id == positiveTxId }
        val negativeTx = recent.first { it.id == negativeTxId }
        assertEquals(TransactionType.RECONCILE_ADJUSTMENT, positiveTx.type)
        assertEquals(5_025_000L, positiveTx.amountIdr)
        assertEquals(-25_000L, negativeTx.amountIdr)
        assertFalse(positiveTx.breaksNoSpendStreak)
        assertFalse(negativeTx.breaksNoSpendStreak)
    }

    @Test
    fun seaBankSinkingGoal_markAsPurchasedDeductsSeaBankWithoutCuttingSafeToSpendOrStreakAndPreventsDoublePurchase() =
        runTest {
            val now = epochAt(2026, 12, 7)
            repository.recordIncome(
                walletId = WalletId.SEABANK,
                amountIdr = 2_000_000L,
                occurredAtEpochMillis = now
            )

            val goalId = repository.addSinkingGoal(
                title = "Mechanical Keyboard",
                targetAmountIdr = 1_200_000L,
                notes = "75% wireless",
                walletId = WalletId.SEABANK,
                nowEpochMillis = now + 1_000L
            )

            val purchaseTxId = repository.markSinkingGoalPurchased(
                goalId = goalId,
                purchasedAmountIdr = 1_150_000L,
                note = "Bought on promo",
                nowEpochMillis = now + 2_000L
            )

            val seaBank = repository.observeWallets().first().first { it.id == WalletId.SEABANK }
            assertEquals(850_000L, seaBank.balanceIdr)

            val goal = repository.observeSinkingGoals(WalletId.SEABANK).first().single()
            assertTrue(goal.isPurchased)
            assertEquals(1_150_000L, goal.purchasedAmountIdr)
            assertEquals(now + 2_000L, goal.purchasedAtEpochMillis)

            val activeCycleId = repository.observeActiveCycle().first()!!.id
            assertEquals(0L, repository.observeTotalExpenseForCycle(activeCycleId).first())

            val purchaseTx = repository.observeRecentTransactions().first()
                .first { it.id == purchaseTxId }
            assertEquals(TransactionType.SINKING_PURCHASE, purchaseTx.type)
            assertEquals(goalId, purchaseTx.sinkingGoalId)
            assertFalse(purchaseTx.breaksNoSpendStreak)

            // Reject purchasing the same goal twice
            assertThrowsIllegalArgument {
                repository.markSinkingGoalPurchased(
                    goalId = goalId,
                    nowEpochMillis = now + 3_000L
                )
            }
        }

    @Test
    fun paydayCycle_updateConfigAndStartNewCycleIsolatesCycleExpenses() = runTest {
        val cycle1Start = epochAt(2026, 12, 1)
        repository.ensureInitialized(cycle1Start)

        repository.updateActiveCycleConfig(
            monthlyBudgetIdr = 3_000_000L,
            label = "December Cycle",
            nowEpochMillis = cycle1Start + 1_000L
        )
        val cycle1 = repository.observeActiveCycle().first()!!
        assertEquals(3_000_000L, cycle1.monthlyBudgetIdr)
        assertEquals("December Cycle", cycle1.label)

        repository.recordExpense(
            walletId = WalletId.CASH,
            amountIdr = 250_000L,
            category = ExpenseCategory.STAPLE_FOOD,
            occurredAtEpochMillis = epochAt(2026, 12, 10)
        )
        assertEquals(250_000L, repository.observeTotalExpenseForCycle(cycle1.id).first())

        val cycle2Start = epochAt(2026, 12, 20)
        val cycle2End = epochAt(2027, 1, 19)
        val cycle2Id = repository.startNewPaydayCycle(
            monthlyBudgetIdr = 3_500_000L,
            targetEndEpochMillis = cycle2End,
            label = "Early Payday Cycle",
            nowEpochMillis = cycle2Start
        )

        val activeCycle = repository.observeActiveCycle().first()!!
        assertEquals(cycle2Id, activeCycle.id)
        assertEquals(3_500_000L, activeCycle.monthlyBudgetIdr)
        assertTrue(activeCycle.isActive)

        val allCycles = repository.observeAllCycles().first()
        val closedCycle1 = allCycles.first { it.id == cycle1.id }
        assertFalse(closedCycle1.isActive)
        assertEquals(cycle2Start, closedCycle1.actualEndEpochMillis)

        // New cycle starts fresh at 0 expense
        assertEquals(0L, repository.observeTotalExpenseForCycle(cycle2Id).first())

        repository.recordExpense(
            walletId = WalletId.DANA,
            amountIdr = 60_000L,
            category = ExpenseCategory.DINING_OUT,
            occurredAtEpochMillis = cycle2Start + 5_000L
        )
        assertEquals(60_000L, repository.observeTotalExpenseForCycle(cycle2Id).first())
        assertEquals(250_000L, repository.observeTotalExpenseForCycle(cycle1.id).first())
    }

    @Test
    fun observeTransactionsForCycle_emitsOnlyTransactionsBelongingToRequestedCycle() = runTest {
        val cycle1Start = epochAt(2026, 12, 1)
        repository.ensureInitialized(cycle1Start)
        val cycle1Id = repository.observeActiveCycle().first()!!.id

        val cycle1IncomeId = repository.recordIncome(
            walletId = WalletId.SHOPEEPAY,
            amountIdr = 3_000_000L,
            occurredAtEpochMillis = epochAt(2026, 12, 1, hour = 10)
        )
        val cycle1ExpenseId = repository.recordExpense(
            walletId = WalletId.SHOPEEPAY,
            amountIdr = 70_000L,
            category = ExpenseCategory.STAPLE_FOOD,
            occurredAtEpochMillis = epochAt(2026, 12, 2, hour = 12)
        )

        val cycle2Start = epochAt(2026, 12, 20)
        val cycle2Id = repository.startNewPaydayCycle(
            monthlyBudgetIdr = 3_000_000L,
            targetEndEpochMillis = epochAt(2027, 1, 18),
            label = "Cycle 2",
            nowEpochMillis = cycle2Start
        )

        val cycle2ExpenseId = repository.recordExpense(
            walletId = WalletId.DANA,
            amountIdr = 55_000L,
            category = ExpenseCategory.SNACKS_COFFEE,
            occurredAtEpochMillis = cycle2Start + 3_600_000L
        )

        val cycle1Txs = repository.observeTransactionsForCycle(cycle1Id).first()
        val cycle2Txs = repository.observeTransactionsForCycle(cycle2Id).first()

        assertEquals(listOf(cycle1ExpenseId, cycle1IncomeId), cycle1Txs.map { it.id })
        assertTrue(cycle1Txs.all { it.cycleId == cycle1Id })

        assertEquals(listOf(cycle2ExpenseId), cycle2Txs.map { it.id })
        assertEquals(cycle2Id, cycle2Txs.single().cycleId)
    }

    @Test
    fun deleteTransaction_reversesBalanceForAllSixTransactionTypesAndReturnsFalseWhenMissing() =
        runTest {
            val now = epochAt(2026, 12, 8)
            repository.ensureInitialized(now)

            // 1) INCOME (+1_000_000 ShopeePay)
            val incomeId = repository.recordIncome(
                walletId = WalletId.SHOPEEPAY,
                amountIdr = 1_000_000L,
                occurredAtEpochMillis = now
            )
            // 2) EXPENSE (-200_000 ShopeePay)
            val expenseId = repository.recordExpense(
                walletId = WalletId.SHOPEEPAY,
                amountIdr = 200_000L,
                category = ExpenseCategory.STAPLE_FOOD,
                occurredAtEpochMillis = now + 1_000L
            )
            // 3) INTERNAL_TRANSFER (-300_000 ShopeePay, +300_000 DANA)
            val transferId = repository.recordInternalTransfer(
                fromWalletId = WalletId.SHOPEEPAY,
                toWalletId = WalletId.DANA,
                amountIdr = 300_000L,
                occurredAtEpochMillis = now + 2_000L
            )
            // 4) INVESTMENT_TRANSFER (-100_000 ShopeePay)
            val investId = repository.recordInvestmentTransfer(
                fromWalletId = WalletId.SHOPEEPAY,
                amountIdr = 100_000L,
                occurredAtEpochMillis = now + 3_000L
            )
            // 5) SINKING_PURCHASE (-150_000 SeaBank)
            val goalId = repository.addSinkingGoal(
                title = "Headphones",
                targetAmountIdr = 150_000L,
                walletId = WalletId.SEABANK,
                nowEpochMillis = now + 4_000L
            )
            val sinkingId = repository.markSinkingGoalPurchased(
                goalId = goalId,
                nowEpochMillis = now + 5_000L
            )
            // 6) RECONCILE_ADJUSTMENT (+400_000 Superbank)
            val reconcileId = repository.reconcileWalletBalance(
                walletId = WalletId.SUPERBANK,
                actualBalanceIdr = 400_000L,
                nowEpochMillis = now + 6_000L
            )!!

            // Delete all 6 transactions -> every wallet must return to 0L
            assertTrue(repository.deleteTransaction(reconcileId))
            assertTrue(repository.deleteTransaction(sinkingId))
            assertTrue(repository.deleteTransaction(investId))
            assertTrue(repository.deleteTransaction(transferId))
            assertTrue(repository.deleteTransaction(expenseId))
            assertTrue(repository.deleteTransaction(incomeId))
            assertFalse(repository.deleteTransaction(999_999L))

            val wallets = repository.observeWallets().first()
            wallets.forEach { wallet ->
                assertEquals(
                    "Expected ${wallet.id} balance to roll back to 0L",
                    0L,
                    wallet.balanceIdr
                )
            }
            assertTrue(repository.observeRecentTransactions().first().isEmpty())
        }

    @Test
    fun inputValidation_rejectsInvalidAmountsBlankTitlesAndNegativeBudgets() = runTest {
        val now = epochAt(2026, 12, 9)

        assertThrowsIllegalArgument {
            repository.recordExpense(
                walletId = WalletId.CASH,
                amountIdr = 0L,
                category = ExpenseCategory.OTHER,
                occurredAtEpochMillis = now
            )
        }
        assertThrowsIllegalArgument {
            repository.recordExpense(
                walletId = WalletId.CASH,
                amountIdr = -5_000L,
                category = ExpenseCategory.OTHER,
                occurredAtEpochMillis = now
            )
        }
        assertThrowsIllegalArgument {
            repository.recordInternalTransfer(
                fromWalletId = WalletId.SHOPEEPAY,
                toWalletId = WalletId.DANA,
                amountIdr = 0L,
                occurredAtEpochMillis = now
            )
        }
        assertThrowsIllegalArgument {
            repository.addSinkingGoal(
                title = "   ",
                targetAmountIdr = 500_000L,
                nowEpochMillis = now
            )
        }
        assertThrowsIllegalArgument {
            repository.updateActiveCycleConfig(
                monthlyBudgetIdr = -1L,
                nowEpochMillis = now
            )
        }
        assertThrowsIllegalArgument {
            repository.startNewPaydayCycle(
                monthlyBudgetIdr = -100L,
                targetEndEpochMillis = now + 86_400_000L,
                label = "Invalid",
                nowEpochMillis = now
            )
        }
    }

    private suspend fun assertThrowsIllegalArgument(block: suspend () -> Unit) {
        try {
            block()
            fail("Expected IllegalArgumentException to be thrown")
        } catch (_: IllegalArgumentException) {
            // Expected
        }
    }

    private class PassthroughTransactionRunner : FinanceTransactionRunner {
        override suspend fun <T> runInTransaction(block: suspend () -> T): T = block()
    }

    private class FakeWalletDao : WalletDao {
        private val wallets = LinkedHashMap<String, WalletEntity>()
        private val state = MutableStateFlow<List<WalletEntity>>(emptyList())

        private fun emitSnapshot() {
            state.value = wallets.values.sortedBy { it.sortOrder }
        }

        override fun observeAllWallets(): Flow<List<WalletEntity>> = state

        override suspend fun getAllWallets(): List<WalletEntity> = state.value

        override fun observeWalletById(walletId: String): Flow<WalletEntity?> =
            state.map { list -> list.firstOrNull { it.id == walletId } }

        override suspend fun getWalletById(walletId: String): WalletEntity? = wallets[walletId]

        override suspend fun insertWalletsIgnore(wallets: List<WalletEntity>) {
            wallets.forEach { entity ->
                if (!this.wallets.containsKey(entity.id)) {
                    this.wallets[entity.id] = entity
                }
            }
            emitSnapshot()
        }

        override suspend fun adjustBalance(
            walletId: String,
            deltaIdr: Long,
            updatedAtEpochMillis: Long
        ): Int {
            val current = wallets[walletId] ?: return 0
            wallets[walletId] = current.copy(
                balanceIdr = current.balanceIdr + deltaIdr,
                updatedAtEpochMillis = updatedAtEpochMillis
            )
            emitSnapshot()
            return 1
        }

        override suspend fun setBalance(
            walletId: String,
            balanceIdr: Long,
            updatedAtEpochMillis: Long
        ): Int {
            val current = wallets[walletId] ?: return 0
            wallets[walletId] = current.copy(
                balanceIdr = balanceIdr,
                updatedAtEpochMillis = updatedAtEpochMillis
            )
            emitSnapshot()
            return 1
        }

        override suspend fun updateTargetAmount(
            walletId: String,
            targetAmountIdr: Long?,
            updatedAtEpochMillis: Long
        ): Int {
            val current = wallets[walletId] ?: return 0
            wallets[walletId] = current.copy(
                targetAmountIdr = targetAmountIdr,
                updatedAtEpochMillis = updatedAtEpochMillis
            )
            emitSnapshot()
            return 1
        }

        override suspend fun countWallets(): Int = wallets.size
    }

    private class FakePaydayCycleDao : PaydayCycleDao {
        private var nextId = 1L
        private val cycles = LinkedHashMap<Long, PaydayCycleEntity>()
        private val state = MutableStateFlow<List<PaydayCycleEntity>>(emptyList())

        private fun emitSnapshot() {
            state.value = cycles.values.sortedWith(
                compareByDescending<PaydayCycleEntity> { it.startEpochMillis }
                    .thenByDescending { it.id }
            )
        }

        override fun observeActiveCycle(): Flow<PaydayCycleEntity?> =
            state.map { list -> list.filter { it.isActive }.maxByOrNull { it.id } }

        override suspend fun getActiveCycle(): PaydayCycleEntity? =
            cycles.values.filter { it.isActive }.maxByOrNull { it.id }

        override fun observeAllCycles(): Flow<List<PaydayCycleEntity>> = state

        override suspend fun insertCycle(cycle: PaydayCycleEntity): Long {
            val id = if (cycle.id == 0L) nextId++ else cycle.id
            cycles[id] = cycle.copy(id = id)
            emitSnapshot()
            return id
        }

        override suspend fun closeActiveCycles(actualEndEpochMillis: Long): Int {
            var updated = 0
            cycles.entries.forEach { (id, entity) ->
                if (entity.isActive) {
                    cycles[id] = entity.copy(
                        isActive = false,
                        actualEndEpochMillis = actualEndEpochMillis
                    )
                    updated++
                }
            }
            emitSnapshot()
            return updated
        }

        override suspend fun updateCycleBudget(cycleId: Long, monthlyBudgetIdr: Long): Int {
            val current = cycles[cycleId] ?: return 0
            cycles[cycleId] = current.copy(monthlyBudgetIdr = monthlyBudgetIdr)
            emitSnapshot()
            return 1
        }

        override suspend fun updateCycleConfig(
            cycleId: Long,
            label: String,
            targetEndEpochMillis: Long,
            monthlyBudgetIdr: Long
        ): Int {
            val current = cycles[cycleId] ?: return 0
            cycles[cycleId] = current.copy(
                label = label,
                targetEndEpochMillis = targetEndEpochMillis,
                monthlyBudgetIdr = monthlyBudgetIdr
            )
            emitSnapshot()
            return 1
        }
    }

    private class FakeSinkingGoalDao : SinkingGoalDao {
        private var nextId = 1L
        private val goals = LinkedHashMap<Long, SinkingGoalEntity>()
        private val state = MutableStateFlow<List<SinkingGoalEntity>>(emptyList())

        private fun emitSnapshot() {
            state.value = goals.values.sortedWith(
                compareBy<SinkingGoalEntity> { it.isPurchased }
                    .thenByDescending { it.createdAtEpochMillis }
                    .thenByDescending { it.id }
            )
        }

        override fun observeGoalsForWallet(walletId: String): Flow<List<SinkingGoalEntity>> =
            state.map { list -> list.filter { it.walletId == walletId } }

        override fun observeAllGoals(): Flow<List<SinkingGoalEntity>> = state

        override suspend fun getGoalById(goalId: Long): SinkingGoalEntity? = goals[goalId]

        override suspend fun insertGoal(goal: SinkingGoalEntity): Long {
            val id = if (goal.id == 0L) nextId++ else goal.id
            goals[id] = goal.copy(id = id)
            emitSnapshot()
            return id
        }

        override suspend fun updateGoal(goal: SinkingGoalEntity): Int {
            if (!goals.containsKey(goal.id)) return 0
            goals[goal.id] = goal
            emitSnapshot()
            return 1
        }

        override suspend fun markAsPurchased(
            goalId: Long,
            purchasedAmountIdr: Long,
            purchasedAtEpochMillis: Long
        ): Int {
            val current = goals[goalId] ?: return 0
            if (current.isPurchased) return 0
            goals[goalId] = current.copy(
                isPurchased = true,
                purchasedAmountIdr = purchasedAmountIdr,
                purchasedAtEpochMillis = purchasedAtEpochMillis
            )
            emitSnapshot()
            return 1
        }

        override suspend fun deleteGoalById(goalId: Long): Int {
            val removed = goals.remove(goalId) != null
            if (removed) emitSnapshot()
            return if (removed) 1 else 0
        }
    }

    private class FakeTransactionDao : TransactionDao {
        private var nextId = 1L
        private val transactions = LinkedHashMap<Long, TransactionEntity>()
        private val state = MutableStateFlow<List<TransactionEntity>>(emptyList())

        private fun emitSnapshot() {
            state.value = transactions.values.sortedWith(
                compareByDescending<TransactionEntity> { it.occurredAtEpochMillis }
                    .thenByDescending { it.id }
            )
        }

        override fun observeRecentTransactions(limit: Int): Flow<List<TransactionEntity>> =
            state.map { it.take(limit) }

        override fun observeTransactionsForCycle(cycleId: Long): Flow<List<TransactionEntity>> =
            state.map { list -> list.filter { it.cycleId == cycleId } }

        override fun observeTotalExpenseForCycle(
            cycleId: Long,
            type: TransactionType
        ): Flow<Long> = state.map { list ->
            list.filter { it.cycleId == cycleId && it.type == type }
                .sumOf { it.amountIdr }
        }

        override suspend fun getTotalExpenseForCycle(
            cycleId: Long,
            type: TransactionType
        ): Long = transactions.values
            .filter { it.cycleId == cycleId && it.type == type }
            .sumOf { it.amountIdr }

        override fun observeTransactionsForWallet(
            walletId: String,
            limit: Int
        ): Flow<List<TransactionEntity>> = state.map { list ->
            list.filter { it.walletId == walletId || it.counterpartyWalletId == walletId }
                .take(limit)
        }

        override suspend fun getTransactionById(transactionId: Long): TransactionEntity? =
            transactions[transactionId]

        override suspend fun getTransactionByExternalRefId(externalRefId: String): TransactionEntity? =
            transactions.values.firstOrNull { it.externalRefId == externalRefId }

        override suspend fun insertTransaction(transaction: TransactionEntity): Long {
            val id = if (transaction.id == 0L) nextId++ else transaction.id
            transactions[id] = transaction.copy(id = id)
            emitSnapshot()
            return id
        }

        override suspend fun deleteTransactionById(transactionId: Long): Int {
            val removed = transactions.remove(transactionId) != null
            if (removed) emitSnapshot()
            return if (removed) 1 else 0
        }
    }
}
