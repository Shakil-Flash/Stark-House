package com.flash.starkhouse.presentation.screen.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flash.starkhouse.data.repository.OrderRepository
import com.flash.starkhouse.domain.model.Order
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OrderListUiState(
    val orders: List<Order> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val hasMore: Boolean = false
)

@HiltViewModel
class OrderListViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderListUiState())
    val uiState: StateFlow<OrderListUiState> = _uiState.asStateFlow()

    init {
        loadOrders()
    }

    fun loadOrders(refresh: Boolean = false) {
        viewModelScope.launch {
            if (refresh) {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            } else {
                _uiState.value = _uiState.value.copy(isLoading = _uiState.value.orders.isEmpty(), error = null)
            }
            val result = orderRepository.getOrders(page = 1)
            result.fold(
                onSuccess = { ordersResult ->
                    _uiState.value = _uiState.value.copy(
                        orders = ordersResult.orders,
                        isLoading = false,
                        currentPage = 1,
                        totalPages = ordersResult.totalPages,
                        hasMore = ordersResult.currentPage < ordersResult.totalPages
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = error.message)
                }
            )
        }
    }

    fun loadMoreOrders() {
        if (_uiState.value.isLoadingMore || !_uiState.value.hasMore) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingMore = true)
            val result = orderRepository.getOrders(page = _uiState.value.currentPage + 1)
            result.fold(
                onSuccess = { ordersResult ->
                    _uiState.value = _uiState.value.copy(
                        orders = _uiState.value.orders + ordersResult.orders,
                        isLoadingMore = false,
                        currentPage = ordersResult.currentPage,
                        hasMore = ordersResult.currentPage < ordersResult.totalPages
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isLoadingMore = false)
                }
            )
        }
    }
}