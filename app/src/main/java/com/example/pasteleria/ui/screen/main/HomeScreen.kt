
package com.example.pasteleria.ui.screen.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pasteleria.ui.components.*

@Composable
fun HomeScreen(
    pedidosHoy: Int,
    nombreNegocio: String,
    onNavigate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = nombreNegocio,
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "Panel de administración",
            style = MaterialTheme.typography.bodyMedium
        )

        // TARJETA DE PEDIDOS DEL DÍA

        Card(
            onClick = {
                onNavigate("agenda")
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primaryContainer
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "Pedidos de hoy",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = pedidosHoy
                            .toString()
                            .padStart(2, '0'),
                        style = MaterialTheme.typography.headlineLarge
                    )

                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = "Consulta tus próximas entregas",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Label(text = "Administrar")

        // PRIMERA FILA

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            MenuCard(
                title = "Clientes",
                icon = Icons.Default.Person,
                onClick = { onNavigate("clientes") },
                modifier = Modifier.weight(1f)
            )

            MenuCard(
                title = "Pedidos",
                icon = Icons.Default.List,
                onClick = { onNavigate("pedidos") },
                modifier = Modifier.weight(1f)
            )
        }

        // SEGUNDA FILA

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            MenuCard(
                title = "Rellenos",
                icon = Icons.Default.Favorite,
                onClick = { onNavigate("rellenos") },
                modifier = Modifier.weight(1f)
            )

            MenuCard(
                title = "Agenda",
                icon = Icons.Default.DateRange,
                onClick = { onNavigate("agenda") },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        PrimaryButton(
            text = "+ Nuevo pedido",
            onClick = {
                onNavigate("nuevo_pedido")
            }
        )
    }
}
