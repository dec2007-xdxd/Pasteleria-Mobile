package com.example.pasteleria

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.pasteleria.data.local.database.MIGRATION_1_2
import com.example.pasteleria.data.local.database.PasteleriaDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthMigrationTest {
    @Test
    fun migrationAddsAuthTableAndKeepsExistingBusinessRows() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "auth_migration_test.db"
        context.deleteDatabase(databaseName)

        val oldDb = context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null)
        try {
            oldDb.execSQL("CREATE TABLE IF NOT EXISTS clientes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT NOT NULL, telefono TEXT NOT NULL)")
            oldDb.execSQL("CREATE TABLE IF NOT EXISTS rellenos (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT NOT NULL, descripcion TEXT NOT NULL)")
            oldDb.execSQL("CREATE TABLE IF NOT EXISTS pedidos (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, clienteId INTEGER NOT NULL, numPersonas INTEGER NOT NULL, fechaEntrega TEXT NOT NULL, horaEntrega TEXT NOT NULL, direccion TEXT NOT NULL, costo REAL NOT NULL, FOREIGN KEY(clienteId) REFERENCES clientes(id) ON UPDATE NO ACTION ON DELETE RESTRICT)")
            oldDb.execSQL("CREATE INDEX IF NOT EXISTS index_pedidos_clienteId ON pedidos(clienteId)")
            oldDb.execSQL("CREATE INDEX IF NOT EXISTS index_pedidos_fechaEntrega ON pedidos(fechaEntrega)")
            oldDb.execSQL("CREATE TABLE IF NOT EXISTS pedido_rellenos (pedidoId INTEGER NOT NULL, rellenoId INTEGER NOT NULL, PRIMARY KEY(pedidoId, rellenoId), FOREIGN KEY(pedidoId) REFERENCES pedidos(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(rellenoId) REFERENCES rellenos(id) ON UPDATE NO ACTION ON DELETE RESTRICT)")
            oldDb.execSQL("CREATE INDEX IF NOT EXISTS index_pedido_rellenos_rellenoId ON pedido_rellenos(rellenoId)")
            oldDb.execSQL("INSERT INTO clientes (id, nombre, telefono) VALUES (7, 'Registro conservado', '7710000000')")
            oldDb.execSQL("INSERT INTO rellenos (id, nombre, descripcion) VALUES (8, 'Vainilla', 'Relleno de prueba')")
            oldDb.execSQL("INSERT INTO pedidos (id, clienteId, numPersonas, fechaEntrega, horaEntrega, direccion, costo) VALUES (9, 7, 12, '2026-12-08', '12:00', 'Dirección de prueba', 350.00)")
            oldDb.execSQL("INSERT INTO pedido_rellenos (pedidoId, rellenoId) VALUES (9, 8)")
            oldDb.version = 1
        } finally {
            oldDb.close()
        }

        val database = Room.databaseBuilder(context, PasteleriaDatabase::class.java, databaseName)
            .addMigrations(MIGRATION_1_2)
            .build()

        try {
            val migrated = database.openHelper.writableDatabase
            migrated.query("SELECT nombre FROM clientes WHERE id = 7").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("Registro conservado", cursor.getString(0))
            }
            migrated.query(
                """
                SELECT c.nombre, r.nombre, p.numPersonas
                FROM pedidos p
                JOIN clientes c ON c.id = p.clienteId
                JOIN pedido_rellenos pr ON pr.pedidoId = p.id
                JOIN rellenos r ON r.id = pr.rellenoId
                WHERE p.id = 9
                """.trimIndent()
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("Registro conservado", cursor.getString(0))
                assertEquals("Vainilla", cursor.getString(1))
                assertEquals(12, cursor.getInt(2))
            }
            migrated.query("SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'admin_account'").use { cursor ->
                assertTrue(cursor.moveToFirst())
            }
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }
}
