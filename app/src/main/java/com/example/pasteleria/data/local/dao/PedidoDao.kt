
package com.example.pasteleria.data.local.dao

import androidx.room.*

import com.example.pasteleria.data.local.entity.PedidoEntity
import com.example.pasteleria.data.local.entity.PedidoRellenoEntity
import com.example.pasteleria.data.local.relation.PedidoCompleto

import kotlinx.coroutines.flow.Flow

@Dao
abstract class PedidoDao {

    // ==================================
    // CONSULTAS
    // ==================================

    @Transaction
    @Query("SELECT * FROM pedidos ORDER BY id DESC")
    abstract fun obtenerTodos(): Flow<List<PedidoCompleto>>

    @Transaction
    @Query("SELECT * FROM pedidos WHERE id = :id")
    abstract suspend fun obtenerPorId(
        id: Int
    ): PedidoCompleto?

    @Transaction
    @Query(
        "SELECT * FROM pedidos " +
                "WHERE fechaEntrega = :fecha " +
                "ORDER BY horaEntrega ASC"
    )
    abstract fun obtenerPorFecha(
        fecha: String
    ): Flow<List<PedidoCompleto>>

    @Query(
        "SELECT COUNT(*) FROM pedidos " +
                "WHERE fechaEntrega = :fecha"
    )
    abstract fun contarPorFecha(
        fecha: String
    ): Flow<Int>

    @Query(
        "SELECT COALESCE(SUM(costo), 0.0) " +
                "FROM pedidos WHERE fechaEntrega = :fecha"
    )
    abstract fun obtenerTotalPorFecha(
        fecha: String
    ): Flow<Double>

    // ==================================
    // OPERACIONES INTERNAS
    // ==================================

    @Insert
    protected abstract suspend fun insertar(
        pedido: PedidoEntity
    ): Long

    @Insert
    protected abstract suspend fun insertarRellenos(
        relaciones: List<PedidoRellenoEntity>
    )

    @Update
    protected abstract suspend fun actualizar(
        pedido: PedidoEntity
    ): Int

    @Query(
        "DELETE FROM pedido_rellenos " +
                "WHERE pedidoId = :pedidoId"
    )
    protected abstract suspend fun eliminarRelaciones(
        pedidoId: Int
    )

    // ==================================
    // REGISTRAR PEDIDO COMPLETO
    // ==================================

    @Transaction
    open suspend fun registrarPedido(
        pedido: PedidoEntity,
        rellenoIds: List<Int>
    ): Long {

        require(rellenoIds.isNotEmpty()) {
            "Debes seleccionar al menos un relleno"
        }

        // Insertar el pedido

        val pedidoId = insertar(
            pedido.copy(id = 0)
        )

        // Crear las relaciones

        val relaciones = rellenoIds.distinct().map {
                rellenoId ->

            PedidoRellenoEntity(
                pedidoId = pedidoId.toInt(),
                rellenoId = rellenoId
            )
        }

        // Guardar las relaciones

        insertarRellenos(relaciones)

        return pedidoId
    }

    // ==================================
    // ACTUALIZAR PEDIDO COMPLETO
    // ==================================

    @Transaction
    open suspend fun actualizarPedido(
        pedido: PedidoEntity,
        rellenoIds: List<Int>
    ) {

        require(rellenoIds.isNotEmpty()) {
            "Debes seleccionar al menos un relleno"
        }

        // Actualizar datos del pedido

        val filasActualizadas = actualizar(pedido)

        check(filasActualizadas == 1) {
            "El pedido no existe"
        }

        // Eliminar relaciones anteriores

        eliminarRelaciones(pedido.id)

        // Crear las nuevas relaciones

        val relaciones = rellenoIds.distinct().map {
                rellenoId ->

            PedidoRellenoEntity(
                pedidoId = pedido.id,
                rellenoId = rellenoId
            )
        }

        // Guardar los nuevos rellenos

        insertarRellenos(relaciones)
    }

    // ==================================
    // ELIMINAR PEDIDO
    // ==================================

    @Query("DELETE FROM pedidos WHERE id = :id")
    abstract suspend fun eliminarPedido(id: Int): Int
}
