# WinDevHelper.psm1
# Native Windows helper module for PowerShell script execution.
# Provides cross-script support for process management, Docker Compose, and health checks.

function Get-RepoRoot {
    # $PSScriptRoot is the directory that contains this module (scripts).
    # The repository root is the parent of the scripts directory.
    return Split-Path -Parent $PSScriptRoot
}

function Ensure-Directories {
    $repoRoot = Get-RepoRoot
    $dirs = @(
        "$repoRoot\logs",
        "$repoRoot\logs\pids"
    )

    foreach ($dir in $dirs) {
        if (-not (Test-Path $dir)) {
            New-Item -ItemType Directory -Path $dir | Out-Null
        }
    }
}

function Get-CommandPath {
    param(
        [Parameter(Mandatory = $true)]
        [string]$CommandName
    )

    $commands = Get-Command $CommandName -ErrorAction SilentlyContinue
    if (-not $commands) {
        return $null
    }

    $preferred = $commands |
        Where-Object { $_.CommandType -in @('Application', 'ExternalScript') } |
        Sort-Object -Property @{Expression = {
            switch -Regex ($_.Source.ToLower()) {
                '\.cmd$' { 0 }
                '\.exe$' { 1 }
                '\.com$' { 2 }
                '\.ps1$' { 3 }
                default { 4 }
            }
        }} -Descending:$false |
        Select-Object -First 1

    if ($preferred) {
        return $preferred.Source
    }

    return $commands[0].Source
}

function Assert-CommandExists {
    param(
        [Parameter(Mandatory = $true)]
        [string]$CommandName,
        [string]$Hint = "Ensure it is installed and available on PATH."
    )

    if (-not (Get-CommandPath -CommandName $CommandName)) {
        throw "Required command '$CommandName' not found. $Hint"
    }
}

function Execute-Process {
    param(
        [Parameter(Mandatory = $true)]
        [string]$FilePath,

        [string[]]$Arguments = @(),

        [string]$WorkingDirectory = (Get-RepoRoot)
    )

    if (Test-Path $FilePath) {
        $executablePath = $FilePath
    } else {
        $executablePath = Get-CommandPath -CommandName $FilePath
        if (-not $executablePath) {
            throw "Executable not found: $FilePath"
        }
    }

    if ($executablePath -match '\.ps1$') {
        $powershellPath = Get-CommandPath -CommandName 'powershell.exe'
        if (-not $powershellPath) {
            throw "Powershell executable not found."
        }
        $Arguments = @('-NoProfile', '-ExecutionPolicy', 'Bypass', '-File', $executablePath) + $Arguments
        $executablePath = $powershellPath
    }

    $argumentText = if ($Arguments.Count -gt 0) { $Arguments -join ' ' } else { '' }
    Write-Host "Executing: $executablePath $argumentText" -ForegroundColor Cyan

    $process = Start-Process -FilePath $executablePath -ArgumentList $Arguments -WorkingDirectory $WorkingDirectory -NoNewWindow -Wait -PassThru
    if ($process.ExitCode -ne 0) {
        throw "Command failed with exit code $($process.ExitCode): $executablePath $argumentText"
    }

    return $process.ExitCode
}

function Start-BackgroundProcess {
    param(
        [Parameter(Mandatory = $true)]
        [string]$FilePath,

        [Parameter(Mandatory = $true)]
        [string[]]$Arguments,

        [Parameter(Mandatory = $true)]
        [string]$WorkingDirectory,

        [Parameter(Mandatory = $true)]
        [string]$PidFile,

        [Parameter(Mandatory = $true)]
        [string]$LogFile
    )

    if (-not (Test-Path $WorkingDirectory)) {
        throw "Working directory not found: $WorkingDirectory"
    }

    $logDir = Split-Path -Parent $LogFile
    if (-not (Test-Path $logDir)) {
        New-Item -ItemType Directory -Path $logDir | Out-Null
    }

    if (Test-Path $FilePath) {
        $executablePath = $FilePath
    } else {
        $executablePath = Get-CommandPath -CommandName $FilePath
        if (-not $executablePath) {
            throw "Executable not found: $FilePath"
        }
    }

    $argumentText = if ($Arguments.Count -gt 0) { @($Arguments | ForEach-Object { if ($_ -match '\s') { '"' + ($_ -replace '"', '""') + '"' } else { $_ } }) -join ' ' } else { '' }
    Write-Host "Starting background process: $executablePath $argumentText" -ForegroundColor Cyan

    $stderrFile = "$LogFile.err"
    if ($executablePath -match '\.ps1$') {
        $powershellPath = Get-CommandPath -CommandName 'powershell.exe'
        if (-not $powershellPath) {
            throw "Powershell executable not found."
        }
        $Arguments = @('-NoProfile', '-ExecutionPolicy', 'Bypass', '-File', $executablePath) + $Arguments
        $executablePath = $powershellPath
        $argumentText = if ($Arguments.Count -gt 0) { @($Arguments | ForEach-Object { if ($_ -match '\s') { '"' + ($_ -replace '"', '""') + '"' } else { $_ } }) -join ' ' } else { '' }
        $process = Start-Process -FilePath $executablePath -ArgumentList $Arguments -WorkingDirectory $WorkingDirectory -RedirectStandardOutput $LogFile -RedirectStandardError $stderrFile -WindowStyle Hidden -PassThru
    }
    elseif ($executablePath -match '\.(bat|cmd)$') {
        $cmdPath = Get-CommandPath -CommandName "cmd.exe"
        if (-not $cmdPath) {
            throw "Required command 'cmd.exe' not found. Ensure cmd.exe is available on PATH."
        }

        $batCommand = if ($argumentText) { '"' + ($executablePath -replace '"', '""') + '" ' + $argumentText } else { '"' + ($executablePath -replace '"', '""') + '"' }
        $process = Start-Process -FilePath $cmdPath -ArgumentList '/c', $batCommand -WorkingDirectory $WorkingDirectory -RedirectStandardOutput $LogFile -RedirectStandardError $stderrFile -WindowStyle Hidden -PassThru
    } else {
        $process = Start-Process -FilePath $executablePath -ArgumentList $Arguments -WorkingDirectory $WorkingDirectory -RedirectStandardOutput $LogFile -RedirectStandardError $stderrFile -WindowStyle Hidden -PassThru
    }

    Set-Content -Path $PidFile -Value $process.Id
    return $process.Id
}

