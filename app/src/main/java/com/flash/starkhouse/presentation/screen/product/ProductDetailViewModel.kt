package com.flash.starkhouse.presentation.screen.product

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flash.starkhouse.data.repository.CartRepository
import com.flash.starkhouse.data.repository.ProductRepository
import com.flash.starkhouse.domain.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProductDetailState(
    val product: Product? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val quantity: Int = 1,
    val addedToCart: Boolean = false
)

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val productId: Int = savedStateHandle.get<Int>("productId") ?: 0

    private val _uiState = MutableStateFlow(ProductDetailState())
    val uiState: StateFlow<ProductDetailState> = _uiState.asStateFlow()

    init {
        loadProductDetail()
    }

    fun loadProductDetail() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = productRepository.getProductDetail(productId)
            result.fold(
                onSuccess = { product ->
                    _uiState.value = _uiState.value.copy(product = product, isLoading = false)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(error = error.message, isLoading = false)
                }
            )
        }
    }

    fun onQuantityChanged(quantity: Int) {
        if (quantity > 0 && quantity <= (_uiState.value.product?.stockQuantity ?: 0)) {
            _uiState.value = _uiState.value.copy(quantity = quantity)
        }
    }

    fun addToCart() {
        val product = _uiState.value.product ?: return
        viewModelScope.launch {
            cartRepository.addToCart(
                productId = product.id,
                name = product.name,
                price = product.price,
                image = product.image,
                quantity = _uiState.value.quantity
            )
            _uiState.value = _uiState.value.copy(addedToCart = true)
        }
    }
}