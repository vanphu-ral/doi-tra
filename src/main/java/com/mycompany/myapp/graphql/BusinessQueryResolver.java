package com.mycompany.myapp.graphql;

import com.mycompany.myapp.domain.ChiTietSanPhamTiepNhan;
import com.mycompany.myapp.domain.MaBienBan;
import com.mycompany.myapp.domain.Response;
import com.mycompany.myapp.repository.DanhSachXuatKhoRepository;
import com.mycompany.myapp.service.FullServices;
import graphql.kickstart.tools.GraphQLQueryResolver;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * GraphQL Query nghiệp vụ GET — list có phân trang (page, size).
 */
@Component
@Transactional(readOnly = true)
public class BusinessQueryResolver implements GraphQLQueryResolver {

    private final FullServices fullServices;
    private final DanhSachXuatKhoRepository danhSachXuatKhoRepository;

    public BusinessQueryResolver(FullServices fullServices, DanhSachXuatKhoRepository danhSachXuatKhoRepository) {
        this.fullServices = fullServices;
        this.danhSachXuatKhoRepository = danhSachXuatKhoRepository;
    }

    public PagePayload phanLoaiChiTietByDonBaoHanh(Long donBaoHanhId, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getPhanLoaiChiTietByDonBaoHanh(donBaoHanhId), page, size);
    }

    public PagePayload chiTietDonBaoHanh(Long id, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getChiTietDonBaoHanh(id), page, size);
    }

    public PagePayload maBienBans(String loai, Long idDonBaoHanh, String maKho, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getAllMaBienBan(loai, idDonBaoHanh, maKho), page, size);
    }

    public ChiTietSanPhamTiepNhan chiTietSanPhamTiepNhanMaxId() {
        return fullServices.getMaxId();
    }

    public PagePayload tiepNhan(Integer page, Integer size) {
        return PagePayload.fromList(fullServices.tiepNhan(), page, size);
    }

    public PagePayload donBaoHanhByTrangThaiPhanTich(Integer page, Integer size, String sort) {
        // Dùng kết quả nghiệp vụ rồi phân trang in-memory (trạng thái lọc trong FullServices)
        return PagePayload.fromList(fullServices.getDonBaoHanhByTrangThai(), page, size);
    }

    public PagePayload phanTichSanPhamByPhanLoaiId(Long id, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getByPhanLoaiChiTietTiepNhan(id), page, size);
    }

    public PagePayload phanTichLoiByPhanTichSanPhamId(Long id, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getByPhanTichSanPhamId(id), page, size);
    }

    public PagePayload danhSachLoiHoatDong(Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getLoiByTrangThai("active"), page, size);
    }

    public MaBienBan bienBanTiepNhanByDonBaoHanhId(Long id) {
        return fullServices.getBienBanTiepNhanByDonBaoHanhId(id);
    }

    public PagePayload bienBanKiemNghiemByDonBaoHanhId(Long id, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getBienBanKiemNghiemByDonBaoHanhId(id), page, size);
    }

    public PagePayload bienBanByDonBaoHanhId(Long id, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getBienBanByDonBaoHanhId(id), page, size);
    }

    public PagePayload bienBanByDonBaoHanhIds(List<Long> ids, Integer page, Integer size) {
        List<BienBanGroup> result = new ArrayList<>();
        for (Long id : ids) {
            result.add(new BienBanGroup(id, fullServices.getBienBanByDonBaoHanhId(id)));
        }
        return PagePayload.fromList(result, page, size);
    }

    public PagePayload allMaBienBan(Integer page, Integer size) {
        return PagePayload.fromList(fullServices.maBienBanList(), page, size);
    }

    public PagePayload tongHopCaculate(Integer page, Integer size) {
        return PagePayload.fromList(fullServices.tongHopCaculate(), page, size);
    }

    public PagePayload sanPhamList(Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getListSanPham(), page, size);
    }

    public Response tinhToanSoLuongLoi(Long id) {
        return fullServices.caculateErrors(id);
    }

    public PagePayload danhSachNhapKhos(Integer page, Integer size, String sort) {
        return PagePayload.from(danhSachXuatKhoRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public PagePayload chiTietXuatKhos(Long id, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getAllDataChiTietXuatKho(id), page, size);
    }

    public PagePayload sanPhamGetAll(Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getListSanPhamOrigin(), page, size);
    }
}
