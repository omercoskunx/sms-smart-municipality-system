package com.sms.myapp.web.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.myapp.domain.User;
import com.sms.myapp.domain.enumeration.Priority;
import com.sms.myapp.domain.enumeration.Status;
import com.sms.myapp.repository.ComplaintRepository;
import com.sms.myapp.repository.UserRepository;
import com.sms.myapp.security.SecurityUtils;
import com.sms.myapp.service.ComplaintService;
import com.sms.myapp.service.dto.ComplaintDTO;
import com.sms.myapp.service.dto.UserDTO;
import com.sms.myapp.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.sms.myapp.domain.Complaint}.
 */
@RestController
@RequestMapping("/api/complaints")
public class ComplaintResource {

    private static final Logger LOG = LoggerFactory.getLogger(ComplaintResource.class);

    private static final String ENTITY_NAME = "complaint";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ComplaintService complaintService;

    private final ComplaintRepository complaintRepository;

    private final UserRepository userRepository;

    public ComplaintResource(ComplaintService complaintService, ComplaintRepository complaintRepository, UserRepository userRepository) {
        this.complaintService = complaintService;
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
    }

    /**
     * {@code POST  /complaints} : Create a new complaint.
     *
     * @param complaintDTO the complaintDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new complaintDTO, or with status {@code 400 (Bad Request)} if the complaint has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ComplaintDTO> createComplaint(@Valid @RequestBody ComplaintDTO complaintDTO) throws URISyntaxException {
        LOG.debug("REST request to save Complaint : {}", complaintDTO);

        // Gelen verilerin JSON temsilini log olarak yazdır
        try {
            ObjectMapper mapper = new ObjectMapper();
            LOG.debug("Gelen JSON veri: {}", mapper.writeValueAsString(complaintDTO));
        } catch (Exception e) {
            LOG.warn("JSON dönüşümü başarısız: {}", e.getMessage());
        }

        if (complaintDTO.getId() != null) {
            throw new BadRequestAlertException("A new complaint cannot already have an ID", ENTITY_NAME, "idexists");
        }

        // Gelen verileri basitçe logla
        LOG.debug(
            "Kayıt öncesi şikayet DTO: Başlık={}, Durum={}, Kategori ID={}, Çalışan ID={}",
            complaintDTO.getTitle(),
            complaintDTO.getStatus(),
            complaintDTO.getCategory() != null ? complaintDTO.getCategory().getId() : "null",
            complaintDTO.getAssignedEmployee() != null ? complaintDTO.getAssignedEmployee().getId() : "null"
        );

        // Mevcut kullanıcıyı al ve şikayete ata
        String currentUserLogin = SecurityUtils.getCurrentUserLogin().orElse(null);
        if (currentUserLogin != null) {
            LOG.debug("Mevcut kullanıcı: {}", currentUserLogin);
            User currentUser = userRepository.findOneByLogin(currentUserLogin).orElse(null);
            if (currentUser != null) {
                UserDTO userDTO = new UserDTO();
                userDTO.setId(currentUser.getId());
                userDTO.setLogin(currentUser.getLogin());
                complaintDTO.setUser(userDTO);
                LOG.debug("Şikayete kullanıcı atandı: {}", userDTO.getLogin());
            } else {
                LOG.warn("Mevcut kullanıcı bulunamadı: {}", currentUserLogin);
            }
        } else {
            LOG.warn("Mevcut oturum bilgisi alınamadı");
        }

        try {
            complaintDTO = complaintService.save(complaintDTO);

            LOG.debug(
                "Kayıt sonrası şikayet DTO: ID={}, Kategori ID={}, Çalışan ID={}, Kullanıcı={}",
                complaintDTO.getId(),
                complaintDTO.getCategory() != null ? complaintDTO.getCategory().getId() : "null",
                complaintDTO.getAssignedEmployee() != null ? complaintDTO.getAssignedEmployee().getId() : "null",
                complaintDTO.getUser() != null ? complaintDTO.getUser().getLogin() : "null"
            );

            return ResponseEntity.created(new URI("/api/complaints/" + complaintDTO.getId()))
                .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, complaintDTO.getId().toString()))
                .body(complaintDTO);
        } catch (Exception e) {
            LOG.error("Şikayet kaydedilirken hata oluştu: {}", e.getMessage(), e);
            throw new BadRequestAlertException("Şikayet oluşturulurken bir hata oluştu: " + e.getMessage(), ENTITY_NAME, "createerror");
        }
    }

    /**
     * {@code PUT  /complaints/:id} : Updates an existing complaint.
     *
     * @param id the id of the complaintDTO to save.
     * @param complaintDTO the complaintDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated complaintDTO,
     * or with status {@code 400 (Bad Request)} if the complaintDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the complaintDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ComplaintDTO> updateComplaint(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ComplaintDTO complaintDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Complaint : {}, {}", id, complaintDTO);

        // Gelen verilerin JSON temsilini log olarak yazdır
        try {
            ObjectMapper mapper = new ObjectMapper();
            LOG.debug("Gelen JSON veri: {}", mapper.writeValueAsString(complaintDTO));
        } catch (Exception e) {
            LOG.warn("JSON dönüşümü başarısız: {}", e.getMessage());
        }

        // Gelen verileri detaylı logla
        LOG.debug(
            "Güncelleme isteği: ID={}, Başlık={}, Durum={}, Kategori={}, Çalışan={}",
            complaintDTO.getId(),
            complaintDTO.getTitle(),
            complaintDTO.getStatus(),
            complaintDTO.getCategory() != null
                ? "ID:" + complaintDTO.getCategory().getId() + ", Ad:" + complaintDTO.getCategory().getName()
                : "null",
            complaintDTO.getAssignedEmployee() != null
                ? "ID:" +
                complaintDTO.getAssignedEmployee().getId() +
                ", İsim:" +
                complaintDTO.getAssignedEmployee().getFirstName() +
                " " +
                complaintDTO.getAssignedEmployee().getLastName()
                : "null"
        );

        if (complaintDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, complaintDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!complaintRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        LOG.debug(
            "Güncelleme öncesi şikayet DTO: ID={}, Kategori ID={}, Çalışan ID={}, Kullanıcı={}",
            complaintDTO.getId(),
            complaintDTO.getCategory() != null ? complaintDTO.getCategory().getId() : "null",
            complaintDTO.getAssignedEmployee() != null ? complaintDTO.getAssignedEmployee().getId() : "null",
            complaintDTO.getUser() != null ? complaintDTO.getUser().getLogin() : "null"
        );

        try {
            // Tarih alanlarının doğru biçimde geldiğinden emin ol
            if (complaintDTO.getCreatedDate() == null) {
                LOG.warn("Oluşturma tarihi null geldi, mevcut tarihi kullanıyoruz");
                complaintDTO.setCreatedDate(Instant.now());
            }

            if (complaintDTO.getLastModifiedDate() == null) {
                LOG.warn("Son değiştirilme tarihi null geldi, güncel tarihi kullanıyoruz");
                complaintDTO.setLastModifiedDate(Instant.now());
            } else {
                // Her durumda güncel tarihi kullan
                complaintDTO.setLastModifiedDate(Instant.now());
            }

            // İlişkilerin doğru ayarlandığından emin ol
            if (complaintDTO.getCategory() != null && complaintDTO.getCategory().getId() == null) {
                LOG.warn("Kategori nesnesi var ama ID'si yok, kategori kaldırılıyor");
                complaintDTO.setCategory(null);
            }

            if (complaintDTO.getRegion() != null && complaintDTO.getRegion().getId() == null) {
                LOG.warn("Bölge nesnesi var ama ID'si yok, bölge kaldırılıyor");
                complaintDTO.setRegion(null);
            }

            if (complaintDTO.getAssignedEmployee() != null && complaintDTO.getAssignedEmployee().getId() == null) {
                LOG.warn("Çalışan nesnesi var ama ID'si yok, çalışan kaldırılıyor");
                complaintDTO.setAssignedEmployee(null);
            }

            if (complaintDTO.getUser() != null && complaintDTO.getUser().getId() == null) {
                LOG.warn("Kullanıcı nesnesi var ama ID'si yok, kullanıcı kaldırılıyor");
                complaintDTO.setUser(null);
            }

            complaintDTO = complaintService.update(complaintDTO);

            LOG.debug(
                "Güncelleme sonrası şikayet DTO: ID={}, Kategori ID={}, Çalışan ID={}, Kullanıcı={}",
                complaintDTO.getId(),
                complaintDTO.getCategory() != null ? complaintDTO.getCategory().getId() : "null",
                complaintDTO.getAssignedEmployee() != null ? complaintDTO.getAssignedEmployee().getId() : "null",
                complaintDTO.getUser() != null ? complaintDTO.getUser().getLogin() : "null"
            );

            return ResponseEntity.ok()
                .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, complaintDTO.getId().toString()))
                .body(complaintDTO);
        } catch (Exception e) {
            LOG.error("Şikayet güncellenirken hata oluştu: {}", e.getMessage(), e);
            throw new BadRequestAlertException("Şikayet güncellenirken bir hata oluştu: " + e.getMessage(), ENTITY_NAME, "updateerror");
        }
    }

    /**
     * {@code PATCH  /complaints/:id} : Partial updates given fields of an existing complaint, field will ignore if it is null
     *
     * @param id the id of the complaintDTO to save.
     * @param complaintDTO the complaintDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated complaintDTO,
     * or with status {@code 400 (Bad Request)} if the complaintDTO is not valid,
     * or with status {@code 404 (Not Found)} if the complaintDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the complaintDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ComplaintDTO> partialUpdateComplaint(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ComplaintDTO complaintDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Complaint partially : {}, {}", id, complaintDTO);
        if (complaintDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, complaintDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!complaintRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ComplaintDTO> result = complaintService.partialUpdate(complaintDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, complaintDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /complaints} : get all the complaints.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of complaints in body.
     */
    @GetMapping("")
    public ResponseEntity<List<ComplaintDTO>> getAllComplaints(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of Complaints");
        Page<ComplaintDTO> page;
        if (eagerload) {
            page = complaintService.findAllWithEagerRelationships(pageable);
        } else {
            page = complaintService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /complaints/:id} : get the "id" complaint.
     *
     * @param id the id of the complaintDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the complaintDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ComplaintDTO> getComplaint(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Complaint : {}", id);
        Optional<ComplaintDTO> complaintDTO = complaintService.findOne(id);
        return ResponseUtil.wrapOrNotFound(complaintDTO);
    }

    /**
     * {@code DELETE  /complaints/:id} : delete the "id" complaint.
     *
     * @param id the id of the complaintDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComplaint(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Complaint : {}", id);
        complaintService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code GET  /complaints/employee/assigned} : get all complaints assigned to the current employee.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of complaints in body.
     */
    @GetMapping("/employee/assigned")
    public ResponseEntity<List<ComplaintDTO>> getAssignedComplaints() {
        LOG.debug("REST request to get Complaints assigned to current employee");
        List<ComplaintDTO> complaints = complaintService.findAssignedToCurrentEmployee();
        return ResponseEntity.ok().body(complaints);
    }

    /**
     * {@code GET  /complaints/employee/{employeeId}} : get all complaints assigned to specific employee.
     *
     * @param employeeId the employee id
     * @param pageable the pagination information
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with list of complaints in body.
     */
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<ComplaintDTO>> getComplaintsByEmployee(
        @PathVariable Long employeeId,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get all Complaints assigned to employee: {}", employeeId);
        Page<ComplaintDTO> page = complaintService.findByAssignedEmployeeId(employeeId, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /complaints/category/{categoryId}} : get all complaints in a specific category.
     *
     * @param categoryId the category id
     * @param pageable the pagination information
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with list of complaints in body.
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ComplaintDTO>> getComplaintsByCategory(
        @PathVariable Long categoryId,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get all Complaints in category: {}", categoryId);
        Page<ComplaintDTO> page = complaintService.findByCategoryId(categoryId, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /complaints/my-complaints} : get all complaints for the current user.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of complaints in body.
     */
    @GetMapping("/my-complaints")
    public ResponseEntity<List<ComplaintDTO>> getMyComplaints() {
        LOG.debug("REST request to get current user's Complaints");
        List<ComplaintDTO> complaints = complaintService.findByCurrentUser();
        return ResponseEntity.ok().body(complaints);
    }

    /**
     * {@code PUT  /complaints/:id/process} : Take a complaint into processing.
     *
     * @param id the id of the complaint to process.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated complaintDTO,
     * or with status {@code 404 (Not Found)} if the complaint could not be found,
     * or with status {@code 400 (Bad Request)} if the complaint is already in process or completed.
     */
    @PutMapping("/{id}/process")
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE') or hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ComplaintDTO> processComplaint(@PathVariable Long id) {
        LOG.debug("REST request to process Complaint : {}", id);

        // Şikayeti bul
        Optional<ComplaintDTO> complaintOptional = complaintService.findOne(id);

        if (complaintOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ComplaintDTO complaintDTO = complaintOptional.get();

        // Şikayet zaten işleme alınmış veya tamamlanmışsa hata döndür
        if (!Status.PENDING.equals(complaintDTO.getStatus())) {
            return ResponseEntity.badRequest()
                .headers(
                    HeaderUtil.createFailureAlert(
                        applicationName,
                        true,
                        ENTITY_NAME,
                        "statusnotpending",
                        "Şikayet zaten işleme alınmış veya tamamlanmış durumda"
                    )
                )
                .body(null);
        }

        // Şikayetin durumunu IN_PROGRESS olarak güncelle
        complaintDTO.setStatus(Status.IN_PROGRESS);
        complaintDTO.setLastModifiedDate(Instant.now());

        // Şikayeti güncelle
        ComplaintDTO result = complaintService.update(complaintDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /complaints/:id/update-priority} : Update the priority of a complaint.
     *
     * @param id the id of the complaint to update priority.
     * @param priority the new priority value to set.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated complaintDTO,
     * or with status {@code 404 (Not Found)} if the complaint could not be found.
     */
    @PutMapping("/{id}/update-priority")
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE') or hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ComplaintDTO> updateComplaintPriority(@PathVariable Long id, @RequestParam Priority priority) {
        LOG.debug("REST request to update priority of Complaint : {}, new priority: {}", id, priority);

        // Şikayeti bul
        Optional<ComplaintDTO> complaintOptional = complaintService.findOne(id);

        if (complaintOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ComplaintDTO complaintDTO = complaintOptional.get();

        // Şikayetin öncelik değerini güncelle
        complaintDTO.setPriority(priority);
        complaintDTO.setLastModifiedDate(Instant.now());

        // Şikayeti güncelle
        ComplaintDTO result = complaintService.update(complaintDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /complaints/:id/complete} : Complete a complaint.
     *
     * @param id the id of the complaint to complete.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated complaintDTO,
     * or with status {@code 404 (Not Found)} if the complaint could not be found,
     * or with status {@code 400 (Bad Request)} if the complaint is not in progress.
     */
    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('ROLE_EMPLOYEE') or hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ComplaintDTO> completeComplaint(@PathVariable Long id) {
        LOG.debug("REST request to complete Complaint : {}", id);

        Optional<ComplaintDTO> complaintOptional = complaintService.findOne(id);

        if (complaintOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ComplaintDTO complaintDTO = complaintOptional.get();

        // Sadece IN_PROGRESS durumundaki şikayetler tamamlanabilir
        if (!Status.IN_PROGRESS.equals(complaintDTO.getStatus())) {
            return ResponseEntity.badRequest()
                .headers(
                    HeaderUtil.createFailureAlert(
                        applicationName,
                        true,
                        ENTITY_NAME,
                        "statusnotinprogress",
                        "Şikayet sadece 'İşlemde' durumundayken tamamlanabilir"
                    )
                )
                .body(null);
        }

        complaintDTO.setStatus(Status.COMPLETED);
        complaintDTO.setLastModifiedDate(Instant.now());

        ComplaintDTO result = complaintService.update(complaintDTO);

        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }
}
