package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*;
import com.mycompany.myapp.repository.*;
import com.mycompany.myapp.security.SecurityUtils;
import com.mycompany.myapp.service.dto.ChiTietXuatKhoDTO;
import com.mycompany.myapp.service.dto.DateTimeSearchDTO;
import com.mycompany.myapp.service.dto.DonBaoHanhSummaryDto;
import com.mycompany.myapp.service.dto.MonthYearDTO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// ! chưa làm được
// ? Chưa test với front-end
// * Ngăn cách
// ☺ đã Test với front-end
@Service
@Transactional
public class FullServices {

    @Autowired
    private final DonBaoHanhRepository donBaoHanhRepository;

    @Autowired
    private final PhanTichSanPhamRepository phanTichSanPhamRepository;

    @Autowired
    private final DanhSachTinhTrangRepository danhSachTinhTrangRepository;

    @Autowired
    private final ChiTietSanPhamTiepNhanRepository chiTietSanPhamTiepNhanRepository;

    @Autowired
    private final PhanLoaiChiTietTiepNhanRepository phanLoaiChiTietTiepNhanRepository;

    @Autowired
    private final SanPhamRepository sanPhamRepository;

    @Autowired
    private final MaBienBanRepository maBienBanRepository;

    @Autowired
    private final PhanTichLoiRepository phanTichLoiRepository;

    @Autowired
    private final DanhSachXuatKhoRepository danhSachXuatKhoRepository;

    @Autowired
    private final ChiTietXuatKhoRepository chiTietXuatKhoRepository;

    @Autowired
    private final DanhSachBienBanRepository danhSachBienBanRepository;

    @Autowired
    private KhachHangRepository khachHangRepository;

    @Autowired
    private LoiRepository loiRepository;

    public FullServices(
        DonBaoHanhRepository donBaoHanhRepository,
        PhanTichSanPhamRepository phanTichSanPhamRepository,
        DanhSachTinhTrangRepository danhSachTinhTrangRepository,
        ChiTietSanPhamTiepNhanRepository chiTietSanPhamTiepNhanRepository,
        PhanLoaiChiTietTiepNhanRepository phanLoaiChiTietTiepNhanRepository,
        SanPhamRepository sanPhamRepository,
        MaBienBanRepository maBienBanRepository,
        PhanTichLoiRepository phanTichLoiRepository,
        DanhSachXuatKhoRepository danhSachXuatKhoRepository,
        ChiTietXuatKhoRepository chiTietXuatKhoRepository,
        KhachHangRepository khachHangRepository,
        DanhSachBienBanRepository danhSachBienBanRepository,
        LoiRepository loiRepository
    ) {
        this.donBaoHanhRepository = donBaoHanhRepository;
        this.phanTichSanPhamRepository = phanTichSanPhamRepository;
        this.danhSachTinhTrangRepository = danhSachTinhTrangRepository;
        this.chiTietSanPhamTiepNhanRepository = chiTietSanPhamTiepNhanRepository;
        this.phanLoaiChiTietTiepNhanRepository = phanLoaiChiTietTiepNhanRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.maBienBanRepository = maBienBanRepository;
        this.phanTichLoiRepository = phanTichLoiRepository;
        this.danhSachXuatKhoRepository = danhSachXuatKhoRepository;
        this.chiTietXuatKhoRepository = chiTietXuatKhoRepository;
        this.khachHangRepository = khachHangRepository;
        this.danhSachBienBanRepository = danhSachBienBanRepository;
        this.loiRepository = loiRepository;
    }

    // * ============================ Template Tiếp nhận =================================
    // * Trang chủ
    //☺ lấy danh sách tất cả các đơn bảo hành
    // * Thêm mới đơn bảo hành
    //☺ Lưu chi tiết đơn bảo hành (Btn lưu)
    // ☺ B1: tạo danh sách chi tiết đơn bảo hành
    public List<PhanLoaiChiTietTiepNhan> createChiTietDonBaoHanh(List<ChiTietSanPhamTiepNhan> chiTietSanPhamTiepNhans) {
        List<DanhSachTinhTrang> danhSachTinhTrangs = this.danhSachTinhTrangRepository.findAll();
        List<PhanLoaiChiTietTiepNhan> phanLoaiChiTietTiepNhans = new ArrayList<>();
        // ☺ a: tạo danh sách chi tiết đơn bảo hành
        for (ChiTietSanPhamTiepNhan chiTietSanPhamTiepNhan : chiTietSanPhamTiepNhans) {
            this.chiTietSanPhamTiepNhanRepository.save(chiTietSanPhamTiepNhan);
            // ☺ b: tạo thông tin số lượng từng sản phẩm tương ứng với từng tình trạng
            for (DanhSachTinhTrang danhSachTinhTrang : danhSachTinhTrangs) {
                PhanLoaiChiTietTiepNhan phanLoaiChiTietTiepNhan = new PhanLoaiChiTietTiepNhan();
                phanLoaiChiTietTiepNhan.setDanhSachTinhTrang(danhSachTinhTrang);
                phanLoaiChiTietTiepNhan.setChiTietSanPhamTiepNhan(chiTietSanPhamTiepNhan);
                this.phanLoaiChiTietTiepNhanRepository.save(phanLoaiChiTietTiepNhan);
                phanLoaiChiTietTiepNhans.add(phanLoaiChiTietTiepNhan);
            }
        }
        return phanLoaiChiTietTiepNhans;
    }

    //☺ B2: Cập nhật số lượng sản phẩm theo từng tình trạng
    public void updatePhanLoaiChiTietTiepNhan(List<PhanLoaiChiTietTiepNhan> request) {
        for (PhanLoaiChiTietTiepNhan phanLoaiChiTietTiepNhan : request) {
            PhanLoaiChiTietTiepNhan phanLoaiChiTietTiepNhan1 =
                this.phanLoaiChiTietTiepNhanRepository.findById(phanLoaiChiTietTiepNhan.getId()).orElse(null);
            phanLoaiChiTietTiepNhan1.setSoLuong(phanLoaiChiTietTiepNhan.getSoLuong());
            this.phanLoaiChiTietTiepNhanRepository.save(phanLoaiChiTietTiepNhan1);
        }
    }

    //☺ xóa chi tiết đơn bảo hành
    public void deleteDetailDonBaoHanh(ChiTietSanPhamTiepNhan request) {
        //☺ B1: xóa thông tin trạng thái của từng sản phẩm trong chi tiết đơn bảo hành
        this.phanLoaiChiTietTiepNhanRepository.deleteByChiTietSanPhamTiepNhanId(request.getId());
        //☺ B2: xóa thông tin chi tiết đơn bảo hành
        this.chiTietSanPhamTiepNhanRepository.deleteById(request.getId());
    }

