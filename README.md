# RETUMBERO RD — LM Produce

**RETUMBERO RD** (`com.lmproduce.retumberord`) es un reproductor de música y video local profesional para Android construido en Kotlin y Jetpack Compose con tema oscuro y acento naranja-rojo (`#FF4D1A`), diseñado para reproducir exclusivamente la música y videos guardados en tu teléfono (**sin radio, sin emisoras y sin streaming**).

## Las 55 pantallas y funciones incluidas

### Pantallas principales y DSP (1–10)
1. **Inicio — Control realista**: frente de radio automotriz estilo «Car Audio» con pantalla dot-matrix LCD (`TELÉFONO — MP3`, reloj y nivel en vivo), perilla giratoria táctil de volumen, botones `BASS`, `EQ`, `USB`, `SRC`, accesos rápidos a `El Bajo`, `Modo Carro`, `Modo Fiesta` y lista rápida de canciones locales.
2. **Reproductor**: carátula grande, visualizador de barras en vivo, letra incrustada opcional, Mini Ecualizador desplegable en vivo (`Graves`, `Medio-bajos`, `Medios`, `Medio-agudos`, `Brillo`), atajos a `Repetir tramo A–B` y `Modo Pista`, controles completos y menú de herramientas.
3. **Ecualizador (10 bandas y Modo PRO de 31 bandas)**: modo clásico de 10 bandas (`31 Hz`–`16 kHz`) o **Modo PRO** de **31 bandas ISO** (`20 Hz`–`16 kHz`) con filtros Biquad + rampas suaves, curva de respuesta en vivo, presets (`Personalizado`, `Bajos Potentes`, `Bachata`, `Merengue`, `Urbano`, `Balada`, `Plano`), acceso directo a EQ por canción, EQ por género y Analizador RTA, e interruptor real de encendido/apagado (apagado = sonido original).
4. **Efectos de sonido**: `MODO RETUMBE`, Refuerzo de bajos, Sonido envolvente, Reverberación (`Sala` / `Placa` / `Hall`), Amplificador de volumen, Compresor nocturno, Modo Pista y Balance Izquierda/Derecha.
5. **Biblioteca moderna**: buscador en tiempo real, acceso directo de **Buscar con la voz**, pestañas `Canciones`, `Álbumes`, `Artistas` y `Listas`, filtros rápidos y acceso directo a ordenar biblioteca y explorar géneros.
6. **Ajustes**: sonido y protección de bocinas (limitador silencioso, advertencia de nivel peligroso, rampas suaves, límite seguro de volumen, volumen parejo), herramientas inteligentes (EQ por canción, EQ automático por género, pausa al desconectar, memoria de volumen por salida, botones del audífono, modo bolsillo, escaneo automático, control sin tocar) y restablecer valores de fábrica.
7. **Modo Fiesta**: visualizador a pantalla completa con anillos de espectro y barras radiales al ritmo de los bajos y pantalla siempre encendida.
8. **Prueba de bocinas**: generador de ondas senoidales y barrido `20–100 Hz` con `AudioTrack`, canales `Izquierda` / `Derecha`, tonos rápidos y medidor de salida.
9. **Crear tono**: extracción de onda de canciones locales, marcadores arrastrables de inicio/fin, vista previa y guardado en `/Ringtones/RETUMBERO/` como tono de llamada o notificación.
10. **Modo Carro**: interfaz horizontal (landscape) con botones gigantes y accesos directos a `Ecualizador` y `Modo Retumbe`.

### Entrada, herramientas y funciones avanzadas (11–32)
11. **Conexión y bajo**: cadena de audio visual (`Teléfono → Radio → Amplificador → Subwoofer`), `MODO SUBWOOFER` (`30–60 Hz`), nivel, dispositivos Bluetooth/cableados reales y enlace directo a **El Bajo en vivo**.
12. **Bienvenida (Splash)**: ícono adaptativo bocina con flama naranja-rojo sobre fondo carbón y animación inicial.
13. **Tutorial interactivo («Luis Miguel»)**: guía de 4 pasos en el primer inicio resaltando cada zona de la pantalla principal.
14. **Editar canción**: modifica título, artista, álbum, género, año y cambia la portada con una foto del teléfono.
15. **Limpiar duplicados**: detecta copias repetidas en el teléfono y permite borrarlas de forma segura mediante MediaStore.
16. **Compartir canción**: envío por WhatsApp, Telegram, Bluetooth, Mensajes, otras apps o guardar copia.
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

