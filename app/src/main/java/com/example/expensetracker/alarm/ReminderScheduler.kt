package com.example.expensetracker.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Clase utilitaria para programar el recordatorio diario usando AlarmManager.
 * Usa alarmas exactas para garantizar que las notificaciones lleguen a la hora configurada,
 * incluso con optimización de batería activa (Doze mode).
 */
object ReminderScheduler {

    private const val ALARM_REQUEST_CODE = 1001
    private const val TAG = "ReminderScheduler"

    /**
     * Programa un recordatorio diario a la hora indicada.
     * IMPORTANTE: Esta función programa la alarma a nivel del sistema,
     * funcionará incluso si la app está cerrada.
     */
    fun programarRecordatorio(context: Context, hora: Int, minuto: Int) {
        Log.d(TAG, "=== PROGRAMANDO RECORDATORIO ===")
        Log.d(TAG, "Hora: $hora, Minuto: $minuto")
        
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Verificar si tenemos los permisos necesarios
        val canScheduleExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || 
            alarmManager.canScheduleExactAlarms()
        Log.d(TAG, "¿Puedo programar alarmas exactas? $canScheduleExact")

        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Calcular el tiempo para la próxima alarma
        val calendario = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hora)
            set(Calendar.MINUTE, minuto)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Si ya pasó la hora, programar para mañana
        if (calendario.timeInMillis <= System.currentTimeMillis()) {
            calendario.add(Calendar.DAY_OF_MONTH, 1)
        }

        val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        Log.d(TAG, "Alarma programada para: ${timeFormat.format(calendario.time)}")

        // Cancelar alarma anterior si existe
        try {
            alarmManager.cancel(pendingIntent)
            Log.d(TAG, "Alarma anterior cancelada (si existía)")
        } catch (e: Exception) {
            Log.w(TAG, "Error al cancelar alarma anterior: ${e.message}")
        }

        // Programar la alarma usando el método más apropiado según la versión de Android
        try {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    // Android 12+ - verificar si podemos programar alarmas exactas
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            calendario.timeInMillis,
                            pendingIntent
                        )
                        Log.d(TAG, "✓ Alarma exacta programada (Android 12+ con permisos)")
                    } else {
                        // Fallback a alarma inexacta si no hay permiso
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            calendario.timeInMillis,
                            pendingIntent
                        )
                        Log.d(TAG, "⚠ Alarma inexacta programada (Android 12+ sin permisos)")
                    }
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                    // Android 6.0+ - usar setExactAndAllowWhileIdle para Doze mode
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendario.timeInMillis,
                        pendingIntent
                    )
                    Log.d(TAG, "✓ Alarma exacta programada (Android 6-11)")
                }
                else -> {
                    // Android 5.x y anteriores
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        calendario.timeInMillis,
                        pendingIntent
                    )
                    Log.d(TAG, "✓ Alarma exacta programada (Android 5.x)")
                }
            }
            Log.d(TAG, "=== RECORDATORIO PROGRAMADO EXITOSAMENTE ===")
        } catch (e: SecurityException) {
            // Si falla por permisos, intentar con método menos restrictivo
            Log.w(TAG, "SecurityException: ${e.message} - Intentando método alternativo")
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                calendario.timeInMillis,
                pendingIntent
            )
            Log.d(TAG, "⚠ Alarma programada con método alternativo")
        } catch (e: Exception) {
            Log.e(TAG, "Error inesperado: ${e.message}", e)
        }
    }

    /**
     * Cancela el recordatorio programado.
     */
    fun cancelarRecordatorio(context: Context) {
        Log.d(TAG, "=== CANCELANDO RECORDATORIO ===")
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.cancel(pendingIntent)
            Log.d(TAG, "✓ Recordatorio cancelado exitosamente")
        } catch (e: Exception) {
            Log.e(TAG, "Error al cancelar: ${e.message}", e)
        }
    }
}
