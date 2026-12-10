# NEXA AI v169 — Control de red local

Rama: `nexa-v169-control-red-local`  
Identidad independiente: `com.eleazarcompany.nexaai.v169`, versionCode `169`, versionName `1.0.0-v169`.  
Etiqueta visible: `NEXA AI v169 - CONTROL DE RED`.

## Base preservada
Parte de `nexa-v168-casa-integracion`; no modifica la rama ni el APK v168. Conserva Roku ECP, Home Assistant opcional, descubrimiento mDNS/DNS-SD, avatares y funciones existentes.

## Hallazgo técnico
El descubrimiento mDNS actual enumera servicios anunciados (por ejemplo Cast, AirPlay, impresoras y Matter); no es un inventario de todos los clientes Wi-Fi. Los manuales públicos de ZTE GPON muestran que las funciones y menús de administración varían por modelo/firmware. TR-069 es gestión del operador mediante ACS y no debe confundirse con una API local para bloquear clientes.

## Implementación y seguridad
- Próximo paso de código: detectar la puerta de enlace local y comprobar, sin modificar ajustes, qué interfaz de administración responde en la LAN.
- Obtener clientes conectados solo mediante una interfaz/endpoint del router que se identifique y valide para el firmware exacto.
- No adivinar credenciales, no alterar TR-069, WAN, Wi-Fi ni firewall.
- No bloquear el teléfono que ejecuta NEXA, el router ni infraestructura.
- El bloqueo/restauración exige confirmación, persistencia de vencimiento y prueba primero con un dispositivo secundario.
- Si el firmware no expone una API local compatible, NEXA informará que la lista puede consultarse en la página del router pero no ofrecerá bloqueo automático.

## Verificación
CI ejecuta pruebas unitarias, compila APK y verifica package/version. CI no sustituye pruebas físicas con el módem Megacable ni certifica compatibilidad del firmware.
