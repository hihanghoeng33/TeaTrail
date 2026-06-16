package com.example.coffeebliss.data.model

/** Single source of truth for all loyalty maths. */
object LoyaltyRules {

    /** 1 point earned per Rp10.000 paid. */
    const val RUPIAH_PER_POINT = 10_000

    /** Lifetime points above which the free-item perk starts (top tier). */
    const val VOUCHER_START_POINTS = 300

    /** Each additional 100 lifetime points past 300 earns one free-item voucher. */
    const val VOUCHER_STEP_POINTS = 100

    fun pointsForAmount(amount: Double): Int = (amount / RUPIAH_PER_POINT).toInt()

    fun tierFor(lifetimePoints: Int): MembershipTier =
        MembershipTier.fromLifetimePoints(lifetimePoints)

    /** Flat discount rate (0.0..1.0) for the member's tier. */
    fun discountRate(tier: MembershipTier): Double = tier.discountPercent / 100.0

    /** Free-item vouchers earned over a member's lifetime. */
    fun vouchersEarned(lifetimePoints: Int): Int =
        if (lifetimePoints > VOUCHER_START_POINTS)
            (lifetimePoints - VOUCHER_START_POINTS) / VOUCHER_STEP_POINTS
        else 0

    fun vouchersAvailable(lifetimePoints: Int, usedVouchers: Int): Int =
        (vouchersEarned(lifetimePoints) - usedVouchers).coerceAtLeast(0)
}
