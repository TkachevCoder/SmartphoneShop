package com.course.phoneshop.data

import android.content.Context
import android.content.SharedPreferences
import com.course.phoneshop.data.models.User
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AuthManager(private val context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val usersKey = "users_list"
    private val currentUserKey = "current_user"
    private val isLoggedInKey = "is_logged_in"

    // В методе login после успешной авторизации
    fun login(email: String, password: String): User? {
        val users = getAllUsers()
        val user = users.find { it.email == email && it.password == password }

        if (user != null) {
            // Сохраняем текущего пользователя
            saveCurrentUser(user)
            setLoggedIn(true)
            println("DEBUG: Пользователь $email (ID: ${user.id}) успешно авторизован")
        } else {
            println("DEBUG: Неверный email или пароль")
        }

        return user
    }

    // В методе register
    fun register(user: User): Boolean {
        val users = getAllUsers().toMutableList()

        // Проверяем, нет ли уже пользователя с таким email
        if (users.any { it.email == user.email }) {
            println("DEBUG: Пользователь с email ${user.email} уже существует")
            return false
        }

        // Генерируем ID для нового пользователя
        val newUserId = if (users.isEmpty()) 1 else users.maxOf { it.id } + 1
        val userWithId = user.copy(id = newUserId)

        users.add(userWithId)
        saveUsers(users)

        println("DEBUG: Пользователь ${user.email} (ID: $newUserId) успешно зарегистрирован")
        return true
    }
    // Выход
    fun logout() {
        sharedPreferences.edit().remove(currentUserKey).apply()
        setLoggedIn(false)
        println("DEBUG: Пользователь вышел из системы")
    }

    // Получение текущего пользователя
    fun getCurrentUser(): User? {
        val json = sharedPreferences.getString(currentUserKey, null)
        return if (json != null) {
            try {
                gson.fromJson(json, User::class.java)
            } catch (e: Exception) {
                println("DEBUG: Ошибка при чтении текущего пользователя: ${e.message}")
                null
            }
        } else {
            null
        }
    }

    // Проверка авторизации
    fun isLoggedIn(): Boolean {
        return sharedPreferences.getBoolean(isLoggedInKey, false)
    }

    // Обновление данных пользователя
    fun updateUser(updatedUser: User): Boolean {
        val users = getAllUsers().toMutableList()
        val userIndex = users.indexOfFirst { it.id == updatedUser.id }

        if (userIndex != -1) {
            users[userIndex] = updatedUser
            saveUsers(users)

            // Обновляем текущего пользователя, если это он
            val currentUser = getCurrentUser()
            if (currentUser?.id == updatedUser.id) {
                saveCurrentUser(updatedUser)
            }

            println("DEBUG: Данные пользователя ${updatedUser.email} обновлены")
            return true
        }

        return false
    }

    private fun getAllUsers(): List<User> {
        val json = sharedPreferences.getString(usersKey, null)
        return if (json != null) {
            try {
                val type = object : TypeToken<List<User>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } catch (e: Exception) {
                println("DEBUG: Ошибка при чтении пользователей: ${e.message}")
                emptyList()
            }
        } else {
            // Создаем тестового пользователя для демонстрации
            listOf(
                User(
                    id = 1,
                    email = "test@example.com",
                    password = "password123",
                    name = "Тестовый пользователь",
                    phone = "+79999999999"
                )
            ).also { initialUsers ->
                saveUsers(initialUsers)
            }
        }
    }

    private fun saveUsers(users: List<User>) {
        val json = gson.toJson(users)
        sharedPreferences.edit().putString(usersKey, json).apply()
    }

    private fun saveCurrentUser(user: User) {
        val json = gson.toJson(user)
        sharedPreferences.edit().putString(currentUserKey, json).apply()
    }

    private fun setLoggedIn(isLoggedIn: Boolean) {
        sharedPreferences.edit().putBoolean(isLoggedInKey, isLoggedIn).apply()
    }
}