<#
.SYNOPSIS
Restart all development services.

.DESCRIPTION
Performs a complete restart of the development stack by:
1. Stopping all running services
2. Starting all services again

This is equivalent to:
.\scripts\stop-dev.ps1
.\scripts\start-dev.ps1

This script runs natively on Windows and does not require bash or WSL.

.PARAMETER Verbose
Display detailed execution information.

.EXAMPLE
.\scripts\restart-dev.ps1

Restarts all services.

.EXAMPLE
.\scripts\restart-dev.ps1 -Verbose

Restarts all services and displays detailed output.

.NOTES
All data in containers is preserved during restart.
Use reset-dev.ps1 to perform a full reset with data deletion.
#>

param(
    [switch]$Verbose
)

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$stopScript = Join-Path $ScriptDir "stop-dev.ps1"
$startScript = Join-Path $ScriptDir "start-dev.ps1"

try {
    if ($Verbose) {
        Write-Host "Using native Windows PowerShell mode" -ForegroundColor Cyan
        Write-Host ""
    }

    Write-Host "Restarting development stack..." -ForegroundColor Green
    & powershell.exe -NoProfile -ExecutionPolicy Bypass -File $stopScript -Verbose:$Verbose
    if ($LASTEXITCODE -ne 0) { throw "Stopping the development stack failed (exit code $LASTEXITCODE)." }
    & powershell.exe -NoProfile -ExecutionPolicy Bypass -File $startScript -Verbose:$Verbose
    if ($LASTEXITCODE -ne 0) { throw "Starting the development stack failed (exit code $LASTEXITCODE)." }

    Write-Host "" 
    Write-Host "x Development stack restarted successfully" -ForegroundColor Green
    exit 0
}
catch {
    Write-Error "Error: $_"
    exit 1
}
