$ErrorActionPreference = 'Stop'
$rabbitService = Get-Service -Name 'RabbitMQ' -ErrorAction SilentlyContinue
$listeners = Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue | Where-Object { $_.LocalPort -in 5672,15672 }
if ($rabbitService) { Write-Host ("RabbitMQ service: {0} ({1})" -f $rabbitService.Name,$rabbitService.Status) } else { Write-Host 'RabbitMQ Windows service not found.' }
if ($listeners) { $listeners | Format-Table LocalAddress,LocalPort,OwningProcess } else { Write-Host 'Ports 5672 and 15672 are not listening.' }
if (-not $rabbitService -and -not $listeners) {
    Write-Host 'Install Erlang/OTP and RabbitMQ Server, then enable RabbitMQ Management.'
    Write-Host 'Management UI should be http://localhost:15672 with guest/guest for local development.'
    exit 1
}
if ($rabbitService -and $rabbitService.Status -ne 'Running') { Write-Host 'Start RabbitMQ from Services or: Start-Service RabbitMQ'; exit 1 }
Write-Host 'RabbitMQ is ready for the Lab 04 services.'
