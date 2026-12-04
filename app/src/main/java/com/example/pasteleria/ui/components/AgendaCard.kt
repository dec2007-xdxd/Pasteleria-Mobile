
package com.example.pasteleria.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pasteleria.data.model.Pedido
import java.util.Locale

@Composable
fun AgendaCard(
    pedido: Pedido,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Hora de entrega

        Text(
            text = pedido.horaEntrega,
            modifier = Modifier.width(48.dp),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        // Línea decorativa

        Box(
            modifier = Modifier
                .width(4.dp)
                .height(100.dp)
                .background(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(8.dp)
                )
        )

        // Información del pedido

        Card(
            onClick = onClick,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Text(
                    text = "Pedido #${pedido.id.toString().padStart(3, '0')}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = pedido.cliente,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "${pedido.numPersonas} personas",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "$" + String.format(
                        Locale.US,
                        "%.2f",
                        pedido.costo
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Ver detalles",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
