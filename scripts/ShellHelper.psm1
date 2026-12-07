# ShellHelper.psm1
# Provides cross-platform shell script execution for Windows PowerShell
# Detects and uses WSL, Git Bash, or native bash to execute shell scripts

# Get the repository root directory
function Get-RepositoryRoot {
    $scriptDir = Split-Path -Parent $PSScriptRoot
    $rootDir = Split-Path -Parent $scriptDir
    return $rootDir
}

function Test-Executable {
    param(
        [string]$Command,
        [string[]]$Arguments = @()
    )

    try {
        & $Command @Arguments > $null 2>&1
        return $LASTEXITCODE -eq 0
    }
    catch {
        return $false
    }
}

# Detect available shell environment for executing bash scripts
function Get-AvailableShell {
    <#
    .SYNOPSIS
    Detects available bash/shell environment in order of preference.
    
    .DESCRIPTION
    Returns the first available shell in this order:
    1. WSL (Windows Subsystem for Linux)
    2. Git Bash
    3. Native bash (MSYS2, Cygwin, etc.)
    
    .OUTPUTS
    PSCustomObject with properties:
    - Type: "wsl", "gitbash", "bash", or $null if none found
    - Path: Full path to the shell executable
    - Description: Human-readable description
    #>
    
    # Check for WSL and ensure bash is usable inside the distro
    if (Get-Command wsl -ErrorAction SilentlyContinue) {
        $wslBashAvailable = Test-Executable -Command "wsl" -Arguments @("bash", "-lc", "printf ok")
        if ($wslBashAvailable) {
            return @{
                Type = "wsl"
                Path = "wsl"
                Description = "Windows Subsystem for Linux"
                IsAvailable = $true
            }
        }
    }
    
    # Check for Git Bash
    $gitBashPaths = @(
        "C:\Program Files\Git\bin\bash.exe",
        "C:\Program Files (x86)\Git\bin\bash.exe"
    )
    
    foreach ($path in $gitBashPaths) {
        if (Test-Path $path) {
            return @{
                Type = "gitbash"
                Path = $path
                Description = "Git Bash"
                IsAvailable = $true
            }
        }
    }
    
    # Check for bash in PATH (MSYS2, Cygwin, etc.)
    if (Get-Command bash -ErrorAction SilentlyContinue) {
        $bashPath = (Get-Command bash).Source
        if (Test-Executable -Command $bashPath -Arguments @("--version")) {
            return @{
                Type = "bash"
                Path = $bashPath
                Description = "Native bash (from PATH)"
                IsAvailable = $true
            }
        }
    }
    
    # No shell found
    return @{
        Type = $null
        Path = $null
        Description = "No bash environment detected"
        IsAvailable = $false
    }
}

# Convert Windows path to appropriate format for the shell
function ConvertTo-ShellPath {
    <#
    .SYNOPSIS
    Converts Windows paths to the format expected by the target shell.
    
    .PARAMETER Path
    The Windows path to convert
    
    .PARAMETER ShellType
    The type of shell ("wsl", "gitbash", or "bash")
    #>
    param(
        [string]$Path,
        [string]$ShellType
    )
    
    $Path = $Path -replace '\\', '/'
    
    if ($ShellType -eq "wsl") {
        # Convert Windows path to WSL path (e.g., C:\Users\... -> /mnt/c/Users/...)
        if ($Path -match '^([A-Z]):(.*)$') {
            $drive = $matches[1].ToLower()
            $restOfPath = $matches[2]
            return "/mnt/$drive$restOfPath"
        }
    }
    
    return $Path
}

