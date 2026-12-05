package com.example.multistoreapp.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.multistoreapp.presentation.customerHome.CustomerHomeScreen
import com.example.multistoreapp.presentation.inventory.InventoryScreen
import com.example.multistoreapp.presentation.login.LoginScreen
import com.example.multistoreapp.presentation.registerCustomer.RegisterCustomerScreen
import com.example.multistoreapp.presentation.registerCustomer.RegisterCustomerViewModel
import com.example.multistoreapp.presentation.registerSeller.RegisterSellerScreen
import com.example.multistoreapp.presentation.registerStore.RegisterStoreScreen
import com.example.multistoreapp.presentation.selectRole.SelectRoleScreen

@Composable
fun AppNavHost(navController: NavHostController) {
    // Cierra sesión en pantalla y limpia toda la pila para que "Atrás" no regrese a pantallas privadas.
    val goToLogin: () -> Unit = {
        navController.navigate(AppRoute.Login.route) { popUpTo(0) { inclusive = true } }
    }

    NavHost(navController = navController, startDestination = AppRoute.Login.route) {
        composable(AppRoute.Login.route) {
            LoginScreen(
                onGoToSelectRole = { navController.navigate(AppRoute.SelectRole.route) },
                onNavigateByRole = { role ->
                    val target = if (role == "SELLER") AppRoute.RegisterStore.route
                    else AppRoute.CustomerHome.route
                    navController.navigate(target) {
                        popUpTo(AppRoute.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(AppRoute.SelectRole.route) {
            SelectRoleScreen(
                onGoToRegisterSeller = { navController.navigate(AppRoute.RegisterSeller.route) },
                onGoToRegisterCustomer = { navController.navigate(AppRoute.RegisterCustomer.route) }
            )
        }
        composable(AppRoute.RegisterSeller.route) {
            RegisterSellerScreen(
                onBack = { navController.popBackStack() },
                onFinishRegisterSeller = {
                    navController.navigate(AppRoute.RegisterStore.route) {
                        popUpTo(AppRoute.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(AppRoute.RegisterStore.route) {
            RegisterStoreScreen(onInventory = { id ->
                navController.navigate(AppRoute.Inventory.create(id)) {
                    popUpTo(AppRoute.RegisterStore.route) { inclusive = true }
                }
            })
        }
        composable(
            AppRoute.Inventory.route,
            arguments = listOf(navArgument(AppRoute.Inventory.ARG_STORE_ID) { type = NavType.StringType })
        ) { entry ->
            InventoryScreen(
                storeId = entry.arguments?.getString(AppRoute.Inventory.ARG_STORE_ID).orEmpty(),
                onLogout = goToLogin
            )
        }
        composable(AppRoute.RegisterCustomer.route) {
            val vm: RegisterCustomerViewModel = hiltViewModel()
            RegisterCustomerScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onNavigateHome = {
                    navController.navigate(AppRoute.CustomerHome.route) {
                        popUpTo(AppRoute.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(AppRoute.CustomerHome.route) { CustomerHomeScreen(onLogout = goToLogin) }
    }
}
