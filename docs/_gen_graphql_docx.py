# -*- coding: utf-8 -*-
"""Generate GraphQL API documentation as Word (.docx)."""
from docx import Document
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement
from pathlib import Path

OUT = Path(r"D:\RangDongProject\Doi-tra\Ban-production\RD_SourceCode\doi-tra\docs")
OUT.mkdir(parents=True, exist_ok=True)
FILE = OUT / "API_GraphQL_DOI_TRA.docx"

doc = Document()

# Page margins
for section in doc.sections:
    section.top_margin = Cm(2)
    section.bottom_margin = Cm(2)
    section.left_margin = Cm(2)
    section.right_margin = Cm(2)


def set_run_font(run, name="Times New Roman", size=11, bold=False, color=None):
    run.font.name = name
    run._element.rPr.rFonts.set(qn("w:eastAsia"), name)
    run.font.size = Pt(size)
    run.bold = bold
    if color:
        run.font.color.rgb = color


def add_heading_styled(text, level=1):
    p = doc.add_heading(text, level=level)
    for run in p.runs:
        set_run_font(run, size=16 if level == 1 else 13 if level == 2 else 12, bold=True)
    return p


def add_para(text, size=11, bold=False, space_after=6):
    p = doc.add_paragraph()
    run = p.add_run(text)
    set_run_font(run, size=size, bold=bold)
    p.paragraph_format.space_after = Pt(space_after)
    p.paragraph_format.space_before = Pt(0)
    return p


def shade_header_row(row):
    for cell in row.cells:
        tc = cell._tePr if hasattr(cell, "_tePr") else cell._tc
        tcPr = tc.get_or_add_tcPr()
        shd = OxmlElement("w:shd")
        shd.set(qn("w:fill"), "1F4E79")
        shd.set(qn("w:val"), "clear")
        tcPr.append(shd)
        for p in cell.paragraphs:
            for run in p.runs:
                set_run_font(run, size=10, bold=True, color=RGBColor(255, 255, 255))


def add_table(headers, rows):
    table = doc.add_table(rows=1 + len(rows), cols=len(headers))
    table.style = "Table Grid"
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    hdr = table.rows[0]
    for i, h in enumerate(headers):
        cell = hdr.cells[i]
        cell.text = ""
        p = cell.paragraphs[0]
        run = p.add_run(h)
        set_run_font(run, size=10, bold=True, color=RGBColor(255, 255, 255))
    shade_header_row(hdr)
    for r_idx, row_data in enumerate(rows):
        row = table.rows[r_idx + 1]
        for c_idx, val in enumerate(row_data):
            cell = row.cells[c_idx]
            cell.text = ""
            p = cell.paragraphs[0]
            run = p.add_run(str(val))
            set_run_font(run, size=10)
    doc.add_paragraph()
    return table


# ========== TITLE ==========
title = doc.add_paragraph()
title.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = title.add_run("TÀI LIỆU API GRAPHQL")
set_run_font(r, size=18, bold=True, color=RGBColor(31, 78, 121))

sub = doc.add_paragraph()
sub.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = sub.add_run("Hệ thống Đổi trả / Bảo hành — DOI_TRA_NEW (Rạng Đông)")
set_run_font(r, size=13, bold=True)

meta = doc.add_paragraph()
meta.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = meta.add_run(
    "Phiên bản: 1.0  |  Endpoint: POST /graphql  |  Playground: /playground\n"
    "Chỉ mô tả các Query (đọc dữ liệu), tương đương các API GET REST hiện có."
)
set_run_font(r, size=10)

doc.add_paragraph()

# ========== 1. TỔNG QUAN ==========
add_heading_styled("1. Tổng quan", 1)
add_para(
    "Lớp GraphQL được bổ sung song song với REST. Các Query dưới đây chỉ phục vụ đọc dữ liệu "
    "(tương đương HTTP GET). Không thay thế REST; client có thể chọn field cần lấy để giảm payload."
)
add_para("Thông tin kết nối:", bold=True)
add_table(
    ["Mục", "Giá trị"],
    [
        ["Endpoint", "POST http://<host>:8086/graphql"],
        ["Playground", "http://<host>:8086/playground"],
        ["Schema", "src/main/resources/graphql/*.graphqls"],
        ["Resolver CRUD", "EntityQueryResolver.java"],
        ["Resolver nghiệp vụ", "BusinessQueryResolver.java"],
        ["Scalar đặc biệt", "Long, DateTime"],
    ],
)

