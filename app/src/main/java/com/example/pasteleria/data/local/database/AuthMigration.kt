package com.example.pasteleria.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `admin_account` (
                `id` INTEGER NOT NULL,
                `username` TEXT NOT NULL,
                `password_hash` TEXT NOT NULL,
                `password_salt` TEXT NOT NULL,
                `password_hash_iterations` INTEGER NOT NULL DEFAULT 600000,
                `recovery_hash` TEXT NOT NULL,
                `recovery_salt` TEXT NOT NULL,
                `recovery_hash_iterations` INTEGER NOT NULL DEFAULT 600000,
                `pending_recovery_encrypted` TEXT DEFAULT NULL,
                `setup_completed` INTEGER NOT NULL DEFAULT 0,
                `login_failed_attempts` INTEGER NOT NULL DEFAULT 0,
                `login_locked_until` INTEGER NOT NULL DEFAULT 0,
                `recovery_failed_attempts` INTEGER NOT NULL DEFAULT 0,
                `recovery_locked_until` INTEGER NOT NULL DEFAULT 0,
                `session_hash` TEXT DEFAULT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
    }
}
