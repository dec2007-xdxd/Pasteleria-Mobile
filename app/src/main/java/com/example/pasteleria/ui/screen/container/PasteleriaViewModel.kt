
package com.example.pasteleria.ui.screen.container

import android.app.Application
import androidx.lifecycle.AndroidViewModel

import com.example.pasteleria.data.local.database.PasteleriaDatabase
import com.example.pasteleria.data.repository.RoomPasteleriaRepository

class PasteleriaViewModel(
    application: Application
) : AndroidViewModel(application) {

    // BASE DE DATOS LOCAL

    private val database =
        PasteleriaDatabase.obtenerInstancia(application)

    // REPOSITORIO PERSISTENTE COMPARTIDO

    val roomRepository =
        RoomPasteleriaRepository(database)
}
