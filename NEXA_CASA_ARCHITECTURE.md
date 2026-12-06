# NEXA CASA — sexta rama de NEXA AI

## Objetivo
NEXA CASA agrega control por voz de dispositivos domésticos y administración autorizada de la red local. Es un módulo de la misma aplicación y del mismo asistente: no crea una segunda app, no sustituye el cerebro local, no cambia el control del teléfono ni modifica la selección/visualización de avatares.

## Base de trabajo
Esta rama nace de `nexa-v125-cinco-ramas-integradas`. El trabajo de CASA se mantiene aislado en clases `Casa*` hasta que sus pruebas estén listas para integrarse con el enrutador central de voz. No se modifica `MainActivity`, `LocalAiManager`, `AndroidActionRouter`, `WakeWordService` ni `AvatarPersonaRouter` en esta primera etapa.

## Capacidades previstas
1. Descubrir dispositivos mediante protocolos compatibles: Roku ECP/SSDP, mDNS/DNS-SD, Matter o integraciones locales como Home Assistant.
2. Mostrar el nombre anunciado por cada dispositivo/router, tipo, fabricante y estado. Si no se anuncia un nombre fiable, permitir un alias local elegido por el usuario; no inventar nombres.
3. Controlar televisores y aplicaciones de streaming únicamente mediante APIs/protocolos admitidos por el fabricante y la aplicación. La búsqueda/reproducción dentro de Netflix depende de las funciones que Netflix/Roku expongan.
4. Controlar luces, enchufes, climatización y audio mediante Matter, Home Assistant o APIs locales compatibles.
5. Administrar el acceso a Internet de un dispositivo mediante la API oficial del router o un controlador compatible. Un bloqueo del router no apaga el Wi-Fi del teléfono: restringe su acceso a la red/Internet. El tiempo de bloqueo y la reconexión automática los ejecuta un servicio persistente autorizado.
6. Conservar control por voz en español y permitir que el cerebro local entienda órdenes naturales, pero delegar la ejecución en adaptadores explícitos.

## Seguridad y límites
- No escanear redes ajenas ni intentar eludir contraseñas, aislamiento de clientes o controles del router.
- El usuario debe ser administrador de la red y vincular explícitamente el router/dispositivos.
- Guardar credenciales en almacenamiento seguro del dispositivo; nunca en el repositorio ni en registros.
- Exigir confirmación del propietario antes de bloquear el acceso de un dispositivo y mostrar el dispositivo exacto que se bloqueará.
- Usar identificadores estables y permitir alias; IP y nombre de host pueden cambiar. La MAC puede estar aleatorizada.
- Si un dispositivo no anuncia su nombre, mostrarlo como desconocido hasta que el usuario le asigne un alias.
- Los comandos sin dispositivo inequívoco deben pedir aclaración; no ejecutar acciones por coincidencias débiles.
- Las acciones de energía/seguridad deben distinguir apagar un dispositivo, apagar una luz y bloquear Internet.

## Contratos de esta primera etapa
- `CasaDevice`: identidad, nombre anunciado, alias, IP/MAC opcionales, tipo, estado, origen de descubrimiento y capacidades.
- `CasaIntent`: intenciones de lista, reproducción, energía, brillo y bloqueo/restauración de Internet.
- `CasaDeviceDiscovery`, `CasaSmartHomeController`, `CasaRouterAccessController`: interfaces para integrar protocolos concretos sin acoplarlos al cerebro ni a la interfaz.
- `CasaCommandParser`: extracción determinista inicial de intenciones; no ejecuta acciones.

## Estado
Base de arquitectura y parser inicial. Aún no se ha conectado un router real, un televisor ni un foco; no hay descubrimiento ni control físico implementado en esta etapa. La siguiente etapa debe agregar pruebas de parser y adaptadores de descubrimiento/control con un dispositivo de prueba, y después conectar el enrutador central de voz sin alterar los módulos existentes.