    //☺ Xóa đơn bảo hành
    public void deleteDonBaoHanh(DonBaoHanh request) {
        List<ChiTietSanPhamTiepNhan> chiTietSanPhamTiepNhanList =
            this.chiTietSanPhamTiepNhanRepository.findAllByDonBaoHanhId(request.getId());
        //☺ B1: xóa hết thông tin trạng thái của từng SP trong chi tiết đơn bảo hành
        for (ChiTietSanPhamTiepNhan chiTietSanPhamTiepNhan : chiTietSanPhamTiepNhanList) {
            this.phanLoaiChiTietTiepNhanRepository.deleteByChiTietSanPhamTiepNhanId(chiTietSanPhamTiepNhan.getId());
        }
        //☺ B2: Xóa hết thông tin chi tiết đơn bảo hành
        this.chiTietSanPhamTiepNhanRepository.deleteByDonBaoHanhId(request.getId());
        //☺ B3: Xóa thông tin đơn bảo hành
        this.donBaoHanhRepository.deleteById(request.getId());
    }

    // ☺ Chuyển đổi trạng thái đơn bảo hành
    public void ChangeDonBaoHanhStatus(DonBaoHanh request) {
        DonBaoHanh donBaoHanh = this.donBaoHanhRepository.findById(request.getId()).orElse(null);
        donBaoHanh.setTrangThai(request.getTrangThai());
        this.donBaoHanhRepository.save(donBaoHanh);
    }

    //☺ Lấy chi tiết đơn bảo hành
    public List<ChiTietSanPhamTiepNhan> getChiTietDonBaoHanh(Long id) {
        List<ChiTietSanPhamTiepNhan> chiTietSanPhamTiepNhanList = this.chiTietSanPhamTiepNhanRepository.findAllByDonBaoHanhId(id);

        return chiTietSanPhamTiepNhanList;
    }

    //☺ Cập nhật trạng thái đơn bảo hành
    public void updateTrangThaiDonBaoHanh(DonBaoHanh request) {
        this.donBaoHanhRepository.save(request);
    }

    private static final List<String> TRANG_THAI_PHAN_TICH = List.of("Chờ phân tích", "Đang phân tích", "Hoàn thành phân tích");

    /*
     * Nhiều người cùng phân tích 1 đơn: mọi lượt lưu / xóa đều theo thứ tự khóa
     *   1. phân loại (S, LOCK IN SHARE MODE)  2. đơn bảo hành (X, FOR UPDATE)
     * nên các lượt của cùng 1 đơn chạy lần lượt, không deadlock, và câu đếm (đọc sau khi có khóa)
     * luôn thấy dữ liệu người trước vừa lưu.
     * Lưu ý: không được có câu SELECT thường nào trước bước khóa, vì MySQL (REPEATABLE READ)
     * chốt snapshot ở câu đọc thường đầu tiên.
     */

    //☺ tính lại "Đã xử lý" + trạng thái của đơn (gọi khi đang giữ khóa đơn), trả về số đã xử lý
    private int capNhatTienDoDon(Long donBaoHanhId, String trangThaiHienTai, Map<String, Object> ketQua) {
        // flush để câu đếm (native SQL) thấy được dữ liệu vừa lưu / vừa xóa trong transaction này
        this.phanTichLoiRepository.flush();
        Integer daPhanTich = this.phanTichSanPhamRepository.countDaPhanTichCoLoi(donBaoHanhId);
        int slDaPhanTich = daPhanTich != null ? daPhanTich : 0;
        int slCanPhanTich =
            this.phanLoaiChiTietTiepNhanRepository.sumSlPhanTichByDonBaoHanhIdsNative(List.of(donBaoHanhId))
                .stream()
                .mapToInt(row -> ((Number) row[1]).intValue())
                .sum();

        String trangThai = trangThaiHienTai;
        if (TRANG_THAI_PHAN_TICH.contains(trangThaiHienTai)) {
            if (slCanPhanTich > 0 && slDaPhanTich >= slCanPhanTich) {
                trangThai = "Hoàn thành phân tích";
            } else if (slDaPhanTich > 0 && !"Hoàn thành phân tích".equals(trangThaiHienTai)) {
                // không hạ trạng thái đơn đã Hoàn thành: báo cáo tổng hợp chỉ lấy đơn "Hoàn thành phân tích",
                // hạ xuống sẽ làm đơn biến mất khỏi báo cáo (nhất là đơn cũ bị thiếu lỗi khi khai báo lại)
                trangThai = "Đang phân tích";
            }
        }
        this.donBaoHanhRepository.capNhatTienDoPhanTich(donBaoHanhId, slDaPhanTich, trangThai);
        ketQua.put("slDaPhanTichDon", slDaPhanTich);
        ketQua.put("trangThai", trangThai);
        return slDaPhanTich;
    }

    @Transactional
    public void deleteDonBaoHanhItem(Long id) {
        this.donBaoHanhRepository.deletePhanLoaiByDonBaoHanhId(id);
        this.donBaoHanhRepository.deleteChiTietByDonBaoHanhId(id);
        this.donBaoHanhRepository.deleteDonBaoHanhItem(id);
    }

