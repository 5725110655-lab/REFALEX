package com.example.multistoreapp.domain.repository

import com.example.multistoreapp.core.model.Product

interface ProductRepository {
    suspend fun create(product: Product): Result<Product>
    suspend fun getByStore(storeId: String): Result<List<Product>>
    suspend fun update(product: Product): Result<Unit>
    suspend fun delete(productId: String, storeId: String): Result<Unit>
}