add_para("Cách gọi (ví dụ):", bold=True)
add_para(
    'POST /graphql\n'
    'Content-Type: application/json\n'
    'Body: { "query": "{ donBaoHanhs { id maTiepNhan trangThai } }" }'
)

# ========== 2. CRUD ==========
add_heading_styled("2. Query danh mục / CRUD entity", 1)
add_para(
    "Nhóm query tương đương GET list và GET theo id trên các *Resource REST "
    "(ví dụ GET /api/don-bao-hanhs, GET /api/don-bao-hanhs/{id})."
)

crud = [
    ("tinhThanhs", "—", "[TinhThanh]!", "Lấy toàn bộ danh sách tỉnh/thành phố."),
    ("tinhThanh", "id: Long!", "TinhThanh", "Lấy một tỉnh/thành theo ID. Trả null nếu không có."),
    ("nhomSanPhams", "—", "[NhomSanPham]!", "Danh sách nhóm sản phẩm."),
    ("nhomSanPham", "id: Long!", "NhomSanPham", "Chi tiết một nhóm sản phẩm theo ID."),
    ("sanPhams", "—", "[SanPham]!", "Danh sách sản phẩm (master)."),
    ("sanPham", "id: Long!", "SanPham", "Chi tiết một sản phẩm theo ID."),
    ("khachHangs", "—", "[KhachHang]!", "Danh sách khách hàng."),
    ("khachHang", "id: Long!", "KhachHang", "Chi tiết khách hàng theo ID (có thể kèm nhóm KH, tỉnh thành)."),
    ("nhomKhachHangs", "—", "[NhomKhachHang]!", "Danh sách nhóm khách hàng."),
    ("nhomKhachHang", "id: Long!", "NhomKhachHang", "Chi tiết nhóm khách hàng theo ID."),
    ("donBaoHanhs", "—", "[DonBaoHanh]!", "Danh sách toàn bộ đơn bảo hành / tiếp nhận."),
    ("donBaoHanh", "id: Long!", "DonBaoHanh", "Chi tiết một đơn bảo hành theo ID."),
    ("chiTietSanPhamTiepNhans", "—", "[ChiTietSanPhamTiepNhan]!", "Danh sách chi tiết sản phẩm tiếp nhận."),
    ("chiTietSanPhamTiepNhan", "id: Long!", "ChiTietSanPhamTiepNhan", "Chi tiết một dòng SP tiếp nhận theo ID."),
    ("phanLoaiChiTietTiepNhans", "—", "[PhanLoaiChiTietTiepNhan]!", "Danh sách phân loại chi tiết tiếp nhận (theo tình trạng)."),
    ("phanLoaiChiTietTiepNhan", "id: Long!", "PhanLoaiChiTietTiepNhan", "Một bản ghi phân loại theo ID."),
    ("danhSachTinhTrangs", "—", "[DanhSachTinhTrang]!", "Master danh sách tình trạng phân loại."),
    ("danhSachTinhTrang", "id: Long!", "DanhSachTinhTrang", "Một tình trạng phân loại theo ID."),
    ("phanTichSanPhams", "—", "[PhanTichSanPham]!", "Danh sách bản ghi phân tích sản phẩm."),
    ("phanTichSanPham", "id: Long!", "PhanTichSanPham", "Chi tiết phân tích sản phẩm theo ID."),
    ("phanTichLois", "—", "[PhanTichLoi]!", "Danh sách khai báo lỗi phân tích."),
    ("phanTichLoi", "id: Long!", "PhanTichLoi", "Một bản ghi phân tích lỗi theo ID."),
    ("lois", "—", "[Loi]!", "Master danh mục lỗi."),
    ("loi", "id: Long!", "Loi", "Chi tiết một mã lỗi theo ID."),
    ("nhomLois", "—", "[NhomLoi]!", "Danh sách nhóm lỗi."),
    ("nhomLoi", "id: Long!", "NhomLoi", "Chi tiết nhóm lỗi theo ID."),
    ("khos", "—", "[Kho]!", "Danh sách kho."),
    ("kho", "id: Long!", "Kho", "Chi tiết kho theo ID."),
    ("chungLoais", "—", "[ChungLoai]!", "Danh sách chủng loại sản phẩm."),
    ("chungLoai", "id: Long!", "ChungLoai", "Chi tiết chủng loại theo ID."),
    ("nganhs", "—", "[Nganh]!", "Danh sách ngành sản phẩm."),
    ("nganh", "id: Long!", "Nganh", "Chi tiết ngành theo ID."),
]

