# RETUMBÓN RD — LM Produce

**RETUMBÓN RD** (`com.lmproduce.retumbonrd`, versión `1.0`) es un reproductor de música local con **DSP profesional en tiempo real** para Android, construido en **Kotlin + Jetpack Compose + Media3 (ExoPlayer)** con estilo **negro puro (`#000000`) + rojo carmesí (`#E51919` / `#FF3636`)**, 100 % en español.

Reproduce **exclusivamente música guardada en el teléfono** mediante `MediaStore` — **sin radio, sin emisoras y sin streaming**.

---

## Las pantallas principales + flujo de entrada

Flujo al **primer inicio** (cero reproductor ni controles visibles hasta completarlo):
**`BIENVENIDA CON LOGO ANIMADO (~1,5 s)` → `TÉRMINOS Y CONDICIONES` → `CUENTA` → `CONFIGURACIÓN INICIAL` → `BIBLIOTECA`**

Inicios posteriores (cuando los términos, la cuenta y la configuración inicial ya fueron completados):
**`BIENVENIDA CON LOGO ANIMADO (~1,5 s)` → `BIBLIOTECA`**

Barra fija inferior en pantallas principales: **`INICIO · MI MÚSICA · BUSCAR · DSP · AJUSTES`**

1. **BIENVENIDA** (`SplashScreen`): logo animado (escala, pulso y barrido de luz) sobre fondo negro puro, «RETUMBÓN RD», «POTENCIA PARA TU MÚSICA» y «Tecnología de reconstrucción de bajos». Dura ~1,5 segundos, se salta con un toque y no bloquea: la biblioteca carga por detrás y el fondo de ventana con la marca evita cualquier pantalla negra al arrancar.
2. **TÉRMINOS Y CONDICIONES** (`TermsConditionsScreen`): tarjeta oscura con viñetas sobre música 100 % local, privacidad sin nube ni recolección de datos y advertencia de volumen seguro; casilla `«Acepto los términos y la política de privacidad»` y botón `«ACEPTAR Y CONTINUAR»` desactivado hasta marcar la casilla.
3. **CUENTA** (`AccountOnboardingScreen`): «Tu cuenta» con **Continuar con Google**, **Crear cuenta** / **Ya tengo cuenta — Entrar** con correo y contraseña, o **Continuar sin cuenta**. Solo en el primer inicio (o al rehacer la configuración inicial).
4. **CONFIGURACIÓN INICIAL** (`InitialSetupScreen`): `«CONFIGURA TU APP — Solo la primera vez»` con 5 interruptores rojos (`Permitir acceso a mi música`, `Motor de bajo activado`, `Límite de volumen seguro 90%`, `Protección de bocinas`, `Buscar portadas automáticamente`) y botón `«EMPEZAR A ESCUCHAR»`.
5. **BIBLIOTECA** (`LibraryScreen` — pestaña `MI MÚSICA`): tarjetas limpias (`REPRODUCIR TODO` en orden, `ALEATORIO`, `LISTAS`, `CANCIONES` con chip `Favoritos`, `ARTISTAS`, `ÁLBUMES` y `ALTA RESOLUCIÓN` con detección FLAC/WAV/ALAC/24-bit), búsqueda y filtros optimizados fuera del hilo principal para +10 000 canciones.
6. **REPRODUCTOR** (`PlayerScreen` — pestaña `INICIO`): portada grande, título y artista, barra roja de progreso, controles completos (`Aleatorio`, `Anterior`, `Pausa/Reproducir`, `Siguiente`, `Repetir`) y accesos directos a `DSP` y `ECUALIZADOR`.
7. **DSP — MOTOR DE BAJO** (`BassEngineScreen` — pestaña `DSP`): pastilla `MOTOR DE BAJO ACTIVO`, porcentaje grande `0–100%`, perilla metálica `INTENSIDAD`, medidor de nivel en vivo de 24 barras rojas y perillas `CORTE` (`35–80 Hz`, ref. `45 Hz`) y `ANCHO` (`0–100%`, ref. `50%`).
8. **EQ 31 BANDAS** (`EqualizerScreen`): todas las **31 bandas ISO** (`20 Hz – 20 kHz`, rango `+8 / 0 / -8 dB`) en una sola rejilla continua con desplazamiento horizontal, pre-amplificador anti-distorsión automático, interruptor maestro y 6 presets exactos (`Plano`, `Bajo`, `Musicólogo`, `Bachata`, `Dembow`, `Personalizado`).
9. **EFECTOS ESPACIALES** (`EffectsScreen`): acceso `← DSP RACK` / `SALIDA`, tarjeta `REFUERZO DE BAJO / REVERB` (`14 MS PRE-DELAY · 4 COMB + 2 ALL-PASS` tipo Schroeder) y tarjeta `MEJORADOR / EXPANSOR ESTÉREO` (`35 MS PRE-DELAY · RT60 1.5–2 S` con amortiguación HF y limitador wet).
10. **AJUSTES** (`SettingsScreen` — pestaña `AJUSTES`): las 9 opciones útiles con interruptores rojos (`Motor de bajo activado`, `Protección de bocinas`, `Límite de volumen seguro 90%`, `Cambios suaves`, `Fundido cruzado`, `Reproducción sin pausas`, `Temporizador`, `Mantener pantalla encendida`, `Restablecer ajustes`), más acceso rápido a `Ver los términos` y `Rehacer configuración inicial`, sin selectores de temas ni texto de versión al pie.

