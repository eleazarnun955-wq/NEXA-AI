# NEXA CASA — módulo doméstico de NEXA AI v148

NEXA CASA se integra como un módulo del mismo asistente, sin crear una segunda app ni sustituir el cerebro local, el control del teléfono o el sistema de avatares.

## Capacidades previstas
- Inventario de dispositivos mediante fuentes compatibles (API del router, Roku ECP/SSDP, mDNS, Matter o Home Assistant).
- Mostrar el nombre anunciado; si no existe, permitir alias local sin inventar identidades.
- Control de TV y lanzamiento de apps mediante protocolos admitidos. Búsqueda/reproducción dentro de cada app depende de lo que exponga el fabricante.
- Luces, enchufes y clima solo con dispositivos y protocolos compatibles.
- Bloqueo temporal de Internet solo mediante API oficial del router y autorización de administrador. No equivale a desconectar el Wi-Fi del dispositivo.
- Confirmación explícita antes de acciones que bloqueen conectividad.

## Seguridad
- No escanear redes ajenas ni eludir aislamiento o credenciales.
- Credenciales fuera del repositorio y almacenadas en Android Keystore cuando se implemente el vínculo.
- No ejecutar órdenes ambiguas ni seleccionar dispositivos por coincidencia débil.

## Estado de v148 en esta etapa
Se han incorporado los modelos, contratos y parser local de intenciones, junto con pruebas unitarias. Estos componentes todavía no descubren equipos ni ejecutan órdenes en dispositivos físicos. La integración con el enrutador central de voz y los adaptadores de red se realizará después de validar la compilación y los tests.
