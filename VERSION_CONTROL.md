# Control de versiones de NEXA AI

## Versión activa

- Versión de producto: **NEXA AI v149 - CASA**
- Paquete Android: `com.eleazarcompany.nexaai.v149`
- `versionCode`: `149`
- `versionName`: `1.0.0-v149`
- APK de CI: `NEXA-AI-v149.apk`
- Rama: `nexa-v149-roku-ecp-integration`
- Base conservada: NEXA AI v148

## Regla obligatoria para cada entrega

1. Incrementar el número de versión en el nombre del APK, `applicationId`, `versionCode` y `versionName`.
2. Mantener un `applicationId` distinto para instalar cada versión en paralelo.
3. Ejecutar pruebas JVM y compilar el APK.
4. Verificar el paquete y los números de versión del APK resultante.
5. No anunciar un APK como listo si la compilación, las pruebas o la verificación fallan.
6. Las pruebas automatizadas no sustituyen la instalación y prueba física en el teléfono.
7. No modificar ramas ni APK anteriores.

## Alcance de v149

- Descubrimiento local de reproductores y televisores Roku mediante SSDP.
- Lectura de identidad del equipo por Roku ECP.
- Apertura de aplicaciones instaladas y envío de órdenes de energía a Roku TV.
- Selección segura: si hay varios televisores posibles y la orden no identifica uno, NEXA no envía una acción ambigua.
- Mensajes que distinguen acciones ejecutadas de funciones todavía no conectadas.

## Pendiente de integración y prueba física

- El control Roku requiere que teléfono y TV estén en la misma red local y que ECP esté accesible.
- La búsqueda de títulos dentro de aplicaciones de streaming depende de cada aplicación; por ahora NEXA solo puede abrir la aplicación.
- El inventario de todos los dispositivos, bloqueo de Internet en el router, luces, enchufes y aire acondicionado requieren adaptadores específicos y compatibilidad del fabricante.
- La prueba real con el Hisense Roku del usuario sigue pendiente; una compilación correcta no demuestra que el TV responda.
