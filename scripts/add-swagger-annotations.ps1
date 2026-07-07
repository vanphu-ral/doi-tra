$restDir = Join-Path $PSScriptRoot "..\src\main\java\com\mycompany\myapp\web\rest"

$swaggerImports = @"
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
"@

$entities = @(
    @("DonBaoHanhResource.java", "Đơn bảo hành", "đơn bảo hành", "API quản lý đơn tiếp nhận bảo hành và đổi trả"),
    @("SanPhamResource.java", "Sản phẩm", "sản phẩm", "API quản lý danh mục sản phẩm"),
    @("KhachHangResource.java", "Khách hàng", "khách hàng", "API quản lý thông tin khách hàng"),
    @("ChungLoaiResource.java", "Chủng loại", "chủng loại", "API quản lý chủng loại sản phẩm"),
    @("DanhSachTinhTrangResource.java", "Danh sách tình trạng", "tình trạng", "API quản lý danh mục tình trạng sản phẩm tiếp nhận"),
    @("PhanLoaiChiTietTiepNhanResource.java", "Phân loại chi tiết tiếp nhận", "phân loại chi tiết tiếp nhận", "API quản lý phân loại chi tiết tiếp nhận"),
    @("ChiTietSanPhamTiepNhanResource.java", "Chi tiết sản phẩm tiếp nhận", "chi tiết sản phẩm tiếp nhận", "API quản lý chi tiết sản phẩm trong đơn tiếp nhận"),
    @("NganhResource.java", "Ngành", "ngành", "API quản lý danh mục ngành hàng"),
    @("PhanTichLoiResource.java", "Phân tích lỗi", "phân tích lỗi", "API quản lý kết quả phân tích lỗi sản phẩm"),
    @("LoiResource.java", "Lỗi", "lỗi", "API quản lý danh mục lỗi sản phẩm"),
    @("TinhThanhResource.java", "Tỉnh thành", "tỉnh thành", "API quản lý danh mục tỉnh thành"),
    @("NhomSanPhamResource.java", "Nhóm sản phẩm", "nhóm sản phẩm", "API quản lý nhóm sản phẩm"),
    @("PhanTichSanPhamResource.java", "Phân tích sản phẩm", "phân tích sản phẩm", "API quản lý kết quả phân tích sản phẩm tiếp nhận"),
    @("NhomKhachHangResource.java", "Nhóm khách hàng", "nhóm khách hàng", "API quản lý nhóm khách hàng"),
    @("KhoResource.java", "Kho", "kho", "API quản lý danh mục kho"),
    @("NhomLoiResource.java", "Nhóm lỗi", "nhóm lỗi", "API quản lý nhóm lỗi sản phẩm")
)

function Add-CrudAnnotations {
    param([string]$content, [string]$entity)

    $content = $content -replace '(\r?\n    @PostMapping)', "`n    @Operation(summary = `"Tạo mới $entity`", description = `"Tạo mới một bản ghi $entity. Trả về lỗi 400 nếu bản ghi đã có ID.`")`n    @ApiResponse(responseCode = `"201`", description = `"Tạo thành công`")`n    @ApiResponse(responseCode = `"400`", description = `"Dữ liệu không hợp lệ`")`n    @PostMapping"

    $content = $content -replace '(\r?\n    @PutMapping)', "`n    @Operation(summary = `"Cập nhật $entity`", description = `"Cập nhật toàn bộ thông tin $entity theo ID.`")`n    @ApiResponse(responseCode = `"200`", description = `"Cập nhật thành công`")`n    @ApiResponse(responseCode = `"400`", description = `"Dữ liệu không hợp lệ`")`n    @ApiResponse(responseCode = `"404`", description = `"Không tìm thấy bản ghi`")`n    @PutMapping"

    $content = $content -replace '(\r?\n    @PatchMapping)', "`n    @Operation(summary = `"Cập nhật một phần $entity`", description = `"Chỉ cập nhật các trường được gửi lên, bỏ qua các trường null.`")`n    @ApiResponse(responseCode = `"200`", description = `"Cập nhật thành công`")`n    @ApiResponse(responseCode = `"404`", description = `"Không tìm thấy bản ghi`")`n    @PatchMapping"

    $content = $content -replace '(\r?\n    @GetMapping\("/[^"/]+"\))', "`n    @Operation(summary = `"Lấy danh sách $entity`", description = `"Trả về toàn bộ danh sách $entity.`")`n    @ApiResponse(responseCode = `"200`", description = `"Thành công`")`n    @GetMapping"

    $content = $content -replace '(\r?\n    @GetMapping\("/[^"/]+/\{id\}"\))', "`n    @Operation(summary = `"Lấy chi tiết $entity`", description = `"Lấy thông tin chi tiết $entity theo ID.`")`n    @ApiResponse(responseCode = `"200`", description = `"Thành công`")`n    @ApiResponse(responseCode = `"404`", description = `"Không tìm thấy bản ghi`")`n    @GetMapping"

    $content = $content -replace '(\r?\n    @DeleteMapping)', "`n    @Operation(summary = `"Xóa $entity`", description = `"Xóa $entity theo ID.`")`n    @ApiResponse(responseCode = `"204`", description = `"Xóa thành công`")`n    @ApiResponse(responseCode = `"404`", description = `"Không tìm thấy bản ghi`")`n    @DeleteMapping"

    $content = $content -replace '@PathVariable\(value = "id", required = false\) final Long id', "@Parameter(description = `"ID $entity`") @PathVariable(value = `"id`", required = false) final Long id"
    $content = $content -replace '@PathVariable Long id', "@Parameter(description = `"ID $entity`") @PathVariable Long id"

    return $content
}

foreach ($item in $entities) {
    $file = Join-Path $restDir $item[0]
    $tagName = $item[1]
    $entity = $item[2]
    $tagDesc = $item[3]

    $content = Get-Content $file -Raw -Encoding UTF8

    if ($content -notmatch 'io\.swagger\.v3\.oas\.annotations\.Operation') {
        $content = $content -replace 'import org\.springframework', ($swaggerImports + "`nimport org.springframework")
    }

    if ($content -notmatch '@Tag\(') {
        $content = $content -replace '@RestController', "@Tag(name = `"$tagName`", description = `"$tagDesc`")`n@RestController"
    }

    $content = Add-CrudAnnotations $content $entity

    [System.IO.File]::WriteAllText($file, $content, [System.Text.UTF8Encoding]::new($false))
    Write-Host "Updated $($item[0])"
}
