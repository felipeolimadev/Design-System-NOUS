$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
$version = '9.6.0'
$expected = 'bbaeb2fef8710818cf0e261201dab964c572f92b942812df0c3620d62a529a01'
$tmp = Join-Path ([System.IO.Path]::GetTempPath()) ('nous-gradle-' + [Guid]::NewGuid())
New-Item -ItemType Directory -Path $tmp | Out-Null
try {
    $zip = Join-Path $tmp 'gradle.zip'
    Invoke-WebRequest "https://services.gradle.org/distributions/gradle-$version-bin.zip" -OutFile $zip
    if ((Get-FileHash $zip -Algorithm SHA256).Hash.ToLowerInvariant() -ne $expected) { throw 'Gradle checksum mismatch.' }
    Expand-Archive $zip -DestinationPath $tmp
    & (Join-Path $tmp "gradle-$version/bin/gradle.bat") wrapper --gradle-version $version --distribution-type bin --gradle-distribution-sha256-sum $expected
    if ($LASTEXITCODE -ne 0) { throw 'Gradle wrapper generation failed.' }
} finally { Remove-Item $tmp -Recurse -Force }
