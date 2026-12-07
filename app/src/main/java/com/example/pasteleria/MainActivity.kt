
package com.example.pasteleria

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import com.example.pasteleria.data.local.PreferenciasManager
import com.example.pasteleria.notificaciones.RecordatorioPedidos
import com.example.pasteleria.ui.theme.PasteleriaTheme
import com.example.pasteleria.ui.screen.container.ScreenContainer
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var abrirPedidos by mutableStateOf(false)
    private val solicitarNotificaciones = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) lifecycleScope.launch { RecordatorioPedidos.actualizar(applicationContext) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        abrirPedidos = savedInstanceState == null && intent.action == RecordatorioPedidos.ABRIR_PEDIDOS
        RecordatorioPedidos.crearCanal(this)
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
                    abrirPedidos = abrirPedidos,
                    alAbrirPedidos = { abrirPedidos = false },

                    onConfiguracionChange = { nuevaConfiguracion ->

                        configuracion = nuevaConfiguracion

                        preferencias.guardarConfiguracion(
                            nuevaConfiguracion
                        )
                    }
                )
            }
        }

        solicitarPermisoDeRecordatorios()
    }

    override fun onResume() {
        super.onResume()
        RecordatorioPedidos.programar(applicationContext)
        lifecycleScope.launch { RecordatorioPedidos.actualizar(applicationContext) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == RecordatorioPedidos.ABRIR_PEDIDOS) abrirPedidos = true
    }

    private fun solicitarPermisoDeRecordatorios() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) return

        val preferencias = getPreferences(MODE_PRIVATE)
        val permisoSolicitado = "permiso_notificaciones_solicitado"
        if (preferencias.getBoolean(permisoSolicitado, false)) return

        preferencias.edit { putBoolean(permisoSolicitado, true) }
        solicitarNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
