package com.stellar.app.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "payday_cycles",
    indices = [
        Index(value = ["is_active"], name = "idx_payday_cycles_active")
    ]
)
data class PaydayCycleEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "label")
    val label: String,
    @ColumnInfo(name = "start_epoch_millis")
    val startEpochMillis: Long,
    @ColumnInfo(name = "target_end_epoch_millis")
    val targetEndEpochMillis: Long,
    @ColumnInfo(name = "actual_end_epoch_millis")
    val actualEndEpochMillis: Long? = null,
    @ColumnInfo(name = "monthly_budget_idr")
    val monthlyBudgetIdr: Long = 0L,
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,
    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
