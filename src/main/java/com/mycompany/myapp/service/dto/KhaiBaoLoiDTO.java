package com.mycompany.myapp.service.dto;

import com.mycompany.myapp.domain.PhanTichLoi;
import com.mycompany.myapp.domain.PhanTichSanPham;
import java.util.List;

/**
 * Lưu 1 sản phẩm phân tích cùng danh sách lỗi của nó trong 1 request (1 transaction).
 */
public class KhaiBaoLoiDTO {

    private PhanTichSanPham phanTichSanPham;
    private List<PhanTichLoi> phanTichLois;

    public PhanTichSanPham getPhanTichSanPham() {
        return phanTichSanPham;
    }

    public void setPhanTichSanPham(PhanTichSanPham phanTichSanPham) {
        this.phanTichSanPham = phanTichSanPham;
    }

    public List<PhanTichLoi> getPhanTichLois() {
        return phanTichLois;
    }

    public void setPhanTichLois(List<PhanTichLoi> phanTichLois) {
        this.phanTichLois = phanTichLois;
    }
}
