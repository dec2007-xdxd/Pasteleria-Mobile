
package com.example.pasteleria.data.local.dao

import androidx.room.*
import com.example.pasteleria.data.local.entity.ClienteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {

    // CREATE

    @Insert
    suspend fun insertar(cliente: ClienteEntity): Long

    // READ

    @Query("SELECT * FROM clientes ORDER BY nombre ASC")
    fun obtenerTodos(): Flow<List<ClienteEntity>>

    @Query("SELECT * FROM clientes WHERE id = :id")
    suspend fun obtenerPorId(id: Int): ClienteEntity?

    // UPDATE

    @Update
    suspend fun actualizar(cliente: ClienteEntity): Int

    // DELETE

    @Delete
    suspend fun eliminar(cliente: ClienteEntity): Int

    // COMPROBAR SI TIENE PEDIDOS ASOCIADOS

    @Query("SELECT COUNT(*) FROM pedidos WHERE clienteId = :id")
    suspend fun contarPedidosAsociados(id: Int): Int
}
