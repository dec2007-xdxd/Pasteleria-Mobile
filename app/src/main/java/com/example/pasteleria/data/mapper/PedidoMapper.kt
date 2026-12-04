
package com.example.pasteleria.data.mapper

import com.example.pasteleria.data.model.Pedido
import com.example.pasteleria.data.local.entity.PedidoEntity
import com.example.pasteleria.data.local.relation.PedidoCompleto

// Convertir consulta completa a modelo

fun PedidoCompleto.toModel(): Pedido {

    val rellenosOrdenados = rellenos.sortedBy {
        it.id
    }

    return Pedido(

        id = pedido.id,

        clienteId = pedido.clienteId,

        cliente = cliente.nombre,

        numPersonas = pedido.numPersonas,

        rellenoIds = rellenosOrdenados.map {
            it.id
        },

        rellenos = rellenosOrdenados.map {
            it.nombre
        },

        fechaEntrega = pedido.fechaEntrega,

        horaEntrega = pedido.horaEntrega,

        direccion = pedido.direccion,

        costo = pedido.costo
    )
}

// Convertir modelo a entidad

fun Pedido.toEntity(): PedidoEntity {

    return PedidoEntity(

        id = id,

        clienteId = clienteId,

        numPersonas = numPersonas,

        fechaEntrega = fechaEntrega,

        horaEntrega = horaEntrega,

        direccion = direccion,

        costo = costo
    )
}
