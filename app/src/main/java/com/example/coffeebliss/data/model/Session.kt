package com.example.coffeebliss.data.model

/** Who is currently signed in. */
enum class UserRole { MEMBER, ADMIN }

/** In-memory session state held for the lifetime of the app process. */
data class Session(
    val role: UserRole,
    val memberId: Long? = null // set only when role == MEMBER
)
