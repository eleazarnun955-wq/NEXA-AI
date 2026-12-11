# NEXA AI — comprobacion segura para Home Assistant (v173)

## Importante: esto NO es un instalador de Home Assistant

Este paquete realiza un diagnostico de solo lectura. No instala hipervisores, Docker, servicios, controladores ni reglas de firewall; no modifica Windows; no detiene ni toca SEBAS PLAY.

### Uso de un solo clic

1. Descarga y extrae el paquete completo.
2. Haz doble clic en `NEXA-HOME-ASSISTANT-CHECK.bat`.
3. Espera a que termine. El informe se guarda en el Escritorio como `NEXA-HomeAssistant-diagnostico.txt`.
4. Comparte el contenido del informe.

No ejecutes el archivo desde dentro del ZIP: primero extrae toda la carpeta para que el BAT encuentre `tools\Check-NexaHomeAssistantHost.ps1`.

## Por que no se instala automaticamente en el equipo reportado

El equipo informado tiene Windows 10 de 32 bits, 4 GB de RAM, dos procesadores logicos y un Intel Pentium P6100. La guia oficial para Windows ejecuta Home Assistant OS en una maquina virtual y especifica un minimo de 2 GB de RAM y 2 vCPU. El P6100 aparece en la documentacion tecnica independiente como un procesador sin VT-x. Por tanto, la ruta de VM no es viable en esta laptop; no se intentara forzarla ni se reemplazara Windows, porque eso pondria en riesgo SEBAS PLAY.

El diagnostico comprueba las capacidades que Windows expone y reporta el estado real del equipo. Un resultado positivo tampoco autoriza por si solo una instalacion.

## Alternativa compatible

Mantener esta laptop con Windows y SEBAS PLAY intactos, y ejecutar Home Assistant OS en hardware dedicado compatible (por ejemplo, un mini PC x86-64 con UEFI o una Raspberry Pi 4/5). NEXA puede conectarse a esa instancia desde la misma red local. La configuracion de esa alternativa se hara solo despues de identificar el hardware disponible.

## Puertos observados

- 8787: SEBAS PLAY.
- 8123: puerto habitual de Home Assistant.

La comprobacion solo detecta si estan escuchando; no abre, cierra ni cambia puertos.
