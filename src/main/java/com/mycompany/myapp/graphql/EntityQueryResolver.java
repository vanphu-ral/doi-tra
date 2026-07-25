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
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * GraphQL Query tương đương các API GET CRUD trên *Resource.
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

    public List<TinhThanh> tinhThanhs() {
        return tinhThanhRepository.findAll();
    }

    public TinhThanh tinhThanh(Long id) {
        return tinhThanhRepository.findById(id).orElse(null);
    }

    public List<NhomSanPham> nhomSanPhams() {
        return nhomSanPhamRepository.findAll();
    }

    public NhomSanPham nhomSanPham(Long id) {
        return nhomSanPhamRepository.findById(id).orElse(null);
    }

    public List<SanPham> sanPhams() {
        return sanPhamRepository.findAll();
    }

    public SanPham sanPham(Long id) {
        return sanPhamRepository.findById(id).orElse(null);
    }

    public List<KhachHang> khachHangs() {
        return khachHangRepository.findAll();
    }

    public KhachHang khachHang(Long id) {
        return khachHangRepository.findById(id).orElse(null);
    }

    public List<NhomKhachHang> nhomKhachHangs() {
        return nhomKhachHangRepository.findAll();
    }

    public NhomKhachHang nhomKhachHang(Long id) {
        return nhomKhachHangRepository.findById(id).orElse(null);
    }

    public List<DonBaoHanh> donBaoHanhs() {
        return donBaoHanhRepository.findAll();
    }

    public DonBaoHanh donBaoHanh(Long id) {
        return donBaoHanhRepository.findById(id).orElse(null);
    }

    public List<ChiTietSanPhamTiepNhan> chiTietSanPhamTiepNhans() {
        return chiTietSanPhamTiepNhanRepository.findAll();
    }

    public ChiTietSanPhamTiepNhan chiTietSanPhamTiepNhan(Long id) {
        return chiTietSanPhamTiepNhanRepository.findById(id).orElse(null);
    }

    public List<PhanLoaiChiTietTiepNhan> phanLoaiChiTietTiepNhans() {
        return phanLoaiChiTietTiepNhanRepository.findAll();
    }

    public PhanLoaiChiTietTiepNhan phanLoaiChiTietTiepNhan(Long id) {
        return phanLoaiChiTietTiepNhanRepository.findById(id).orElse(null);
    }

    public List<DanhSachTinhTrang> danhSachTinhTrangs() {
        return danhSachTinhTrangRepository.findAll();
    }

    public DanhSachTinhTrang danhSachTinhTrang(Long id) {
        return danhSachTinhTrangRepository.findById(id).orElse(null);
    }

    public List<PhanTichSanPham> phanTichSanPhams() {
        return phanTichSanPhamRepository.findAll();
    }

    public PhanTichSanPham phanTichSanPham(Long id) {
        return phanTichSanPhamRepository.findById(id).orElse(null);
    }

    public List<PhanTichLoi> phanTichLois() {
        return phanTichLoiRepository.findAll();
    }

    public PhanTichLoi phanTichLoi(Long id) {
        return phanTichLoiRepository.findById(id).orElse(null);
    }

    public List<Loi> lois() {
        return loiRepository.findAll();
    }

    public Loi loi(Long id) {
        return loiRepository.findById(id).orElse(null);
    }

    public List<NhomLoi> nhomLois() {
        return nhomLoiRepository.findAll();
    }

    public NhomLoi nhomLoi(Long id) {
        return nhomLoiRepository.findById(id).orElse(null);
    }

    public List<Kho> khos() {
        return khoRepository.findAll();
    }

    public Kho kho(Long id) {
        return khoRepository.findById(id).orElse(null);
    }

    public List<ChungLoai> chungLoais() {
        return chungLoaiRepository.findAll();
    }

    public ChungLoai chungLoai(Long id) {
        return chungLoaiRepository.findById(id).orElse(null);
    }

    public List<Nganh> nganhs() {
        return nganhRepository.findAll();
    }

    public Nganh nganh(Long id) {
        return nganhRepository.findById(id).orElse(null);
    }
}
