# RETUMBERO RD — LM Produce

**RETUMBERO RD** (`com.lmproduce.retumberord`) es un reproductor de música y video local profesional para Android construido en Kotlin y Jetpack Compose con tema oscuro y acento naranja-rojo (`#FF4D1A`), diseñado para reproducir exclusivamente la música y videos guardados en tu teléfono (**sin radio, sin emisoras y sin streaming**).

## Las 32 pantallas y funciones incluidas

### Pantallas principales y DSP (1–10)
1. **Inicio — Control**: panel estilo radio de carro con perilla giratoria de volumen, pantalla dot-matrix (`TELÉFONO — MP3`), botones `BASS`, `EQ`, `USB` y `SRC`, controles de pista, acceso rápido a Herramientas y lista de canciones locales.
2. **Reproductor**: carátula grande, visualizador de barras en vivo, letra incrustada opcional, controles completos (aleatorio, repetir, favorito, lista) y menú de herramientas.
3. **Ecualizador (10 bandas reales)**: bandas de `31 Hz` a `16 kHz` con filtros Biquad + rampas suaves, curva de respuesta en vivo, presets (`Personalizado`, `Bajos Potentes`, `Bachata`, `Merengue`, `Urbano`, `Balada`, `Plano`), Refuerzo de bajos, Virtualizador e interruptor real de encendido/apagado (apagado = sonido original).
4. **Efectos de sonido**: `MODO RETUMBE`, Refuerzo de bajos, Sonido envolvente, Reverberación (`Sala` / `Placa` / `Hall`), Amplificador de volumen, Compresor nocturno y Balance Izquierda/Derecha.
5. **Biblioteca**: buscador en tiempo real, pestañas `Canciones`, `Álbumes`, `Artistas` y `Listas`, menú de canción y mini-reproductor fijo.
6. **Ajustes**: sonido y protección de bocinas (limitador silencioso, advertencia de nivel peligroso, rampas suaves, límite seguro de volumen, volumen parejo), reproducción (fundido cruzado, sin pausas, temporizador, pantalla encendida, agitar para cambiar, letras, calidad, orden, notificaciones) y restablecer valores de fábrica.
7. **Modo Fiesta**: visualizador a pantalla completa con anillos de espectro y barras radiales al ritmo de los bajos y pantalla siempre encendida.
8. **Prueba de bocinas**: generador de ondas senoidales y barrido `20–100 Hz` con `AudioTrack`, canales `Izquierda` / `Derecha`, tonos rápidos y medidor de salida.
9. **Crear tono**: extracción de onda de canciones locales, marcadores arrastrables de inicio/fin, vista previa y guardado en `/Ringtones/RETUMBERO/` como tono de llamada o notificación.
10. **Modo Carro**: interfaz horizontal (landscape) con botones gigantes y accesos directos a `Ecualizador` y `Modo Retumbe`.

### Entrada y 20 funciones nuevas (11–32)
11. **Conexión y bajo**: cadena de audio visual (`Teléfono → Radio → Amplificador → Subwoofer`), `MODO SUBWOOFER` (`30–60 Hz`), nivel y dispositivos Bluetooth/cableados reales.
12. **Bienvenida (Splash)**: logo animado de llama + nota musical y barras naranjas.
13. **Tutorial interactivo («Luis Miguel»)**: guía de 4 pasos en el primer inicio resaltando cada zona de la pantalla principal.
14. **Editar canción**: modifica título, artista, álbum, género, año y cambia la portada con una foto del teléfono.
15. **Limpiar duplicados**: detecta copias repetidas en el teléfono y permite borrarlas de forma segura mediante MediaStore.
16. **Compartir canción**: envío por WhatsApp, Telegram, Bluetooth, Mensajes, otros apps o guardar copia.
17. **Grabadora de voz**: graba audios `.m4a` locales con forma de onda en vivo y reproducción integrada.
18. **Velocidad y tono**: cambia velocidad (`0.5x`–`2.0x`) y tono (`-6` a `+6` semitonos) en vivo con Media3.
19. **Copia de seguridad**: exporta y restaura listas, ecualizador, efectos y ajustes en un archivo `.json`.
20. **Despertador musical**: alarma programada con `AlarmManager`, selector de días, canción elegida, subida gradual de volumen y pantalla de alarma sonando con posponer.
21. **Mis carpetas**: explora las carpetas locales de música con reproducción directa.
22. **Videos**: reproduce videos del teléfono pasando su audio por el ecualizador y efectos de Retumbero RD.
23. **Volumen parejo**: análisis RMS local para nivelar el volumen entre canciones.
24. **Carpetas ocultas**: oculta carpetas de audios de mensajería o tonos de la biblioteca.
25. **Enviar a la TV**: detección de rutas inalámbricas con `MediaRouter` y acceso a transmitir pantalla.
26. **Android Auto**: servicio `MediaLibraryService` integrado con vista previa y botones rápidos para el vehículo.
27. **Portadas automáticas**: busca carátulas faltantes en MusicBrainz / Cover Art Archive (**única función que usa internet**).
28. **Convertidor**: convierte canciones sin internet a `AAC`, `OGG`, `WAV` o `MP3` dentro de `/Music/RETUMBERO/`.
29. **Agita para cambiar**: sensor acelerómetro (1 agite = siguiente, 2 agites = anterior) con sensibilidad ajustable.
30. **Lo último que sonó**: historial cronológico (`Hoy`, `Ayer`, `Anteriores`).
31. **Sigue donde ibas**: retoma canciones o audios largos en el segundo exacto donde los pausaste.
32. **Mini reproductor flotante**: ventana flotante arrastrable sobre otras aplicaciones.

## Compilación automática en GitHub Actions

El proyecto incluye el Gradle Wrapper completo (`gradlew`, `gradlew.bat`, `gradle/wrapper/`) y `.github/workflows/build.yml` (`./gradlew assembleDebug` y `./gradlew testDebugUnitTest` con JDK 17).
