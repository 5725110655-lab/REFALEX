package com.example.multistoreapp.data.repository

import com.example.multistoreapp.core.model.Product
import com.example.multistoreapp.domain.repository.ProductRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ProductRepositoryImpl(
    private val firestore: FirebaseFirestore
) : ProductRepository {
    private fun products() = firestore.collection("products")

    override suspend fun create(product: Product): Result<Product> = runCatching {
        require(product.storeId.isNotBlank()) { "La tienda es obligatoria." }
        require(product.name.isNotBlank()) { "El nombre del producto es obligatorio." }
        require(product.price >= 0.0) { "El precio no puede ser negativo." }
        require(product.stock >= 0) { "El stock no puede ser negativo." }
        val ref = products().document()
        val saved = product.copy(
            id = ref.id,
            name = product.name.trim(),
            description = product.description.trim(),
            category = product.category.trim(),
            motorcycleCompatibility = product.motorcycleCompatibility.trim(),
            createdAt = System.currentTimeMillis()
        )
        ref.set(saved).await()
        saved
    }

    override suspend fun getByStore(storeId: String): Result<List<Product>> = runCatching {
        require(storeId.isNotBlank()) { "La tienda es obligatoria." }
        products().whereEqualTo("storeId", storeId).get().await()
            .documents.mapNotNull { it.toObject(Product::class.java) }
    }

    override suspend fun update(product: Product): Result<Unit> = runCatching {
        require(product.id.isNotBlank()) { "El producto no tiene identificador." }
        require(product.storeId.isNotBlank()) { "La tienda es obligatoria." }
        require(product.name.isNotBlank()) { "El nombre del producto es obligatorio." }
        require(product.price >= 0.0 && product.stock >= 0) { "Precio o stock inválido." }
        products().document(product.id).set(product.copy(
            name = product.name.trim(),
            description = product.description.trim()
        )).await()
        Unit
    }

    override suspend fun delete(productId: String, storeId: String): Result<Unit> = runCatching {
        require(productId.isNotBlank() && storeId.isNotBlank()) { "Datos del producto incompletos." }
        val ref = products().document(productId)
        val snapshot = ref.get().await()
        require(snapshot.getString("storeId") == storeId) { "No tienes permiso para eliminar este producto." }
        ref.delete().await()
        Unit
    }
}
