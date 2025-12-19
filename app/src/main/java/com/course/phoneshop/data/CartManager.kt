package com.course.phoneshop.data

import android.content.Context
import android.content.SharedPreferences
import com.course.phoneshop.data.models.CartItem
import com.course.phoneshop.data.models.ItemType
import com.course.phoneshop.data.models.Product
import com.course.phoneshop.data.models.Service
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class CartManager(private val context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("cart_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // Сохраняем корзины по userId
    private fun getCartKey(userId: Int): String {
        return "cart_user_$userId"
    }

    // Текущий пользователь
    private var currentUserId: Int = 0 // По умолчанию гость

    fun setCurrentUser(userId: Int?) {
        currentUserId = userId ?: 0
        println("DEBUG: CartManager установлен пользователь: $currentUserId")
    }

    fun addProductToCart(product: Product, quantity: Int = 1) {
        val cartKey = getCartKey(currentUserId)
        val cartItems = getCartItemsInternal(cartKey).toMutableList()

        // Проверяем, есть ли уже такой товар в корзине
        val existingItem = cartItems.find {
            it.type == ItemType.PRODUCT && it.itemId == product.id
        }

        if (existingItem != null) {
            // Увеличиваем количество
            cartItems.remove(existingItem)
            cartItems.add(
                existingItem.copy(
                    quantity = existingItem.quantity + quantity
                )
            )
        } else {
            // Добавляем новый товар
            val newItem = CartItem(
                id = System.currentTimeMillis().toInt(),
                itemId = product.id,
                name = product.name,
                price = product.price,
                quantity = quantity,
                imageResId = product.imageResId,
                type = ItemType.PRODUCT
            )
            cartItems.add(newItem)
        }

        saveCartItems(cartKey, cartItems)
        println("DEBUG: Товар '${product.name}' добавлен в корзину пользователя $currentUserId")
    }

    fun addServiceToCart(service: Service, quantity: Int = 1) {
        val cartKey = getCartKey(currentUserId)
        val cartItems = getCartItemsInternal(cartKey).toMutableList()

        // Проверяем, есть ли уже такая услуга в корзине
        val existingItem = cartItems.find {
            it.type == ItemType.SERVICE && it.itemId == service.id
        }

        if (existingItem != null) {
            // Увеличиваем количество
            cartItems.remove(existingItem)
            cartItems.add(
                existingItem.copy(
                    quantity = existingItem.quantity + quantity
                )
            )
        } else {
            // Добавляем новую услугу
            val newItem = CartItem(
                id = System.currentTimeMillis().toInt(),
                itemId = service.id,
                name = service.name,
                price = service.price,
                quantity = quantity,
                imageResId = android.R.drawable.ic_menu_manage,
                type = ItemType.SERVICE
            )
            cartItems.add(newItem)
        }

        saveCartItems(cartKey, cartItems)
        println("DEBUG: Услуга '${service.name}' добавлена в корзину пользователя $currentUserId")
    }

    fun removeFromCart(cartItemId: Int) {
        val cartKey = getCartKey(currentUserId)
        val cartItems = getCartItemsInternal(cartKey).toMutableList()
        cartItems.removeAll { it.id == cartItemId }
        saveCartItems(cartKey, cartItems)
    }

    fun updateQuantity(cartItemId: Int, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeFromCart(cartItemId)
            return
        }

        val cartKey = getCartKey(currentUserId)
        val cartItems = getCartItemsInternal(cartKey).toMutableList()
        val itemIndex = cartItems.indexOfFirst { it.id == cartItemId }

        if (itemIndex != -1) {
            val item = cartItems[itemIndex]
            cartItems[itemIndex] = item.copy(quantity = newQuantity)
            saveCartItems(cartKey, cartItems)
        }
    }

    fun getCartItems(): List<CartItem> {
        val cartKey = getCartKey(currentUserId)
        return getCartItemsInternal(cartKey)
    }

    private fun getCartItemsInternal(cartKey: String): List<CartItem> {
        val json = sharedPreferences.getString(cartKey, null)
        return if (json != null) {
            try {
                val type = object : TypeToken<List<CartItem>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } catch (e: Exception) {
                println("DEBUG: Ошибка при чтении корзины: ${e.message}")
                emptyList()
            }
        } else {
            emptyList()
        }
    }

    fun getTotalPrice(): Double {
        return getCartItems().sumOf { it.totalPrice }
    }

    fun getTotalItems(): Int {
        return getCartItems().sumOf { it.quantity }
    }

    fun clearCart() {
        val cartKey = getCartKey(currentUserId)
        sharedPreferences.edit().remove(cartKey).apply()
        println("DEBUG: Корзина пользователя $currentUserId очищена")
    }

    // Перенос корзины гостя в корзину пользователя (при авторизации)
    fun mergeGuestCart(userId: Int): Boolean {
        val guestCartKey = getCartKey(0) // корзина гостя
        val userCartKey = getCartKey(userId) // корзина пользователя

        val guestCartJson = sharedPreferences.getString(guestCartKey, null)
        if (guestCartJson == null) {
            return false // корзина гостя пуста
        }

        // Получаем корзину гостя
        val guestCart = try {
            val type = object : TypeToken<List<CartItem>>() {}.type
            gson.fromJson<List<CartItem>>(guestCartJson, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        if (guestCart.isEmpty()) {
            return false
        }

        // Получаем корзину пользователя
        val userCartJson = sharedPreferences.getString(userCartKey, null)
        val userCart = if (userCartJson != null) {
            try {
                val type = object : TypeToken<List<CartItem>>() {}.type
                gson.fromJson<List<CartItem>>(userCartJson, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }

        // Объединяем корзины
        val mergedCart = mergeCarts(userCart, guestCart)

        // Сохраняем объединенную корзину
        saveCartItems(userCartKey, mergedCart)

        // Очищаем корзину гостя
        sharedPreferences.edit().remove(guestCartKey).apply()

        println("DEBUG: Корзина гостя перенесена в корзину пользователя $userId")
        return true
    }

    private fun mergeCarts(userCart: List<CartItem>, guestCart: List<CartItem>): List<CartItem> {
        val result = userCart.toMutableList()

        for (guestItem in guestCart) {
            val existingItem = result.find {
                it.type == guestItem.type && it.itemId == guestItem.itemId
            }

            if (existingItem != null) {
                // Объединяем количество
                result.remove(existingItem)
                result.add(
                    existingItem.copy(
                        quantity = existingItem.quantity + guestItem.quantity,
                        id = existingItem.id
                    )
                )
            } else {
                // Добавляем новый элемент
                result.add(guestItem.copy(id = System.currentTimeMillis().toInt()))
            }
        }

        return result
    }

    private fun saveCartItems(cartKey: String, cartItems: List<CartItem>) {
        val json = gson.toJson(cartItems)
        sharedPreferences.edit().putString(cartKey, json).apply()
    }
}