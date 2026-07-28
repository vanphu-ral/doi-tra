package com.mycompany.myapp.graphql;

import com.mycompany.myapp.domain.ChiTietSanPhamTiepNhan;
import com.mycompany.myapp.domain.MaBienBan;
import com.mycompany.myapp.domain.Response;
import com.mycompany.myapp.graphql.GraphQLPages.BienBanGroupPage;
import com.mycompany.myapp.graphql.GraphQLPages.ChiTietSanPhamTiepNhanPage;
import com.mycompany.myapp.graphql.GraphQLPages.ChiTietXuatKhoViewPage;
import com.mycompany.myapp.graphql.GraphQLPages.DanhSachXuatKhoPage;
import com.mycompany.myapp.graphql.GraphQLPages.DonBaoHanhPage;
import com.mycompany.myapp.graphql.GraphQLPages.DonBaoHanhViewPage;
import com.mycompany.myapp.graphql.GraphQLPages.LoiPage;
import com.mycompany.myapp.graphql.GraphQLPages.MaBienBanPage;
import com.mycompany.myapp.graphql.GraphQLPages.PhanLoaiChiTietTiepNhanPage;
import com.mycompany.myapp.graphql.GraphQLPages.PhanTichLoiPage;
import com.mycompany.myapp.graphql.GraphQLPages.PhanTichSanPhamPage;
import com.mycompany.myapp.graphql.GraphQLPages.SanPhamViewPage;
import com.mycompany.myapp.graphql.GraphQLPages.TongHopNewViewPage;
import com.mycompany.myapp.graphql.GraphQLPages.TongHopViewPage;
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

    public PhanLoaiChiTietTiepNhanPage phanLoaiChiTietByDonBaoHanh(Long donBaoHanhId, Integer page, Integer size) {
        return PagePayload.fromList(
            fullServices.getPhanLoaiChiTietByDonBaoHanh(donBaoHanhId),
            page,
            size,
            PhanLoaiChiTietTiepNhanPage::new
        );
    }

    public ChiTietSanPhamTiepNhanPage chiTietDonBaoHanh(Long id, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getChiTietDonBaoHanh(id), page, size, ChiTietSanPhamTiepNhanPage::new);
    }

    public MaBienBanPage maBienBans(String loai, Long idDonBaoHanh, String maKho, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getAllMaBienBan(loai, idDonBaoHanh, maKho), page, size, MaBienBanPage::new);
    }

    public ChiTietSanPhamTiepNhan chiTietSanPhamTiepNhanMaxId() {
        return fullServices.getMaxId();
    }

    public DonBaoHanhViewPage tiepNhan(Integer page, Integer size) {
        return PagePayload.fromList(fullServices.tiepNhan(), page, size, DonBaoHanhViewPage::new);
    }

    public DonBaoHanhPage donBaoHanhByTrangThaiPhanTich(Integer page, Integer size, String sort) {
        return PagePayload.fromList(fullServices.getDonBaoHanhByTrangThai(), page, size, DonBaoHanhPage::new);
    }

    public PhanTichSanPhamPage phanTichSanPhamByPhanLoaiId(Long id, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getByPhanLoaiChiTietTiepNhan(id), page, size, PhanTichSanPhamPage::new);
    }

    public PhanTichLoiPage phanTichLoiByPhanTichSanPhamId(Long id, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getByPhanTichSanPhamId(id), page, size, PhanTichLoiPage::new);
    }

    public LoiPage danhSachLoiHoatDong(Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getLoiByTrangThai("active"), page, size, LoiPage::new);
    }

    public MaBienBan bienBanTiepNhanByDonBaoHanhId(Long id) {
        return fullServices.getBienBanTiepNhanByDonBaoHanhId(id);
    }

    public MaBienBanPage bienBanKiemNghiemByDonBaoHanhId(Long id, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getBienBanKiemNghiemByDonBaoHanhId(id), page, size, MaBienBanPage::new);
    }

    public MaBienBanPage bienBanByDonBaoHanhId(Long id, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getBienBanByDonBaoHanhId(id), page, size, MaBienBanPage::new);
    }

    public BienBanGroupPage bienBanByDonBaoHanhIds(List<Long> ids, Integer page, Integer size) {
        List<BienBanGroup> result = new ArrayList<>();
        for (Long id : ids) {
            result.add(new BienBanGroup(id, fullServices.getBienBanByDonBaoHanhId(id)));
        }
        return PagePayload.fromList(result, page, size, BienBanGroupPage::new);
    }

    public MaBienBanPage allMaBienBan(Integer page, Integer size) {
        return PagePayload.fromList(fullServices.maBienBanList(), page, size, MaBienBanPage::new);
    }

    public TongHopViewPage tongHopCaculate(Integer page, Integer size) {
        return PagePayload.fromList(fullServices.tongHopCaculate(), page, size, TongHopViewPage::new);
    }

    public SanPhamViewPage sanPhamList(Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getListSanPham(), page, size, SanPhamViewPage::new);
    }

    public Response tinhToanSoLuongLoi(Long id) {
        return fullServices.caculateErrors(id);
    }

    public DanhSachXuatKhoPage danhSachNhapKhos(Integer page, Integer size, String sort) {
        return PagePayload.from(danhSachXuatKhoRepository.findAll(PaginationUtil.pageable(page, size, sort)), DanhSachXuatKhoPage::new);
    }

    public ChiTietXuatKhoViewPage chiTietXuatKhos(Long id, Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getAllDataChiTietXuatKho(id), page, size, ChiTietXuatKhoViewPage::new);
    }

    public TongHopNewViewPage sanPhamGetAll(Integer page, Integer size) {
        return PagePayload.fromList(fullServices.getListSanPhamOrigin(), page, size, TongHopNewViewPage::new);
    }
}
