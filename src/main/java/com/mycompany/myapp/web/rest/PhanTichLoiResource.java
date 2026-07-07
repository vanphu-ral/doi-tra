package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.PhanTichLoi;
import com.mycompany.myapp.repository.PhanTichLoiRepository;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.PhanTichLoi}.
 */
@Tag(name = "Phân tích lỗi", description = "API quản lý kết quả phân tích lỗi sản phẩm")
@RestController
@RequestMapping("/api")
@Transactional
public class PhanTichLoiResource {

    //    private final Logger log = LoggerFactory.getLogger(PhanTichLoiResource.class);

    private static final String ENTITY_NAME = "phanTichLoi";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final PhanTichLoiRepository phanTichLoiRepository;

    public PhanTichLoiResource(PhanTichLoiRepository phanTichLoiRepository) {
        this.phanTichLoiRepository = phanTichLoiRepository;
    }

    /**
     * {@code POST  /phan-tich-lois} : Create a new phanTichLoi.
     *
     * @param phanTichLoi the phanTichLoi to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new phanTichLoi, or with status {@code 400 (Bad Request)} if the phanTichLoi has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(summary = "Tạo mới phân tích lỗi", description = "Tạo mới một bản ghi phân tích lỗi. Trả về lỗi 400 nếu bản ghi đã có ID.")
    @ApiResponse(responseCode = "201", description = "Tạo thành công")
    @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    @PostMapping("/phan-tich-lois")
    public ResponseEntity<PhanTichLoi> createPhanTichLoi(@RequestBody PhanTichLoi phanTichLoi) throws URISyntaxException {
        //        log.debug("REST request to save PhanTichLoi : {}", phanTichLoi);
        if (phanTichLoi.getId() != null) {
            throw new BadRequestAlertException("A new phanTichLoi cannot already have an ID", ENTITY_NAME, "idexists");
        }
        PhanTichLoi result = phanTichLoiRepository.save(phanTichLoi);
        return ResponseEntity
            .created(new URI("/api/phan-tich-lois/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /phan-tich-lois/:id} : Updates an existing phanTichLoi.
     *
     * @param id the id of the phanTichLoi to save.
     * @param phanTichLoi the phanTichLoi to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated phanTichLoi,
     * or with status {@code 400 (Bad Request)} if the phanTichLoi is not valid,
     * or with status {@code 500 (Internal Server Error)} if the phanTichLoi couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(summary = "Cập nhật phân tích lỗi", description = "Cập nhật toàn bộ thông tin phân tích lỗi theo ID.")
    @ApiResponse(responseCode = "200", description = "Cập nhật thành công")
    @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @PutMapping("/phan-tich-lois/{id}")
    public ResponseEntity<PhanTichLoi> updatePhanTichLoi(
        @Parameter(description = "ID phân tích lỗi") @PathVariable(value = "id", required = false) final Long id,
        @RequestBody PhanTichLoi phanTichLoi
    ) throws URISyntaxException {
        //        log.debug("REST request to update PhanTichLoi : {}, {}", id, phanTichLoi);
        if (phanTichLoi.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, phanTichLoi.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!phanTichLoiRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        PhanTichLoi result = phanTichLoiRepository.save(phanTichLoi);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, phanTichLoi.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /phan-tich-lois/:id} : Partial updates given fields of an existing phanTichLoi, field will ignore if it is null
     *
     * @param id the id of the phanTichLoi to save.
     * @param phanTichLoi the phanTichLoi to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated phanTichLoi,
     * or with status {@code 400 (Bad Request)} if the phanTichLoi is not valid,
     * or with status {@code 404 (Not Found)} if the phanTichLoi is not found,
     * or with status {@code 500 (Internal Server Error)} if the phanTichLoi couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(summary = "Cập nhật một phần phân tích lỗi", description = "Chỉ cập nhật các trường được gửi lên, bỏ qua các trường null.")
    @ApiResponse(responseCode = "200", description = "Cập nhật thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @PatchMapping(value = "/phan-tich-lois/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<PhanTichLoi> partialUpdatePhanTichLoi(
        @Parameter(description = "ID phân tích lỗi") @PathVariable(value = "id", required = false) final Long id,
        @RequestBody PhanTichLoi phanTichLoi
    ) throws URISyntaxException {
        //        log.debug("REST request to partial update PhanTichLoi partially : {}, {}", id, phanTichLoi);
        if (phanTichLoi.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, phanTichLoi.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!phanTichLoiRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<PhanTichLoi> result = phanTichLoiRepository
            .findById(phanTichLoi.getId())
            .map(existingPhanTichLoi -> {
                if (phanTichLoi.getSoLuong() != null) {
                    existingPhanTichLoi.setSoLuong(phanTichLoi.getSoLuong());
                }
                if (phanTichLoi.getNgayPhanTich() != null) {
                    existingPhanTichLoi.setNgayPhanTich(phanTichLoi.getNgayPhanTich());
                }
                if (phanTichLoi.getUsername() != null) {
                    existingPhanTichLoi.setUsername(phanTichLoi.getUsername());
                }
                if (phanTichLoi.getGhiChu() != null) {
                    existingPhanTichLoi.setGhiChu(phanTichLoi.getGhiChu());
                }

                return existingPhanTichLoi;
            })
            .map(phanTichLoiRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, phanTichLoi.getId().toString())
        );
    }

    /**
     * {@code GET  /phan-tich-lois} : get all the phanTichLois.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of phanTichLois in body.
     */
    @Operation(summary = "Lấy danh sách phân tích lỗi", description = "Trả về toàn bộ danh sách phân tích lỗi.")
    @ApiResponse(responseCode = "200", description = "Thành công")
    @GetMapping("/phan-tich-lois")
    public List<PhanTichLoi> getAllPhanTichLois() {
        //        log.debug("REST request to get all PhanTichLois");
        return phanTichLoiRepository.findAll();
    }

    /**
     * {@code GET  /phan-tich-lois/:id} : get the "id" phanTichLoi.
     *
     * @param id the id of the phanTichLoi to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the phanTichLoi, or with status {@code 404 (Not Found)}.
     */
    @Operation(summary = "Lấy chi tiết phân tích lỗi", description = "Lấy thông tin chi tiết phân tích lỗi theo ID.")
    @ApiResponse(responseCode = "200", description = "Thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @GetMapping("/phan-tich-lois/{id}")
    public ResponseEntity<PhanTichLoi> getPhanTichLoi(@Parameter(description = "ID phân tích lỗi") @PathVariable Long id) {
        //        log.debug("REST request to get PhanTichLoi : {}", id);
        Optional<PhanTichLoi> phanTichLoi = phanTichLoiRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(phanTichLoi);
    }

    /**
     * {@code DELETE  /phan-tich-lois/:id} : delete the "id" phanTichLoi.
     *
     * @param id the id of the phanTichLoi to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @Operation(summary = "Xóa phân tích lỗi", description = "Xóa phân tích lỗi theo ID.")
    @ApiResponse(responseCode = "204", description = "Xóa thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @DeleteMapping("/phan-tich-lois/{id}")
    public ResponseEntity<Void> deletePhanTichLoi(@Parameter(description = "ID phân tích lỗi") @PathVariable Long id) {
        //        log.debug("REST request to delete PhanTichLoi : {}", id);
        phanTichLoiRepository.deleteById(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
            .build();
    }
}