    //☺ cập nhật đơn bảo hành
    public DonBaoHanh updateDonBaoHanh(DonBaoHanh request) {
        DonBaoHanh donBaoHanh = this.donBaoHanhRepository.findById(request.getId()).orElse(null);
        if (donBaoHanh == null) {
            throw new RuntimeException("Không tìm thấy đơn bảo hành với ID: " + request.getId());
        }

        if (request.getKhachHang() != null && request.getKhachHang().getId() != null) {
            KhachHang khachHang =
                this.khachHangRepository.findById(request.getKhachHang().getId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng với ID: " + request.getKhachHang().getId()));

            donBaoHanh.setKhachHang(khachHang);
            //            if (!Objects.equals(khachHang.getTenKhachHang(), request.getKhachHang().getTenKhachHang())) {
            //                khachHang.setTenKhachHang(request.getKhachHang().getTenKhachHang());
            //                khachHang.setDiaChi(request.getKhachHang().getDiaChi());
            //                khachHang.setSoDienThoai(request.getKhachHang().getSoDienThoai());
            //                this.khachHangRepository.save(khachHang);
            //            }

            donBaoHanh.setKhachHang(khachHang);
        }

        donBaoHanh.setSlTiepNhan(request.getSlTiepNhan());
        donBaoHanh.setNhanVienGiaoHang(request.getNhanVienGiaoHang());
        donBaoHanh.setTrangThai(request.getTrangThai());
        donBaoHanh.setNguoiTaoDon(request.getNguoiTaoDon());
        donBaoHanh.setNgaykhkb(request.getNgaykhkb());
        donBaoHanh.setNgayTraBienBan(request.getNgayTraBienBan());
        donBaoHanh.setTrangThaiIn(request.getTrangThaiIn());
        donBaoHanh.setNguoiNhan(request.getNguoiNhan());

        return this.donBaoHanhRepository.save(donBaoHanh);
    }

    //☺ cập nhật đơn bảo hành
    public void updateDonBaoHanhPhanLoai(DonBaoHanh request) {
        DonBaoHanh donBaoHanh = this.donBaoHanhRepository.findById(request.getId()).orElse(null);
        donBaoHanh.setKhachHang(request.getKhachHang());
        donBaoHanh.setSlTiepNhan(request.getSlTiepNhan());
        donBaoHanh.setNhanVienGiaoHang(request.getNhanVienGiaoHang());
        donBaoHanh.setTrangThai(request.getTrangThai());
        donBaoHanh.setNguoiTaoDon(request.getNguoiTaoDon());
        donBaoHanh.setNgaykhkb(request.getNgaykhkb());
        this.donBaoHanhRepository.save(donBaoHanh);
    }

    //☺ thêm mới đơn bảo hành
    public DonBaoHanh postDonBaoHanh(DonBaoHanh request) {
        this.donBaoHanhRepository.save(request);
        return request;
    }

    //☺ Thêm mới đơn bảo hành theo quy tắc mới ( cập nhật thì bật lên )
    @Transactional
    public DonBaoHanh postDonBaoHanhNew(DonBaoHanh donBaoHanh) {
        Integer max = this.donBaoHanhRepository.selectMaxId() + 1;
        donBaoHanh.setDonBaoHanhId(max);

        // Xử lý định dạng mã tiếp nhận
        String suffix;
        if (max < 1000) {
            suffix = String.format("-000%d", max);
        } else if (max < 10000) {
            suffix = String.format("-00%d", max);
        } else if (max < 100000) {
            suffix = String.format("-0%d", max);
        } else {
            suffix = String.format("-%d", max);
        }
        donBaoHanh.setMaTiepNhan(donBaoHanh.getMaTiepNhan() + suffix);

        // Xử lý KhachHang trước khi lưu
        KhachHang khachHang = donBaoHanh.getKhachHang();
        if (khachHang != null) {
            if (khachHang.getId() == null) {
                khachHang = khachHangRepository.save(khachHang);
            } else {
                khachHang =
                    khachHangRepository.findById(khachHang.getId()).orElseThrow(() -> new RuntimeException("Khách hàng không tồn tại"));
            }
            donBaoHanh.setKhachHang(khachHang);
        }

        return donBaoHanhRepository.save(donBaoHanh);
    }

    // ☺ B1: Lấy danh sách phân loại chi tiết theo đơn bảo hành
    public List<PhanLoaiChiTietTiepNhan> getPhanLoaiChiTietByDonBaoHanh(Long donBaoHanhId) {
        return phanLoaiChiTietTiepNhanRepository.findByDonBaoHanhId(donBaoHanhId);
    }

    //☺ thêm mới chi tiết sản phẩm tiếp nhận
    public List<ChiTietSanPhamTiepNhan> postChiTietSanPhamTiepNhan(List<ChiTietSanPhamTiepNhan> requestList) {
        List<ChiTietSanPhamTiepNhan> chiTietSanPhamTiepNhanList = new ArrayList<>();
        for (ChiTietSanPhamTiepNhan chiTietSanPhamTiepNhan : requestList) {
            this.chiTietSanPhamTiepNhanRepository.save(chiTietSanPhamTiepNhan);
            chiTietSanPhamTiepNhanList.add(chiTietSanPhamTiepNhan);
        }
        return chiTietSanPhamTiepNhanList;
    }

    //☺ Thêm mới phân loại chi tiết sản phẩm
    public List<PhanLoaiChiTietTiepNhan> postPhanLoaiChiTietTiepNhan(List<PhanLoaiChiTietTiepNhan> requestList) {
        List<PhanLoaiChiTietTiepNhan> phanLoaiChiTietTiepNhanList = new ArrayList<>();
        for (PhanLoaiChiTietTiepNhan phanLoaiChiTietTiepNhan : requestList) {
            this.phanLoaiChiTietTiepNhanRepository.save(phanLoaiChiTietTiepNhan);
            phanLoaiChiTietTiepNhanList.add(phanLoaiChiTietTiepNhan);
        }
        return phanLoaiChiTietTiepNhanList;
    }

    // * xoa thong tin san pham phan loai
    public void deleteItemPhanLoai(Long id) {
        this.phanLoaiChiTietTiepNhanRepository.deleteByChiTietSanPhamTiepNhanId(id);
        this.chiTietSanPhamTiepNhanRepository.deleteById(id);
    }

    //☺ update phân loại chi tiết đơn hàng tiếp nhận
    public void updatePhanLoaiChiTietDonHangTiepNhan(List<PhanLoaiChiTietTiepNhan> requestList) {
        for (PhanLoaiChiTietTiepNhan phanLoaiChiTietTiepNhan : requestList) {
            //☺ check chi tiết sản phẩm tiếp nhận
            if (phanLoaiChiTietTiepNhan.getChiTietSanPhamTiepNhan() == null) {}
            PhanLoaiChiTietTiepNhan phanLoaiChiTietTiepNhan1 =
                this.phanLoaiChiTietTiepNhanRepository.findByChiTietSanPhamTiepNhanIdAndDanhSachTinhTrangId(
                        phanLoaiChiTietTiepNhan.getChiTietSanPhamTiepNhan().getId(),
                        phanLoaiChiTietTiepNhan.getDanhSachTinhTrang().getId()
                    );
            if (phanLoaiChiTietTiepNhan1 == null) {
                this.phanLoaiChiTietTiepNhanRepository.save(phanLoaiChiTietTiepNhan);
            } else {
                phanLoaiChiTietTiepNhan1.setSoLuong(phanLoaiChiTietTiepNhan.getSoLuong());
                this.phanLoaiChiTietTiepNhanRepository.save(phanLoaiChiTietTiepNhan1);
            }
        }
    }

    //☺ update chi tiết sản phẩm tiếp nhận
    public List<ChiTietSanPhamTiepNhan> updateChiTietSanPhamTiepNhan(List<ChiTietSanPhamTiepNhan> requestList) {
        List<ChiTietSanPhamTiepNhan> chiTietSanPhamTiepNhanList = new ArrayList<>();
        for (ChiTietSanPhamTiepNhan chiTietSanPhamTiepNhan : requestList) {
            ChiTietSanPhamTiepNhan chiTietSanPhamTiepNhan1 =
                this.chiTietSanPhamTiepNhanRepository.findById(chiTietSanPhamTiepNhan.getId()).orElse(null);
            if (chiTietSanPhamTiepNhan1 == null) {
                this.chiTietSanPhamTiepNhanRepository.save(chiTietSanPhamTiepNhan);
                chiTietSanPhamTiepNhanList.add(chiTietSanPhamTiepNhan);
            } else {
                chiTietSanPhamTiepNhan1.setTinhTrangBaoHanh(chiTietSanPhamTiepNhan.getTinhTrangBaoHanh());
                chiTietSanPhamTiepNhan1.setSanPham(chiTietSanPhamTiepNhan.getSanPham());
                chiTietSanPhamTiepNhan1.setNgayPhanLoai(chiTietSanPhamTiepNhan.getNgayPhanLoai());
                this.chiTietSanPhamTiepNhanRepository.save(chiTietSanPhamTiepNhan1);
                chiTietSanPhamTiepNhanList.add(chiTietSanPhamTiepNhan1);
            }
        }
        return chiTietSanPhamTiepNhanList;
    }

    //☺ hoàn thành phân loại
    //☺ Lấy danh sách mã biên bản
    public List<MaBienBan> getAllMaBienBan(String loai, Long idDonBaoHanh, String maKho) {
        if (loai == null || idDonBaoHanh == null) {
            return this.maBienBanRepository.findAll();
        }

        switch (loai) {
            case "TN":
                // Trả về tất cả biên bản tiếp nhận (danh sách)
                return this.maBienBanRepository.getBienBanTiepNhanByDonBaoHanhId(idDonBaoHanh);
            case "KN":
                if (maKho != null) {
                    return this.maBienBanRepository.getBienBanKiemNghiemByDonBaoHanhIdAndMaKho(idDonBaoHanh, maKho);
                }
                return this.maBienBanRepository.getBienBanKiemNghiemByDonBaoHanhId(idDonBaoHanh);
            case "TL":
                if (maKho != null) {
                    return this.maBienBanRepository.getBienBanThanhLyByDonBaoHanhIdAndMaKho(idDonBaoHanh, maKho);
                }
                return this.maBienBanRepository.getBienBanThanhLyByDonBaoHanhId(idDonBaoHanh);
            default:
                return this.maBienBanRepository.getBienBanByDonBaoHanhId(idDonBaoHanh);
        }
    }

    //☺ cập nhật thông tin in biên bản
    public MaBienBan postMaBienBan(MaBienBan request) {
        this.maBienBanRepository.save(request);
        return request;
    }

    // ☺ lấy thông tin id lớn nhất trong chi tiết sản phẩm tiếp nhận
    public ChiTietSanPhamTiepNhan getMaxId() {
        ChiTietSanPhamTiepNhan chiTietSanPhamTiepNhan = this.chiTietSanPhamTiepNhanRepository.getMaxID();
        return chiTietSanPhamTiepNhan;
    }

    public void hoanThanhPhanLoai(DonBaoHanh request) {
        this.donBaoHanhRepository.save(request);
    }

    //☺ Lấy danh sách đơn bảo hành
    public List<DonBaoHanhResponse> tiepNhan() {
        List<DonBaoHanhResponse> list = this.donBaoHanhRepository.tiepNhan();
        return list;
    }

    // * ============================ Template Phân tích =================================
    // * Trang chủ
    //☺ lấy danh sách tất cả các đơn bảo hành ở trạng thái chờ phân tích , đang phân tích
    public List<DonBaoHanh> getDonBaoHanhByTrangThai() {
        // 1. Lấy danh sách DonBaoHanh đang chờ phân tích
        List<DonBaoHanh> donBaoHanhList = donBaoHanhRepository.getDonBaoHanhByTrangThais();
        if (donBaoHanhList.isEmpty()) {
            return donBaoHanhList;
        }

        // 2. Thu thập ID
        List<Long> donIds = donBaoHanhList.stream().map(DonBaoHanh::getId).collect(Collectors.toList());

        // 3. Thực hiện native query tổng hợp 1 lần
        List<Object[]> rawSummaries = phanLoaiChiTietTiepNhanRepository.sumSlPhanTichByDonBaoHanhIdsNative(donIds);

        // 4. Chuyển thành map để truy xuất O(1)
        Map<Long, Integer> summaryMap = rawSummaries
            .stream()
            .collect(
                Collectors.toMap(
                    row -> ((Number) row[0]).longValue(), // donBaoHanhId
                    row -> ((Number) row[1]).intValue() // slPhanTich
                )
            );

        // 5. Gán kết quả lên entity
        for (DonBaoHanh don : donBaoHanhList) {
            don.setSlPhanTich(summaryMap.getOrDefault(don.getId(), 0));
        }

        return donBaoHanhList;
    }

    //☺ Lấy thông tin phân tích sản phẩm theo id PLCTTN
    public List<PhanTichSanPham> getByPhanLoaiChiTietTiepNhan(Long id) {
        List<PhanTichSanPham> phanTichSanPhamList = this.phanTichSanPhamRepository.findAllByPhanLoaiChiTietTiepNhanId(id);
        return phanTichSanPhamList;
    }

    //☺ cập nhật thông tin phân tích sản phẩm
    public List<PhanTichSanPham> updatePhanTichSanPham(List<PhanTichSanPham> phanTichSanPhamList) {
        for (PhanTichSanPham phanTichSanPham : phanTichSanPhamList) {
            this.phanTichSanPhamRepository.save(phanTichSanPham);
        }
        return phanTichSanPhamList;
    }

    //☺ tổng lỗi kỹ thuật / linh động theo đơn bảo hành (cho cột Tổng lỗi ở bảng ngoài)
    public List<Map<String, Object>> tongLoiTheoDonBaoHanh() {
        return this.phanTichLoiRepository.tongLoiTheoDonBaoHanhNative()
            .stream()
            .map(row -> {
                Map<String, Object> item = new HashMap<>();
                item.put("donBaoHanhId", ((Number) row[0]).longValue());
                item.put("loiKyThuat", ((Number) row[1]).intValue());
                item.put("loiLinhDong", ((Number) row[2]).intValue());
                return item;
            })
            .collect(Collectors.toList());
    }

    //☺ cập nhật lại lỗi cho 1 sản phẩm đã lưu: thay toàn bộ lỗi cũ bằng đúng 1 lỗi mới chọn.
    // Trả về map kết quả; có key "loi" nếu bị từ chối (không thay đổi gì)
    public Map<String, Object> capNhatLoiSanPham(Long phanTichSanPhamId, Long loiId) {
        Map<String, Object> ketQua = new HashMap<>();

        // khóa theo cùng thứ tự với lưu / xóa (phân loại -> đơn), trước mọi câu đọc thường
        Long phanLoaiId = this.phanTichSanPhamRepository.khoaPhanLoaiIdCuaPhanTich(phanTichSanPhamId);
        if (phanLoaiId == null) {
            ketQua.put("loi", "Không tìm thấy sản phẩm phân tích (có thể đã bị xóa)");
            return ketQua;
        }
        List<Object[]> thongTin = this.phanLoaiChiTietTiepNhanRepository.khoaThongTinPhanLoai(phanLoaiId);
        if (thongTin.isEmpty()) {
            ketQua.put("loi", "Không tìm thấy sản phẩm tiếp nhận");
            return ketQua;
        }
        Long donBaoHanhId = ((Number) thongTin.get(0)[0]).longValue();
        int slNhan = thongTin.get(0)[1] != null ? ((Number) thongTin.get(0)[1]).intValue() : 0;
        String trangThaiHienTai = this.donBaoHanhRepository.khoaVaLayTrangThai(donBaoHanhId);

        Loi loi = this.loiRepository.findById(loiId).orElse(null);
        if (loi == null || !TRANG_THAI_LOI_HOP_LE.contains(loi.getChiChu())) {
            ketQua.put("loi", "Lỗi được chọn không hợp lệ");
            return ketQua;
        }
        PhanTichSanPham phanTichSanPham = this.phanTichSanPhamRepository.findById(phanTichSanPhamId).orElseThrow();

        // nếu sản phẩm này trước đó chưa được tính (lỗi = 0) thì sau khi cập nhật sẽ được tính thêm -> không được vượt SL nhận
        boolean daDuocTinh =
            "true".equals(phanTichSanPham.getTrangThai()) && tongLoiHopLe(new ArrayList<>(phanTichSanPham.getPhanTichLois())) > 0;
        Integer daPhanTich = this.phanTichSanPhamRepository.countDaPhanTichCoLoiTheoPhanLoai(phanLoaiId);
        int slDaPhanTichSanPham = daPhanTich != null ? daPhanTich : 0;
        if (!daDuocTinh && slDaPhanTichSanPham >= slNhan) {
            ketQua.put("loi", "Sản phẩm này đã phân tích đủ " + slNhan + "/" + slNhan + ", không thể tính thêm");
            return ketQua;
        }

        this.phanTichLoiRepository.deleteItem(phanTichSanPhamId);
        PhanTichLoi phanTichLoi = new PhanTichLoi();
        phanTichLoi.setSoLuong(1);
        phanTichLoi.setNgayPhanTich(ZonedDateTime.now());
        phanTichLoi.setUsername(SecurityUtils.getCurrentUserLogin().orElse(null));
        phanTichLoi.setGhiChu(loi.getNhomLoi() != null ? loi.getNhomLoi().getTenNhomLoi() : null);
        phanTichLoi.setLoi(loi);
        phanTichLoi.setPhanTichSanPham(phanTichSanPham);
        this.phanTichLoiRepository.save(phanTichLoi);
        phanTichSanPham.setTrangThai("true");
        this.phanTichSanPhamRepository.save(phanTichSanPham);

        capNhatTienDoDon(donBaoHanhId, trangThaiHienTai, ketQua);
        ketQua.put("slDaPhanTichSanPham", this.phanTichSanPhamRepository.countDaPhanTichCoLoiTheoPhanLoai(phanLoaiId));
        ketQua.put("chiChu", loi.getChiChu());
        ketQua.put("tenLoi", loi.getTenLoi());
        return ketQua;
    }

    private static final List<String> TRANG_THAI_LOI_HOP_LE = List.of("Lỗi kỹ thuật", "Lỗi linh động");

    //☺ tiến độ + tổng lỗi từng dòng phân loại của 1 đơn (dialog Thông tin mã tiếp nhận)
    public List<Map<String, Object>> tienDoTheoPhanLoaiCuaDon(Long donBaoHanhId) {
        return this.phanTichLoiRepository.tienDoTheoPhanLoaiCuaDonNative(donBaoHanhId)
            .stream()
            .map(row -> {
                Map<String, Object> item = new HashMap<>();
                item.put("phanLoaiId", ((Number) row[0]).longValue());
                item.put("slDaPhanTich", ((Number) row[1]).intValue());
                item.put("loiKyThuat", ((Number) row[2]).intValue());
                item.put("loiLinhDong", ((Number) row[3]).intValue());
                return item;
            })
            .collect(Collectors.toList());
    }

    //☺ danh sách sản phẩm cần phân tích của đơn + tiến độ, gộp trong 1 request
    // (thay cho 3 request chi tiết / tình trạng / phân loại trả về entity lồng nhau + 1 request tiến độ)
    public List<Map<String, Object>> sanPhamPhanTichCuaDon(Long donBaoHanhId) {
        Map<Long, Map<String, Object>> tienDoMap = new HashMap<>();
        for (Map<String, Object> row : this.tienDoTheoPhanLoaiCuaDon(donBaoHanhId)) {
            tienDoMap.put((Long) row.get("phanLoaiId"), row);
        }
        List<Map<String, Object>> ketQua = new ArrayList<>();
        for (Object[] row : this.phanLoaiChiTietTiepNhanRepository.sanPhamPhanTichCuaDon(donBaoHanhId)) {
            Long phanLoaiId = (Long) row[0];

            Map<String, Object> tinhTrang = new HashMap<>();
            tinhTrang.put("id", row[2]);
            tinhTrang.put("tenTinhTrangPhanLoai", row[3]);

            Map<String, Object> phanLoai = new HashMap<>();
            phanLoai.put("id", phanLoaiId);
            phanLoai.put("soLuong", row[1]);
            phanLoai.put("danhSachTinhTrang", tinhTrang);

            Map<String, Object> sanPham = new HashMap<>();
            sanPham.put("id", row[4]);
            sanPham.put("name", row[5]);
            sanPham.put("sapCode", row[6]);
            sanPham.put("donVi", row[7]);

            Map<String, Object> tienDo = tienDoMap.get(phanLoaiId);
            Map<String, Object> item = new HashMap<>();
            item.put("id", phanLoaiId);
            item.put("slTiepNhan", row[1]);
            item.put("tinhTrang", row[3] != null ? row[3] : "");
            item.put("tenSanPham", row[5] != null ? row[5] : "");
            item.put("tenKho", row[8] != null ? row[8] : "Không xác định");
            item.put("sanPham", sanPham);
            item.put("phanLoaiChiTietTiepNhan", phanLoai);
            item.put("slDaPhanTich", tienDo != null ? tienDo.get("slDaPhanTich") : 0);
            item.put("loiKyThuat", tienDo != null ? tienDo.get("loiKyThuat") : 0);
            item.put("loiLinhDong", tienDo != null ? tienDo.get("loiLinhDong") : 0);
            ketQua.add(item);
        }
        return ketQua;
    }

    //☺ lỗi của mọi sản phẩm đã phân tích trong 1 dòng phân loại (dialog Phân tích chi tiết sản phẩm)
    public List<Map<String, Object>> loiTheoPhanLoai(Long phanLoaiId) {
        return this.phanTichLoiRepository.loiTheoPhanLoaiNative(phanLoaiId)
            .stream()
            .map(row -> {
                Map<String, Object> item = new HashMap<>();
                item.put("phanTichSanPhamId", ((Number) row[0]).longValue());
                item.put("tenLoi", row[1]);
                item.put("chiChu", row[2]);
                item.put("soLuong", ((Number) row[3]).intValue());
                return item;
            })
            .collect(Collectors.toList());
    }

    private boolean laLoiHopLe(PhanTichLoi phanTichLoi) {
        return (
            phanTichLoi != null &&
            phanTichLoi.getLoi() != null &&
            phanTichLoi.getLoi().getId() != null &&
            phanTichLoi.getSoLuong() != null &&
            phanTichLoi.getSoLuong() > 0
        );
    }

    //☺ tổng số lượng lỗi hợp lệ (có mã lỗi và số lượng > 0)
    public int tongLoiHopLe(List<PhanTichLoi> phanTichLois) {
        if (phanTichLois == null) {
            return 0;
        }
        return phanTichLois.stream().filter(this::laLoiHopLe).mapToInt(PhanTichLoi::getSoLuong).sum();
    }

    //☺ lưu sản phẩm phân tích và lỗi của nó trong cùng 1 transaction (không còn sản phẩm có lỗi = 0)
    // Trả về map kết quả; có key "loi" nếu bị từ chối (không lưu gì)
    public Map<String, Object> khaiBaoLoiSanPham(PhanTichSanPham phanTichSanPham, List<PhanTichLoi> phanTichLois) {
        Map<String, Object> ketQua = new HashMap<>();
        Long phanLoaiId = phanTichSanPham.getPhanLoaiChiTietTiepNhan().getId();

        // 1 + 2. khóa theo thứ tự phân loại -> đơn
        List<Object[]> thongTin = this.phanLoaiChiTietTiepNhanRepository.khoaThongTinPhanLoai(phanLoaiId);
        if (thongTin.isEmpty()) {
            ketQua.put("loi", "Không tìm thấy sản phẩm tiếp nhận");
            return ketQua;
        }
        Long donBaoHanhId = ((Number) thongTin.get(0)[0]).longValue();
        int slNhan = thongTin.get(0)[1] != null ? ((Number) thongTin.get(0)[1]).intValue() : 0;
        String trangThaiHienTai = this.donBaoHanhRepository.khoaVaLayTrangThai(donBaoHanhId);

        // chặn phân tích vượt SL nhận (2 người cùng phân tích chiếc cuối cùng)
        Integer daPhanTich = this.phanTichSanPhamRepository.countDaPhanTichCoLoiTheoPhanLoai(phanLoaiId);
        int slDaPhanTichSanPham = daPhanTich != null ? daPhanTich : 0;
        if (slDaPhanTichSanPham >= slNhan) {
            ketQua.put("loi", "Sản phẩm này đã phân tích đủ " + slNhan + "/" + slNhan + " (có thể người khác vừa lưu)");
            return ketQua;
        }

        PhanTichSanPham saved = this.phanTichSanPhamRepository.save(phanTichSanPham);
        for (PhanTichLoi phanTichLoi : phanTichLois) {
            if (laLoiHopLe(phanTichLoi)) {
                phanTichLoi.setPhanTichSanPham(saved);
                this.phanTichLoiRepository.save(phanTichLoi);
            }
        }
        capNhatTienDoDon(donBaoHanhId, trangThaiHienTai, ketQua);
        ketQua.put("id", saved.getId());
        ketQua.put("slDaPhanTichSanPham", slDaPhanTichSanPham + 1);
        return ketQua;
    }

    //☺ cập nhật thông tin khai báo lỗi
    public void updatePhanTichLoi(List<PhanTichLoi> phanTichLoiList) {
        for (PhanTichLoi phanTichLoi : phanTichLoiList) {
            this.phanTichLoiRepository.save(phanTichLoi);
        }
    }

    // ☺ xoa thong tin khai bao loi
    // trả về false nếu không tìm thấy bản ghi phân tích sản phẩm
    public boolean deleteItem(Long id) {
        // khóa theo cùng thứ tự với lúc lưu (phân loại -> đơn), trước mọi câu đọc thường
        Long phanLoaiId = this.phanTichSanPhamRepository.khoaPhanLoaiIdCuaPhanTich(id);
        if (phanLoaiId == null) {
            return false;
        }
        List<Object[]> thongTin = this.phanLoaiChiTietTiepNhanRepository.khoaThongTinPhanLoai(phanLoaiId);
        Long donBaoHanhId = thongTin.isEmpty() ? null : ((Number) thongTin.get(0)[0]).longValue();
        String trangThaiHienTai = donBaoHanhId != null ? this.donBaoHanhRepository.khoaVaLayTrangThai(donBaoHanhId) : null;

        this.phanTichLoiRepository.deleteItem(id);
        this.phanTichSanPhamRepository.deleteById(id);
        if (donBaoHanhId != null) {
            capNhatTienDoDon(donBaoHanhId, trangThaiHienTai, new HashMap<>());
        }
        return true;
    }

    //☺ Lấy danh sách phân tích lỗi theo phân tích sản phẩm id
    public List<PhanTichLoi> getByPhanTichSanPhamId(Long id) {
        List<PhanTichLoi> phanTichLoiList = this.phanTichLoiRepository.findAllByPhanTichSanPhamId(id);
        return phanTichLoiList;
    }

    //☺ lấy biên bản Tiếp nhận theo đơn bảo hành
    //    public MaBienBan getBienBanTiepNhanByDonBaoHanhId(Long id) {
    //        MaBienBan maBienBan = this.maBienBanRepository.getBienBanTiepNhanByDonBaoHanhId(id);
    //        return maBienBan;
    //    }
    public MaBienBan getBienBanTiepNhanByDonBaoHanhId(Long id) {
        List<MaBienBan> list = maBienBanRepository.getBienBanTiepNhanByDonBaoHanhId(id);
        return list.isEmpty() ? null : list.get(0);
    }

    //☺ lấy biên bản kiểm nghiệm theo đơn bảo hành
    public List<MaBienBan> getBienBanKiemNghiemByDonBaoHanhId(Long id) {
        List<MaBienBan> maBienBan = this.maBienBanRepository.getBienBanKiemNghiemByDonBaoHanhId(id);
        return maBienBan;
    }

    //☺ lấy biên bản thanh lý theo đơn bảo hành
    public List<MaBienBan> getBienBanByDonBaoHanhId(Long id) {
        List<MaBienBan> maBienBan = this.maBienBanRepository.getBienBanByDonBaoHanhId(id);
        return maBienBan;
    }

    // * Chi tiết đơn bảo hành
    // * ============================ Template Tổng hợp =================================
    // * Trang chủ
    //☺ lấy danh sách tất cả các đơn bảo hành
    // * Chi tiết đơn bảo hành
    // * ============================ Quản lý sản phẩm ==================================
    //☺ Cập nhật thông tin từng sản phẩm
    public void PutSanPham(SanPham sanPham, Long id) {
        SanPham sanPham1 = this.sanPhamRepository.findById(id).orElse(null);
        if (sanPham1 == null) {
            this.sanPhamRepository.save(sanPham);
        } else {
            sanPham1.setName(sanPham.getName());
            sanPham1.setSapCode(sanPham.getSapCode());
            sanPham1.setRdCode(sanPham.getRdCode());
            sanPham1.setTenChungLoai(sanPham.getTenChungLoai());
            sanPham1.setDonVi(sanPham.getDonVi());
            sanPham1.setToSanXuat(sanPham.getToSanXuat());
            sanPham1.setPhanLoai(sanPham.getPhanLoai());
            sanPham1.setNhomSanPham(sanPham.getNhomSanPham());
            sanPham1.setKho(sanPham.getKho());
            sanPham1.setNganh(sanPham.getNganh());
            this.sanPhamRepository.save(sanPham1);
        }
    }

    //☺ Cập nhật toàn bộ danh sách sản phẩm
    public void PostSanPham(List<SanPham> sanPhams) {
        for (SanPham sanPham : sanPhams) {
            SanPham sanPham1 = this.sanPhamRepository.findById(sanPham.getId()).orElse(null);
            if (sanPham1 == null) {
                this.sanPhamRepository.save(sanPham);
            } else {
                sanPham1.setName(sanPham.getName());
                sanPham1.setSapCode(sanPham.getSapCode());
                sanPham1.setRdCode(sanPham.getRdCode());
                sanPham1.setTenChungLoai(sanPham.getTenChungLoai());
                sanPham1.setDonVi(sanPham.getDonVi());
                sanPham1.setToSanXuat(sanPham.getToSanXuat());
                sanPham1.setPhanLoai(sanPham.getPhanLoai());
                sanPham1.setNhomSanPham(sanPham.getNhomSanPham());
                sanPham1.setKho(sanPham.getKho());
                sanPham1.setNganh(sanPham.getNganh());
                this.sanPhamRepository.save(sanPham1);
            }
        }
    }

    // lay danh sách tên biên bản
    public List<MaBienBan> maBienBanList() {
        List<MaBienBan> maBienBanList = this.maBienBanRepository.findAll();
        return maBienBanList;
    }

    // * ---------------------------------------- Tổng hợp ----------------------------------
    // * tổng hợp danh sách theo tháng hiện tại
    public List<TongHopResponse> tongHop(String startDate, String endDate) {
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);

        // Chuyển sang LocalDateTime để bao phủ toàn bộ ngày
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String startDateStr = startDate + " 00:00:00";
        String endDateStr = endDate + " 23:59:59";

        return phanTichLoiRepository.tongHop(startDateStr, endDateStr);
    }

