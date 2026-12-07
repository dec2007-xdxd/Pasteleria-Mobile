package com.example.pasteleria.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.pasteleria.data.local.entity.AdminAccountEntity

@Dao
interface AdminAccountDao {
    @Query("SELECT * FROM admin_account WHERE id = 1 LIMIT 1")
    suspend fun getAccount(): AdminAccountEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfMissing(account: AdminAccountEntity): Long

    @Query("UPDATE admin_account SET setup_completed = 1, pending_recovery_encrypted = NULL WHERE id = 1")
    suspend fun finishSetup(): Int

    @Query("UPDATE admin_account SET login_failed_attempts = 0, login_locked_until = 0 WHERE id = 1")
    suspend fun resetLoginFailures(): Int

    @Query("""
        UPDATE admin_account
        SET login_failed_attempts = CASE WHEN login_locked_until > :now THEN login_failed_attempts ELSE (login_failed_attempts % :maxAttempts) + 1 END,
            login_locked_until = CASE
                WHEN login_locked_until > :now THEN login_locked_until
                WHEN (login_failed_attempts % :maxAttempts) + 1 >= :maxAttempts THEN :lockUntil
                ELSE 0
            END
        WHERE id = 1
    """)
    suspend fun registerLoginFailure(now: Long, lockUntil: Long, maxAttempts: Int): Int

    @Query("UPDATE admin_account SET recovery_failed_attempts = 0, recovery_locked_until = 0 WHERE id = 1")
    suspend fun resetRecoveryFailures(): Int

    @Query("""
        UPDATE admin_account
        SET recovery_failed_attempts = CASE WHEN recovery_locked_until > :now THEN recovery_failed_attempts ELSE (recovery_failed_attempts % :maxAttempts) + 1 END,
            recovery_locked_until = CASE
                WHEN recovery_locked_until > :now THEN recovery_locked_until
                WHEN (recovery_failed_attempts % :maxAttempts) + 1 >= :maxAttempts THEN :lockUntil
                ELSE 0
            END
        WHERE id = 1
    """)
    suspend fun registerRecoveryFailure(now: Long, lockUntil: Long, maxAttempts: Int): Int

    @Query("""
        UPDATE admin_account
        SET password_hash = :passwordHash, password_salt = :passwordSalt,
            password_hash_iterations = :passwordIterations,
            recovery_hash = :recoveryHash, recovery_salt = :recoverySalt,
            recovery_hash_iterations = :recoveryIterations,
            pending_recovery_encrypted = :pendingRecoveryEncrypted,
            setup_completed = 0, login_failed_attempts = 0, login_locked_until = 0,
            recovery_failed_attempts = 0, recovery_locked_until = 0, session_hash = NULL
        WHERE id = 1
    """)
    suspend fun replaceCredentialsForRecovery(
        passwordHash: String,
        passwordSalt: String,
        passwordIterations: Int,
        recoveryHash: String,
        recoverySalt: String,
        recoveryIterations: Int,
        pendingRecoveryEncrypted: String
    ): Int

    @Query("""
        UPDATE admin_account
        SET session_hash = :sessionHash, login_failed_attempts = 0, login_locked_until = 0
        WHERE id = 1 AND setup_completed = 1
    """)
    suspend fun setSessionHash(sessionHash: String?): Int

    @Query("UPDATE admin_account SET session_hash = NULL WHERE id = 1")
    suspend fun clearSessionHash(): Int

    @Query("""
        UPDATE admin_account
        SET password_hash = :passwordHash, password_salt = :passwordSalt,
            password_hash_iterations = :passwordIterations,
            session_hash = NULL, login_failed_attempts = 0, login_locked_until = 0
        WHERE id = 1 AND setup_completed = 1
    """)
    suspend fun updatePasswordAndInvalidateSession(
        passwordHash: String,
        passwordSalt: String,
        passwordIterations: Int
    ): Int

    @Transaction
    suspend fun completeRecoveryAndResetLimits(
        passwordHash: String,
        passwordSalt: String,
        passwordIterations: Int,
        recoveryHash: String,
        recoverySalt: String,
        recoveryIterations: Int,
        pendingRecoveryEncrypted: String
    ) {
        replaceCredentialsForRecovery(
            passwordHash,
            passwordSalt,
            passwordIterations,
            recoveryHash,
            recoverySalt,
            recoveryIterations,
            pendingRecoveryEncrypted
        )
    }
}
