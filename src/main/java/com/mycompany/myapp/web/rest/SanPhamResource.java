package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.SanPham;
import com.mycompany.myapp.repository.SanPhamRepository;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.SanPham}.
 */
@Tag(name = "Sản phẩm", description = "API quản lý danh mục sản phẩm")
@RestController
@RequestMapping("/api")
@Transactional
public class SanPhamResource {

    //    private final Logger log = LoggerFactory.getLogger(SanPhamResource.class);

    private static final String ENTITY_NAME = "sanPham";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final SanPhamRepository sanPhamRepository;

    public SanPhamResource(SanPhamRepository sanPhamRepository) {
        this.sanPhamRepository = sanPhamRepository;
    }

    /**
     * {@code POST  /san-phams} : Create a new sanPham.
     *
     * @param sanPham the sanPham to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new sanPham, or with status {@code 400 (Bad Request)} if the sanPham has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(summary = "Tạo mới sản phẩm", description = "Tạo mới một bản ghi sản phẩm. Trả về lỗi 400 nếu bản ghi đã có ID.")
    @ApiResponse(responseCode = "201", description = "Tạo thành công")
    @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    @PostMapping("/san-phams")
    public ResponseEntity<SanPham> createSanPham(@RequestBody SanPham sanPham) throws URISyntaxException {
        //        log.debug("REST request to save SanPham : {}", sanPham);
        if (sanPham.getId() != null) {
            throw new BadRequestAlertException("A new sanPham cannot already have an ID", ENTITY_NAME, "idexists");
        }
        SanPham result = sanPhamRepository.save(sanPham);
        return ResponseEntity
            .created(new URI("/api/san-phams/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /san-phams/:id} : Updates an existing sanPham.
     *
     * @param id the id of the sanPham to save.
     * @param sanPham the sanPham to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated sanPham,
     * or with status {@code 400 (Bad Request)} if the sanPham is not valid,
     * or with status {@code 500 (Internal Server Error)} if the sanPham couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(summary = "Cập nhật sản phẩm", description = "Cập nhật toàn bộ thông tin sản phẩm theo ID.")
    @ApiResponse(responseCode = "200", description = "Cập nhật thành công")
    @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @PutMapping("/san-phams/{id}")
    public ResponseEntity<SanPham> updateSanPham(
        @Parameter(description = "ID sản phẩm") @PathVariable(value = "id", required = false) final Long id,
        @RequestBody SanPham sanPham
    ) throws URISyntaxException {
        //        log.debug("REST request to update SanPham : {}, {}", id, sanPham);
        if (sanPham.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, sanPham.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!sanPhamRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        SanPham result = sanPhamRepository.save(sanPham);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, sanPham.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /san-phams/:id} : Partial updates given fields of an existing sanPham, field will ignore if it is null
     *
     * @param id the id of the sanPham to save.
     * @param sanPham the sanPham to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated sanPham,
     * or with status {@code 400 (Bad Request)} if the sanPham is not valid,
     * or with status {@code 404 (Not Found)} if the sanPham is not found,
     * or with status {@code 500 (Internal Server Error)} if the sanPham couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(summary = "Cập nhật một phần sản phẩm", description = "Chỉ cập nhật các trường được gửi lên, bỏ qua các trường null.")
    @ApiResponse(responseCode = "200", description = "Cập nhật thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @PatchMapping(value = "/san-phams/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<SanPham> partialUpdateSanPham(
        @Parameter(description = "ID sản phẩm") @PathVariable(value = "id", required = false) final Long id,
        @RequestBody SanPham sanPham
    ) throws URISyntaxException {
        //        log.debug("REST request to partial update SanPham partially : {}, {}", id, sanPham);
        if (sanPham.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, sanPham.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!sanPhamRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<SanPham> result = sanPhamRepository
            .findById(sanPham.getId())
            .map(existingSanPham -> {
                if (sanPham.getName() != null) {
                    existingSanPham.setName(sanPham.getName());
                }
                if (sanPham.getSapCode() != null) {
                    existingSanPham.setSapCode(sanPham.getSapCode());
                }
                if (sanPham.getRdCode() != null) {
                    existingSanPham.setRdCode(sanPham.getRdCode());
                }
                if (sanPham.getTenChungLoai() != null) {
                    existingSanPham.setTenChungLoai(sanPham.getTenChungLoai());
                }
                if (sanPham.getDonVi() != null) {
                    existingSanPham.setDonVi(sanPham.getDonVi());
                }
                if (sanPham.getToSanXuat() != null) {
                    existingSanPham.setToSanXuat(sanPham.getToSanXuat());
                }
                if (sanPham.getPhanLoai() != null) {
                    existingSanPham.setPhanLoai(sanPham.getPhanLoai());
                }

                return existingSanPham;
            })
            .map(sanPhamRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, sanPham.getId().toString())
        );
    }

    /**
     * {@code GET  /san-phams} : get all the sanPhams.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of sanPhams in body.
     */
    @Operation(summary = "Lấy danh sách sản phẩm", description = "Trả về toàn bộ danh sách sản phẩm.")
    @ApiResponse(responseCode = "200", description = "Thành công")
    @GetMapping("/san-phams")
    public List<SanPham> getAllSanPhams() {
        //        log.debug("REST request to get all SanPhams");
        return sanPhamRepository.findAll();
    }

    /**
     * {@code GET  /san-phams/:id} : get the "id" sanPham.
     *
     * @param id the id of the sanPham to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the sanPham, or with status {@code 404 (Not Found)}.
     */
    @Operation(summary = "Lấy chi tiết sản phẩm", description = "Lấy thông tin chi tiết sản phẩm theo ID.")
    @ApiResponse(responseCode = "200", description = "Thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @GetMapping("/san-phams/{id}")
    public ResponseEntity<SanPham> getSanPham(@Parameter(description = "ID sản phẩm") @PathVariable Long id) {
        //        log.debug("REST request to get SanPham : {}", id);
        Optional<SanPham> sanPham = sanPhamRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(sanPham);
    }

    /**
     * {@code DELETE  /san-phams/:id} : delete the "id" sanPham.
     *
     * @param id the id of the sanPham to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @Operation(summary = "Xóa sản phẩm", description = "Xóa sản phẩm theo ID.")
    @ApiResponse(responseCode = "204", description = "Xóa thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @DeleteMapping("/san-phams/{id}")
    public ResponseEntity<Void> deleteSanPham(@Parameter(description = "ID sản phẩm") @PathVariable Long id) {
        //        log.debug("REST request to delete SanPham : {}", id);
        sanPhamRepository.deleteById(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
            .build();
    }
}
