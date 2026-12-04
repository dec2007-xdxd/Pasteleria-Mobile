
package com.example.pasteleria.data.repository

import androidx.room.withTransaction

import com.example.pasteleria.data.local.database.PasteleriaDatabase
import com.example.pasteleria.data.local.entity.ClienteEntity
import com.example.pasteleria.data.local.entity.RellenoEntity

import com.example.pasteleria.data.model.Cliente
import com.example.pasteleria.data.model.Relleno
import com.example.pasteleria.data.model.Pedido

import com.example.pasteleria.data.mapper.toModel
import com.example.pasteleria.data.mapper.toEntity

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomPasteleriaRepository(
    private val database: PasteleriaDatabase
) {

    private val clienteDao = database.clienteDao()

    private val rellenoDao = database.rellenoDao()

    private val pedidoDao = database.pedidoDao()

    // ==================================
    // FLUJOS OBSERVABLES
    // ==================================

    val clientes: Flow<List<Cliente>> =
        clienteDao.obtenerTodos().map { entidades ->

            entidades.map {
                it.toModel()
            }
        }

    val rellenos: Flow<List<Relleno>> =
        rellenoDao.obtenerTodos().map { entidades ->

            entidades.map {
                it.toModel()
            }
        }

    val pedidos: Flow<List<Pedido>> =
        pedidoDao.obtenerTodos().map { entidades ->

            entidades.map {
                it.toModel()
            }
        }

    // ==================================
    // OPERACIONES DE CLIENTES
    // ==================================

    suspend fun registrarCliente(
        nombre: String,
        telefono: String
    ): Long {

        require(nombre.isNotBlank()) {
            "El nombre es obligatorio"
        }

        require(telefono.isNotBlank()) {
            "El teléfono es obligatorio"
        }

        return clienteDao.insertar(

            ClienteEntity(
                nombre = nombre.trim(),
                telefono = telefono.trim()
            )
        )
    }

    suspend fun actualizarCliente(
        cliente: Cliente
    ): Boolean {

        require(cliente.nombre.isNotBlank()) {
            "El nombre es obligatorio"
        }

        require(cliente.telefono.isNotBlank()) {
            "El teléfono es obligatorio"
        }

        val clienteValidado = cliente.copy(
            nombre = cliente.nombre.trim(),
            telefono = cliente.telefono.trim()
        )

        return clienteDao.actualizar(
            clienteValidado.toEntity()
        ) > 0
    }

    suspend fun eliminarCliente(
        cliente: Cliente
    ): Boolean {

        return database.withTransaction {

            val tienePedidos =
                clienteDao.contarPedidosAsociados(
                    cliente.id
                ) > 0

            if (tienePedidos) {

                false

            } else {

                clienteDao.eliminar(
                    cliente.toEntity()
                ) > 0
            }
        }
    }

    suspend fun buscarCliente(id: Int): Cliente? {

        return clienteDao.obtenerPorId(id)
            ?.toModel()
    }

    // ==================================
    // OPERACIONES DE RELLENOS
    // ==================================

    suspend fun registrarRelleno(
        nombre: String,
        descripcion: String
    ): Long {

        require(nombre.isNotBlank()) {
            "El nombre es obligatorio"
        }

        require(descripcion.isNotBlank()) {
            "La descripción es obligatoria"
        }

        return rellenoDao.insertar(

            RellenoEntity(
                nombre = nombre.trim(),
                descripcion = descripcion.trim()
            )
        )
    }

    suspend fun actualizarRelleno(
        relleno: Relleno
    ): Boolean {

        require(relleno.nombre.isNotBlank()) {
            "El nombre es obligatorio"
        }

        require(relleno.descripcion.isNotBlank()) {
            "La descripción es obligatoria"
        }

        val rellenoValidado = relleno.copy(
            nombre = relleno.nombre.trim(),
            descripcion = relleno.descripcion.trim()
        )

        return rellenoDao.actualizar(
            rellenoValidado.toEntity()
        ) > 0
    }

    suspend fun eliminarRelleno(
        relleno: Relleno
    ): Boolean {

        return database.withTransaction {

            val tienePedidos =
                rellenoDao.contarPedidosAsociados(
                    relleno.id
                ) > 0

            if (tienePedidos) {

                false

            } else {

                rellenoDao.eliminar(
                    relleno.toEntity()
                ) > 0
            }
        }
    }

    suspend fun buscarRelleno(id: Int): Relleno? {

        return rellenoDao.obtenerPorId(id)
            ?.toModel()
    }

    // ==================================
    // OPERACIONES DE PEDIDOS
    // ==================================

    suspend fun registrarPedido(
        pedido: Pedido
    ): Long {

        validarPedido(pedido)

        return pedidoDao.registrarPedido(
            pedido = pedido.toEntity(),
            rellenoIds = pedido.rellenoIds
        )
    }

    suspend fun actualizarPedido(
        pedido: Pedido
    ) {

        validarPedido(pedido)

        pedidoDao.actualizarPedido(
            pedido = pedido.toEntity(),
            rellenoIds = pedido.rellenoIds
        )
    }

    suspend fun eliminarPedido(
        pedido: Pedido
    ): Boolean {

        return pedidoDao.eliminarPedido(
            pedido.id
        ) > 0
    }

    suspend fun buscarPedido(
        id: Int
    ): Pedido? {

        return pedidoDao.obtenerPorId(id)
            ?.toModel()
    }

    // ==================================
    // CONSULTAS PARA LA AGENDA
    // ==================================

    fun obtenerPedidosPorFecha(
        fecha: String
    ): Flow<List<Pedido>> {

        return pedidoDao.obtenerPorFecha(
            fecha
        ).map { entidades ->

            entidades.map {
                it.toModel()
            }
        }
    }

    fun contarPedidosPorFecha(
        fecha: String
    ): Flow<Int> {

        return pedidoDao.contarPorFecha(fecha)
    }

    fun obtenerTotalPorFecha(
        fecha: String
    ): Flow<Double> {

        return pedidoDao.obtenerTotalPorFecha(fecha)
    }

    // ==================================
    // VALIDACIONES
    // ==================================

    private fun validarPedido(
        pedido: Pedido
    ) {

        require(pedido.clienteId > 0) {
            "Debes seleccionar un cliente"
        }

        require(pedido.numPersonas > 0) {
            "El número de personas debe ser mayor a cero"
        }

        require(pedido.rellenoIds.isNotEmpty()) {
            "Debes seleccionar al menos un relleno"
        }

        require(pedido.fechaEntrega.isNotBlank()) {
            "Debes seleccionar una fecha"
        }

        require(pedido.horaEntrega.isNotBlank()) {
            "Debes seleccionar una hora"
        }

        require(pedido.direccion.isNotBlank()) {
            "La dirección es obligatoria"
        }

        require(
            pedido.costo.isFinite() &&
                    pedido.costo > 0
        ) {
            "El costo debe ser válido y mayor a cero"
        }
    }
}