    // * tìm kiếm theo khoảng thời gian
    //    public List<TongHopResponse> searchTongHopByTime(DateTimeSearchDTO request) {
    //        List<TongHopResponse> list =
    //            this.phanTichLoiRepository.tongHop(request.getStartDate() + "T00:00:00", request.getEndDate() + "T23:59:59");
    //        return list;
    //    }

    // * Tổng hợp tính toán
    public List<TongHopResponse> tongHopCaculate() {
        LocalDate date = LocalDate.now();
        LocalDate firstDay = LocalDate.of(LocalDate.now().getYear(), LocalDate.now().getMonth(), 1);
        List<TongHopResponse> list =
            this.phanTichLoiRepository.tongHopCaculate(firstDay.toString() + "T00:00:00", date.toString() + "T23:59:59");
        return list;
    }

    // * search Tong hop caculate
    public List<TongHopResponse> searchTongHopCaculate(DateTimeSearchDTO request) {
        List<TongHopResponse> list =
            this.phanTichLoiRepository.tongHopCaculate(request.getStartDate() + "T00:00:00", request.getEndDate() + "T23:59:59");
        return list;
    }

    public List<DonBaoHanhResponse> ExportListDonBaoHanh(DateTimeSearchDTO request) {
        List<DonBaoHanhResponse> donBaoHanhResponses =
            this.donBaoHanhRepository.ExportListDonBaoHanh(request.getStartDate() + "T00:00:00", request.getEndDate() + "T23:59:59");
        return donBaoHanhResponses;
    }

