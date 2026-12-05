package com.example.multistoreapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.multistoreapp.navigation.AppNavHost
import com.example.multistoreapp.ui.theme.MultiStoreAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // dynamicColor = false para conservar la paleta azul de REFALEX
            MultiStoreAppTheme(dynamicColor = false) {
                AppNavHost(navController = rememberNavController())
            }
        }
    }
}
