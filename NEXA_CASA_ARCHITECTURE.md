# NEXA CASA — módulo doméstico integrado de NEXA AI

NEXA CASA es una rama funcional dentro del mismo asistente, no una segunda aplicación. Conserva el cerebro local, la interfaz, la activación por voz y las cinco ramas anteriores.

## Integración v149
- Los comandos de CASA pasan por el enrutador central de mensajes sin bloquear el hilo visual.
- Descubrimiento local de equipos Roku mediante SSDP (multicast) y consulta de identidad por Roku ECP.\n- Adaptador RokuCasaDeviceDiscovery convierte los resultados al contrato común CasaDevice (tipo, nombre anunciado, IP, fabricante, estado y capacidades).
- Lectura de aplicaciones instaladas desde `/query/apps`; apertura de la app encontrada mediante `/launch/{id}`.
- Órdenes de energía `PowerOn/PowerOff` solo para dispositivos identificados explícitamente como Roku TV.\n- Controles de volumen, silencio y teclas Play/Pause mediante Roku ECP cuando el dispositivo informa que es Roku TV.
- La búsqueda y reproducción dentro de Netflix u otras apps no se da por garantizada; NEXA abre la app y comunica que el usuario debe completar la selección si la app no expone una interfaz de búsqueda controlable.
- Los equipos encontrados por SSDP no representan todos los dispositivos conectados al router. Para listar teléfonos, computadoras y otros clientes se necesita un adaptador/API del router compatible.

## Pendiente
- Adaptador de administración del router: requiere identificar fabricante/modelo y una API autorizada. No se bloquea ningún equipo por métodos genéricos o no verificados.
- Home Assistant/Matter/Tuya: conectar un proveedor compatible y sus permisos para luces, enchufes y clima.
- Validación física con el Hisense Roku del usuario. La compilación y las pruebas unitarias no prueban conectividad real con el televisor.

## Seguridad
- La búsqueda se limita a anuncios SSDP de Roku en la red local y valida que la dirección sea privada/local antes de consultar ECP.
- No se intenta adivinar credenciales ni acceder a redes ajenas.
- ECP usa HTTP en la LAN, por lo que Android permite tráfico claro para el adaptador local. Las solicitudes se dirigen únicamente al host anunciado por el propio dispositivo Roku.
- No almacenar contraseñas del router en el repositorio. Cuando se añada el adaptador, guardar secretos en Android Keystore y pedir confirmación antes de bloquear acceso a Internet.
- Bloquear Internet no equivale a desconectar el Wi-Fi del dispositivo.
