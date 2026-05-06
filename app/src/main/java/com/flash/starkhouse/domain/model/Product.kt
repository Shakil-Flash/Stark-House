package com.flash.starkhouse.domain.model

data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val image: String,
    val images: List<String> = emptyList(),
    val category: String,
    val categoryId: Int,
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val inStock: Boolean = true,
    val stockQuantity: Int = 0
)

data class Category(
    val id: Int,
    val name: String,
    val image: String = "",
    val productCount: Int = 0
)

data class ProductFilter(
    val categoryId: Int? = null,
    val minPrice: Double? = null,
    val maxPrice: Double? = null,
    val searchQuery: String = "",
    val sortBy: SortOption = SortOption.NEWEST
)

enum class SortOption {
    NEWEST, PRICE_LOW_HIGH, PRICE_HIGH_LOW, POPULAR
}