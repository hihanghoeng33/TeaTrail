package com.example.coffeebliss.data.model

/**
 * The three membership tiers. A member's tier is derived purely from their
 * accumulated [Member.lifetimePoints] (it never goes down). Each tier grants a
 * flat percentage discount on the whole order.
 */
enum class MembershipTier(
    val displayName: String,
    val minLifetimePoints: Int,
    val discountPercent: Int,
) {
    GARDENER("Gardener", 0, 5),
    ADVENTURER("Adventurer", 100, 10),
    NATURE_LOVER("Nature Lover", 300, 15);

    val nextTierThreshold: Int?
        get() = entries.firstOrNull { it.minLifetimePoints > this.minLifetimePoints }?.minLifetimePoints

    val nextTier: MembershipTier?
        get() = entries.firstOrNull { it.minLifetimePoints > this.minLifetimePoints }

    companion object {
        fun fromLifetimePoints(lifetimePoints: Int): MembershipTier =
            entries.last { lifetimePoints >= it.minLifetimePoints }
    }
}