---

## Arquitectura DSP en tiempo real y optimización

- **Cero asignaciones en vivo**: `RetumberoAudioProcessor` procesa buffers PCM de 16 bits con pools rotativos y líneas de retardo circular pre-asignadas hasta 192 kHz, sin asignaciones en el hilo de audio (`queueInput`).
- **Protección de bocinas y límite seguro**: limitador brick-wall final + rampa suave anti-chasquidos en todos los filtros Biquad + aviso automático de nivel peligroso.
- **Rendimiento para bibliotecas masivas (+10 000 canciones)**: escaneo progresivo por lotes en `Dispatchers.IO`, filtros/ordenamientos en `Dispatchers.Default`, caché acotada de carátulas en `Coil` (15 % RAM + 48 MB en disco) y salto automático seguro ante archivos dañados.
- **Herramientas adicionales incluidas**: Modo Fiesta, Prueba de Bocinas (`AudioTrack`), Crear Tono / Cortador de Canciones, Modo Carro, Grabadora de Voz, Bucle A–B, Quita la Voz, Analizador RTA, Control sin Tocar, Modo Bolsillo, Memoria de Volumen por Salida, Android Auto y Widgets `4×2` / `4×1`.

---

## Compilación y pruebas

```bash
gradle assembleDebug
gradle testDebugUnitTest
```

En GitHub Actions el proyecto compila mediante `./gradlew assembleDebug` y `./gradlew testDebugUnitTest` (`.github/workflows/build.yml`).

## Mejoras de la versión 1.4.1

- **Las plantillas de las letras, ahora IGUAL que en el video del dueño:** la hoja «Personalizar» trae las **siete plantillas del video, en su mismo orden y con sus mismos nombres**: **Ancho** (letras blancas muy grandes y anchas, palabra actual en el color de acento), **Chuyin** (fondo rojo vino, letras **doradas**), **Lluvia** (fondo azul grisáceo con rayas de lluvia tenues, letras azul pálido y palabra actual en cian brillante), **Burbuja** (globos de chat), **CRT** (verde retro mono sobre negro), **Prohibida** (fondo negro, letras **rojas** fuertes, palabra actual en blanco) y **Garabato** (letra a mano sobre crema). Las de la casa, **Clásica** y **Neón**, quedan como extras al final.
- **La «Vino» de la v1.4.0 ahora se llama «Chuyin»:** es la misma plantilla con el nombre del video; la clave guardada no cambia, así que quien la tenía elegida la sigue teniendo elegida sin tocar nada.
- **Panel reorganizado como el del video:** cuatro secciones en el mismo orden — **Diseño** (plantillas), **Fondo**, **Texto** (tamaño) y **Sync** (ajuste de ±0,5 s).
- **Sección «Fondo» nueva:** tres opciones guardadas — **Del tema** (el fondo propio de la plantilla), **Negro** (negro puro) y **Transparente** (deja ver el fondo del reproductor, incluida la foto personalizada si hay una puesta).

