package com.example.data.api

import com.example.data.model.ApiProduct
import retrofit2.http.GET
import retrofit2.http.Query

interface RizaShopApi {
    @GET("wp-json/wc/store/v1/products")
    suspend fun getProducts(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 100
    ): List<ApiProduct>
}
