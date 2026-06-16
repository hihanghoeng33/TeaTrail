package com.example.coffeebliss.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.coffeebliss.data.model.LoyaltyRules
import com.example.coffeebliss.data.model.MembershipTier

@Entity(
    tableName = "members",
    indices = [Index(value = ["email"], unique = true)]
)
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    /** Total points ever earned. Drives the tier and only ever increases. */
    val lifetimePoints: Int = 0,
    /** Spendable balance. Increases on earning, decreases on redeem. */
    val pointsBalance: Int = 0,
    /** How many free-drink vouchers have been used. */
    val usedVouchers: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    /** Human-friendly member number, e.g. "CB-000007". */
    val memberNumber: String get() = "TT-%06d".format(id)

    val tier: MembershipTier get() = LoyaltyRules.tierFor(lifetimePoints)

    val vouchersAvailable: Int
        get() = LoyaltyRules.vouchersAvailable(lifetimePoints, usedVouchers)
}