## Mejoras de la versión 1.4.0

- **Letras animadas con personalización (como el video que enseñó el dueño):** el botón **«Letras»** del reproductor cambia la portada por la letra animada: la línea actual va **grande**, la **palabra que suena se resalta** en el color de acento y la lista se desplaza sola siguiendo la canción. Tocar la letra (o el chip «Personalizar») abre la hoja de personalización.
- **Fuentes de letra 100 % locales y honestas:** la letra sale del **archivo `.lrc`** que vive junto a la canción (misma carpeta y mismo nombre, con etiquetas de palabra `<mm:ss.xx>` cuando las trae) o de la **letra incrustada** en el audio si viene en formato LRC. Sin tiempos → se muestra como texto fijo desplazable. Sin letra guardada → aviso honesto que explica cómo agregarla. **Nunca se descarga ni se inventa letra de internet.** Si el archivo no trae tiempos por palabra, la duración de cada línea se reparte entre sus palabras.
- **6 plantillas persistentes** (DataStore), cada una con su fondo, colores y fuente: **Clásica** (blanco sobre oscuro), **Vino** (fondo rojo oscuro, letras doradas), **CRT** (verde retro mono sobre negro), **Burbuja** (globos de chat verdes), **Garabato** (letra a mano sobre crema) y **Neón** (texto con brillo en el color de acento).
- **Tamaño del texto en 3 pasos** (Pequeño / Mediano / Grande) y **ajuste de sincronización global** en pasos de **0,5 s** (de −30 s a +30 s), guardados: si una letra va adelantada o atrasada, se corrige una vez y queda para todas.
- La carga de la letra va siempre protegida: un `.lrc` o una etiqueta dañados jamás tumban la reproducción; simplemente cuentan como «sin letra».

## Mejoras de la versión 1.3.2

- **Corrección del cierre al abrir («RETUMBÓN RD continúa fallando»):** el fondo de ventana de arranque estrenado en la v1.3.1 referenciaba el icono de la app (`@mipmap/ic_launcher`) como mapa de bits, pero en Android 8+ ese icono es adaptativo (un XML, no una imagen) y al inflar el fondo en teléfonos reales la app se cerraba al abrir, siempre. El logo del arranque es ahora un vector propio (`splash_logo.xml`: bocina con ondas en el rojo de la casa) y el fondo ya no toca ningún mipmap.
- **Arranque más rápido:** el logo animado dura ~1,2 s (antes ~1,5 s) y sigue siendo saltable con un toque; nada de la ruta de entrada hace trabajo pesado ni de red antes de la primera pantalla.
- **Blindaje del motor de sonido:** el ecualizador reconstruido acota el índice de canal antes de tocar su estado interno, para que ninguna salida multicanal rara pueda tumbar el hilo de audio.

## Mejoras de la versión 1.3.1

