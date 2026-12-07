
package com.example.pasteleria.ui.screen.container

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pasteleria.ui.components.BottomNavBar
import com.example.pasteleria.data.model.Configuracion

@Composable
fun ScreenContainer(
    configuracion: Configuracion,
    abrirPedidos: Boolean,
    alAbrirPedidos: () -> Unit,
    onConfiguracionChange: (Configuracion) -> Unit
) {

    val navController = rememberNavController()

    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(abrirPedidos) {
        if (abrirPedidos) {
            navController.navigate("pedidos") {
                popUpTo("home")
                launchSingleTop = true
            }
            alAbrirPedidos()
        }
    }

    Scaffold(

        containerColor = MaterialTheme.colorScheme.background,

        bottomBar = {

            BottomNavBar(
                currentRoute = currentRoute,

                onNavigate = { route ->

                    navController.navigate(route) {

                        popUpTo("home") {
                            inclusive = false
                        }

                        launchSingleTop = true
                    }
                }
            )
        }
    ) { padding ->

        NavGraph(
            navController = navController,
            modifier = Modifier.padding(padding),
            configuracion = configuracion,
            onConfiguracionChange = onConfiguracionChange
        )
    }
}