    //☺ ExportListChiTietDonBaoHanh
    public List<SanPhamResponse> ExportListChiTietDonBaoHanh(DateTimeSearchDTO request) {
        List<SanPhamResponse> sanPhamResponses =
            this.donBaoHanhRepository.ExportListChiTietDonBaoHanh(request.getStartDate() + "T00:00:00", request.getEndDate() + "T23:59:59");
        return sanPhamResponses;
    }

    //☺ExportPhanLoaiChiTietDonBaoHanh
    public List<PhanLoaiChiTietDonBaoHanhResponse> ExportPhanLoaiChiTietDonBaoHanh(DateTimeSearchDTO request) {
        List<PhanLoaiChiTietDonBaoHanhResponse> phanLoaiChiTietDonBaoHanhResponses =
            this.phanLoaiChiTietTiepNhanRepository.ExportPhanLoaiChiTietDonBaoHanh(
                    request.getStartDate() + "T00:00:00",
                    request.getEndDate() + "T23:59:59"
                );
        return phanLoaiChiTietDonBaoHanhResponses;
    }

    //☺ Xuất file excel format mới
    public List<TongHopNewResponse> tongHopNew(DateTimeSearchDTO request) {
        List<TongHopNewResponse> sanPhamResponses =
            this.phanTichLoiRepository.tongHopNew(request.getStartDate() + "T00:00:00", request.getEndDate() + "T23:59:59");
        return sanPhamResponses;
    }

