package com.example.pasteleria

import com.example.pasteleria.data.auth.AuthCrypto
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthCryptoTest {
    @Test
    fun passwordHashUsesAnIndependentSaltAndVerifiesCorrectValue() {
        val first = AuthCrypto.hashPassword("Pasteleria-demo-2026")
        val second = AuthCrypto.hashPassword("Pasteleria-demo-2026")

        assertTrue(first.salt != second.salt)
        assertTrue(first.hash != second.hash)
        assertTrue(AuthCrypto.verify("Pasteleria-demo-2026", first.salt, first.hash))
        assertFalse(AuthCrypto.verify("otra-clave", first.salt, first.hash))
    }

    @Test
    fun recoveryCodeIsRandomAndCanBeVerifiedIgnoringSeparatorsAndCase() {
        val code = AuthCrypto.newRecoveryCode()
        val secret = AuthCrypto.hashRecoveryCode(code)

        assertTrue(code.length == 39)
        assertTrue(AuthCrypto.verify(code.lowercase().replace("-", " "), secret.salt, secret.hash, normalizeCode = true))
        assertFalse(AuthCrypto.verify(AuthCrypto.newRecoveryCode(), secret.salt, secret.hash, normalizeCode = true))
    }
}
