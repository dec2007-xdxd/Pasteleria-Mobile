
package com.example.pasteleria.ui.screen.pages.pedidos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pasteleria.data.model.Pedido
import com.example.pasteleria.ui.components.*
import java.util.Locale

@Composable
fun PedidoDetailScreen(
    pedido: Pedido,
    onEdit: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Detalles del pedido",
            style = MaterialTheme.typography.headlineLarge
        )

        Card(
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
                    text = "Pedido #${pedido.id.toString().padStart(3, '0')}",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "$" + String.format(
                        Locale.US,
                        "%.2f",
                        pedido.costo
                    ),
                    style = MaterialTheme.typography.headlineLarge
                )

                Text("Costo total del pedido")
            }
        }

        Label(text = "Información del cliente")

        DetallePedido(
            titulo = "Cliente",
            valor = pedido.cliente
        )

        Label(text = "Información del pastel")

        DetallePedido(
            titulo = "Número de personas",
            valor = pedido.numPersonas.toString()
        )

        DetallePedido(
            titulo = "Rellenos",
            valor = pedido.rellenos.joinToString(", ")
        )

        Label(text = "Información de entrega")

        DetallePedido(
            titulo = "Fecha de entrega",
            valor = pedido.fechaEntrega
        )

        DetallePedido(
            titulo = "Hora de entrega",
            valor = pedido.horaEntrega
        )

        DetallePedido(
            titulo = "Dirección de entrega",
            valor = pedido.direccion
        )

        Spacer(modifier = Modifier.height(8.dp))

        PrimaryButton(
            text = "Editar pedido",
            onClick = onEdit
        )

        SecondaryButton(
            text = "Regresar",
            onClick = onBack
        )
    }
}

@Composable
private fun DetallePedido(
    titulo: String,
    valor: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = titulo,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = valor,
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        HorizontalDivider()
    }
}
