package com.sms.myapp.repository;

import com.sms.myapp.domain.ComplaintLog;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ComplaintLog entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ComplaintLogRepository extends JpaRepository<ComplaintLog, Long> {}
