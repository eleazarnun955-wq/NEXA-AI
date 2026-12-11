@echo off
setlocal
title NEXA AI - Diagnostico Home Assistant
set "SCRIPT=%~dp0tools\Check-NexaHomeAssistantHost.ps1"
set "REPORT=%~dp0NEXA-HomeAssistant-diagnostico.txt"

echo NEXA AI - comprobacion segura del equipo
echo Este proceso NO instala software ni modifica Windows.
echo.

if not exist "%SCRIPT%" (
  echo ERROR: No encuentro el archivo:
  echo "%SCRIPT%"
  echo.
  echo Extrae TODO el contenido del ZIP a una carpeta normal.
  echo No ejecutes el BAT desde la vista previa del ZIP.
  echo Deben quedar juntos este BAT y la carpeta tools.
  echo.
  pause
  exit /b 10
)

where powershell.exe >nul 2>&1
if errorlevel 1 (
  echo ERROR: Windows no encuentra PowerShell.
  echo No se ha instalado ni modificado nada.
  pause
  exit /b 11
)

powershell.exe -NoLogo -NoProfile -ExecutionPolicy Bypass -File "%SCRIPT%" > "%REPORT%" 2>&1
set "RESULT=%ERRORLEVEL%"

if exist "%REPORT%" (
  type "%REPORT%"
) else (
  echo ERROR: No se pudo crear el informe en esta carpeta.
)

echo.
echo Informe: "%REPORT%"
if "%RESULT%"=="0" (
  echo El equipo puede pasar a una evaluacion adicional. Esto NO inicia una instalacion.
) else if "%RESULT%"=="2" (
  echo BLOQUEADO: no se instalara ninguna maquina virtual.
) else if "%RESULT%"=="3" (
  echo REVISION NECESARIA: no se instalara nada automaticamente.
) else (
  echo No se pudo completar el diagnostico. Codigo: %RESULT%
)
echo.
pause
exit /b %RESULT%
