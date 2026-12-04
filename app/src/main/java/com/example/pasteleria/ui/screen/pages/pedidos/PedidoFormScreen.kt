
package com.example.pasteleria.ui.screen.pages.pedidos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pasteleria.data.model.Cliente
import com.example.pasteleria.data.model.Relleno
import com.example.pasteleria.data.model.Pedido
import com.example.pasteleria.ui.components.*

@Composable
fun PedidoFormScreen(
    clientes: List<Cliente>,
    rellenos: List<Relleno>,
    pedidoInicial: Pedido? = null,
    onSave: (Pedido) -> Unit,
    onBack: () -> Unit
) {

    // Información del cliente
    var clienteId by remember(pedidoInicial) {
        mutableStateOf(pedidoInicial?.clienteId)
    }

    val clienteSeleccionado = clientes.find {
        it.id == clienteId
    }

    // Información del pastel
    var numPersonas by remember(pedidoInicial) {
        mutableStateOf(
            pedidoInicial?.numPersonas?.toString() ?: ""
        )
    }

    var rellenosSeleccionados by remember(pedidoInicial) {
        mutableStateOf(
            pedidoInicial?.rellenoIds ?: emptyList<Int>()
        )
    }

    // Información de entrega
    var fecha by remember(pedidoInicial) {
        mutableStateOf(
            pedidoInicial?.fechaEntrega ?: ""
        )
    }

    var hora by remember(pedidoInicial) {
        mutableStateOf(
            pedidoInicial?.horaEntrega ?: ""
        )
    }

    var direccion by remember(pedidoInicial) {
        mutableStateOf(
            pedidoInicial?.direccion ?: ""
        )
    }

    var costo by remember(pedidoInicial) {
        mutableStateOf(
            pedidoInicial?.costo?.toString() ?: ""
        )
    }

    val personasValidas = numPersonas.toIntOrNull()

    val costoValido = costo
        .replace(",", ".")
        .toDoubleOrNull()

    val rellenosValidos = rellenos.filter {
        it.id in rellenosSeleccionados
    }

    // Validaciones provisionales
    val formularioValido =
        clienteSeleccionado != null &&
                personasValidas != null &&
                personasValidas > 0 &&
                rellenosValidos.isNotEmpty() &&
                fecha.isNotBlank() &&
                hora.isNotBlank() &&
                direccion.isNotBlank() &&
                costoValido != null &&
                costoValido.isFinite() &&
                costoValido > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = if (pedidoInicial == null)
                "Nuevo pedido"
            else
                "Editar pedido",
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "Completa la información del pedido",
            style = MaterialTheme.typography.bodyMedium
        )

        // SECCIÓN 1: CLIENTE

        Label(text = "Información del cliente")

        ClienteSelector(
            clientes = clientes,
            clienteSeleccionado = clienteSeleccionado,
            onClienteSelected = {
                clienteId = it.id
            }
        )

        HorizontalDivider()

        // SECCIÓN 2: PASTEL

        Label(text = "Información del pastel")

        Input(
            value = numPersonas,
            onValueChange = { numPersonas = it },
            label = "Número de personas",
            keyboardType = KeyboardType.Number
        )

        Text(
            text = "Seleccionar rellenos",
            style = MaterialTheme.typography.bodyMedium
        )

        RellenosSelector(
            rellenos = rellenos,
            rellenosSeleccionados = rellenosSeleccionados,
            onSelectionChanged = {
                rellenosSeleccionados = it
            }
        )

        Text(
            text = "${rellenosValidos.size} rellenos seleccionados",
            style = MaterialTheme.typography.bodySmall
        )

        HorizontalDivider()

        // SECCIÓN 3: ENTREGA

        Label(text = "Información de entrega")

        DateSelector(
            fecha = fecha,
            onDateSelected = {
                fecha = it
            }
        )

        TimeSelector(
            hora = hora,
            onTimeSelected = {
                hora = it
            }
        )

        Input(
            value = direccion,
            onValueChange = { direccion = it },
            label = "Dirección de entrega",
            singleLine = false,
            minLines = 3
        )

        Input(
            value = costo,
            onValueChange = { costo = it },
            label = "Costo del pastel (MXN)",
            keyboardType = KeyboardType.Decimal
        )

        Spacer(modifier = Modifier.height(8.dp))

        // GUARDAR PEDIDO

        PrimaryButton(
            text = if (pedidoInicial == null)
                "Guardar pedido"
            else
                "Actualizar pedido",

            enabled = formularioValido,

            onClick = {

                val cliente = clienteSeleccionado

                if (
                    formularioValido &&
                    cliente != null &&
                    personasValidas != null &&
                    costoValido != null
                ) {

                    val pedido = Pedido(
                        id = pedidoInicial?.id ?: 0,

                        clienteId = cliente.id,
                        cliente = cliente.nombre,

                        numPersonas = personasValidas,

                        rellenoIds = rellenosValidos.map {
                            it.id
                        },

                        rellenos = rellenosValidos.map {
                            it.nombre
                        },

                        fechaEntrega = fecha,
                        horaEntrega = hora,
                        direccion = direccion.trim(),
                        costo = costoValido
                    )

                    onSave(pedido)
                }
            }
        )

        SecondaryButton(
            text = "Cancelar",
            onClick = onBack
        )
    }
}
