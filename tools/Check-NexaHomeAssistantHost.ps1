# NEXA AI - comprobación de compatibilidad para Home Assistant
# SOLO LECTURA: no instala, modifica, detiene ni elimina programas o servicios.
$ErrorActionPreference = "Continue"

Write-Host ""
Write-Host "NEXA AI | Diagnóstico seguro del equipo anfitrión" -ForegroundColor Cyan
Write-Host "Este diagnóstico NO cambia la configuración de Windows." -ForegroundColor Yellow
Write-Host ""

$os = Get-CimInstance Win32_OperatingSystem
$cpu = Get-CimInstance Win32_Processor | Select-Object -First 1
$computer = Get-CimInstance Win32_ComputerSystem
$memoryTotalGB = [math]::Round($computer.TotalPhysicalMemory / 1GB, 2)
$memoryFreeGB = [math]::Round($os.FreePhysicalMemory / 1MB, 2)
$osArch = $os.OSArchitecture
$cpuArch = $cpu.DataWidth
$virtFirmware = $cpu.VirtualizationFirmwareEnabled
$vmExtensions = $cpu.VMMonitorModeExtensions
$slat = $cpu.SecondLevelAddressTranslationExtensions

Write-Host "=== SISTEMA ===" -ForegroundColor Cyan
Write-Host "Windows: $($os.Caption)"
Write-Host "Versión: $($os.Version) | Compilación: $($os.BuildNumber)"
Write-Host "Arquitectura de Windows: $osArch"
Write-Host "Arquitectura real de CPU: $cpuArch bits"
Write-Host "Procesador: $($cpu.Name)"
Write-Host "Núcleos: $($cpu.NumberOfCores) | Procesadores lógicos: $($cpu.NumberOfLogicalProcessors)"
Write-Host "RAM total: $memoryTotalGB GB | RAM libre aproximada: $memoryFreeGB GB"

Write-Host ""
Write-Host "=== VIRTUALIZACIÓN ===" -ForegroundColor Cyan
Write-Host "Virtualización habilitada en firmware: $virtFirmware"
Write-Host "Extensiones de monitor de VM: $vmExtensions"
Write-Host "SLAT: $slat"

Write-Host ""
Write-Host "=== ESPACIO EN DISCO ===" -ForegroundColor Cyan
$systemDrive = $env:SystemDrive
$disk = Get-CimInstance Win32_LogicalDisk -Filter "DeviceID='$systemDrive'"
if ($disk) {
    Write-Host "Unidad $systemDrive libre: $([math]::Round($disk.FreeSpace / 1GB, 2)) GB de $([math]::Round($disk.Size / 1GB, 2)) GB"
} else {
    Write-Host "No se pudo consultar el espacio de la unidad del sistema."
}

Write-Host ""
Write-Host "=== PUERTOS (SOLO LECTURA) ===" -ForegroundColor Cyan
foreach ($port in @(8787, 8123)) {
    $listeners = @()
    if (Get-Command Get-NetTCPConnection -ErrorAction SilentlyContinue) {
        $listeners = @(Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue)
    }
    if ($listeners.Count -gt 0) {
        $owners = ($listeners | ForEach-Object { "PID $($_.OwningProcess)" }) -join ", "
        Write-Host ("Puerto " + $port + ": EN USO (" + $owners + ")")
    } else {
        $netstatMatch = netstat -ano 2>$null | Select-String -Pattern "^\s*TCP\s+\S+:$port\s+\S+\s+LISTENING\s+(\d+)"
        if ($netstatMatch) {
            Write-Host ("Puerto " + $port + ": EN USO (netstat)")
        } else {
            Write-Host ("Puerto " + $port + ": sin escucha detectada")
        }
    }
}

Write-Host ""
Write-Host "=== EVALUACIÓN PRELIMINAR ===" -ForegroundColor Cyan
$blockers = [System.Collections.Generic.List[string]]::new()
$warnings = [System.Collections.Generic.List[string]]::new()
if ($osArch -match "32") {
    $blockers.Add("Windows anfitrión de 32 bits no admite el despliegue oficial recomendado de Home Assistant OS en VM.")
    Write-Host "NO COMPATIBLE PARA LA VM OFICIAL: Windows es de 32 bits. No se intentará instalar ni cambiar el sistema." -ForegroundColor Red
} elseif ($cpuArch -lt 64) {
    $blockers.Add("La CPU no informa soporte de 64 bits.")
    Write-Host "NO COMPATIBLE PARA LA VM OFICIAL: la CPU no informa soporte de 64 bits." -ForegroundColor Red
} else {
    Write-Host "Arquitectura base apta; todavía falta validar virtualización, memoria y espacio." -ForegroundColor Green
}
if ($memoryTotalGB -lt 8) {
    $warnings.Add("Menos de 8 GB de RAM: no instalar una VM junto a SEBAS PLAY sin evaluación adicional.")
    Write-Host "PRECAUCIÓN: menos de 8 GB de RAM total. Aunque Home Assistant tiene mínimos inferiores, no se recomienda compartir este equipo con SEBAS PLAY sin pruebas de carga." -ForegroundColor Yellow
} else {
    Write-Host "RAM total suficiente para continuar la evaluación; validar carga real de SEBAS PLAY." -ForegroundColor Green
}
if ($virtFirmware -ne $true -or $vmExtensions -ne $true) {
    $blockers.Add("La virtualización de hardware no aparece habilitada o disponible.")
    Write-Host "BLOQUEO: la virtualización aparece deshabilitada o no disponible en firmware." -ForegroundColor Red
}
if ($blockers.Count -gt 0) {
    Write-Host ("RESULTADO: BLOQUEADO. " + ($blockers -join " ")) -ForegroundColor Red
    $exitCode = 2
} elseif ($warnings.Count -gt 0) {
    Write-Host ("RESULTADO: REVISIÓN MANUAL NECESARIA. " + ($warnings -join " ")) -ForegroundColor Yellow
    $exitCode = 3
} else {
    Write-Host "RESULTADO: APTO PARA UNA EVALUACIÓN ADICIONAL; todavía no autoriza ni inicia una instalación." -ForegroundColor Green
    $exitCode = 0
}
Write-Host "Revisa los puertos 8787 (SEBAS PLAY) y 8123 (Home Assistant); no se modificó ninguno."

Write-Host ""
Write-Host "Copia el resultado de esta ventana y compártelo con NEXA/ChatGPT." -ForegroundColor Cyan
Write-Host "No contiene contraseñas ni tokens. No cierres ni detengas SEBAS PLAY."
exit $exitCode
