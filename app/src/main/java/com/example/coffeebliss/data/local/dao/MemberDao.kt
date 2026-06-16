package com.example.coffeebliss.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.coffeebliss.data.local.entity.Member
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {

    @Insert
    suspend fun insert(member: Member): Long

    @Update
    suspend fun update(member: Member)

    @Query("SELECT * FROM members ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<Member>>

    @Query("SELECT COUNT(*) FROM members")
    fun observeCount(): Flow<Int>

    @Query("SELECT * FROM members WHERE id = :id")
    fun observeById(id: Long): Flow<Member?>

    @Query("SELECT * FROM members WHERE id = :id")
    suspend fun getById(id: Long): Member?

    @Query("SELECT * FROM members WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): Member?
}
