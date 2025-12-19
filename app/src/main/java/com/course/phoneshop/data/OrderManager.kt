package com.course.phoneshop.data

import android.content.Context
import android.content.SharedPreferences
import com.course.phoneshop.data.models.Order
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class OrderManager(private val context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("orders_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // Сохраняем заказы по userId
    private fun getOrdersKey(userId: Int): String {
        return "orders_user_$userId"
    }

    // Текущий пользователь
    private var currentUserId: Int = 0 // По умолчанию гость

    fun setCurrentUser(userId: Int?) {
        currentUserId = userId ?: 0
        println("DEBUG: OrderManager установлен пользователь: $currentUserId")
    }

    fun createOrder(order: Order): Boolean {
        val ordersKey = getOrdersKey(currentUserId)
        val orders = getAllOrdersInternal(ordersKey).toMutableList()

        // Генерируем уникальный номер заказа
        val orderNumber = "ORDER-${System.currentTimeMillis() % 100000}"
        val orderWithNumber = order.copy(
            orderNumber = orderNumber,
            id = if (orders.isEmpty()) 1 else orders.maxOf { it.id } + 1
        )

        orders.add(orderWithNumber)
        saveOrders(ordersKey, orders)

        println("DEBUG: Заказ создан: $orderNumber для пользователя $currentUserId")
        return true
    }

    fun getAllOrders(): List<Order> {
        val ordersKey = getOrdersKey(currentUserId)
        return getAllOrdersInternal(ordersKey)
    }

    private fun getAllOrdersInternal(ordersKey: String): List<Order> {
        val json = sharedPreferences.getString(ordersKey, null)
        return if (json != null) {
            try {
                val type = object : TypeToken<List<Order>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } catch (e: Exception) {
                println("DEBUG: Ошибка при чтении заказов: ${e.message}")
                emptyList()
            }
        } else {
            emptyList()
        }
    }

    fun getOrderById(orderId: Int): Order? {
        return getAllOrders().find { it.id == orderId }
    }

    fun getOrdersCount(): Int {
        return getAllOrders().size
    }

    // Перенос заказов гостя в заказы пользователя (при авторизации)
    fun mergeGuestOrders(userId: Int): Boolean {
        val guestOrdersKey = getOrdersKey(0) // заказы гостя
        val userOrdersKey = getOrdersKey(userId) // заказы пользователя

        val guestOrdersJson = sharedPreferences.getString(guestOrdersKey, null)
        if (guestOrdersJson == null) {
            return false // заказов гостя нет
        }

        // Получаем заказы гостя
        val guestOrders = try {
            val type = object : TypeToken<List<Order>>() {}.type
            gson.fromJson<List<Order>>(guestOrdersJson, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        if (guestOrders.isEmpty()) {
            return false
        }

        // Получаем заказы пользователя
        val userOrdersJson = sharedPreferences.getString(userOrdersKey, null)
        val userOrders = if (userOrdersJson != null) {
            try {
                val type = object : TypeToken<List<Order>>() {}.type
                gson.fromJson<List<Order>>(userOrdersJson, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }

        // Объединяем заказы
        val mergedOrders = (userOrders + guestOrders).distinctBy { it.id }

        // Сохраняем объединенные заказы
        saveOrders(userOrdersKey, mergedOrders)

        // Очищаем заказы гостя
        sharedPreferences.edit().remove(guestOrdersKey).apply()

        println("DEBUG: Заказы гостя перенесены в заказы пользователя $userId")
        return true
    }

    private fun saveOrders(ordersKey: String, orders: List<Order>) {
        val json = gson.toJson(orders)
        sharedPreferences.edit().putString(ordersKey, json).apply()
    }

    fun clearAllOrders() {
        val ordersKey = getOrdersKey(currentUserId)
        sharedPreferences.edit().remove(ordersKey).apply()
    }
}