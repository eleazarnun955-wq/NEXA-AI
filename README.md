## v175 — personalidades y modo Camaleón

- Paquete Android independiente: `com.eleazarcompany.nexaai.v175`
- `versionCode`: `175`
- `versionName`: `1.0.0-v175`
- Rama: `nexa-v175-personality-modes`
- Base: `nexa-v174-windows-bridge`; v174 permanece intacta.
- Añade modos Cholo, Grosero, Educado, Intelectual, Sabio, Divertido, Profesional, Personalizado y Camaleón en el menú de tres puntos.
- Camaleón adapta el registro a señales lingüísticas del mensaje actual; no intenta inferir identidad ni atributos personales.
- El estilo se aplica tanto a respuestas instantáneas de herramientas/conocimiento como al prompt del cerebro local y a la salida de voz.
- El modo y la personalidad personalizada se guardan localmente en el perfil de NEXA.
- La personalidad no altera el contenido factual, las listas de dispositivos, las cifras, los resultados de acciones ni las advertencias de seguridad.
- Se agregan pruebas unitarias para selección de modo, detección Camaleón y preservación del contenido.
- La compilación y la verificación del APK se ejecutan mediante GitHub Actions; la prueba física en el teléfono sigue siendo necesaria.

---

# NEXA AI (ELEAZAR COMPANY)

**Inteligencia sin fronteras. Un universo de conocimiento.**

## v160 — sincronización labial automática por puntos faciales

- Paquete Android independiente: `com.eleazarcompany.nexaai.v160`
- `versionCode`: `160`
- `versionName`: `1.0.0-v160`
- Rama: `nexa-v160-auto-lip-landmarks`
- Base: rama v159; v159 permanece intacta.
- ML Kit Face Detection con modelo incluido: detecta MOUTH_LEFT, MOUTH_RIGHT y MOUTH_BOTTOM en cada retrato, calcula centro, ancho e inclinación y adapta la animación.
- Si no encuentra puntos fiables, conserva la calibración v159 como respaldo.
- No modifica ni deforma las imágenes originales.
- La comprobación visual en el teléfono sigue siendo necesaria.


## v155 — sincronización labial natural

- Paquete Android independiente: `com.eleazarcompany.nexaai.v155`
- `versionCode`: `155`
- `versionName`: `1.0.0-v155`
- Artefacto: `NEXA-AI-v155.apk`
- Rama: `nexa-v155-natural-lipsync`

### Corrección visual
- Calibración del punto de la boca femenina sobre el retrato original (coordenadas normalizadas de la imagen, no de la pantalla).
- Abertura más compacta, con borde labial y abertura interior para evitar el óvalo oscuro grande.
- La señal de audio TTS continúa controlando la apertura y el cierre.
- Se conserva la calibración del avatar masculino.

### Verificación
- Pruebas JVM de posición, mapeo de imagen ajustada y amplitud de audio.
- GitHub Actions ejecuta pruebas, compila el APK y verifica paquete, código y nombre de versión.
- La comprobación física de la sincronización en el teléfono sigue siendo necesaria.
- El flujo de compilación se activa al enviar cambios a esta rama.

---

# NEXA AI (ELEAZAR COMPANY)

**Inteligencia sin fronteras. Un universo de conocimiento.**

## v121 — 50 fichas nuevas y APK independiente

- Paquete Android: `com.eleazarcompany.nexaai.v121`
- `versionCode`: `121`
- `versionName`: `1.0.0-v121`
- Artefacto de compilación: `NEXA-AI-v121-50-fichas.apk`
- Rama de trabajo: `nexa-v121-50-knowledge-cards-versioned-apk`

### Biblioteca local ampliada
Se agregan exactamente 50 fichas nuevas, con títulos únicos respecto de la biblioteca estática anterior, en inteligencia artificial, computación, matemáticas, física, química, biología, mecánica automotriz, electricidad, Mundo DJ, finanzas y negocios, agricultura y cocina.

