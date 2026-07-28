/**
 * Ví dụ gọi GraphQL API DOI_TRA từ Frontend (Angular + apollo-angular).
 * Endpoint nội bộ: POST /graphql (cùng origin app, port 8086).
 *
 * Cách dùng:
 *   1. Import query/const từ file này (hoặc copy vào service tương ứng).
 *   2. Inject Apollo và gọi apollo.query / apollo.watchQuery.
 *
 * File này phục vụ tài liệu docs/API_GraphQL_DOI_TRA.docx — không bắt buộc import vào app.
 */
import { gql, ApolloQueryResult } from 'apollo-angular';
import { DocumentNode } from 'graphql';

// =============================================================================
// 0. Kiểu phân trang dùng chung
// =============================================================================

export interface PageInfo {
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface PageResult<T> {
  content: T[];
  pageInfo: PageInfo;
}

export interface PageArgs {
  page?: number;
  size?: number;
  sort?: string;
}

// =============================================================================
// 1. donBaoHanhs — danh sách đơn bảo hành (có phân trang)
// =============================================================================

export const DON_BAO_HANHS_QUERY: DocumentNode = gql`
  query DonBaoHanhs($page: Int = 0, $size: Int = 20, $sort: String = "id,desc") {
    donBaoHanhs(page: $page, size: $size, sort: $sort) {
      content {
        id
        maTiepNhan
        ngayTiepNhan
        trangThai
        slTiepNhan
        nguoiTaoDon
        khachHang {
          id
          maKhachHang
          tenKhachHang
        }
      }
      pageInfo {
        page
        size
        totalElements
        totalPages
        hasNext
        hasPrevious
      }
    }
  }
`;

export interface DonBaoHanhItem {
  id: number;
  maTiepNhan: string;
  ngayTiepNhan?: string;
  trangThai?: string;
  slTiepNhan?: number;
  nguoiTaoDon?: string;
  khachHang?: {
    id: number;
    maKhachHang?: string;
    tenKhachHang?: string;
  };
}

export interface DonBaoHanhsResponse {
  donBaoHanhs: PageResult<DonBaoHanhItem>;
}

/**
 * Ví dụ gọi trong component/service:
 *
 * constructor(private apollo: Apollo) {}
 *
 * loadDonBaoHanhs(page = 0, size = 20): void {
 *   this.apollo
 *     .query<DonBaoHanhsResponse>({
 *       query: DON_BAO_HANHS_QUERY,
 *       variables: { page, size, sort: 'id,desc' },
 *       fetchPolicy: 'network-only',
 *     })
 *     .subscribe((res: ApolloQueryResult<DonBaoHanhsResponse>) => {
 *       const pageData = res.data.donBaoHanhs;
 *       console.log(pageData.content, pageData.pageInfo);
 *     });
 * }
 */

/** Ví dụ JSON trả về (rút gọn) */
export const DON_BAO_HANHS_SAMPLE_RESULT = {
  data: {
    donBaoHanhs: {
      content: [
        {
          id: 101,
          maTiepNhan: 'TN-2026-0001',
          ngayTiepNhan: '2026-07-20',
          trangThai: 'CHO_PHAN_TICH',
          slTiepNhan: 12,
          nguoiTaoDon: 'nv.tiepnhan',
          khachHang: {
            id: 5,
            maKhachHang: 'KH001',
            tenKhachHang: 'Công ty ABC',
          },
        },
      ],
      pageInfo: {
        page: 0,
        size: 20,
        totalElements: 135,
        totalPages: 7,
        hasNext: true,
        hasPrevious: false,
      },
    },
  },
};

// =============================================================================
// 2. donBaoHanh — chi tiết 1 đơn theo id
// =============================================================================

export const DON_BAO_HANH_BY_ID_QUERY = gql`
  query DonBaoHanh($id: Long!) {
    donBaoHanh(id: $id) {
      id
      maTiepNhan
      ngayTiepNhan
      trangThai
      nhanVienGiaoHang
      ghiChu
      slTiepNhan
      slDaPhanTich
      khachHang {
        maKhachHang
        tenKhachHang
        diaChi
      }
    }
  }
`;

export const DON_BAO_HANH_BY_ID_SAMPLE_RESULT = {
  data: {
    donBaoHanh: {
      id: 101,
      maTiepNhan: 'TN-2026-0001',
      ngayTiepNhan: '2026-07-20',
      trangThai: 'CHO_PHAN_TICH',
      nhanVienGiaoHang: 'Nguyễn Văn A',
      ghiChu: null,
      slTiepNhan: 12,
      slDaPhanTich: 0,
      khachHang: {
        maKhachHang: 'KH001',
        tenKhachHang: 'Công ty ABC',
        diaChi: 'Hà Nội',
      },
    },
  },
};

// =============================================================================
// 3. tiepNhan — màn hình danh sách tiếp nhận (view)
// =============================================================================

export const TIEP_NHAN_QUERY = gql`
  query TiepNhan($page: Int = 0, $size: Int = 20) {
    tiepNhan(page: $page, size: $size) {
      content {
        id
        maTiepNhan
        ngayTiepNhan
        trangThai
        tenKhachHang
        maKhachHang
        tinhThanh
        nhomKhachHang
        slTiepNhan
        tienDo
        nguoiTaoDon
      }
      pageInfo {
        page
        size
        totalElements
        totalPages
        hasNext
        hasPrevious
      }
    }
  }
`;

export const TIEP_NHAN_SAMPLE_RESULT = {
  data: {
    tiepNhan: {
      content: [
        {
          id: 101,
          maTiepNhan: 'TN-2026-0001',
          ngayTiepNhan: '2026-07-20',
          trangThai: 'DANG_TIEP_NHAN',
          tenKhachHang: 'Công ty ABC',
          maKhachHang: 'KH001',
          tinhThanh: 'Hà Nội',
          nhomKhachHang: 'Đại lý',
          slTiepNhan: 12,
          tienDo: 40,
          nguoiTaoDon: 'nv.tiepnhan',
        },
      ],
      pageInfo: {
        page: 0,
        size: 20,
        totalElements: 48,
        totalPages: 3,
        hasNext: true,
        hasPrevious: false,
      },
    },
  },
};

// =============================================================================
// 4. chiTietDonBaoHanh — dòng SP theo đơn
// =============================================================================

export const CHI_TIET_DON_BAO_HANH_QUERY = gql`
  query ChiTietDonBaoHanh($id: Long!, $page: Int = 0, $size: Int = 50) {
    chiTietDonBaoHanh(id: $id, page: $page, size: $size) {
      content {
        id
        slTiepNhan
        soLuongKhachHang
        slTon
        tinhTrangBaoHanh
        sanPham {
          id
          name
          sapCode
          rdCode
          donVi
        }
      }
      pageInfo {
        page
        size
        totalElements
        totalPages
        hasNext
        hasPrevious
      }
    }
  }
`;

export const CHI_TIET_DON_SAMPLE_RESULT = {
  data: {
    chiTietDonBaoHanh: {
      content: [
        {
          id: 501,
          slTiepNhan: 5,
          soLuongKhachHang: 5,
          slTon: 2,
          tinhTrangBaoHanh: 'Trong BH',
          sanPham: {
            id: 88,
            name: 'Đèn LED 9W',
            sapCode: 'SAP-LED-9W',
            rdCode: 'RD-LED-9W',
            donVi: 'Cái',
          },
        },
      ],
      pageInfo: {
        page: 0,
        size: 50,
        totalElements: 3,
        totalPages: 1,
        hasNext: false,
        hasPrevious: false,
      },
    },
  },
};

// =============================================================================
// 5. phanLoaiChiTietByDonBaoHanh
// =============================================================================

export const PHAN_LOAI_BY_DON_QUERY = gql`
  query PhanLoaiByDon($donBaoHanhId: Long!, $page: Int = 0, $size: Int = 50) {
    phanLoaiChiTietByDonBaoHanh(donBaoHanhId: $donBaoHanhId, page: $page, size: $size) {
      content {
        id
        soLuong
        danhSachTinhTrang {
          id
          tenTinhTrangPhanLoai
        }
        chiTietSanPhamTiepNhan {
          id
          sanPham {
            name
            sapCode
          }
        }
      }
      pageInfo {
        page
        totalElements
        totalPages
        hasNext
      }
    }
  }
`;

export const PHAN_LOAI_SAMPLE_RESULT = {
  data: {
    phanLoaiChiTietByDonBaoHanh: {
      content: [
        {
          id: 9001,
          soLuong: 3,
          danhSachTinhTrang: { id: 1, tenTinhTrangPhanLoai: 'Lỗi kỹ thuật' },
          chiTietSanPhamTiepNhan: {
            id: 501,
            sanPham: { name: 'Đèn LED 9W', sapCode: 'SAP-LED-9W' },
          },
        },
      ],
      pageInfo: { page: 0, totalElements: 6, totalPages: 1, hasNext: false },
    },
  },
};

// =============================================================================
// 6. donBaoHanhByTrangThaiPhanTich — màn phân tích
// =============================================================================

export const DON_CHO_PHAN_TICH_QUERY = gql`
  query DonChoPhanTich($page: Int = 0, $size: Int = 20) {
    donBaoHanhByTrangThaiPhanTich(page: $page, size: $size) {
      content {
        id
        maTiepNhan
        trangThai
        ngayTiepNhan
        slTiepNhan
        slDaPhanTich
        khachHang {
          tenKhachHang
        }
      }
      pageInfo {
        page
        size
        totalElements
        totalPages
        hasNext
      }
    }
  }
`;

export const DON_CHO_PHAN_TICH_SAMPLE_RESULT = {
  data: {
    donBaoHanhByTrangThaiPhanTich: {
      content: [
        {
          id: 110,
          maTiepNhan: 'TN-2026-0015',
          trangThai: 'CHO_PHAN_TICH',
          ngayTiepNhan: '2026-07-25',
          slTiepNhan: 8,
          slDaPhanTich: 0,
          khachHang: { tenKhachHang: 'Đại lý XYZ' },
        },
      ],
      pageInfo: {
        page: 0,
        size: 20,
        totalElements: 12,
        totalPages: 1,
        hasNext: false,
      },
    },
  },
};

// =============================================================================
// 7. phanTichSanPhamByPhanLoaiId + phanTichLoiByPhanTichSanPhamId
// =============================================================================

export const PHAN_TICH_SP_BY_PL_QUERY = gql`
  query PhanTichSpByPl($id: Long!, $page: Int = 0, $size: Int = 50) {
    phanTichSanPhamByPhanLoaiId(id: $id, page: $page, size: $size) {
      content {
        id
        tenNhanVienPhanTich
        theLoaiPhanTich
        lotNumber
        soLuong
        namSanXuat
        trangThai
        ngayKiemTra
      }
      pageInfo {
        page
        totalElements
        hasNext
      }
    }
  }
`;

export const PHAN_TICH_LOI_BY_PTSP_QUERY = gql`
  query PhanTichLoiByPtsp($id: Long!, $page: Int = 0, $size: Int = 50) {
    phanTichLoiByPhanTichSanPhamId(id: $id, page: $page, size: $size) {
      content {
        id
        soLuong
        ghiChu
        username
        loi {
          id
          errCode
          tenLoi
        }
      }
      pageInfo {
        page
        totalElements
        hasNext
      }
    }
  }
`;

export const PHAN_TICH_SP_SAMPLE_RESULT = {
  data: {
    phanTichSanPhamByPhanLoaiId: {
      content: [
        {
          id: 77,
          tenNhanVienPhanTich: 'Trần B',
          theLoaiPhanTich: 'KyThuat',
          lotNumber: 'LOT-240715-01',
          soLuong: 2,
          namSanXuat: '2024',
          trangThai: 'DONE',
          ngayKiemTra: '2026-07-26T08:30:00+07:00',
        },
      ],
      pageInfo: { page: 0, totalElements: 1, hasNext: false },
    },
  },
};

export const PHAN_TICH_LOI_SAMPLE_RESULT = {
  data: {
    phanTichLoiByPhanTichSanPhamId: {
      content: [
        {
          id: 301,
          soLuong: 2,
          ghiChu: 'Cháy driver',
          username: 'analyst01',
          loi: { id: 12, errCode: 'E012', tenLoi: 'Cháy mạch' },
        },
      ],
      pageInfo: { page: 0, totalElements: 1, hasNext: false },
    },
  },
};

// =============================================================================
// 8. danhSachLoiHoatDong
// =============================================================================

export const LOI_HOAT_DONG_QUERY = gql`
  query LoiHoatDong($page: Int = 0, $size: Int = 100) {
    danhSachLoiHoatDong(page: $page, size: $size) {
      content {
        id
        errCode
        tenLoi
        trangThai
        nhomLoi {
          maNhomLoi
          tenNhomLoi
        }
      }
      pageInfo {
        page
        totalElements
        totalPages
      }
    }
  }
`;

export const LOI_HOAT_DONG_SAMPLE_RESULT = {
  data: {
    danhSachLoiHoatDong: {
      content: [
        {
          id: 12,
          errCode: 'E012',
          tenLoi: 'Cháy mạch',
          trangThai: 'active',
          nhomLoi: { maNhomLoi: 'NL01', tenNhomLoi: 'Lỗi điện' },
        },
      ],
      pageInfo: { page: 0, totalElements: 39, totalPages: 1 },
    },
  },
};

// =============================================================================
// 9. Biên bản
// =============================================================================

export const BIEN_BAN_BY_DON_QUERY = gql`
  query BienBanByDon($id: Long!, $page: Int = 0, $size: Int = 20) {
    bienBanByDonBaoHanhId(id: $id, page: $page, size: $size) {
      content {
        id
        maBienBan
        loaiBienBan
        maKho
        soLanIn
        createdAt
      }
      pageInfo {
        page
        totalElements
        hasNext
      }
    }
  }
`;

export const BIEN_BAN_BY_IDS_QUERY = gql`
  query BienBanByIds($ids: [Long!]!, $page: Int = 0, $size: Int = 20) {
    bienBanByDonBaoHanhIds(ids: $ids, page: $page, size: $size) {
      content {
        donBaoHanhId
        bienBans {
          id
          maBienBan
          loaiBienBan
          soLanIn
        }
      }
      pageInfo {
        page
        totalElements
        hasNext
      }
    }
  }
`;

export const BIEN_BAN_BY_IDS_SAMPLE_RESULT = {
  data: {
    bienBanByDonBaoHanhIds: {
      content: [
        {
          donBaoHanhId: 101,
          bienBans: [
            { id: 1, maBienBan: 'BB-TN-101', loaiBienBan: 'TIEP_NHAN', soLanIn: 1 },
            { id: 2, maBienBan: 'BB-KN-101', loaiBienBan: 'KIEM_NGHIEM', soLanIn: 2 },
          ],
        },
      ],
      pageInfo: { page: 0, totalElements: 1, hasNext: false },
    },
  },
};

// =============================================================================
// 10. tongHopCaculate / sanPhamList / danhSachNhapKhos / tinhToanSoLuongLoi
// =============================================================================

export const TONG_HOP_CACULATE_QUERY = gql`
  query TongHopCaculate($page: Int = 0, $size: Int = 50) {
    tongHopCaculate(page: $page, size: $size) {
      content {
        donBaoHanhId
        maTiepNhan
        tenSanPham
        tenKhachHang
        tenTinhTrangPhanLoai
        soLuongTheoTinhTrang
        tenLoi
        soLuongTheoTungLoi
        lotNumber
      }
      pageInfo {
        page
        size
        totalElements
        totalPages
        hasNext
      }
    }
  }
`;

export const SAN_PHAM_LIST_QUERY = gql`
  query SanPhamList($page: Int = 0, $size: Int = 50) {
    sanPhamList(page: $page, size: $size) {
      content {
        id
        tenSanPham
        sapCode
        rdCode
        tenNhomSanPham
        tenChungLoai
        tenNganh
        tenKho
      }
      pageInfo {
        page
        totalElements
        totalPages
        hasNext
      }
    }
  }
`;

export const DANH_SACH_NHAP_KHOS_QUERY = gql`
  query DanhSachNhapKhos($page: Int = 0, $size: Int = 20, $sort: String = "id,desc") {
    danhSachNhapKhos(page: $page, size: $size, sort: $sort) {
      content {
        id
        month
        year
        user
        timeCreate
        numberOfUpdate
      }
      pageInfo {
        page
        totalElements
        hasNext
      }
    }
  }
`;

export const TINH_TOAN_SO_LUONG_LOI_QUERY = gql`
  query TinhToanSoLuongLoi($id: Long!) {
    tinhToanSoLuongLoi(id: $id) {
      loiKyThuat
      loiLinhDong
    }
  }
`;

export const TINH_TOAN_LOI_SAMPLE_RESULT = {
  data: {
    tinhToanSoLuongLoi: {
      loiKyThuat: 5,
      loiLinhDong: 2,
    },
  },
};

export const SAN_PHAM_GET_ALL_QUERY = gql`
  query SanPhamGetAll($page: Int = 0, $size: Int = 50) {
    sanPhamGetAll(page: $page, size: $size) {
      content {
        spId
        tenSanPham
        maSanPham
        nganh
        nhomSanPham
        chungLoai
        tongDoiTra
        tongLoiKyThuat
        tongLoiLinhDong
        tiLeDoiTra
        tiLePPMDoiTra
      }
      pageInfo {
        page
        totalElements
        totalPages
        hasNext
      }
    }
  }
`;

// =============================================================================
// 11. Helper gọi Apollo (mẫu service)
// =============================================================================

/**
 * Ví dụ DoiTraGraphqlService (Angular):
 *
 * import { Injectable } from '@angular/core';
 * import { Apollo } from 'apollo-angular';
 * import { Observable } from 'rxjs';
 * import { map } from 'rxjs/operators';
 * import { DON_BAO_HANHS_QUERY, DonBaoHanhsResponse, PageResult, DonBaoHanhItem } from './graphql-api.examples';
 *
 * @Injectable({ providedIn: 'root' })
 * export class DoiTraGraphqlService {
 *   constructor(private apollo: Apollo) {}
 *
 *   getDonBaoHanhs(page = 0, size = 20, sort = 'id,desc'): Observable<PageResult<DonBaoHanhItem>> {
 *     return this.apollo
 *       .query<DonBaoHanhsResponse>({
 *         query: DON_BAO_HANHS_QUERY,
 *         variables: { page, size, sort },
 *         fetchPolicy: 'network-only',
 *       })
 *       .pipe(map(res => res.data!.donBaoHanhs));
 *   }
 * }
 *
 * Cấu hình Apollo uri nội bộ (thay QMS ngoài nếu cần):
 *   link: httpLink.create({ uri: '/graphql' })
 *   // hoặc 'http://localhost:8086/graphql'
 */
