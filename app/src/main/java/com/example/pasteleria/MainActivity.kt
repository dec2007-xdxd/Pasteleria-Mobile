
package com.example.pasteleria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.runtime.*
import com.example.pasteleria.data.local.PreferenciasManager
import com.example.pasteleria.ui.theme.PasteleriaTheme
import com.example.pasteleria.ui.screen.container.ScreenContainer

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val preferencias = PreferenciasManager(this)

        setContent {

            var configuracion by remember {
                mutableStateOf(
                    preferencias.obtenerConfiguracion()
                )
            }

            SideEffect {

                val estilo = if (configuracion.modoOscuro) {

                    SystemBarStyle.dark(
                        android.graphics.Color.TRANSPARENT
                    )

                } else {

                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }

                enableEdgeToEdge(
                    statusBarStyle = estilo,
                    navigationBarStyle = estilo
                )
            }

            PasteleriaTheme(
                darkTheme = configuracion.modoOscuro
            ) {

                ScreenContainer(
                    configuracion = configuracion,

                    onConfiguracionChange = { nuevaConfiguracion ->

                        configuracion = nuevaConfiguracion

                        preferencias.guardarConfiguracion(
                            nuevaConfiguracion
                        )
                    }
                )
            }
        }
    }
}
