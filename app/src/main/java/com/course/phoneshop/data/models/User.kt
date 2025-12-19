package com.course.phoneshop.data.models

data class User(
    val id: Int = 0,
    val email: String,
    val password: String,
    val name: String,
    val phone: String,
    val registrationDate: Long = System.currentTimeMillis()
)