<#
.SYNOPSIS
Start backend development services and infrastructure.

.DESCRIPTION
Starts the complete development stack:
- Docker Compose services (PostgreSQL, Redis, RabbitMQ, Elasticsearch)
- Backend (Spring Boot API server with 'local' profile active)

This script runs natively on Windows and does not require bash or WSL.

.PARAMETER Verbose
Display detailed execution information.

.EXAMPLE
.\scripts\start-dev.ps1

Starts all services with default configuration.

.EXAMPLE
.\scripts\start-dev.ps1 -Verbose

Starts all services and displays detailed output.

.NOTES
Environment variables:
- BACKEND_PORT (default: 8081)
- SPRING_PROFILES_ACTIVE (set to 'local' by this script)

After successful startup, services will be available at:
- Backend: http://localhost:8081
- Swagger: http://localhost:8081/swagger-ui/index.html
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
    Assert-CommandExists -CommandName "docker" -Hint "Install Docker Desktop or Docker CLI and ensure it is on PATH."

    if ([string]::IsNullOrWhiteSpace($env:BACKEND_PORT)) {
        $backendPort = 8081
    } else {
        $backendPort = [int]$env:BACKEND_PORT
    }

    $env:BACKEND_PORT = $backendPort

    Write-Host "Freeing ports if necessary..." -ForegroundColor Cyan
    Free-Port -Port $backendPort

    Write-Host "Starting development stack..." -ForegroundColor Green

    Start-DockerCompose -ComposeFile (Join-Path $repoRoot "backend\docker-compose.yml")

    $backendDir = Join-Path $repoRoot "backend"
    $backendGradle = Join-Path $backendDir "gradlew.bat"
    if (-not (Test-Path $backendGradle)) {
        throw "Gradle wrapper not found: $backendGradle"
    }

    $backendPidFile = Join-Path $repoRoot "scripts\pids\backend.pid"
    $backendLogFile = Join-Path $repoRoot "logs\backend.log"

    # Clear old logs
    Clear-Content -Path $backendLogFile -ErrorAction SilentlyContinue

    # Activate the local profile for development
    $env:SPRING_PROFILES_ACTIVE = "local"

    Set-Content -Path $backendPidFile -Value "" -ErrorAction SilentlyContinue
    Start-BackgroundProcess -FilePath $backendGradle -Arguments @("bootRun") -WorkingDirectory $backendDir -PidFile $backendPidFile -LogFile $backendLogFile

    if (Wait-For-Http -Url "http://localhost:$backendPort/actuator/health" -TimeoutSeconds 120) {
        Write-Host "Backend is healthy" -ForegroundColor Green
    } else {
        Write-Warning "Backend did not become healthy within timeout."
        if (Test-Path $backendLogFile) {
            Write-Host "Last 20 lines of backend log:" -ForegroundColor Yellow
            Get-Content $backendLogFile -Tail 20
        }
        if (Test-Path "$backendLogFile.err") {
            Write-Host "Content of backend.log.err:" -ForegroundColor Red
            Get-Content "$backendLogFile.err"
        }
    }

    Write-Host "" 
    Write-Host "x Development stack started successfully" -ForegroundColor Green
    Write-Host "" 
    Write-Host "Services available at:" -ForegroundColor Cyan
    Write-Host "  Backend API:  http://localhost:$backendPort"
    Write-Host "  Swagger UI:   http://localhost:$backendPort/swagger-ui/index.html"
    Write-Host "" 
    Write-Host "View logs with:" -ForegroundColor Cyan
    Write-Host "  Get-Content logs/backend.log -Tail 50 -Wait"

    exit 0
}
catch {
    Write-Error "Error: $_"
    exit 1
}
