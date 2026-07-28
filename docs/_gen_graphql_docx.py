# -*- coding: utf-8 -*-
"""Generate GraphQL API documentation (with pagination) as Word (.docx)."""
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
        tc = cell._tc
        tcPr = tc.get_or_add_tcPr()
        shd = OxmlElement("w:shd")
        shd.set(qn("w:fill"), "1F4E79")
        shd.set(qn("w:val"), "clear")
        tcPr.append(shd)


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
            set_run_font(run, size=9)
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
    "Phiên bản: 1.1 (có phân trang)  |  Endpoint: POST /graphql  |  Playground: /playground\n"
    "Query đọc dữ liệu (GET). Các query danh sách trả về kiểu *Page với pageInfo."
)
set_run_font(r, size=10)
doc.add_paragraph()

# ========== 1 ==========
add_heading_styled("1. Tổng quan", 1)
add_para(
    "Lớp GraphQL bổ sung song song với REST. Các Query chỉ đọc dữ liệu. "
    "Từ phiên bản 1.1, mọi query trả về danh sách đều hỗ trợ phân trang."
)
add_table(
    ["Mục", "Giá trị"],
    [
        ["Endpoint", "POST http://<host>:8086/graphql"],
        ["Playground", "http://<host>:8086/playground"],
        ["Schema", "src/main/resources/graphql/*.graphqls"],
        ["Resolver CRUD", "EntityQueryResolver.java"],
        ["Resolver nghiệp vụ", "BusinessQueryResolver.java"],
        ["Phân trang helper", "PaginationUtil / PagePayload / PageInfo"],
        ["Scalar", "Long, DateTime"],
    ],
)

# ========== 2 PAGINATION ==========
add_heading_styled("2. Cơ chế phân trang", 1)
add_para("2.1. Tham số đầu vào", bold=True)
add_table(
    ["Tham số", "Kiểu", "Mặc định", "Mô tả"],
    [
        ["page", "Int", "0", "Số trang, bắt đầu từ 0."],
        ["size", "Int", "20", "Số bản ghi mỗi trang. Tối đa 500."],
        ["sort", "String", "id,asc", "Chỉ dùng cho query entity (DB). Định dạng: field hoặc field,asc|desc."],
    ],
)

add_para("2.2. Cấu trúc phản hồi Page", bold=True)
add_para(
    "Mọi query danh sách trả về kiểu *Page gồm:\n"
    "  • content: mảng dữ liệu của trang hiện tại\n"
    "  • pageInfo: thông tin phân trang"
)
add_table(
    ["Field pageInfo", "Kiểu", "Ý nghĩa"],
    [
        ["page", "Int!", "Trang hiện tại (0-based)."],
        ["size", "Int!", "Kích thước trang đã áp dụng."],
        ["totalElements", "Long!", "Tổng số bản ghi toàn bộ."],
        ["totalPages", "Int!", "Tổng số trang."],
        ["hasNext", "Boolean!", "Còn trang sau không."],
        ["hasPrevious", "Boolean!", "Có trang trước không."],
    ],
)

add_para("2.3. Cách phân trang theo nhóm query", bold=True)
add_table(
    ["Nhóm", "Cách thực hiện", "Ghi chú"],
    [
        [
            "CRUD entity (tinhThanhs, sanPhams, …)",
            "Spring Data Pageable trên DB (findAll(Pageable))",
            "Hỗ trợ page, size, sort. Hiệu quả với dữ liệu lớn.",
        ],
        [
            "danhSachNhapKhos",
            "Spring Data Pageable trên DB",
            "Có page, size, sort.",
        ],
        [
            "Business list (tiepNhan, tongHopCaculate, …)",
            "Lấy list từ FullServices rồi cắt trang in-memory",
            "Có page, size. Không sort DB (dữ liệu đã lọc nghiệp vụ).",
        ],
        [
            "Query 1 bản ghi (donBaoHanh, tinhToanSoLuongLoi, …)",
            "Không phân trang",
            "Trả về 1 object hoặc null.",
        ],
    ],
)

add_para("2.4. Ví dụ query có phân trang", bold=True)
add_para(
    "query {\n"
    "  donBaoHanhs(page: 0, size: 10, sort: \"id,desc\") {\n"
    "    content { id maTiepNhan trangThai }\n"
    "    pageInfo { page size totalElements totalPages hasNext hasPrevious }\n"
    "  }\n"
    "}"
)

# ========== 3 CRUD ==========
add_heading_styled("3. Query danh mục / CRUD entity", 1)
add_para(
    "List trả về *Page. Detail theo id không phân trang. "
    "Tham số list: page, size, sort."
)

