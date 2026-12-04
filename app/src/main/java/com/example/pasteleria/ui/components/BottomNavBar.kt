
package com.example.pasteleria.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.primaryContainer
    ) {
        NavigationBarItem(
            selected = currentRoute == "home",
            onClick = { onNavigate("home") },
            icon = {
                Icon(Icons.Default.Home, contentDescription = null)
            },
            label = { Text("Inicio") }
        )

        NavigationBarItem(
            selected = currentRoute == "pedidos",
            onClick = { onNavigate("pedidos") },
            icon = {
                Icon(Icons.Default.List, contentDescription = null)
            },
            label = { Text("Pedidos") }
        )

        NavigationBarItem(
            selected = currentRoute == "ajustes",
            onClick = { onNavigate("ajustes") },
            icon = {
                Icon(Icons.Default.Settings, contentDescription = null)
            },
            label = { Text("Ajustes") }
        )
    }
}
