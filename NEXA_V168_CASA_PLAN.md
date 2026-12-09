# NEXA AI v168 — Casa inteligente y control de red

Esta rama parte exactamente de la versión v167 y conserva el trabajo anterior. La identidad Android de v168 es independiente: `com.eleazarcompany.nexaai.v168`, versionCode `168` (verificado en la configuración Android; compilación v168 en curso), versionName `1.0.0-v168`.

## Funciones heredadas que ya existen en el código
- Roku ECP: descubrimiento local, consulta de identidad, lanzamiento de aplicaciones y controles compatibles.
- Home Assistant: conexión mediante URL y token, token cifrado con Android Keystore, listado de entidades y servicios para luces, interruptores y clima.
- Descubrimiento mDNS/DNS-SD de servicios anunciados.
- Parser local de órdenes para listar dispositivos, control Roku, dispositivos domésticos y solicitudes de bloqueo/restauración de Internet.

## Límites reales que no deben ocultarse
- mDNS/SSDP no es el inventario completo de clientes Wi-Fi. Para mostrar todos los teléfonos y clientes conectados hace falta consultar la tabla de clientes del router.
- El parser entiende órdenes de bloqueo y restauración, pero en v167 no existe un adaptador de administración de router; no se debe afirmar que un bloqueo se ejecutó.
- El adaptador depende de fabricante, modelo, firmware y API/forma de administración autorizada. Se deja pendiente hasta identificar el módem Megacable del usuario.
- Los bloqueos temporales requieren persistencia del vencimiento y una tarea fiable de restauración; no se deben simular con un temporizador en memoria.
- Home Assistant necesita una instancia real encendida, URL y token autorizado. La aplicación Android no sustituye al servidor Home Assistant.
- El control Roku depende de que TV y teléfono estén en la misma LAN y que Roku ECP responda. Abrir una aplicación no garantiza buscar/reproducir automáticamente cualquier título.

## Seguridad requerida para completar el adaptador
- Nunca adivinar credenciales ni escanear fuera de la LAN propia.
- No almacenar contraseñas ni tokens en el repositorio.
- Mostrar nombre/IP/MAC solamente cuando el router los informe.
- Confirmar explícitamente el dispositivo y duración antes de bloquear.
- Excluir el teléfono que ejecuta NEXA, el router y equipos de infraestructura.
- Registrar el bloqueo y restaurarlo al vencer, incluso después de reiniciar el teléfono, y ofrecer restauración manual.
- Probar primero con un cliente secundario y verificar la recuperación de acceso.

## Plan de verificación
La compilación automatizada ejecuta `testDebugUnitTest` y `assembleDebug`, y comprueba identidad/versionado del APK. La compilación por sí sola no certifica las pruebas físicas con el Roku, Home Assistant ni el módem.
