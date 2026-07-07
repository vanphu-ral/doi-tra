package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.Kho;
import com.mycompany.myapp.repository.KhoRepository;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.Kho}.
 */
@Tag(name = "Kho", description = "API quản lý danh mục kho")
@RestController
@RequestMapping("/api")
@Transactional
public class KhoResource {

    //    private final Logger log = LoggerFactory.getLogger(KhoResource.class);

    private static final String ENTITY_NAME = "kho";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final KhoRepository khoRepository;

    public KhoResource(KhoRepository khoRepository) {
        this.khoRepository = khoRepository;
    }

    /**
     * {@code POST  /khos} : Create a new kho.
     *
     * @param kho the kho to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new kho, or with status {@code 400 (Bad Request)} if the kho has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(summary = "Tạo mới kho", description = "Tạo mới một bản ghi kho. Trả về lỗi 400 nếu bản ghi đã có ID.")
    @ApiResponse(responseCode = "201", description = "Tạo thành công")
    @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    @PostMapping("/khos")
    public ResponseEntity<Kho> createKho(@RequestBody Kho kho) throws URISyntaxException {
        //        log.debug("REST request to save Kho : {}", kho);
        if (kho.getId() != null) {
            throw new BadRequestAlertException("A new kho cannot already have an ID", ENTITY_NAME, "idexists");
        }
        Kho result = khoRepository.save(kho);
        return ResponseEntity
            .created(new URI("/api/khos/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /khos/:id} : Updates an existing kho.
     *
     * @param id the id of the kho to save.
     * @param kho the kho to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated kho,
     * or with status {@code 400 (Bad Request)} if the kho is not valid,
     * or with status {@code 500 (Internal Server Error)} if the kho couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(summary = "Cập nhật kho", description = "Cập nhật toàn bộ thông tin kho theo ID.")
    @ApiResponse(responseCode = "200", description = "Cập nhật thành công")
    @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @PutMapping("/khos/{id}")
    public ResponseEntity<Kho> updateKho(
        @Parameter(description = "ID kho") @PathVariable(value = "id", required = false) final Long id,
        @RequestBody Kho kho
    ) throws URISyntaxException {
        //        log.debug("REST request to update Kho : {}, {}", id, kho);
        if (kho.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, kho.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!khoRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Kho result = khoRepository.save(kho);
        return ResponseEntity
            .ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, kho.getId().toString()))
            .body(result);
    }

    /**
     * {@code PATCH  /khos/:id} : Partial updates given fields of an existing kho, field will ignore if it is null
     *
     * @param id the id of the kho to save.
     * @param kho the kho to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated kho,
     * or with status {@code 400 (Bad Request)} if the kho is not valid,
     * or with status {@code 404 (Not Found)} if the kho is not found,
     * or with status {@code 500 (Internal Server Error)} if the kho couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @Operation(summary = "Cập nhật một phần kho", description = "Chỉ cập nhật các trường được gửi lên, bỏ qua các trường null.")
    @ApiResponse(responseCode = "200", description = "Cập nhật thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @PatchMapping(value = "/khos/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<Kho> partialUpdateKho(
        @Parameter(description = "ID kho") @PathVariable(value = "id", required = false) final Long id,
        @RequestBody Kho kho
    ) throws URISyntaxException {
        //        log.debug("REST request to partial update Kho partially : {}, {}", id, kho);
        if (kho.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, kho.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!khoRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<Kho> result = khoRepository
            .findById(kho.getId())
            .map(existingKho -> {
                if (kho.getMaKho() != null) {
                    existingKho.setMaKho(kho.getMaKho());
                }
                if (kho.getTenKho() != null) {
                    existingKho.setTenKho(kho.getTenKho());
                }
                if (kho.getNgayTao() != null) {
                    existingKho.setNgayTao(kho.getNgayTao());
                }
                if (kho.getUsername() != null) {
                    existingKho.setUsername(kho.getUsername());
                }

                return existingKho;
            })
            .map(khoRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, kho.getId().toString())
        );
    }

    /**
     * {@code GET  /khos} : get all the khos.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of khos in body.
     */
    @Operation(summary = "Lấy danh sách kho", description = "Trả về toàn bộ danh sách kho.")
    @ApiResponse(responseCode = "200", description = "Thành công")
    @GetMapping("/khos")
    public List<Kho> getAllKhos() {
        //        log.debug("REST request to get all Khos");
        return khoRepository.findAll();
    }

    /**
     * {@code GET  /khos/:id} : get the "id" kho.
     *
     * @param id the id of the kho to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the kho, or with status {@code 404 (Not Found)}.
     */
    @Operation(summary = "Lấy chi tiết kho", description = "Lấy thông tin chi tiết kho theo ID.")
    @ApiResponse(responseCode = "200", description = "Thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @GetMapping("/khos/{id}")
    public ResponseEntity<Kho> getKho(@Parameter(description = "ID kho") @PathVariable Long id) {
        //        log.debug("REST request to get Kho : {}", id);
        Optional<Kho> kho = khoRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(kho);
    }

    /**
     * {@code DELETE  /khos/:id} : delete the "id" kho.
     *
     * @param id the id of the kho to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @Operation(summary = "Xóa kho", description = "Xóa kho theo ID.")
    @ApiResponse(responseCode = "204", description = "Xóa thành công")
    @ApiResponse(responseCode = "404", description = "Không tìm thấy bản ghi")
    @DeleteMapping("/khos/{id}")
    public ResponseEntity<Void> deleteKho(@Parameter(description = "ID kho") @PathVariable Long id) {
        //        log.debug("REST request to delete Kho : {}", id);
        khoRepository.deleteById(id);
        return ResponseEntity
            .noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
            .build();
    }
}
