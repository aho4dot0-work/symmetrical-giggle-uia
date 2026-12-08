<#
.SYNOPSIS
Runs Backend end-to-end tests and cleans up resources started by this script.
.PARAMETER BaseUrl
Backend base URL used by the health check and E2E tests.
.PARAMETER TimeoutSeconds
Maximum time to wait for the Backend health endpoint.
.PARAMETER RemoveVolumes
Also remove Docker volumes after the test run. This deletes local service data.
#>
[CmdletBinding()]
param(
    [string]$BaseUrl = "http://localhost:8081",
    [ValidateRange(1, 3600)]
    [int]$TimeoutSeconds = 120,
    [switch]$RemoveVolumes
)

$ErrorActionPreference = "Stop"
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Import-Module (Join-Path $ScriptDir "WinDevHelper.psm1") -Force -ErrorAction Stop
$repoRoot = Get-RepoRoot
$backendDir = Join-Path $repoRoot "backend"
$composeFile = Join-Path $backendDir "docker-compose.yml"
$envFile = Join-Path $backendDir ".env"
$gradle = Join-Path $backendDir "gradlew.bat"
$pidFile = Join-Path $backendDir "build\bootRun.pid"
$logFile = Join-Path $backendDir "build\bootRun.log"
$composeStarted = $false
$exitCode = 0

try {
    Ensure-Directories
    Assert-CommandExists -CommandName "docker" -Hint "Install Docker Desktop and make sure Docker CLI is on PATH."
    if (-not (Test-Path $gradle)) { throw "Gradle wrapper not found: $gradle" }
    if (-not (Test-Path $composeFile)) { throw "Docker Compose file not found: $composeFile" }
    Copy-EnvTemplateIfMissing -EnvFile $envFile -TemplateFile (Join-Path $backendDir ".env.template")
    if (-not (Test-Path $envFile)) { throw "Environment file is missing: $envFile" }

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
        throw "Set POSTGRES_PASSWORD in backend/.env."
    }
    if ([string]::IsNullOrWhiteSpace($env:JWT_SECRET) -or [Text.Encoding]::UTF8.GetByteCount($env:JWT_SECRET) -lt 32) {
        throw "JWT_SECRET must contain at least 32 bytes. Generate one with: openssl rand -hex 32"
    }
    if ([string]::IsNullOrWhiteSpace($env:SPRING_DATASOURCE_PASSWORD)) { $env:SPRING_DATASOURCE_PASSWORD = $env:POSTGRES_PASSWORD }
    if ($env:SPRING_DATASOURCE_PASSWORD -ne $env:POSTGRES_PASSWORD) { throw "SPRING_DATASOURCE_PASSWORD must match POSTGRES_PASSWORD." }
    if ([string]::IsNullOrWhiteSpace($env:SPRING_DATASOURCE_URL)) {
        $database = if ($env:POSTGRES_DB) { $env:POSTGRES_DB } else { "myapp" }
        $port = if ($env:POSTGRES_PORT) { $env:POSTGRES_PORT } else { "5432" }
        $env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:$port/$database"
    }
    if ([string]::IsNullOrWhiteSpace($env:SPRING_DATASOURCE_USERNAME)) {
        $env:SPRING_DATASOURCE_USERNAME = if ($env:POSTGRES_USER) { $env:POSTGRES_USER } else { "appuser" }
    }
    $env:SPRING_PROFILES_ACTIVE = if ([string]::IsNullOrWhiteSpace($env:E2E_SPRING_PROFILE)) { "e2e" } else { $env:E2E_SPRING_PROFILE }

    $uri = [Uri]$BaseUrl
    if (-not $uri.IsAbsoluteUri -or $uri.Scheme -notin @("http", "https")) { throw "BaseUrl must be an absolute HTTP or HTTPS URL." }
    $env:BASE_URL = $BaseUrl.TrimEnd("/")
    if ([string]::IsNullOrWhiteSpace($env:BACKEND_PORT)) {
        $env:BACKEND_PORT = if ($uri.IsDefaultPort) { "8081" } else { [string]$uri.Port }
    }

    Write-Host "Validating Docker Compose configuration..."
    Execute-Process -FilePath "docker" -Arguments @("compose", "-f", $composeFile, "config", "--quiet") -WorkingDirectory $backendDir
    Write-Host "Starting E2E infrastructure..."
    $composeStarted = $true
    Start-DockerCompose -ComposeFile $composeFile

    $buildDir = Join-Path $backendDir "build"
    if (-not (Test-Path $buildDir)) { New-Item -ItemType Directory -Path $buildDir -Force | Out-Null }
    Write-Host "Starting Backend..."
    Start-BackgroundProcess -FilePath $gradle -Arguments @("bootRun") -WorkingDirectory $backendDir -PidFile $pidFile -LogFile $logFile

    $healthUrl = "$($env:BASE_URL)/actuator/health"
    Write-Host "Waiting for Backend health at $healthUrl (timeout $TimeoutSeconds seconds)..."
    if (-not (Wait-For-Http -Url $healthUrl -TimeoutSeconds $TimeoutSeconds)) {
        if (Test-Path $logFile) { Get-Content -Path $logFile -Tail 100 }
        throw "Backend did not become healthy within the configured timeout."
    }

    Write-Host "Backend is healthy. Running E2E tests..."
    Execute-Process -FilePath $gradle -Arguments @("e2eTest") -WorkingDirectory $backendDir
    Write-Host "E2E tests completed successfully. Report: backend/build/reports/tests/e2eTest/index.html"
}
catch {
    $exitCode = 1
    Write-Error "E2E execution failed: $_"
}
finally {
    if (Test-Path $pidFile) {
        try { Stop-ProcessByPidFile -PidFile $pidFile }
        catch { Write-Warning "Backend cleanup failed: $_"; $exitCode = 1 }
    }
    if ($composeStarted) {
        try {
            $downArgs = @("compose", "-f", $composeFile, "down")
            if ($RemoveVolumes) { $downArgs += "--volumes" }
            Execute-Process -FilePath "docker" -Arguments $downArgs -WorkingDirectory $backendDir
        }
        catch { Write-Warning "Docker Compose cleanup failed: $_"; $exitCode = 1 }
    }
}
if ($exitCode -ne 0) { exit $exitCode }
