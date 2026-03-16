package org.katoridao.asm_kot1041_ph64276.model

data class CartItemWithProduct(
    val id: String,
    val userId: String,
    val productId: String,
    val quantity: Int,
    val product: Product
)
