package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.PhanTichSanPham;
import com.mycompany.myapp.repository.PhanTichSanPhamRepository;
import com.mycompany.myapp.web.rest.errors.BadRequestAlertException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mycompany.myapp.domain.PhanTichSanPham}.
 */
@Tag(name = "Phân tích sản phẩm", description = "API quản lý kết quả phân tích sản phẩm tiếp nhận")
@RestController
@RequestMapping("/api")
@Transactional
public class PhanTichSanPhamResource {

    //    private final Logger log = LoggerFactory.getLogger(PhanTichSanPhamResource.class);

    private static final String ENTITY_NAME = "phanTichSanPham";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final PhanTichSanPhamRepository phanTichSanPhamRepository;

    public PhanTichSanPhamResource(PhanTichSanPhamRepository phanTichSanPhamRepository) {
        this.phanTichSanPhamRepository = phanTichSanPhamRepository;
    }

    /**
     * {@code POST  /phan-tich-san-phams} : Create a new phanTichSanPham.
     *
     * @param phanTichSanPham the phanTichSanPham to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new phanTichSanPham, or with status {@code 400 (Bad Request)} if the phanTichSanPham has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(
        summary = "Tạo mới phân tích sản phẩm",
        description = "Tạo mới một bản ghi phân tích sản phẩm. Trả về lỗi 400 nếu bản ghi đã có ID."
    )
    @ApiResponse(responseCode = "201", description = "Tạo thành công")
    @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    @PostMapping("/phan-tich-san-phams")
    public ResponseEntity<PhanTichSanPham> createPhanTichSanPham(@RequestBody PhanTichSanPham phanTichSanPham) throws URISyntaxException {
        //        log.debug("REST request to save PhanTichSanPham : {}", phanTichSanPham);
        if (phanTichSanPham.getId() != null) {
            throw new BadRequestAlertException("A new phanTichSanPham cannot already have an ID", ENTITY_NAME, "idexists");
        }
        PhanTichSanPham result = phanTichSanPhamRepository.save(phanTichSanPham);
        return ResponseEntity
            .created(new URI("/api/phan-tich-san-phams/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /phan-tich-san-phams/:id} : Updates an existing phanTichSanPham.
     *
     * @param id the id of the phanTichSanPham to save.
     * @param phanTichSanPham the phanTichSanPham to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated phanTichSanPham,
     * or with status {@code 400 (Bad Request)} if the phanTichSanPham is not valid,
     * or with status {@code 500 (Internal Server Error)} if the phanTichSanPham couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(summary = "Cập nhật phân tích sản phẩm", description = "Cập nhật toàn bộ thông tin phân tích sản phẩm theo ID.")
    @ApiResponse(responseCode = "200", description = "Cập nhật thành công")
    @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @PutMapping("/phan-tich-san-phams/{id}")
    public ResponseEntity<PhanTichSanPham> updatePhanTichSanPham(
        @Parameter(description = "ID phân tích sản phẩm") @PathVariable(value = "id", required = false) final Long id,
        @RequestBody PhanTichSanPham phanTichSanPham
    ) throws URISyntaxException {
        //        log.debug("REST request to update PhanTichSanPham : {}, {}", id, phanTichSanPham);
        if (phanTichSanPham.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, phanTichSanPham.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!phanTichSanPhamRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        PhanTichSanPham result = phanTichSanPhamRepository.save(phanTichSanPham);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, phanTichSanPham.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /phan-tich-san-phams/:id} : Partial updates given fields of an existing phanTichSanPham, field will ignore if it is null
     *
     * @param id the id of the phanTichSanPham to save.
     * @param phanTichSanPham the phanTichSanPham to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated phanTichSanPham,
     * or with status {@code 400 (Bad Request)} if the phanTichSanPham is not valid,
     * or with status {@code 404 (Not Found)} if the phanTichSanPham is not found,
     * or with status {@code 500 (Internal Server Error)} if the phanTichSanPham couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(
        summary = "Cập nhật một phần phân tích sản phẩm",
        description = "Chỉ cập nhật các trường được gửi lên, bỏ qua các trường null."
    )
    @ApiResponse(responseCode = "200", description = "Cập nhật thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @PatchMapping(value = "/phan-tich-san-phams/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<PhanTichSanPham> partialUpdatePhanTichSanPham(
        @Parameter(description = "ID phân tích sản phẩm") @PathVariable(value = "id", required = false) final Long id,
        @RequestBody PhanTichSanPham phanTichSanPham
    ) throws URISyntaxException {
        //        log.debug("REST request to partial update PhanTichSanPham partially : {}, {}", id, phanTichSanPham);
        if (phanTichSanPham.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, phanTichSanPham.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!phanTichSanPhamRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<PhanTichSanPham> result = phanTichSanPhamRepository
            .findById(phanTichSanPham.getId())
            .map(existingPhanTichSanPham -> {
                if (phanTichSanPham.getTenNhanVienPhanTich() != null) {
                    existingPhanTichSanPham.setTenNhanVienPhanTich(phanTichSanPham.getTenNhanVienPhanTich());
                }
                if (phanTichSanPham.getTheLoaiPhanTich() != null) {
                    existingPhanTichSanPham.setTheLoaiPhanTich(phanTichSanPham.getTheLoaiPhanTich());
                }
                if (phanTichSanPham.getLotNumber() != null) {
                    existingPhanTichSanPham.setLotNumber(phanTichSanPham.getLotNumber());
                }
                if (phanTichSanPham.getDetail() != null) {
                    existingPhanTichSanPham.setDetail(phanTichSanPham.getDetail());
                }
                if (phanTichSanPham.getSoLuong() != null) {
                    existingPhanTichSanPham.setSoLuong(phanTichSanPham.getSoLuong());
                }
                if (phanTichSanPham.getNgayKiemTra() != null) {
                    existingPhanTichSanPham.setNgayKiemTra(phanTichSanPham.getNgayKiemTra());
                }
                if (phanTichSanPham.getUsername() != null) {
                    existingPhanTichSanPham.setUsername(phanTichSanPham.getUsername());
                }
                if (phanTichSanPham.getNamSanXuat() != null) {
                    existingPhanTichSanPham.setNamSanXuat(phanTichSanPham.getNamSanXuat());
                }
                if (phanTichSanPham.getTrangThai() != null) {
                    existingPhanTichSanPham.setTrangThai(phanTichSanPham.getTrangThai());
                }

                return existingPhanTichSanPham;
            })
            .map(phanTichSanPhamRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, phanTichSanPham.getId().toString())
        );
    }

    /**
     * {@code GET  /phan-tich-san-phams} : get all the phanTichSanPhams.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of phanTichSanPhams in body.
     */
    @Operation(summary = "Lấy danh sách phân tích sản phẩm", description = "Trả về toàn bộ danh sách phân tích sản phẩm.")
    @ApiResponse(responseCode = "200", description = "Thành công")
    @GetMapping("/phan-tich-san-phams")
    public List<PhanTichSanPham> getAllPhanTichSanPhams() {
        //        log.debug("REST request to get all PhanTichSanPhams");
        return phanTichSanPhamRepository.findAll();
    }

