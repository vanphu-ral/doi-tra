package com.mycompany.myapp.graphql;

import com.mycompany.myapp.domain.ChiTietSanPhamTiepNhan;
import com.mycompany.myapp.domain.ChiTietXuatKhoResponse;
import com.mycompany.myapp.domain.ChungLoai;
import com.mycompany.myapp.domain.DanhSachTinhTrang;
import com.mycompany.myapp.domain.DanhSachXuatKho;
import com.mycompany.myapp.domain.DonBaoHanh;
import com.mycompany.myapp.domain.DonBaoHanhResponse;
import com.mycompany.myapp.domain.KhachHang;
import com.mycompany.myapp.domain.Kho;
import com.mycompany.myapp.domain.Loi;
import com.mycompany.myapp.domain.MaBienBan;
import com.mycompany.myapp.domain.Nganh;
import com.mycompany.myapp.domain.NhomKhachHang;
import com.mycompany.myapp.domain.NhomLoi;
import com.mycompany.myapp.domain.NhomSanPham;
import com.mycompany.myapp.domain.PhanLoaiChiTietTiepNhan;
import com.mycompany.myapp.domain.PhanTichLoi;
import com.mycompany.myapp.domain.PhanTichSanPham;
import com.mycompany.myapp.domain.SanPham;
import com.mycompany.myapp.domain.SanPhamResponse;
import com.mycompany.myapp.domain.TinhThanh;
import com.mycompany.myapp.domain.TongHopNewResponse;
import com.mycompany.myapp.domain.TongHopResponse;
import java.util.List;

/**
 * Mỗi GraphQL *Page type = 1 class, getContent() typed cụ thể
 * (tránh SchemaClassScannerError: Object vs Entity).
 */
public final class GraphQLPages {

    private GraphQLPages() {}

    public static class TinhThanhPage extends PagePayload<TinhThanh> {

        @Override
        public List<TinhThanh> getContent() {
            return super.getContent();
        }
    }

    public static class NhomSanPhamPage extends PagePayload<NhomSanPham> {

        @Override
        public List<NhomSanPham> getContent() {
            return super.getContent();
        }
    }

    public static class SanPhamPage extends PagePayload<SanPham> {

        @Override
        public List<SanPham> getContent() {
            return super.getContent();
        }
    }

    public static class KhachHangPage extends PagePayload<KhachHang> {

        @Override
        public List<KhachHang> getContent() {
            return super.getContent();
        }
    }

    public static class NhomKhachHangPage extends PagePayload<NhomKhachHang> {

        @Override
        public List<NhomKhachHang> getContent() {
            return super.getContent();
        }
    }

    public static class DonBaoHanhPage extends PagePayload<DonBaoHanh> {

        @Override
        public List<DonBaoHanh> getContent() {
            return super.getContent();
        }
    }

    public static class ChiTietSanPhamTiepNhanPage extends PagePayload<ChiTietSanPhamTiepNhan> {

        @Override
        public List<ChiTietSanPhamTiepNhan> getContent() {
            return super.getContent();
        }
    }

    public static class PhanLoaiChiTietTiepNhanPage extends PagePayload<PhanLoaiChiTietTiepNhan> {

        @Override
        public List<PhanLoaiChiTietTiepNhan> getContent() {
            return super.getContent();
        }
    }

    public static class DanhSachTinhTrangPage extends PagePayload<DanhSachTinhTrang> {

        @Override
        public List<DanhSachTinhTrang> getContent() {
            return super.getContent();
        }
    }

    public static class PhanTichSanPhamPage extends PagePayload<PhanTichSanPham> {

        @Override
        public List<PhanTichSanPham> getContent() {
            return super.getContent();
        }
    }

    public static class PhanTichLoiPage extends PagePayload<PhanTichLoi> {

        @Override
        public List<PhanTichLoi> getContent() {
            return super.getContent();
        }
    }

    public static class LoiPage extends PagePayload<Loi> {

        @Override
        public List<Loi> getContent() {
            return super.getContent();
        }
    }

    public static class NhomLoiPage extends PagePayload<NhomLoi> {

        @Override
        public List<NhomLoi> getContent() {
            return super.getContent();
        }
    }

    public static class KhoPage extends PagePayload<Kho> {

        @Override
        public List<Kho> getContent() {
            return super.getContent();
        }
    }

    public static class ChungLoaiPage extends PagePayload<ChungLoai> {

        @Override
        public List<ChungLoai> getContent() {
            return super.getContent();
        }
    }

    public static class NganhPage extends PagePayload<Nganh> {

        @Override
        public List<Nganh> getContent() {
            return super.getContent();
        }
    }

    public static class MaBienBanPage extends PagePayload<MaBienBan> {

        @Override
        public List<MaBienBan> getContent() {
            return super.getContent();
        }
    }

    public static class DonBaoHanhViewPage extends PagePayload<DonBaoHanhResponse> {

        @Override
        public List<DonBaoHanhResponse> getContent() {
            return super.getContent();
        }
    }

    public static class TongHopViewPage extends PagePayload<TongHopResponse> {

        @Override
        public List<TongHopResponse> getContent() {
            return super.getContent();
        }
    }

    public static class SanPhamViewPage extends PagePayload<SanPhamResponse> {

        @Override
        public List<SanPhamResponse> getContent() {
            return super.getContent();
        }
    }

    public static class DanhSachXuatKhoPage extends PagePayload<DanhSachXuatKho> {

        @Override
        public List<DanhSachXuatKho> getContent() {
            return super.getContent();
        }
    }

    public static class ChiTietXuatKhoViewPage extends PagePayload<ChiTietXuatKhoResponse> {

        @Override
        public List<ChiTietXuatKhoResponse> getContent() {
            return super.getContent();
        }
    }

    public static class TongHopNewViewPage extends PagePayload<TongHopNewResponse> {

        @Override
        public List<TongHopNewResponse> getContent() {
            return super.getContent();
        }
    }

    public static class BienBanGroupPage extends PagePayload<BienBanGroup> {

        @Override
        public List<BienBanGroup> getContent() {
            return super.getContent();
        }
    }
}
