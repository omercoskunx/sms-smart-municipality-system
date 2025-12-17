package com.sms.myapp.service.mapper;

import com.sms.myapp.domain.ComplaintLog;
import com.sms.myapp.service.dto.ComplaintLogDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link ComplaintLog} and its DTO {@link ComplaintLogDTO}.
 */
@Mapper(componentModel = "spring")
public interface ComplaintLogMapper extends EntityMapper<ComplaintLogDTO, ComplaintLog> {}
