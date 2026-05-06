package com.flash.starkhouse.presentation.screen.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flash.starkhouse.data.local.datastore.FavoritesManager
import com.flash.starkhouse.data.repository.ProductRepository
import com.flash.starkhouse.domain.model.Category
import com.flash.starkhouse.domain.model.Product
import com.flash.starkhouse.domain.model.ProductFilter
import com.flash.starkhouse.domain.model.SortOption
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProductListState(
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val hasMore: Boolean = false,
    val searchQuery: String = "",
    val selectedCategoryId: Int? = null,
    val sortOption: SortOption = SortOption.NEWEST
)

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val favoritesManager: FavoritesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductListState())
    val uiState: StateFlow<ProductListState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadCategories()
        loadFavoriteIds()
        loadProducts()
    }

    private fun loadFavoriteIds() {
        viewModelScope.launch {
            favoritesManager.getFavoriteIds().collect { ids ->
                _uiState.value = _uiState.value.copy(favoriteIds = ids)
            }
        }
    }

    fun toggleFavorite(product: Product) {
        viewModelScope.launch {
            favoritesManager.toggleFavorite(product.id)
        }
    }

    fun loadProducts(refresh: Boolean = false) {
        if (_uiState.value.isLoading) return
        
        viewModelScope.launch {
            if (refresh) {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            } else {
                _uiState.value = _uiState.value.copy(isLoading = _uiState.value.products.isEmpty(), isLoadingMore = false, error = null)
            }

            val filter = ProductFilter(
                categoryId = _uiState.value.selectedCategoryId,
                sortBy = _uiState.value.sortOption,
                searchQuery = _uiState.value.searchQuery
            )
            
            val result = productRepository.getProducts(page = 1, filter = filter)
            result.fold(
                onSuccess = { productsResult ->
                    _uiState.value = _uiState.value.copy(
                        products = productsResult.products,
                        isLoading = false,
                        currentPage = 1,
                        totalPages = productsResult.totalPages,
                        hasMore = productsResult.currentPage < productsResult.totalPages
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message
                    )
                }
            )
        }
    }

    fun loadMoreProducts() {
        if (_uiState.value.isLoadingMore || !_uiState.value.hasMore) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingMore = true)
            
            val filter = ProductFilter(
                categoryId = _uiState.value.selectedCategoryId,
                sortBy = _uiState.value.sortOption,
                searchQuery = _uiState.value.searchQuery
            )
            
            val result = productRepository.getProducts(page = _uiState.value.currentPage + 1, filter = filter)
            result.fold(
                onSuccess = { productsResult ->
                    _uiState.value = _uiState.value.copy(
                        products = _uiState.value.products + productsResult.products,
                        isLoadingMore = false,
                        currentPage = productsResult.currentPage,
                        totalPages = productsResult.totalPages,
                        hasMore = productsResult.currentPage < productsResult.totalPages
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isLoadingMore = false)
                }
            )
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            val result = productRepository.getCategories()
            result.fold(
                onSuccess = { categories ->
                    _uiState.value = _uiState.value.copy(categories = categories)
                },
                onFailure = { }
            )
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(500) // Debounce
            loadProducts(refresh = true)
        }
    }

    fun onCategorySelected(categoryId: Int?) {
        _uiState.value = _uiState.value.copy(selectedCategoryId = categoryId)
        loadProducts(refresh = true)
    }

    fun onSortOptionSelected(sortOption: SortOption) {
        _uiState.value = _uiState.value.copy(sortOption = sortOption)
        loadProducts(refresh = true)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}