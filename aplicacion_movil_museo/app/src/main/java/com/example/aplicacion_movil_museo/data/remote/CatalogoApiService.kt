package com.example.aplicacion_movil_museo.data.remote

import com.example.aplicacion_movil_museo.data.models.ProductCourse
import retrofit2.Response
import retrofit2.http.*

interface CatalogoApiService {

    @GET("api/productos")
    suspend fun getProducts(): Response<List<ProductCourse>>

    @POST("api/productos")
    suspend fun createProduct(@Body product: ProductCreateRequestDto): Response<ProductCourse>

    @PUT("api/productos/{id}")
    suspend fun updateProduct(@Path("id") id: String, @Body product: ProductCourse): Response<ProductCourse>

    @DELETE("api/productos/{id}")
    suspend fun deleteProduct(@Path("id") id: String): Response<Void>

    @GET("api/ordenes")
    suspend fun getOrders(): Response<List<OrderResponseDto>>

    @POST("api/ordenes")
    suspend fun createOrder(@Body order: OrderRequestDto): Response<OrderResponseDto>

    @PUT("api/ordenes/{id}/estado")
    suspend fun updateOrderStatus(
        @Path("id") id: String,
        @Query("status") status: String
    ): Response<OrderResponseDto>
}
