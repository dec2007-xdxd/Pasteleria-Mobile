
package com.example.pasteleria.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import androidx.room.Junction

import com.example.pasteleria.data.local.entity.ClienteEntity
import com.example.pasteleria.data.local.entity.PedidoEntity
import com.example.pasteleria.data.local.entity.RellenoEntity
import com.example.pasteleria.data.local.entity.PedidoRellenoEntity

data class PedidoCompleto(

    @Embedded
    val pedido: PedidoEntity,

    @Relation(
        parentColumn = "clienteId",
        entityColumn = "id"
    )
    val cliente: ClienteEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",

        associateBy = Junction(
            value = PedidoRellenoEntity::class,
            parentColumn = "pedidoId",
            entityColumn = "rellenoId"
        )
    )
    val rellenos: List<RellenoEntity>
)
