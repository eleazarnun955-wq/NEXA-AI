@echo off
setlocal EnableExtensions
title NEXA AI - Diagnostico Home Assistant

rem Trabajar desde la carpeta donde esta este archivo, incluso si la ruta tiene espacios.
pushd "%~dp0" >nul 2>&1
if errorlevel 1 (
  echo ERROR: Windows no puede acceder a la carpeta del diagnostico.
  echo Mueve la carpeta completa a una ubicacion local, por ejemplo Documentos.
  echo No se ha instalado ni modificado nada.
  pause
  exit /b 10
)

set "SCRIPT=%CD%\tools\Check-NexaHomeAssistantHost.ps1"
set "REPORT=%CD%\NEXA-HomeAssistant-diagnostico.txt"

echo NEXA AI - comprobacion segura del equipo
echo Este proceso NO instala software ni modifica Windows.
echo.

if not exist "%SCRIPT%" (
  echo ERROR: No encuentro el archivo:
  echo "%SCRIPT%"
  echo.
  echo Comprueba que hayas extraido TODO el ZIP y que la carpeta tools
  echo este junto a este archivo .bat.
  echo No se ha instalado ni modificado nada.
  echo.
  pause
  popd
  exit /b 11
)

where powershell.exe >nul 2>&1
if errorlevel 1 (
  echo ERROR: No se encontro Windows PowerShell.
  echo No se ha instalado ni modificado nada.
  pause
  popd
  exit /b 12
)

powershell.exe -NoLogo -NoProfile -ExecutionPolicy Bypass -File "%SCRIPT%" > "%REPORT%" 2>&1
set "RESULT=%ERRORLEVEL%"

if exist "%REPORT%" (
  type "%REPORT%"
) else (
  echo ERROR: No se pudo crear el informe junto al archivo .bat.
)

echo.
echo Informe: "%REPORT%"
if "%RESULT%"=="0" (
  echo APTO PARA EVALUACION ADICIONAL. Esto NO inicia una instalacion.
) else if "%RESULT%"=="2" (
  echo BLOQUEADO: no se instalara ninguna maquina virtual.
) else if "%RESULT%"=="3" (
  echo REVISION NECESARIA: no se instalara nada automaticamente.
) else if "%RESULT%"=="11" (
  echo FALTA EL SCRIPT: extrae el ZIP completo antes de ejecutar.
) else (
  echo El diagnostico termino con codigo %RESULT%.
)
echo.
pause
popd
exit /b %RESULT%