- **La cuenta va al entrar, no escondida en Ajustes:** el primer inicio ahora es **Logo animado → Términos → Cuenta → Configuración Inicial → Biblioteca**. En el paso «Tu cuenta» el usuario nuevo puede **Continuar con Google**, **Crear cuenta** con correo y contraseña o **Ya tengo cuenta — Entrar**, con errores honestos en español bajo el formulario (correo inválido, contraseña de menos de 6, credenciales incorrectas, correo ya registrado). También puede **Continuar sin cuenta**: la app funciona igual y nadie queda atrapado sin servicios de Google o sin internet. El paso se muestra una sola vez (bandera propia guardada); quien ya había terminado el flujo anterior **no** vuelve a verlo. La tarjeta de Cuenta de Ajustes sigue como estaba.
- **Ecualizador reconstruido desde cero (mismo sonido buscado, motor nuevo):** las mismas 31 bandas ISO (20 Hz–20 kHz), el mismo rango ±8 dB y los mismos 15 presets, pero con un motor nuevo (`EqualizerEngine`): coeficientes peaking RBJ calculados con la frecuencia de muestreo real, Q derivado del ancho de banda (1/3 de octava ≈ 4,32; 1 octava ≈ 1,41), ganancias interpoladas en el hilo de audio (~12 ms, sin chasquidos) y **compensación de headroom automática antes de la cascada** según el mayor realce local, que trabaja junto al limitador final. Causas raíz corregidas: antes cada toque del deslizador recomputaba toda la cadena DSP en el hilo de la interfaz (los cambios llegaban tarde o se perdían), la compensación anti-distorsión apenas recortaba 2–3 dB frente a realces reales de hasta +12 dB al sumar bandas vecinas (de ahí la distorsión) y al apagar el EQ las rampas se congelaban (el bypass no era limpio). Ahora mover un deslizador o encender/apagar el EQ se oye **al momento y suave**, y apagar es bypass verdadero.
- **Arranque rápido sin pantalla negra:** el tema de la ventana trae el fondo oscuro con el logo desde el primer fotograma y el escaneo de la biblioteca sigue fuera de la ruta crítica. La Bienvenida es ahora un **logo animado** (escala, pulso y barrido de luz, ~1,5 s, saltable con un toque).
- **Inicio con tu biblioteca a la vista:** botones **▶ Reproducir todo** y **🔀 Aleatorio** sobre toda tu música, además de la lista de canciones y su contador.
- **Biblioteca ordenada:** la tarjeta **REPRODUCIR TODO** ahora reproduce **en orden** (antes mezclaba) y hay tarjeta **ALEATORIO** aparte; en Canciones, las acciones rápidas reproducen la lista filtrada que estás viendo y hay un chip **Favoritos** nuevo.
- **Favoritos de punta a punta:** el corazón del Reproductor (lleno/vacío, con el color de acento) ya guardaba tus favoritas; ahora el chip **Favoritos** de la Biblioteca las lista todas, con texto de ayuda si aún no tienes ninguna.
- **Agitar para cambiar de canción:** interruptor nuevo en Ajustes → Reproducción (apagado por defecto). Al activarlo, agitar el teléfono pasa a la siguiente canción solo mientras suena la música, con ~1 s de protección entre saltos y el sensor apagado cuando no aplica, para no gastar batería.
- **Limpiar caché de portadas:** botón nuevo en Ajustes → Acerca de que borra la caché de portadas de Coil (memoria y disco) y te dice cuántos MB liberó.
- **Pase de orden general:** se auditaron los controles visibles de Inicio, Biblioteca, Reproductor, DSP Motor de Bajo, Ecualizador, Efectos y Ajustes; se corrigió lo que no hacía lo que decía (ver arriba) y la versión visible en Acerca de ahora es la real.

## Mejoras de la versión 1.3.0

Actualización visual y de experiencia sobre las mismas pantallas de siempre (sin pantallas nuevas, sin radio, sin streaming: solo la música guardada en tu teléfono):

