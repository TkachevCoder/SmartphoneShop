package com.course.phoneshop.data

import android.content.Context
import android.content.SharedPreferences
import com.course.phoneshop.data.models.User
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class UserManager(private val context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val currentUserKey = "current_user"
    private val usersKey = "registered_users"

    // Регистрация нового пользователя
    fun register(user: User): Boolean {
        val users = getRegisteredUsers().toMutableList()

        // Проверяем, есть ли уже пользователь с таким email
        if (users.any { it.email == user.email }) {
            return false
        }

        // Добавляем нового пользователя
        val newUserId = users.size + 1
        val userWithId = user.copy(id = newUserId)
        users.add(userWithId)

        saveRegisteredUsers(users)
        return true
    }

    // Авторизация
    fun login(email: String, password: String): User? {
        val user = getRegisteredUsers().find {
            it.email == email && it.password == password
        }

        if (user != null) {
            setCurrentUser(user)
        }

        return user
    }

    // Получение текущего пользователя
    fun getCurrentUser(): User? {
        val json = sharedPreferences.getString(currentUserKey, null)
        return if (json != null) {
            gson.fromJson(json, User::class.java)
        } else {
            null
        }
    }

    // Выход
    fun logout() {
        sharedPreferences.edit().remove(currentUserKey).apply()
    }

    // Установка текущего пользователя
    fun setCurrentUser(user: User) {
        val json = gson.toJson(user)
        sharedPreferences.edit().putString(currentUserKey, json).apply()
    }

    // Получение всех зарегистрированных пользователей
    private fun getRegisteredUsers(): List<User> {
        val json = sharedPreferences.getString(usersKey, null)
        return if (json != null) {
            val listType = TypeToken.getParameterized(
                List::class.java,
                User::class.java
            ).type
            gson.fromJson(json, listType) ?: emptyList()
        } else {
            emptyList()
        }
    }

    // Сохранение всех пользователей
    private fun saveRegisteredUsers(users: List<User>) {
        val json = gson.toJson(users)
        sharedPreferences.edit().putString(usersKey, json).apply()
    }

    // Создание тестового пользователя
    fun createTestUser() {
        val testUser = User(
            email = "test@example.com",
            password = "password123",
            name = "Тестовый Пользователь",
            phone = "+7 999 999-99-99"
        )

        if (getRegisteredUsers().none { it.email == testUser.email }) {
            val users = getRegisteredUsers().toMutableList()
            users.add(testUser.copy(id = users.size + 1))
            saveRegisteredUsers(users)
        }
    }
}