
package com.example.pasteleria.data.mapper

import com.example.pasteleria.data.model.Cliente
import com.example.pasteleria.data.local.entity.ClienteEntity

// Convertir entidad a modelo

fun ClienteEntity.toModel(): Cliente {

    return Cliente(
        id = id,
        nombre = nombre,
        telefono = telefono
    )
}

// Convertir modelo a entidad

fun Cliente.toEntity(): ClienteEntity {

    return ClienteEntity(
        id = id,
        nombre = nombre,
        telefono = telefono
    )
}
