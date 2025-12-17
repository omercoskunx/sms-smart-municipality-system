package com.sms.myapp.web.rest;

import com.sms.myapp.repository.ComplaintLogRepository;
import com.sms.myapp.service.ComplaintLogService;
import com.sms.myapp.service.dto.ComplaintLogDTO;
import com.sms.myapp.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.sms.myapp.domain.ComplaintLog}.
 */
@RestController
@RequestMapping("/api/complaint-logs")
public class ComplaintLogResource {

    private static final Logger LOG = LoggerFactory.getLogger(ComplaintLogResource.class);

    private static final String ENTITY_NAME = "complaintLog";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final ComplaintLogService complaintLogService;

    private final ComplaintLogRepository complaintLogRepository;

    public ComplaintLogResource(ComplaintLogService complaintLogService, ComplaintLogRepository complaintLogRepository) {
        this.complaintLogService = complaintLogService;
        this.complaintLogRepository = complaintLogRepository;
    }

    /**
     * {@code POST  /complaint-logs} : Create a new complaintLog.
     *
     * @param complaintLogDTO the complaintLogDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new complaintLogDTO, or with status {@code 400 (Bad Request)} if the complaintLog has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ComplaintLogDTO> createComplaintLog(@Valid @RequestBody ComplaintLogDTO complaintLogDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save ComplaintLog : {}", complaintLogDTO);
        if (complaintLogDTO.getId() != null) {
            throw new BadRequestAlertException("A new complaintLog cannot already have an ID", ENTITY_NAME, "idexists");
        }
        complaintLogDTO = complaintLogService.save(complaintLogDTO);
        return ResponseEntity.created(new URI("/api/complaint-logs/" + complaintLogDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, complaintLogDTO.getId().toString()))
            .body(complaintLogDTO);
    }

    /**
     * {@code PUT  /complaint-logs/:id} : Updates an existing complaintLog.
     *
     * @param id the id of the complaintLogDTO to save.
     * @param complaintLogDTO the complaintLogDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated complaintLogDTO,
     * or with status {@code 400 (Bad Request)} if the complaintLogDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the complaintLogDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ComplaintLogDTO> updateComplaintLog(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ComplaintLogDTO complaintLogDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ComplaintLog : {}, {}", id, complaintLogDTO);
        if (complaintLogDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, complaintLogDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!complaintLogRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        complaintLogDTO = complaintLogService.update(complaintLogDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, complaintLogDTO.getId().toString()))
            .body(complaintLogDTO);
    }

    /**
     * {@code PATCH  /complaint-logs/:id} : Partial updates given fields of an existing complaintLog, field will ignore if it is null
     *
     * @param id the id of the complaintLogDTO to save.
     * @param complaintLogDTO the complaintLogDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated complaintLogDTO,
     * or with status {@code 400 (Bad Request)} if the complaintLogDTO is not valid,
     * or with status {@code 404 (Not Found)} if the complaintLogDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the complaintLogDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ComplaintLogDTO> partialUpdateComplaintLog(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ComplaintLogDTO complaintLogDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ComplaintLog partially : {}, {}", id, complaintLogDTO);
        if (complaintLogDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, complaintLogDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!complaintLogRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ComplaintLogDTO> result = complaintLogService.partialUpdate(complaintLogDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, complaintLogDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /complaint-logs} : get all the complaintLogs.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of complaintLogs in body.
     */
    @GetMapping("")
    public List<ComplaintLogDTO> getAllComplaintLogs() {
        LOG.debug("REST request to get all ComplaintLogs");
        return complaintLogService.findAll();
    }

    /**
     * {@code GET  /complaint-logs/:id} : get the "id" complaintLog.
     *
     * @param id the id of the complaintLogDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the complaintLogDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ComplaintLogDTO> getComplaintLog(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ComplaintLog : {}", id);
        Optional<ComplaintLogDTO> complaintLogDTO = complaintLogService.findOne(id);
        return ResponseUtil.wrapOrNotFound(complaintLogDTO);
    }

    /**
     * {@code DELETE  /complaint-logs/:id} : delete the "id" complaintLog.
     *
     * @param id the id of the complaintLogDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComplaintLog(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ComplaintLog : {}", id);
        complaintLogService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