- **Botones animados en toda la app:** los botones principales y secundarios de Biblioteca, Reproductor, DSP Motor de Bajo, Ecualizador, Efectos, Ajustes y las pantallas PRO comparten ahora el mismo componente con escala elástica al tocar y degradado de color animado al cambiar de estado (pastillas de presets, tarjetas de la Biblioteca, accesos del Reproductor y del Inicio incluidos).
- **Color de la aplicación:** en Ajustes → Apariencia puedes elegir el color de acento de toda la app: Rojo LM (el de siempre, por defecto), Azul, Verde, Morado, Dorado o Celeste. El color se aplica a botones, controles deslizantes, estados activos y al mini reproductor, y se guarda en el teléfono.
- **Fondo personalizado:** en Ajustes → Apariencia puedes poner una foto de tu galería como fondo de la Biblioteca, el Inicio y el Reproductor. La imagen lleva una capa oscura encima para que el texto se lea bien, y con «Quitar fondo» vuelves al negro puro. Si la foto se borra o se pierde el permiso, la app vuelve sola al fondo negro.
- **Ajustes reorganizados por secciones:** Cuenta, Apariencia, Reproducción, Copia de seguridad y Acerca de, con iconos y tarjetas uniformes. No se quitó ningún ajuste: todo lo de antes sigue ahí.
- **Reproductor más bonito:** portada más grande con esquinas más redondeadas, sombra que respira al reproducir y se relaja al pausar, icono de reproducir/pausar animado con degradado, mejor jerarquía de título, artista y álbum, y los controles de velocidad y tono, compartir y temporizador agrupados en una tarjeta.
- **Transiciones suaves entre canciones:** al saltar a la siguiente o anterior con los botones, la canción sale y entra con un fundido corto (aprox. 300–500 ms); también hay fundido al empezar a reproducir y al pausar. El fundido cruzado configurado sigue mandando en el avance automático, igual que antes.
- **Widget de pantalla de inicio:** el widget (grande 4×2 y compacto 4×1) muestra la canción y el artista con botones de anterior, reproducir/pausar y siguiente, y ahora refleja el color de acento elegido en la marca y en el botón de reproducción.
- **Tres presets nuevos del ecualizador:** «Voz Clara», «Bocina Pequeña» y «Fiesta», dentro de la especificación de ±8 dB en las 10 y las 31 bandas. Ya son 15 presets en total.
- **Inicio de sesión opcional con Google:** en Ajustes → Cuenta puedes entrar con tu cuenta de Google; la app funciona igual sin cuenta.
- Sin cambios en el motor de sonido: se mantienen los valores DSP aprobados (motor de bajo, corte de 45 Hz, ancho 50 %, EQ ISO de 31 bandas ±8 dB, reverb/expansor y limitador de −1 dB).

## Mejoras de la versión 1.2.0

_Actualización del 2026-12-08 (sin pantallas nuevas: todo vive dentro de Biblioteca, Reproductor, Efectos Espaciales, Ecualizador y Ajustes; sin radio ni streaming; valores DSP aprobados intactos)._

### Ajustes (muchos más, todos funcionales)
- Fundido cruzado con deslizador real de 0 a 12 segundos (0 = desactivado), aplicado por el motor de reproducción.
- Fundido del temporizador configurable: el volumen baja durante los últimos 10, 30 o 60 segundos (a elegir).
- «Pausar al desconectar audífonos» y «Pausar al desconectar Bluetooth»: interruptores en Ajustes sobre el monitor real de rutas de audio (incluye el aviso de desconexión del sistema).
- Copia de seguridad completa en JSON: exporta e importa TODOS los ajustes y presets DSP desde Ajustes (selector de archivos del sistema).

### Reproductor (más controles sin salir de la pantalla)
- Velocidad (0.5x–2.0x) y tono (±6 semitonos) en un diálogo dentro del propio reproductor, con botón de restablecer; se aplican al instante con los parámetros de reproducción de Media3.
- «Compartir canción» directo: comparte el archivo de audio con el selector del sistema.
- Temporizador rápido desde el menú del reproductor: minutos, «al terminar la canción» o apagarlo, con el tiempo restante visible.

### Biblioteca (más organización)
- Ordenar sin salir de Biblioteca: nombre, artista, álbum, fecha (más nuevas primero), duración y tamaño; la elección se guarda y se aplica al instante.
- Filtro «Añadidas recientemente»: solo las canciones descubiertas en los últimos 7 días.
- «Limpiar duplicados»: detecta copias por mismo título, artista y duración parecida y permite ocultarlas de la biblioteca (conserva visible la copia de mayor tamaño). NUNCA borra archivos del teléfono, y las copias ocultas se pueden restaurar.

### DSP / EQ (más contenido)
- 6 presets nuevos en la misma escala ±8 dB: Reguetón, Merengue, Salsa, Urbano, Noche y Carro Full; el EQ automático por género ahora usa los presets propios de Merengue, Salsa, Urbano y Reguetón.
- Mis ajustes DSP portables: exportar, compartir e importar tu preset completo (EQ de 31 bandas + efectos + motor de bajo) en JSON desde la pantalla del ecualizador.
- Salida estéreo real en Efectos Espaciales: deslizador de balance L/R (el motor ya lo aplicaba; ahora tiene control visible) y nuevo interruptor de salida mono que mezcla ambos canales antes del limitador, ideal para una sola bocina o un audífono compartido.
- La app ya recordaba y restauraba tu último preset/EQ al abrir; se mantiene.

