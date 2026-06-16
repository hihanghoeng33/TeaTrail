package com.example.coffeebliss.ui.member

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.coffeebliss.data.AppContainer
import com.example.coffeebliss.data.model.MenuCatalog
import com.example.coffeebliss.data.model.MenuItem
import com.example.coffeebliss.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Holds the in-app menu + cart, and places orders for the cashier to ring up. */
class OrderViewModel(
    private val orderRepository: OrderRepository,
    private val memberId: Long
) : ViewModel() {

    val menu = MenuCatalog.items

    // itemId -> quantity
    private val _cart = MutableStateFlow<Map<String, Int>>(emptyMap())
    val cart = _cart.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    val subtotal: Double
        get() = _cart.value.entries.sumOf { (id, qty) -> (MenuCatalog.byId(id)?.price ?: 0.0) * qty }

    fun add(item: MenuItem) {
        _cart.value = _cart.value.toMutableMap().apply { this[item.id] = (this[item.id] ?: 0) + 1 }
    }

    fun remove(item: MenuItem) {
        _cart.value = _cart.value.toMutableMap().apply {
            val current = (this[item.id] ?: 0) - 1
            if (current <= 0) remove(item.id) else this[item.id] = current
        }
    }

    fun quantityOf(item: MenuItem): Int = _cart.value[item.id] ?: 0

    fun placeOrder() {
        val cartItems = _cart.value.entries
            .mapNotNull { (id, qty) -> MenuCatalog.byId(id)?.let { it to qty } }
            .toMap()
        viewModelScope.launch {
            val result = orderRepository.placeOrder(memberId, cartItems)
            result.fold(
                onSuccess = {
                    _cart.value = emptyMap()
                    _message.value = "Order placed. Show your QR at the counter to pay."
                },
                onFailure = { _message.value = it.message }
            )
        }
    }

    fun consumeMessage() { _message.value = null }

    companion object {
        fun factory(container: AppContainer, memberId: Long): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                    OrderViewModel(container.orderRepository, memberId) as T
            }
    }
}
