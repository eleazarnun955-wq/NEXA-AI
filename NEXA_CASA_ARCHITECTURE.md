# NEXA CASA — módulo doméstico integrado de NEXA AI

NEXA CASA es una rama funcional dentro del mismo asistente, no una segunda aplicación. Conserva el cerebro local, la interfaz, la activación por voz y las cinco ramas anteriores.

## Integración v149

- Descubrimiento local de equipos Roku mediante SSDP y consulta de identidad por Roku ECP.
- Lectura de aplicaciones instaladas desde `/query/apps`; apertura de la app encontrada mediante `/launch/{id}`.
- Órdenes de energía `PowerOn/PowerOff` solo para dispositivos identificados explícitamente como Roku TV.
- Selección segura: si hay varios televisores posibles y la orden no identifica uno, NEXA no envía una acción ambigua.
- La búsqueda y reproducción dentro de Netflix u otras apps no se da por garantizada; NEXA abre la app y comunica que el usuario debe completar la selección si la app no expone una interfaz de búsqueda controlable.

## Endurecimiento v150

- Emite varias búsquedas SSDP dentro de una ventana acotada de tres segundos.
- Acumula hosts anunciados y realiza las consultas ECP después de cerrar la recepción SSDP, para que un dispositivo lento no bloquee la detección de los demás.
- Valida estado HTTP 200, servicio `roku:ecp`, ubicación HTTP, puerto ECP esperado y dirección privada/local antes de consultar identidad.
- Pruebas JVM cubren anuncios correctos, encabezados con distinta capitalización, servicios ajenos, respuestas fallidas, ubicación ausente, HTTPS y puertos inesperados.

## Pendiente de integración

- El control Roku requiere que teléfono y TV estén en la misma red local y que ECP esté accesible.
- El inventario de todos los dispositivos, bloqueo de Internet en el router, luces, enchufes y aire acondicionado requieren adaptadores específicos y compatibilidad del fabricante.
- La marca/modelo del router aún debe conocerse para integrar su API autorizada. No se intenta bloquear equipos mediante métodos genéricos o no verificados.
- La prueba física con el Hisense Roku del usuario sigue pendiente; una compilación correcta no demuestra conectividad real con el televisor.

## Seguridad

- La búsqueda se limita a anuncios SSDP que identifican explícitamente Roku ECP y valida que el host sea una dirección local antes de consultar ECP.
- No se intentan adivinar credenciales ni acceder a redes ajenas.
- ECP usa HTTP en la LAN, por lo que Android permite tráfico claro para el adaptador local. Las solicitudes se dirigen únicamente al host anunciado por el propio dispositivo Roku.
- No almacenar contraseñas del router en el repositorio. Cuando se añada el adaptador, guardar secretos en Android Keystore y pedir confirmación antes de bloquear acceso a Internet.
- Bloquear Internet no equivale a desconectar el Wi-Fi del dispositivo.


## Seguridad de audio v151

- El botón ECP `VolumeMute` es una alternancia, no una orden absoluta de silenciar o quitar silencio.
- Mientras NEXA no pueda consultar un estado fiable, no envía ese botón para evitar invertir accidentalmente el estado de audio.
- El volumen arriba/abajo y play/pause conservan sus teclas ECP directas y se informan según el código HTTP recibido.


## v171 — bloqueo/desbloqueo guiado y seguro del ZTE ZXHN F679L

- Se agregan rutas de voz para solicitudes de bloquear y desbloquear un dispositivo. NEXA abre el panel local detectado del router y presenta instrucciones guiadas para localizar la regla WLAN/Control de acceso o lista negra.
- El flujo es deliberadamente asistido: no se envían cambios HTTP no documentados ni se adivinan endpoints, credenciales o parámetros del firmware Megacable.
- Para bloquear, el usuario debe verificar la dirección MAC exacta y añadir únicamente esa regla a la lista de bloqueo. Para desbloquear, debe retirar únicamente esa regla. No cambiar a lista blanca ni modificar el modo global.
- Advertencia visible: no bloquear el teléfono desde el que se administra el módem, para evitar perder el acceso.
- La ruta guiada no afirma que el bloqueo se haya aplicado; la confirmación depende del usuario en el panel del router.
- La referencia pública disponible muestra el procedimiento de bloqueo para ZXHN F679L Megacable; el nombre exacto de los menús puede variar según la versión de firmware. La integración automática queda pendiente de una interfaz/API confirmada para el firmware del operador.


## v172 — inventario local consolidado

- Consolida por dirección IP los hallazgos de Roku ECP, DNS-SD/mDNS y sondeo TCP de solo lectura, evitando repetir el mismo equipo en varias líneas.
- Muestra nombre anunciado, IP y tipo de servicio/puertos detectados cuando están disponibles.
- No inventa nombres ni direcciones MAC. Android limita el acceso general a MAC; para confirmar MAC y el inventario completo se debe consultar la tabla DHCP/WLAN del ZTE.
- El escaneo sigue acotado y de solo lectura. El bloqueo de v171 permanece guiado y exige que el usuario confirme la MAC en el panel del router.
