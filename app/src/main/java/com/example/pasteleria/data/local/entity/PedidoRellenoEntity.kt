
package com.example.pasteleria.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "pedido_rellenos",

    primaryKeys = [
        "pedidoId",
        "rellenoId"
    ],

    foreignKeys = [

        ForeignKey(
            entity = PedidoEntity::class,
            parentColumns = ["id"],
            childColumns = ["pedidoId"],
            onDelete = ForeignKey.CASCADE
        ),

        ForeignKey(
            entity = RellenoEntity::class,
            parentColumns = ["id"],
            childColumns = ["rellenoId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],

    indices = [
        Index(value = ["rellenoId"])
    ]
)
data class PedidoRellenoEntity(

    val pedidoId: Int,

    val rellenoId: Int
)
