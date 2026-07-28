package com.mycompany.myapp.graphql;

import com.mycompany.myapp.domain.ChiTietSanPhamTiepNhan;
import com.mycompany.myapp.domain.ChungLoai;
import com.mycompany.myapp.domain.DanhSachTinhTrang;
import com.mycompany.myapp.domain.DonBaoHanh;
import com.mycompany.myapp.domain.KhachHang;
import com.mycompany.myapp.domain.Kho;
import com.mycompany.myapp.domain.Loi;
import com.mycompany.myapp.domain.Nganh;
import com.mycompany.myapp.domain.NhomKhachHang;
import com.mycompany.myapp.domain.NhomLoi;
import com.mycompany.myapp.domain.NhomSanPham;
import com.mycompany.myapp.domain.PhanLoaiChiTietTiepNhan;
import com.mycompany.myapp.domain.PhanTichLoi;
import com.mycompany.myapp.domain.PhanTichSanPham;
import com.mycompany.myapp.domain.SanPham;
import com.mycompany.myapp.domain.TinhThanh;
import com.mycompany.myapp.repository.ChiTietSanPhamTiepNhanRepository;
import com.mycompany.myapp.repository.ChungLoaiRepository;
import com.mycompany.myapp.repository.DanhSachTinhTrangRepository;
import com.mycompany.myapp.repository.DonBaoHanhRepository;
import com.mycompany.myapp.repository.KhachHangRepository;
import com.mycompany.myapp.repository.KhoRepository;
import com.mycompany.myapp.repository.LoiRepository;
import com.mycompany.myapp.repository.NganhRepository;
import com.mycompany.myapp.repository.NhomKhachHangRepository;
import com.mycompany.myapp.repository.NhomLoiRepository;
import com.mycompany.myapp.repository.NhomSanPhamRepository;
import com.mycompany.myapp.repository.PhanLoaiChiTietTiepNhanRepository;
import com.mycompany.myapp.repository.PhanTichLoiRepository;
import com.mycompany.myapp.repository.PhanTichSanPhamRepository;
import com.mycompany.myapp.repository.SanPhamRepository;
import com.mycompany.myapp.repository.TinhThanhRepository;
import graphql.kickstart.tools.GraphQLQueryResolver;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * GraphQL Query CRUD GET — có phân trang (page, size, sort).
 */
@Component
@Transactional(readOnly = true)
public class EntityQueryResolver implements GraphQLQueryResolver {

    private final TinhThanhRepository tinhThanhRepository;
    private final NhomSanPhamRepository nhomSanPhamRepository;
    private final SanPhamRepository sanPhamRepository;
    private final KhachHangRepository khachHangRepository;
    private final NhomKhachHangRepository nhomKhachHangRepository;
    private final DonBaoHanhRepository donBaoHanhRepository;
    private final ChiTietSanPhamTiepNhanRepository chiTietSanPhamTiepNhanRepository;
    private final PhanLoaiChiTietTiepNhanRepository phanLoaiChiTietTiepNhanRepository;
    private final DanhSachTinhTrangRepository danhSachTinhTrangRepository;
    private final PhanTichSanPhamRepository phanTichSanPhamRepository;
    private final PhanTichLoiRepository phanTichLoiRepository;
    private final LoiRepository loiRepository;
    private final NhomLoiRepository nhomLoiRepository;
    private final KhoRepository khoRepository;
    private final ChungLoaiRepository chungLoaiRepository;
    private final NganhRepository nganhRepository;

    public EntityQueryResolver(
        TinhThanhRepository tinhThanhRepository,
        NhomSanPhamRepository nhomSanPhamRepository,
        SanPhamRepository sanPhamRepository,
        KhachHangRepository khachHangRepository,
        NhomKhachHangRepository nhomKhachHangRepository,
        DonBaoHanhRepository donBaoHanhRepository,
        ChiTietSanPhamTiepNhanRepository chiTietSanPhamTiepNhanRepository,
        PhanLoaiChiTietTiepNhanRepository phanLoaiChiTietTiepNhanRepository,
        DanhSachTinhTrangRepository danhSachTinhTrangRepository,
        PhanTichSanPhamRepository phanTichSanPhamRepository,
        PhanTichLoiRepository phanTichLoiRepository,
        LoiRepository loiRepository,
        NhomLoiRepository nhomLoiRepository,
        KhoRepository khoRepository,
        ChungLoaiRepository chungLoaiRepository,
        NganhRepository nganhRepository
    ) {
        this.tinhThanhRepository = tinhThanhRepository;
        this.nhomSanPhamRepository = nhomSanPhamRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.khachHangRepository = khachHangRepository;
        this.nhomKhachHangRepository = nhomKhachHangRepository;
        this.donBaoHanhRepository = donBaoHanhRepository;
        this.chiTietSanPhamTiepNhanRepository = chiTietSanPhamTiepNhanRepository;
        this.phanLoaiChiTietTiepNhanRepository = phanLoaiChiTietTiepNhanRepository;
        this.danhSachTinhTrangRepository = danhSachTinhTrangRepository;
        this.phanTichSanPhamRepository = phanTichSanPhamRepository;
        this.phanTichLoiRepository = phanTichLoiRepository;
        this.loiRepository = loiRepository;
        this.nhomLoiRepository = nhomLoiRepository;
        this.khoRepository = khoRepository;
        this.chungLoaiRepository = chungLoaiRepository;
        this.nganhRepository = nganhRepository;
    }

