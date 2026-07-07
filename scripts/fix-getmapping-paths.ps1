$restDir = Join-Path $PSScriptRoot "..\src\main\java\com\mycompany\myapp\web\rest"

$crudFiles = Get-ChildItem $restDir -Filter "*Resource.java" | Where-Object {
    $_.Name -notin @("AccountResource.java", "AuthInfoResource.java", "PublicUserResource.java", "LogoutResource.java")
}

foreach ($file in $crudFiles) {
    $content = Get-Content $file.FullName -Raw -Encoding UTF8

    if ($content -notmatch '@PostMapping\("([^"]+)"\)') {
        Write-Host "Skip $($file.Name)"
        continue
    }

    $basePath = $Matches[1]
    $content = $content -replace '(\r?\n    @GetMapping)\r?\n(    public [^\r\n]*getAll)', "`n    @GetMapping(`"$basePath`")`n`$2"
    $content = $content -replace '(\r?\n    @GetMapping)\r?\n(    public ResponseEntity)', "`n    @GetMapping(`"$basePath/{id}`")`n`$2"

    [System.IO.File]::WriteAllText($file.FullName, $content, [System.Text.UTF8Encoding]::new($false))
    Write-Host "Fixed $($file.Name)"
}
