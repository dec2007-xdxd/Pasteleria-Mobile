
package com.example.pasteleria.data.local.dao

import androidx.room.*
import com.example.pasteleria.data.local.entity.RellenoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RellenoDao {

    // CREATE

    @Insert
    suspend fun insertar(relleno: RellenoEntity): Long

    // READ

    @Query("SELECT * FROM rellenos ORDER BY nombre ASC")
    fun obtenerTodos(): Flow<List<RellenoEntity>>

    @Query("SELECT * FROM rellenos WHERE id = :id")
    suspend fun obtenerPorId(id: Int): RellenoEntity?

    // UPDATE

    @Update
    suspend fun actualizar(relleno: RellenoEntity): Int

    // DELETE

    @Delete
    suspend fun eliminar(relleno: RellenoEntity): Int

    // COMPROBAR SI ESTA ASOCIADO A PEDIDOS

    @Query(
        "SELECT COUNT(*) FROM pedido_rellenos " +
                "WHERE rellenoId = :id"
    )
    suspend fun contarPedidosAsociados(id: Int): Int
}
