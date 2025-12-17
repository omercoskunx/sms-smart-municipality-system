package com.sms.myapp.service;

import com.sms.myapp.service.dto.ComplaintDTO;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.sms.myapp.domain.Complaint}.
 */
public interface ComplaintService {
    /**
     * Save a complaint.
     *
     * @param complaintDTO the entity to save.
     * @return the persisted entity.
     */
    ComplaintDTO save(ComplaintDTO complaintDTO);

    /**
     * Updates a complaint.
     *
     * @param complaintDTO the entity to update.
     * @return the persisted entity.
     */
    ComplaintDTO update(ComplaintDTO complaintDTO);

    /**
     * Partially updates a complaint.
     *
     * @param complaintDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<ComplaintDTO> partialUpdate(ComplaintDTO complaintDTO);

    /**
     * Get all the complaints.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<ComplaintDTO> findAll(Pageable pageable);

    /**
     * Get all the complaints with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<ComplaintDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Mevcut çalışana atanan tüm şikayetleri getirir.
     *
     * @return Mevcut çalışana atanan şikayetler listesi.
     */
    List<ComplaintDTO> findAssignedToCurrentEmployee();

    /**
     * Belirli bir çalışana atanan tüm şikayetleri getirir.
     *
     * @param employeeId Çalışan ID'si
     * @param pageable Sayfalama bilgisi
     * @return Çalışana atanan şikayetler sayfası
     */
    Page<ComplaintDTO> findByAssignedEmployeeId(Long employeeId, Pageable pageable);

    /**
     * Belirli bir kategoriye ait tüm şikayetleri getirir.
     *
     * @param categoryId Kategori ID'si
     * @param pageable Sayfalama bilgisi
     * @return Kategoriye ait şikayetler sayfası
     */
    Page<ComplaintDTO> findByCategoryId(Long categoryId, Pageable pageable);

    /**
     * Get all complaints for the current user.
     *
     * @return the list of entities.
     */
    List<ComplaintDTO> findByCurrentUser();

    /**
     * Get the "id" complaint.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<ComplaintDTO> findOne(Long id);

    /**
     * Delete the "id" complaint.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
