package com.example.pasteleria.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "admin_account")
data class AdminAccountEntity(
    @PrimaryKey val id: Int = 1,
    @ColumnInfo(name = "username") val username: String,
    @ColumnInfo(name = "password_hash") val passwordHash: String,
    @ColumnInfo(name = "password_salt") val passwordSalt: String,
    @ColumnInfo(name = "password_hash_iterations", defaultValue = "600000")
    val passwordHashIterations: Int = 600_000,
    @ColumnInfo(name = "recovery_hash") val recoveryHash: String,
    @ColumnInfo(name = "recovery_salt") val recoverySalt: String,
    @ColumnInfo(name = "recovery_hash_iterations", defaultValue = "600000")
    val recoveryHashIterations: Int = 600_000,
    @ColumnInfo(name = "pending_recovery_encrypted", defaultValue = "NULL")
    val pendingRecoveryEncrypted: String? = null,
    @ColumnInfo(name = "setup_completed", defaultValue = "0")
    val setupCompleted: Boolean = false,
    @ColumnInfo(name = "login_failed_attempts", defaultValue = "0")
    val loginFailedAttempts: Int = 0,
    @ColumnInfo(name = "login_locked_until", defaultValue = "0")
    val loginLockedUntil: Long = 0,
    @ColumnInfo(name = "recovery_failed_attempts", defaultValue = "0")
    val recoveryFailedAttempts: Int = 0,
    @ColumnInfo(name = "recovery_locked_until", defaultValue = "0")
    val recoveryLockedUntil: Long = 0,
    @ColumnInfo(name = "session_hash", defaultValue = "NULL")
    val sessionHash: String? = null
)
