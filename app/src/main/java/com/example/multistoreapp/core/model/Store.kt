package com.example.multistoreapp.core.model

data class Store(
    val id : String = "",
    val sellerId : String = "",
    val name : String = "",
    val description : String = "",
    val category : String = "",
    val imageURL : String = "",
    val active : Boolean = true,
    val createAt : Long = 0L
)
