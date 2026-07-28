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
FILE_ALT = OUT / "API_GraphQL_DOI_TRA_v1.2.docx"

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
    "Phiên bản: 1.2 (phân trang + ví dụ FE TypeScript)  |  Endpoint: POST /graphql  |  Playground: /playground\n"
    "Query đọc dữ liệu (GET). File ví dụ TS: docs/graphql-api.examples.ts"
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

def add_code(text, size=9):
    """Đoạn code monospaced (Courier New)."""
    p = doc.add_paragraph()
    run = p.add_run(text)
    set_run_font(run, name="Courier New", size=size)
    p.paragraph_format.space_after = Pt(8)
    p.paragraph_format.space_before = Pt(2)
    return p


def add_example_block(title, gql_query, ts_code, json_result):
    add_para(title, bold=True, size=12)
    add_para("a) Câu query GraphQL", bold=True, size=10)
    add_code(gql_query)
    add_para("b) Code TypeScript trên FE (apollo-angular)", bold=True, size=10)
    add_code(ts_code)
    add_para("c) Kết quả trả về mẫu (JSON)", bold=True, size=10)
    add_code(json_result)


# ========== 7 FE SETUP ==========
add_heading_styled("7. Gọi GraphQL từ Frontend (TypeScript)", 1)
add_para(
    "Project dùng Angular 13 + apollo-angular. File ví dụ đầy đủ: docs/graphql-api.examples.ts. "
    "Cấu hình Apollo trỏ endpoint nội bộ app (không nhầm với GraphQL QMS ngoài)."
)
add_para("7.1. Cấu hình Apollo uri", bold=True)
add_code(
    "import { APOLLO_OPTIONS } from 'apollo-angular';\n"
    "import { HttpLink } from 'apollo-angular/http';\n"
    "import { InMemoryCache } from '@apollo/client/core';\n\n"
    "// Trong NgModule providers:\n"
    "{\n"
    "  provide: APOLLO_OPTIONS,\n"
    "  useFactory: (httpLink: HttpLink) => ({\n"
    "    cache: new InMemoryCache(),\n"
    "    link: httpLink.create({ uri: '/graphql' }), // hoặc http://localhost:8086/graphql\n"
    "  }),\n"
    "  deps: [HttpLink],\n"
    "}"
)
add_para("7.2. Kiểu phân trang dùng chung (TypeScript)", bold=True)
add_code(
    "export interface PageInfo {\n"
    "  page: number;\n"
    "  size: number;\n"
    "  totalElements: number;\n"
    "  totalPages: number;\n"
    "  hasNext: boolean;\n"
    "  hasPrevious: boolean;\n"
    "}\n\n"
    "export interface PageResult<T> {\n"
    "  content: T[];\n"
    "  pageInfo: PageInfo;\n"
    "}"
)

# ========== 8 EXAMPLES ==========
add_heading_styled("8. Ví dụ query + kết quả + code FE", 1)
add_para(
    "Mỗi ví dụ gồm: (a) GraphQL query, (b) TypeScript gọi Apollo, (c) JSON response mẫu. "
    "Const/query đầy đủ nằm trong docs/graphql-api.examples.ts."
)

