package com.stellar.app.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.stellar.app.core.database.dao.PaydayCycleDao
import com.stellar.app.core.database.dao.SinkingGoalDao
import com.stellar.app.core.database.dao.TransactionDao
import com.stellar.app.core.database.dao.WalletDao
import com.stellar.app.core.database.entity.PaydayCycleEntity
import com.stellar.app.core.database.entity.SinkingGoalEntity
import com.stellar.app.core.database.entity.TransactionEntity
import com.stellar.app.core.database.entity.WalletEntity

@Database(
    entities = [
        WalletEntity::class,
        PaydayCycleEntity::class,
        SinkingGoalEntity::class,
        TransactionEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(StellarTypeConverters::class)
abstract class StellarDatabase : RoomDatabase() {

    abstract fun walletDao(): WalletDao

    abstract fun paydayCycleDao(): PaydayCycleDao

    abstract fun sinkingGoalDao(): SinkingGoalDao

    abstract fun transactionDao(): TransactionDao

    companion object {
        const val DATABASE_NAME: String = "stellar.db"

        fun create(context: Context): StellarDatabase = Room.databaseBuilder(
            context.applicationContext,
            StellarDatabase::class.java,
            DATABASE_NAME
        ).build()
    }
}
