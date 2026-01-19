package com.example.expensetracker.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.expensetracker.MainActivity
import com.example.expensetracker.R

/**
 * BroadcastReceiver que se ejecuta cuando la alarma se dispara.
 * Funciona incluso con la app completamente cerrada.
 * Usa WakeLock para garantizar que el dispositivo despierte del modo Doze.
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("AlarmReceiver", "¡¡¡ ALARMA DISPARADA !!! App abierta o cerrada - Mostrando notificación")
        
        // Adquirir WakeLock para asegurar que el código se ejecute incluso en Doze mode
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "ExpenseTracker::AlarmWakeLock"
        )
        
        try {
            // Mantener el dispositivo despierto por máximo 15 segundos
            wakeLock.acquire(15_000L)
            Log.d("AlarmReceiver", "WakeLock adquirido")
            
            mostrarNotificacion(context)
            Log.d("AlarmReceiver", "Notificación mostrada")

            // Reprogramar para el día siguiente
            val hora = ReminderPreferences.obtenerHora(context)
            val minuto = ReminderPreferences.obtenerMinuto(context)
            ReminderScheduler.programarRecordatorio(context, hora, minuto)
            Log.d("AlarmReceiver", "Próxima alarma programada para $hora:$minuto")
        } catch (e: Exception) {
            Log.e("AlarmReceiver", "Error en onReceive: ${e.message}", e)
        } finally {
            // Liberar el WakeLock
            if (wakeLock.isHeld) {
                wakeLock.release()
                Log.d("AlarmReceiver", "WakeLock liberado")
            }
        }
    }

    private fun mostrarNotificacion(context: Context) {
        val notificationManager = context
            .getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Crear el canal (obligatorio desde Android 8.0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Primero eliminar canal antiguo si existe
            notificationManager.deleteNotificationChannel("expense_reminder_channel")
            
            val audioAttributes = android.media.AudioAttributes.Builder()
                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                .build()

            val canal = NotificationChannel(
                CHANNEL_ID,
                "Recordatorios de Gastos",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Recordatorios diarios para registrar tus gastos"
                enableVibration(true)
                enableLights(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
                setSound(
                    android.provider.Settings.System.DEFAULT_NOTIFICATION_URI,
                    audioAttributes
                )
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(canal)
        }

        // Intent para abrir la app al tocar la notificación
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        // PendingIntent para contenido y pantalla completa
        val fullScreenIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            1,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("¿Registraste tus gastos?")
            .setContentText("No olvides anotar lo que gastaste hoy")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
            .setVisibility(androidx.core.app.NotificationCompat.VISIBILITY_PUBLIC)
            // Intent de pantalla completa para mostrar encima de otras apps (heads-up / full-screen)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notificacion)
    }

    companion object {
        const val CHANNEL_ID = "expense_reminder_v2"
        const val NOTIFICATION_ID = 1001
    }
}
