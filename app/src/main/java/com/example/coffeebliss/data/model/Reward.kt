package com.example.coffeebliss.data.model

/**
 * Catalog rewards (redeemed with the spendable points balance). Separate from
 * the free-item vouchers earned from lifetime points.
 */
enum class Reward(val displayName: String, val cost: Int) {
    GREEN_TEA("Green Tea", 50),
    MATCHA_LATTE("Matcha Latte", 100),
    VEGGIE_WRAP("Veggie Wrap", 150)
}
