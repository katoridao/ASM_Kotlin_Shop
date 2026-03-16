package org.katoridao.asm_kot1041_ph64276.services

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import org.katoridao.asm_kot1041_ph64276.model.CartItem
import org.katoridao.asm_kot1041_ph64276.model.CartItemWithProduct
import org.katoridao.asm_kot1041_ph64276.model.Order
import org.katoridao.asm_kot1041_ph64276.model.OrderItem
import org.katoridao.asm_kot1041_ph64276.model.OrderItemWithProduct
import org.katoridao.asm_kot1041_ph64276.model.OrderWithDetails
import org.katoridao.asm_kot1041_ph64276.model.Product
import org.katoridao.asm_kot1041_ph64276.model.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ViewModelApp: ViewModel() {
    private val _listProduct = mutableStateOf<List<Product>?>(null)
    val listProduct: State<List<Product>?> = _listProduct

    private val _selectedProduct = mutableStateOf<Product?>(null)
    val selectedProduct: State<Product?> = _selectedProduct

    private val _currentUser = mutableStateOf<User?>(null)
    val currentUser: State<User?> = _currentUser
    
    private val _cartItems = mutableStateOf<List<CartItemWithProduct>>(emptyList())
    val cartItems: State<List<CartItemWithProduct>> = _cartItems

    private val _totalPrice = mutableDoubleStateOf(0.0)
    val totalPrice: State<Double> = _totalPrice

    private val _orders = mutableStateOf<List<OrderWithDetails>>(emptyList())
    val orders: State<List<OrderWithDetails>> = _orders

    private val _scrollToTop = MutableSharedFlow<Unit>()
    val scrollToTop = _scrollToTop.asSharedFlow()

    fun onHomeReselected() {
        viewModelScope.launch {
            _scrollToTop.emit(Unit)
        }
    }

    fun getListProduct(){
        viewModelScope.launch {
            try {
                _listProduct.value = RetrofitClient.instance.getProducts()
            }catch (e: Exception){
                Log.d("Error", e.message.toString())
            }
        }
    }

    fun getProductById(productId: String) {
        viewModelScope.launch {
            try {
                _selectedProduct.value = RetrofitClient.instance.getProductById(productId)
            } catch (e: Exception) {
                Log.d("Error", e.message.toString())
            }
        }
    }

    fun addProduct(product: Product) {
        val currentList = _listProduct.value ?: emptyList()
        _listProduct.value = currentList + product

        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.addProduct(product)
                if (!response.isSuccessful) {
                    _listProduct.value = _listProduct.value?.filter { it.id != product.id }
                }
            } catch (e: Exception) {
                _listProduct.value = _listProduct.value?.filter { it.id != product.id }
                Log.d("Error", e.message.toString())
            }
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.updateProduct(product.id, product)
                if (response.isSuccessful) {
                    getListProduct()
                }
            } catch (e: Exception) {
                Log.d("Error", e.message.toString())
            }
        }
    }

    fun deleteProduct(productId: String) {
        val originalList = _listProduct.value
        _listProduct.value = originalList?.filter { it.id != productId }

        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.deleteProduct(productId)
                if (!response.isSuccessful) {
                    _listProduct.value = originalList
                }
            } catch (e: Exception) {
                _listProduct.value = originalList
                Log.d("Error", e.message.toString())
            }
        }
    }

    fun clearSelectedProduct() {
        _selectedProduct.value = null
    }

    fun loginUser(user: User) {
        _currentUser.value = user
        getCartItems()
    }

    fun logout() {
        _currentUser.value = null
        _cartItems.value = emptyList()
        _totalPrice.doubleValue = 0.0
    }

    fun updateUser(user: User) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.updateUser(user.id, user)
                if (response.isSuccessful) {
                    _currentUser.value = response.body()
                }
            } catch (e: Exception) {
                Log.d("Error", e.message.toString())
            }
        }
    }
    
    fun addToCart(productId: String, quantity: Int) {
        viewModelScope.launch {
            try {
                val userId = _currentUser.value?.id
                if (userId != null) {
                    val cartItem = CartItem(userId = userId, productId = productId, quantity = quantity)
                    val response = RetrofitClient.instance.addToCart(cartItem)
                    if(response.isSuccessful){
                        getCartItems()
                    }
                }
            } catch (e: Exception) {
                Log.d("Error", e.message.toString())
            }
        }
    }

    fun getCartItems() {
        viewModelScope.launch {
            try {
                val userId = _currentUser.value?.id
                if (userId != null) {
                    val cartResponse = RetrofitClient.instance.getCartItems(userId)
                    if (cartResponse.isSuccessful) {
                        val cartItems = cartResponse.body() ?: emptyList()
                        val productDetails = cartItems.map { cartItem ->
                            val product = RetrofitClient.instance.getProductById(cartItem.productId)
                            CartItemWithProduct(
                                id = cartItem.id ?: "",
                                userId = cartItem.userId,
                                productId = cartItem.productId,
                                quantity = cartItem.quantity,
                                product = product
                            )
                        }
                        _cartItems.value = productDetails
                        _totalPrice.doubleValue = productDetails.sumOf { it.product.price.toDouble() * it.quantity }
                    }
                }
            } catch (e: Exception) {
                Log.d("Error", e.message.toString())
            }
        }
    }
    
    fun updateCartItem(cartItem: CartItemWithProduct, quantity: Int) {
        viewModelScope.launch {
            try {
                val updatedItem = CartItem(id = cartItem.id, userId = cartItem.userId, productId = cartItem.productId, quantity = quantity)
                val response = RetrofitClient.instance.updateCartItem(cartItem.id, updatedItem)
                if (response.isSuccessful) {
                    getCartItems()
                }
            } catch (e: Exception) {
                Log.d("Error", e.message.toString())
            }
        }
    }

    fun deleteCartItem(cartItemId: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.deleteCartItem(cartItemId)
                if (response.isSuccessful) {
                    getCartItems()
                }
            } catch (e: Exception) {
                Log.d("Error", e.message.toString())
            }
        }
    }

    fun getOrders() {
        viewModelScope.launch {
            try {
                val orders = RetrofitClient.instance.getOrders()
                val ordersWithDetails = orders.map { order ->
                    val itemsWithProducts = order.items.map { orderItem ->
                        val product = RetrofitClient.instance.getProductById(orderItem.productId)
                        OrderItemWithProduct(
                            productName = product.name,
                            productImage = product.image,
                            quantity = orderItem.quantity,
                            price = orderItem.price
                        )
                    }
                    OrderWithDetails(order, itemsWithProducts)
                }
                _orders.value = ordersWithDetails.sortedByDescending { it.order.date }
            } catch (e: Exception) {
                Log.d("ViewModelApp", "Error fetching orders: ${e.message}")
            }
        }
    }

    fun updateOrderStatus(order: Order, newStatus: String) {
        viewModelScope.launch {
            try {
                val updatedOrder = order.copy(status = newStatus)
                val response = RetrofitClient.instance.updateOrder(order.id, updatedOrder)
                if (response.isSuccessful) {
                    getOrders() 
                }
            } catch (e: Exception) {
                Log.d("ViewModelApp", "Error updating order status: ${e.message}")
            }
        }
    }

    fun createOrder() {
        viewModelScope.launch {
            val user = _currentUser.value
            if (user != null) {
                val orderItems = cartItems.value.map { cartItem ->
                    OrderItem(
                        productId = cartItem.productId,
                        quantity = cartItem.quantity,
                        price = cartItem.product.price.toDouble()
                    )
                }

                val newOrder = Order(
                    id = generateAlphanumericId(14),
                    userId = user.id,
                    customerName = user.name,
                    customerEmail = user.email,
                    customerPhone = user.phone,
                    items = orderItems,
                    totalPrice = totalPrice.value,
                    status = "đang xử lý",
                    date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                )

                try {
                    val response = RetrofitClient.instance.addOrder(newOrder)
                    if (response.isSuccessful) {
                        // Clear cart after successful order
                        cartItems.value.forEach { 
                            deleteCartItem(it.id)
                        }
                    }
                } catch (e: Exception) {
                    Log.d("ViewModelApp", "Error creating order: ${e.message}")
                }
            }
        }
    }
    
    private fun generateAlphanumericId(length: Int): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..length)
            .map { chars.random() }
            .joinToString("")
    }
}
