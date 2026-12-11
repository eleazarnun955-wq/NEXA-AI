# NEXA CASA v173 — control directo por red local

## Objetivo
Permitir que NEXA controle dispositivos compatibles directamente desde Android, sin convertir la laptop Windows del usuario en servidor Home Assistant. Esta rama parte de v172 y se mantiene separada; no cambia el servidor SEBAS PLAY ni la configuración de Windows.

## Capacidades existentes que se conservan
- Descubrimiento de televisores y reproductores Roku por SSDP, con validación de anuncios Roku ECP antes de consultar el equipo.
- Identificación del Roku y lectura de aplicaciones instaladas.
- Apertura de aplicaciones instaladas, volumen, reproducción/pausa y energía cuando el equipo se identifica como Roku TV.
- Escaneo LAN acotado y de solo lectura; los resultados no se presentan como inventario completo.
- Apertura del panel local del router y guía de bloqueo/desbloqueo. El flujo actual no cambia automáticamente las reglas del módem.
- Cliente Home Assistant opcional de v172, con URL/token cifrados en Android Keystore. Se conserva para quien ya tenga un servidor HA compatible; no se exige instalarlo en la laptop.

## Decisión de arquitectura
La laptop del usuario tiene Windows 10 de 32 bits, 4 GB de RAM y un Intel Pentium P6100. Las referencias técnicas consultadas indican que el P6100 no incorpora Intel VT-x. Por tanto, esta rama no intenta instalar Hyper-V, VirtualBox, WSL, una VM de Home Assistant ni servicios residentes en esa laptop. No se modifica ni se detiene SEBAS PLAY Fixed 2 (puerto 8787, raíz C:\\sebas play).

NEXA CASA funciona como controlador LAN desde el teléfono Android. Un dispositivo solo se controla cuando se identifica un protocolo/API compatible y se obtiene una respuesta válida del propio dispositivo. No se inventan endpoints ni se confirman acciones por adelantado.

## Adaptadores por protocolo (plan de integración)
1. **Roku ECP:** ya implementado en v172; requiere teléfono y Roku en la misma LAN y ECP accesible.
2. **Matter:** posible vía Android/Matter cuando se añada un commissioning real, permisos y librería compatible. No se afirmará compatibilidad universal sin emparejamiento físico.
3. **HTTP/REST local de fabricante:** añadir adaptadores por marca/modelo, con detección, autenticación local y lista permitida de comandos.
4. **Router:** mantener el flujo asistido mientras no se confirme una API estable para el firmware Megacable/ZTE exacto. No bloquear el propio teléfono ni cambiar reglas globales.
5. **Home Assistant externo:** mantener el cliente actual como integración opcional si el usuario dispone de otro equipo/servidor compatible.

## Seguridad y límites
- No escanear fuera de la subred local ni intentar acceder a redes ajenas.
- El escaneo actual solo detecta hosts que responden en puertos comunes; no descubre necesariamente todos los clientes Wi-Fi.
- No pedir ni almacenar contraseñas/tokens en el chat o repositorio.
- No apagar, reiniciar, bloquear ni desconectar un dispositivo sin identificarlo de forma única y validar el objetivo.
- Una respuesta HTTP exitosa confirma que el dispositivo aceptó la orden, no necesariamente que el cambio físico ocurrió.
- No abrir puertos del módem ni exponer servicios domésticos a Internet.

## Validación necesaria antes de distribuir APK
- Compilar con applicationId y versionCode nuevos, separados de v172.
- Ejecutar pruebas unitarias de parser, selección única, validación SSDP y seguridad.
- Probar físicamente en la misma Wi-Fi con el Hisense Roku del usuario.
- No declarar probada la detección/control de luces, enchufes, clima o cerraduras hasta conocer marca/modelo y completar una prueba real.
- No incluir una APK en esta rama hasta que exista un cambio de código probado; esta nota de arquitectura no es un instalador ni una APK.