# Invoke a shell script with proper environment
function Invoke-ShellScript {
    <#
    .SYNOPSIS
    Executes a shell script using an available bash environment.
    
    .PARAMETER ScriptPath
    Path to the shell script (.sh file)
    
    .PARAMETER Arguments
    Array of arguments to pass to the script
    
    .PARAMETER WorkingDirectory
    Working directory for script execution (defaults to repo root)
    
    .DESCRIPTION
    This function:
    1. Detects available shell environment (WSL, Git Bash, or bash)
    2. Converts paths as needed for the target shell
    3. Invokes the script with all arguments preserved
    4. Returns the exit code from the shell script
    
    .EXAMPLE
    Invoke-ShellScript -ScriptPath "./scripts/start-dev.sh" -Arguments @("--clean")
    #>
    param(
        [Parameter(Mandatory = $true)]
        [string]$ScriptPath,
        
        [string[]]$Arguments = @(),
        
        [string]$WorkingDirectory = (Get-RepositoryRoot)
    )
    
    # Get available shell
    $shell = Get-AvailableShell
    
    if (-not $shell.IsAvailable) {
        Write-Error @"
ERROR: No bash environment detected!

A bash-compatible shell is required to run the scripts. Possible reasons:
- WSL is installed, but the active Linux distro does not provide bash
- Git Bash is not installed
- MSYS2 or Cygwin is not installed

To resolve this, install one of:
1. Windows Subsystem for Linux (WSL) - Recommended
   https://docs.microsoft.com/en-us/windows/wsl/install
2. Git Bash
   https://git-scm.com/download/win
3. MSYS2
   https://www.msys2.org/

Once installed, rerun: .\scripts\<script-name>.ps1
"@
        return 1
    }
    
    # Make script path relative to repo root if it starts with "./"
    if ($ScriptPath -like "./*") {
        $ScriptPath = $ScriptPath -replace '^\.//', ''
    }
    
    # Resolve absolute paths
    if (-not [System.IO.Path]::IsPathRooted($ScriptPath)) {
        $ScriptPath = Join-Path $WorkingDirectory $ScriptPath
    }
    
    # Verify script exists
    if (-not (Test-Path $ScriptPath)) {
        Write-Error "Script not found: $ScriptPath"
        return 1
    }
    
    # Convert paths for target shell
    $convertedScriptPath = ConvertTo-ShellPath -Path $ScriptPath -ShellType $shell.Type
    $convertedWorkingDir = ConvertTo-ShellPath -Path $WorkingDirectory -ShellType $shell.Type
    
    # Build argument string
    $argString = if ($Arguments.Count -gt 0) {
        ($Arguments | ForEach-Object { "'$_'" }) -join " "
    } else {
        ""
    }
    
    # Execute based on shell type
    $exitCode = 0
    
    try {
        switch ($shell.Type) {
            "wsl" {
                # WSL: Pass script and args directly
                Write-Verbose "Executing via WSL: $convertedScriptPath $argString"
                if ($argString) {
                    wsl bash $convertedScriptPath $Arguments
                } else {
                    wsl bash $convertedScriptPath
                }
                $exitCode = $LASTEXITCODE
            }
            
            "gitbash" {
                # Git Bash: Use bash.exe directly
                Write-Verbose "Executing via Git Bash: $($shell.Path) $convertedScriptPath $argString"
                & $shell.Path $convertedScriptPath @Arguments
                $exitCode = $LASTEXITCODE
            }
            
            "bash" {
                # Native bash
                Write-Verbose "Executing via native bash: $convertedScriptPath $argString"
                & $shell.Path $convertedScriptPath @Arguments
                $exitCode = $LASTEXITCODE
            }
        }
    }
    catch {
        Write-Error "Failed to execute shell script: $_"
        return 1
    }
    
    return $exitCode
}

# Display shell detection results
function Show-ShellInfo {
    <#
    .SYNOPSIS
    Displays information about detected shell environment.
    #>
    $shell = Get-AvailableShell
    
    if ($shell.IsAvailable) {
        Write-Host "Detected shell: $($shell.Description)" -ForegroundColor Green
        Write-Host "Type: $($shell.Type)"
        if ($shell.Type -ne "wsl") {
            Write-Host "Path: $($shell.Path)"
        }
    } else {
        Write-Host "No bash environment detected!" -ForegroundColor Yellow
        Write-Host ""
        Write-Host "To run scripts, install one of:" -ForegroundColor Cyan
        Write-Host "  1. Windows Subsystem for Linux (WSL)"
        Write-Host "  2. Git Bash"
        Write-Host "  3. MSYS2 or Cygwin"
    }
}

# Export functions
Export-ModuleMember -Function @(
    'Get-RepositoryRoot',
    'Get-AvailableShell',
    'Invoke-ShellScript',
    'Show-ShellInfo',
    'ConvertTo-ShellPath'
)
