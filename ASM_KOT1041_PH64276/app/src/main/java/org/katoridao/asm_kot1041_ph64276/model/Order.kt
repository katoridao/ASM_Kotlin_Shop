package org.katoridao.asm_kot1041_ph64276.model

data class Order(
    val id: String,
    val userId: String,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String,
    val items: List<OrderItem>,
    val totalPrice: Double,
    var status: String,
    val date: String
)

data class OrderItem(
    val productId: String,
    val quantity: Int,
    val price: Double
)

data class OrderItemWithProduct(
    val productName: String,
    val productImage: String,
    val quantity: Int,
    val price: Double
)

data class OrderWithDetails(
    val order: Order,
    val itemsWithProducts: List<OrderItemWithProduct>
)