add_table(
    ["Query", "Tham số", "Kiểu trả về", "Ý nghĩa"],
    crud,
)

# ========== 3. BUSINESS ==========
add_heading_styled("3. Query nghiệp vụ", 1)
add_para(
    "Nhóm query tương đương các API GET nghiệp vụ trong Controller.java / FullServices "
    "(tiếp nhận, phân loại, phân tích, biên bản, tổng hợp, xuất kho)."
)

business = [
    (
        "phanLoaiChiTietByDonBaoHanh",
        "donBaoHanhId: Long!",
        "[PhanLoaiChiTietTiepNhan]!",
        "Lấy toàn bộ phân loại chi tiết tiếp nhận thuộc một đơn bảo hành. "
        "Tương đương GET /api/phan-loai-chi-tiet-tiep-nhans/by-don-bao-hanh/{id}.",
    ),
    (
        "chiTietDonBaoHanh",
        "id: Long!",
        "[ChiTietSanPhamTiepNhan]!",
        "Lấy danh sách sản phẩm tiếp nhận (chi tiết đơn) theo ID đơn bảo hành. "
        "Tương đương GET /api/chi-tiet-don-bao-hanhs/{id}.",
    ),
    (
        "maBienBans",
        "loai, idDonBaoHanh, maKho (optional)",
        "[MaBienBan]!",
        "Lấy danh sách mã biên bản, có thể lọc theo loại biên bản, đơn bảo hành, mã kho. "
        "Tương đương GET /api/ma-bien-bans.",
    ),
    (
        "chiTietSanPhamTiepNhanMaxId",
        "—",
        "ChiTietSanPhamTiepNhan",
        "Lấy bản ghi chi tiết SP tiếp nhận có ID lớn nhất (dùng khi tạo mới / sinh mã). "
        "Tương đương GET /api/chi-tiet-san-pham-tiep-nhan-max-id.",
    ),
    (
        "tiepNhan",
        "—",
        "[DonBaoHanhView]!",
        "Danh sách đơn tiếp nhận dạng view tổng hợp (kèm tên KH, địa chỉ, tiến độ, nhóm KH…). "
        "Dùng cho màn hình danh sách tiếp nhận. Tương đương GET /api/tiep-nhan.",
    ),
    (
        "donBaoHanhByTrangThaiPhanTich",
        "—",
        "[DonBaoHanh]!",
        "Lấy các đơn ở trạng thái chờ phân tích / đang phân tích (màn hình phân tích). "
        "Tương đương GET /api/phan-tich-san-pham.",
    ),
    (
        "phanTichSanPhamByPhanLoaiId",
        "id: Long!",
        "[PhanTichSanPham]!",
        "Lấy các bản ghi phân tích sản phẩm theo ID phân loại chi tiết tiếp nhận (PLCTTN). "
        "Tương đương GET /api/phan-tich-san-pham/{id}.",
    ),
    (
        "phanTichLoiByPhanTichSanPhamId",
        "id: Long!",
        "[PhanTichLoi]!",
        "Lấy danh sách lỗi đã khai báo theo ID phân tích sản phẩm. "
        "Tương đương GET /api/phan-tich-loi/{id}.",
    ),
    (
        "danhSachLoiHoatDong",
        "—",
        "[Loi]!",
        "Danh mục lỗi đang active (trạng thái hoạt động) để chọn khi khai báo lỗi. "
        "Tương đương GET /api/danh-sach-loi-hoat-dong.",
    ),
    (
        "bienBanTiepNhanByDonBaoHanhId",
        "id: Long!",
        "MaBienBan",
        "Lấy biên bản tiếp nhận gắn với đơn bảo hành. "
        "Tương đương GET /api/danh-sach-bien-ban/tiep-nhan/{id}.",
    ),
    (
        "bienBanKiemNghiemByDonBaoHanhId",
        "id: Long!",
        "[MaBienBan]!",
        "Lấy danh sách biên bản kiểm nghiệm theo đơn bảo hành. "
        "Tương đương GET /api/danh-sach-bien-ban/kiem-nghiem/{id}.",
    ),
    (
        "bienBanByDonBaoHanhId",
        "id: Long!",
        "[MaBienBan]!",
        "Lấy tất cả biên bản đã in theo một đơn bảo hành. "
        "Tương đương GET /api/danh-sach-bien-ban/{id}.",
    ),
    (
        "bienBanByDonBaoHanhIds",
        "ids: [Long!]!",
        "[BienBanGroup]!",
        "Lấy biên bản theo nhiều đơn cùng lúc; mỗi phần tử gồm donBaoHanhId + danh sách biên bản. "
        "Thay cho REST trả Map. Tương đương GET /api/danh-sach-bien-ban?ids=.",
    ),
    (
        "allMaBienBan",
        "—",
        "[MaBienBan]!",
        "Lấy toàn bộ mã biên bản (không lọc). Tương đương GET /api/ma-bien-ban.",
    ),
    (
        "tongHopCaculate",
        "—",
        "[TongHopView]!",
        "Báo cáo tổng hợp tính toán (đơn, SP, tình trạng, lỗi, lot…). "
        "Tương đương GET /api/tong-hop-caculate.",
    ),
    (
        "sanPhamList",
        "—",
        "[SanPhamView]!",
        "Danh sách sản phẩm dạng view (kèm nhóm, chủng loại, ngành, kho…). "
        "Tương đương GET /api/san-phams/list.",
    ),
    (
        "tinhToanSoLuongLoi",
        "id: Long!",
        "ErrorCountResponse",
        "Tính tổng số lượng lỗi kỹ thuật và lỗi linh động theo ID (thường là chi tiết/phân loại). "
        "Trả về { loiKyThuat, loiLinhDong }. Tương đương GET /api/tinh-toan-so-luong-loi/{id}.",
    ),
    (
        "danhSachNhapKhos",
        "—",
        "[DanhSachXuatKho]!",
        "Danh sách header xuất kho theo tháng/năm. "
        "Tương đương GET /api/danh-sach-nhap-khos.",
    ),
    (
        "chiTietXuatKhos",
        "id: Long!",
        "[ChiTietXuatKhoView]!",
        "Chi tiết xuất kho theo ID danh sách xuất kho (SP, KH, số lượng…). "
        "Tương đương GET /api/chi-tiet-xuat-khos/{id}.",
    ),
    (
        "sanPhamGetAll",
        "—",
        "[TongHopNewView]!",
        "Danh sách sản phẩm gốc phục vụ tổng hợp mới / tỷ lệ đổi trả, PPM, thống kê lỗi. "
        "Tương đương GET /api/san-pham/get-all.",
    ),
]

