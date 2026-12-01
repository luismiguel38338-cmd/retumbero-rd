# RETUMBERO RD — LM Produce

**RETUMBERO RD** es un reproductor de música local profesional para Android construido en Kotlin y Jetpack Compose con estética oscura y acento naranja-rojo (`#FF4D1A`), diseñado exclusivamente para reproducir archivos de audio almacenados en el teléfono (MediaStore), **sin internet, sin radio y sin streaming**.

## Las 10 pantallas incluidas

1. **Inicio — Control**: panel estilo radio de carro con perilla giratoria de volumen, pantalla dot-matrix (`TELÉFONO — MP3`), botones `BASS`, `EQ`, `USB` y `SRC`, controles de pista y lista de canciones locales.
2. **Reproductor**: carátula grande, visualizador de barras en vivo, letra incrustada local opcional, controles completos (aleatorio, repetir, favorito) y barra rápida.
3. **Ecualizador (10 bandas reales)**: bandas de `31 Hz` a `16 kHz` con curva de respuesta en vivo, presets (`Personalizado`, `Bajos Potentes`, `Bachata`, `Merengue`, `Urbano`, `Balada`, `Plano`), perillas de Refuerzo de bajos y Virtualizador, e interruptor general en tiempo real.
4. **Efectos de sonido**: `MODO RETUMBE` para bajos extremos, Refuerzo de bajos (%), Sonido envolvente (%), Reverberación (`Sala` / `Placa` / `Hall`), Amplificador de volumen (%), Compresor nocturno y Balance Izquierda/Derecha.
5. **Biblioteca**: buscador en tiempo real, pestañas `Canciones`, `Álbumes`, `Artistas` y `Listas`, indicador animado de pista activa y mini-reproductor fijo.
6. **Ajustes**: tema, color de acento, ecualizador siempre activo, reproducción sin pausas, fundido cruzado, temporizador de apagado, letras, calidad de audio, orden y notificaciones.
7. **Modo Fiesta**: visualizador a pantalla completa con anillos de espectro y barras radiales naranja/rojo/magenta al ritmo de los bajos (`Visualizer` + FFT PCM) y pantalla siempre encendida.
8. **Prueba de bocinas**: generador de ondas senoidales y barrido de `20–100 Hz` con `AudioTrack`, prueba independiente `Izquierda` / `Derecha`, tonos rápidos (`30`–`100 Hz` y `1 kHz`), medidor de salida en dB y arranque seguro a volumen bajo.
9. **Crear tono**: extracción de onda de cualquier canción local, marcadores arrastrables de inicio/fin, vista previa del recorte y exportación a `/Ringtones/RETUMBERO/` como tono de llamada, notificación o archivo guardado.
10. **Modo Carro**: interfaz horizontal (landscape) con botones gigantes, barra de progreso amplia, accesos directos a `Ecualizador` y `Modo Retumbe`, y pantalla siempre encendida.

## Compilación automática en GitHub (GitHub Actions)

El repositorio incluye el Gradle Wrapper completo (`gradlew`, `gradlew.bat`, `gradle/wrapper/`) y el flujo `.github/workflows/build.yml` listo para compilar en `ubuntu-latest` (incluso si al subir el repo faltara `gradlew` o `debug.keystore`, el flujo los genera automáticamente con Gradle `9.3.1`):

1. Sube el proyecto completo a un repositorio en GitHub.
2. En cada `push` o `pull_request` hacia `main` / `master` (o manualmente desde la pestaña **Actions → Build Retumbero RD Android APK → Run workflow**), GitHub Actions ejecutará:
   - `./gradlew assembleDebug --no-daemon`
   - `./gradlew testDebugUnitTest --no-daemon`
3. Al finalizar, descarga el APK desde la sección **Artifacts** (`retumbero-rd-debug-apk`).

---
*Retumbero RD versión 1.0 — Hecho por LM Produce.*
