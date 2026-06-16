package com.example.coffeebliss.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

const val ORDER_PENDING = "PENDING"
const val ORDER_FULFILLED = "FULFILLED"
const val ORDER_CANCELLED = "CANCELLED"

/**
 * An in-app order a member assembles as a cart. The cashier rings it up at the
 * counter (which turns it into a transaction and marks it FULFILLED).
 */
@Entity(
    tableName = "orders",
    foreignKeys = [
        ForeignKey(
            entity = Member::class,
            parentColumns = ["id"],
            childColumns = ["memberId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("memberId")]
)
data class CafeOrder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    /** Denormalised item summary, e.g. "2x Green Tea, 1x Trail Mix". */
    val itemSummary: String,
    /** Subtotal before any tier discount. */
    val totalAmount: Double,
    val status: String = ORDER_PENDING,
    val createdAt: Long = System.currentTimeMillis()
)