add_example_block(
    "8.1. donBaoHanhs — danh sách đơn bảo hành (có phân trang)",
    "query DonBaoHanhs($page: Int = 0, $size: Int = 20, $sort: String = \"id,desc\") {\n"
    "  donBaoHanhs(page: $page, size: $size, sort: $sort) {\n"
    "    content {\n"
    "      id maTiepNhan ngayTiepNhan trangThai slTiepNhan\n"
    "      khachHang { id maKhachHang tenKhachHang }\n"
    "    }\n"
    "    pageInfo { page size totalElements totalPages hasNext hasPrevious }\n"
    "  }\n"
    "}",
    "import { Apollo, gql } from 'apollo-angular';\n"
    "import { map } from 'rxjs/operators';\n\n"
    "const DON_BAO_HANHS_QUERY = gql`\n"
    "  query DonBaoHanhs($page: Int = 0, $size: Int = 20, $sort: String = \"id,desc\") {\n"
    "    donBaoHanhs(page: $page, size: $size, sort: $sort) {\n"
    "      content { id maTiepNhan trangThai khachHang { tenKhachHang } }\n"
    "      pageInfo { page size totalElements totalPages hasNext hasPrevious }\n"
    "    }\n"
    "  }\n"
    "`;\n\n"
    "// Trong service/component:\n"
    "this.apollo.query({\n"
    "  query: DON_BAO_HANHS_QUERY,\n"
    "  variables: { page: 0, size: 20, sort: 'id,desc' },\n"
    "  fetchPolicy: 'network-only',\n"
    "}).pipe(map(res => res.data.donBaoHanhs))\n"
    "  .subscribe(page => {\n"
    "    console.log(page.content, page.pageInfo);\n"
    "  });",
    "{\n"
    "  \"data\": {\n"
    "    \"donBaoHanhs\": {\n"
    "      \"content\": [\n"
    "        {\n"
    "          \"id\": 101,\n"
    "          \"maTiepNhan\": \"TN-2026-0001\",\n"
    "          \"ngayTiepNhan\": \"2026-07-20\",\n"
    "          \"trangThai\": \"CHO_PHAN_TICH\",\n"
    "          \"slTiepNhan\": 12,\n"
    "          \"khachHang\": {\n"
    "            \"id\": 5,\n"
    "            \"maKhachHang\": \"KH001\",\n"
    "            \"tenKhachHang\": \"Công ty ABC\"\n"
    "          }\n"
    "        }\n"
    "      ],\n"
    "      \"pageInfo\": {\n"
    "        \"page\": 0,\n"
    "        \"size\": 20,\n"
    "        \"totalElements\": 135,\n"
    "        \"totalPages\": 7,\n"
    "        \"hasNext\": true,\n"
    "        \"hasPrevious\": false\n"
    "      }\n"
    "    }\n"
    "  }\n"
    "}",
)

add_example_block(
    "8.2. donBaoHanh — chi tiết 1 đơn theo id",
    "query DonBaoHanh($id: Long!) {\n"
    "  donBaoHanh(id: $id) {\n"
    "    id maTiepNhan ngayTiepNhan trangThai\n"
    "    nhanVienGiaoHang ghiChu slTiepNhan slDaPhanTich\n"
    "    khachHang { maKhachHang tenKhachHang diaChi }\n"
    "  }\n"
    "}",
    "const DON_BAO_HANH_BY_ID_QUERY = gql`\n"
    "  query DonBaoHanh($id: Long!) {\n"
    "    donBaoHanh(id: $id) {\n"
    "      id maTiepNhan trangThai\n"
    "      khachHang { maKhachHang tenKhachHang diaChi }\n"
    "    }\n"
    "  }\n"
    "`;\n\n"
    "this.apollo.query({\n"
    "  query: DON_BAO_HANH_BY_ID_QUERY,\n"
    "  variables: { id: 101 },\n"
    "}).subscribe(res => console.log(res.data.donBaoHanh));",
    "{\n"
    "  \"data\": {\n"
    "    \"donBaoHanh\": {\n"
    "      \"id\": 101,\n"
    "      \"maTiepNhan\": \"TN-2026-0001\",\n"
    "      \"ngayTiepNhan\": \"2026-07-20\",\n"
    "      \"trangThai\": \"CHO_PHAN_TICH\",\n"
    "      \"nhanVienGiaoHang\": \"Nguyễn Văn A\",\n"
    "      \"ghiChu\": null,\n"
    "      \"slTiepNhan\": 12,\n"
    "      \"slDaPhanTich\": 0,\n"
    "      \"khachHang\": {\n"
    "        \"maKhachHang\": \"KH001\",\n"
    "        \"tenKhachHang\": \"Công ty ABC\",\n"
    "        \"diaChi\": \"Hà Nội\"\n"
    "      }\n"
    "    }\n"
    "  }\n"
    "}",
)

