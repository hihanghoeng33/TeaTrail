package com.example.coffeebliss.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.coffeebliss.data.local.dao.AdminDao
import com.example.coffeebliss.data.local.dao.MemberDao
import com.example.coffeebliss.data.local.dao.OrderDao
import com.example.coffeebliss.data.local.dao.TransactionDao
import com.example.coffeebliss.data.local.entity.Admin
import com.example.coffeebliss.data.local.entity.CafeOrder
import com.example.coffeebliss.data.local.entity.Member
import com.example.coffeebliss.data.local.entity.MemberTransaction

@Database(
    entities = [Member::class, MemberTransaction::class, Admin::class, CafeOrder::class],
    version = 1,
    exportSchema = false
)
abstract class TeaTrailDatabase : RoomDatabase() {

    abstract fun memberDao(): MemberDao
    abstract fun transactionDao(): TransactionDao
    abstract fun adminDao(): AdminDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: TeaTrailDatabase? = null

        fun getInstance(context: Context): TeaTrailDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TeaTrailDatabase::class.java,
                    "tea_trail.db"
                ).build().also { INSTANCE = it }
            }
    }
}
