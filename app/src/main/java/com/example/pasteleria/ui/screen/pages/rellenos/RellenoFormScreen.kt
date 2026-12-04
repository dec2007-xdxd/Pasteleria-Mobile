
package com.example.pasteleria.ui.screen.pages.rellenos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pasteleria.ui.components.*

@Composable
fun RellenoFormScreen(
    nombreInicial: String = "",
    descripcionInicial: String = "",
    isEditing: Boolean = false,
    onSave: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var nombre by remember {
        mutableStateOf(nombreInicial)
    }

    var descripcion by remember {
        mutableStateOf(descripcionInicial)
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
                "Editar relleno"
            else
                "Nuevo relleno",
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "Completa la información del relleno",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Label(text = "Información del relleno")

        Input(
            value = nombre,
            onValueChange = { nombre = it },
            label = "Nombre del relleno"
        )

        Input(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = "Descripción",
            singleLine = false,
            minLines = 4
        )

        Spacer(modifier = Modifier.height(16.dp))

        PrimaryButton(
            text = "Guardar relleno",
            enabled = nombre.isNotBlank() &&
                    descripcion.isNotBlank(),
            onClick = {
                onSave(
                    nombre.trim(),
                    descripcion.trim()
                )
            }
        )

        SecondaryButton(
            text = "Cancelar",
            onClick = onBack
        )
    }
}
