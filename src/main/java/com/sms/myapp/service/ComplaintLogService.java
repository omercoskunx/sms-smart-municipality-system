package com.sms.myapp.service;

import com.sms.myapp.service.dto.ComplaintLogDTO;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.sms.myapp.domain.ComplaintLog}.
 */
public interface ComplaintLogService {
    /**
     * Save a complaintLog.
     *
     * @param complaintLogDTO the entity to save.
     * @return the persisted entity.
     */
    ComplaintLogDTO save(ComplaintLogDTO complaintLogDTO);

    /**
     * Updates a complaintLog.
     *
     * @param complaintLogDTO the entity to update.
     * @return the persisted entity.
     */
    ComplaintLogDTO update(ComplaintLogDTO complaintLogDTO);

    /**
     * Partially updates a complaintLog.
     *
     * @param complaintLogDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<ComplaintLogDTO> partialUpdate(ComplaintLogDTO complaintLogDTO);

    /**
     * Get all the complaintLogs.
     *
     * @return the list of entities.
     */
    List<ComplaintLogDTO> findAll();

    /**
     * Get the "id" complaintLog.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<ComplaintLogDTO> findOne(Long id);

    /**
     * Delete the "id" complaintLog.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
