<#
.SYNOPSIS
    Automatically stages, commits, and pushes completed work to GitHub.
.DESCRIPTION
    Checks the working tree for changes. If changes exist, stages all non-ignored
    files, commits with the provided (or timestamped) message, and pushes to the
    configured Git remote and branch.
.EXAMPLE
    powershell -ExecutionPolicy Bypass -File tools/auto_push.ps1 -Message "Hoan thanh cap nhat test"
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory = $false)]
    [string]$Message = "",

    [Parameter(Mandatory = $false)]
    [string]$Remote = "origin",

    [Parameter(Mandatory = $false)]
    [string]$Branch = ""
)

$ErrorActionPreference = "Stop"

function Invoke-Git {
    param([string[]]$GitArgs)
    & git @GitArgs
    if ($LASTEXITCODE -ne 0) {
        throw "Git command failed (exit $LASTEXITCODE): git $($GitArgs -join ' ')"
    }
}

$repoRoot = (& git rev-parse --show-toplevel 2>$null)
if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrWhiteSpace($repoRoot)) {
    throw "Not inside a Git repository."
}

Push-Location $repoRoot.Trim()
try {
    if ([string]::IsNullOrWhiteSpace($Branch)) {
        $Branch = (& git rev-parse --abbrev-ref HEAD).Trim()
        if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrWhiteSpace($Branch) -or $Branch -eq "HEAD") {
            throw "Cannot determine current branch (detached HEAD?)."
        }
    }

    $status = & git status --porcelain
    if ($LASTEXITCODE -ne 0) {
        throw "Failed to inspect git status."
    }

    if ($status) {
        if ([string]::IsNullOrWhiteSpace($Message)) {
            $timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
            $Message = "Auto commit ($Branch) - $timestamp"
        }

        Write-Host "[auto_push] Staging changes..."
        Invoke-Git -GitArgs @("add", "-A")

        & git diff --cached --quiet
        if ($LASTEXITCODE -ne 0) {
            Write-Host "[auto_push] Committing: $Message"
            $prevSkip = $env:AUTO_PUSH_SKIP_HOOK
            $env:AUTO_PUSH_SKIP_HOOK = "1"
            try {
                Invoke-Git -GitArgs @("commit", "-m", $Message)
            }
            finally {
                $env:AUTO_PUSH_SKIP_HOOK = $prevSkip
            }
        }
        else {
            Write-Host "[auto_push] No staged changes to commit."
        }
    }
    else {
        Write-Host "[auto_push] Working tree is clean."
    }

    Write-Host "[auto_push] Pushing '$Branch' to '$Remote'..."
    Invoke-Git -GitArgs @("push", "-u", $Remote, $Branch)

    $commitHash = (& git rev-parse --short HEAD).Trim()
    Write-Host "[auto_push] Done. Remote '$Remote/$Branch' is at commit $commitHash."
}
finally {
    Pop-Location
}
