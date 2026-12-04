
package com.example.pasteleria.ui.screen.pages.pedidos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope

import com.example.pasteleria.data.model.Cliente
import com.example.pasteleria.data.model.Relleno
import com.example.pasteleria.data.model.Pedido
import com.example.pasteleria.data.repository.RoomPasteleriaRepository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ESTADO COMPARTIDO DE LOS DATOS

data class DatosPedidos(
    val clientes: List<Cliente> = emptyList(),
    val rellenos: List<Relleno> = emptyList(),
    val pedidos: List<Pedido> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null
)

class PedidoViewModel(
    private val repository: RoomPasteleriaRepository
) : ViewModel() {

    // CONSULTAR DATOS DE ROOM

    val datos: StateFlow<DatosPedidos> =
        combine(
            repository.clientes,
            repository.rellenos,
            repository.pedidos
        ) { clientes, rellenos, pedidos ->

            DatosPedidos(
                clientes = clientes,
                rellenos = rellenos,
                pedidos = pedidos,
                cargando = false
            )

        }.catch {

            emit(
                DatosPedidos(
                    cargando = false,
                    error = "No se pudieron consultar los datos"
                )
            )

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = DatosPedidos()
        )

    // MENSAJES

    private val _mensaje = MutableStateFlow<String?>(null)

    val mensaje = _mensaje.asStateFlow()

    // ESTADO DE LAS OPERACIONES

    private val _cargando = MutableStateFlow(false)

    val cargando = _cargando.asStateFlow()

    // REGISTRAR PEDIDO

    fun registrarPedido(
        pedido: Pedido,
        onSuccess: () -> Unit
    ) {

        ejecutarOperacion(

            operacion = {

                repository.registrarPedido(pedido)

                "Pedido registrado correctamente"
            },

            onSuccess = onSuccess
        )
    }

    // ACTUALIZAR PEDIDO

    fun actualizarPedido(
        pedido: Pedido,
        onSuccess: () -> Unit
    ) {

        ejecutarOperacion(

            operacion = {

                repository.actualizarPedido(pedido)

                "Pedido actualizado correctamente"
            },

            onSuccess = onSuccess
        )
    }

    // ELIMINAR PEDIDO

    fun eliminarPedido(pedido: Pedido) {

        ejecutarOperacion(

            operacion = {

                check(repository.eliminarPedido(pedido)) {
                    "No se encontró el pedido"
                }

                "Pedido eliminado correctamente"
            }
        )
    }

    // EJECUTAR OPERACIONES MEDIANTE CORRUTINAS

    private fun ejecutarOperacion(
        operacion: suspend () -> String,
        onSuccess: () -> Unit = {}
    ) {

        if (_cargando.value) return

        _cargando.value = true

        viewModelScope.launch {

            try {

                val resultado = operacion()

                _mensaje.value = resultado

                onSuccess()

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

    // LIMPIAR MENSAJES

    fun limpiarMensaje() {

        _mensaje.value = null
    }

    // FACTORY

    companion object {

        fun Factory(
            repository: RoomPasteleriaRepository
        ): ViewModelProvider.Factory {

            return object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {

                    if (modelClass == PedidoViewModel::class.java) {

                        return PedidoViewModel(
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
