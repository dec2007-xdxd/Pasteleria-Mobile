
package com.example.pasteleria.ui.screen.container

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties

import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

import com.example.pasteleria.data.model.Configuracion
import com.example.pasteleria.notificaciones.RecordatorioPedidos

import com.example.pasteleria.ui.screen.main.HomeScreen
import com.example.pasteleria.ui.screen.pages.PlaceholderScreen

import com.example.pasteleria.ui.screen.pages.clientes.ClientesScreen
import com.example.pasteleria.ui.screen.pages.clientes.ClienteViewModel

import com.example.pasteleria.ui.screen.pages.rellenos.RellenosScreen
import com.example.pasteleria.ui.screen.pages.rellenos.RellenoViewModel

import com.example.pasteleria.ui.screen.pages.pedidos.PedidosScreen
import com.example.pasteleria.ui.screen.pages.pedidos.PedidoFormScreen
import com.example.pasteleria.ui.screen.pages.pedidos.PedidoViewModel
import com.example.pasteleria.ui.screen.pages.pedidos.DatosPedidos

import com.example.pasteleria.ui.screen.pages.agenda.AgendaScreen
import com.example.pasteleria.ui.screen.pages.ajustes.AjustesScreen
import com.example.pasteleria.ui.screen.pages.ajustes.SeguridadScreen

