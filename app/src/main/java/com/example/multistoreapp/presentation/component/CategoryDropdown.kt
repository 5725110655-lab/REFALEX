package com.example.multistoreapp.presentation.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(
    selectedCategory : String,
    onCategorySelected : (String) -> Unit
){
    var expanded by remember { mutableStateOf(value = false) }

    val categories = listOf(
        "Arte y manualidades",
        "Automotriz",
        "Belleza",
        "Celulares",
        "Computo",
        "Deportes",
        "Electrodomestico",
        "Hogar",
        "Juguetes",
        "Libros",
        "Musica",
        "Ropa",
        "Salud"
    )

    ExposedDropdownMenuBox(
        expanded = expanded,
        {
            expanded = !expanded
        }
    ) {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth()
                .menuAnchor(
                    type = MenuAnchorType.PrimaryNotEditable,
                    enabled = true
                ),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Icono de Categoria"
                )
            },
            label = {
                Text(text="Categorias de la Tienda")
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded=expanded)
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ){
            categories.forEach { category ->
                DropdownMenuItem(
                    text = {
                        Text(text=category)
                    },
                    onClick = {
                        onCategorySelected(category)
                        expanded = false
                    }
                )
            }
        }
    }
}