add_example_block(
    "8.3. tiepNhan — danh sách tiếp nhận (view)",
    "query TiepNhan($page: Int = 0, $size: Int = 20) {\n"
    "  tiepNhan(page: $page, size: $size) {\n"
    "    content {\n"
    "      id maTiepNhan ngayTiepNhan trangThai\n"
    "      tenKhachHang maKhachHang tinhThanh\n"
    "      slTiepNhan tienDo nguoiTaoDon\n"
    "    }\n"
    "    pageInfo { page size totalElements totalPages hasNext hasPrevious }\n"
    "  }\n"
    "}",
    "const TIEP_NHAN_QUERY = gql`\n"
    "  query TiepNhan($page: Int = 0, $size: Int = 20) {\n"
    "    tiepNhan(page: $page, size: $size) {\n"
    "      content { id maTiepNhan tenKhachHang trangThai tienDo }\n"
    "      pageInfo { page totalPages hasNext hasPrevious }\n"
    "    }\n"
    "  }\n"
    "`;\n\n"
    "loadPage(page: number): void {\n"
    "  this.apollo.query({\n"
    "    query: TIEP_NHAN_QUERY,\n"
    "    variables: { page, size: 20 },\n"
    "    fetchPolicy: 'network-only',\n"
    "  }).subscribe(res => {\n"
    "    this.rows = res.data.tiepNhan.content;\n"
    "    this.pageInfo = res.data.tiepNhan.pageInfo;\n"
    "  });\n"
    "}",
    "{\n"
    "  \"data\": {\n"
    "    \"tiepNhan\": {\n"
    "      \"content\": [{\n"
    "        \"id\": 101,\n"
    "        \"maTiepNhan\": \"TN-2026-0001\",\n"
    "        \"ngayTiepNhan\": \"2026-07-20\",\n"
    "        \"trangThai\": \"DANG_TIEP_NHAN\",\n"
    "        \"tenKhachHang\": \"Công ty ABC\",\n"
    "        \"maKhachHang\": \"KH001\",\n"
    "        \"tinhThanh\": \"Hà Nội\",\n"
    "        \"slTiepNhan\": 12,\n"
    "        \"tienDo\": 40,\n"
    "        \"nguoiTaoDon\": \"nv.tiepnhan\"\n"
    "      }],\n"
    "      \"pageInfo\": {\n"
    "        \"page\": 0, \"size\": 20, \"totalElements\": 48,\n"
    "        \"totalPages\": 3, \"hasNext\": true, \"hasPrevious\": false\n"
    "      }\n"
    "    }\n"
    "  }\n"
    "}",
)

add_example_block(
    "8.4. chiTietDonBaoHanh — dòng sản phẩm theo đơn",
    "query ChiTietDonBaoHanh($id: Long!, $page: Int = 0, $size: Int = 50) {\n"
    "  chiTietDonBaoHanh(id: $id, page: $page, size: $size) {\n"
    "    content {\n"
    "      id slTiepNhan soLuongKhachHang slTon\n"
    "      sanPham { id name sapCode rdCode donVi }\n"
    "    }\n"
    "    pageInfo { page size totalElements totalPages hasNext }\n"
    "  }\n"
    "}",
    "const CHI_TIET_DON_BAO_HANH_QUERY = gql`\n"
    "  query ChiTietDonBaoHanh($id: Long!, $page: Int = 0, $size: Int = 50) {\n"
    "    chiTietDonBaoHanh(id: $id, page: $page, size: $size) {\n"
    "      content { id slTiepNhan sanPham { name sapCode } }\n"
    "      pageInfo { totalElements hasNext }\n"
    "    }\n"
    "  }\n"
    "`;\n\n"
    "this.apollo.query({\n"
    "  query: CHI_TIET_DON_BAO_HANH_QUERY,\n"
    "  variables: { id: 101, page: 0, size: 50 },\n"
    "}).subscribe(res => this.chiTiets = res.data.chiTietDonBaoHanh.content);",
    "{\n"
    "  \"data\": {\n"
    "    \"chiTietDonBaoHanh\": {\n"
    "      \"content\": [{\n"
    "        \"id\": 501,\n"
    "        \"slTiepNhan\": 5,\n"
    "        \"soLuongKhachHang\": 5,\n"
    "        \"slTon\": 2,\n"
    "        \"sanPham\": {\n"
    "          \"id\": 88,\n"
    "          \"name\": \"Đèn LED 9W\",\n"
    "          \"sapCode\": \"SAP-LED-9W\",\n"
    "          \"rdCode\": \"RD-LED-9W\",\n"
    "          \"donVi\": \"Cái\"\n"
    "        }\n"
    "      }],\n"
    "      \"pageInfo\": {\n"
    "        \"page\": 0, \"size\": 50, \"totalElements\": 3,\n"
    "        \"totalPages\": 1, \"hasNext\": false\n"
    "      }\n"
    "    }\n"
    "  }\n"
    "}",
)

