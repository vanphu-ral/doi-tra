package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.PhanTichSanPham;
import java.util.List;
import javax.transaction.Transactional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data SQL repository for the PhanTichSanPham entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PhanTichSanPhamRepository extends JpaRepository<PhanTichSanPham, Long> {
    public List<PhanTichSanPham> findAllByPhanLoaiChiTietTiepNhanId(Long id);

    void deleteByPhanLoaiChiTietTiepNhanId(Long id);

    @Query(
        "SELECT pt.id FROM PhanTichSanPham pt " +
        "JOIN pt.phanLoaiChiTietTiepNhan pl " +
        "JOIN pl.chiTietSanPhamTiepNhan ct " +
        "WHERE ct.donBaoHanh.id = :donBaoHanhId"
    )
    List<Long> findIdByDonBaoHanhId(@Param("donBaoHanhId") Long donBaoHanhId);

    // Số sản phẩm đã phân tích (cột "Đã xử lý") của 1 đơn: chỉ đếm sản phẩm có ít nhất 1 lỗi kỹ thuật / linh động.
    // Cùng cách tính với dialog Thông tin mã tiếp nhận.
    @Query(
        value = "SELECT COUNT(DISTINCT pt.id) " +
        "FROM phan_tich_san_pham pt " +
        "JOIN phan_loai_chi_tiet_tiep_nhan pl ON pt.phan_loai_chi_tiet_tiep_nhan_id = pl.id " +
        "JOIN chi_tiet_san_pham_tiep_nhan ct ON pl.chi_tiet_san_pham_tiep_nhan_id = ct.id " +
        "JOIN phan_tich_loi l ON l.phan_tich_san_pham_id = pt.id " +
        "JOIN loi lo ON lo.id = l.loi_id " +
        "WHERE ct.don_bao_hanh_id = :donBaoHanhId " +
        "AND pt.trang_thai = 'true' " +
        "AND pl.so_luong IS NOT NULL AND pl.so_luong > 0 " +
        "AND (pl.danh_sach_tinh_trang_id = 1 OR pl.danh_sach_tinh_trang_id = 2) " +
        "AND l.so_luong > 0 AND lo.chi_chu IN ('Lỗi kỹ thuật', 'Lỗi linh động')",
        nativeQuery = true
    )
    Integer countDaPhanTichCoLoi(@Param("donBaoHanhId") Long donBaoHanhId);

    // Số sản phẩm đã phân tích có lỗi của 1 dòng phân loại (để chặn phân tích vượt SL nhận)
    @Query(
        value = "SELECT COUNT(DISTINCT pt.id) " +
        "FROM phan_tich_san_pham pt " +
        "JOIN phan_tich_loi l ON l.phan_tich_san_pham_id = pt.id " +
        "JOIN loi lo ON lo.id = l.loi_id " +
        "WHERE pt.phan_loai_chi_tiet_tiep_nhan_id = :phanLoaiId " +
        "AND pt.trang_thai = 'true' " +
        "AND l.so_luong > 0 AND lo.chi_chu IN ('Lỗi kỹ thuật', 'Lỗi linh động')",
        nativeQuery = true
    )
    Integer countDaPhanTichCoLoiTheoPhanLoai(@Param("phanLoaiId") Long phanLoaiId);

    // Lấy id phân loại của 1 bản ghi phân tích, khóa chia sẻ (S) để giữ đúng thứ tự khóa khi xóa
    @Query(value = "SELECT phan_loai_chi_tiet_tiep_nhan_id FROM phan_tich_san_pham WHERE id = :id LOCK IN SHARE MODE", nativeQuery = true)
    Long khoaPhanLoaiIdCuaPhanTich(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query("DELETE FROM PhanTichSanPham p WHERE p.phanLoaiChiTietTiepNhan.id IN :phanLoaiIds")
    void deletePhanTichByPhanLoaiIds(@Param("phanLoaiIds") List<Long> phanLoaiIds);
}
