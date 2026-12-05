package com.example.multistoreapp.core.model

data class Product(
    val id: String = "",
    val storeId: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val motorcycleCompatibility: String = "",
    val price: Double = 0.0,
    val stock: Int = 0,
    val imageUrl: String = "",
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
