
package com.example.pasteleria.ui.screen.pages.clientes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pasteleria.ui.components.*

@Composable
fun ClienteFormScreen(
    nombreInicial: String = "",
    telefonoInicial: String = "",
    isEditing: Boolean = false,
    onSave: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var nombre by remember {
        mutableStateOf(nombreInicial)
    }

    var telefono by remember {
        mutableStateOf(telefonoInicial)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isEditing)
                "Editar cliente"
            else
                "Nuevo cliente",
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "Completa la información del cliente",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Label(text = "Información personal")

        Input(
            value = nombre,
            onValueChange = { nombre = it },
            label = "Nombre completo"
        )

        Input(
            value = telefono,
            onValueChange = { telefono = it },
            label = "Teléfono",
            keyboardType = KeyboardType.Phone
        )

        Spacer(modifier = Modifier.height(16.dp))

        PrimaryButton(
            text = "Guardar cliente",
            enabled = nombre.isNotBlank() &&
                    telefono.isNotBlank(),
            onClick = {
                onSave(
                    nombre.trim(),
                    telefono.trim()
                )
            }
        )

        SecondaryButton(
            text = "Cancelar",
            onClick = onBack
        )
    }
}
