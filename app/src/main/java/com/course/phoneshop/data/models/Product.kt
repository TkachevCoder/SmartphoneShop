package com.course.phoneshop.data.models

data class Product(
    val id: Int,
    val categoryId: Int,
    val name: String,
    val price: Double,
    val description: String,
    val imageResId: Int
)