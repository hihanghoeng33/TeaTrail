package com.example.coffeebliss.data.repository

import androidx.room.withTransaction
import com.example.coffeebliss.data.local.TeaTrailDatabase
import com.example.coffeebliss.data.local.entity.MemberTransaction
import com.example.coffeebliss.data.local.entity.ORDER_FULFILLED
import com.example.coffeebliss.data.model.LoyaltyRules
import com.example.coffeebliss.data.model.MembershipTier
import kotlinx.coroutines.flow.Flow

data class PurchaseResult(
    val tierAtPurchase: MembershipTier,
    val discountRate: Double,
    val grossAmount: Double,
    val finalAmount: Double,
    val pointEarned: Int,
    val newLifetimePoints: Int,
    val newTier: MembershipTier
)

class TransactionRepository(private val db: TeaTrailDatabase) {

    private val memberDao = db.memberDao()
    private val transactionDao = db.transactionDao()
    private val orderDao = db.orderDao()

    fun observeForMember(memberId: Long): Flow<List<MemberTransaction>> =
        transactionDao.observeForMember(memberId)

    /** Records a purchase: flat tier discount, points on the discounted amount. */
    suspend fun recordPurchase(
        memberId: Long,
        grossAmount: Double,
        note: String = ""
    ): Result<PurchaseResult> {
        if (grossAmount <= 0) {
            return Result.failure(IllegalArgumentException("Amount must be greater than zero."))
        }
        return try {
            val result = db.withTransaction { applyPurchase(memberId, grossAmount, note) }
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Rings up a pending order: records the purchase and marks the order fulfilled. */
    suspend fun fulfillOrder(orderId: Long): Result<PurchaseResult> {
        return try {
            val result = db.withTransaction {
                val order = orderDao.getById(orderId)
                    ?: throw IllegalStateException("Order not found.")
                val res = applyPurchase(order.memberId, order.totalAmount, order.itemSummary)
                orderDao.updateStatus(orderId, ORDER_FULFILLED)
                res
            }
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun applyPurchase(
        memberId: Long,
        grossAmount: Double,
        note: String
    ): PurchaseResult {
        val member = memberDao.getById(memberId)
            ?: throw IllegalStateException("Member not found.")
        val tier = member.tier
        val rate = LoyaltyRules.discountRate(tier)
        val finalAmount = grossAmount * (1.0 - rate)
        val points = LoyaltyRules.pointsForAmount(finalAmount)
        val newLifetime = member.lifetimePoints + points

        transactionDao.insert(
            MemberTransaction(
                memberId = memberId,
                grossAmount = grossAmount,
                discountRate = rate,
                finalAmount = finalAmount,
                pointEarned = points,
                tierName = tier.displayName,
                note = note
            )
        )
        memberDao.update(
            member.copy(
                lifetimePoints = newLifetime,
                pointsBalance = member.pointsBalance + points
            )
        )
        return PurchaseResult(
            tierAtPurchase = tier,
            discountRate = rate,
            grossAmount = grossAmount,
            finalAmount = finalAmount,
            pointEarned = points,
            newLifetimePoints = newLifetime,
            newTier = LoyaltyRules.tierFor(newLifetime)
        )
    }
}
