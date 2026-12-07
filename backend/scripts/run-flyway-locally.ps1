<#
PowerShell helper: start Postgres (docker-compose), wait until port 5432 is ready,
run Flyway migrations via Gradle, then show Flyway info and recent Postgres logs.

Usage: Open PowerShell in the repository and run:
  .\backend\scripts\run-flyway-locally.ps1
#>

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$backendRoot = Resolve-Path (Join-Path $scriptDir "..")
Push-Location $backendRoot

try {
    Write-Host "Working directory: $PWD"

    Write-Host "Starting Postgres service via docker compose..."
    # If .env is missing but .env.template exists, create .env to provide defaults
    if (-not (Test-Path ".env") -and (Test-Path ".env.template")) {
        Write-Host "Creating .env from .env.template with default credentials..."
        Copy-Item -Path ".env.template" -Destination ".env"
    }

    docker compose -f docker-compose.yml up -d postgres

    $timeoutSeconds = 120
    $elapsed = 0
    $sleep = 1

    Write-Host "Waiting for Postgres to accept TCP connections on localhost:5432 (timeout ${timeoutSeconds}s)..."

    while ($true) {
        try {
            $tcp = New-Object System.Net.Sockets.TcpClient
            $async = $tcp.BeginConnect('127.0.0.1', 5432, $null, $null)
            $wait = $async.AsyncWaitHandle.WaitOne(1000)
            if ($wait -and $tcp.Connected) {
                $tcp.EndConnect($async)
                $tcp.Close()
                Write-Host "Postgres is accepting connections."
                break
            }
            $tcp.Close()
        } catch {
            # ignore and retry
        }

        Start-Sleep -Seconds $sleep
        $elapsed += $sleep
        if ($elapsed -ge $timeoutSeconds) {
            Write-Error "Timed out waiting for Postgres on port 5432 after ${timeoutSeconds}s. Check Docker logs or connectivity."
            break
        }
    }

    # NOTE: automatic DB/user creation disabled to avoid complex quoting issues in PowerShell.
    Write-Host "Ensure the database and user exist (see backend/.env.template for defaults):"
    Write-Host "  POSTGRES_DB=myapp  POSTGRES_USER=appuser  POSTGRES_PASSWORD=123456"
    Write-Host "If the DB/user do not exist, create them inside the postgres container before running Flyway."

    Write-Host "Attempting to run 'flywayMigrate' via Gradle..."
    $migrateSucceeded = $false
    if (Test-Path .\gradlew.bat) {
        & .\gradlew.bat --console=plain flywayMigrate --no-daemon
        if ($LASTEXITCODE -eq 0) { $migrateSucceeded = $true }
    } else {
        Write-Host "gradlew.bat not found; attempting 'gradle flywayMigrate' in PATH"
        & gradle flywayMigrate
        if ($LASTEXITCODE -eq 0) { $migrateSucceeded = $true }
    }

    if (-not $migrateSucceeded) {
        Write-Host "Gradle 'flywayMigrate' task not available or failed; falling back to starting the app (bootRun) so Flyway runs on startup."
        $logFile = Join-Path $env:TEMP "bootrun-flyway.log"
        $errFile = Join-Path $env:TEMP "bootrun-flyway.err.log"
        if (Test-Path $logFile) { Remove-Item $logFile -Force }
        if (Test-Path $errFile) { Remove-Item $errFile -Force }
        $bootProc = Start-Process -FilePath .\gradlew.bat -ArgumentList 'bootRun','--no-daemon' -RedirectStandardOutput $logFile -RedirectStandardError $errFile -PassThru
        Write-Host "Started bootRun (pid: $($bootProc.Id)). Waiting up to 60s for Flyway to apply migrations..."
        $found = $false
        for ($i=0; $i -lt 60; $i++) {
            Start-Sleep -Seconds 1
            if (Test-Path $logFile) {
                $content = Get-Content $logFile -Raw -ErrorAction SilentlyContinue
                    $errcontent = Get-Content $errFile -Raw -ErrorAction SilentlyContinue
                if ($content -match 'Successfully applied' -or $content -match 'Successfully resolved' -or $content -match 'Migrations successfully') {
                    $found = $true
                    break
                }
                    if ($errcontent -match 'Successfully applied' -or $errcontent -match 'Migrations successfully') {
                        $found = $true
                        break
                    }
            }
        }
        if ($found) {
            Write-Host "Detected Flyway migrations applied in bootRun logs. Stopping bootRun..."
            Stop-Process -Id $bootProc.Id -Force -ErrorAction SilentlyContinue
        } else {
            Write-Host "Did not detect Flyway completion in logs; leaving bootRun running. See $logFile for details."
        }
        Write-Host "Flyway info (gradle):"
        & .\gradlew.bat flywayInfo --no-daemon
    } else {
        Write-Host "Flyway migrate task completed successfully."
        Write-Host "Flyway info:"
        & .\gradlew.bat flywayInfo --no-daemon
    }

    Write-Host "Recent Postgres logs (last 200 lines):"
    docker compose -f docker-compose.yml logs --no-color --tail=200 postgres

    Write-Host "Done. If migrations failed, check the Gradle output and Postgres logs above."
} finally {
    Pop-Location
}
