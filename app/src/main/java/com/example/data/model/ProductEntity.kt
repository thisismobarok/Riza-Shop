package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// ==========================================
// 1. Room DB Entities
// ==========================================

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val description: String,
    val shortDescription: String,
    val permalink: String,
    val price: Double,
    val regularPrice: Double,
    val salePrice: Double,
    val currencySymbol: String,
    val imageUrl: String,
    val primaryCategory: String,
    val galleryImagesCsv: String = ""
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Int,
    val name: String,
    val price: Double,
    val currencySymbol: String,
    val imageUrl: String,
    val quantity: Int
)

// ==========================================
// 2. Woocommerce REST API response models (Moshi)
// ==========================================

@JsonClass(generateAdapter = true)
data class ApiProduct(
    val id: Int,
    val name: String,
    val slug: String,
    val permalink: String,
    val description: String,
    @Json(name = "short_description") val shortDescription: String = "",
    val prices: ApiPrices,
    val images: List<ApiImage> = emptyList(),
    val categories: List<ApiCategory> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ApiPrices(
    val price: String = "0",
    @Json(name = "regular_price") val regularPrice: String = "0",
    @Json(name = "sale_price") val salePrice: String = "0",
    @Json(name = "currency_code") val currencyCode: String = "BDT",
    @Json(name = "currency_symbol") val currencySymbol: String = "৳",
    @Json(name = "currency_minor_unit") val currencyMinorUnit: Int = 2
) {
    // Helper to calculate actual price accounting for WooCommerce minor units
    fun getActualPrice(): Double {
        val rawPrice = price.toDoubleOrNull() ?: 0.0
        return if (currencyMinorUnit > 0) {
            rawPrice / Math.pow(10.0, currencyMinorUnit.toDouble())
        } else {
            rawPrice
        }
    }

    fun getActualRegularPrice(): Double {
        val rawRegular = regularPrice.toDoubleOrNull() ?: 0.0
        return if (currencyMinorUnit > 0) {
            rawRegular / Math.pow(10.0, currencyMinorUnit.toDouble())
        } else {
            rawRegular
        }
    }

    fun getActualSalePrice(): Double {
        val rawSale = salePrice.toDoubleOrNull() ?: 0.0
        return if (currencyMinorUnit > 0) {
            rawSale / Math.pow(10.0, currencyMinorUnit.toDouble())
        } else {
            rawSale
        }
    }
}

@JsonClass(generateAdapter = true)
data class ApiImage(
    val id: Int,
    val src: String,
    val name: String = "",
    val alt: String = ""
)

@JsonClass(generateAdapter = true)
data class ApiCategory(
    val id: Int,
    val name: String,
    val slug: String
)
