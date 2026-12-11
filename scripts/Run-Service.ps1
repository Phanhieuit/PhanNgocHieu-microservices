param([Parameter(Mandatory=$true)][ValidateSet('product','order')][string]$Service)
$ErrorActionPreference = 'Stop'
$taskRoot = Split-Path $PSScriptRoot -Parent
$folder = Join-Path $taskRoot "backend\$Service-service"
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw 'Install JDK 21 or newer and add Java to PATH.' }
if (-not (Test-Path -LiteralPath (Join-Path $folder '.env'))) {
    throw 'Run scripts\Setup.ps1 and configure the service .env file first.'
}
$jar = Join-Path $folder "target\$Service-service-0.0.1-SNAPSHOT.jar"
if (-not (Test-Path -LiteralPath $jar)) { throw 'Run .\mvnw.cmd clean verify from the project root first.' }
Push-Location $folder
try { & java -jar $jar; exit $LASTEXITCODE } finally { Pop-Location }