Las fichas se incorporan al buscador local de conocimiento y se entregan como contexto al modelo conversacional cuando son relevantes. La biblioteca conserva también la importación de paquetes JSON y los conocimientos que el usuario enseña explícitamente.

### Control de versiones y validación
Cada APK de prueba debe llevar un número consecutivo en el nombre del artefacto, el identificador de paquete Android, `versionCode` y `versionName`. Cada entrega debe ejecutar pruebas JVM, compilar el APK y verificar el paquete y la versión antes de anunciarse como lista. La prueba física en el teléfono sigue siendo necesaria.

Consulta `VERSION_CONTROL.md` para la regla de numeración.

---

## v116 — integración paralela de cerebro local y control Android

Paquete Android independiente: `com.eleazarcompany.nexaai.v116` (versionCode 116).

### Cerebro local y memoria
- Recupera recuerdos personales guardados explícitamente según su relación con la pregunta actual.
- Recupera conocimientos que la persona enseñó de forma intencional mediante pregunta y respuesta.
- Comparte los recuerdos y conocimientos pertinentes entre los flujos de conversación escrita y hablada.
- No convierte automáticamente conversaciones ordinarias en hechos personales.
- Divide solicitudes compuestas en varias partes y reconoce conectores españoles adicionales para reducir omisiones.

### Control del teléfono
- Reconoce el nombre de activación NEXA antes de órdenes de aplicaciones, utilidades, ajustes, batería, hora, fecha y volumen.
- Acepta expresiones de cortesía como “por favor” antes o después del nombre y de la orden.
- Incluye accesos directos explícitos a aplicaciones y pantallas del sistema, además de cámara, calculadora, calendario, reloj, contactos, marcador, mensajes y archivos.
- “Galería” puede abrir Google Fotos si está instalado.
- No envía mensajes ni realiza llamadas silenciosamente; el usuario conserva la confirmación de esas acciones.

### Validación y límites
- GitHub Actions ejecuta pruebas JVM, compila el APK y comprueba el identificador y la versión del paquete.
- Una compilación anterior de v116 completó las pruebas JVM y verificó `com.eleazarcompany.nexaai.v116`; los cambios incrementales más recientes requieren su propia compilación.
- Las pruebas automatizadas no sustituyen pruebas físicas de micrófono, reconocimiento, permisos, apertura de aplicaciones y comportamiento en el teléfono.
- La escucha con la aplicación cerrada, el reconocimiento biométrico del hablante y el control irrestricto de otras aplicaciones no se consideran implementados por este cambio.


---

## v44 — reconocimiento local preferente y conversación continua

Paquete Android independiente: `com.eleazarcompany.nexaai.v44` (versionCode 44), con etiqueta visible NEXA AI v44.

### Mejoras
- Prefiere el reconocedor integrado en el dispositivo cuando Android 12 o posterior informa que está disponible.
- Si no existe reconocedor local, usa el proveedor de voz del sistema y solicita procesamiento sin conexión cuando el proveedor lo admita.
- Ajusta los silencios de entrada para reducir pausas excesivas, sujeto al soporte del proveedor.
- Después de responder, NEXA queda lista para escuchar una pregunta de seguimiento sin exigir repetir su nombre. La escucha se detiene desde el control de la aplicación.
- Conserva el procesamiento rápido de saludos, el historial local y el cerebro LiteRT-LM.

### Límites
- La disponibilidad y calidad del reconocimiento local dependen del motor de voz instalado y del paquete de idioma español descargado.
- La identificación biométrica del hablante aún no se incluye: requiere un modelo dedicado, inscripción voluntaria y pruebas de seguridad y precisión.
- Android puede limitar el micrófono en segundo plano. El usuario debe iniciar la escucha desde la aplicación y mantener visible su notificación.

