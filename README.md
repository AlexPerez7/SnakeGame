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
- **Gráficos Pixel Art 16-bit:** sprites `8×8` diseñados a mano (cabeza con lengua bífida animada y ojos expresivos, cuerpo escamado con giros exactos, cola afilada, manzana sombreada, fruta dorada y muros de piedra), renderizado VSYNC fluido sin parpadeos y popups/partículas pixeladas al comer.
- **3 modos de juego con récord independiente:** `PORTAL` (bordes infinitos), `MUROS` (bordes sólidos) y `LABERINTO` (obstáculos de ladrillo 16-bit dentro de la arena).
- **Fruta dorada con tiempo límite y Combos (`x2` a `x4`):** cada 5 manzanas aparece una fruta dorada (`+3×combo`) con barra de cuenta regresiva; encadenar frutas rápido multiplica el puntaje.
- **Sonido Chiptune 8-bit/16-bit sintetizado en código** (con botón de silencio `SFX` guardado en preferencias) + respuesta háptica.
- **Controles instantáneos:** gestos **swipe** rápidos + **cruceta táctil sin latencia** (dispara al tocar) y soporte de teclado físico (`WASD`, flechas, `Espacio`, `R`, `M`).
- Pausa manual y pausa automática al ir a segundo plano.

### Cómo abrir y compilar
1. Abre la carpeta `android/` en **Android Studio** (JDK 17+ y Android SDK 35).
2. Espera la sincronización de Gradle y presiona **Run** para ejecutarlo en un emulador o teléfono físico.

También puedes ejecutar las pruebas unitarias y generar el APK optimizado desde la terminal:
```bash
cd android
./gradlew testDebugUnitTest assembleRelease
```
El APK optimizado quedará en `android/app/build/outputs/apk/release/app-release.apk`.