function Stop-ProcessByPidFile {
    param(
        [Parameter(Mandatory = $true)]
        [string]$PidFile
    )

    if (-not (Test-Path $PidFile)) {
        return
    }

    try {
        $pidText = Get-Content -Path $PidFile -ErrorAction Stop | Select-Object -First 1
        $processId = 0
        if (-not [int]::TryParse($pidText, [ref]$processId) -or $processId -le 0) {
            Write-Warning "PID file does not contain a valid process ID: $PidFile"
            return
        }

        $process = Get-Process -Id $processId -ErrorAction SilentlyContinue
        if ($null -eq $process) {
            return
        }

        Write-Host "Stopping process tree rooted at PID $processId" -ForegroundColor Cyan
        $taskkill = Get-CommandPath -CommandName "taskkill.exe"
        if ($taskkill) {
            & $taskkill /PID $processId /T /F 2>$null | Out-Null
            if ($LASTEXITCODE -ne 0) {
                Stop-Process -Id $processId -Force -ErrorAction SilentlyContinue
            }
        } else {
            Stop-Process -Id $processId -Force -ErrorAction SilentlyContinue
        }
    }
    catch {
        Write-Warning "Could not stop process from PID file ${PidFile}: $_"
    }
    finally {
        Remove-Item -Path $PidFile -ErrorAction SilentlyContinue
    }
}

function Wait-For-Http {
    param(
        [Parameter(Mandatory = $true)]
        [string]$Url,

        [int]$TimeoutSeconds = 60
    )

    $deadline = [DateTime]::UtcNow.AddSeconds($TimeoutSeconds)
    while ([DateTime]::UtcNow -lt $deadline) {
        try {
            $response = Invoke-WebRequest -Uri $Url -TimeoutSec 5 -ErrorAction Stop
            if ($response.StatusCode -ge 200 -and $response.StatusCode -lt 400) {
                return $true
            }
        } catch {
            Start-Sleep -Seconds 2
        }
    }

    return $false
}

function Test-Port {
    param(
        [Parameter(Mandatory = $true)]
        [string]$Host,

        [Parameter(Mandatory = $true)]
        [int]$Port
    )

    if (Get-Command Test-NetConnection -ErrorAction SilentlyContinue) {
        $result = Test-NetConnection -ComputerName $Host -Port $Port -WarningAction SilentlyContinue
        return $result.TcpTestSucceeded
    }

    try {
        $client = New-Object System.Net.Sockets.TcpClient
        $async = $client.BeginConnect($Host, $Port, $null, $null)
        if ($async.AsyncWaitHandle.WaitOne(2000)) {
            $client.EndConnect($async)
            $client.Close()
            return $true
        }
        return $false
    }
    catch {
        return $false
    }
}

function Start-DockerCompose {
    param(
        [Parameter(Mandatory = $true)]
        [string]$ComposeFile
    )

    if (-not (Test-Path $ComposeFile)) {
        throw "Docker Compose file not found: $ComposeFile"
    }

    Execute-Process -FilePath "docker" -Arguments @("compose", "-f", $ComposeFile, "up", "-d") -WorkingDirectory (Split-Path -Parent $ComposeFile)
}

function Stop-DockerCompose {
    param(
        [Parameter(Mandatory = $true)]
        [string]$ComposeFile,

        [switch]$Volumes
    )

    if (-not (Test-Path $ComposeFile)) {
        throw "Docker Compose file not found: $ComposeFile"
    }

    $args = @("compose", "-f", $ComposeFile, "down")
    if ($Volumes.IsPresent) {
        $args += "--volumes"
    }

    Execute-Process -FilePath "docker" -Arguments $args -WorkingDirectory (Split-Path -Parent $ComposeFile)
}

function Copy-EnvTemplateIfMissing {
    param(
        [Parameter(Mandatory = $true)]
        [string]$EnvFile,

        [Parameter(Mandatory = $true)]
        [string]$TemplateFile
    )

    if (-not (Test-Path $EnvFile) -and (Test-Path $TemplateFile)) {
        Copy-Item -Path $TemplateFile -Destination $EnvFile
    }
}

Export-ModuleMember -Function @(
    'Get-RepoRoot',
    'Ensure-Directories',
    'Get-CommandPath',
    'Assert-CommandExists',
    'Execute-Process',
    'Start-BackgroundProcess',
    'Stop-ProcessByPidFile',
    'Wait-For-Http',
    'Test-Port',
    'Start-DockerCompose',
    'Stop-DockerCompose',
    'Copy-EnvTemplateIfMissing'
)