## Compilación
GitHub Actions compila y publica el APK independiente de depuración.


## v45 — voz hablada en español optimizada

Paquete Android independiente: `com.eleazarcompany.nexaai.v45` (versionCode 45), con etiqueta visible NEXA AI v45.

### Mejoras
- Configura la síntesis de voz en español de México y recurre al español general cuando el motor no ofrece esa variante.
- Ajusta una velocidad de habla ligeramente más natural y aplica la preferencia Hombre/Mujer cuando el motor de voz expone esa información.
- Informa en el estado de escucha si la síntesis en español está lista o si faltan datos de voz en el dispositivo.
- Conserva el reconocimiento local preferente y la conversación de seguimiento de v44.

### Límites
- Las voces disponibles dependen de los paquetes instalados en Android.
- La identificación biométrica del hablante y la escucha permanente con la app cerrada no se declaran implementadas.



## v46 — comandos rápidos por voz

Paquete Android independiente: `com.eleazarcompany.nexaai.v46` (versionCode 46).

- Repetir la última respuesta sin consultar el modelo.
- Borrar el historial de voz local mediante comando hablado.
- Detener el servicio de escucha mediante comando hablado.
- Consultar una ayuda breve de comandos disponibles.
- Conserva español de México en voz TTS y reconocimiento local preferente de v44/v45.

Los comandos se procesan localmente. La activación y escucha siguen sujetas a permisos y restricciones de Android.


## v47 — respuestas locales rápidas

Paquete independiente `com.eleazarcompany.nexaai.v47` (versionCode 47). Añade comandos de voz locales para consultar hora, fecha y nivel de batería del dispositivo sin cargar el modelo de IA ni necesitar internet. Conserva los atajos de voz y mejoras de español de versiones anteriores.


## v48 — calculadora por voz sin conexión

Paquete independiente `com.eleazarcompany.nexaai.v48` (versionCode 48). Agrega un analizador aritmético local y seguro para operaciones básicas con suma, resta, multiplicación, división y paréntesis. Las operaciones se resuelven en el dispositivo sin cargar el modelo ni usar internet. Conserva los comandos locales de v46 y v47.


## v49 — notas personales por voz sin conexión

Paquete independiente `com.eleazarcompany.nexaai.v49` (versionCode 49). Añade una memoria práctica de notas personales guardadas localmente en el teléfono y accesibles mediante comandos de voz, sin cargar el modelo de IA ni necesitar internet.

Comandos:
- “NEXA, anota …” o “NEXA, recuerda que …” para guardar una nota.
- “NEXA, lee mis notas” para escuchar las notas recientes.
- “NEXA, ¿cuántas notas tengo?” para consultar el total.
- “NEXA, borra mis notas” para eliminar únicamente esas notas.

Las notas se conservan en el almacenamiento privado de la aplicación. No se sincronizan ni se envían a servidores. Se limita la cantidad y longitud de notas para mantener el almacenamiento controlado. v48 permanece intacta y se puede instalar junto a v49.


## v50 — recordatorios por voz sin conexión

Paquete independiente `com.eleazarcompany.nexaai.v50` (versionCode 50). Añade recordatorios locales programados por voz, sin consultar el modelo de IA ni requerir internet.

Ejemplos:
- “NEXA, recuérdame tomar agua en 30 minutos”.
- “NEXA, avísame llamar a mi mamá en 2 horas”.
- “NEXA, lee mis recordatorios”.
- “NEXA, cancela mis recordatorios”.

Los recordatorios se programan con AlarmManager y se muestran como notificaciones locales. Android puede retrasar las alarmas no exactas para ahorrar batería; la hora es aproximada. Se requiere permiso de notificaciones para ver el aviso. No se solicitan permisos de alarma exacta ni se envían datos a servidores. Conserva v49 sin modificar.



## v51 — estabilidad y recuperación de recordatorios