add_table(
    ["Query", "Tham số", "Kiểu trả về", "Ý nghĩa"],
    business,
)

# ========== 4. TYPES ==========
add_heading_styled("4. Ý nghĩa các kiểu dữ liệu trả về chính", 1)

types_info = [
    ("TinhThanh", "Tỉnh / thành phố."),
    ("NhomKhachHang", "Nhóm phân loại khách hàng."),
    ("KhachHang", "Khách hàng (mã, tên, SĐT, địa chỉ; liên kết nhóm KH, tỉnh)."),
    ("ChungLoai / NhomSanPham / SanPham", "Master chủng loại → nhóm SP → sản phẩm (SAP/RD code, kho, ngành)."),
    ("Kho / Nganh", "Master kho và ngành sản phẩm."),
    ("NhomLoi / Loi", "Master nhóm lỗi và mã lỗi (errCode, trạng thái)."),
    ("DanhSachTinhTrang", "Master tình trạng phân loại khi tiếp nhận."),
    ("DonBaoHanh", "Đơn bảo hành / phiếu tiếp nhận (mã TN, trạng thái, SL, KH…)."),
    ("ChiTietSanPhamTiepNhan", "Dòng sản phẩm trong đơn (SL khách giao, SL tiếp nhận, tồn…)."),
    ("PhanLoaiChiTietTiepNhan", "Phân loại số lượng theo từng tình trạng của một dòng SP."),
    ("PhanTichSanPham", "Kết quả phân tích SP (lot, NV phân tích, số lượng, năm SX…)."),
    ("PhanTichLoi", "Khai báo lỗi gắn với một bản ghi phân tích SP."),
    ("MaBienBan", "Thông tin in biên bản (mã BB, loại, kho, số lần in, đơn BH)."),
    ("DanhSachXuatKho", "Header kỳ xuất kho (tháng, năm, user, lần cập nhật)."),
    ("DonBaoHanhView", "Projection danh sách tiếp nhận (đã join tên KH, tiến độ…)."),
    ("SanPhamView", "Projection danh sách SP kèm nhóm/chủng loại/ngành/kho."),
    ("TongHopView", "Dòng báo cáo tổng hợp (đơn + SP + tình trạng + lỗi + lot)."),
    ("TongHopNewView", "Tổng hợp mới: đổi trả, tỷ lệ, PPM, thống kê theo từng loại lỗi."),
    ("ChiTietXuatKhoView", "Dòng chi tiết xuất kho (SP, KH, quantity…)."),
    ("ErrorCountResponse", "Kết quả đếm lỗi: loiKyThuat, loiLinhDong."),
    ("BienBanGroup", "Nhóm biên bản theo donBaoHanhId (thay Map REST)."),
]

