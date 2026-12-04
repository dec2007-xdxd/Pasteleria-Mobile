
package com.example.pasteleria.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.pasteleria.data.model.Cliente

@Composable
fun ClienteSelector(
    clientes: List<Cliente>,
    clienteSeleccionado: Cliente?,
    onClienteSelected: (Cliente) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = clientes.isNotEmpty(),
            onClick = {
                expanded = true
            }
        ) {

            Text(
                text = clienteSeleccionado?.nombre
                    ?: "Seleccionar cliente",
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {

            clientes.forEach { cliente ->

                DropdownMenuItem(
                    text = {
                        Column {
                            Text(cliente.nombre)

                            Text(
                                text = cliente.telefono,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    },
                    onClick = {
                        onClienteSelected(cliente)
                        expanded = false
                    }
                )
            }
        }
    }

    if (clientes.isEmpty()) {
        Text(
            text = "Primero debes registrar un cliente.",
            color = MaterialTheme.colorScheme.error
        )
    }
}
