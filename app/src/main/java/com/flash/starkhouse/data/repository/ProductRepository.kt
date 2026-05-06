package com.flash.starkhouse.data.repository

import com.flash.starkhouse.data.remote.api.ProductApi
import com.flash.starkhouse.data.remote.dto.ProductDto
import com.flash.starkhouse.data.remote.dto.CategoryDto
import com.flash.starkhouse.domain.model.Category
import com.flash.starkhouse.domain.model.Product
import com.flash.starkhouse.domain.model.ProductFilter
import javax.inject.Inject
import javax.inject.Singleton

data class ProductsResult(
    val products: List<Product>,
    val totalPages: Int,
    val currentPage: Int
)

@Singleton
class ProductRepository @Inject constructor(
    private val productApi: ProductApi
) {
    suspend fun getProducts(page: Int = 1, filter: ProductFilter = ProductFilter()): Result<ProductsResult> {
        return try {
            val offset = (page - 1) * 20
            val response = productApi.getProducts(offset = offset, limit = 20)

            if (response.isSuccessful) {
                val apiProducts = response.body() ?: emptyList()
                val products = apiProducts.mapNotNull { dto ->
                    try {
                        val priceValue = when (val p = dto.price) {
                            is Number -> (p as Number).toDouble()
                            is String -> (p as? String)?.toDoubleOrNull() ?: 0.0
                            else -> 0.0
                        }
                        Product(
                            id = dto.id,
                            name = dto.title ?: "",
                            description = dto.description ?: "",
                            price = priceValue,
                            image = dto.images?.firstOrNull() ?: "",
                            images = dto.images ?: emptyList(),
                            category = dto.category?.name ?: "",
                            categoryId = dto.category?.id ?: 0,
                            rating = 4.0f,
                            reviewCount = 0,
                            inStock = true,
                            stockQuantity = 100
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
                Result.success(ProductsResult(
                    products = products,
                    totalPages = (apiProducts.size + 19) / 20,
                    currentPage = page
                ))
            } else {
                Result.failure(Exception("API Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProductDetail(productId: Int): Result<Product> {
        return try {
            val response = productApi.getProductDetail(productId.toString())
            if (response.isSuccessful) {
                val dto = response.body()
                if (dto != null) {
                    val priceValue = when (val p = dto.price) {
                        is Number -> (p as Number).toDouble()
                        is String -> (p as? String)?.toDoubleOrNull() ?: 0.0
                        else -> 0.0
                    }
                    Result.success(Product(
                        id = dto.id,
                        name = dto.title ?: "",
                        description = dto.description ?: "",
                        price = priceValue,
                        image = dto.images?.firstOrNull() ?: "",
                        images = dto.images ?: emptyList(),
                        category = dto.category?.name ?: "",
                        categoryId = dto.category?.id ?: 0,
                        rating = 4.0f,
                        reviewCount = 0,
                        inStock = true,
                        stockQuantity = 100
                    ))
                } else {
                    Result.failure(Exception("Product not found"))
                }
            } else {
                Result.failure(Exception("API Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCategories(): Result<List<Category>> {
        return try {
            val response = productApi.getCategories()
            if (response.isSuccessful) {
                val categories = response.body()?.mapNotNull { dto ->
                    try {
                        Category(
                            id = dto.id,
                            name = dto.name ?: "",
                            image = dto.image ?: "",
                            productCount = 0
                        )
                    } catch (e: Exception) { null }
                }?.filterNotNull() ?: emptyList()
                Result.success(categories)
            } else {
                Result.failure(Exception("API Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}