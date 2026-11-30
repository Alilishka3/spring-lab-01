# Lab 13, tasks 4 and 5: one measurement = a warm-up that is discarded, then the measured run.
#     powershell -ExecutionPolicy Bypass -File lab13\measure.ps1 -Name mvc-platform -Url http://localhost:8080/api/slow
# Writes lab13\results\<Name>.json (raw oha output) and prints req/s, p50, p99 and errors.
param(
    [Parameter(Mandatory = $true)][string]$Name,
    [Parameter(Mandatory = $true)][string]$Url,
    [int]$WarmN = 500,  [int]$WarmC = 50,
    [int]$N = 2000,     [int]$C = 200          # variant 1: concurrency 200
)
$oha = Join-Path $PSScriptRoot "..\tools\oha.exe"
$out = Join-Path $PSScriptRoot "results"
New-Item -ItemType Directory -Force $out | Out-Null

Write-Host "sample response: $(curl.exe -s $Url)"
Write-Host "warm-up: oha -n $WarmN -c $WarmC $Url (discarded)"
& $oha -n $WarmN -c $WarmC --no-tui --output-format quiet $Url | Out-Null

Write-Host "measure: oha -n $N -c $C $Url"
$json = & $oha -n $N -c $C --no-tui --output-format json $Url
$json | Set-Content -Encoding utf8 (Join-Path $out "$Name.json")
$r = ($json -join "`n") | ConvertFrom-Json

$ok = 0; $r.statusCodeDistribution.PSObject.Properties | ForEach-Object { if ($_.Name -eq "200") { $ok = $_.Value } }
$errors = $N - $ok
$line = "{0,-28} c={1}  req/s={2,8:F1}  p50={3,7:F1} ms  p99={4,7:F1} ms  errors={5}" -f `
    $Name, $C, $r.summary.requestsPerSec, ($r.latencyPercentiles.p50 * 1000), ($r.latencyPercentiles.p99 * 1000), $errors
Write-Host $line -ForegroundColor Green
Add-Content -Encoding utf8 (Join-Path $out "summary.txt") "$(Get-Date -Format s)  $line"
