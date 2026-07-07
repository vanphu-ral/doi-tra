package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.NhomLoi;
import com.mycompany.myapp.repository.NhomLoiRepository;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.NhomLoi}.
 */
@Tag(name = "Nhóm lỗi", description = "API quản lý nhóm lỗi sản phẩm")
@RestController
@RequestMapping("/api")
@Transactional
public class NhomLoiResource {

    //    private final Logger log = LoggerFactory.getLogger(NhomLoiResource.class);

    private static final String ENTITY_NAME = "nhomLoi";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final NhomLoiRepository nhomLoiRepository;

    public NhomLoiResource(NhomLoiRepository nhomLoiRepository) {
        this.nhomLoiRepository = nhomLoiRepository;
    }

    /**
     * {@code POST  /nhom-lois} : Create a new nhomLoi.
     *
     * @param nhomLoi the nhomLoi to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new nhomLoi, or with status {@code 400 (Bad Request)} if the nhomLoi has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(summary = "Tạo mới nhóm lỗi", description = "Tạo mới một bản ghi nhóm lỗi. Trả về lỗi 400 nếu bản ghi đã có ID.")
    @ApiResponse(responseCode = "201", description = "Tạo thành công")
    @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    @PostMapping("/nhom-lois")
    public ResponseEntity<NhomLoi> createNhomLoi(@RequestBody NhomLoi nhomLoi) throws URISyntaxException {
        //        log.debug("REST request to save NhomLoi : {}", nhomLoi);
        if (nhomLoi.getId() != null) {
            throw new BadRequestAlertException("A new nhomLoi cannot already have an ID", ENTITY_NAME, "idexists");
        }
        NhomLoi result = nhomLoiRepository.save(nhomLoi);
        return ResponseEntity
            .created(new URI("/api/nhom-lois/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /nhom-lois/:id} : Updates an existing nhomLoi.
     *
     * @param id the id of the nhomLoi to save.
     * @param nhomLoi the nhomLoi to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated nhomLoi,
     * or with status {@code 400 (Bad Request)} if the nhomLoi is not valid,
     * or with status {@code 500 (Internal Server Error)} if the nhomLoi couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(summary = "Cập nhật nhóm lỗi", description = "Cập nhật toàn bộ thông tin nhóm lỗi theo ID.")
    @ApiResponse(responseCode = "200", description = "Cập nhật thành công")
    @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @PutMapping("/nhom-lois/{id}")
    public ResponseEntity<NhomLoi> updateNhomLoi(
        @Parameter(description = "ID nhóm lỗi") @PathVariable(value = "id", required = false) final Long id,
        @RequestBody NhomLoi nhomLoi
    ) throws URISyntaxException {
        //        log.debug("REST request to update NhomLoi : {}, {}", id, nhomLoi);
        if (nhomLoi.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, nhomLoi.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!nhomLoiRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        NhomLoi result = nhomLoiRepository.save(nhomLoi);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, nhomLoi.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /nhom-lois/:id} : Partial updates given fields of an existing nhomLoi, field will ignore if it is null
     *
     * @param id the id of the nhomLoi to save.
     * @param nhomLoi the nhomLoi to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated nhomLoi,
     * or with status {@code 400 (Bad Request)} if the nhomLoi is not valid,
     * or with status {@code 404 (Not Found)} if the nhomLoi is not found,
     * or with status {@code 500 (Internal Server Error)} if the nhomLoi couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(summary = "Cập nhật một phần nhóm lỗi", description = "Chỉ cập nhật các trường được gửi lên, bỏ qua các trường null.")
    @ApiResponse(responseCode = "200", description = "Cập nhật thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @PatchMapping(value = "/nhom-lois/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<NhomLoi> partialUpdateNhomLoi(
        @Parameter(description = "ID nhóm lỗi") @PathVariable(value = "id", required = false) final Long id,
        @RequestBody NhomLoi nhomLoi
    ) throws URISyntaxException {
        //        log.debug("REST request to partial update NhomLoi partially : {}, {}", id, nhomLoi);
        if (nhomLoi.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, nhomLoi.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!nhomLoiRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<NhomLoi> result = nhomLoiRepository
            .findById(nhomLoi.getId())
            .map(existingNhomLoi -> {
                if (nhomLoi.getMaNhomLoi() != null) {
                    existingNhomLoi.setMaNhomLoi(nhomLoi.getMaNhomLoi());
                }
                if (nhomLoi.getTenNhomLoi() != null) {
                    existingNhomLoi.setTenNhomLoi(nhomLoi.getTenNhomLoi());
                }
                if (nhomLoi.getNgayTao() != null) {
                    existingNhomLoi.setNgayTao(nhomLoi.getNgayTao());
                }
                if (nhomLoi.getNgayCapNhat() != null) {
                    existingNhomLoi.setNgayCapNhat(nhomLoi.getNgayCapNhat());
                }
                if (nhomLoi.getUsername() != null) {
                    existingNhomLoi.setUsername(nhomLoi.getUsername());
                }
                if (nhomLoi.getGhiChu() != null) {
                    existingNhomLoi.setGhiChu(nhomLoi.getGhiChu());
                }
                if (nhomLoi.getTrangThai() != null) {
                    existingNhomLoi.setTrangThai(nhomLoi.getTrangThai());
                }

                return existingNhomLoi;
            })
            .map(nhomLoiRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, nhomLoi.getId().toString())
        );
    }

    /**
     * {@code GET  /nhom-lois} : get all the nhomLois.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of nhomLois in body.
     */
    @Operation(summary = "Lấy danh sách nhóm lỗi", description = "Trả về toàn bộ danh sách nhóm lỗi.")
    @ApiResponse(responseCode = "200", description = "Thành công")
    @GetMapping("/nhom-lois")
    public List<NhomLoi> getAllNhomLois() {
        //        log.debug("REST request to get all NhomLois");
        return nhomLoiRepository.findAll();
    }

    /**
     * {@code GET  /nhom-lois/:id} : get the "id" nhomLoi.
     *
     * @param id the id of the nhomLoi to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the nhomLoi, or with status {@code 404 (Not Found)}.
     */
    @Operation(summary = "Lấy chi tiết nhóm lỗi", description = "Lấy thông tin chi tiết nhóm lỗi theo ID.")
    @ApiResponse(responseCode = "200", description = "Thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @GetMapping("/nhom-lois/{id}")
    public ResponseEntity<NhomLoi> getNhomLoi(@Parameter(description = "ID nhóm lỗi") @PathVariable Long id) {
        //        log.debug("REST request to get NhomLoi : {}", id);
        Optional<NhomLoi> nhomLoi = nhomLoiRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(nhomLoi);
    }

    /**
     * {@code DELETE  /nhom-lois/:id} : delete the "id" nhomLoi.
     *
     * @param id the id of the nhomLoi to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @Operation(summary = "Xóa nhóm lỗi", description = "Xóa nhóm lỗi theo ID.")
    @ApiResponse(responseCode = "204", description = "Xóa thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @DeleteMapping("/nhom-lois/{id}")
    public ResponseEntity<Void> deleteNhomLoi(@Parameter(description = "ID nhóm lỗi") @PathVariable Long id) {
        //        log.debug("REST request to delete NhomLoi : {}", id);
        nhomLoiRepository.deleteById(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
            .build();
    }
}
