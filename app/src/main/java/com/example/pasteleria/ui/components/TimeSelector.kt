
package com.example.pasteleria.ui.components

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import java.util.Calendar
import java.util.Locale

@Composable
fun TimeSelector(
    hora: String,
    onTimeSelected: (String) -> Unit
) {
    val context = LocalContext.current

    OutlinedButton(
        modifier = Modifier.fillMaxWidth(),
        onClick = {

            val calendar = Calendar.getInstance()

            val partes = hora.split(":")

            val hour = partes.getOrNull(0)?.toIntOrNull()
                ?: calendar.get(Calendar.HOUR_OF_DAY)

            val minute = partes.getOrNull(1)?.toIntOrNull()
                ?: calendar.get(Calendar.MINUTE)

            TimePickerDialog(
                context,
                { _, hourSelected, minuteSelected ->

                    val horaSeleccionada = String.format(
                        Locale.US,
                        "%02d:%02d",
                        hourSelected,
                        minuteSelected
                    )

                    onTimeSelected(horaSeleccionada)
                },
                hour,
                minute,
                true
            ).show()
        }
    ) {
        Text(
            text = if (hora.isBlank())
                "Seleccionar hora"
            else
                hora
        )
    }
}
