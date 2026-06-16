package com.example.coffeebliss.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.example.coffeebliss.data.local.dao.AdminDao
import com.example.coffeebliss.data.local.dao.MemberDao
import com.example.coffeebliss.data.local.entity.Admin
import com.example.coffeebliss.data.local.entity.Member
import com.example.coffeebliss.util.Hashing

class AuthRepository(
    private val memberDao: MemberDao,
    private val adminDao: AdminDao
) {

    /** Seeds the single built-in admin account on first launch. */
    suspend fun ensureDefaultAdmin() {
        if (adminDao.count() == 0) {
            adminDao.insert(
                Admin(
                    email = DEFAULT_ADMIN_EMAIL,
                    passwordHash = Hashing.sha256(DEFAULT_ADMIN_PASSWORD)
                )
            )
        }
    }

    /** Returns the member on success, or null if credentials are wrong. */
    suspend fun loginMember(email: String, password: String): Member? {
        val member = memberDao.getByEmail(email.trim().lowercase()) ?: return null
        return if (member.passwordHash == Hashing.sha256(password)) member else null
    }

    suspend fun loginAdmin(email: String, password: String): Boolean {
        val admin = adminDao.getByEmail(email.trim().lowercase()) ?: return false
        return admin.passwordHash == Hashing.sha256(password)
    }

    /**
     * Creates a member account. Used by both self sign-up and admin "add member".
     * Returns the new member id, or a failure if the email is already taken.
     */
    suspend fun registerMember(
        name: String,
        email: String,
        phone: String,
        rawPassword: String
    ): Result<Long> {
        val normalizedEmail = email.trim().lowercase()
        if (memberDao.getByEmail(normalizedEmail) != null) {
            return Result.failure(IllegalStateException("Email is already registered."))
        }
        return try {
            val id = memberDao.insert(
                Member(
                    name = name.trim(),
                    email = normalizedEmail,
                    phone = phone.trim(),
                    passwordHash = Hashing.sha256(rawPassword)
                )
            )
            Result.success(id)
        } catch (e: SQLiteConstraintException) {
            Result.failure(IllegalStateException("Email is already registered."))
        }
    }

    companion object {
        const val DEFAULT_ADMIN_EMAIL = "admin@teatrail.com"
        const val DEFAULT_ADMIN_PASSWORD = "admin123"
    }
}
