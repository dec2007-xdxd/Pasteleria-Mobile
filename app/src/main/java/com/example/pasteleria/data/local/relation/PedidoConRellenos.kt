
package com.example.pasteleria.data.local.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

import com.example.pasteleria.data.local.entity.PedidoEntity
import com.example.pasteleria.data.local.entity.RellenoEntity
import com.example.pasteleria.data.local.entity.PedidoRellenoEntity

data class PedidoConRellenos(

    @Embedded
    val pedido: PedidoEntity,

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