add_example_block(
    "8.5. donBaoHanhByTrangThaiPhanTich — đơn chờ/đang phân tích",
    "query DonChoPhanTich($page: Int = 0, $size: Int = 20) {\n"
    "  donBaoHanhByTrangThaiPhanTich(page: $page, size: $size) {\n"
    "    content {\n"
    "      id maTiepNhan trangThai ngayTiepNhan\n"
    "      slTiepNhan slDaPhanTich\n"
    "      khachHang { tenKhachHang }\n"
    "    }\n"
    "    pageInfo { page size totalElements totalPages hasNext }\n"
    "  }\n"
    "}",
    "const DON_CHO_PHAN_TICH_QUERY = gql`\n"
    "  query DonChoPhanTich($page: Int = 0, $size: Int = 20) {\n"
    "    donBaoHanhByTrangThaiPhanTich(page: $page, size: $size) {\n"
    "      content { id maTiepNhan trangThai khachHang { tenKhachHang } }\n"
    "      pageInfo { page totalElements hasNext }\n"
    "    }\n"
    "  }\n"
    "`;\n\n"
    "this.apollo.watchQuery({\n"
    "  query: DON_CHO_PHAN_TICH_QUERY,\n"
    "  variables: { page: 0, size: 20 },\n"
    "}).valueChanges.subscribe(res => {\n"
    "  this.donList = res.data.donBaoHanhByTrangThaiPhanTich.content;\n"
    "});",
    "{\n"
    "  \"data\": {\n"
    "    \"donBaoHanhByTrangThaiPhanTich\": {\n"
    "      \"content\": [{\n"
    "        \"id\": 110,\n"
    "        \"maTiepNhan\": \"TN-2026-0015\",\n"
    "        \"trangThai\": \"CHO_PHAN_TICH\",\n"
    "        \"ngayTiepNhan\": \"2026-07-25\",\n"
    "        \"slTiepNhan\": 8,\n"
    "        \"slDaPhanTich\": 0,\n"
    "        \"khachHang\": { \"tenKhachHang\": \"Đại lý XYZ\" }\n"
    "      }],\n"
    "      \"pageInfo\": {\n"
    "        \"page\": 0, \"size\": 20, \"totalElements\": 12,\n"
    "        \"totalPages\": 1, \"hasNext\": false\n"
    "      }\n"
    "    }\n"
    "  }\n"
    "}",
)

