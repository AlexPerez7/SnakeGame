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
- **Vista horizontal inmersiva** (`sensorLandscape`) diseñada tipo consola portátil retro: HUD pixelado izquierdo, arena panorámica `24×18` al centro y cruceta táctil a la derecha.
- **Gráficos Pixel Art 16-bit:** sprites `8×8` diseñados a mano (cabeza con lengua bífida animada y ojos expresivos, cuerpo escamado con giros exactos, cola afilada y manzana sombreada con brillo), movimiento suave alineado a micro-píxeles, césped pixelado con detalles y partículas cuadradas al comer.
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