### Sigue donde ibas
- Al abrir la app se restaura tu última canción en su posición guardada, en pausa y lista para seguir (interruptor «Sigue donde ibas» en Ajustes; si lo apagas, la cola arranca desde el principio).

## Mejoras de la versión 1.1.0

_Actualización del 2026-12-08 (sin pantallas nuevas ni cambios en los valores DSP aprobados: Corte 45 Hz, Ancho 50 %, EQ de 31 bandas ±8 dB)._

### Navegación sin rebotes
- Auditoría completa de la navegación: un solo `NavController` en el nivel superior, navegación entre pestañas con `launchSingleTop` + `restoreState` + `popUpTo` con `saveState`, y pestaña resaltada ligada a cada destino. Sin navegaciones disparadas desde efectos o recomposiciones: la app ya no «se devuelve» al tocar botones o pestañas.

### Audio y volumen
- Limitador final SIEMPRE con rodilla suave y techo máximo ≈ −1 dBFS: antes, con la protección de bocinas desactivada, la salida podía recortar en seco a 0 dBFS (el sonido «roto» a volumen alto).
- La ruta de ganancia/volumen del procesador (preamp + fundidos) ahora SIEMPRE baja y sube con rampa por muestra (~35 ms), aunque «Cambios suaves» esté apagado: se acabó el «glitch» al subir el volumen rápido.
- Verificado: el volumen de la app usa SOLO el volumen multimedia del sistema (`STREAM_MUSIC`), sin doble amplificación; los efectos nativos se crean una sola vez por sesión de audio y se reutilizan.

### Transformación moderna (diseño Prompt 5, en código)
- Botones y tarjetas compartidos que reaccionan al dedo: se hunden con resorte al tocarlos (barra inferior, mini reproductores, selector del rack DSP).
- Barra inferior: icono activo rojo que crece con animación, color animado y punto indicador con fundido + escala.
- Icono de Reproducir/Pausa que se transforma con fundido + escala (mini reproductor, rack DSP y reproductor principal), sin cortes.
- Perillas del DSP y deslizadores del EQ: el valor dibujado se anima suave hacia su objetivo (arco, aguja, relleno y pulgar), sin tocar la lógica de gestos.
- Token de color de panel profundo centralizado en el tema (`PanelDeepBg`).

### Optimización
- Listas de Biblioteca e Inicio con claves estables por canción/álbum/artista/lista (verificado) y carátulas Coil servidas al tamaño del elemento, con cachés de memoria y disco acotados.

### Auditoría de permisos
- Manifiesto revisado contra las funciones reales de la app: se añadió `VIBRATE` (respuesta háptica de los controles). Ya estaban y se mantienen, cada uno con su función: `READ_MEDIA_AUDIO` y `READ_MEDIA_VIDEO` (biblioteca; en Android 12 o inferior, `READ_EXTERNAL_STORAGE` con `maxSdkVersion 32`), `RECORD_AUDIO` (grabadora, micrófono en vivo y analizador), `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_MEDIA_PLAYBACK` (servicio de reproducción declarado con `foregroundServiceType="mediaPlayback"`), `WAKE_LOCK`, `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM` (despertador musical exacto), `BLUETOOTH`/`BLUETOOTH_CONNECT` (rutas de audio y modo carro), `SYSTEM_ALERT_WINDOW` (mini reproductor flotante), `WRITE_SETTINGS` (fijar tonos del sistema, con su acceso especial gestionado en la app), `MODIFY_AUDIO_SETTINGS`, `INTERNET` + `ACCESS_NETWORK_STATE` (portadas automáticas y descubrimiento Cast). El flujo en tiempo de ejecución pide el permiso correcto según la versión de Android (medios en API 33+, almacenamiento en versiones anteriores).
