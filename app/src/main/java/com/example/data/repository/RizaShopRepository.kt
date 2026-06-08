package com.example.data.repository

import android.util.Log
import com.example.data.api.RizaShopApi
import com.example.data.local.CartDao
import com.example.data.local.ProductDao
import com.example.data.model.CartItemEntity
import com.example.data.model.ProductEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class RizaShopRepository(
    private val productDao: ProductDao,
    private val cartDao: CartDao,
    private val api: RizaShopApi
) {
    // Flows exposed to ViewModel
    val allProducts: Flow<List<ProductEntity>> = productDao.getAllProducts()
    val allCategories: Flow<List<String>> = productDao.getAllCategories()
    val cartItems: Flow<List<CartItemEntity>> = cartDao.getCartItems()

    fun getProductsByCategory(category: String): Flow<List<ProductEntity>> {
        return productDao.getProductsByCategory(category)
    }

    fun searchProducts(query: String): Flow<List<ProductEntity>> {
        return productDao.searchProducts(query)
    }

    /**
     * Syncs remote products on rizashop.com into the local database.
     * Overwrites state when successful to match the website dynamically.
     */
    suspend fun syncProducts(): Result<Unit> {
        return try {
            Log.d("RizaShopRepo", "Starting sync from rizashop.com")
            // Fetch up to 100 products initially to get a comprehensive catalogue
            val apiProducts = api.getProducts(page = 1, perPage = 100)
            
            if (apiProducts.isNotEmpty()) {
                val mappedEntities = apiProducts.map { apiProduct ->
                    ProductEntity(
                        id = apiProduct.id,
                        name = apiProduct.name,
                        description = apiProduct.description,
                        shortDescription = apiProduct.shortDescription,
                        permalink = apiProduct.permalink,
                        price = apiProduct.prices.getActualPrice(),
                        regularPrice = apiProduct.prices.getActualRegularPrice(),
                        salePrice = apiProduct.prices.getActualSalePrice(),
                        currencySymbol = apiProduct.prices.currencySymbol,
                        imageUrl = apiProduct.images.firstOrNull()?.src ?: "",
                        primaryCategory = apiProduct.categories.firstOrNull()?.name ?: "Uncategorized",
                        galleryImagesCsv = apiProduct.images.map { it.src }.joinToString(",")
                    )
                }
                
                // Full reload of product db to prune deleted categories or items
                productDao.clearAllProducts()
                productDao.insertProducts(mappedEntities)
                Log.d("RizaShopRepo", "Successfully synced ${mappedEntities.size} products")
                Result.success(Unit)
            } else {
                Log.w("RizaShopRepo", "Fetched empty product list from API")
                Result.failure(Exception("No products returned from rizashop.com"))
            }
        } catch (e: Exception) {
            Log.e("RizaShopRepo", "Error syncing products from rizashop.com", e)
            Result.failure(e)
        }
    }

    // ==========================================
    // Cart Actions
    // ==========================================

    suspend fun addToCart(product: ProductEntity) {
        val existingItems = cartItems.firstOrNull() ?: emptyList()
        val match = existingItems.find { it.productId == product.id }
        
        if (match != null) {
            cartDao.insertCartItem(match.copy(quantity = match.quantity + 1))
        } else {
            cartDao.insertCartItem(
                CartItemEntity(
                    productId = product.id,
                    name = product.name,
                    price = product.price,
                    currencySymbol = product.currencySymbol,
                    imageUrl = product.imageUrl,
                    quantity = 1
                )
            )
        }
    }

    suspend fun updateCartQuantity(productId: Int, quantity: Int) {
        if (quantity <= 0) {
            cartDao.deleteCartItem(productId)
        } else {
            val existingItems = cartItems.firstOrNull() ?: emptyList()
            val match = existingItems.find { it.productId == productId }
            if (match != null) {
                cartDao.updateCartItem(match.copy(quantity = quantity))
            }
        }
    }

    suspend fun removeFromCart(productId: Int) {
        cartDao.deleteCartItem(productId)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }
}