    // * --------------------- San pham -----------------
    //☺ lay danh sach san pham
    public List<SanPhamResponse> getListSanPham() {
        List<SanPhamResponse> list = this.sanPhamRepository.getListSanPham();
        return list;
    }

    //danh sach loi phan tich
    public List<Loi> getLoiByTrangThai(String trangThai) {
        return loiRepository.findByTrangThai(trangThai);
    }

    //Tinh toan tong loi linh dong loi ky thuat
    public Response caculateErrors(Long id) {
        Response response = new Response(0, 0);
        Integer loiKyThuat = 0;
        Integer loiLinhDong = 0;
        List<PhanTichSanPham> phanTichSanPhamList = this.phanTichSanPhamRepository.findAllByPhanLoaiChiTietTiepNhanId(id);
        for (PhanTichSanPham phanTichSanPham : phanTichSanPhamList) {
            List<PhanTichLoi> phanTichLois = this.phanTichLoiRepository.findAllByPhanTichSanPhamId(phanTichSanPham.getId());
            for (PhanTichLoi phanTichLoi : phanTichLois) {
                if (phanTichLoi.getGhiChu().equals("Lỗi kỹ thuật") && phanTichLoi.getSoLuong() != null) {
                    loiKyThuat++;
                } else if (phanTichLoi.getGhiChu().equals("Lỗi linh động") && phanTichLoi.getSoLuong() != null) {
                    loiLinhDong++;
                }
            }
        }
        response.setLoiKyThuat(loiKyThuat);
        response.setLoiLinhDong(loiLinhDong);
        return response;
    }

