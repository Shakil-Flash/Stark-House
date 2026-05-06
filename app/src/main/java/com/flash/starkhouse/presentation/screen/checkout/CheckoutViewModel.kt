package com.flash.starkhouse.presentation.screen.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flash.starkhouse.data.local.database.CartDao
import com.flash.starkhouse.data.local.database.CartItemEntity
import com.flash.starkhouse.data.local.datastore.AddressManager
import com.flash.starkhouse.data.local.datastore.OrderManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CheckoutState(
    val cartItems: List<CartItemEntity> = emptyList(),
    val total: Double = 0.0,
    val selectedAddressId: Int? = null,
    val selectedPaymentMethod: String = "card",
    val isProcessing: Boolean = false,
    val orderPlaced: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val cartDao: CartDao,
    private val addressManager: AddressManager,
    private val orderManager: OrderManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutState())
    val uiState: StateFlow<CheckoutState> = _uiState.asStateFlow()

    init {
        loadCart()
    }

    private fun loadCart() {
        viewModelScope.launch {
            cartDao.getAllCartItems().collect { items ->
                val total = items.sumOf { it.price * it.quantity }
                _uiState.value = _uiState.value.copy(cartItems = items, total = total)
            }
        }
    }

    fun selectAddress(addressId: Int) {
        _uiState.value = _uiState.value.copy(selectedAddressId = addressId)
    }

    fun selectPaymentMethod(method: String) {
        _uiState.value = _uiState.value.copy(selectedPaymentMethod = method)
    }

    fun placeOrder() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true, error = null)
            
            try {
                val addresses = addressManager.getAddresses().first()
                if (addresses.isEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        error = "Please add an address first"
                    )
                    return@launch
                }

                if (_uiState.value.cartItems.isEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        error = "Cart is empty"
                    )
                    return@launch
                }

                orderManager.createOrder(
                    items = _uiState.value.cartItems,
                    total = _uiState.value.total,
                    addressId = _uiState.value.selectedAddressId ?: addresses.first().id,
                    paymentMethod = _uiState.value.selectedPaymentMethod
                )

                cartDao.clearCart()

                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    orderPlaced = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    error = e.message
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}