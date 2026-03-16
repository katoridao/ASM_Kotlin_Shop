
package org.katoridao.asm_kot1041_ph64276.services

import org.katoridao.asm_kot1041_ph64276.model.CartItem
import org.katoridao.asm_kot1041_ph64276.model.Order
import org.katoridao.asm_kot1041_ph64276.model.Product
import org.katoridao.asm_kot1041_ph64276.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("users")
    suspend fun getUsers(): List<User>

    @POST("users")
    suspend fun registerUser(@Body user: User): Response<User>

    @PUT("users/{userId}")
    suspend fun updateUser(@Path("userId") userId: String, @Body user: User): Response<User>

    @GET("products")
    suspend fun getProducts(): List<Product>

    @GET("products/{productId}")
    suspend fun getProductById(@Path("productId") productId: String): Product

    @POST("products")
    suspend fun addProduct(@Body product: Product): Response<Product>

    @PUT("products/{productId}")
    suspend fun updateProduct(@Path("productId") productId: String, @Body product: Product): Response<Product>

    @DELETE("products/{productId}")
    suspend fun deleteProduct(@Path("productId") productId: String): Response<Unit>
    
    @POST("cart")
    suspend fun addToCart(@Body cartItem: CartItem): Response<CartItem>

    @GET("cart")
    suspend fun getCartItems(@Query("userId") userId: String): Response<List<CartItem>>

    @PUT("cart/{cartItemId}")
    suspend fun updateCartItem(
        @Path("cartItemId") cartItemId: String,
        @Body cartItem: CartItem
    ): Response<CartItem>

    @DELETE("cart/{cartItemId}")
    suspend fun deleteCartItem(@Path("cartItemId") cartItemId: String): Response<Unit>

    @GET("orders")
    suspend fun getOrders(): List<Order>

    @POST("orders")
    suspend fun addOrder(@Body order: Order): Response<Order>

    @PUT("orders/{orderId}")
    suspend fun updateOrder(
        @Path("orderId") orderId: String, 
        @Body order: Order
    ): Response<Order>
}
