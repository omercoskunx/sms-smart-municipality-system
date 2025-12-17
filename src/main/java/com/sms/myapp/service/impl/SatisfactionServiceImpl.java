package com.sms.myapp.service.impl;

import com.sms.myapp.domain.Satisfaction;
import com.sms.myapp.repository.SatisfactionRepository;
import com.sms.myapp.service.SatisfactionService;
import com.sms.myapp.service.dto.SatisfactionDTO;
import com.sms.myapp.service.mapper.SatisfactionMapper;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link Satisfaction}.
 */
@Service
@Transactional
public class SatisfactionServiceImpl implements SatisfactionService {

    private final Logger log = LoggerFactory.getLogger(SatisfactionServiceImpl.class);

    private final SatisfactionRepository satisfactionRepository;
    private final SatisfactionMapper satisfactionMapper;

    public SatisfactionServiceImpl(SatisfactionRepository satisfactionRepository, SatisfactionMapper satisfactionMapper) {
        this.satisfactionRepository = satisfactionRepository;
        this.satisfactionMapper = satisfactionMapper;
    }

    @Override
    public SatisfactionDTO save(SatisfactionDTO satisfactionDTO) {
        log.debug("Request to save Satisfaction : {}", satisfactionDTO);

        // Eğer gönderim tarihi belirlenmemişse şu anki zamanı kullan
        if (satisfactionDTO.getSubmissionDate() == null) {
            satisfactionDTO.setSubmissionDate(Instant.now());
        }

        Satisfaction satisfaction = satisfactionMapper.toEntity(satisfactionDTO);
        satisfaction = satisfactionRepository.save(satisfaction);
        return satisfactionMapper.toDto(satisfaction);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SatisfactionDTO> findAll() {
        log.debug("Request to get all Satisfactions");
        return satisfactionRepository.findAll().stream().map(satisfactionMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SatisfactionDTO> findOne(Long id) {
        log.debug("Request to get Satisfaction : {}", id);
        return satisfactionRepository.findById(id).map(satisfactionMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.debug("Request to delete Satisfaction : {}", id);
        satisfactionRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SatisfactionDTO> findByComplaintId(Long complaintId) {
        log.debug("Request to get Satisfactions for Complaint : {}", complaintId);
        return satisfactionRepository.findByComplaintId(complaintId).stream().map(satisfactionMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAverageSatisfactionRating() {
        log.debug("Request to get average satisfaction rating");
        return satisfactionRepository.getAverageSatisfactionRating();
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAverageSatisfactionRatingForLastDays(Integer days) {
        log.debug("Request to get average satisfaction rating for last {} days", days);
        // Belirtilen gün sayısı kadar geriye giden bir tarih hesapla
        Instant startDate = Instant.now().minus(days, ChronoUnit.DAYS);
        return satisfactionRepository.getAverageSatisfactionRatingForLastDays(startDate);
    }
}