    // * ------------------------------------- danh sách xuất kho --------------------------------------
    //☺ get all data
    public List<DanhSachXuatKho> getDataDsXuatKho() {
        List<DanhSachXuatKho> list = this.danhSachXuatKhoRepository.findAll();
        return list;
    }

    //☺ insert data danh sách xuất kho
    public void insertDsXuatKho(DanhSachXuatKho request) {
        this.danhSachXuatKhoRepository.save(request);
    }

    //☺ update data danh sách xuất kho
    public void updateDsXuatKho(DanhSachXuatKho request) {
        DanhSachXuatKho response = this.danhSachXuatKhoRepository.findById(request.getId()).orElse(null);
        if (response == null) {
            System.out.println("Không tìm thấy dữ liệu");
        } else {
            response.setTimeUpdate(request.getTimeUpdate());
            response.setUser(request.getUser());
            response.setNumberOfUpdate(request.getNumberOfUpdate());
            this.danhSachXuatKhoRepository.save(response);
        }
    }

    // * ------------------- Chi tiet xuat kho --------------------------------
    //☺ view data chi tiet xuat kho
    public List<ChiTietXuatKhoResponse> getAllDataChiTietXuatKho(Long id) {
        List<ChiTietXuatKhoResponse> list = this.chiTietXuatKhoRepository.getAll(id);
        return list;
    }