Paquete Android independiente `com.eleazarcompany.nexaai.v51` (versionCode 51). Conserva las funciones de voz, reconocimiento preferentemente local, nombre de activación configurable, respuestas sin conexión, calculadora, notas y recordatorios de v50.

### Mejora de esta versión
- Restaura los recordatorios locales pendientes después de reiniciar el teléfono o actualizar NEXA, usando los datos guardados en el almacenamiento privado.
- Mantiene alarmas aproximadas para no solicitar el permiso especial de alarmas exactas.
- La escucha por micrófono sigue siendo voluntaria y debe iniciarse desde la app visible; Android no permite garantizar escucha permanente o reinicio automático del micrófono en segundo plano.
- La identificación biométrica del hablante no se activa en esta compilación: requiere un modelo de verificación de voz dedicado, inscripción explícita y pruebas contra falsos positivos. No se simula con una simple coincidencia de palabras.

### Validación pendiente
GitHub Actions debe completar la compilación y generar el APK. Después deben probarse instalación, escucha, funciones locales, notificaciones y restauración tras reinicio en un dispositivo Android real. El reconocimiento sin internet depende del proveedor y del paquete de idioma instalado en el teléfono.


## v53 — NEXA BRAIN local
Paquete Android independiente: `com.eleazarcompany.nexaai.v53` (versionCode 53).

- Crea una ruta de respuesta local prioritaria: cálculos y saludos se resuelven sin iniciar el modelo de lenguaje.
- Busca en la biblioteca local antes de invocar LiteRT-LM; las coincidencias claras contestan al instante y sin internet.
- Corrige el patrón de reconocimiento de cifras y operadores del analizador aritmético para que detecte expresiones como `4 por 4`.
- Permite importar paquetes de conocimiento JSON desde el teléfono y conservarlos localmente para ampliar la biblioteca sin conexión.
- Mantiene el modelo conversacional como respaldo para preguntas abiertas, razonamiento y explicaciones que no estén cubiertas por la biblioteca.

### Formato de paquetes
Archivo JSON UTF-8 con `formatVersion: 1` y una lista `items`. Cada ficha contiene `area`, `title`, `body` y `keywords` (lista de palabras o frases). Límite de importación: 5 MB y 5000 fichas por paquete. El contenido importado se conserva en el dispositivo.

### Límites
La biblioteca inicial es una base ampliable, no una enciclopedia completa ni un modelo entrenado desde cero. Los paquetes deben ser preparados con fuentes fiables; el importador no verifica la veracidad del contenido. La respuesta del modelo local puede seguir tardando en preguntas abiertas.


## v54 — NEXA BRAIN propio y ligero
Paquete Android independiente: `com.eleazarcompany.nexaai.v54` (versionCode 54).

- Desactiva la descarga, inicialización e inferencia de LiteRT-LM/Qwen; elimina la dependencia de LiteRT-LM para reducir carga, almacenamiento y espera de arranque.
- Activa directamente el motor local de respuestas rápidas: saludos, aritmética y recuperación de fichas de conocimiento.
- Conserva importación de bibliotecas JSON y amplía el contenido inicial en Mundo DJ y educación sexual/salud sexual, con respuestas respetuosas, consentimiento y prevención.
- Si no existe una coincidencia fiable, reconoce el límite en vez de inventar una respuesta.
- Conserva notas, recordatorios, voz, activación por nombre e historial de v53.

### Alcance honesto
Este motor es una arquitectura ligera de reglas y recuperación local, no un modelo generativo entrenado desde cero ni un equivalente inmediato a un asistente de frontera. Las preguntas abiertas que no estén en la biblioteca requieren añadir contenido fiable. El proyecto queda preparado para ampliar el cerebro por módulos sin obligar a descargar un modelo pesado.


## v55 — biblioteca local ampliada
Paquete Android independiente: `com.eleazarcompany.nexaai.v55` (versionCode 55), derivado de v54 sin modificar las versiones anteriores.

