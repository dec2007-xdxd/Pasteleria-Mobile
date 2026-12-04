
package com.example.pasteleria.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import java.util.Calendar
import java.util.Locale

@Composable
fun DateSelector(
    fecha: String,
    onDateSelected: (String) -> Unit
) {
    val context = LocalContext.current

    OutlinedButton(
        modifier = Modifier.fillMaxWidth(),
        onClick = {

            val calendar = Calendar.getInstance()

            val partes = fecha.split("/")

            if (partes.size == 3) {
                calendar.set(
                    partes[2].toInt(),
                    partes[1].toInt() - 1,
                    partes[0].toInt()
                )
            }

            DatePickerDialog(
                context,
                { _, year, month, day ->

                    val fechaSeleccionada = String.format(
                        Locale.US,
                        "%02d/%02d/%04d",
                        day,
                        month + 1,
                        year
                    )

                    onDateSelected(fechaSeleccionada)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    ) {
        Icon(
            imageVector = Icons.Default.DateRange,
            contentDescription = null
        )

        Text(
            text = if (fecha.isBlank())
                "Seleccionar fecha"
            else
                fecha
        )
    }
}