    /**
     * {@code GET  /phan-tich-san-phams/:id} : get the "id" phanTichSanPham.
     *
     * @param id the id of the phanTichSanPham to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the phanTichSanPham, or with status {@code 404 (Not Found)}.
     */
    @Operation(summary = "Lấy chi tiết phân tích sản phẩm", description = "Lấy thông tin chi tiết phân tích sản phẩm theo ID.")
    @ApiResponse(responseCode = "200", description = "Thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @GetMapping("/phan-tich-san-phams/{id}")
    public ResponseEntity<PhanTichSanPham> getPhanTichSanPham(@Parameter(description = "ID phân tích sản phẩm") @PathVariable Long id) {
        //        log.debug("REST request to get PhanTichSanPham : {}", id);
        Optional<PhanTichSanPham> phanTichSanPham = phanTichSanPhamRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(phanTichSanPham);
    }

    /**
     * {@code DELETE  /phan-tich-san-phams/:id} : delete the "id" phanTichSanPham.
     *
     * @param id the id of the phanTichSanPham to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @Operation(summary = "Xóa phân tích sản phẩm", description = "Xóa phân tích sản phẩm theo ID.")
    @ApiResponse(responseCode = "204", description = "Xóa thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @DeleteMapping("/phan-tich-san-phams/{id}")
    public ResponseEntity<Void> deletePhanTichSanPham(@Parameter(description = "ID phân tích sản phẩm") @PathVariable Long id) {
        //        log.debug("REST request to delete PhanTichSanPham : {}", id);
        phanTichSanPhamRepository.deleteById(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
            .build();
    }
}
