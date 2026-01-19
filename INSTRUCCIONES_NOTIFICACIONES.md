# Instrucciones para Notificaciones

## ✅ Cambios Implementados

### 1. Notificaciones con la app cerrada
- ✅ Se usa `AlarmManager.setAlarmClock()` que tiene máxima prioridad
- ✅ El `BroadcastReceiver` se ejecuta incluso con la app completamente cerrada
- ✅ La alarma se reprograma automáticamente cada día después de dispararse

### 2. Sonido en las notificaciones
- ✅ Cambiado el ID del canal de notificaciones a `expense_reminder_v2`
- ✅ El canal antiguo se elimina automáticamente
- ✅ Nuevo canal con configuración correcta de sonido y vibración
- ✅ `AudioAttributes` configurado con `USAGE_NOTIFICATION_RINGTONE` para garantizar el sonido

## 🔧 Solución al problema de sonido

**IMPORTANTE**: Si instalaste la app anteriormente y el sonido no funciona:

### Opción 1: Desinstalar y reinstalar (Recomendado)
```bash
adb uninstall com.example.expensetracker
adb install app/build/outputs/apk/release/app-release.apk
```

### Opción 2: Limpiar datos de la app manualmente
1. Ve a Configuración → Aplicaciones
2. Busca "Mis Gastos" o "ExpenseTracker"
3. Toca en "Almacenamiento"
4. Presiona "Borrar datos" o "Borrar caché"
5. Reinicia la app

### Opción 3: Eliminar el canal de notificaciones manualmente
1. Mantén presionada una notificación de la app (cuando llegue)
2. Toca el ícono de configuración (⚙️)
3. Elimina el canal "Recordatorios" antiguo si existe
4. La app creará el nuevo canal "Recordatorios de Gastos" con sonido

## 📱 Verificar que funciona

### Probar notificaciones inmediatamente
Para probar sin esperar a la hora programada, puedes modificar temporalmente la hora en el código:

1. En `MainActivity.kt`, cambia la hora inicial a 1-2 minutos en el futuro
2. Reinstala la app
3. Espera 1-2 minutos
4. Deberías recibir la notificación con sonido y vibración

### Verificar permisos
La app necesita estos permisos (ya incluidos en el manifest):
- ✅ `POST_NOTIFICATIONS` (Android 13+)
- ✅ `SCHEDULE_EXACT_ALARM` (Android 12+)
- ✅ `USE_EXACT_ALARM`
- ✅ `VIBRATE`

## 🐛 Si aún no funciona

### El sonido no se escucha
1. Verifica que el volumen de notificaciones no esté silenciado
2. Revisa si el modo "No molestar" está activado
3. Verifica la configuración del canal:
   - Configuración → Apps → Mis Gastos → Notificaciones
   - Toca en "Recordatorios de Gastos"
   - Asegúrate de que el sonido esté activado

### La notificación no llega con la app cerrada
1. Verifica que la app no esté en optimización de batería agresiva:
   - Configuración → Batería → Optimización de batería
   - Busca "Mis Gastos" y selecciona "No optimizar"
2. En algunos fabricantes (Xiaomi, Huawei, etc.):
   - Ve a Configuración → Aplicaciones → Mis Gastos
   - Busca "Inicio automático" y actívalo
   - Busca "Ejecutar en segundo plano" y actívalo

## 🎯 Características Actuales

- **Sonido**: Tono de notificación predeterminado del sistema
- **Vibración**: Patrón [0ms, 500ms, pausa 200ms, 500ms]
- **Prioridad**: Alta (aparece en pantalla de bloqueo)
- **Repetición**: Diaria a la hora configurada
- **Funciona con**: App cerrada, Doze mode, optimización de batería