    // ☺ insert/ update
    public void updateChiTietXuatKho(ChiTietXuatKhoDTO request) {
        if (request.getType().equals("insert")) {
            DanhSachXuatKho item = new DanhSachXuatKho();
            item.setMonth(request.getMonth());
            item.setYear(request.getYear());
            item.setUser(request.getUser());
            item.setTimeCreate(request.getTimeUpdate());
            item.setTimeUpdate(request.getTimeUpdate());
            item.setNumberOfUpdate(request.getNumberOfUpdate());
            this.danhSachXuatKhoRepository.save(item);
            for (ChiTietXuatKho chiTietXuatKho : request.getChiTietXuatKho()) {
                chiTietXuatKho.setDanhSachXuatKhoId(item.getId());
                this.chiTietXuatKhoRepository.save(chiTietXuatKho);
            }
        } else if (request.getType().equals("update")) {
            this.chiTietXuatKhoRepository.deleteByDanhSachXuatKhoId(request.getId());
            DanhSachXuatKho response = this.danhSachXuatKhoRepository.findById(request.getId()).orElse(null);
            response.setUser(request.getUser());
            response.setTimeUpdate(request.getTimeUpdate());
            response.setNumberOfUpdate(request.getNumberOfUpdate());
            this.danhSachXuatKhoRepository.save(response);
            for (ChiTietXuatKho chiTietXuatKho : request.getChiTietXuatKho()) {
                chiTietXuatKho.setDanhSachXuatKhoId(response.getId());
                this.chiTietXuatKhoRepository.save(chiTietXuatKho);
            }
        }
    }

    //☺ Lấy danh sách sản phẩm gốc
    public List<TongHopNewResponse> getListSanPhamOrigin() {
        List<TongHopNewResponse> list = this.sanPhamRepository.getDataInfo();
        return list;
    }

    //☺ Lấy danh sách xuất kho theo tháng năm
    public List<TongHopNewResponse> getXuatKhoList(MonthYearDTO request) {
        List<TongHopNewResponse> list = new ArrayList<>();

        list = this.chiTietXuatKhoRepository.getDataInfo(request.getMonth(), request.getYear());

        return list;
    }

    // ? xoa don bao hanh
    @Transactional
    public void deleteError(Long idDBH) {
        try {
            List<Long> idCTTN = chiTietSanPhamTiepNhanRepository.findIdByDonBaoHanhId(idDBH);
            List<Long> idPLCTTN = phanLoaiChiTietTiepNhanRepository.findIdByDonBaoHanhId(idDBH);
            List<Long> idPTSP = phanTichSanPhamRepository.findIdByDonBaoHanhId(idDBH);

            for (Long id : idPTSP) {
                phanTichLoiRepository.deleteByPhanTichSanPhamId(id);
            }

            for (Long id : idPLCTTN) {
                phanTichSanPhamRepository.deleteByPhanLoaiChiTietTiepNhanId(id);
            }

            for (Long id : idCTTN) {
                phanLoaiChiTietTiepNhanRepository.deleteByChiTietSanPhamTiepNhanId(id);
            }

            chiTietSanPhamTiepNhanRepository.deleteByDonBaoHanhId(idDBH);

            danhSachBienBanRepository.deleteByDonBaoHanhId(idDBH);

            donBaoHanhRepository.deleteById(idDBH);
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }
}