add_example_block(
    "8.6. phanTichSanPhamByPhanLoaiId + phanTichLoiByPhanTichSanPhamId",
    "query PhanTichSpByPl($id: Long!, $page: Int = 0, $size: Int = 50) {\n"
    "  phanTichSanPhamByPhanLoaiId(id: $id, page: $page, size: $size) {\n"
    "    content {\n"
    "      id tenNhanVienPhanTich theLoaiPhanTich\n"
    "      lotNumber soLuong namSanXuat trangThai ngayKiemTra\n"
    "    }\n"
    "    pageInfo { page totalElements hasNext }\n"
    "  }\n"
    "}\n\n"
    "query PhanTichLoiByPtsp($id: Long!, $page: Int = 0, $size: Int = 50) {\n"
    "  phanTichLoiByPhanTichSanPhamId(id: $id, page: $page, size: $size) {\n"
    "    content {\n"
    "      id soLuong ghiChu\n"
    "      loi { id errCode tenLoi }\n"
    "    }\n"
    "    pageInfo { page totalElements hasNext }\n"
    "  }\n"
    "}",
    "loadPhanTich(plId: number, ptspId: number): void {\n"
    "  this.apollo.query({\n"
    "    query: PHAN_TICH_SP_BY_PL_QUERY,\n"
    "    variables: { id: plId, page: 0, size: 50 },\n"
    "  }).subscribe(r => this.ptsp = r.data.phanTichSanPhamByPhanLoaiId.content);\n\n"
    "  this.apollo.query({\n"
    "    query: PHAN_TICH_LOI_BY_PTSP_QUERY,\n"
    "    variables: { id: ptspId, page: 0, size: 50 },\n"
    "  }).subscribe(r => this.loiList = r.data.phanTichLoiByPhanTichSanPhamId.content);\n"
    "}",
    "{\n"
    "  \"data\": {\n"
    "    \"phanTichSanPhamByPhanLoaiId\": {\n"
    "      \"content\": [{\n"
    "        \"id\": 77,\n"
    "        \"tenNhanVienPhanTich\": \"Trần B\",\n"
    "        \"theLoaiPhanTich\": \"KyThuat\",\n"
    "        \"lotNumber\": \"LOT-240715-01\",\n"
    "        \"soLuong\": 2,\n"
    "        \"namSanXuat\": \"2024\",\n"
    "        \"trangThai\": \"DONE\",\n"
    "        \"ngayKiemTra\": \"2026-07-26T08:30:00+07:00\"\n"
    "      }],\n"
    "      \"pageInfo\": { \"page\": 0, \"totalElements\": 1, \"hasNext\": false }\n"
    "    }\n"
    "  }\n"
    "}\n\n"
    "{\n"
    "  \"data\": {\n"
    "    \"phanTichLoiByPhanTichSanPhamId\": {\n"
    "      \"content\": [{\n"
    "        \"id\": 301,\n"
    "        \"soLuong\": 2,\n"
    "        \"ghiChu\": \"Cháy driver\",\n"
    "        \"loi\": { \"id\": 12, \"errCode\": \"E012\", \"tenLoi\": \"Cháy mạch\" }\n"
    "      }],\n"
    "      \"pageInfo\": { \"page\": 0, \"totalElements\": 1, \"hasNext\": false }\n"
    "    }\n"
    "  }\n"
    "}",
)

add_example_block(
    "8.7. bienBanByDonBaoHanhIds — biên bản theo nhiều đơn",
    "query BienBanByIds($ids: [Long!]!, $page: Int = 0, $size: Int = 20) {\n"
    "  bienBanByDonBaoHanhIds(ids: $ids, page: $page, size: $size) {\n"
    "    content {\n"
    "      donBaoHanhId\n"
    "      bienBans { id maBienBan loaiBienBan soLanIn }\n"
    "    }\n"
    "    pageInfo { page totalElements hasNext }\n"
    "  }\n"
    "}",
    "const BIEN_BAN_BY_IDS_QUERY = gql`\n"
    "  query BienBanByIds($ids: [Long!]!, $page: Int = 0, $size: Int = 20) {\n"
    "    bienBanByDonBaoHanhIds(ids: $ids, page: $page, size: $size) {\n"
    "      content {\n"
    "        donBaoHanhId\n"
    "        bienBans { id maBienBan loaiBienBan soLanIn }\n"
    "      }\n"
    "      pageInfo { page totalElements hasNext }\n"
    "    }\n"
    "  }\n"
    "`;\n\n"
    "this.apollo.query({\n"
    "  query: BIEN_BAN_BY_IDS_QUERY,\n"
    "  variables: { ids: [101, 102], page: 0, size: 20 },\n"
    "}).subscribe(res => this.groups = res.data.bienBanByDonBaoHanhIds.content);",
    "{\n"
    "  \"data\": {\n"
    "    \"bienBanByDonBaoHanhIds\": {\n"
    "      \"content\": [{\n"
    "        \"donBaoHanhId\": 101,\n"
    "        \"bienBans\": [\n"
    "          { \"id\": 1, \"maBienBan\": \"BB-TN-101\", \"loaiBienBan\": \"TIEP_NHAN\", \"soLanIn\": 1 },\n"
    "          { \"id\": 2, \"maBienBan\": \"BB-KN-101\", \"loaiBienBan\": \"KIEM_NGHIEM\", \"soLanIn\": 2 }\n"
    "        ]\n"
    "      }],\n"
    "      \"pageInfo\": { \"page\": 0, \"totalElements\": 1, \"hasNext\": false }\n"
    "    }\n"
    "  }\n"
    "}",
)

