package com.example.pasteleria.data.repository

import com.example.pasteleria.data.auth.AuthCrypto
import com.example.pasteleria.data.auth.KeystoreVault
import com.example.pasteleria.data.local.dao.AdminAccountDao
import com.example.pasteleria.data.local.entity.AdminAccountEntity

sealed interface AuthCheck {
    data object Success : AuthCheck
    data class Failure(val message: String) : AuthCheck
}

data class PendingRecovery(val code: String, val replaced: Boolean)

class AuthRepository(
    private val adminDao: AdminAccountDao,
    private val vault: KeystoreVault
) {
    private val replacementPrefix = "replacement."
    private val maxAttempts = 5
    private val lockDurationMs = 60_000L

    suspend fun getAccount(): AdminAccountEntity? = adminDao.getAccount()

    suspend fun createInitialAccount(username: String, password: String): String? {
        val normalizedUsername = username.trim()
        val passwordHash = AuthCrypto.hashPassword(password)
        val recoveryCode = AuthCrypto.newRecoveryCode()
        val recoveryHash = AuthCrypto.hashRecoveryCode(recoveryCode)
        val encryptedRecoveryCode = vault.encrypt(recoveryCode, "pending-recovery")
        val account = AdminAccountEntity(
            username = normalizedUsername,
            passwordHash = passwordHash.hash,
            passwordSalt = passwordHash.salt,
            passwordHashIterations = passwordHash.iterations,
            recoveryHash = recoveryHash.hash,
            recoverySalt = recoveryHash.salt,
            recoveryHashIterations = recoveryHash.iterations,
            pendingRecoveryEncrypted = encryptedRecoveryCode
        )
        return if (adminDao.insertIfMissing(account) == -1L) null else recoveryCode
    }

    suspend fun getPendingRecovery(): PendingRecovery? {
        val stored = adminDao.getAccount()?.pendingRecoveryEncrypted ?: return null
        val replaced = stored.startsWith(replacementPrefix)
        val purpose = if (replaced) "replacement-recovery" else "pending-recovery"
        return PendingRecovery(vault.decrypt(stored.removePrefix(replacementPrefix), purpose), replaced)
    }

    suspend fun finishSetup(): Boolean = adminDao.finishSetup() == 1

    suspend fun checkLogin(username: String, password: String): AuthCheck {
        val account = adminDao.getAccount() ?: return AuthCheck.Failure("No existe una cuenta de administrador.")
        if (!account.setupCompleted) return AuthCheck.Failure("Confirma primero que guardaste el código de recuperación.")
        val now = System.currentTimeMillis()
        if (account.loginLockedUntil > now) return AuthCheck.Failure(lockMessage(account.loginLockedUntil - now))

        val usernameMatches = account.username.equals(username.trim(), ignoreCase = true)
        val passwordMatches = AuthCrypto.verify(
            password,
            account.passwordSalt,
            account.passwordHash,
            iterations = account.passwordHashIterations
        )
        if (!usernameMatches || !passwordMatches) {
            adminDao.registerLoginFailure(now, now + lockDurationMs, maxAttempts)
            val updated = adminDao.getAccount()
            return AuthCheck.Failure(
                if ((updated?.loginLockedUntil ?: 0) > now) lockMessage((updated?.loginLockedUntil ?: now) - now)
                else "El usuario o la contraseña no son correctos."
            )
        }
        adminDao.resetLoginFailures()
        return AuthCheck.Success
    }

    suspend fun checkRecoveryCode(code: String): AuthCheck {
        val account = adminDao.getAccount() ?: return AuthCheck.Failure("No existe una cuenta de administrador.")
        if (!account.setupCompleted) return AuthCheck.Failure("Termina primero la configuración de la cuenta.")
        val now = System.currentTimeMillis()
        if (account.recoveryLockedUntil > now) return AuthCheck.Failure(lockMessage(account.recoveryLockedUntil - now))

        if (!AuthCrypto.verify(
                code,
                account.recoverySalt,
                account.recoveryHash,
                normalizeCode = true,
                iterations = account.recoveryHashIterations
            )
        ) {
            adminDao.registerRecoveryFailure(now, now + lockDurationMs, maxAttempts)
            val updated = adminDao.getAccount()
            return AuthCheck.Failure(
                if ((updated?.recoveryLockedUntil ?: 0) > now) lockMessage((updated?.recoveryLockedUntil ?: now) - now)
                else "El código de recuperación no es correcto."
            )
        }
        adminDao.resetRecoveryFailures()
        return AuthCheck.Success
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): AuthCheck {
        val account = adminDao.getAccount() ?: return AuthCheck.Failure("No existe una cuenta de administrador.")
        if (!account.setupCompleted) return AuthCheck.Failure("La cuenta todavía no está configurada.")
        val now = System.currentTimeMillis()
        if (account.loginLockedUntil > now) return AuthCheck.Failure(lockMessage(account.loginLockedUntil - now))
        if (!AuthCrypto.verify(
                currentPassword,
                account.passwordSalt,
                account.passwordHash,
                iterations = account.passwordHashIterations
            )
        ) {
            adminDao.registerLoginFailure(now, now + lockDurationMs, maxAttempts)
            return AuthCheck.Failure("La contraseña actual no es correcta.")
        }
        val hash = AuthCrypto.hashPassword(newPassword)
        adminDao.updatePasswordAndInvalidateSession(hash.hash, hash.salt, hash.iterations)
        return AuthCheck.Success
    }

    suspend fun replacePasswordAfterRecovery(newPassword: String): String {
        val passwordHash = AuthCrypto.hashPassword(newPassword)
        val recoveryCode = AuthCrypto.newRecoveryCode()
        val recoveryHash = AuthCrypto.hashRecoveryCode(recoveryCode)
        val encryptedRecoveryCode = replacementPrefix + vault.encrypt(recoveryCode, "replacement-recovery")
        adminDao.completeRecoveryAndResetLimits(
            passwordHash = passwordHash.hash,
            passwordSalt = passwordHash.salt,
            passwordIterations = passwordHash.iterations,
            recoveryHash = recoveryHash.hash,
            recoverySalt = recoveryHash.salt,
            recoveryIterations = recoveryHash.iterations,
            pendingRecoveryEncrypted = encryptedRecoveryCode
        )
        return recoveryCode
    }

    suspend fun setSessionTokenHash(hash: String?): Boolean = adminDao.setSessionHash(hash) == 1

    suspend fun clearSession() {
        adminDao.clearSessionHash()
    }

    suspend fun matchesStoredSession(token: ByteArray): Boolean {
        val stored = adminDao.getAccount()?.sessionHash ?: return false
        val candidate = AuthCrypto.hashSessionToken(token)
        return java.security.MessageDigest.isEqual(
            stored.toByteArray(Charsets.UTF_8),
            candidate.toByteArray(Charsets.UTF_8)
        )
    }

    private fun lockMessage(remainingMs: Long): String {
        val seconds = ((remainingMs + 999) / 1000).coerceAtLeast(1)
        return "Demasiados intentos. Espera $seconds segundos antes de volver a intentarlo."
    }
}
