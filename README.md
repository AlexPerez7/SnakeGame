# SnakeGame
El clásico Juego de Snake disponible en **Python (Pygame)** y **Android (Kotlin + Jetpack Compose)**.

## Versión Python

Instalación:
```bash
git clone https://github.com/AlexPerez7/SnakeGame.git
```

Requerimientos:
```
pygame
```

Uso:
```bash
python SnakeGame.py
```

Captura de pantalla:
![Captura de pantalla](Snake.png)

## Versión Android (`android/`)

Aplicación nativa en **Kotlin** y **Jetpack Compose (Material 3)** ubicada en la carpeta [`android/`](android/).

### Características
- Controles táctiles por gestos (**swipe**) sobre el tablero + **pad direccional** opcional (también soporta teclado físico/emulador: flechas, `WASD`, `Espacio` para pausar y `R` para reiniciar).
- Buffer de entrada para giros rápidos consecutivos y protección contra reversa accidental.
- Puntaje en vivo, velocidad progresiva y **récord persistente** guardado en el dispositivo.
- Selector de modo de bordes: **Infinitos** (como la versión original en Python) o **Sólidos**.
- Pausa manual y pausa automática al enviar la app a segundo plano.
- Respuesta háptica al comer, girar o terminar la partida.

### Cómo abrir y compilar
1. Abre la carpeta `android/` en **Android Studio** (JDK 17+ y Android SDK 35).
2. Espera la sincronización de Gradle y presiona **Run** para ejecutarlo en un emulador o teléfono físico.

También puedes ejecutar las pruebas unitarias y generar el APK de depuración desde la terminal:
```bash
cd android
./gradlew testDebugUnitTest assembleDebug
```
El APK generado quedará en `android/app/build/outputs/apk/debug/app-debug.apk`.