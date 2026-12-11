# NEXA CASA para Windows — instalador nativo x86

Este instalador instala un servicio Windows ligero, no una máquina virtual ni Home Assistant OS. Está dirigido a Windows 10 de 32 bits y equipos modestos. No usa ni modifica el puerto 8787 de SEBAS PLAY.

## Incluye
- Servicio de Windows NEXA CASA con inicio automático.
- API HTTP local en TCP 8766, protegida por token aleatorio generado durante la instalación.
- Descubrimiento de dispositivos UPnP/SSDP en la red local.
- Control básico de Roku ECP: teclas habituales y apertura de Netflix, YouTube, Prime Video, Disney+ y Hulu cuando estén disponibles en el televisor.

## Importante
- La instalación requiere aceptar el aviso de administrador de Windows.
- La API permite conexiones solo en el perfil de firewall privado y requiere la cabecera X-NEXA-TOKEN.
- El token se guarda localmente en nexa-casa.ini dentro de la carpeta de instalación. No lo publiques.
- Detectar un equipo no garantiza controlarlo. Focos, enchufes, clima y otros equipos necesitan una integración compatible que se añadirá por protocolo/marca.
- NEXA CASA es un puente nativo ligero; no es Home Assistant OS ni instala integraciones de Home Assistant.

## API
- GET http://IP-DE-LAPTOP:8766/health
- GET http://IP-DE-LAPTOP:8766/devices
- POST http://IP-DE-LAPTOP:8766/roku/IP-DEL-ROKU/keypress/Home
- POST http://IP-DE-LAPTOP:8766/roku/IP-DEL-ROKU/launch/Netflix

Todas las solicitudes requieren X-NEXA-TOKEN con el token local.

## Construcción
El workflow de GitHub Actions compila el servicio como ejecutable x86 con el compilador de .NET Framework y genera el instalador EXE con Inno Setup.
