
package com.example.pasteleria.data.local

import android.content.Context
import com.example.pasteleria.data.model.Configuracion

class PreferenciasManager(context: Context) {

    private val preferencias = context.getSharedPreferences(
        "pasteleria_preferencias",
        Context.MODE_PRIVATE
    )

    fun obtenerConfiguracion(): Configuracion {

        return Configuracion(
            nombreNegocio = preferencias.getString(
                "nombre_negocio",
                "Pastelería"
            ) ?: "Pastelería",

            telefono = preferencias.getString(
                "telefono",
                ""
            ) ?: "",

            direccion = preferencias.getString(
                "direccion",
                ""
            ) ?: "",

            modoOscuro = preferencias.getBoolean(
                "modo_oscuro",
                false
            )
        )
    }

    fun guardarConfiguracion(configuracion: Configuracion) {

        preferencias.edit()
            .putString(
                "nombre_negocio",
                configuracion.nombreNegocio
            )
            .putString(
                "telefono",
                configuracion.telefono
            )
            .putString(
                "direccion",
                configuracion.direccion
            )
            .putBoolean(
                "modo_oscuro",
                configuracion.modoOscuro
            )
            .apply()
    }
}
