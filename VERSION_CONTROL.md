# Control de versiones de NEXA AI

## Versión activa en esta rama

- Versión de producto: **NEXA AI v129**
- Paquete Android: `com.eleazarcompany.nexaai.v129`
- `versionCode`: `129`
- `versionName`: `1.0.0-v129`
- APK de CI: `NEXA-AI-v129-cinco-ramas-apk`
- Rama: `nexa-v129-cinco-ramas-independent`
- Base funcional: `nexa-v128-cinco-ramas-independent`

## Regla obligatoria para cada entrega

1. Incrementar el número de versión en el nombre del APK, `applicationId`, `versionCode` y `versionName`.
2. Mantener cada `applicationId` nuevo para que las versiones de prueba puedan instalarse en paralelo sin reemplazar las anteriores.
3. Nombrar el artefacto de compilación `NEXA-AI-vNNN-<resumen>.apk`.
4. Ejecutar pruebas JVM y compilar el APK.
5. Verificar con Android build tools el paquete y los números de versión del APK resultante.
6. No anunciar un APK como listo si la compilación, las pruebas o la verificación del paquete fallan.
7. Las pruebas automatizadas no sustituyen la instalación y prueba física en el teléfono.

## Importante

El número de la versión del repositorio identifica el APK compilado desde esa rama. No demuestra qué versión está instalada actualmente en un teléfono; eso debe comprobarse en la información de la aplicación del dispositivo.

## Registro de v129

Versión independiente basada en v127. Se incrementaron `applicationId`, `versionCode`, `versionName`, etiqueta visible y artefacto de CI para permitir instalar v129 junto con v127. Esta rama no modifica la rama principal ni la v127.