crud = [
    ("tinhThanhs", "page, size, sort", "TinhThanhPage!", "DS tỉnh/thành có phân trang."),
    ("tinhThanh", "id: Long!", "TinhThanh", "Một tỉnh/thành theo ID."),
    ("nhomSanPhams", "page, size, sort", "NhomSanPhamPage!", "DS nhóm sản phẩm có phân trang."),
    ("nhomSanPham", "id: Long!", "NhomSanPham", "Một nhóm SP theo ID."),
    ("sanPhams", "page, size, sort", "SanPhamPage!", "DS sản phẩm master có phân trang."),
    ("sanPham", "id: Long!", "SanPham", "Một sản phẩm theo ID."),
    ("khachHangs", "page, size, sort", "KhachHangPage!", "DS khách hàng có phân trang."),
    ("khachHang", "id: Long!", "KhachHang", "Một KH theo ID."),
    ("nhomKhachHangs", "page, size, sort", "NhomKhachHangPage!", "DS nhóm KH có phân trang."),
    ("nhomKhachHang", "id: Long!", "NhomKhachHang", "Một nhóm KH theo ID."),
    ("donBaoHanhs", "page, size, sort", "DonBaoHanhPage!", "DS đơn bảo hành có phân trang."),
    ("donBaoHanh", "id: Long!", "DonBaoHanh", "Một đơn BH theo ID."),
    ("chiTietSanPhamTiepNhans", "page, size, sort", "ChiTietSanPhamTiepNhanPage!", "DS chi tiết SP tiếp nhận có phân trang."),
    ("chiTietSanPhamTiepNhan", "id: Long!", "ChiTietSanPhamTiepNhan", "Một dòng CT theo ID."),
    ("phanLoaiChiTietTiepNhans", "page, size, sort", "PhanLoaiChiTietTiepNhanPage!", "DS phân loại CT có phân trang."),
    ("phanLoaiChiTietTiepNhan", "id: Long!", "PhanLoaiChiTietTiepNhan", "Một PL theo ID."),
    ("danhSachTinhTrangs", "page, size, sort", "DanhSachTinhTrangPage!", "Master tình trạng có phân trang."),
    ("danhSachTinhTrang", "id: Long!", "DanhSachTinhTrang", "Một tình trạng theo ID."),
    ("phanTichSanPhams", "page, size, sort", "PhanTichSanPhamPage!", "DS phân tích SP có phân trang."),
    ("phanTichSanPham", "id: Long!", "PhanTichSanPham", "Một PTSP theo ID."),
    ("phanTichLois", "page, size, sort", "PhanTichLoiPage!", "DS phân tích lỗi có phân trang."),
    ("phanTichLoi", "id: Long!", "PhanTichLoi", "Một PTL theo ID."),
    ("lois", "page, size, sort", "LoiPage!", "Master lỗi có phân trang."),
    ("loi", "id: Long!", "Loi", "Một lỗi theo ID."),
    ("nhomLois", "page, size, sort", "NhomLoiPage!", "DS nhóm lỗi có phân trang."),
    ("nhomLoi", "id: Long!", "NhomLoi", "Một nhóm lỗi theo ID."),
    ("khos", "page, size, sort", "KhoPage!", "DS kho có phân trang."),
    ("kho", "id: Long!", "Kho", "Một kho theo ID."),
    ("chungLoais", "page, size, sort", "ChungLoaiPage!", "DS chủng loại có phân trang."),
    ("chungLoai", "id: Long!", "ChungLoai", "Một chủng loại theo ID."),
    ("nganhs", "page, size, sort", "NganhPage!", "DS ngành có phân trang."),
    ("nganh", "id: Long!", "Nganh", "Một ngành theo ID."),
]
add_table(["Query", "Tham số", "Kiểu trả về", "Ý nghĩa"], crud)

# ========== 4 BUSINESS ==========
add_heading_styled("4. Query nghiệp vụ", 1)
add_para("List có page/size (in-memory trừ danhSachNhapKhos dùng DB). Query 1 bản ghi không phân trang.")

