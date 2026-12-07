<#
.SYNOPSIS
Stop all development services.

.DESCRIPTION
Gracefully stops all running development services:
- Backend process
- Docker Compose services

This script runs natively on Windows and does not require bash or WSL.

.PARAMETER Verbose
Display detailed execution information.

.EXAMPLE
.\scripts\stop-dev.ps1

Stops all running services.

.EXAMPLE
.\scripts\stop-dev.ps1 -Verbose

Stops all services and displays detailed output.

.NOTES
This is a safe operation that can be run multiple times.
Non-running processes are ignored.
#>

param(
    [switch]$Verbose
)

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$helperPath = Join-Path $ScriptDir "WinDevHelper.psm1"
Import-Module $helperPath -Force -ErrorAction Stop
$ErrorActionPreference = "Stop"

try {
    if ($Verbose) {
        Write-Host "Using native Windows PowerShell mode" -ForegroundColor Cyan
        Write-Host ""
    }

    Ensure-Directories

    $repoRoot = Get-RepoRoot
    Write-Host "Stopping development stack..." -ForegroundColor Green

    Stop-ProcessByPidFile -PidFile (Join-Path $repoRoot "scripts\pids\backend.pid")

    # Extra safety: ensure ports are actually free
    Free-Port -Port 8081

    Stop-DockerCompose -ComposeFile (Join-Path $repoRoot "backend\docker-compose.yml")

    Write-Host "" 
    Write-Host "x Development stack stopped successfully" -ForegroundColor Green
    exit 0
}
catch {
    Write-Error "Error: $_"
    exit 1
}
