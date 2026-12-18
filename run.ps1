$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
& (Join-Path $PSScriptRoot "run.bat")
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}
