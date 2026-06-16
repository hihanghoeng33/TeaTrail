package com.example.coffeebliss.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.coffeebliss.data.AppContainer
import com.example.coffeebliss.data.local.entity.Member
import com.example.coffeebliss.data.repository.AuthRepository
import com.example.coffeebliss.data.repository.MemberRepository
import com.example.coffeebliss.data.repository.OrderRepository
import com.example.coffeebliss.data.repository.PurchaseResult
import com.example.coffeebliss.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val authRepository: AuthRepository,
    private val memberRepository: MemberRepository,
    private val transactionRepository: TransactionRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    val members = memberRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<Member>())

    val memberCount = memberRepository.observeCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    private val _operationDone = MutableStateFlow(false)
    val operationDone = _operationDone.asStateFlow()

    private val _lastPurchase = MutableStateFlow<PurchaseResult?>(null)
    val lastPurchase = _lastPurchase.asStateFlow()

    fun observeMember(id: Long) = memberRepository.observeById(id)
    fun observePendingOrders(id: Long) = orderRepository.observePendingForMember(id)

    fun addMember(name: String, email: String, phone: String, password: String) {
        when {
            name.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank() ->
                { _message.value = "All fields are required."; return }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                { _message.value = "Please enter a valid email."; return }
            password.length < 6 ->
                { _message.value = "Password must be at least 6 characters."; return }
        }
        viewModelScope.launch {
            authRepository.registerMember(name, email, phone, password).fold(
                onSuccess = { _message.value = "Member added."; _operationDone.value = true },
                onFailure = { _message.value = it.message ?: "Could not add member." }
            )
        }
    }

    fun recordPurchase(memberId: Long, amount: Double, note: String = "Walk-in") {
        viewModelScope.launch {
            transactionRepository.recordPurchase(memberId, amount, note).fold(
                onSuccess = { _lastPurchase.value = it },
                onFailure = { _message.value = it.message ?: "Could not record purchase." }
            )
        }
    }

    fun ringUpOrder(orderId: Long) {
        viewModelScope.launch {
            transactionRepository.fulfillOrder(orderId).fold(
                onSuccess = { _lastPurchase.value = it },
                onFailure = { _message.value = it.message ?: "Could not ring up order." }
            )
        }
    }

    fun consumeMessage() { _message.value = null }
    fun consumeOperationDone() { _operationDone.value = false }
    fun consumePurchase() { _lastPurchase.value = null }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                    AdminViewModel(
                        container.authRepository,
                        container.memberRepository,
                        container.transactionRepository,
                        container.orderRepository
                    ) as T
            }
    }
}
