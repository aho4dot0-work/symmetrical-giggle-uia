<#
.SYNOPSIS
Run end-to-end tests for the Chat App.

.DESCRIPTION
Performs a complete end-to-end test run by:
1. Starting Docker Compose infrastructure
2. Starting the backend server
3. Waiting for backend health check
4. Running e2e test suite
5. Cleaning up infrastructure

This script runs natively on Windows and does not require bash or WSL.

.PARAMETER BaseUrl
Backend API base URL for health checks.
Default: http://localhost:8081

.PARAMETER TimeoutSeconds
Timeout (in seconds) waiting for backend to become healthy.
Default: 120

.PARAMETER Verbose
Display detailed execution information.

.EXAMPLE
.\scripts\run-e2e.ps1

Runs e2e tests with default configuration.

.EXAMPLE
.\scripts\run-e2e.ps1 -BaseUrl "http://localhost:8081" -TimeoutSeconds 180

Runs e2e tests with custom base URL and extended timeout.

.EXAMPLE
.\scripts\run-e2e.ps1 -Verbose

Runs e2e tests with detailed output.

.NOTES
This script:
- Starts fresh infrastructure
- Removes all volumes and data after tests
- Returns the test exit code
- Suitable for CI/CD pipelines

Test reports are available at:
  backend/build/reports/tests/e2eTest/
#>

param(
    [string]$BaseUrl = "http://localhost:8081",
    [int]$TimeoutSeconds = 120,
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
    Assert-CommandExists -CommandName "docker" -Hint "Install Docker Desktop or Docker CLI and ensure it is on PATH."

    $repoRoot = Get-RepoRoot
    $backendCompose = Join-Path $repoRoot "backend\docker-compose.yml"
    Start-DockerCompose -ComposeFile $backendCompose

    Copy-EnvTemplateIfMissing -EnvFile (Join-Path $repoRoot "backend\.env") -TemplateFile (Join-Path $repoRoot "backend\.env.template")

    $backendDir = Join-Path $repoRoot "backend"
    $backendGradle = Join-Path $backendDir "gradlew.bat"
    if (-not (Test-Path $backendGradle)) {
        throw "Gradle wrapper not found: $backendGradle"
    }

    $bootRunPidFile = Join-Path $backendDir "build\bootRun.pid"
    $bootRunLogFile = Join-Path $backendDir "build\bootRun.log"
    $bootRunDir = Join-Path $backendDir "build"
    if (-not (Test-Path $bootRunDir)) {
        New-Item -ItemType Directory -Path $bootRunDir | Out-Null
    }

    $env:BASE_URL = $BaseUrl
    Write-Host "Starting backend (bootRun) in background..." -ForegroundColor Green
    Start-BackgroundProcess -FilePath $backendGradle -Arguments @("bootRun") -WorkingDirectory $backendDir -PidFile $bootRunPidFile -LogFile $bootRunLogFile

    Write-Host "Waiting for backend /actuator/health to be UP (timeout $TimeoutSeconds s)..." -ForegroundColor Cyan
    if (-not (Wait-For-Http -Url "$BaseUrl/actuator/health" -TimeoutSeconds $TimeoutSeconds)) {
        Write-Error "FAIL Backend did not become healthy within timeout. See $bootRunLogFile"
        throw "Backend startup timeout"
    }

    Write-Host "OK Backend is healthy. Running e2e tests..." -ForegroundColor Green
    Execute-Process -FilePath $backendGradle -Arguments @("e2eTest") -WorkingDirectory $backendDir

    Write-Host "Stopping backend..." -ForegroundColor Green
    Stop-ProcessByPidFile -PidFile $bootRunPidFile

    Write-Host "Tearing down infrastructure..." -ForegroundColor Green
    Stop-DockerCompose -ComposeFile $backendCompose -Volumes

    Write-Host "" 
    Write-Host "x End-to-end tests completed successfully" -ForegroundColor Green
    Write-Host "" 
    Write-Host "Test reports:" -ForegroundColor Cyan
    Write-Host "  backend/build/reports/tests/e2eTest/index.html"
    exit 0
}
catch {
    Write-Error "Error: $_"
    try {
        $bootRunPidFile = Join-Path (Get-RepoRoot) "backend\build\bootRun.pid"
        Stop-ProcessByPidFile -PidFile $bootRunPidFile
        Stop-DockerCompose -ComposeFile (Join-Path (Get-RepoRoot) "backend\docker-compose.yml") -Volumes
    } catch {
        Write-Warning "Cleanup failed: $_"
    }
    exit 1
}
