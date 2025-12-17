package com.sms.myapp.service.mapper;

import com.sms.myapp.domain.Complaint;
import com.sms.myapp.domain.Satisfaction;
import com.sms.myapp.service.dto.SatisfactionDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mapper for the entity {@link Satisfaction} and its DTO {@link SatisfactionDTO}.
 */
@Mapper(componentModel = "spring", uses = { ComplaintMapper.class })
public interface SatisfactionMapper extends EntityMapper<SatisfactionDTO, Satisfaction> {
    Logger LOG = LoggerFactory.getLogger(SatisfactionMapper.class);

    @Mapping(target = "complaintId", source = "complaint.id")
    @Mapping(target = "complaintTitle", source = "complaint.title")
    SatisfactionDTO toDto(Satisfaction s);

    @Mapping(target = "complaint", source = "complaintId", qualifiedByName = "complaintId")
    Satisfaction toEntity(SatisfactionDTO dto);

    default Satisfaction fromId(Long id) {
        if (id == null) {
            return null;
        }
        Satisfaction satisfaction = new Satisfaction();
        satisfaction.setId(id);
        return satisfaction;
    }
}
