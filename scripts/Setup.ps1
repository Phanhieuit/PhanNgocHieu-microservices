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
Write-Host 'Edit both .env files, start MySQL, and run database/create-sqlserver.sql in SSMS.'
Write-Host 'Build: .\mvnw.cmd clean verify'
