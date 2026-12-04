
package com.example.pasteleria.ui.screen.pages.clientes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pasteleria.data.model.Cliente
import com.example.pasteleria.ui.components.*

@Composable
fun ClientesScreen(
    viewModel: ClienteViewModel
) {

    val clientesFiltrados by
    viewModel.clientesFiltrados.collectAsState()

    val busqueda by
    viewModel.busqueda.collectAsState()

    val mensaje by
    viewModel.mensaje.collectAsState()

    val cargando by
    viewModel.cargando.collectAsState()

    var mostrarFormulario by remember {
        mutableStateOf(false)
    }

    var clienteEditar by remember {
        mutableStateOf<Cliente?>(null)
    }

    var clienteEliminar by remember {
        mutableStateOf<Cliente?>(null)
    }

    BackHandler(enabled = mostrarFormulario) {

        mostrarFormulario = false
        clienteEditar = null
    }

    if (mostrarFormulario) {

        ClienteFormScreen(
            nombreInicial = clienteEditar?.nombre ?: "",

            telefonoInicial =
                clienteEditar?.telefono ?: "",

            isEditing = clienteEditar != null,

            onSave = { nombre, telefono ->

                val cliente = clienteEditar

                if (cliente == null) {

                    viewModel.registrarCliente(
                        nombre,
                        telefono
                    )

                } else {

                    viewModel.actualizarCliente(
                        cliente.copy(
                            nombre = nombre,
                            telefono = telefono
                        )
                    )
                }

                mostrarFormulario = false
                clienteEditar = null
            },

            onBack = {

                mostrarFormulario = false
                clienteEditar = null
            }
        )

    } else {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Clientes",
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "Administra tus clientes registrados",
                style = MaterialTheme.typography.bodyMedium
            )

            Input(
                value = busqueda,
                onValueChange = {
                    viewModel.actualizarBusqueda(it)
                },
                label = "Buscar cliente"
            )

            Text(
                text = "${clientesFiltrados.size} clientes encontrados",
                style = MaterialTheme.typography.bodyMedium
            )

            if (cargando) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (clientesFiltrados.isEmpty()) {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),

                    contentAlignment = Alignment.Center
                ) {

                    Text("No se encontraron clientes")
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
                        items = clientesFiltrados,
                        key = { it.id }
                    ) { cliente ->

                        ClienteCard(
                            nombre = cliente.nombre,
                            telefono = cliente.telefono,

                            onEdit = {

                                if (!cargando) {
                                    clienteEditar = cliente
                                    mostrarFormulario = true
                                }
                            },

                            onDelete = {

                                if (!cargando) {
                                    clienteEliminar = cliente
                                }
                            }
                        )
                    }
                }
            }

            PrimaryButton(
                text = "+ Nuevo cliente",
                enabled = !cargando,

                onClick = {

                    clienteEditar = null
                    mostrarFormulario = true
                }
            )
        }
    }

    // Confirmación de eliminación

    clienteEliminar?.let { cliente ->

        AlertDialog(
            onDismissRequest = {
                clienteEliminar = null
            },

            title = {
                Text("Eliminar cliente")
            },

            text = {
                Text(
                    "¿Deseas eliminar a ${cliente.nombre}?"
                )
            },

            confirmButton = {

                TextButton(
                    enabled = !cargando,

                    onClick = {

                        viewModel.eliminarCliente(cliente)
                        clienteEliminar = null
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
                        clienteEliminar = null
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }

    // Mensajes de éxito o error

    mensaje?.let { texto ->

        AlertDialog(
            onDismissRequest = {
                viewModel.limpiarMensaje()
            },

            title = {
                Text("Clientes")
            },

            text = {
                Text(texto)
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        viewModel.limpiarMensaje()
                    }
                ) {

                    Text("Aceptar")
                }
            }
        )
    }
}
