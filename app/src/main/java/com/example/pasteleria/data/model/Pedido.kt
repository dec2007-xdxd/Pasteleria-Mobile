
package com.example.pasteleria.data.model

data class Pedido(
    val id: Int,
    val clienteId: Int,
    val cliente: String,
    val numPersonas: Int,
    val rellenoIds: List<Int>,
    val rellenos: List<String>,
    val fechaEntrega: String,
    val horaEntrega: String,
    val direccion: String,
    val costo: Double
)
