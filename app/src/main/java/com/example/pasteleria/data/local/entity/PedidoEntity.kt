
package com.example.pasteleria.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "pedidos",

    foreignKeys = [
        ForeignKey(
            entity = ClienteEntity::class,
            parentColumns = ["id"],
            childColumns = ["clienteId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],

    indices = [
        Index(value = ["clienteId"]),
        Index(value = ["fechaEntrega"])
    ]
)
data class PedidoEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val clienteId: Int,

    val numPersonas: Int,

    val fechaEntrega: String,

    val horaEntrega: String,

    val direccion: String,

    val costo: Double
)
