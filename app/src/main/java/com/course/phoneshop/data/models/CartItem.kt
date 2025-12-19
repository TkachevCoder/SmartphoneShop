package com.course.phoneshop.data.models

data class CartItem(
    val id: Int,
    val itemId: Int, // Может быть productId или serviceId
    val name: String,
    val price: Double,
    val quantity: Int,
    val imageResId: Int,
    val type: ItemType // Добавляем тип для различения
) {
    val totalPrice: Double
        get() = price * quantity
}