- Amplía la biblioteca integrada con fichas prácticas sobre técnicas y equipos DJ, preparación de sets, audio, producción y derechos musicales.
- Añade educación sexual y salud íntima: consentimiento, privacidad, anatomía, anticoncepción, ITS, PrEP/PEP, embarazo, menstruación, menopausia, dolor y comunicación.
- Añade fundamentos de seguridad eléctrica, evaluación de fuentes y resolución de problemas.
- Todo el contenido inicial se consulta sin internet y sin cargar modelos pesados; las bibliotecas JSON del usuario se conservan e importan como antes.
- La búsqueda local clasifica coincidencias por título y palabras clave; cuando no encuentra una ficha suficientemente clara, NEXA reconoce el límite en vez de inventar una respuesta.

### Límites y validación
La biblioteca ampliada no equivale a una enciclopedia completa ni a un modelo generativo entrenado desde cero. La información de salud es educativa y no sustituye diagnóstico, tratamiento ni atención urgente. La compilación y las pruebas de instalación deben completarse en GitHub Actions antes de considerar el APK listo para instalar.


## v56 — recuperación local de conocimiento mejorada
Paquete Android independiente: `com.eleazarcompany.nexaai.v56` (versionCode 56), derivado de v55 sin modificar versiones anteriores.

- Mejora la búsqueda local para considerar títulos, palabras clave y contenido de cada ficha, no solo coincidencias exactas de palabras clave.
- Reduce palabras de relleno frecuentes en español y pondera términos más distintivos para mejorar la selección del conocimiento pertinente.
- Exige evidencia y una diferencia razonable entre resultados; cuando la pregunta es ambigua o la biblioteca no contiene información suficiente, NEXA evita presentar una coincidencia débil como respuesta segura.
- Mantiene el funcionamiento sin internet, el motor ligero, la importación de paquetes JSON, la biblioteca DJ y educación sexual, y el identificador de paquete independiente.

### Validación
La compilación de GitHub Actions y las pruebas en un teléfono Android real deben completarse antes de declarar el APK listo. Esta mejora refuerza la recuperación documental local; no convierte por sí sola el motor en un modelo generativo entrenado desde cero.

## v57 — recuperación contextual local

Paquete independiente `com.eleazarcompany.nexaai.v57` (versionCode 57). Añade contexto a preguntas breves de seguimiento para que NEXA pueda recuperar información relacionada con la pregunta anterior sin cargar un modelo pesado. Mantiene las respuestas matemáticas y saludos rápidos como rutas prioritarias.

La compilación de esta rama se valida mediante GitHub Actions; no se considera lista para instalar hasta comprobar el resultado y el APK.


## v58 — continuidad de contexto en varios turnos

Paquete Android independiente: `com.eleazarcompany.nexaai.v58` (versionCode 58).

- Conserva el tema original cuando el usuario encadena seguimientos breves como “explícame”, “dame otro ejemplo” y “¿por qué?”.
- Añade una parte acotada de la respuesta anterior como contexto para mejorar la recuperación local.
- Mantiene los cálculos y saludos rápidos separados del contexto conversacional.
- No descarga modelos grandes ni necesita conexión para esta recuperación.

Esta versión sigue siendo un motor local de recuperación de fichas; no se presenta como un modelo generativo capaz de responder cualquier pregunta.


La biblioteca integrada de v58 amplía los temas base con fichas educativas de matemáticas, física, biología, astronomía, clima, internet, programación, seguridad digital, historia y geografía. El contenido está pensado como referencia inicial y no sustituye fuentes especializadas ni atención profesional.


## NEXA v59 — razonamiento local por evidencias