import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    configuracion: Configuracion,
    onConfiguracionChange: (Configuracion) -> Unit,
    authMessage: String?,
    onChangePassword: (String, String, String) -> Unit,
    onLogout: () -> Unit
) {

    // CONFIGURACIÓN ACTUAL

    val configuracionActual by rememberUpdatedState(
        configuracion
    )

    val actualizarConfiguracion by rememberUpdatedState(
        onConfiguracionChange
    )

    // VIEWMODEL PRINCIPAL

    val pasteleriaViewModel: PasteleriaViewModel = viewModel()

    // REPOSITORIO PERSISTENTE

    val roomRepository =
        pasteleriaViewModel.roomRepository

    // VIEWMODEL COMPARTIDO DE PEDIDOS

    val pedidoViewModel: PedidoViewModel = viewModel(
        factory = PedidoViewModel.Factory(
            roomRepository
        )
    )

    // ESTADOS OBSERVABLES

    val datos by pedidoViewModel.datos.collectAsState()

    val mensaje by pedidoViewModel.mensaje.collectAsState()

    val cargando by pedidoViewModel.cargando.collectAsState()

    val appContext = LocalContext.current.applicationContext
    LaunchedEffect(datos.pedidos) {
        if (!datos.cargando && datos.error == null) RecordatorioPedidos.actualizar(appContext)
    }

    // NAVEGACIÓN

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {

        // ==================================
        // INICIO
        // ==================================

        composable("home") {

            PantallaDatosPedidos(datos) {

                val fechaHoy = LocalDate.now().format(
                    DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy"
                    )
                )

                val pedidosHoy = datos.pedidos.count {
                    it.fechaEntrega == fechaHoy
                }

                HomeScreen(
                    pedidosHoy = pedidosHoy,

                    nombreNegocio =
                        configuracionActual.nombreNegocio,

                    onNavigate = { route ->

                        navController.navigate(route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        // ==================================
        // CLIENTES
        // ==================================

        composable("clientes") {

            val clienteViewModel: ClienteViewModel =
                viewModel(

                    factory = ClienteViewModel.Factory(
                        roomRepository
                    )
                )

            ClientesScreen(
                viewModel = clienteViewModel
            )
        }

        // ==================================
        // RELLENOS
        // ==================================

        composable("rellenos") {

            val rellenoViewModel: RellenoViewModel =
                viewModel(

                    factory = RellenoViewModel.Factory(
                        roomRepository
                    )
                )

            RellenosScreen(
                viewModel = rellenoViewModel
            )
        }

        // ==================================
        // PEDIDOS - ROOM DATABASE
        // ==================================

        composable("pedidos") {

            PantallaDatosPedidos(datos) {

                PedidosScreen(
                    pedidos = datos.pedidos,

                    onDelete = { pedido ->

                        pedidoViewModel.eliminarPedido(
                            pedido
                        )
                    },

                    onNewPedido = {

                        navController.navigate(
                            "nuevo_pedido"
                        )
                    },

                    onEditPedido = { pedido ->

                        navController.navigate(
                            "editar_pedido/${pedido.id}"
                        )
                    }
                )
            }
        }

        // ==================================
        // REGISTRAR NUEVO PEDIDO
        // ==================================

        composable("nuevo_pedido") { entrada ->

            PantallaDatosPedidos(datos) {

                PedidoFormScreen(

                    clientes = datos.clientes,

                    rellenos = datos.rellenos,

                    onSave = { pedido ->

                        pedidoViewModel.registrarPedido(

                            pedido = pedido,

                            onSuccess = {

                                if (
                                    navController.currentBackStackEntry
                                    == entrada
                                ) {

                                    navController.navigate(
                                        "pedidos"
                                    ) {

                                        popUpTo("home") {
                                            inclusive = false
                                        }

                                        launchSingleTop = true
                                    }
                                }
                            }
                        )
                    },

                    onBack = {

                        navController.popBackStack()
                    }
                )
            }
        }

        // ==================================
        // EDITAR PEDIDO
        // ==================================

        composable(
            route = "editar_pedido/{id}",

            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->

            PantallaDatosPedidos(datos) {

                val id = entrada.arguments
                    ?.getInt("id")

                val pedido = datos.pedidos.find {
                    it.id == id
                }

                if (pedido != null) {

                    PedidoFormScreen(

                        clientes = datos.clientes,

                        rellenos = datos.rellenos,

                        pedidoInicial = pedido,

                        onSave = { pedidoActualizado ->

                            pedidoViewModel.actualizarPedido(

                                pedido = pedidoActualizado,

                                onSuccess = {

                                    if (
                                        navController.currentBackStackEntry
                                        == entrada
                                    ) {

                                        navController.popBackStack()
                                    }
                                }
                            )
                        },

                        onBack = {

                            navController.popBackStack()
                        }
                    )

                } else {

                    PlaceholderScreen(
                        "Pedido no encontrado"
                    ) {

                        navController.popBackStack()
                    }
                }
            }
        }

        // ==================================
        // AGENDA - ROOM DATABASE
        // ==================================

        composable("agenda") {

            PantallaDatosPedidos(datos) {

                AgendaScreen(

                    pedidos = datos.pedidos,

                    onEditPedido = { pedido ->

                        navController.navigate(
                            "editar_pedido/${pedido.id}"
                        )
                    }
                )
            }
        }

        // ==================================
        // AJUSTES
        // ==================================

        composable("ajustes") {

            AjustesScreen(

                configuracion = configuracionActual,

                onSecurityClick = {
                    navController.navigate("seguridad")
                },

                onLogout = onLogout,

                onConfiguracionChange = {
                        nuevaConfiguracion ->

                    actualizarConfiguracion(
                        nuevaConfiguracion
                    )
                }
            )
        }

        composable("seguridad") {
            SeguridadScreen(
                message = authMessage,
                onBack = { navController.popBackStack() },
                onSave = onChangePassword
            )
        }
    }

    // ==================================
    // INDICADOR DE OPERACIONES
    // ==================================

    if (cargando) {

        AlertDialog(

            onDismissRequest = {},

            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            ),

            title = {
                Text("Procesando pedido")
            },

            text = {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp)
                    )

                    Text("Guardando cambios...")
                }
            },

            confirmButton = {}
        )

    } else {

        // MENSAJES DE ÉXITO O ERROR

        mensaje?.let { texto ->

            AlertDialog(

                onDismissRequest = {
                    pedidoViewModel.limpiarMensaje()
                },

                title = {
                    Text("Pedidos")
                },

                text = {
                    Text(texto)
                },

                confirmButton = {

                    TextButton(
                        onClick = {
                            pedidoViewModel.limpiarMensaje()
                        }
                    ) {

                        Text("Aceptar")
                    }
                }
            )
        }
    }
}

// ==================================
// ESTADO DE CARGA DE LOS DATOS
// ==================================

@Composable
private fun PantallaDatosPedidos(
    datos: DatosPedidos,
    content: @Composable () -> Unit
) {

    when {

        datos.cargando -> {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    CircularProgressIndicator()

                    Text("Cargando información...")
                }
            }
        }

        datos.error != null -> {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = datos.error,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        else -> {

            content()
        }
    }
}
