package com.sms.myapp.service.mapper;

import com.sms.myapp.domain.Complaint;
import com.sms.myapp.domain.Notification;
import com.sms.myapp.domain.User;
import com.sms.myapp.service.dto.ComplaintDTO;
import com.sms.myapp.service.dto.NotificationDTO;
import com.sms.myapp.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Notification} and its DTO {@link NotificationDTO}.
 */
@Mapper(componentModel = "spring")
public interface NotificationMapper extends EntityMapper<NotificationDTO, Notification> {
    @Mapping(target = "complaint", source = "complaint", qualifiedByName = "complaintId")
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    NotificationDTO toDto(Notification s);

    @Named("complaintId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ComplaintDTO toDtoComplaintId(Complaint complaint);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
