# Lab 13, tasks 1 and 2: the cache and @Async, live, with the matching lines of the application log.
# Start the catalogue first (default profile) with its output in lab13\logs\catalogue-demo.log, then:
#     powershell -ExecutionPolicy Bypass -File lab13\demo.ps1
param(
    [string]$Base = "http://localhost:8080",
    [string]$Log  = "lab13\logs\catalogue-demo.log",
    [long]$BookId = 0
)
$jar = "lab13\logs\cookies.txt"
Remove-Item $jar -ErrorAction SilentlyContinue
$script:seen = (Get-Content $Log).Count

function Show-NewLog([string]$pattern) {
    $lines = Get-Content $Log
    $new = $lines | Select-Object -Skip $script:seen
    $script:seen = $lines.Count
    $hits = $new | Select-String -Pattern $pattern -Context 0,1
    if ($hits) {
        $hits | ForEach-Object {
            "    LOG  " + $_.Line.Trim()
            # format_sql puts the statement on the next line: show its first word (select / update)
            if ($_.Line -match "org.hibernate.SQL") { "         " + $_.Context.PostContext[0].Trim() }
        }
    } else { "    LOG  (no matching lines)" }
}
function Get-Token($html) {
    if ($html -match 'name="_csrf" value="([^"]+)"') { return $Matches[1] }
    throw "No _csrf field found in the page"
}
function Step($text) { Write-Host "`n=== $text ===" -ForegroundColor Cyan }

Step "Log in as admin (roles USER and ADMIN)"
$t = Get-Token ((curl.exe -s -c $jar "$Base/login") -join "`n")
curl.exe -s -o NUL -b $jar -c $jar -X POST "$Base/login" --data-urlencode "username=admin" --data-urlencode "password=admin123" --data-urlencode "_csrf=$t"
if ($BookId -eq 0) {
    $page = curl.exe -s -b $jar "$Base/api/books?size=1&sort=id" | ConvertFrom-Json
    $BookId = $page.content[0].id
}
Write-Host "book id used: $BookId"
Start-Sleep -Milliseconds 300
$null = Show-NewLog "x"

Step "Task 1.1  First read of book $BookId (cache miss: a select is logged)"
curl.exe -s -b $jar -w "`n    HTTP %{http_code}  time_total %{time_total}s`n" "$Base/api/books/$BookId"
Start-Sleep -Milliseconds 300; Show-NewLog "org.hibernate.SQL"

Step "Task 1.1  Second identical read (cache hit: no SQL)"
curl.exe -s -b $jar -w "`n    HTTP %{http_code}  time_total %{time_total}s`n" "$Base/api/books/$BookId"
Start-Sleep -Milliseconds 300; Show-NewLog "org.hibernate.SQL"

Step "Task 1.3  The cache from outside: GET /actuator/caches"
curl.exe -s "$Base/actuator/caches"; ""

Step "Task 1.2  Update the book through the edit form (BookService.update, @CacheEvict)"
$book = curl.exe -s -b $jar "$Base/api/books/$BookId" | ConvertFrom-Json
$null = Show-NewLog "x"
$t2 = Get-Token ((curl.exe -s -b $jar "$Base/books/$BookId/edit") -join "`n")
$isbn = if ($book.isbn) { $book.isbn } else { "" }
# a real change, otherwise Hibernate finds nothing dirty and writes nothing: toggle a " [rev]" suffix
$newTitle = if ($book.title.EndsWith(" [rev]")) { $book.title.Substring(0, $book.title.Length - 6) } else { $book.title + " [rev]" }
Write-Host "    title: '$($book.title)' -> '$newTitle'"
curl.exe -s -o NUL -w "    POST /books/$BookId -> HTTP %{http_code}`n" -b $jar -X POST "$Base/books/$BookId" `
    --data-urlencode "title=$newTitle" --data-urlencode "author=$($book.author)" `
    --data-urlencode "genre=$($book.genre)" --data-urlencode "year=$($book.year)" `
    --data-urlencode "isbn=$isbn" --data-urlencode "_csrf=$t2"
Start-Sleep -Milliseconds 300; Show-NewLog "org.hibernate.SQL"

Step "Task 1.2  Read again after the update (entry evicted: the select reappears)"
curl.exe -s -b $jar -w "`n    HTTP %{http_code}  time_total %{time_total}s`n" "$Base/api/books/$BookId"
Start-Sleep -Milliseconds 300; Show-NewLog "org.hibernate.SQL"

$t3 = Get-Token ((curl.exe -s -b $jar "$Base/books/new") -join "`n")

Step "Task 2  POST /api/loans (confirmation e-mail through the proxy, @Async)"
curl.exe -s -b $jar -H "X-CSRF-TOKEN: $t3" -X POST -w "`n    HTTP %{http_code}  time_total %{time_total}s`n" "$Base/api/loans?bookId=$BookId"
Start-Sleep -Milliseconds 2500; Show-NewLog "LoanService|LoanNotificationService"

Step "Task 2  POST /api/loans/self-invocation (same call through 'this': @Async bypassed)"
curl.exe -s -b $jar -H "X-CSRF-TOKEN: $t3" -X POST -w "`n    HTTP %{http_code}  time_total %{time_total}s`n" "$Base/api/loans/self-invocation?bookId=$BookId"
Start-Sleep -Milliseconds 500; Show-NewLog "LoanService|LoanNotificationService"

Step "Task 3  The @Scheduled job (every 30 s on a sched- thread)"
Get-Content $Log | Select-String "overdue loans" | Select-Object -Last 3 | ForEach-Object { "    LOG  " + $_.Line.Trim() }
