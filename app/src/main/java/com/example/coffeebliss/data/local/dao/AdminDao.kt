package com.example.coffeebliss.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.coffeebliss.data.local.entity.Admin

@Dao
interface AdminDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(admin: Admin): Long

    @Query("SELECT * FROM admins WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): Admin?

    @Query("SELECT COUNT(*) FROM admins")
    suspend fun count(): Int
}
