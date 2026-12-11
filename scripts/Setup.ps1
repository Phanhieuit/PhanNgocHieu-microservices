$ErrorActionPreference = 'Stop'
$taskRoot = Split-Path $PSScriptRoot -Parent
foreach ($service in @('product-service', 'order-service')) {
    $folder = Join-Path $taskRoot "backend\$service"
    $dest = Join-Path $folder '.env'
    if (-not (Test-Path -LiteralPath $dest)) {
        Copy-Item -LiteralPath (Join-Path $folder '.env.example') -Destination $dest
        Write-Host "Created backend\$service\.env"
    } else {
        Write-Host "Kept backend\$service\.env"
    }
}
$front = Join-Path $taskRoot 'frontend'
if (-not (Test-Path -LiteralPath (Join-Path $front '.env'))) {
    Copy-Item -LiteralPath (Join-Path $front '.env.example') -Destination (Join-Path $front '.env')
}
Write-Host 'Edit service .env files, start MySQL, and run database/create-sqlserver.sql in SSMS.'
Write-Host 'Build: .\mvnw.cmd clean verify'
Write-Host 'React: powershell -ExecutionPolicy Bypass -File .\scripts\Run-Frontend.ps1'