### Gran actualización: audio profesional, sensores y control total (33–54)
33. **Equipo Musicólogo**: preset maestro calibrado para equipo completo, bajos profundos y brillo definido.
34. **Ecualizador PRO de 31 bandas**: edición precisa de `20 Hz` a `16 kHz` sincronizada con el modo de 10 bandas.
35. **EQ diferente por canción**: guarda una curva personalizada por canción y la aplica automáticamente al reproducirla.
36. **Buscar con la voz**: búsqueda por voz en español (`SpeechRecognizer`) para encontrar canciones, artistas o álbumes al instante.
37. **Control sin tocar (sensor)**: cambia de canción pasando la mano cerca del sensor de proximidad sin tocar la pantalla.
38. **Analizador del equipo (RTA)**: mide el sonido con el micrófono en 31 bandas en tiempo real, da hasta 3 consejos claros en español y aplica la curva sugerida.
39. **Micrófono en vivo**: canta o anima sobre tu música con baja latencia, Eco, Reverberación y detector de pitido/acople.
40. **Quitar la voz (Modo Pista)**: cancelación estéreo del canal central conservando graves y batería para cantar encima.
41. **Explorar por género**: tarjetas visuales por género (`Bachata`, `Merengue`, `Salsa`, `Urbano`, `Dembow`, etc.) con conteo y reproducción inmediata.
42. **Repetir un pedazo (Bucle A–B)**: marca puntos `A` y `B` sobre la onda real de la canción para repetir estribillos o solos.
43. **Widget de pantalla de inicio (`4×2` y `4×1`)**: widgets nativos interactivos que pueden fijarse desde la guía integrada.
44. **EQ automático por género**: asocia automáticamente un preset de ecualizador distinto a cada género musical.
45. **Temporizador de sueño completo**: cuenta regresiva, «Al terminar esta canción» y bajada gradual de volumen.
46. **Pausar al desconectar**: pausa automáticamente al desenchufar audífonos de cable o desconectar Bluetooth, con reanudación opcional.
47. **Encontrar canciones nuevas**: re-escaneo de `MediaStore` con lista de incorporaciones recientes listas para sonar.
48. **Memoria de volumen por salida**: recuerda y restaura el nivel de volumen para audífonos de cable, Bluetooth, radio del carro o bocina del teléfono.
49. **Cortar canción**: recorta fragmentos de cualquier canción local y guarda el corte limpio en `/Music/RETUMBERO/`.
50. **Ordenar biblioteca**: 6 criterios de ordenamiento instantáneos (`Nombre A–Z`, `Artista`, `Álbum`, `Fecha más nueva`, `Duración` y `Tamaño`).
51. **Botones del audífono**: soporte de toques múltiples en controles de cable/Bluetooth (1 = Pausa/Play, 2 = Siguiente, 3 = Anterior) con área de prueba en vivo.
52. **Mini Ecualizador en el reproductor**: control rápido de 5 bandas macro dentro de la pantalla del Reproductor.
53. **Modo bolsillo**: bloqueo anti-toques accidentales en pantalla cuando la música está sonando en el bolsillo.
54. **El Bajo**: visualización 3D/vectorial en vivo de dos bocinas subwoofer pulsando con la energía real de los bajos (`20–120 Hz`).
55. **Procesador en Vivo («Epic Bass»)**: excepción visual aprobada en cristal azul oscuro con **Panel CRISTAL FFT (`30–150 Hz`)** sobre audio ya procesado, medidores `Grave` / `Pico` y lectura real de **`LIMITER GR dB`**, franja **RETUMBE · TUBE-58** (saturación cálida `Tube`, `Calidez` y 5 perillas de EQ enlazadas a la cadena real de 10 bandas), **Radio Pioneer central** con marquesina y aro luminoso reactivo al bajo, y **Bass Restorer** (`Sweep` `40–110 Hz`, `Wide`, `Level`) por debajo de la Protección de bocinas.

## Compilación automática en GitHub Actions

El proyecto incluye el Gradle Wrapper completo (`gradlew`, `gradlew.bat`, `gradle/wrapper/`) y `.github/workflows/build.yml` con JDK 21 (`temurin`), ejecutando `./gradlew assembleDebug` y `./gradlew testDebugUnitTest`.
