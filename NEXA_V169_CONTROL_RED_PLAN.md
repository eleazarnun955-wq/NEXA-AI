# NEXA AI v169 — Control de red local

Rama: `nexa-v169-control-red-local`  
Identidad independiente: `com.eleazarcompany.nexaai.v169`, versionCode `169`, versionName `1.0.0-v169`.  
Etiqueta visible: `NEXA AI v169 - CONTROL DE RED`.

## Base preservada
Parte de `nexa-v168-casa-integracion`; no modifica la rama ni el APK v168. Conserva Roku ECP, Home Assistant opcional, descubrimiento mDNS/DNS-SD, avatares y funciones existentes.

## Perfil confirmado del módem del usuario
- Modelo confirmado: ZTE ZXHN F679L (Megacable).
- Es un GPON ONT AC1200 de doble banda Wi-Fi 5, con cuatro puertos Gigabit Ethernet y gestión TR-069 según la ficha oficial de ZTE: https://www.zte.com.cn/global/home_and_enterprise/campus_network/zxhn_F679L.html
- TR-069 confirma gestión por ACS del operador; no demuestra que exista una API local disponible para NEXA.
- Existe un tutorial público dedicado exactamente al ZTE ZXHN F679L de Megacable que demuestra el bloqueo de dispositivos desde su panel web: https://www.youtube.com/watch?v=vdtudCVnlT8
- Ese tutorial confirma que el control manual desde la interfaz del equipo es una vía real, pero no documenta endpoints HTTP, autenticación programática ni una API local. No automatizar solicitudes basándose solo en el video.
- No se encontró documentación pública verificable del firmware específico de Megacable para este F679L que confirme rutas/endpoints de inventario o bloqueo. No reutilizar endpoints de F670/F680 ni credenciales de otros proveedores.

## Hallazgo técnico
El descubrimiento mDNS actual enumera servicios anunciados (por ejemplo Cast, AirPlay, impresoras y Matter); no es un inventario de todos los clientes Wi-Fi. Los manuales públicos de otros ZTE (por ejemplo F670) describen listas de clientes asociados y ACL por MAC, pero son referencias de familia y no prueban que el firmware Megacable del F679L exponga los mismos menús o endpoints: https://device.report/m/95469b4741097be3171dafa36f84d1cda6bb2314807a0a21587545a7baef1770.pdf
TR-069 es gestión del operador mediante ACS y no debe confundirse con una API local para bloquear clientes.

## Implementación v169 y seguridad
- Añadido `CasaRouterLocal`: detecta la puerta de enlace IPv4 predeterminada del teléfono y comprueba únicamente los puertos web habituales 80, 443, 8080 y 8443 con conexiones TCP de solo lectura.
- Añadidos los comandos de voz «abre la configuración del módem» y «entra al router», además de los controles «Detectar módem» y «Abrir panel del módem» en NEXA CASA.
- El acceso abre el navegador del teléfono; no inicia sesión, no intenta adivinar credenciales y no cambia parámetros del router.
- Esta detección confirma únicamente la puerta de enlace y una posible interfaz web. No identifica por sí sola el firmware ni demuestra que exista API de inventario o bloqueo de clientes.
- Próximo paso: identificar visualmente en el panel autenticado el firmware/build y las páginas de clientes conectados/Access Control; después evaluar si el navegador usa una API interna documentable y estable. Hasta entonces, mantener el acceso manual y no automatizar acciones.
- No adivinar credenciales, no alterar TR-069, WAN, Wi-Fi ni firewall.
- No bloquear el teléfono que ejecuta NEXA, el router ni infraestructura.
- El bloqueo/restauración exige confirmación, persistencia de vencimiento y prueba primero con un dispositivo secundario.
- Si el firmware no expone una API local compatible, NEXA informará que la lista puede consultarse en la página del router pero no ofrecerá bloqueo automático.

## Verificación
CI ejecuta pruebas unitarias, compila APK y verifica package/version. CI no sustituye pruebas físicas con el módem Megacable ni certifica compatibilidad del firmware.
