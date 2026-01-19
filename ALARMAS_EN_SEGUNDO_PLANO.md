## ExpenseTracker - Alarmas en Segundo Plano

### ✅ Cambios implementados:

#### 1. **Alarmas en Segundo Plano Garantizadas**
- AlarmManager configurado para disparar incluso con la app completamente cerrada
- Funciona en modo Doze (optimización de batería)
- WakeLock para garantizar que el código se ejecute

#### 2. **Soporte para múltiples versiones de Android**
- Android 5.x: `setExact()`
- Android 6-11: `setExactAndAllowWhileIdle()`
- Android 12+: `setExactAndAllowWhileIdle()` o `setAndAllowWhileIdle()` según permisos

#### 3. **Restauración de Alarmas**
- BootReceiver se activa al reiniciar el dispositivo
- Restaura automáticamente las alarmas programadas
- No requiere abrir la app

#### 4. **Logging Detallado**
- Mensajes de debug en logcat para diagnosticar problemas
- Prefijos con emojis para identificar fácilmente el estado:
  - ✓ Acciones exitosas
  - ⚠ Acciones con fallback
  - × Errores

---

## 📋 Cómo usar las alarmas en segundo plano:

### Paso 1: Activar la alarma
1. Abre la app ExpenseTracker
2. Ve a los ajustes (botón de engranaje en la UI)
3. Activa "Recordatorio diario"
4. Selecciona la hora que desees (por defecto 21:00)
5. Confirma

### Paso 2: Cerrar completamente la app
- Toca el botón "Atrás" varias veces o usa "Cerrar aplicación desde recientes"
- La alarma sigue programada en el sistema

### Paso 3: Verificar los logs (opcional)
```bash
adb logcat | grep -E "AlarmReceiver|ReminderScheduler|BootReceiver"
```

Verás mensajes como:
```
D/ReminderScheduler: === PROGRAMANDO RECORDATORIO ===
D/ReminderScheduler: Hora: 21, Minuto: 0
D/ReminderScheduler: ✓ Alarma exacta programada (Android 6-11)
D/AlarmReceiver: ¡¡¡ ALARMA DISPARADA !!! App abierta o cerrada
D/AlarmReceiver: Notificación mostrada
```

---

## 🔧 Permisos necesarios (ya incluidos):

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />
<uses-permission android:name="android.permission.USE_EXACT_ALARM" />
<uses-permission android:name="android.permission.VIBRATE" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
```

---

## ⚡ Optimizaciones implementadas:

### WakeLock (PowerManager)
```kotlin
val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
val wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, ...)
wakeLock.acquire(15_000L)  // Máximo 15 segundos
```
Garantiza que el dispositivo despierte del modo Doze cuando llega la alarma.

### setExactAndAllowWhileIdle
```kotlin
alarmManager.setExactAndAllowWhileIdle(
    AlarmManager.RTC_WAKEUP,
    calendario.timeInMillis,
    pendingIntent
)
```
Permite que las alarmas se ejecuten incluso en Doze mode desde Android 6.0+

### BroadcastReceiver Exportado
```xml
<receiver
    android:name=".alarm.AlarmReceiver"
    android:enabled="true"
    android:exported="true" />

<receiver
    android:name=".alarm.BootReceiver"
    android:enabled="true"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.BOOT_COMPLETED" />
        <action android:name="android.intent.action.QUICKBOOT_POWERON" />
    </intent-filter>
</receiver>
```
Exportado=true permite que el sistema dispare estas alarmas incluso sin abrir la app.

---

## 🔍 Diagnóstico de problemas:

### Si las alarmas NO se disparan:

1. **Verifica que esté activada la alarma:**
   ```bash
   adb shell dumpsys alarm | grep ExpenseTracker
   ```
   Deberías ver la alarma listada.

2. **Verifica los permisos:**
   ```bash
   adb shell pm dump com.example.expensetracker | grep permission
   ```

3. **Revisa los logs:**
   ```bash
   adb logcat | grep ReminderScheduler
   ```
   Busca mensajes como:
   - "PROGRAMANDO RECORDATORIO" ✓
   - "Alarma exacta programada" ✓
   - "SecurityException" ✗

4. **Si tienes modo Doze activo:**
   - La app podría no llamar a setExactAndAllowWhileIdle
   - Verifica el nivel de Android: `adb shell getprop ro.build.version.release`

### Si la notificación aparece solo cuando la app está abierta:

Esto sugiere un problema con el canal de notificaciones o permisos.

1. Verifica que POST_NOTIFICATIONS esté permitido:
   ```bash
   adb shell pm dump com.example.expensetracker | grep POST_NOTIFICATIONS
   ```

2. Limpia el cache de la app:
   ```bash
   adb shell pm clear com.example.expensetracker
   ```

3. Desinstala y reinstala:
   ```bash
   adb uninstall com.example.expensetracker
   adb install app-debug.apk
   ```

---

## 📁 Archivos modificados:

1. **AlarmReceiver.kt** - Agregado WakeLock y logging detallado
2. **ReminderScheduler.kt** - Mejorado con manejo de múltiples versiones de Android y logging
3. **BootReceiver.kt** - Restauración de alarmas al reiniciar, con logging
4. **AndroidManifest.xml** - Agregados permisos y receivers exportados

---

## 🚀 Instalación:

```bash
cd c:\Users\ADM-DGIP\AndroidStudioProjects\ExpenseTracker
gradlew assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

---

**Nota importante:** Las alarmas funcionan a nivel del sistema operativo Android, no dependen de que la app esté abierta. El AlarmManager es responsable de disparar la alarma exactamente a la hora programada, incluso si:
- ❌ La app está cerrada
- ❌ El teléfono está en modo Doze
- ❌ El dispositivo fue reiniciado
