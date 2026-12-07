package com.example.pasteleria.notificaciones

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class RecordatorioPedidosReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            RecordatorioPedidos.MOSTRAR_RECORDATORIO -> Unit
            else -> return
        }

        val appContext = context.applicationContext
        RecordatorioPedidos.programar(appContext)

        val pendiente = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                withTimeoutOrNull(8_000) { RecordatorioPedidos.actualizar(appContext) }
            } finally {
                pendiente.finish()
            }
        }
    }
}