add_table(["Kiểu GraphQL", "Ý nghĩa"], types_info)

# ========== 5. MAPPING ==========
add_heading_styled("5. Bảng đối chiếu REST GET ↔ GraphQL Query", 1)

mapping = [
    ("GET /api/tinh-thanhs", "tinhThanhs"),
    ("GET /api/tinh-thanhs/{id}", "tinhThanh(id)"),
    ("GET /api/nhom-san-phams", "nhomSanPhams"),
    ("GET /api/nhom-san-phams/{id}", "nhomSanPham(id)"),
    ("GET /api/san-phams", "sanPhams"),
    ("GET /api/san-phams/{id}", "sanPham(id)"),
    ("GET /api/khach-hangs", "khachHangs"),
    ("GET /api/khach-hangs/{id}", "khachHang(id)"),
    ("GET /api/nhom-khach-hangs", "nhomKhachHangs"),
    ("GET /api/nhom-khach-hangs/{id}", "nhomKhachHang(id)"),
    ("GET /api/don-bao-hanhs", "donBaoHanhs"),
    ("GET /api/don-bao-hanhs/{id}", "donBaoHanh(id)"),
    ("GET /api/chi-tiet-san-pham-tiep-nhans", "chiTietSanPhamTiepNhans"),
    ("GET /api/chi-tiet-san-pham-tiep-nhans/{id}", "chiTietSanPhamTiepNhan(id)"),
    ("GET /api/phan-loai-chi-tiet-tiep-nhans", "phanLoaiChiTietTiepNhans"),
    ("GET /api/phan-loai-chi-tiet-tiep-nhans/{id}", "phanLoaiChiTietTiepNhan(id)"),
    ("GET /api/danh-sach-tinh-trangs", "danhSachTinhTrangs"),
    ("GET /api/danh-sach-tinh-trangs/{id}", "danhSachTinhTrang(id)"),
    ("GET /api/phan-tich-san-phams", "phanTichSanPhams"),
    ("GET /api/phan-tich-san-phams/{id}", "phanTichSanPham(id)"),
    ("GET /api/phan-tich-lois", "phanTichLois"),
    ("GET /api/phan-tich-lois/{id}", "phanTichLoi(id)"),
    ("GET /api/lois", "lois"),
    ("GET /api/lois/{id}", "loi(id)"),
    ("GET /api/nhom-lois", "nhomLois"),
    ("GET /api/nhom-lois/{id}", "nhomLoi(id)"),
    ("GET /api/khos", "khos"),
    ("GET /api/khos/{id}", "kho(id)"),
    ("GET /api/chung-loais", "chungLoais"),
    ("GET /api/chung-loais/{id}", "chungLoai(id)"),
    ("GET /api/nganhs", "nganhs"),
    ("GET /api/nganhs/{id}", "nganh(id)"),
    ("GET /api/phan-loai-chi-tiet-tiep-nhans/by-don-bao-hanh/{id}", "phanLoaiChiTietByDonBaoHanh(donBaoHanhId)"),
    ("GET /api/chi-tiet-don-bao-hanhs/{id}", "chiTietDonBaoHanh(id)"),
    ("GET /api/ma-bien-bans", "maBienBans(...)"),
    ("GET /api/chi-tiet-san-pham-tiep-nhan-max-id", "chiTietSanPhamTiepNhanMaxId"),
    ("GET /api/tiep-nhan", "tiepNhan"),
    ("GET /api/phan-tich-san-pham", "donBaoHanhByTrangThaiPhanTich"),
    ("GET /api/phan-tich-san-pham/{id}", "phanTichSanPhamByPhanLoaiId(id)"),
    ("GET /api/phan-tich-loi/{id}", "phanTichLoiByPhanTichSanPhamId(id)"),
    ("GET /api/danh-sach-loi-hoat-dong", "danhSachLoiHoatDong"),
    ("GET /api/danh-sach-bien-ban/tiep-nhan/{id}", "bienBanTiepNhanByDonBaoHanhId(id)"),
    ("GET /api/danh-sach-bien-ban/kiem-nghiem/{id}", "bienBanKiemNghiemByDonBaoHanhId(id)"),
    ("GET /api/danh-sach-bien-ban/{id}", "bienBanByDonBaoHanhId(id)"),
    ("GET /api/danh-sach-bien-ban?ids=", "bienBanByDonBaoHanhIds(ids)"),
    ("GET /api/ma-bien-ban", "allMaBienBan"),
    ("GET /api/tong-hop-caculate", "tongHopCaculate"),
    ("GET /api/san-phams/list", "sanPhamList"),
    ("GET /api/tinh-toan-so-luong-loi/{id}", "tinhToanSoLuongLoi(id)"),
    ("GET /api/danh-sach-nhap-khos", "danhSachNhapKhos"),
    ("GET /api/chi-tiet-xuat-khos/{id}", "chiTietXuatKhos(id)"),
    ("GET /api/san-pham/get-all", "sanPhamGetAll"),
]

