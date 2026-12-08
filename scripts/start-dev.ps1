<#
.SYNOPSIS
Starts local backend infrastructure and the Spring Boot application.
#>
[CmdletBinding()]
param()

$ErrorActionPreference = "Stop"
$pidFile = $null
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Import-Module (Join-Path $ScriptDir "WinDevHelper.psm1") -Force -ErrorAction Stop

try {
    Ensure-Directories
    $repoRoot = Get-RepoRoot
    $backendDir = Join-Path $repoRoot "backend"
    $envFile = Join-Path $backendDir ".env"
    Copy-EnvTemplateIfMissing -EnvFile $envFile -TemplateFile (Join-Path $backendDir ".env.template")

    foreach ($line in Get-Content -Path $envFile) {
        $entry = $line.Trim()
        if ([string]::IsNullOrWhiteSpace($entry) -or $entry.StartsWith("#")) { continue }
        $separator = $entry.IndexOf("=")
        if ($separator -le 0) { continue }
        $key = $entry.Substring(0, $separator).Trim()
        $value = $entry.Substring($separator + 1).Trim()
        if ($value.Length -ge 2 -and (($value.StartsWith('"') -and $value.EndsWith('"')) -or ($value.StartsWith("'") -and $value.EndsWith("'")))) {
            $value = $value.Substring(1, $value.Length - 2)
        }
        [Environment]::SetEnvironmentVariable($key, $value, "Process")
    }

    if ([string]::IsNullOrWhiteSpace($env:POSTGRES_PASSWORD) -or $env:POSTGRES_PASSWORD.StartsWith("CHANGE_ME_")) {
        throw "Replace POSTGRES_PASSWORD in backend/.env."
    }
    if ([string]::IsNullOrWhiteSpace($env:JWT_SECRET) -or $env:JWT_SECRET.Length -lt 32) {
        throw "JWT_SECRET must contain at least 32 characters. Generate it with: openssl rand -hex 32"
    }
    if ([string]::IsNullOrWhiteSpace($env:SPRING_DATASOURCE_PASSWORD)) { $env:SPRING_DATASOURCE_PASSWORD = $env:POSTGRES_PASSWORD }
    if ($env:SPRING_DATASOURCE_PASSWORD -ne $env:POSTGRES_PASSWORD) { throw "SPRING_DATASOURCE_PASSWORD must match POSTGRES_PASSWORD." }
    if ([string]::IsNullOrWhiteSpace($env:SPRING_DATASOURCE_URL)) {
        $db = if ($env:POSTGRES_DB) { $env:POSTGRES_DB } else { "myapp" }
        $env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/$db"
    }
    if ([string]::IsNullOrWhiteSpace($env:SPRING_DATASOURCE_USERNAME)) {
        $env:SPRING_DATASOURCE_USERNAME = if ($env:POSTGRES_USER) { $env:POSTGRES_USER } else { "appuser" }
    }
    if ([string]::IsNullOrWhiteSpace($env:BACKEND_PORT)) { $env:BACKEND_PORT = "8081" }

    $backendGradle = Join-Path $backendDir "gradlew.bat"
    if (-not (Test-Path $backendGradle)) { throw "Gradle wrapper not found: $backendGradle" }
    Start-DockerCompose -ComposeFile (Join-Path $backendDir "docker-compose.yml")

    $pidFile = Join-Path $repoRoot "logs\pids\backend.pid"
    $logFile = Join-Path $repoRoot "logs\backend.log"
    $env:SPRING_PROFILES_ACTIVE = "local"
    Start-BackgroundProcess -FilePath $backendGradle -Arguments @("bootRun") -WorkingDirectory $backendDir -PidFile $pidFile -LogFile $logFile

    if (-not (Wait-For-Http -Url "http://localhost:$($env:BACKEND_PORT)/actuator/health" -TimeoutSeconds 120)) {
        if (Test-Path $logFile) { Get-Content $logFile -Tail 30 }
        throw "Backend startup could not be verified."
    }
    Write-Host "Backend is healthy: http://localhost:$($env:BACKEND_PORT)" -ForegroundColor Green
}
catch {
    if ($pidFile -and (Test-Path $pidFile)) {
        Stop-ProcessByPidFile -PidFile $pidFile
    }
    Write-Error "Development startup failed: $_"
    exit 1
}
