# Fragua

Elige una app, una hora y los días. A esa hora Fragua abre la app por ti (o te avisa para abrirla)
y apunta la forja del día. Con los días seguidos, el hábito se **templa**: hierro frío → al rojo →
paja → bronce → púrpura → azul templado (21 días).

## Compilar el APK (GitHub Actions)

1. Sube esta carpeta a un repositorio de GitHub (rama `main`).
2. Pestaña **Actions** → ejecución **Build APK** → abajo, en *Artifacts*: **Fragua-debug-apk**.
3. Descomprime e instala `app-debug.apk` (permite "instalar apps desconocidas" si el móvil lo pide).

El workflow instala Gradle 8.10.2 y JDK 17 por su cuenta; no hay `gradlew` en el repo.
Para compilar en local: `gradle :app:assembleDebug` (o `gradle wrapper --gradle-version 8.10.2` una vez).

El APK se firma con `app/fragua.keystore` (clave de **depuración**, fija): cada APK nuevo se instala
encima del anterior sin perder las forjas. No la uses para publicar en Play Store.

## Primera vez en el móvil

La tarjeta **Prepara la fragua** de la pantalla de inicio muestra lo que falta y lo activa con un toque:

| Permiso | Para qué |
|---|---|
| Notificaciones | El aviso de cada forja (Android 13+) |
| Alarmas exactas | Que salte a la hora en punto (Android 12/12L; en 13+ ya viene concedido) |
| Mostrar sobre otras apps | Abrir la app **sola**, sin tocar el aviso |
| Batería sin restricciones | Que el sistema no duerma a Fragua (algunos fabricantes son agresivos) |

Sin "Mostrar sobre otras apps", Android 10+ no deja abrir una app desde segundo plano:
llega un aviso (a pantalla completa si el móvil está bloqueado) y al tocarlo se abre la app.

## Probar en menos de un minuto

Nueva forja → elige cualquier app → **Probar en 10 s** → bloquea el móvil o sal de Fragua.
Las pruebas no cuentan como forja del día.

## Estructura

```
app/src/main/java/app/fragua/
  data/     Habit (lógica pura), HabitStore, JSON
  system/   Scheduler (alarmas), AlarmReceiver, BootReceiver, Launcher, LaunchActivity, Setup
  ui/       Theme, Temper (racha), Home, Editor, AppPicker, Components
app/src/main/res/
  drawable/ iconos vectoriales propios (ic_*.xml) y capas del icono de la app
  mipmap-anydpi-v26/ icono adaptable (con versión monocroma para iconos temáticos)
  font/     Barlow y Barlow Condensed (licencia OFL en /licenses)
```
