package com.example.coffeebliss.ui.member

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.coffeebliss.data.AppContainer
import com.example.coffeebliss.data.local.entity.CafeOrder
import com.example.coffeebliss.data.local.entity.MemberTransaction
import com.example.coffeebliss.data.model.Reward
import com.example.coffeebliss.data.repository.MemberRepository
import com.example.coffeebliss.data.repository.OrderRepository
import com.example.coffeebliss.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Drives the member-facing screens (card, history, rewards) for one member. */
class MemberViewModel(
    private val memberRepository: MemberRepository,
    private val transactionRepository: TransactionRepository,
    private val orderRepository: OrderRepository,
    private val memberId: Long
) : ViewModel() {

    val member = memberRepository.observeById(memberId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val transactions = transactionRepository.observeForMember(memberId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<MemberTransaction>())

    val pendingOrders = orderRepository.observePendingForMember(memberId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<CafeOrder>())

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    fun redeem(reward: Reward) {
        viewModelScope.launch {
            val result = memberRepository.redeemReward(memberId, reward)
            _message.value = result.fold(
                onSuccess = { "Redeemed ${reward.displayName}. Enjoy!" },
                onFailure = { it.message }
            )
        }
    }

    fun useVoucher() {
        viewModelScope.launch {
            val result = memberRepository.useVoucher(memberId)
            _message.value = result.fold(
                onSuccess = { "Free item unlocked. Show this to the cashier!" },
                onFailure = { it.message }
            )
        }
    }

    fun consumeMessage() { _message.value = null }

    companion object {
        fun factory(container: AppContainer, memberId: Long): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                    MemberViewModel(
                        container.memberRepository,
                        container.transactionRepository,
                        container.orderRepository,
                        memberId
                    ) as T
            }
    }
}