add_table(["REST GET", "GraphQL Query"], mapping)

# ========== 6. EXAMPLES ==========
add_heading_styled("6. Ví dụ truy vấn", 1)

add_para("6.1. Danh sách đơn bảo hành kèm khách hàng", bold=True)
add_para(
    "query {\n"
    "  donBaoHanhs {\n"
    "    id\n"
    "    maTiepNhan\n"
    "    trangThai\n"
    "    ngayTiepNhan\n"
    "    khachHang { maKhachHang tenKhachHang }\n"
    "  }\n"
    "}"
)

add_para("6.2. Màn hình tiếp nhận (view)", bold=True)
add_para(
    "query {\n"
    "  tiepNhan {\n"
    "    id maTiepNhan trangThai tenKhachHang\n"
    "    maKhachHang tinhThanh tienDo slTiepNhan\n"
    "  }\n"
    "}"
)

add_para("6.3. Chi tiết đơn + phân loại", bold=True)
add_para(
    "query($id: Long!) {\n"
    "  chiTietDonBaoHanh(id: $id) {\n"
    "    id slTiepNhan\n"
    "    sanPham { name sapCode rdCode }\n"
    "  }\n"
    "  phanLoaiChiTietByDonBaoHanh(donBaoHanhId: $id) {\n"
    "    id soLuong\n"
    "    danhSachTinhTrang { tenTinhTrangPhanLoai }\n"
    "  }\n"
    "}"
)

add_para("6.4. Biên bản theo nhiều đơn", bold=True)
add_para(
    "query {\n"
    "  bienBanByDonBaoHanhIds(ids: [1, 2, 3]) {\n"
    "    donBaoHanhId\n"
    "    bienBans { id maBienBan loaiBienBan soLanIn }\n"
    "  }\n"
    "}"
)

# ========== 7. NOTES ==========
add_heading_styled("7. Lưu ý", 1)
notes = [
    "GraphQL hiện chỉ có Query (đọc). Ghi dữ liệu (POST/PUT/DELETE) vẫn dùng REST.",
    "Client chỉ nên request các field cần thiết để giảm dung lượng phản hồi.",
    "Quan hệ ManyToOne (khachHang, sanPham, …) có thể nest trong query; tránh nest quá sâu.",
    "DateTime được trả về dạng chuỗi ISO; Long dùng cho ID vượt phạm vi Int 32-bit.",
    "Endpoint /graphql hiện cấu hình permitAll (theo SecurityConfiguration); nên siết quyền authenticated khi đưa production nếu cần.",
    "Playground (/playground) dùng để thử query trong môi trường dev.",
]
for i, n in enumerate(notes, 1):
    add_para(f"{i}. {n}")

footer = doc.add_paragraph()
footer.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = footer.add_run("— Hết tài liệu —")
set_run_font(r, size=10, bold=True, color=RGBColor(89, 89, 89))

doc.save(FILE)
print(f"Created: {FILE}")
