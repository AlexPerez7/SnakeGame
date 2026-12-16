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
- **Vista horizontal inmersiva** (`sensorLandscape`) diseñada tipo consola portátil: HUD izquierdo, arena panorámica `24×18` al centro y controles táctiles a la derecha.
- **Gráficos fluidos a 60 FPS:** interpolación suave del movimiento, tablero ajedrezado con iluminación ambiental, serpiente orgánica 3D con sombreado, ojos que miran hacia la manzana, lengua animada, manzana luminosa y explosión de partículas al comer.
- Controles táctiles por gestos (**swipe**) + **pad direccional** ergonómico opcional (también soporta teclado físico/emulador: flechas, `WASD`, `Espacio` para pausar y `R` para reiniciar).
- Buffer de entrada para giros rápidos consecutivos y protección contra reversa accidental.
- Puntaje en vivo, barra de velocidad progresiva y **récord persistente** guardado en el dispositivo.
- Selector de modo de bordes: **Infinitos** (como la versión original en Python) o **Sólidos**.
- Pausa manual, pausa automática al ir a segundo plano y respuesta háptica.

### Cómo abrir y compilar
1. Abre la carpeta `android/` en **Android Studio** (JDK 17+ y Android SDK 35).
2. Espera la sincronización de Gradle y presiona **Run** para ejecutarlo en un emulador o teléfono físico.

También puedes ejecutar las pruebas unitarias y generar el APK optimizado desde la terminal:
```bash
cd android
./gradlew testDebugUnitTest assembleRelease
```
El APK optimizado quedará en `android/app/build/outputs/apk/release/app-release.apk`.