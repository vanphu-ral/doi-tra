$restDir = Join-Path $PSScriptRoot "..\src\main\java\com\mycompany\myapp\web\rest"

$crudFiles = @(
    "DonBaoHanhResource.java", "SanPhamResource.java", "KhachHangResource.java", "ChungLoaiResource.java",
    "DanhSachTinhTrangResource.java", "PhanLoaiChiTietTiepNhanResource.java", "ChiTietSanPhamTiepNhanResource.java",
    "NganhResource.java", "PhanTichLoiResource.java", "LoiResource.java", "TinhThanhResource.java",
    "NhomSanPhamResource.java", "PhanTichSanPhamResource.java", "NhomKhachHangResource.java",
    "KhoResource.java", "NhomLoiResource.java"
)

$swaggerBlock = @"
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

"@

foreach ($name in $crudFiles) {
    $file = Join-Path $restDir $name
    $lines = Get-Content $file -Encoding UTF8
    $filtered = $lines | Where-Object { $_ -notmatch '^import io\.swagger\.v3\.oas\.annotations\.' }

    $result = New-Object System.Collections.Generic.List[string]
    $swaggerAdded = $false
    foreach ($line in $filtered) {
        if (-not $swaggerAdded -and $line -match '^import org\.springframework\.') {
            $swaggerBlock.TrimEnd().Split("`n") | ForEach-Object { $result.Add($_) }
            $swaggerAdded = $true
        }
        $result.Add($line)
    }

    [System.IO.File]::WriteAllLines($file, $result, [System.Text.UTF8Encoding]::new($false))
    Write-Host "Fixed imports in $name"
}
