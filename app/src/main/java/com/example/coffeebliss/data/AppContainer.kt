package com.example.coffeebliss.data

import android.content.Context
import com.example.coffeebliss.data.local.TeaTrailDatabase
import com.example.coffeebliss.data.repository.AuthRepository
import com.example.coffeebliss.data.repository.MemberRepository
import com.example.coffeebliss.data.repository.OrderRepository
import com.example.coffeebliss.data.repository.TransactionRepository

/** Tiny manual dependency container (keeps the app Hilt-free for clarity). */
class AppContainer(context: Context) {
    private val database = TeaTrailDatabase.getInstance(context)

    val authRepository = AuthRepository(database.memberDao(), database.adminDao())
    val memberRepository = MemberRepository(database.memberDao())
    val transactionRepository = TransactionRepository(database)
    val orderRepository = OrderRepository(database.orderDao())
}