add_example_block(
    "8.8. tinhToanSoLuongLoi — đếm lỗi (không phân trang)",
    "query TinhToanSoLuongLoi($id: Long!) {\n"
    "  tinhToanSoLuongLoi(id: $id) {\n"
    "    loiKyThuat\n"
    "    loiLinhDong\n"
    "  }\n"
    "}",
    "const TINH_TOAN_SO_LUONG_LOI_QUERY = gql`\n"
    "  query TinhToanSoLuongLoi($id: Long!) {\n"
    "    tinhToanSoLuongLoi(id: $id) { loiKyThuat loiLinhDong }\n"
    "  }\n"
    "`;\n\n"
    "this.apollo.query({\n"
    "  query: TINH_TOAN_SO_LUONG_LOI_QUERY,\n"
    "  variables: { id: 501 },\n"
    "}).subscribe(res => {\n"
    "  this.loiKyThuat = res.data.tinhToanSoLuongLoi.loiKyThuat;\n"
    "  this.loiLinhDong = res.data.tinhToanSoLuongLoi.loiLinhDong;\n"
    "});",
    "{\n"
    "  \"data\": {\n"
    "    \"tinhToanSoLuongLoi\": {\n"
    "      \"loiKyThuat\": 5,\n"
    "      \"loiLinhDong\": 2\n"
    "    }\n"
    "  }\n"
    "}",
)

add_example_block(
    "8.9. danhSachNhapKhos + sanPhamGetAll (xuất kho / tổng hợp)",
    "query DanhSachNhapKhos($page: Int = 0, $size: Int = 20, $sort: String = \"id,desc\") {\n"
    "  danhSachNhapKhos(page: $page, size: $size, sort: $sort) {\n"
    "    content { id month year user timeCreate numberOfUpdate }\n"
    "    pageInfo { page totalElements hasNext }\n"
    "  }\n"
    "}\n\n"
    "query SanPhamGetAll($page: Int = 0, $size: Int = 50) {\n"
    "  sanPhamGetAll(page: $page, size: $size) {\n"
    "    content {\n"
    "      spId tenSanPham maSanPham nganh\n"
    "      tongDoiTra tongLoiKyThuat tongLoiLinhDong\n"
    "      tiLeDoiTra tiLePPMDoiTra\n"
    "    }\n"
    "    pageInfo { page totalElements totalPages hasNext }\n"
    "  }\n"
    "}",
    "this.apollo.query({\n"
    "  query: DANH_SACH_NHAP_KHOS_QUERY,\n"
    "  variables: { page: 0, size: 20, sort: 'id,desc' },\n"
    "}).subscribe(r => this.headers = r.data.danhSachNhapKhos.content);\n\n"
    "this.apollo.query({\n"
    "  query: SAN_PHAM_GET_ALL_QUERY,\n"
    "  variables: { page: 0, size: 50 },\n"
    "}).subscribe(r => this.tongHop = r.data.sanPhamGetAll.content);",
    "{\n"
    "  \"data\": {\n"
    "    \"danhSachNhapKhos\": {\n"
    "      \"content\": [{\n"
    "        \"id\": 3, \"month\": \"07\", \"year\": \"2026\",\n"
    "        \"user\": \"admin\", \"timeCreate\": \"2026-07-01\",\n"
    "        \"numberOfUpdate\": 2\n"
    "      }],\n"
    "      \"pageInfo\": { \"page\": 0, \"totalElements\": 5, \"hasNext\": false }\n"
    "    }\n"
    "  }\n"
    "}\n\n"
    "{\n"
    "  \"data\": {\n"
    "    \"sanPhamGetAll\": {\n"
    "      \"content\": [{\n"
    "        \"spId\": 88,\n"
    "        \"tenSanPham\": \"Đèn LED 9W\",\n"
    "        \"maSanPham\": \"SAP-LED-9W\",\n"
    "        \"nganh\": \"Chiếu sáng\",\n"
    "        \"tongDoiTra\": 15,\n"
    "        \"tongLoiKyThuat\": 10,\n"
    "        \"tongLoiLinhDong\": 5,\n"
    "        \"tiLeDoiTra\": 2,\n"
    "        \"tiLePPMDoiTra\": 120\n"
    "      }],\n"
    "      \"pageInfo\": {\n"
    "        \"page\": 0, \"totalElements\": 200,\n"
    "        \"totalPages\": 4, \"hasNext\": true\n"
    "      }\n"
    "    }\n"
    "  }\n"
    "}",
)

