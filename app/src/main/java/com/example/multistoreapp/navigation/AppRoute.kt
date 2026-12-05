package com.example.multistoreapp.navigation

sealed class AppRoute(val route: String) {
    data object Login : AppRoute(route = "login")
    data object SelectRole : AppRoute(route = "select_role")
    data object RegisterSeller : AppRoute("register_seller")
    data object RegisterCustomer : AppRoute(route = "register_customer")
    data object RegisterStore : AppRoute(route = "register_store")
    data object Inventory : AppRoute("inventory/{storeId}") {
        const val ARG_STORE_ID = "storeId"
        fun create(storeId: String) = "inventory/$storeId"
    }
    data object CustomerHome : AppRoute(route = "customer_home")
}
