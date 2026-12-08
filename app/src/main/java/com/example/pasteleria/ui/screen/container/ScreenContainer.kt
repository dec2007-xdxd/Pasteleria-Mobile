package com.example.pasteleria.ui.screen.container

import android.app.Application
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pasteleria.data.model.Configuracion
import com.example.pasteleria.ui.auth.AuthPage
import com.example.pasteleria.ui.auth.AuthViewModel
import com.example.pasteleria.ui.auth.AuthenticationScreen
import com.example.pasteleria.ui.components.BottomNavBar

@Composable
fun ScreenContainer(
    configuracion: Configuracion,
    abrirPedidos: Boolean,
    alAbrirPedidos: () -> Unit,
    onConfiguracionChange: (Configuracion) -> Unit
) {
    val application = LocalContext.current.applicationContext as Application
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(application)
    )
    val authState by authViewModel.state.collectAsState()

    if (authState.page == AuthPage.AUTHENTICATED) {
        ProtectedApp(
            configuracion = configuracion,
            abrirPedidos = abrirPedidos,
            alAbrirPedidos = alAbrirPedidos,
            onConfiguracionChange = onConfiguracionChange,
            authMessage = authState.message,
            onChangePassword = authViewModel::changePassword,
            onLogout = authViewModel::logout
        )
    } else {
        AuthenticationScreen(authViewModel)
    }
}

@Composable
private fun ProtectedApp(
    configuracion: Configuracion,
    abrirPedidos: Boolean,
    alAbrirPedidos: () -> Unit,
    onConfiguracionChange: (Configuracion) -> Unit,
    authMessage: String?,
    onChangePassword: (String, String, String) -> Unit,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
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
                        popUpTo("home") { inclusive = false }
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
            onConfiguracionChange = onConfiguracionChange,
            authMessage = authMessage,
            onChangePassword = onChangePassword,
            onLogout = onLogout
        )
    }
}
