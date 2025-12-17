package com.sms.myapp.service.impl;

import com.sms.myapp.domain.ComplaintLog;
import com.sms.myapp.repository.ComplaintLogRepository;
import com.sms.myapp.service.ComplaintLogService;
import com.sms.myapp.service.dto.ComplaintLogDTO;
import com.sms.myapp.service.mapper.ComplaintLogMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.sms.myapp.domain.ComplaintLog}.
 */
@Service
@Transactional
public class ComplaintLogServiceImpl implements ComplaintLogService {

    private static final Logger LOG = LoggerFactory.getLogger(ComplaintLogServiceImpl.class);

    private final ComplaintLogRepository complaintLogRepository;

    private final ComplaintLogMapper complaintLogMapper;

    public ComplaintLogServiceImpl(ComplaintLogRepository complaintLogRepository, ComplaintLogMapper complaintLogMapper) {
        this.complaintLogRepository = complaintLogRepository;
        this.complaintLogMapper = complaintLogMapper;
    }

    @Override
    public ComplaintLogDTO save(ComplaintLogDTO complaintLogDTO) {
        LOG.debug("Request to save ComplaintLog : {}", complaintLogDTO);
        ComplaintLog complaintLog = complaintLogMapper.toEntity(complaintLogDTO);
        complaintLog = complaintLogRepository.save(complaintLog);
        return complaintLogMapper.toDto(complaintLog);
    }

    @Override
    public ComplaintLogDTO update(ComplaintLogDTO complaintLogDTO) {
        LOG.debug("Request to update ComplaintLog : {}", complaintLogDTO);
        ComplaintLog complaintLog = complaintLogMapper.toEntity(complaintLogDTO);
        complaintLog = complaintLogRepository.save(complaintLog);
        return complaintLogMapper.toDto(complaintLog);
    }

    @Override
    public Optional<ComplaintLogDTO> partialUpdate(ComplaintLogDTO complaintLogDTO) {
        LOG.debug("Request to partially update ComplaintLog : {}", complaintLogDTO);

        return complaintLogRepository
            .findById(complaintLogDTO.getId())
            .map(existingComplaintLog -> {
                complaintLogMapper.partialUpdate(existingComplaintLog, complaintLogDTO);

                return existingComplaintLog;
            })
            .map(complaintLogRepository::save)
            .map(complaintLogMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintLogDTO> findAll() {
        LOG.debug("Request to get all ComplaintLogs");
        return complaintLogRepository.findAll().stream().map(complaintLogMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ComplaintLogDTO> findOne(Long id) {
        LOG.debug("Request to get ComplaintLog : {}", id);
        return complaintLogRepository.findById(id).map(complaintLogMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete ComplaintLog : {}", id);
        complaintLogRepository.deleteById(id);
    }
}
