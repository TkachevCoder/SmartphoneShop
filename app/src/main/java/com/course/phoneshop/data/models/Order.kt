package com.course.phoneshop.data.models

import java.util.Date

data class Order(
    val id: Int = 0,
    val orderNumber: String = "",
    val date: Date = Date(),
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String,
    val deliveryAddress: String? = null,
    val items: List<CartItem>,
    val totalPrice: Double,
    val status: OrderStatus = OrderStatus.PENDING,
    val notes: String? = null
) {
    fun getFormattedDate(): String {
        return android.text.format.DateFormat.format("dd.MM.yyyy HH:mm", date).toString()
    }
}

enum class OrderStatus {
    PENDING,    // Ожидает обработки
    PROCESSING, // В обработке
    COMPLETED,  // Выполнен
    CANCELLED   // Отменен
}