package com.example.coffeebliss.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.coffeebliss.data.local.entity.CafeOrder
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {

    @Insert
    suspend fun insert(order: CafeOrder): Long

    @Query("SELECT * FROM orders WHERE memberId = :memberId AND status = 'PENDING' ORDER BY createdAt DESC")
    fun observePendingForMember(memberId: Long): Flow<List<CafeOrder>>

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getById(id: Long): CafeOrder?

    @Query("UPDATE orders SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)
}
