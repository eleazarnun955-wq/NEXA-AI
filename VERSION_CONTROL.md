# Control de versiones de NEXA AI

## Versión activa en esta rama

- Versión de producto: **NEXA AI v130**
- Paquete Android: `com.eleazarcompany.nexaai.v130`
- `versionCode`: `130`
- `versionName`: `1.0.0-v130`
- APK de CI: `NEXA-AI-v130-avatar-personas-apk`
- Rama: `nexa-v130-avatar-persona-polish`
- Base funcional: `nexa-v129-avatar-context-expansion`

## Regla obligatoria para cada entrega

1. Incrementar el número de versión en el nombre del APK, `applicationId`, `versionCode` y `versionName`.
2. Mantener cada `applicationId` nuevo para que las versiones de prueba puedan instalarse en paralelo sin reemplazar las anteriores.
3. Ejecutar pruebas JVM y compilar el APK.
4. Verificar con Android build tools el paquete y los números de versión del APK resultante.
5. No anunciar un APK como listo si la compilación, las pruebas o la verificación del paquete fallan.
6. Las pruebas automatizadas no sustituyen la instalación y prueba física en el teléfono.
7. No modificar ramas ni APK anteriores.

## Cambios previstos en v130

- Ampliar la selección contextual de vestuario y escenario para fotografía y transporte/logística.
- Añadir pruebas de selección de persona y presentación masculina/femenina.
- Conservar la identidad facial seleccionada al cambiar de profesión, ropa o estado conversacional.
- Mantener intactas las versiones v127, v128 y v129.

## Limitación conocida

Los identificadores de recursos de retratos oficiales ya están definidos, pero los retratos hiperrealistas originales todavía no están incluidos en el APK. No se considerará terminada esa integración hasta recibir los archivos de referencia y comprobarlos dentro del paquete.
