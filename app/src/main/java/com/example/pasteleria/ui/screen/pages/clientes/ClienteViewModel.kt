
package com.example.pasteleria.ui.screen.pages.clientes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pasteleria.data.model.Cliente
import com.example.pasteleria.data.repository.RoomPasteleriaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ClienteViewModel(
    private val repository: RoomPasteleriaRepository
) : ViewModel() {

    private val _busqueda = MutableStateFlow("")
    val busqueda = _busqueda.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje = _mensaje.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()

    // Consultar y filtrar clientes de Room

    val clientesFiltrados: StateFlow<List<Cliente>> =
        combine(
            repository.clientes,
            busqueda
        ) { clientes, texto ->

            clientes.filter {
                it.nombre.contains(
                    texto,
                    ignoreCase = true
                ) || it.telefono.contains(texto)
            }

        }.catch {
            _mensaje.value =
                "No se pudieron consultar los clientes"
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    // Actualizar búsqueda

    fun actualizarBusqueda(texto: String) {
        _busqueda.value = texto
    }

    // Registrar cliente

    fun registrarCliente(
        nombre: String,
        telefono: String
    ) {
        ejecutarOperacion {

            repository.registrarCliente(
                nombre,
                telefono
            )

            "Cliente registrado correctamente"
        }
    }

    // Actualizar cliente

    fun actualizarCliente(cliente: Cliente) {

        ejecutarOperacion {

            if (repository.actualizarCliente(cliente)) {
                "Cliente actualizado correctamente"
            } else {
                "No se encontró el cliente"
            }
        }
    }

    // Eliminar cliente

    fun eliminarCliente(cliente: Cliente) {

        ejecutarOperacion {

            if (repository.eliminarCliente(cliente)) {
                "Cliente eliminado correctamente"
            } else {
                "No se puede eliminar al cliente. " +
                        "Verifica si tiene pedidos asociados."
            }
        }
    }

    // Ejecutar operaciones mediante corrutinas

    private fun ejecutarOperacion(
        operacion: suspend () -> String
    ) {

        if (_cargando.value) return

        _cargando.value = true

        viewModelScope.launch {

            try {

                _mensaje.value = operacion()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _mensaje.value =
                    e.message ?: "Ocurrió un error"

            } finally {

                _cargando.value = false
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    companion object {

        fun Factory(
            repository: RoomPasteleriaRepository
        ): ViewModelProvider.Factory {

            return object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {

                    if (modelClass == ClienteViewModel::class.java) {

                        return ClienteViewModel(
                            repository
                        ) as T
                    }

                    throw IllegalArgumentException(
                        "ViewModel desconocido"
                    )
                }
            }
        }
    }
}
