package com.example.coffeebliss.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.coffeebliss.data.local.entity.MemberTransaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert
    suspend fun insert(transaction: MemberTransaction): Long

    @Query("SELECT * FROM transactions WHERE memberId = :memberId ORDER BY date DESC")
    fun observeForMember(memberId: Long): Flow<List<MemberTransaction>>
}
