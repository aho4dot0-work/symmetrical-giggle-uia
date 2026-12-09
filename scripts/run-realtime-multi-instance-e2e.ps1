<#
.SYNOPSIS
Runs the multi-process Realtime E2E suite through Git for Windows Bash.
.PARAMETER TimeoutSeconds
Maximum time to wait for infrastructure and Backend startup.
.PARAMETER Help
Displays the Bash runner usage information.
#>
[CmdletBinding()]
param(
    [ValidateRange(1, 3600)]
    [int]$TimeoutSeconds = 180,
    [switch]$Help
)

$ErrorActionPreference = "Stop"
$bash = Get-Command -Name "bash.exe" -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1
if ($null -eq $bash) {
    $bash = Get-Command -Name "bash" -CommandType Application -ErrorAction SilentlyContinue | Select-Object -First 1
}
if ($null -eq $bash) {
    Write-Error "Git for Windows Bash is required. Install Git for Windows and make sure bash.exe is on PATH."
    exit 1
}

$repoRoot = Split-Path -Parent $PSScriptRoot
$exitCode = 1
Push-Location -LiteralPath $repoRoot
try {
    $bashArguments = @("scripts/run-realtime-multi-instance-e2e.sh")
    if ($Help) {
        $bashArguments += "--help"
    }
    else {
        $bashArguments += @("--timeout", [string]$TimeoutSeconds)
    }

    & $bash.Source @bashArguments
    $exitCode = $LASTEXITCODE
}
finally {
    Pop-Location
}

if ($exitCode -ne 0) {
    exit $exitCode
}
