package com.example.coffeebliss.util

import java.security.MessageDigest

/**
 * Simple SHA-256 hashing for storing passwords locally.
 *
 * NOTE: This is demo-grade only. A production app must use a salted, slow
 * password hash such as bcrypt/scrypt/Argon2. See README "Security notes".
 */
object Hashing {
    fun sha256(input: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
