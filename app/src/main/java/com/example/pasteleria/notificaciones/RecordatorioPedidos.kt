package com.example.pasteleria.notificaciones

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.example.pasteleria.MainActivity
import com.example.pasteleria.R
import com.example.pasteleria.data.local.database.PasteleriaDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

internal object RecordatorioPedidos {
    const val ABRIR_PEDIDOS = "com.example.pasteleria.ABRIR_PEDIDOS"
    const val MOSTRAR_RECORDATORIO = "com.example.pasteleria.MOSTRAR_RECORDATORIO"
    private const val CANAL = "recordatorios_pedidos"
    private const val ID_NOTIFICACION = 1
    private const val ULTIMA_FECHA = "ultima_fecha"
    private val hora = LocalTime.of(9, 0)
    private val formatoFecha = DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.US)
    private val mutex = Mutex()

    fun programar(context: Context) {
        val ahora = ZonedDateTime.now()
        val hoy = ahora.toLocalDate().atTime(hora).atZone(ahora.zone)
        val proximoAviso = if (ahora.isBefore(hoy)) hoy else hoy.plusDays(1)
        val operacion = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, RecordatorioPedidosReceiver::class.java).setAction(MOSTRAR_RECORDATORIO),
            PendingIntent.FLAG_IMMUTABLE
        )

        context.getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            proximoAviso.toInstant().toEpochMilli(),
            operacion
        )
    }

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL,
                context.getString(R.string.recordatorio_pedidos_canal),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        }
    }

    suspend fun actualizar(context: Context): Unit = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                publicar(context)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RecordatorioPedidos", "No se pudo actualizar el recordatorio", e)
            }
        }
    }

    private suspend fun publicar(context: Context) {
        val ahora = ZonedDateTime.now()
        if (ahora.toLocalTime().isBefore(hora)) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return

        val notificaciones = context.getSystemService(NotificationManager::class.java)
        crearCanal(context)
        if (!notificaciones.areNotificationsEnabled() ||
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                notificaciones.getNotificationChannel(CANAL)?.importance == NotificationManager.IMPORTANCE_NONE)
        ) return

        val manana = ahora.toLocalDate().plusDays(1)
        val cantidad = PasteleriaDatabase.obtenerInstancia(context)
            .pedidoDao().contarPorFecha(manana.format(formatoFecha)).first()

        val preferencias = context.getSharedPreferences(CANAL, Context.MODE_PRIVATE)
        val yaNotificado = preferencias.getString(ULTIMA_FECHA, null) == manana.toString()
        if (cantidad == 0) {
            notificaciones.cancel(ID_NOTIFICACION)
            if (yaNotificado) preferencias.edit { remove(ULTIMA_FECHA) }
            return
        }

        val mensaje = context.resources.getQuantityString(
            R.plurals.recordatorio_pedidos_mensaje,
            cantidad,
            cantidad
        )
        if (yaNotificado) {
            val activa = notificaciones.activeNotifications.firstOrNull { it.id == ID_NOTIFICACION }
            // Si el usuario cerró el aviso, no volver a mostrarlo para la misma fecha.
            if (activa == null || activa.notification.extras.getCharSequence(Notification.EXTRA_TEXT) == mensaje) {
                return
            }
        }

        val vigencia = manana.atStartOfDay(ahora.zone).toInstant().toEpochMilli() - System.currentTimeMillis()
        if (vigencia <= 0) return

        val abrirPedidos = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).setAction(ABRIR_PEDIDOS)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE
        )
        val aviso = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_recordatorio_pedidos)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentTitle(context.getString(R.string.recordatorio_pedidos_titulo))
            .setContentText(mensaje)
            .setContentIntent(abrirPedidos)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setTimeoutAfter(vigencia)
            .build()

        notificaciones.notify(ID_NOTIFICACION, aviso)
        preferencias.edit { putString(ULTIMA_FECHA, manana.toString()) }
    }
}
