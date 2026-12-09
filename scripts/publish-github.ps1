param([switch]$Public)
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
function Run-GitHub {
    & gh @args
    if ($LASTEXITCODE -ne 0) { throw "gh failed: $args" }
}
function Run-Git {
    & git @args
    if ($LASTEXITCODE -ne 0) { throw "git failed: $args" }
}
Run-GitHub auth status
$owner = (& gh api user --jq '.login').Trim()
if ($LASTEXITCODE -ne 0 -or $owner -ne 'felipeolimadev') { throw 'Authenticate as felipeolimadev before creating the repository.' }
$repo = 'felipeolimadev/NOUS-DesignSystem'
# A new private repository is the default; never overwrite an existing one.
& gh repo view $repo --json name 2>$null | Out-Null
if ($LASTEXITCODE -eq 0) { throw "Repository already exists: $repo. No changes made to it." }
if (-not (Test-Path .git)) { Run-Git init -b main }
Run-Git add --all
& git diff --cached --quiet
if ($LASTEXITCODE -eq 1) { Run-Git commit -m 'Initialize NOUS Design System' }
elseif ($LASTEXITCODE -ne 0) { throw 'Could not inspect staged files.' }
$visibility = if ($Public) { '--public' } else { '--private' }
Run-GitHub repo create $repo $visibility --source . --remote origin --push --description 'Shared design language and Compose library for the NOUS ecosystem'
Write-Host "Created https://github.com/$repo"
