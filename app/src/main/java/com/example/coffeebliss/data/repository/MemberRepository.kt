package com.example.coffeebliss.data.repository

import com.example.coffeebliss.data.local.dao.MemberDao
import com.example.coffeebliss.data.local.entity.Member
import com.example.coffeebliss.data.model.Reward
import kotlinx.coroutines.flow.Flow

class MemberRepository(private val memberDao: MemberDao) {

    fun observeAll(): Flow<List<Member>> = memberDao.observeAll()
    fun observeCount(): Flow<Int> = memberDao.observeCount()
    fun observeById(id: Long): Flow<Member?> = memberDao.observeById(id)
    suspend fun getById(id: Long): Member? = memberDao.getById(id)

    /** Spend points balance on a catalog reward (FR-06). */
    suspend fun redeemReward(memberId: Long, reward: Reward): Result<Unit> {
        val member = memberDao.getById(memberId)
            ?: return Result.failure(IllegalStateException("Member not found."))
        if (member.pointsBalance < reward.cost) {
            return Result.failure(IllegalStateException("Not enough points to redeem ${reward.displayName}."))
        }
        memberDao.update(member.copy(pointsBalance = member.pointsBalance - reward.cost))
        return Result.success(Unit)
    }

    /** Use one free-drink voucher earned from lifetime points. */
    suspend fun useVoucher(memberId: Long): Result<Unit> {
        val member = memberDao.getById(memberId)
            ?: return Result.failure(IllegalStateException("Member not found."))
        if (member.vouchersAvailable <= 0) {
            return Result.failure(IllegalStateException("No free-drink vouchers available."))
        }
        memberDao.update(member.copy(usedVouchers = member.usedVouchers + 1))
        return Result.success(Unit)
    }
}
