
param(
    [Parameter(Mandatory = $true)]
    [string]$InstallPath,

    [Parameter(Mandatory = $true)]
    [string]$StagingPath,

    [Parameter(Mandatory = $true)]
    [string]$BackupPath,

    [Parameter(Mandatory = $true)]
    [int]$ProcessId,

    [Parameter(Mandatory = $true)]
    [string]$LauncherPath
)

$ErrorActionPreference = "Stop"

$LogPath = Join-Path (Split-Path $BackupPath -Parent) "update.log"

function Write-Log {
    param([string]$Message)

    $Timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"

    Add-Content -Path $LogPath `
        -Value "[$Timestamp] $Message"
}

function Copy-DirectoryContents {
    param(
        [string]$Source,
        [string]$Destination
    )

    Get-ChildItem -LiteralPath $Source -Force |
        ForEach-Object {
            Copy-Item -LiteralPath $_.FullName `
                -Destination $Destination `
                -Recurse -Force
        }
}

function Clear-DirectoryContents {
    param([string]$Directory)

    Get-ChildItem -LiteralPath $Directory -Force |
        ForEach-Object {
            Remove-Item -LiteralPath $_.FullName `
                -Recurse -Force
        }
}

$ExpectedPath = Join-Path $env:LOCALAPPDATA "Programs\JobTrack"

$InstallPath = [System.IO.Path]::GetFullPath($InstallPath)
$ExpectedPath = [System.IO.Path]::GetFullPath($ExpectedPath)
$StagingPath = [System.IO.Path]::GetFullPath($StagingPath)
$BackupPath = [System.IO.Path]::GetFullPath($BackupPath)

if ($InstallPath -ne $ExpectedPath) {
    throw "Unexpected installation directory."
}

if (!(Test-Path -LiteralPath $StagingPath -PathType Container)) {
    throw "Staging directory does not exist."
}

if (!(Test-Path -LiteralPath (Join-Path $StagingPath "JobTrack.exe"))) {
    throw "Updated launcher is missing."
}

if (!(Test-Path -LiteralPath $InstallPath -PathType Container)) {
    throw "Installation directory does not exist."
}

$BackupCreated = $false

try {
    Write-Log "Waiting for JobTrack to close."

    try {
        Wait-Process -Id $ProcessId -Timeout 120 -ErrorAction Stop
    }
    catch {
        $RemainingProcess = Get-Process -Id $ProcessId `
            -ErrorAction SilentlyContinue

        if ($null -ne $RemainingProcess) {
            throw "JobTrack did not close within 120 seconds."
        }
    }

    Write-Log "JobTrack process closed."

    New-Item -ItemType Directory -Force `
        -Path $BackupPath | Out-Null

    Write-Log "Creating application backup."


    Copy-DirectoryContents `
    -Source $InstallPath `
    -Destination $BackupPath

    $OriginalFiles = @(
    Get-ChildItem -LiteralPath $InstallPath -File -Recurse |
            ForEach-Object {
                $_.FullName.Substring($InstallPath.Length).TrimStart('\')
            }
    )

    $BackupFiles = @(
    Get-ChildItem -LiteralPath $BackupPath -File -Recurse |
            ForEach-Object {
                $_.FullName.Substring($BackupPath.Length).TrimStart('\')
            }
    )

    $MissingFiles = @(
    $OriginalFiles | Where-Object {
        $_ -notin $BackupFiles
    }
    )

    if ($MissingFiles.Count -gt 0) {
        throw "Application backup verification failed."
    }

    $BackupCreated = $true

    Write-Log "Application backup verified successfully."


    Write-Log "Installing updated application files."

    Clear-DirectoryContents -Directory $InstallPath

    Copy-DirectoryContents `
        -Source $StagingPath `
        -Destination $InstallPath

    $NewLauncher = Join-Path $InstallPath "JobTrack.exe"

    if (!(Test-Path -LiteralPath $NewLauncher)) {
        throw "Updated launcher was not installed."
    }

    Write-Log "Update installation completed."

    Start-Process -FilePath $NewLauncher

    Write-Log "Updated JobTrack launched successfully."
}
catch {
    $UpdateError = $_.Exception.Message

    Write-Log "UPDATE FAILED: $UpdateError"

    if ($BackupCreated) {
        try {
            Write-Log "Starting rollback."

            Clear-DirectoryContents -Directory $InstallPath

            Copy-DirectoryContents `
                -Source $BackupPath `
                -Destination $InstallPath

            Write-Log "Rollback completed."

            $RestoredLauncher = Join-Path $InstallPath "JobTrack.exe"

            if (Test-Path -LiteralPath $RestoredLauncher) {
                Start-Process -FilePath $RestoredLauncher
                Write-Log "Previous JobTrack version launched."
            }
        }
        catch {
            Write-Log "ROLLBACK FAILED: $($_.Exception.Message)"
        }
    }

    exit 1
}