business = [
    (
        "phanLoaiChiTietByDonBaoHanh",
        "donBaoHanhId!, page, size",
        "PhanLoaiChiTietTiepNhanPage!",
        "Phân loại CT theo đơn BH, có phân trang. REST: GET .../by-don-bao-hanh/{id}.",
    ),
    (
        "chiTietDonBaoHanh",
        "id!, page, size",
        "ChiTietSanPhamTiepNhanPage!",
        "Chi tiết SP của đơn BH, có phân trang. REST: GET /api/chi-tiet-don-bao-hanhs/{id}.",
    ),
    (
        "maBienBans",
        "loai, idDonBaoHanh, maKho, page, size",
        "MaBienBanPage!",
        "DS mã biên bản (lọc tùy chọn) + phân trang. REST: GET /api/ma-bien-bans.",
    ),
    (
        "chiTietSanPhamTiepNhanMaxId",
        "—",
        "ChiTietSanPhamTiepNhan",
        "Bản ghi CT có ID lớn nhất (không phân trang).",
    ),
    (
        "tiepNhan",
        "page, size",
        "DonBaoHanhViewPage!",
        "DS đơn tiếp nhận (view) + phân trang. REST: GET /api/tiep-nhan.",
    ),
    (
        "donBaoHanhByTrangThaiPhanTich",
        "page, size, sort*",
        "DonBaoHanhPage!",
        "Đơn chờ/đang phân tích + phân trang. REST: GET /api/phan-tich-san-pham. (*sort khai báo schema nhưng hiện cắt in-memory).",
    ),
    (
        "phanTichSanPhamByPhanLoaiId",
        "id!, page, size",
        "PhanTichSanPhamPage!",
        "PTSP theo ID phân loại CT + phân trang.",
    ),
    (
        "phanTichLoiByPhanTichSanPhamId",
        "id!, page, size",
        "PhanTichLoiPage!",
        "Lỗi khai báo theo PTSP + phân trang.",
    ),
    (
        "danhSachLoiHoatDong",
        "page, size",
        "LoiPage!",
        "Lỗi trạng thái active + phân trang.",
    ),
    (
        "bienBanTiepNhanByDonBaoHanhId",
        "id!",
        "MaBienBan",
        "Biên bản tiếp nhận của đơn (1 bản ghi).",
    ),
    (
        "bienBanKiemNghiemByDonBaoHanhId",
        "id!, page, size",
        "MaBienBanPage!",
        "Biên bản kiểm nghiệm theo đơn + phân trang.",
    ),
    (
        "bienBanByDonBaoHanhId",
        "id!, page, size",
        "MaBienBanPage!",
        "Mọi biên bản của đơn + phân trang.",
    ),
    (
        "bienBanByDonBaoHanhIds",
        "ids!, page, size",
        "BienBanGroupPage!",
        "Biên bản theo nhiều đơn (nhóm) + phân trang các nhóm.",
    ),
    (
        "allMaBienBan",
        "page, size",
        "MaBienBanPage!",
        "Toàn bộ mã biên bản + phân trang.",
    ),
    (
        "tongHopCaculate",
        "page, size",
        "TongHopViewPage!",
        "Báo cáo tổng hợp tính toán + phân trang.",
    ),
    (
        "sanPhamList",
        "page, size",
        "SanPhamViewPage!",
        "DS SP dạng view + phân trang.",
    ),
    (
        "tinhToanSoLuongLoi",
        "id!",
        "ErrorCountResponse",
        "Đếm lỗi kỹ thuật / linh động (không phân trang).",
    ),
    (
        "danhSachNhapKhos",
        "page, size, sort",
        "DanhSachXuatKhoPage!",
        "Header xuất kho theo tháng/năm — phân trang DB.",
    ),
    (
        "chiTietXuatKhos",
        "id!, page, size",
        "ChiTietXuatKhoViewPage!",
        "Chi tiết xuất kho theo header id + phân trang.",
    ),
    (
        "sanPhamGetAll",
        "page, size",
        "TongHopNewViewPage!",
        "SP gốc / tổng hợp mới + phân trang.",
    ),
]
add_table(["Query", "Tham số", "Kiểu trả về", "Ý nghĩa"], business)

# ========== 5 TYPES ==========
add_heading_styled("5. Kiểu dữ liệu chính", 1)
add_table(
    ["Kiểu", "Ý nghĩa"],
    [
        ("PageInfo", "Metadata phân trang (page, size, totalElements, totalPages, hasNext, hasPrevious)."),
        ("*Page", "content + pageInfo. Ví dụ DonBaoHanhPage, SanPhamPage, DonBaoHanhViewPage…"),
        ("DonBaoHanh / ChiTiet… / PhanTich…", "Entity nghiệp vụ bảo hành."),
        ("DonBaoHanhView / SanPhamView / TongHopView", "Projection báo cáo / danh sách."),
        ("TongHopNewView", "Tổng hợp mới: đổi trả, tỷ lệ, PPM, thống kê lỗi."),
        ("ErrorCountResponse", "{ loiKyThuat, loiLinhDong }."),
        ("BienBanGroup", "{ donBaoHanhId, bienBans }."),
        ("MaBienBan / DanhSachXuatKho", "Biên bản in / header xuất kho."),
    ],
)

