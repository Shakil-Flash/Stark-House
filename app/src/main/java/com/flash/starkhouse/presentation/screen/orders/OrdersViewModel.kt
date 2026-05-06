package com.flash.starkhouse.presentation.screen.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flash.starkhouse.data.local.datastore.OrderManager
import com.flash.starkhouse.domain.model.Order
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class OrdersState(
    val orders: List<Order> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val orderManager: OrderManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdersState())
    val uiState: StateFlow<OrdersState> = _uiState.asStateFlow()

    init {
        loadOrders()
    }

    private fun loadOrders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            orderManager.getOrders().collect { orders ->
                _uiState.value = _uiState.value.copy(orders = orders, isLoading = false)
            }
        }
    }

    fun formatDate(timestamp: String): String {
        return try {
            val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            sdf.format(Date(timestamp.toLong()))
        } catch (e: Exception) {
            timestamp
        }
    }
}