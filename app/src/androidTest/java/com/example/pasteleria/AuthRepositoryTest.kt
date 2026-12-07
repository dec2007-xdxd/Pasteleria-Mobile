package com.example.pasteleria

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.pasteleria.data.auth.AuthCrypto
import com.example.pasteleria.data.auth.KeystoreVault
import com.example.pasteleria.data.local.database.PasteleriaDatabase
import com.example.pasteleria.data.repository.AuthCheck
import com.example.pasteleria.data.repository.AuthRepository
import com.example.pasteleria.data.repository.PendingRecovery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthRepositoryTest {
    @Test
    fun setupRecoveryAndPasswordChangeInvalidatePriorCredentials() {
        runBlocking(Dispatchers.IO) {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val database = Room.inMemoryDatabaseBuilder(context, PasteleriaDatabase::class.java).build()
            try {
                val repository = AuthRepository(database.adminAccountDao(), KeystoreVault())
                val username = "admin-prueba"
                val initialPassword = "Clave-local-inicial"
                val recoveredPassword = "Clave-local-recuperada"
                val finalPassword = "Clave-local-actualizada"

                val firstCode = checkNotNull(repository.createInitialAccount(username, initialPassword))
                val reopened = AuthRepository(database.adminAccountDao(), KeystoreVault())
                assertEquals(PendingRecovery(firstCode, replaced = false), reopened.getPendingRecovery())
                assertTrue(reopened.checkLogin(username, initialPassword) is AuthCheck.Failure)
                assertNull(reopened.createInitialAccount("segundo-admin", initialPassword))
                assertTrue(reopened.finishSetup())
                assertNull(reopened.getPendingRecovery())
                assertEquals(AuthCheck.Success, reopened.checkLogin(username, initialPassword))

                val firstToken = AuthCrypto.newSessionToken()
                assertTrue(reopened.setSessionTokenHash(AuthCrypto.hashSessionToken(firstToken)))
                assertTrue(reopened.matchesStoredSession(firstToken))
                assertTrue(reopened.checkRecoveryCode("codigo incorrecto") is AuthCheck.Failure)
                assertEquals(AuthCheck.Success, reopened.checkRecoveryCode(firstCode))
                val replacementCode = reopened.replacePasswordAfterRecovery(recoveredPassword)
                assertFalse(reopened.matchesStoredSession(firstToken))
                assertEquals(PendingRecovery(replacementCode, replaced = true), reopened.getPendingRecovery())
                assertTrue(reopened.finishSetup())
                assertTrue(reopened.checkRecoveryCode(firstCode) is AuthCheck.Failure)
                assertTrue(reopened.checkLogin(username, initialPassword) is AuthCheck.Failure)
                assertEquals(AuthCheck.Success, reopened.checkLogin(username, recoveredPassword))

                val secondToken = AuthCrypto.newSessionToken()
                assertTrue(reopened.setSessionTokenHash(AuthCrypto.hashSessionToken(secondToken)))
                assertEquals(AuthCheck.Success, reopened.changePassword(recoveredPassword, finalPassword))
                assertFalse(reopened.matchesStoredSession(secondToken))
                assertEquals(AuthCheck.Success, reopened.checkLogin(username, finalPassword))

                repeat(5) {
                    assertTrue(reopened.checkLogin(username, "incorrecta") is AuthCheck.Failure)
                }
                val blocked = reopened.checkLogin(username, finalPassword) as AuthCheck.Failure
                assertTrue(blocked.message.startsWith("Demasiados intentos."))
            } finally {
                database.close()
            }
        }
    }
}