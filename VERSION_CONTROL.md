# Control de versiones de NEXA AI

## Versión activa

- Versión de producto: **NEXA AI v150 - CASA**
- Paquete Android: `com.eleazarcompany.nexaai.v150`
- `versionCode`: `150`
- `versionName`: `1.0.0-v150`
- APK de CI: `NEXA-AI-v150.apk`
- Rama: `nexa-v150-roku-discovery-hardening`
- Base conservada: NEXA AI v149

## Regla obligatoria para cada entrega

1. Incrementar el número de versión en el nombre del APK, `applicationId`, `versionCode` y `versionName`.
2. Mantener un `applicationId` distinto para instalar cada versión en paralelo.
3. Ejecutar pruebas JVM y compilar el APK.
4. Verificar el paquete y los números de versión del APK resultante.
5. No anunciar un APK como listo si la compilación, las pruebas o la verificación fallan.
6. Las pruebas automatizadas no sustituyen la instalación y prueba física en el teléfono.
7. No modificar ramas ni APK anteriores.

## Mejoras de v150

- Envía varias búsquedas SSDP durante una ventana acotada para mejorar la probabilidad de recibir anuncios Roku.
- Recopila primero las direcciones anunciadas y consulta después cada Roku, evitando que un dispositivo lento bloquee la recepción de otros anuncios.
- Valida estado HTTP, encabezado `ST: roku:ecp`, esquema HTTP, puerto ECP esperado y dirección local antes de consultar el dispositivo.
- Añade pruebas unitarias para respuestas SSDP válidas y anuncios inválidos.
- Conserva las órdenes ECP de v149 y la selección de destino no ambiguo.

## Pendiente de integración y prueba física

- El control Roku requiere que teléfono y TV estén en la misma red local y que ECP esté accesible.
- La búsqueda de títulos dentro de aplicaciones de streaming depende de cada aplicación; por ahora NEXA solo puede abrir la aplicación.
- El inventario de todos los dispositivos, bloqueo de Internet en el router, luces, enchufes y aire acondicionado requieren adaptadores específicos y compatibilidad del fabricante.
- La prueba real con el Hisense Roku del usuario sigue pendiente; una compilación correcta no demuestra que el TV responda.
