package com.example.pasteleria.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pasteleria.data.auth.AuthCrypto
import com.example.pasteleria.data.auth.AuthSessionStore
import com.example.pasteleria.data.auth.KeystoreVault
import com.example.pasteleria.data.local.database.PasteleriaDatabase
import com.example.pasteleria.data.repository.AuthCheck
import com.example.pasteleria.data.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AuthPage { LOADING, UNAVAILABLE, SETUP, RECOVERY_CODE, LOGIN, RECOVERY, NEW_PASSWORD, AUTHENTICATED }

data class AuthUiState(
    val page: AuthPage = AuthPage.LOADING,
    val message: String? = null,
    val pendingRecoveryCode: String? = null,
    val recoveryCodeReplaced: Boolean = false,
    val busy: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val vault = KeystoreVault()
    private val database = PasteleriaDatabase.obtenerInstancia(application)
    private val repository = AuthRepository(database.adminAccountDao(), vault)
    private val sessionStore = AuthSessionStore(application, vault)
    private val mutableState = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            mutableState.value = runCatching {
                withContext(Dispatchers.IO) { resolveInitialState() }
            }.getOrElse {
                AuthUiState(
                    page = AuthPage.UNAVAILABLE,
                    message = "No se pudo preparar la base de datos local. Tus registros no se han eliminado."
                )
            }
        }
    }

    private suspend fun resolveInitialState(): AuthUiState {
        val account = repository.getAccount()
            ?: return AuthUiState(page = AuthPage.SETUP)

        if (!account.setupCompleted) {
            val pending = runCatching { repository.getPendingRecovery() }.getOrNull()
            return if (pending != null) {
                AuthUiState(
                    page = AuthPage.RECOVERY_CODE,
                    pendingRecoveryCode = pending.code,
                    recoveryCodeReplaced = pending.replaced
                )
            } else {
                AuthUiState(
                    page = AuthPage.RECOVERY_CODE,
                    message = "No se pudo recuperar el código pendiente. Contacta al administrador del dispositivo antes de continuar."
                )
            }
        }

        val encodedToken = processSessionToken ?: sessionStore.read()
        if (encodedToken != null) {
            val valid = runCatching {
                repository.matchesStoredSession(AuthCrypto.decodeToken(encodedToken))
            }.getOrDefault(false)
            if (valid) return AuthUiState(page = AuthPage.AUTHENTICATED)
        }

        processSessionToken = null
        repository.clearSession()
        clearInvalidSessionFile()
        return AuthUiState(page = AuthPage.LOGIN)
    }

    fun createAccount(username: String, password: String, confirmation: String) {
        if (username.isBlank()) return showMessage("Escribe un nombre de usuario.")
        if (username.trim().length > 50) return showMessage("El usuario no puede superar 50 caracteres.")
        if (password.length < 8) return showMessage("La contraseña debe tener al menos 8 caracteres.")
        if (password.length > 128) return showMessage("La contraseña no puede superar 128 caracteres.")
        if (password != confirmation) return showMessage("Las contraseñas no coinciden.")
        runBusy {
            val code = repository.createInitialAccount(username, password)
            if (code == null) {
                mutableState.value = AuthUiState(page = AuthPage.LOGIN, message = "Ya existe una cuenta de administrador en este dispositivo.")
            } else {
                mutableState.value = AuthUiState(page = AuthPage.RECOVERY_CODE, pendingRecoveryCode = code)
            }
        }
    }

    fun confirmRecoveryCodeSaved() {
        runBusy {
            if (repository.finishSetup()) {
                mutableState.value = AuthUiState(page = AuthPage.LOGIN, message = "Acceso configurado. Inicia sesión para continuar.")
            } else {
                showMessage("No se pudo confirmar la configuración. Inténtalo de nuevo.")
            }
        }
    }

    fun login(username: String, password: String, rememberSession: Boolean) {
        if (username.isBlank() || password.isBlank()) return showMessage("Escribe tu usuario y contraseña.")
        runBusy {
            when (val result = repository.checkLogin(username, password)) {
                AuthCheck.Success -> {
                    val token = AuthCrypto.newSessionToken()
                    val encodedToken = AuthCrypto.encodeToken(token)
                    val hash = AuthCrypto.hashSessionToken(token)
                    if (!repository.setSessionTokenHash(hash)) error("No se pudo guardar la sesión.")
                    try {
                        if (rememberSession) sessionStore.save(encodedToken) else clearInvalidSessionFile()
                    } catch (error: Exception) {
                        repository.clearSession()
                        throw error
                    }
                    processSessionToken = encodedToken
                    mutableState.value = AuthUiState(page = AuthPage.AUTHENTICATED)
                }
                is AuthCheck.Failure -> showMessage(result.message)
            }
        }
    }

    fun openRecovery() {
        if (mutableState.value.busy || mutableState.value.page != AuthPage.LOGIN) return
        mutableState.value = AuthUiState(page = AuthPage.RECOVERY)
    }

    fun backToLogin() {
        if (mutableState.value.busy) return
        mutableState.value = AuthUiState(page = AuthPage.LOGIN)
    }

    fun verifyRecoveryCode(code: String) {
        if (code.isBlank()) return showMessage("Escribe tu código de recuperación.")
        runBusy {
            when (val result = repository.checkRecoveryCode(code)) {
                AuthCheck.Success -> mutableState.value = AuthUiState(page = AuthPage.NEW_PASSWORD)
                is AuthCheck.Failure -> showMessage(result.message)
            }
        }
    }

    fun replacePasswordAfterRecovery(password: String, confirmation: String) {
        if (mutableState.value.page != AuthPage.NEW_PASSWORD) return
        if (password.length < 8) return showMessage("La contraseña debe tener al menos 8 caracteres.")
        if (password.length > 128) return showMessage("La contraseña no puede superar 128 caracteres.")
        if (password != confirmation) return showMessage("Las contraseñas no coinciden.")
        runBusy {
            val code = repository.replacePasswordAfterRecovery(password)
            processSessionToken = null
            mutableState.value = AuthUiState(
                page = AuthPage.RECOVERY_CODE,
                pendingRecoveryCode = code,
                recoveryCodeReplaced = true
            )
            clearInvalidSessionFile()
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, confirmation: String) {
        if (currentPassword.isBlank()) return showMessage("Escribe tu contraseña actual.")
        if (newPassword.length < 8) return showMessage("La nueva contraseña debe tener al menos 8 caracteres.")
        if (newPassword.length > 128) return showMessage("La nueva contraseña no puede superar 128 caracteres.")
        if (newPassword != confirmation) return showMessage("Las nuevas contraseñas no coinciden.")
        runBusy {
            when (val result = repository.changePassword(currentPassword, newPassword)) {
                AuthCheck.Success -> {
                    processSessionToken = null
                    mutableState.value = AuthUiState(page = AuthPage.LOGIN, message = "Contraseña actualizada. Inicia sesión de nuevo.")
                    clearInvalidSessionFile()
                }
                is AuthCheck.Failure -> showMessage(result.message)
            }
        }
    }

    fun logout() {
        runBusy {
            repository.clearSession()
            processSessionToken = null
            mutableState.value = AuthUiState(page = AuthPage.LOGIN)
            clearInvalidSessionFile()
        }
    }

    fun retryStartup() {
        mutableState.value = AuthUiState(page = AuthPage.LOADING)
        viewModelScope.launch {
            mutableState.value = runCatching {
                withContext(Dispatchers.IO) { resolveInitialState() }
            }.getOrElse {
                AuthUiState(
                    page = AuthPage.UNAVAILABLE,
                    message = "No se pudo preparar la base de datos local. Tus registros no se han eliminado."
                )
            }
        }
    }

    private suspend fun clearInvalidSessionFile() {
        try {
            sessionStore.clear()
        } catch (error: CancellationException) {
            throw error
        } catch (_: java.io.IOException) {
            // Room ya invalidó el token. Se intentará limpiar el archivo al volver a iniciar.
        }
    }

    private fun runBusy(action: suspend () -> Unit) {
        if (mutableState.value.busy) return
        mutableState.value = mutableState.value.copy(busy = true, message = null)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { action() }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.value = mutableState.value.copy(
                    busy = false,
                    message = "Ocurrió un error al guardar los cambios. Inténtalo de nuevo."
                )
            }
        }
    }

    private fun showMessage(message: String) {
        mutableState.value = mutableState.value.copy(message = message, busy = false)
    }

    private companion object {
        @Volatile
        var processSessionToken: String? = null
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                return AuthViewModel(application) as T
            }
            throw IllegalArgumentException("ViewModel no compatible")
        }
    }
}
