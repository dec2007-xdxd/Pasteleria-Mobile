
package com.example.pasteleria.ui.screen.pages.agenda

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pasteleria.data.model.Pedido
import com.example.pasteleria.ui.components.*
import com.example.pasteleria.ui.screen.pages.pedidos.PedidoDetailScreen
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun AgendaScreen(
    pedidos: List<Pedido>,
    onEditPedido: (Pedido) -> Unit
) {

    val formatoFecha = DateTimeFormatter.ofPattern(
        "dd/MM/yyyy"
    )

    val fechaHoy = LocalDate.now().format(formatoFecha)

    var fechaSeleccionada by rememberSaveable {
        mutableStateOf(fechaHoy)
    }

    var pedidoSeleccionadoId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    val seleccionado = pedidos.find {
        it.id == pedidoSeleccionadoId
    }

    // Filtrar pedidos por fecha y ordenar por hora

    val pedidosDelDia = pedidos.filter {
        it.fechaEntrega == fechaSeleccionada
    }.sortedBy {
        it.horaEntrega
    }

    // Calcular el total de los pedidos

    val totalDelDia = pedidosDelDia.sumOf {
        it.costo
    }

    // Regresar desde los detalles

    BackHandler(enabled = seleccionado != null) {
        pedidoSeleccionadoId = null
    }

    if (seleccionado != null) {

        PedidoDetailScreen(
            pedido = seleccionado,

            onEdit = {
                pedidoSeleccionadoId = null
                onEditPedido(seleccionado)
            },

            onBack = {
                pedidoSeleccionadoId = null
            }
        )

    } else {

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {

                Text(
                    text = "Agenda",
                    style = MaterialTheme.typography.headlineLarge
                )
            }

            item {

                Text(
                    text = "Organiza tus próximas entregas",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // SELECTOR DE FECHA

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.primaryContainer
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Label(text = "Fecha de entrega")

                        DateSelector(
                            fecha = fechaSeleccionada,
                            onDateSelected = {
                                fechaSeleccionada = it
                            }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            // Día anterior

                            OutlinedButton(
                                modifier = Modifier.weight(1f),
                                onClick = {

                                    fechaSeleccionada =
                                        LocalDate.parse(
                                            fechaSeleccionada,
                                            formatoFecha
                                        ).minusDays(1)
                                            .format(formatoFecha)
                                }
                            ) {
                                Text("‹")
                            }

                            // Regresar al día de hoy

                            Button(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    fechaSeleccionada =
                                        LocalDate.now()
                                            .format(formatoFecha)
                                }
                            ) {
                                Text("Hoy")
                            }

                            // Día siguiente

                            OutlinedButton(
                                modifier = Modifier.weight(1f),
                                onClick = {

                                    fechaSeleccionada =
                                        LocalDate.parse(
                                            fechaSeleccionada,
                                            formatoFecha
                                        ).plusDays(1)
                                            .format(formatoFecha)
                                }
                            ) {
                                Text("›")
                            }
                        }
                    }
                }
            }

            // RESUMEN DEL DÍA

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    ResumenCard(
                        titulo = "Entregas",
                        valor = pedidosDelDia.size
                            .toString()
                            .padStart(2, '0'),
                        icono = Icons.Default.List,
                        modifier = Modifier.weight(1f)
                    )

                    ResumenCard(
                        titulo = "Total del día",
                        valor = "$" + String.format(
                            Locale.US,
                            "%,.2f",
                            totalDelDia
                        ),
                        icono = Icons.Default.Check,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Label(text = "Entregas programadas")
            }

            // COMPROBAR SI HAY PEDIDOS

            if (pedidosDelDia.isEmpty()) {

                item {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )

                            Text(
                                text = "Sin entregas programadas",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "Selecciona otra fecha",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

            } else {

                // MOSTRAR ENTREGAS

                items(
                    items = pedidosDelDia,
                    key = { it.id }
                ) { pedido ->

                    AgendaCard(
                        pedido = pedido,
                        onClick = {
                            pedidoSeleccionadoId = pedido.id
                        }
                    )
                }
            }
        }
    }
}
