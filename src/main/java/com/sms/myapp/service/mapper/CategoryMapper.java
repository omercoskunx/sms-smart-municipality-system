package com.sms.myapp.service.mapper;

import com.sms.myapp.domain.Category;
import com.sms.myapp.domain.Employee;
import com.sms.myapp.service.dto.CategoryDTO;
import com.sms.myapp.service.dto.EmployeeDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Category} and its DTO {@link CategoryDTO}.
 */
@Mapper(componentModel = "spring", uses = { EmployeeMapper.class })
public interface CategoryMapper extends EntityMapper<CategoryDTO, Category> {
    @Mapping(target = "employees", source = "employees", qualifiedByName = "employeeSummarySet")
    CategoryDTO toDto(Category s);

    @Mapping(target = "removeEmployees", ignore = true)
    Category toEntity(CategoryDTO categoryDTO);

    @Named("employeeSummary")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "firstName", source = "firstName")
    @Mapping(target = "lastName", source = "lastName")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "phoneNumber", source = "phoneNumber")
    @Mapping(target = "hireDate", source = "hireDate")
    @Mapping(
        target = "user",
        expression = "java(employee.getUser() != null ? new com.sms.myapp.service.dto.UserDTO(employee.getUser()) : null)"
    )
    EmployeeDTO toDtoEmployeeSummary(Employee employee);

    @Named("employeeSummarySet")
    default Set<EmployeeDTO> toDtoEmployeeSummarySet(Set<Employee> employee) {
        return employee.stream().map(this::toDtoEmployeeSummary).collect(Collectors.toSet());
    }
}
