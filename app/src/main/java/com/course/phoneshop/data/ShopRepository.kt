package com.course.phoneshop.data

import android.content.Context
import com.course.phoneshop.data.models.CartItem
import com.course.phoneshop.data.models.Order
import com.course.phoneshop.data.models.Product
import com.course.phoneshop.data.models.Service
import com.course.phoneshop.data.models.User

class ShopRepository(private val context: Context) {

    private val databaseHelper by lazy { DatabaseHelper(context) }
    private val cartManager by lazy { CartManager(context) }
    private val orderManager by lazy { OrderManager(context) }
    private val userManager by lazy { UserManager(context) }

    init {
        // Создаем тестового пользователя при инициализации
        userManager.createTestUser()
        // Устанавливаем текущего пользователя (если есть) в менеджеры
        setupCurrentUser()
    }

    private fun setupCurrentUser() {
        val currentUser = userManager.getCurrentUser()
        if (currentUser != null) {
            cartManager.setCurrentUser(currentUser.id)
            orderManager.setCurrentUser(currentUser.id)
            println("DEBUG: Установлен пользователь ${currentUser.id} в менеджерах")
        } else {
            // Устанавливаем гостя
            cartManager.setCurrentUser(0)
            orderManager.setCurrentUser(0)
            println("DEBUG: Установлен гость в менеджерах")
        }
    }

    // Аутентификация
    fun login(email: String, password: String): User? {
        val user = userManager.login(email, password)
        if (user != null) {
            // Устанавливаем пользователя для корзины и заказов
            cartManager.setCurrentUser(user.id)
            orderManager.setCurrentUser(user.id)
            println("DEBUG: Пользователь ${user.id} установлен в менеджерах после логина")

            // Объединяем корзину гостя с корзиной пользователя
            cartManager.mergeGuestCart(user.id)
            orderManager.mergeGuestOrders(user.id)
        }
        return user
    }

    fun register(user: User): Boolean {
        val result = userManager.register(user)
        if (result) {
            // После регистрации автоматически логинимся
            val registeredUser = userManager.login(user.email, user.password)
            registeredUser?.let {
                cartManager.setCurrentUser(it.id)
                orderManager.setCurrentUser(it.id)
                println("DEBUG: Пользователь ${it.id} установлен в менеджерах после регистрации")

                // Объединяем корзину гостя с корзиной пользователя
                cartManager.mergeGuestCart(it.id)
                orderManager.mergeGuestOrders(it.id)
            }
        }
        return result
    }

    fun logout() {
        userManager.logout()
        // Устанавливаем гостя
        cartManager.setCurrentUser(0)
        orderManager.setCurrentUser(0)
        println("DEBUG: Установлен гость в менеджерах после логаута")
    }

    fun getCurrentUser() = userManager.getCurrentUser()

    fun isLoggedIn(): Boolean {
        return getCurrentUser() != null
    }

    // Категории и товары
    fun getCategories() = databaseHelper.getAllCategories()
    fun getProductsByCategory(categoryId: Int) = databaseHelper.getProductsByCategory(categoryId)
    fun getProductById(productId: Int) = databaseHelper.getProductById(productId)
    fun getAllServices() = databaseHelper.getAllServices()
    fun getServiceById(serviceId: Int) = databaseHelper.getServiceById(serviceId)

    // Корзина
    fun getCartItems(): List<CartItem> {
        // Перед получением корзины убедимся, что пользователь установлен
        if (cartManager.getCartItems().isEmpty()) {
            val user = getCurrentUser()
            if (user != null) {
                cartManager.setCurrentUser(user.id)
            } else {
                cartManager.setCurrentUser(0) // Гость
            }
        }
        return cartManager.getCartItems()
    }

    fun getTotalPrice(): Double {
        return cartManager.getTotalPrice()
    }

    fun getTotalItems(): Int {
        return cartManager.getTotalItems()
    }

    fun addProductToCart(product: Product, quantity: Int = 1) {
        // Устанавливаем текущего пользователя перед добавлением
        val user = getCurrentUser()
        if (user != null) {
            cartManager.setCurrentUser(user.id)
        } else {
            cartManager.setCurrentUser(0) // Гость
        }
        cartManager.addProductToCart(product, quantity)
    }

    fun addServiceToCart(service: Service, quantity: Int = 1) {
        // Устанавливаем текущего пользователя перед добавлением
        val user = getCurrentUser()
        if (user != null) {
            cartManager.setCurrentUser(user.id)
        } else {
            cartManager.setCurrentUser(0) // Гость
        }
        cartManager.addServiceToCart(service, quantity)
    }

    fun removeFromCart(cartItemId: Int) = cartManager.removeFromCart(cartItemId)

    fun updateQuantity(cartItemId: Int, newQuantity: Int) = cartManager.updateQuantity(cartItemId, newQuantity)

    fun clearCart() {
        cartManager.clearCart()
    }

    // Заказы
    fun createOrder(order: Order): Boolean {
        // Устанавливаем текущего пользователя перед созданием заказа
        val user = getCurrentUser()
        if (user != null) {
            orderManager.setCurrentUser(user.id)
        } else {
            orderManager.setCurrentUser(0) // Гость
        }
        return orderManager.createOrder(order)
    }

    fun getAllOrders(): List<Order> {
        val user = getCurrentUser()
        if (user != null) {
            orderManager.setCurrentUser(user.id)
        } else {
            orderManager.setCurrentUser(0) // Гость
        }
        return orderManager.getAllOrders()
    }

    fun getOrderById(orderId: Int): Order? = orderManager.getOrderById(orderId)

    fun getOrdersCount(): Int {
        val user = getCurrentUser()
        if (user != null) {
            orderManager.setCurrentUser(user.id)
        } else {
            orderManager.setCurrentUser(0) // Гость
        }
        return orderManager.getOrdersCount()
    }

    fun clearAllOrders() {
        orderManager.clearAllOrders()
    }
}