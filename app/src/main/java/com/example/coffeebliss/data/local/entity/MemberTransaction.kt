package com.example.coffeebliss.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A completed purchase recorded by a cashier. */
@Entity(
    tableName = "transactions",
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
data class MemberTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    /** Subtotal before the tier discount. */
    val grossAmount: Double,
    /** Applied flat tier discount, 0.0..1.0. */
    val discountRate: Double,
    /** Amount actually paid after discount. Points are earned on this. */
    val finalAmount: Double,
    val pointEarned: Int,
    /** Tier at time of purchase (for the history view). */
    val tierName: String,
    /** What was bought, e.g. "2x Green Tea, 1x Trail Mix" or "Walk-in". */
    val note: String = "",
    val date: Long = System.currentTimeMillis()
)
