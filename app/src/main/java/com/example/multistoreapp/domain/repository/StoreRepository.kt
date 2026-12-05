package com.example.multistoreapp.domain.repository

import com.example.multistoreapp.core.model.Store

interface StoreRepository {
    suspend fun createStore(
        store : Store
    ): Result<Store>

    suspend fun getStoreBySeller(
        sellerId : String
    ) : Result<Store?>

    suspend fun updateStore(
        store : Store
    ) : Result<Unit>

}