
package com.example.pasteleria.ui.screen.pages.ajustes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pasteleria.data.model.Configuracion
import com.example.pasteleria.ui.components.*

@Composable
fun AjustesScreen(
    configuracion: Configuracion,
    onConfiguracionChange: (Configuracion) -> Unit,
    onSecurityClick: () -> Unit,
    onLogout: () -> Unit
) {

    var mostrarNegocio by remember {
        mutableStateOf(false)
    }

    var mostrarAcercaDe by remember {
        mutableStateOf(false)
    }

    var mostrarRestablecer by remember {
        mutableStateOf(false)
    }

    var mostrarCerrarSesion by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Ajustes",
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "Personaliza tu aplicación",
            style = MaterialTheme.typography.bodyMedium
        )

        // INFORMACIÓN PRINCIPAL

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primaryContainer
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment =
                    Alignment.CenterHorizontally,
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface
                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Text(
                    text = configuracion.nombreNegocio,
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Sistema de administración",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // SECCIÓN DEL NEGOCIO

        Label(text = "Negocio")

        AjusteCard(
            titulo = "Información del negocio",
            descripcion = "Nombre, teléfono y dirección",
            icono = Icons.Default.Settings,
            onClick = {
                mostrarNegocio = true
            }
        )

        // PREFERENCIAS DE APARIENCIA

        Label(text = "Preferencias")

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {

            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {

                    Text(
                        text = "Modo oscuro",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = if (configuracion.modoOscuro)
                            "Activado"
                        else
                            "Desactivado",

                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Switch(
                    checked = configuracion.modoOscuro,

                    onCheckedChange = { activado ->

                        onConfiguracionChange(
                            configuracion.copy(
                                modoOscuro = activado
                            )
                        )
                    }
                )
            }
        }

        Label(text = "Seguridad")

        AjusteCard(
            titulo = "Cambiar contraseña",
            descripcion = "Actualiza tu clave de acceso",
            icono = Icons.Default.Settings,
            onClick = onSecurityClick
        )

        AjusteCard(
            titulo = "Cerrar sesión",
            descripcion = "Salir de la cuenta de administrador",
            icono = Icons.Default.ArrowForward,
            peligro = true,
            onClick = { mostrarCerrarSesion = true }
        )

        // INFORMACIÓN DE LA APLICACIÓN

        Label(text = "Aplicación")

        AjusteCard(
            titulo = "Acerca de",
            descripcion = "Pastelería Mobile · Versión 1.0",
            icono = Icons.Default.Info,
            onClick = {
                mostrarAcercaDe = true
            }
        )

        AjusteCard(
            titulo = "Restablecer preferencias",
            descripcion = "Recuperar la configuración original",
            icono = Icons.Default.Refresh,
            peligro = true,
            onClick = {
                mostrarRestablecer = true
            }
        )

        Text(
            text = "Pastelería Mobile v1.0",
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            ),
            style = MaterialTheme.typography.bodySmall
        )
    }

    // DIÁLOGO DE INFORMACIÓN DEL NEGOCIO

    if (mostrarNegocio) {

        InformacionNegocioDialog(
            configuracion = configuracion,

            onSave = { nuevaConfiguracion ->

                onConfiguracionChange(nuevaConfiguracion)
                mostrarNegocio = false
            },

            onDismiss = {
                mostrarNegocio = false
            }
        )
    }

    // DIÁLOGO ACERCA DE

    if (mostrarAcercaDe) {

        AlertDialog(
            onDismissRequest = {
                mostrarAcercaDe = false
            },

            icon = {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null
                )
            },

            title = {
                Text("Pastelería Mobile")
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Text("Versión 1.0")

                    HorizontalDivider()

                    Text(
                        "Sistema móvil para la administración " +
                                "de clientes, rellenos, pedidos y " +
                                "entregas de una pastelería."
                    )

                    Text(
                        "Desarrollado con Kotlin y Jetpack Compose."
                    )
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        mostrarAcercaDe = false
                    }
                ) {
                    Text("Aceptar")
                }
            }
        )
    }

    // DIÁLOGO PARA RESTABLECER PREFERENCIAS

    if (mostrarRestablecer) {

        AlertDialog(

            onDismissRequest = {
                mostrarRestablecer = false
            },

            title = {
                Text("Restablecer preferencias")
            },

            text = {
                Text(
                    "¿Deseas recuperar la configuración original? " +
                            "No se eliminarán tus clientes, rellenos ni pedidos."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        onConfiguracionChange(
                            Configuracion()
                        )

                        mostrarRestablecer = false
                    }
                ) {

                    Text(
                        text = "Restablecer",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        mostrarRestablecer = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarCerrarSesion) {
        AlertDialog(
            onDismissRequest = { mostrarCerrarSesion = false },
            title = { Text("¿Cerrar sesión?") },
            text = {
                Text("Volverás al inicio de sesión. Tus clientes, pedidos, rellenos y preferencias permanecerán guardados.")
            },
            confirmButton = {
                TextButton(onClick = {
                    mostrarCerrarSesion = false
                    onLogout()
                }) {
                    Text("Cerrar sesión", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCerrarSesion = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// FORMULARIO DE INFORMACIÓN DEL NEGOCIO

@Composable
private fun InformacionNegocioDialog(
    configuracion: Configuracion,
    onSave: (Configuracion) -> Unit,
    onDismiss: () -> Unit
) {

    var nombre by remember {
        mutableStateOf(configuracion.nombreNegocio)
    }

    var telefono by remember {
        mutableStateOf(configuracion.telefono)
    }

    var direccion by remember {
        mutableStateOf(configuracion.direccion)
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        title = {
            Text("Información del negocio")
        },

        text = {

            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Input(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = "Nombre de la pastelería"
                )

                Input(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = "Teléfono",
                    keyboardType = KeyboardType.Phone
                )

                Input(
                    value = direccion,
                    onValueChange = { direccion = it },
                    label = "Dirección",
                    singleLine = false,
                    minLines = 3
                )
            }
        },

        confirmButton = {

            TextButton(
                enabled = nombre.isNotBlank(),

                onClick = {

                    onSave(
                        configuracion.copy(
                            nombreNegocio = nombre.trim(),
                            telefono = telefono.trim(),
                            direccion = direccion.trim()
                        )
                    )
                }
            ) {
                Text("Guardar")
            }
        },

        dismissButton = {

            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