- Mantiene el cerebro ligero, sin inferencia de modelos pesados ni conexión de red.
- Recupera hasta tres fichas que superan umbrales de evidencia y relevancia, no solo una coincidencia.
- Construye una respuesta con una ficha principal y hasta dos conceptos complementarios cuando también coinciden con la pregunta.
- Conserva la continuidad conversacional de v58 y la biblioteca ampliada.
- Identidad independiente: `com.eleazarcompany.nexaai.v59`, `versionCode 59`.
- Esta síntesis compone conocimiento local recuperado; no es un modelo generativo universal y debe seguir ampliándose y validándose.


## NEXA v60 — expansión multidisciplinaria de conocimiento

Añade fichas educativas locales sobre química, física, biología, inmunología, ecosistemas, sueño, nutrición, razones y probabilidad, finanzas personales, copias de seguridad, pensamiento crítico y audio DJ. Se mantiene el razonamiento por evidencias y la continuidad de v59. Identidad independiente: `com.eleazarcompany.nexaai.v60`, `versionCode 60`. El contenido es introductorio y no sustituye asesoría médica, legal o financiera profesional.


## v62 — biblioteca de conocimiento experto

Paquete Android independiente `com.eleazarcompany.nexaai.v62` (versionCode 62).
- Amplía la biblioteca local con fichas de producción y audio DJ, compases irregulares, fase, limitación, sidechain, MIDI y formatos.
- Refuerza información educativa de salud sexual: anticoncepción, prevención del VIH, PrEP/PEP, VPH, vacunas, consentimiento y efectos de medicamentos.
- Añade fundamentos de biología, física, matemáticas, redes Wi-Fi, HTTPS, pensamiento crítico, clima y finanzas personales.
- Conserva el procesamiento rápido de cálculos y saludos, y el reconocimiento explícito de preguntas que aún no tienen evidencia suficiente.
- Esta biblioteca es un sistema local de recuperación de conocimiento, no un modelo generativo universal ni un sustituto de asesoría médica.


## v63 — biblioteca de sabiduría profunda

Paquete Android independiente `com.eleazarcompany.nexaai.v63` (versionCode 63). Añade 30 fichas de conocimiento práctico y especializado: técnicas de mezcla y producción DJ, audio digital, salud sexual y prevención, lectura crítica de estudios, estadística, electricidad, hardware, seguridad digital, aprendizaje, historia, finanzas y diagnóstico de problemas. Mantiene el procesamiento local y la recuperación basada en evidencias de la biblioteca; no afirma ser un modelo generativo ni inventa respuestas cuando no encuentra respaldo suficiente.


## v64 — recuperación semántica ampliada

Paquete Android independiente `com.eleazarcompany.nexaai.v64` (versionCode 64). El buscador local incorpora una tabla pequeña y explícita de sinónimos cotidianos en español e inglés, con peso menor que las coincidencias directas. La cobertura y los umbrales de evidencia siguen basándose en los términos originales para reducir respuestas fuera de tema. No requiere conexión ni modelo pesado.


## v65 — enlaces entre conceptos cotidianos

Paquete Android independiente `com.eleazarcompany.nexaai.v65` (versionCode 65). Amplía el vocabulario semántico local con equivalencias frecuentes en audio, equipos DJ, computación, redes, salud, matemáticas y vida cotidiana. Las coincidencias por equivalencia conservan menor peso que las palabras originales y los umbrales de evidencia se mantienen para evitar respuestas fuera de tema. Todo funciona sin conexión ni modelos pesados.


## v66 — comprensión de plurales y variantes

Paquete Android independiente `com.eleazarcompany.nexaai.v66` (versionCode 66). La recuperación local normaliza de forma conservadora plurales frecuentes en español e inglés (por ejemplo, bocina/bocinas, canción/canciones, luz/luces y speaker/speakers) para mejorar la cobertura de preguntas. Evita reglas agresivas de raíces que podrían mezclar palabras distintas. Conserva puntuación por evidencia, funcionamiento sin conexión y respuesta prudente cuando no hay coincidencias suficientes.


