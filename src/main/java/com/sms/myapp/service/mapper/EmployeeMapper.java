package com.sms.myapp.service.mapper;

import com.sms.myapp.domain.Category;
import com.sms.myapp.domain.Employee;
import com.sms.myapp.domain.User;
import com.sms.myapp.service.dto.CategoryDTO;
import com.sms.myapp.service.dto.EmployeeDTO;
import com.sms.myapp.service.dto.UserDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Employee} and its DTO {@link EmployeeDTO}.
 */
@Mapper(componentModel = "spring")
public interface EmployeeMapper extends EntityMapper<EmployeeDTO, Employee> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "categories", source = "categories", qualifiedByName = "categoryIdSet")
    EmployeeDTO toDto(Employee s);

    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "removeCategories", ignore = true)
    Employee toEntity(EmployeeDTO employeeDTO);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("categoryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CategoryDTO toDtoCategoryId(Category category);

    @Named("categoryIdSet")
    default Set<CategoryDTO> toDtoCategoryIdSet(Set<Category> category) {
        return category.stream().map(this::toDtoCategoryId).collect(Collectors.toSet());
    }
}
