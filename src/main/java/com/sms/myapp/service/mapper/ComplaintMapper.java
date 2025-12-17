package com.sms.myapp.service.mapper;

import com.sms.myapp.domain.Category;
import com.sms.myapp.domain.Complaint;
import com.sms.myapp.domain.Employee;
import com.sms.myapp.domain.Region;
import com.sms.myapp.domain.User;
import com.sms.myapp.service.dto.CategoryDTO;
import com.sms.myapp.service.dto.ComplaintDTO;
import com.sms.myapp.service.dto.EmployeeDTO;
import com.sms.myapp.service.dto.RegionDTO;
import com.sms.myapp.service.dto.UserDTO;
import org.mapstruct.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mapper for the entity {@link Complaint} and its DTO {@link ComplaintDTO}.
 */
@Mapper(componentModel = "spring")
public interface ComplaintMapper extends EntityMapper<ComplaintDTO, Complaint> {
    Logger LOG = LoggerFactory.getLogger(ComplaintMapper.class);

    @Mapping(target = "category", source = "category", qualifiedByName = "categoryId")
    @Mapping(target = "region", source = "region", qualifiedByName = "regionId")
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "assignedEmployee", source = "assignedEmployee", qualifiedByName = "employeeDetails")
    ComplaintDTO toDto(Complaint s);

    @Mapping(target = "category", source = "category", qualifiedByName = "categoryFromDTO")
    @Mapping(target = "region", source = "region", qualifiedByName = "regionFromDTO")
    @Mapping(target = "user", source = "user", qualifiedByName = "userFromDTO")
    @Mapping(target = "assignedEmployee", source = "assignedEmployee", qualifiedByName = "employeeFromDTO")
    Complaint toEntity(ComplaintDTO dto);

    @Named("categoryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    CategoryDTO toDtoCategoryId(Category category);

    @Named("regionId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    RegionDTO toDtoRegionId(Region region);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("employeeDetails")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    EmployeeDTO toDtoEmployeeDetails(Employee employee);

    @Named("complaintId")
    default Complaint complaintFromId(Long id) {
        if (id == null) {
            return null;
        }
        Complaint complaint = new Complaint();
        complaint.setId(id);
        return complaint;
    }

    // DTO'dan Entity'ye dönüşüm için gerekli metotlar - İyileştirilmiş

    @Named("categoryFromDTO")
    default Category categoryFromDTO(CategoryDTO categoryDTO) {
        if (categoryDTO == null) {
            LOG.debug("CategoryDTO null, ilişki kurulmayacak");
            return null;
        }

        if (categoryDTO.getId() == null) {
            LOG.error("Kategori ID'si bulunamadı: {}", categoryDTO);
            return null;
        }

        try {
            LOG.debug("Kategori DTO'su işleniyor. ID: {}", categoryDTO.getId());

            Category category = new Category();
            category.setId(categoryDTO.getId());

            // Eğer varsa isim bilgisini de atamalıyız
            if (categoryDTO.getName() != null) {
                category.setName(categoryDTO.getName());
                LOG.debug("Kategori bilgileri dolduruldu: ID={}, Ad={}", category.getId(), category.getName());
            } else {
                LOG.debug("Sadece kategori ID'si atandı, isim bilgisi eksik: ID={}", category.getId());
            }

            return category;
        } catch (Exception e) {
            LOG.error("Kategori dönüşümü sırasında hata: {}", e.getMessage());
            return null;
        }
    }

    @Named("regionFromDTO")
    default Region regionFromDTO(RegionDTO regionDTO) {
        if (regionDTO == null) {
            LOG.debug("RegionDTO null, ilişki kurulmayacak");
            return null;
        }

        if (regionDTO.getId() == null) {
            LOG.error("Bölge ID'si bulunamadı: {}", regionDTO);
            return null;
        }

        try {
            LOG.debug("Bölge DTO'su işleniyor. ID: {}", regionDTO.getId());

            Region region = new Region();
            region.setId(regionDTO.getId());

            // Eğer varsa isim bilgisini de atamalıyız
            if (regionDTO.getName() != null) {
                region.setName(regionDTO.getName());
                LOG.debug("Bölge bilgileri dolduruldu: ID={}, Ad={}", region.getId(), region.getName());
            } else {
                LOG.debug("Sadece bölge ID'si atandı, isim bilgisi eksik: ID={}", region.getId());
            }

            return region;
        } catch (Exception e) {
            LOG.error("Bölge dönüşümü sırasında hata: {}", e.getMessage());
            return null;
        }
    }

    @Named("userFromDTO")
    default User userFromDTO(UserDTO userDTO) {
        if (userDTO == null) {
            LOG.debug("UserDTO null, ilişki kurulmayacak");
            return null;
        }

        if (userDTO.getId() == null) {
            LOG.error("Kullanıcı ID'si bulunamadı: {}", userDTO);
            return null;
        }

        try {
            LOG.debug("Kullanıcı DTO'su işleniyor. ID: {}", userDTO.getId());

            User user = new User();
            user.setId(userDTO.getId());
            if (userDTO.getLogin() != null) {
                user.setLogin(userDTO.getLogin());
                LOG.debug("Kullanıcı bilgileri dolduruldu: ID={}, Kullanıcı adı={}", user.getId(), user.getLogin());
            } else {
                LOG.debug("Sadece kullanıcı ID'si atandı, login bilgisi eksik: ID={}", user.getId());
            }
            return user;
        } catch (Exception e) {
            LOG.error("Kullanıcı dönüşümü sırasında hata: {}", e.getMessage());
            return null;
        }
    }

    @Named("employeeFromDTO")
    default Employee employeeFromDTO(EmployeeDTO employeeDTO) {
        if (employeeDTO == null) {
            LOG.debug("EmployeeDTO null, ilişki kurulmayacak");
            return null;
        }

        if (employeeDTO.getId() == null) {
            LOG.error("Çalışan ID'si bulunamadı: {}", employeeDTO);
            return null;
        }

        try {
            LOG.debug("Çalışan DTO'su işleniyor. ID: {}", employeeDTO.getId());

            Employee employee = new Employee();
            employee.setId(employeeDTO.getId());

            if (employeeDTO.getEmail() != null) {
                employee.setEmail(employeeDTO.getEmail());
            }
            if (employeeDTO.getFirstName() != null) {
                employee.setFirstName(employeeDTO.getFirstName());
            }
            if (employeeDTO.getLastName() != null) {
                employee.setLastName(employeeDTO.getLastName());
            }
            LOG.debug("Çalışan entity oluşturuldu: ID={}", employee.getId());
            return employee;
        } catch (Exception e) {
            LOG.error("Çalışan dönüşümü sırasında hata: {}", e.getMessage());
            return null;
        }
    }
}