## v67 — respuestas con contexto relacionado

Paquete Android independiente `com.eleazarcompany.nexaai.v67` (versionCode 67). La composición de respuestas solo añade conceptos relacionados cuando las entradas comparten al menos dos términos significativos y la segunda evidencia alcanza un umbral relativo a la principal. Así se reduce el ruido temático y se evita presentar coincidencias débiles como contexto útil. La búsqueda sigue siendo local y basada en evidencia recuperada.


## v68 — motor matemático local

Identidad independiente `com.eleazarcompany.nexaai.v68` (versionCode 68). El cálculo local ahora admite precedencia de operaciones, paréntesis, potencias enteras acotadas, porcentajes y división con redondeo explícito. Rechaza expresiones incompletas o divisiones entre cero y no necesita red ni modelos pesados.


## v69 — ampliación de biblioteca especializada

Identidad independiente `com.eleazarcompany.nexaai.v69` (versionCode 69). Se agregan 30 fichas locales en ciencia, matemáticas, informática, pensamiento crítico, DJ/audio, salud sexual, finanzas, historia e idiomas. Las fichas explican conceptos y límites de interpretación; no requieren internet ni un modelo pesado.


## v70 — precisión de recuperación y negación

Identidad independiente `com.eleazarcompany.nexaai.v70` (versionCode 70). El buscador conserva señales explícitas de negación como «no» y «nunca», exige que las consultas largas tengan cobertura mínima y prioriza coincidencias en títulos o palabras clave antes de ofrecer una respuesta local. El objetivo es reducir respuestas temáticamente cercanas pero imprecisas.


## v71 — motor matemático comprobable

Identidad independiente `com.eleazarcompany.nexaai.v71` (versionCode 71). El analizador matemático local se separa de la interfaz Android y ahora incluye pruebas JVM de precedencia, paréntesis, potencias, porcentajes, signos, división entre cero y entradas malformadas. La compilación de v71 ejecuta las pruebas antes de empaquetar el APK.


## NEXA v80 — biblioteca práctica de conocimiento profundo

Identidad Android independiente: `com.eleazarcompany.nexaai.v80` (versionCode 80).

Añade fichas locales curadas sobre evaluación de evidencia, correlación y causalidad, DNS, direcciones IP, respaldos, autenticación multifactor, APIs, caché, matemáticas financieras y estadística; técnicas DJ de transmisión, latencia, ganancia, fase y ecualización; prevención del VIH e ITS, consentimiento, anticoncepción y señales para buscar atención; nutrición, hidratación, seguridad eléctrica, diagnóstico de fallas y pensamiento crítico.

La nueva biblioteca se consulta sin internet y se integra al recuperador local existente. Incluye pruebas JVM de integridad, unicidad y cobertura temática. El contenido es educativo y no reemplaza fuentes primarias ni atención profesional.


## NEXA v81 — segunda expansión del cerebro local

Identidad Android independiente: `com.eleazarcompany.nexaai.v81` (versionCode 81).

- Incorpora una nueva capa de fichas educativas locales sobre pensamiento crítico, hipótesis comprobables, sesgos y lectura de evidencia.
- Añade técnicas de aprendizaje y memoria: práctica de recuperación, repetición espaciada y explicación activa.
- Amplía computación y redes: RAM frente a almacenamiento, CPU/GPU, bases de datos, transacciones ACID, latencia y pérdida de paquetes.
- Refuerza seguridad digital, fundamentos de audio DJ, finanzas personales, evaluación de información sanitaria y resolución práctica de problemas.
- Integra las fichas v81 en el recuperador local de la conversación y corrige el contador visible de la biblioteca para incluir las capas v80 y v81.
- Añade pruebas JVM de integridad, unicidad y cobertura temática; el flujo de CI ejecuta pruebas antes de generar el APK.

