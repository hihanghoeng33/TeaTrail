package com.example.coffeebliss.data.repository

import com.example.coffeebliss.data.local.dao.OrderDao
import com.example.coffeebliss.data.local.entity.CafeOrder
import com.example.coffeebliss.data.model.MenuItem
import kotlinx.coroutines.flow.Flow

class OrderRepository(private val orderDao: OrderDao) {

    fun observePendingForMember(memberId: Long): Flow<List<CafeOrder>> =
        orderDao.observePendingForMember(memberId)

    /** Saves the member's cart as a pending order for the cashier to ring up. */
    suspend fun placeOrder(memberId: Long, cart: Map<MenuItem, Int>): Result<Unit> {
        val entries = cart.filterValues { it > 0 }
        if (entries.isEmpty()) {
            return Result.failure(IllegalStateException("Your cart is empty."))
        }
        val summary = entries.entries.joinToString(", ") { (item, qty) -> "${qty}x ${item.name}" }
        val total = entries.entries.sumOf { (item, qty) -> item.price * qty }
        return try {
            orderDao.insert(
                CafeOrder(memberId = memberId, itemSummary = summary, totalAmount = total)
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
