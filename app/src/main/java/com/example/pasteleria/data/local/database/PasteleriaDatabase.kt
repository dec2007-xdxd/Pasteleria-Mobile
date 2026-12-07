
package com.example.pasteleria.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import com.example.pasteleria.data.local.dao.ClienteDao
import com.example.pasteleria.data.local.dao.RellenoDao
import com.example.pasteleria.data.local.dao.PedidoDao
import com.example.pasteleria.data.local.dao.AdminAccountDao

import com.example.pasteleria.data.local.entity.ClienteEntity
import com.example.pasteleria.data.local.entity.RellenoEntity
import com.example.pasteleria.data.local.entity.PedidoEntity
import com.example.pasteleria.data.local.entity.PedidoRellenoEntity
import com.example.pasteleria.data.local.entity.AdminAccountEntity

@Database(
    entities = [
        ClienteEntity::class,
        RellenoEntity::class,
        PedidoEntity::class,
        PedidoRellenoEntity::class,
        AdminAccountEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PasteleriaDatabase : RoomDatabase() {

    abstract fun adminAccountDao(): AdminAccountDao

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
                ).addMigrations(MIGRATION_1_2).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
