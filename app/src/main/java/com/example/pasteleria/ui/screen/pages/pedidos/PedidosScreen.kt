
package com.example.pasteleria.ui.screen.pages.pedidos

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pasteleria.data.model.Pedido
import com.example.pasteleria.ui.components.*

@Composable
fun PedidosScreen(
    pedidos: List<Pedido>,
    onDelete: (Pedido) -> Unit,
    onNewPedido: () -> Unit,
    onEditPedido: (Pedido) -> Unit
) {

    var busqueda by remember {
        mutableStateOf("")
    }

    var pedidoSeleccionado by remember {
        mutableStateOf<Pedido?>(null)
    }

    var pedidoEliminar by remember {
        mutableStateOf<Pedido?>(null)
    }

    BackHandler(enabled = pedidoSeleccionado != null) {
        pedidoSeleccionado = null
    }

    val seleccionado = pedidoSeleccionado

    // Mostrar detalles del pedido

    if (seleccionado != null) {

        PedidoDetailScreen(
            pedido = seleccionado,

            onEdit = {
                pedidoSeleccionado = null
                onEditPedido(seleccionado)
            },

            onBack = {
                pedidoSeleccionado = null
            }
        )

    } else {

        // Filtrar pedidos

        val pedidosFiltrados = pedidos.filter {

            it.cliente.contains(
                busqueda,
                ignoreCase = true
            ) ||

                    it.id.toString().contains(busqueda) ||

                    it.id.toString()
                        .padStart(3, '0')
                        .contains(busqueda) ||

                    it.rellenos.joinToString(", ").contains(
                        busqueda,
                        ignoreCase = true
                    )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Pedidos",
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "Administra los pedidos registrados",
                style = MaterialTheme.typography.bodyMedium
            )

            Input(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = "Buscar pedido o cliente"
            )

            Text(
                text = "${pedidosFiltrados.size} pedidos encontrados",
                style = MaterialTheme.typography.bodyMedium
            )

            // Comprobar si existen pedidos

            if (pedidosFiltrados.isEmpty()) {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No se encontraron pedidos")
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(
                        vertical = 4.dp
                    )
                ) {

                    items(
                        items = pedidosFiltrados,
                        key = { it.id }
                    ) { pedido ->

                        PedidoCard(
                            pedido = pedido,

                            onDetails = {
                                pedidoSeleccionado = pedido
                            },

                            onEdit = {
                                onEditPedido(pedido)
                            },

                            onDelete = {
                                pedidoEliminar = pedido
                            }
                        )
                    }
                }
            }

            // Registrar nuevo pedido

            PrimaryButton(
                text = "+ Nuevo pedido",
                onClick = onNewPedido
            )
        }
    }

    // Confirmación de eliminación

    pedidoEliminar?.let { pedido ->

        AlertDialog(
            onDismissRequest = {
                pedidoEliminar = null
            },

            title = {
                Text("Eliminar pedido")
            },

            text = {
                Text(
                    "¿Deseas eliminar el pedido #${pedido.id}?"
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(pedido)
                        pedidoEliminar = null
                    }
                ) {
                    Text(
                        text = "Eliminar",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        pedidoEliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
