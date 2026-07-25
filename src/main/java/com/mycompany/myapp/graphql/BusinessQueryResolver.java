package com.mycompany.myapp.graphql;

import com.mycompany.myapp.domain.ChiTietSanPhamTiepNhan;
import com.mycompany.myapp.domain.ChiTietXuatKhoResponse;
import com.mycompany.myapp.domain.DanhSachXuatKho;
import com.mycompany.myapp.domain.DonBaoHanh;
import com.mycompany.myapp.domain.DonBaoHanhResponse;
import com.mycompany.myapp.domain.Loi;
import com.mycompany.myapp.domain.MaBienBan;
import com.mycompany.myapp.domain.PhanLoaiChiTietTiepNhan;
import com.mycompany.myapp.domain.PhanTichLoi;
import com.mycompany.myapp.domain.PhanTichSanPham;
import com.mycompany.myapp.domain.Response;
import com.mycompany.myapp.domain.SanPhamResponse;
import com.mycompany.myapp.domain.TongHopNewResponse;
import com.mycompany.myapp.domain.TongHopResponse;
import com.mycompany.myapp.service.FullServices;
import graphql.kickstart.tools.GraphQLQueryResolver;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * GraphQL Query tương đương các API GET nghiệp vụ trên Controller.
 */
@Component
@Transactional(readOnly = true)
public class BusinessQueryResolver implements GraphQLQueryResolver {

    private final FullServices fullServices;

    public BusinessQueryResolver(FullServices fullServices) {
        this.fullServices = fullServices;
    }

    public List<PhanLoaiChiTietTiepNhan> phanLoaiChiTietByDonBaoHanh(Long donBaoHanhId) {
        return fullServices.getPhanLoaiChiTietByDonBaoHanh(donBaoHanhId);
    }

    public List<ChiTietSanPhamTiepNhan> chiTietDonBaoHanh(Long id) {
        return fullServices.getChiTietDonBaoHanh(id);
    }

    public List<MaBienBan> maBienBans(String loai, Long idDonBaoHanh, String maKho) {
        return fullServices.getAllMaBienBan(loai, idDonBaoHanh, maKho);
    }

    public ChiTietSanPhamTiepNhan chiTietSanPhamTiepNhanMaxId() {
        return fullServices.getMaxId();
    }

    public List<DonBaoHanhResponse> tiepNhan() {
        return fullServices.tiepNhan();
    }

    public List<DonBaoHanh> donBaoHanhByTrangThaiPhanTich() {
        return fullServices.getDonBaoHanhByTrangThai();
    }

    public List<PhanTichSanPham> phanTichSanPhamByPhanLoaiId(Long id) {
        return fullServices.getByPhanLoaiChiTietTiepNhan(id);
    }

    public List<PhanTichLoi> phanTichLoiByPhanTichSanPhamId(Long id) {
        return fullServices.getByPhanTichSanPhamId(id);
    }

    public List<Loi> danhSachLoiHoatDong() {
        return fullServices.getLoiByTrangThai("active");
    }

    public MaBienBan bienBanTiepNhanByDonBaoHanhId(Long id) {
        return fullServices.getBienBanTiepNhanByDonBaoHanhId(id);
    }

    public List<MaBienBan> bienBanKiemNghiemByDonBaoHanhId(Long id) {
        return fullServices.getBienBanKiemNghiemByDonBaoHanhId(id);
    }

    public List<MaBienBan> bienBanByDonBaoHanhId(Long id) {
        return fullServices.getBienBanByDonBaoHanhId(id);
    }

    public List<BienBanGroup> bienBanByDonBaoHanhIds(List<Long> ids) {
        List<BienBanGroup> result = new ArrayList<>();
        for (Long id : ids) {
            result.add(new BienBanGroup(id, fullServices.getBienBanByDonBaoHanhId(id)));
        }
        return result;
    }

    public List<MaBienBan> allMaBienBan() {
        return fullServices.maBienBanList();
    }

    public List<TongHopResponse> tongHopCaculate() {
        return fullServices.tongHopCaculate();
    }

    public List<SanPhamResponse> sanPhamList() {
        return fullServices.getListSanPham();
    }

    public Response tinhToanSoLuongLoi(Long id) {
        return fullServices.caculateErrors(id);
    }

    public List<DanhSachXuatKho> danhSachNhapKhos() {
        return fullServices.getDataDsXuatKho();
    }

    public List<ChiTietXuatKhoResponse> chiTietXuatKhos(Long id) {
        return fullServices.getAllDataChiTietXuatKho(id);
    }

    public List<TongHopNewResponse> sanPhamGetAll() {
        return fullServices.getListSanPhamOrigin();
    }
}
