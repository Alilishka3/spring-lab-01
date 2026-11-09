# Lab 10, task 4.2: the same POST with and without the CSRF token.
# Run in PowerShell from the project folder while the application is running:
#     powershell -ExecutionPolicy Bypass -File lab10\csrf-test.ps1
$base = "http://localhost:8080"
$jar  = "lab10\cookies.txt"
Remove-Item $jar -ErrorAction SilentlyContinue

function Get-Token($html) {
    if ($html -match 'name="_csrf" value="([^"]+)"') { return $Matches[1] }
    throw "No _csrf field found in the page"
}

Write-Host "`n=== 0. POST /login WITHOUT a token (the listing's step 1 as written) ===" -ForegroundColor Cyan
curl.exe -s -i -X POST "$base/login" -d "username=admin&password=admin123" | Select-Object -First 1

Write-Host "`n=== 1. GET /login, keep the session cookie, read the token, then log in ===" -ForegroundColor Cyan
$loginPage = (curl.exe -s -c $jar "$base/login") -join "`n"
$t1 = Get-Token $loginPage
Write-Host "token on the login page: $($t1.Substring(0,8))..."
curl.exe -s -i -b $jar -c $jar -X POST "$base/login" --data-urlencode "username=admin" --data-urlencode "password=admin123" --data-urlencode "_csrf=$t1" | Select-String "^HTTP|^Location"

Write-Host "`n=== 2. POST /books with the session but WITHOUT the token ===" -ForegroundColor Cyan
curl.exe -s -i -b $jar -X POST "$base/books" -d "title=Forged&author=Mallory&genre=NOVEL&year=2020" | Select-Object -First 1

Write-Host "`n=== 3. The same request WITH the token taken from the page ===" -ForegroundColor Cyan
$formPage = (curl.exe -s -b $jar "$base/books/new") -join "`n"
$t2 = Get-Token $formPage
Write-Host "token on the form page: $($t2.Substring(0,8))..."
curl.exe -s -i -b $jar -X POST "$base/books" --data-urlencode "title=Genuine" --data-urlencode "author=Alice" --data-urlencode "genre=NOVEL" --data-urlencode "year=2020" --data-urlencode "_csrf=$t2" | Select-String "^HTTP|^Location"