add_para("8.10. Mẫu service Angular tổng hợp", bold=True, size=12)
add_code(
    "import { Injectable } from '@angular/core';\n"
    "import { Apollo } from 'apollo-angular';\n"
    "import { Observable } from 'rxjs';\n"
    "import { map } from 'rxjs/operators';\n"
    "import {\n"
    "  DON_BAO_HANHS_QUERY,\n"
    "  DonBaoHanhsResponse,\n"
    "  PageResult,\n"
    "  DonBaoHanhItem,\n"
    "} from './graphql-api.examples'; // copy từ docs/\n\n"
    "@Injectable({ providedIn: 'root' })\n"
    "export class DoiTraGraphqlService {\n"
    "  constructor(private apollo: Apollo) {}\n\n"
    "  getDonBaoHanhs(page = 0, size = 20, sort = 'id,desc'): Observable<PageResult<DonBaoHanhItem>> {\n"
    "    return this.apollo\n"
    "      .query<DonBaoHanhsResponse>({\n"
    "        query: DON_BAO_HANHS_QUERY,\n"
    "        variables: { page, size, sort },\n"
    "        fetchPolicy: 'network-only',\n"
    "      })\n"
    "      .pipe(map(res => res.data!.donBaoHanhs));\n"
    "  }\n"
    "}"
)

# ========== 9 NOTES ==========
add_heading_styled("9. Lưu ý", 1)
notes = [
    "File TypeScript ví dụ: docs/graphql-api.examples.ts — copy vào app/shared hoặc entity service khi tích hợp FE.",
    "Breaking change so với v1.0: query list trả TypePage! (content + pageInfo), không còn mảng thuần.",
    "page bắt đầu từ 0; size mặc định 20, tối đa 500.",
    "sort chỉ chắc chắn với query entity/DB; business list phân trang in-memory.",
    "Apollo uri nội bộ: '/graphql' (cùng host app). Không dùng nhầm http://192.168.68.61:8081/graphql (QMS).",
    "Mutation (ghi) chưa có trên GraphQL; vẫn dùng REST POST/PUT/DELETE.",
    "Playground thử query: http://<host>:8086/playground.",
]
for i, n in enumerate(notes, 1):
    add_para(f"{i}. {n}")

footer = doc.add_paragraph()
footer.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = footer.add_run("— Hết tài liệu (v1.2) —")
set_run_font(r, size=10, bold=True, color=RGBColor(89, 89, 89))

try:
    doc.save(FILE)
    print(f"Created: {FILE}")
except PermissionError:
    doc.save(FILE_ALT)
    print(f"File đang bị khóa, đã lưu bản mới: {FILE_ALT}")
    print(f"Hãy đóng Word rồi đổi tên/ghi đè {FILE.name} nếu cần.")

