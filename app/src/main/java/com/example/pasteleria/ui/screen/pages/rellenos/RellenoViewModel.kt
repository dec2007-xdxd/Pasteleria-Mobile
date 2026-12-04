
package com.example.pasteleria.ui.screen.pages.rellenos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope

import com.example.pasteleria.data.model.Relleno
import com.example.pasteleria.data.repository.RoomPasteleriaRepository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class RellenoViewModel(
    private val repository: RoomPasteleriaRepository
) : ViewModel() {

    // ESTADO DE LA BÚSQUEDA

    private val _busqueda = MutableStateFlow("")

    val busqueda = _busqueda.asStateFlow()

    // MENSAJES

    private val _mensaje = MutableStateFlow<String?>(null)

    val mensaje = _mensaje.asStateFlow()

    // ESTADO DE CARGA

    private val _cargando = MutableStateFlow(false)

    val cargando = _cargando.asStateFlow()

    // RELLENOS ALMACENADOS EN ROOM

    val rellenosFiltrados: StateFlow<List<Relleno>> =
        combine(
            repository.rellenos,
            busqueda
        ) { rellenos, texto ->

            rellenos.filter {

                it.nombre.contains(
                    texto,
                    ignoreCase = true
                ) ||

                        it.descripcion.contains(
                            texto,
                            ignoreCase = true
                        )
            }

        }.catch {

            _mensaje.value =
                "No se pudieron consultar los rellenos"

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    // ACTUALIZAR BÚSQUEDA

    fun actualizarBusqueda(texto: String) {

        _busqueda.value = texto
    }

    // REGISTRAR RELLENO

    fun registrarRelleno(
        nombre: String,
        descripcion: String
    ) {

        ejecutarOperacion {

            repository.registrarRelleno(
                nombre,
                descripcion
            )

            "Relleno registrado correctamente"
        }
    }

    // ACTUALIZAR RELLENO

    fun actualizarRelleno(relleno: Relleno) {

        ejecutarOperacion {

            if (repository.actualizarRelleno(relleno)) {

                "Relleno actualizado correctamente"

            } else {

                "No se encontró el relleno"
            }
        }
    }

    // ELIMINAR RELLENO

    fun eliminarRelleno(relleno: Relleno) {

        ejecutarOperacion {

            if (repository.eliminarRelleno(relleno)) {

                "Relleno eliminado correctamente"

            } else {

                "No se pudo eliminar el relleno. " +
                        "Verifica si tiene pedidos asociados."
            }
        }
    }

    // EJECUTAR OPERACIONES ASÍNCRONAS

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

    // LIMPIAR MENSAJE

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

                    if (
                        modelClass ==
                        RellenoViewModel::class.java
                    ) {

                        return RellenoViewModel(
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
