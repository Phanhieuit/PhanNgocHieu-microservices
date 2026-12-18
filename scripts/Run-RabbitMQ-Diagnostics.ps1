$ErrorActionPreference = 'Stop'
& (Join-Path $PSScriptRoot 'Check-RabbitMQ.ps1')
try {
    $response = Invoke-WebRequest -UseBasicParsing http://localhost:15672/api/overview -Credential (New-Object System.Management.Automation.PSCredential('guest',(ConvertTo-SecureString 'guest' -AsPlainText -Force)))
    Write-Host ("Management API reachable: HTTP {0}" -f $response.StatusCode)
} catch { Write-Host 'Management API is not reachable. Enable the management plugin and check port 15672.'; exit 1 }
