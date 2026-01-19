package com.example.expensetracker.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Receiver que restaura las alarmas cuando el dispositivo se reinicia.
 * Funciona en segundo plano sin necesidad de abrir la aplicación.
 */
class BootReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || 
            intent.action == "android.intent.action.QUICKBOOT_POWERON") {
            
            Log.d("BootReceiver", "=== DISPOSITIVO REINICIADO ===")
            
            // Verificar si hay recordatorio configurado
            val prefs = context.getSharedPreferences("reminder_prefs", Context.MODE_PRIVATE)
            val recordatorioActivo = prefs.getBoolean("recordatorio_activo", false)
            
            Log.d("BootReceiver", "¿Recordatorio activo? $recordatorioActivo")
            
            if (recordatorioActivo) {
                val hora = ReminderPreferences.obtenerHora(context)
                val minuto = ReminderPreferences.obtenerMinuto(context)
                
                Log.d("BootReceiver", "Restaurando recordatorio para $hora:$minuto")
                
                // Reprogramar el recordatorio
                ReminderScheduler.programarRecordatorio(context, hora, minuto)
                Log.d("BootReceiver", "✓ Recordatorio restaurado después del reinicio")
            } else {
                Log.d("BootReceiver", "⚠ Recordatorio no activo - sin acción")
            }
        }
    }
}
