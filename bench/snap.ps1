param([string]$Port)
$c=Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
if($c){ $pr=Get-Process -Id $c.OwningProcess; '{0:N3},{1}' -f $pr.TotalProcessorTime.TotalSeconds,[math]::Round($pr.WorkingSet64/1MB) }
