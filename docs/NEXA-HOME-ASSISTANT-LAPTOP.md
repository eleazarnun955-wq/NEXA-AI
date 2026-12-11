# NEXA AI v173 — preparación segura de Home Assistant en la laptop

## Objetivo
Preparar una instalación de Home Assistant que pueda convivir con Windows y con el servidor SEBAS PLAY Fixed 2. No se debe reemplazar Windows, cambiar la configuración del módem, detener SEBAS PLAY ni modificar sus archivos.

## Estado actual
NEXA v172 ya incluye el cliente Android de Home Assistant: guarda la URL y el token cifrados con Android Keystore, prueba la conexión, consulta entidades y envía órdenes compatibles. La laptop anfitriona todavía no está instalada ni validada.

## Por qué primero se diagnostica
La instalación oficial de Home Assistant en Windows se ejecuta dentro de una máquina virtual. La documentación oficial indica un mínimo de 2 GB de RAM y 2 vCPU para la VM, además de firmware UEFI y una plataforma de virtualización compatible. Con una laptop de 4 GB que también ejecuta SEBAS PLAY, asignar esos recursos podría perjudicar Windows y el servidor multimedia. Si Windows es de 32 bits, no debemos intentar la VM oficial de 64 bits en ese entorno.

## Diagnóstico de solo lectura
1. Descarga `tools/Check-NexaHomeAssistantHost.ps1`.
2. En Windows, abre PowerShell. No cierres ni detengas SEBAS PLAY.
3. Ejecuta el archivo desde su carpeta con:
   `powershell -ExecutionPolicy Bypass -File .\Check-NexaHomeAssistantHost.ps1`
4. Copia el resultado completo. El script solo consulta Windows, RAM, CPU, virtualización, espacio libre y los puertos 8787/8123. No instala ni cambia nada.

## Reglas de seguridad
- No instalar Home Assistant OS directamente sobre el disco interno de Windows.
- No cambiar Fixed 2, el puerto 8787 ni la conexión Android↔laptop de SEBAS PLAY.
- No abrir puertos del módem ni publicar Home Assistant en Internet.
- No compartir el token de Home Assistant; NEXA lo almacena cifrado en el teléfono.
- No iniciar una VM hasta revisar el diagnóstico y confirmar que Windows y SEBAS PLAY conservarán recursos suficientes.

## Siguiente paso
Con el diagnóstico se decide si la laptop admite una VM sin comprometer SEBAS PLAY. Si no es viable, se mantiene la laptop intacta y se elige otra arquitectura compatible antes de instalar nada.
