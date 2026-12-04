
package com.example.pasteleria

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry

import com.example.pasteleria.data.local.database.PasteleriaDatabase
import com.example.pasteleria.data.repository.RoomPasteleriaRepository
import com.example.pasteleria.data.model.Pedido

import kotlinx.coroutines.runBlocking

import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersistenciaTest {

    private val nombreBD =
        "pasteleria_prueba.db"

    private fun abrirBaseDatos(
        context: Context
    ): PasteleriaDatabase {

        return Room.databaseBuilder(
            context,
            PasteleriaDatabase::class.java,
            nombreBD
        ).build()
    }

    @Test
    fun comprobarPersistenciaYCrud() {

        runBlocking {

            val context =
                InstrumentationRegistry
                    .getInstrumentation()
                    .targetContext

            // Limpiar únicamente la BD de pruebas

            context.deleteDatabase(nombreBD)

            var database = abrirBaseDatos(context)

            try {

                var repository =
                    RoomPasteleriaRepository(database)

                // ==========================
                // CREATE
                // ==========================

                val clienteId =
                    repository.registrarCliente(
                        "Cliente de prueba",
                        "7710000000"
                    ).toInt()

                val rellenoId =
                    repository.registrarRelleno(
                        "Chocolate de prueba",
                        "Relleno para prueba"
                    ).toInt()

                val pedidoId =
                    repository.registrarPedido(

                        Pedido(
                            id = 0,
                            clienteId = clienteId,
                            cliente = "Cliente de prueba",
                            numPersonas = 30,
                            rellenoIds = listOf(rellenoId),
                            rellenos = listOf(
                                "Chocolate de prueba"
                            ),
                            fechaEntrega = "10/12/2026",
                            horaEntrega = "15:30",
                            direccion = "Dirección de prueba",
                            costo = 650.0
                        )
                    ).toInt()

                // ==========================
                // CERRAR Y VOLVER A ABRIR
                // ==========================

                database.close()

                database = abrirBaseDatos(context)

                repository =
                    RoomPasteleriaRepository(database)

                // ==========================
                // READ
                // ==========================

                val cliente = requireNotNull(
                    repository.buscarCliente(clienteId)
                )

                val relleno = requireNotNull(
                    repository.buscarRelleno(rellenoId)
                )

                val pedido = requireNotNull(
                    repository.buscarPedido(pedidoId)
                )

                assertEquals(
                    "Cliente de prueba",
                    cliente.nombre
                )

                assertEquals(
                    "Chocolate de prueba",
                    relleno.nombre
                )

                assertEquals(
                    650.0,
                    pedido.costo,
                    0.001
                )

                assertEquals(
                    clienteId,
                    pedido.clienteId
                )

                assertEquals(
                    listOf(rellenoId),
                    pedido.rellenoIds
                )

                // ==========================
                // UPDATE
                // ==========================

                assertTrue(
                    repository.actualizarCliente(
                        cliente.copy(
                            nombre = "Cliente actualizado"
                        )
                    )
                )

                assertTrue(
                    repository.actualizarRelleno(
                        relleno.copy(
                            nombre = "Chocolate actualizado"
                        )
                    )
                )

                repository.actualizarPedido(
                    pedido.copy(
                        costo = 850.0
                    )
                )

                // Comprobar persistencia de edición

                database.close()

                database = abrirBaseDatos(context)

                repository =
                    RoomPasteleriaRepository(database)

                val actualizado = requireNotNull(
                    repository.buscarPedido(pedidoId)
                )

                assertEquals(
                    "Cliente actualizado",
                    actualizado.cliente
                )

                assertEquals(
                    listOf("Chocolate actualizado"),
                    actualizado.rellenos
                )

                assertEquals(
                    850.0,
                    actualizado.costo,
                    0.001
                )

                // ==========================
                // INTEGRIDAD REFERENCIAL
                // ==========================

                assertFalse(
                    repository.eliminarCliente(cliente)
                )

                assertFalse(
                    repository.eliminarRelleno(relleno)
                )

                // ==========================
                // DELETE
                // ==========================

                assertTrue(
                    repository.eliminarPedido(actualizado)
                )

                assertTrue(
                    repository.eliminarCliente(cliente)
                )

                assertTrue(
                    repository.eliminarRelleno(relleno)
                )

                // Comprobar persistencia de eliminación

                database.close()

                database = abrirBaseDatos(context)

                repository =
                    RoomPasteleriaRepository(database)

                assertNull(
                    repository.buscarPedido(pedidoId)
                )

                assertNull(
                    repository.buscarCliente(clienteId)
                )

                assertNull(
                    repository.buscarRelleno(rellenoId)
                )

            } finally {

                database.close()

                context.deleteDatabase(nombreBD)
            }
        }
    }
}