    public PagePayload tinhThanhs(Integer page, Integer size, String sort) {
        return PagePayload.from(tinhThanhRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public TinhThanh tinhThanh(Long id) {
        return tinhThanhRepository.findById(id).orElse(null);
    }

    public PagePayload nhomSanPhams(Integer page, Integer size, String sort) {
        return PagePayload.from(nhomSanPhamRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public NhomSanPham nhomSanPham(Long id) {
        return nhomSanPhamRepository.findById(id).orElse(null);
    }

    public PagePayload sanPhams(Integer page, Integer size, String sort) {
        return PagePayload.from(sanPhamRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public SanPham sanPham(Long id) {
        return sanPhamRepository.findById(id).orElse(null);
    }

    public PagePayload khachHangs(Integer page, Integer size, String sort) {
        return PagePayload.from(khachHangRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public KhachHang khachHang(Long id) {
        return khachHangRepository.findById(id).orElse(null);
    }

    public PagePayload nhomKhachHangs(Integer page, Integer size, String sort) {
        return PagePayload.from(nhomKhachHangRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public NhomKhachHang nhomKhachHang(Long id) {
        return nhomKhachHangRepository.findById(id).orElse(null);
    }

    public PagePayload donBaoHanhs(Integer page, Integer size, String sort) {
        return PagePayload.from(donBaoHanhRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public DonBaoHanh donBaoHanh(Long id) {
        return donBaoHanhRepository.findById(id).orElse(null);
    }

    public PagePayload chiTietSanPhamTiepNhans(Integer page, Integer size, String sort) {
        return PagePayload.from(chiTietSanPhamTiepNhanRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public ChiTietSanPhamTiepNhan chiTietSanPhamTiepNhan(Long id) {
        return chiTietSanPhamTiepNhanRepository.findById(id).orElse(null);
    }

    public PagePayload phanLoaiChiTietTiepNhans(Integer page, Integer size, String sort) {
        return PagePayload.from(phanLoaiChiTietTiepNhanRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public PhanLoaiChiTietTiepNhan phanLoaiChiTietTiepNhan(Long id) {
        return phanLoaiChiTietTiepNhanRepository.findById(id).orElse(null);
    }

    public PagePayload danhSachTinhTrangs(Integer page, Integer size, String sort) {
        return PagePayload.from(danhSachTinhTrangRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public DanhSachTinhTrang danhSachTinhTrang(Long id) {
        return danhSachTinhTrangRepository.findById(id).orElse(null);
    }

    public PagePayload phanTichSanPhams(Integer page, Integer size, String sort) {
        return PagePayload.from(phanTichSanPhamRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public PhanTichSanPham phanTichSanPham(Long id) {
        return phanTichSanPhamRepository.findById(id).orElse(null);
    }

    public PagePayload phanTichLois(Integer page, Integer size, String sort) {
        return PagePayload.from(phanTichLoiRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public PhanTichLoi phanTichLoi(Long id) {
        return phanTichLoiRepository.findById(id).orElse(null);
    }

    public PagePayload lois(Integer page, Integer size, String sort) {
        return PagePayload.from(loiRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public Loi loi(Long id) {
        return loiRepository.findById(id).orElse(null);
    }

    public PagePayload nhomLois(Integer page, Integer size, String sort) {
        return PagePayload.from(nhomLoiRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public NhomLoi nhomLoi(Long id) {
        return nhomLoiRepository.findById(id).orElse(null);
    }

    public PagePayload khos(Integer page, Integer size, String sort) {
        return PagePayload.from(khoRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public Kho kho(Long id) {
        return khoRepository.findById(id).orElse(null);
    }

    public PagePayload chungLoais(Integer page, Integer size, String sort) {
        return PagePayload.from(chungLoaiRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public ChungLoai chungLoai(Long id) {
        return chungLoaiRepository.findById(id).orElse(null);
    }

    public PagePayload nganhs(Integer page, Integer size, String sort) {
        return PagePayload.from(nganhRepository.findAll(PaginationUtil.pageable(page, size, sort)));
    }

    public Nganh nganh(Long id) {
        return nganhRepository.findById(id).orElse(null);
    }
}
