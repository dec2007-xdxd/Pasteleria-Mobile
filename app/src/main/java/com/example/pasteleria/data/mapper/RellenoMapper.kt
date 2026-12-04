
package com.example.pasteleria.data.mapper

import com.example.pasteleria.data.model.Relleno
import com.example.pasteleria.data.local.entity.RellenoEntity

// Convertir entidad a modelo

fun RellenoEntity.toModel(): Relleno {

    return Relleno(
        id = id,
        nombre = nombre,
        descripcion = descripcion
    )
}

// Convertir modelo a entidad

fun Relleno.toEntity(): RellenoEntity {

    return RellenoEntity(
        id = id,
        nombre = nombre,
        descripcion = descripcion
    )
}