# ========== 6 MAPPING ==========
add_heading_styled("6. Đối chiếu REST GET ↔ GraphQL", 1)
mapping = [
    ("GET /api/tinh-thanhs", "tinhThanhs(page,size,sort)"),
    ("GET /api/tinh-thanhs/{id}", "tinhThanh(id)"),
    ("GET /api/san-phams", "sanPhams(page,size,sort)"),
    ("GET /api/san-phams/{id}", "sanPham(id)"),
    ("GET /api/khach-hangs", "khachHangs(page,size,sort)"),
    ("GET /api/don-bao-hanhs", "donBaoHanhs(page,size,sort)"),
    ("GET /api/don-bao-hanhs/{id}", "donBaoHanh(id)"),
    ("GET /api/tiep-nhan", "tiepNhan(page,size)"),
    ("GET /api/phan-tich-san-pham", "donBaoHanhByTrangThaiPhanTich(page,size)"),
    ("GET /api/phan-tich-san-pham/{id}", "phanTichSanPhamByPhanLoaiId(id,page,size)"),
    ("GET /api/phan-tich-loi/{id}", "phanTichLoiByPhanTichSanPhamId(id,page,size)"),
    ("GET /api/chi-tiet-don-bao-hanhs/{id}", "chiTietDonBaoHanh(id,page,size)"),
    ("GET /api/.../by-don-bao-hanh/{id}", "phanLoaiChiTietByDonBaoHanh(donBaoHanhId,page,size)"),
    ("GET /api/ma-bien-bans", "maBienBans(...,page,size)"),
    ("GET /api/danh-sach-bien-ban/{id}", "bienBanByDonBaoHanhId(id,page,size)"),
    ("GET /api/tong-hop-caculate", "tongHopCaculate(page,size)"),
    ("GET /api/san-phams/list", "sanPhamList(page,size)"),
    ("GET /api/danh-sach-nhap-khos", "danhSachNhapKhos(page,size,sort)"),
    ("GET /api/chi-tiet-xuat-khos/{id}", "chiTietXuatKhos(id,page,size)"),
    ("GET /api/san-pham/get-all", "sanPhamGetAll(page,size)"),
    ("GET /api/tinh-toan-so-luong-loi/{id}", "tinhToanSoLuongLoi(id)"),
]
add_para("Các entity CRUD còn lại tương tự: list → *s(page,size,sort), detail → *(id).")
add_table(["REST GET", "GraphQL Query"], mapping)

# ========== 7 EXAMPLES ==========
add_heading_styled("7. Ví dụ truy vấn", 1)

add_para("7.1. Phân trang đơn bảo hành", bold=True)
add_para(
    "query {\n"
    "  donBaoHanhs(page: 1, size: 20, sort: \"maTiepNhan,asc\") {\n"
    "    content {\n"
    "      id maTiepNhan trangThai\n"
    "      khachHang { tenKhachHang }\n"
    "    }\n"
    "    pageInfo { page size totalElements totalPages hasNext }\n"
    "  }\n"
    "}"
)

add_para("7.2. Tiếp nhận + chuyển trang", bold=True)
add_para(
    "query($page: Int!, $size: Int!) {\n"
    "  tiepNhan(page: $page, size: $size) {\n"
    "    content { id maTiepNhan tenKhachHang trangThai tienDo }\n"
    "    pageInfo { page totalPages hasNext hasPrevious }\n"
    "  }\n"
    "}"
)

add_para("7.3. Chi tiết đơn (có phân trang dòng SP)", bold=True)
add_para(
    "query($id: Long!) {\n"
    "  chiTietDonBaoHanh(id: $id, page: 0, size: 50) {\n"
    "    content {\n"
    "      id slTiepNhan\n"
    "      sanPham { name sapCode }\n"
    "    }\n"
    "    pageInfo { totalElements }\n"
    "  }\n"
    "}"
)

# ========== 8 NOTES ==========
add_heading_styled("8. Lưu ý", 1)
notes = [
    "Breaking change so với v1.0: query list không còn trả [Type]! trực tiếp mà trả TypePage! (content + pageInfo).",
    "page bắt đầu từ 0; size mặc định 20, tối đa 500.",
    "sort chỉ áp dụng chắc chắn cho query entity/DB. Business list phân trang in-memory sau khi FullServices trả về.",
    "Business list lớn (tongHopCaculate, sanPhamGetAll…) vẫn load full rồi cắt trang — cần tối ưu DB sau nếu dữ liệu rất lớn.",
    "Mutation (ghi) chưa có trên GraphQL; vẫn dùng REST POST/PUT/DELETE.",
    "Playground: http://<host>:8086/playground.",
]
for i, n in enumerate(notes, 1):
    add_para(f"{i}. {n}")

footer = doc.add_paragraph()
footer.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = footer.add_run("— Hết tài liệu (v1.1) —")
set_run_font(r, size=10, bold=True, color=RGBColor(89, 89, 89))

doc.save(FILE)
print(f"Created: {FILE}")
