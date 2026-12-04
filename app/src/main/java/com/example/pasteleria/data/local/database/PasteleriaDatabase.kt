
package com.example.pasteleria.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import com.example.pasteleria.data.local.dao.ClienteDao
import com.example.pasteleria.data.local.dao.RellenoDao
import com.example.pasteleria.data.local.dao.PedidoDao

import com.example.pasteleria.data.local.entity.ClienteEntity
import com.example.pasteleria.data.local.entity.RellenoEntity
import com.example.pasteleria.data.local.entity.PedidoEntity
import com.example.pasteleria.data.local.entity.PedidoRellenoEntity

@Database(
    entities = [
        ClienteEntity::class,
        RellenoEntity::class,
        PedidoEntity::class,
        PedidoRellenoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PasteleriaDatabase : RoomDatabase() {

    abstract fun clienteDao(): ClienteDao

    abstract fun rellenoDao(): RellenoDao

    abstract fun pedidoDao(): PedidoDao

    companion object {

        @Volatile
        private var INSTANCE: PasteleriaDatabase? = null

        fun obtenerInstancia(
            context: Context
        ): PasteleriaDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PasteleriaDatabase::class.java,
                    "pasteleria.db"
                ).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
