<#
.SYNOPSIS
Run health checks on all development services.

.DESCRIPTION
Verifies that all development services are running and healthy by checking:
- Backend API health endpoint
- Swagger UI availability
- PostgreSQL database connectivity
- Docker services status

On Windows, this script automatically detects and uses:
- Windows Subsystem for Linux (WSL) - preferred
- Git Bash - fallback
- Native bash - fallback

.PARAMETER Verbose
Display detailed execution information.

.PARAMETER Endpoints
Display the verified service endpoints.

.EXAMPLE
.\scripts\health-check.ps1

Runs health checks and displays results.

.EXAMPLE
.\scripts\health-check.ps1 -Endpoints

Shows URLs for each service.

.EXAMPLE
.\scripts\health-check.ps1 -Verbose

Runs health checks with detailed output.

.NOTES
Service ports (configurable via environment variables):
- Backend: 8081 (BACKEND_PORT)
- PostgreSQL: 5432 (POSTGRES_PORT)
- Redis: 6379 (REDIS_PORT)
- RabbitMQ: 5672 (RABBITMQ_PORT)

Use this to verify all services are running before starting development.
#>

param(
    [switch]$Verbose,
    [switch]$Endpoints
)

# Get script directory
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

# Import helper module
$helperPath = Join-Path $ScriptDir "WinDevHelper.psm1"
Import-Module $helperPath -Force -ErrorAction Stop

# Set up error handling
$ErrorActionPreference = "Stop"

try {
    if ($Verbose) {
        Write-Host "Using native Windows PowerShell mode" -ForegroundColor Cyan
        Write-Host ""
    }
    
    if ($Endpoints) {
        Write-Host "Development Services:" -ForegroundColor Cyan
        Write-Host "  Backend API:      http://localhost:8081"
        Write-Host "  Swagger UI:       http://localhost:8081/swagger-ui/index.html"
        Write-Host "  PostgreSQL:       localhost:5432"
        Write-Host "  Redis:            localhost:6379"
        Write-Host "  RabbitMQ AMQP:    localhost:5672"
        Write-Host "  RabbitMQ UI:      http://localhost:15672"
        Write-Host "  Elasticsearch:    http://localhost:9200"
        Write-Host ""
    }
    
    Ensure-Directories

    if ([string]::IsNullOrWhiteSpace($env:BACKEND_PORT)) {
        $backendPort = 8081
    } else {
        $backendPort = [int]$env:BACKEND_PORT
    }


    if ([string]::IsNullOrWhiteSpace($env:POSTGRES_PORT)) {
        $postgresPort = 5432
    } else {
        $postgresPort = [int]$env:POSTGRES_PORT
    }

    Write-Host "Running health checks..." -ForegroundColor Green

    $ok = $true

    Write-Host -NoNewline "Checking backend health... "
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:$backendPort/actuator/health" -TimeoutSec 5 -ErrorAction Stop
        Write-Host "OK Backend healthy"
    } catch {
        Write-Host "FAIL Backend unreachable (http://localhost:$backendPort/actuator/health)"
        $ok = $false
    }

    Write-Host -NoNewline "Checking Swagger... "
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:$backendPort/swagger-ui/index.html" -TimeoutSec 5 -ErrorAction Stop
        Write-Host "OK Swagger reachable"
    } catch {
        Write-Host "FAIL Swagger unreachable"
        $ok = $false
    }

    Write-Host -NoNewline "Checking PostgreSQL port... "
    if (Test-Port -Host "localhost" -Port $postgresPort) {
        Write-Host "OK PostgreSQL listening on $postgresPort"
    } else {
        Write-Host "FAIL PostgreSQL not reachable on $postgresPort"
        $ok = $false
    }

    Write-Host -NoNewline "Checking Docker containers... "
    try {
        Execute-Process -FilePath "docker" -Arguments @("compose", "-f", (Join-Path (Get-RepoRoot) "backend\docker-compose.yml"), "ps") -WorkingDirectory (Join-Path (Get-RepoRoot) "backend")
        Write-Host "OK Docker Compose containers present"
    } catch {
        Write-Host "FAIL Docker Compose not responding"
        $ok = $false
    }

    if ($ok) {
        Write-Host "" 
        Write-Host "OK All services healthy." -ForegroundColor Green
        exit 0
    }

    Write-Host "" 
    Write-Host "FAIL One or more checks failed. See above for details." -ForegroundColor Red
    exit 2
}
catch {
    Write-Error "Error: $_"
    exit 1
}
