
package com.example.pasteleria.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pasteleria.data.model.Relleno

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RellenosSelector(
    rellenos: List<Relleno>,
    rellenosSeleccionados: List<Int>,
    onSelectionChanged: (List<Int>) -> Unit
) {

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        rellenos.forEach { relleno ->

            val seleccionado =
                rellenosSeleccionados.contains(relleno.id)

            FilterChip(
                selected = seleccionado,

                onClick = {

                    val nuevaSeleccion =
                        if (seleccionado) {

                            rellenosSeleccionados.filter {
                                it != relleno.id
                            }

                        } else {

                            rellenosSeleccionados + relleno.id
                        }

                    onSelectionChanged(nuevaSeleccion)
                },

                label = {
                    Text(relleno.nombre)
                },

                leadingIcon = if (seleccionado) {
                    {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    null
                }
            )
        }
    }

    if (rellenos.isEmpty()) {
        Text(
            text = "No hay rellenos registrados.",
            color = MaterialTheme.colorScheme.error
        )
    }
}
