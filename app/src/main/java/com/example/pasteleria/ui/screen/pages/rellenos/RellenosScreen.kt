
package com.example.pasteleria.ui.screen.pages.rellenos

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.example.pasteleria.data.model.Relleno
import com.example.pasteleria.ui.components.*

@Composable
fun RellenosScreen(
    viewModel: RellenoViewModel
) {

    // ESTADOS DEL VIEWMODEL

    val rellenosFiltrados by
    viewModel.rellenosFiltrados.collectAsState()

    val busqueda by
    viewModel.busqueda.collectAsState()

    val mensaje by
    viewModel.mensaje.collectAsState()

    val cargando by
    viewModel.cargando.collectAsState()

    // ESTADOS DE LA INTERFAZ

    var mostrarFormulario by remember {
        mutableStateOf(false)
    }

    var rellenoEditar by remember {
        mutableStateOf<Relleno?>(null)
    }

    var rellenoEliminar by remember {
        mutableStateOf<Relleno?>(null)
    }

    // REGRESAR DESDE EL FORMULARIO

    BackHandler(enabled = mostrarFormulario) {

        mostrarFormulario = false
        rellenoEditar = null
    }

    // FORMULARIO DE REGISTRO Y EDICIÓN

    if (mostrarFormulario) {

        RellenoFormScreen(

            nombreInicial =
                rellenoEditar?.nombre ?: "",

            descripcionInicial =
                rellenoEditar?.descripcion ?: "",

            isEditing = rellenoEditar != null,

            onSave = { nombre, descripcion ->

                val relleno = rellenoEditar

                if (relleno == null) {

                    // REGISTRAR

                    viewModel.registrarRelleno(
                        nombre,
                        descripcion
                    )

                } else {

                    // ACTUALIZAR

                    viewModel.actualizarRelleno(
                        relleno.copy(
                            nombre = nombre,
                            descripcion = descripcion
                        )
                    )
                }

                mostrarFormulario = false
                rellenoEditar = null
            },

            onBack = {

                mostrarFormulario = false
                rellenoEditar = null
            }
        )

    } else {

        // LISTADO DE RELLENOS

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Rellenos",
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "Administra los rellenos disponibles",
                style = MaterialTheme.typography.bodyMedium
            )

            // BUSCADOR

            Input(
                value = busqueda,

                onValueChange = {
                    viewModel.actualizarBusqueda(it)
                },

                label = "Buscar relleno"
            )

            Text(
                text = "${rellenosFiltrados.size} rellenos encontrados",
                style = MaterialTheme.typography.bodyMedium
            )

            // INDICADOR DE CARGA

            if (cargando) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // COMPROBAR SI EXISTEN RELLENOS

            if (rellenosFiltrados.isEmpty()) {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),

                    contentAlignment = Alignment.Center
                ) {

                    Text("No se encontraron rellenos")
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
                        items = rellenosFiltrados,
                        key = { it.id }
                    ) { relleno ->

                        RellenoCard(
                            nombre = relleno.nombre,

                            descripcion = relleno.descripcion,

                            onEdit = {

                                if (!cargando) {

                                    rellenoEditar = relleno
                                    mostrarFormulario = true
                                }
                            },

                            onDelete = {

                                if (!cargando) {

                                    rellenoEliminar = relleno
                                }
                            }
                        )
                    }
                }
            }

            // NUEVO RELLENO

            PrimaryButton(
                text = "+ Nuevo relleno",

                enabled = !cargando,

                onClick = {

                    rellenoEditar = null
                    mostrarFormulario = true
                }
            )
        }
    }

    // CONFIRMACIÓN DE ELIMINACIÓN

    rellenoEliminar?.let { relleno ->

        AlertDialog(

            onDismissRequest = {
                rellenoEliminar = null
            },

            title = {
                Text("Eliminar relleno")
            },

            text = {
                Text(
                    "¿Deseas eliminar el relleno ${relleno.nombre}?"
                )
            },

            confirmButton = {

                TextButton(
                    enabled = !cargando,

                    onClick = {

                        viewModel.eliminarRelleno(relleno)

                        rellenoEliminar = null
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
                        rellenoEliminar = null
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }

    // MENSAJES DE ÉXITO O ERROR

    mensaje?.let { texto ->

        AlertDialog(

            onDismissRequest = {
                viewModel.limpiarMensaje()
            },

            title = {
                Text("Rellenos")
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
