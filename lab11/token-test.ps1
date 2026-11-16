# Lab 11: positive and negative cases for GET /api/invoices/{id}.
# Start the application first (default profile), then:
#   powershell -ExecutionPolicy Bypass -File lab11\token-test.ps1
# Tokens are synthetic and come from the training issuer at /lab11/token. Only the HTTP status
# and the reason are printed, never the token itself.
$base = 'http://localhost:8080'

function Get-Token([string]$query) {
    (Invoke-WebRequest -UseBasicParsing "$base/lab11/token?$query").Content
}

function Test-Case([string]$name, [string]$path, [string]$query, [bool]$withToken = $true) {
    $headers = @{}
    if ($withToken) { $headers['Authorization'] = 'Bearer ' + (Get-Token $query) }
    try {
        $r = Invoke-WebRequest -UseBasicParsing "$base$path" -Headers $headers
        $status = [int]$r.StatusCode; $why = 'invoice returned'
    } catch {
        $resp = $_.Exception.Response
        $status = [int]$resp.StatusCode
        $why = $resp.Headers['WWW-Authenticate']
        if (-not $why -or $why -notmatch 'error_description') {
            $body = (New-Object IO.StreamReader($resp.GetResponseStream())).ReadToEnd()
            if ($body -match '"detail":"([^"]+)"') { $why = $Matches[1] }
        } elseif ($why -match 'error_description="([^"]+)"') { $why = $Matches[1] }
    }
    '{0,-34} {1,-18} {2}  {3}' -f $name, $path, $status, $why
}

'{0,-34} {1,-18} {2}  {3}' -f 'Case', 'Request', 'HTTP', 'Reason'
Test-Case 'valid token, finance, managed'   '/api/invoices/1' 'kind=valid'
Test-Case 'B1 untrusted signing key'         '/api/invoices/1' 'kind=untrusted-key'
Test-Case 'B2 foreign issuer'                '/api/invoices/1' 'kind=wrong-issuer'
Test-Case 'B3 token for another API'         '/api/invoices/1' 'kind=wrong-audience'
Test-Case 'B4 expired'                       '/api/invoices/1' 'kind=expired'
Test-Case 'B5 no invoices:read scope'        '/api/invoices/1' 'kind=no-scope'
Test-Case 'B6 ID Token as access token'      '/api/invoices/1' 'kind=id-token'
Test-Case 'no Authorization header'          '/api/invoices/1' '' $false
Test-Case 'E2 sales user'                    '/api/invoices/1' 'sub=user-2001&roles=viewer&department=sales'
Test-Case 'E3 confidential invoice'          '/api/invoices/3' 'kind=valid'
Test-Case 'E4 unmanaged device'              '/api/invoices/4' 'deviceManaged=false'
Test-Case 'RBAC role without permission'     '/api/invoices/1' 'sub=user-3003&roles=guest'
