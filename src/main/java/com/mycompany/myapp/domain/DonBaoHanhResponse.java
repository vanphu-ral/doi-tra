package com.mycompany.myapp.domain;

public interface DonBaoHanhResponse {
    Long getId();
    String getMaTiepNhan(); // ****
    String getNgayTiepNhan(); // ****
    String getTrangThai(); // ****
    String getNhanVienGiaoHang(); // ****
    String getNgaykhkb();
    String getNguoiTaoDon(); // ****
    Integer getSlTiepNhan();
    Integer getSlDaPhanTich();
    String getGhiChu();
    String getNgayTraBienBan(); // ****
    String getTenKhachHang(); // ****
    Integer getSlDaPhanLoai();
    Integer getSlSanPham();
    Integer getSlPhanTich(); // SL cần phân tích (Đổi mới + Sửa chữa)
    Integer getTienDo();
    String getDiaChi();
    String getMaKhachHang(); // ****
    String getNhomKhachHang(); // ****
    String getTinhThanh(); // ****
    String getNgayTaoDon(); // ****
    String getTongTiepNhan(); // ****
    String getNguoiNhan();
}
