<#
.SYNOPSIS
Reset the development environment to a clean state.

.DESCRIPTION
Performs a full reset of the development environment by:
1. Stopping all services
2. Removing Docker volumes and database data
3. Cleaning backend build artifacts
4. Preparing for fresh installation

Use this when you want to start with a completely clean environment.

This script runs natively on Windows and does not require bash or WSL.

.PARAMETER KeepDatabase
Preserve database volumes and data during reset.
Useful when you only want to clean build artifacts.

.PARAMETER Verbose
Display detailed execution information.

.EXAMPLE
.\scripts\reset-dev.ps1

Performs a complete reset, removing all data.

.EXAMPLE
.\scripts\reset-dev.ps1 -KeepDatabase

Cleans build artifacts but preserves database.

.EXAMPLE
.\scripts\reset-dev.ps1 -Verbose

Performs a complete reset with detailed output.

.NOTES
WARNING: This will delete all data in the development database!
Use -KeepDatabase to preserve the database during reset.

After reset, recreate backend/.env from template if needed:
Copy-Item backend/.env.template backend/.env
#>

param(
    [switch]$KeepDatabase,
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
    Write-Host "Resetting development environment" -ForegroundColor Green

    & powershell.exe -NoProfile -ExecutionPolicy Bypass -File (Join-Path $ScriptDir "stop-dev.ps1") -Verbose:$Verbose
    if ($LASTEXITCODE -ne 0) { throw "Could not stop the development stack (exit code $LASTEXITCODE)." }

    if ($KeepDatabase) {
        Write-Host "Preserving database volumes (--keep-database)" -ForegroundColor Yellow
        Stop-DockerCompose -ComposeFile (Join-Path $repoRoot "backend\docker-compose.yml")
    } else {
        Write-Host "Removing Docker volumes and data..." -ForegroundColor Yellow
        Stop-DockerCompose -ComposeFile (Join-Path $repoRoot "backend\docker-compose.yml") -Volumes
    }

    Write-Host "Cleaning backend build artifacts..." -ForegroundColor Cyan
    $backendDir = Join-Path $repoRoot "backend"
    $gradleWrapper = Join-Path $backendDir "gradlew.bat"
    if (Test-Path $gradleWrapper) {
        Execute-Process -FilePath $gradleWrapper -Arguments @("clean") -WorkingDirectory $backendDir
    } elseif (Get-Command gradle -ErrorAction SilentlyContinue) {
        Execute-Process -FilePath "gradle" -Arguments @("-p", $backendDir, "clean") -WorkingDirectory $backendDir
    } else {
        throw "Gradle wrapper and Gradle installation are both unavailable."
    }

    Write-Host "Reset complete. Recreate backend/.env from template if needed." -ForegroundColor Green
    Write-Host "" 
    if (-not $KeepDatabase) {
        Write-Host "Recreate backend/.env if needed:" -ForegroundColor Cyan
        Write-Host "  Copy-Item backend\.env.template backend\.env"
    }
    Write-Host "Start the development stack: .\scripts\start-dev.ps1" -ForegroundColor Cyan
    exit 0
}
catch {
    Write-Error "Error: $_"
    exit 1
}