Alcance honesto: NEXA sigue siendo un motor local determinista de búsqueda y composición de fichas, no un modelo generativo universal. La expansión aumenta los temas que puede responder con evidencia local; las preguntas no cubiertas deben seguir identificándose como desconocidas.


## NEXA AI v123 — ampliación médica y mejoras paralelas

Identidad Android independiente: `com.eleazarcompany.nexaai.v123` (versionCode 123).

- Añade 55 fichas médicas educativas nuevas, sin títulos duplicados con las 44 fichas de v122.
- Amplía cardiología, neumología, endocrinología, gastroenterología, nefrología, infectología, dermatología, neurología, pediatría, obstetricia, urología, salud mental, farmacología, primeros auxilios y salud pública.
- Integra una respuesta de prioridad de emergencia para combinaciones conservadoras de síntomas de alarma; no diagnostica y dirige al servicio de emergencias.
- El modelo local recibe instrucciones explícitas de no diagnosticar, prescribir ni modificar dosis.
- Las notificaciones del servicio de activación por voz muestran el nombre o apodo elegido por cada usuario.
- Mantiene las opciones de presentación masculina/femenina y el enrutamiento de avatares por especialidad; esta versión todavía no incorpora retratos humanos fotorrealistas.
- Conserva los controles Android permitidos por el sistema y la biblioteca de aprendizaje local acumulativa.

Las pruebas JVM verifican integridad de las 55 fichas, ausencia de títulos repetidos respecto de v122, escalamiento de señales de emergencia y selección de presentación masculina/femenina. La compilación y la instalación física todavía deben validarse antes de declarar esta versión lista.


NEXA AI v149 CASA adds Roku ECP local-network control and uses a distinct Android application ID so it can be installed beside v148.


## NEXA AI v150 — descubrimiento Roku reforzado

Identidad Android independiente: `com.eleazarcompany.nexaai.v150` (versionCode 150).

- Repite las búsquedas SSDP durante una ventana de descubrimiento de tres segundos para mejorar la recepción de anuncios Roku.
- Recopila y valida primero los anuncios; consulta después cada dispositivo, evitando que un Roku lento retrase la recepción de los demás.
- Acepta únicamente respuestas HTTP satisfactorias que anuncien explícitamente `ST: roku:ecp`, una ubicación HTTP en el puerto ECP esperado y una dirección local.
- Añade pruebas JVM para respuestas Roku válidas, encabezados sin distinción de mayúsculas y anuncios ajenos, incompletos o con destinos no permitidos.
- Conserva la conexión y los comandos ECP de v149; la prueba física con el televisor sigue siendo necesaria.


## NEXA AI v156 — calibración de labios y paquete independiente

Identidad Android independiente: `com.eleazarcompany.nexaai.v156` (versionCode 156, versionName `1.0.0-v156`).

- Recalibra la boca sobre los retratos originales de mujer y hombre usando las proporciones reales de las imágenes 480 × 717.
- Corrige un error importante en la calibración masculina: la coordenada anterior `0.59` caía en el pecho; ahora el centro se ubica en la región de la boca.
- Reduce el tamaño y la apertura máxima del contorno para evitar el óvalo oscuro exagerado.
- Conserva los retratos originales y el seguimiento de amplitud de voz con suavizado.
- Añade pruebas JVM para verificar que ambas coordenadas quedan en la región facial, además del mapeo ContentScale.Fit y la amplitud de audio.

La compilación automatizada debe ejecutar las pruebas y verificar el identificador y versión del APK. La sincronización visual final aún requiere prueba física en Android; no se declara terminada hasta confirmar el movimiento sobre los labios en pantalla.


## NEXA AI v172 — Escanea mi Wi-Fi

The v172 branch adds a read-only, bounded local-network scan entry in the three-dot menu. It reports IP addresses and responsive common TCP ports only; it is not a complete router client inventory and does not block or unblock devices. Router administration remains a separate authenticated capability.

<!-- v172 build trigger -->
