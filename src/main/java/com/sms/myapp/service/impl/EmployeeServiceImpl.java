package com.sms.myapp.service.impl;

import com.sms.myapp.domain.Authority;
import com.sms.myapp.domain.Category;
import com.sms.myapp.domain.Complaint;
import com.sms.myapp.domain.Employee;
import com.sms.myapp.domain.User;
import com.sms.myapp.repository.AuthorityRepository;
import com.sms.myapp.repository.CategoryRepository;
import com.sms.myapp.repository.ComplaintRepository;
import com.sms.myapp.repository.EmployeeRepository;
import com.sms.myapp.repository.UserRepository;
import com.sms.myapp.security.AuthoritiesConstants;
import com.sms.myapp.service.EmployeeService;
import com.sms.myapp.service.dto.EmployeeDTO;
import com.sms.myapp.service.mapper.EmployeeMapper;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.sms.myapp.domain.Employee}.
 */
@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger LOG = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository employeeRepository;
    private final CategoryRepository categoryRepository;
    private final EmployeeMapper employeeMapper;
    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final ComplaintRepository complaintRepository;

    public EmployeeServiceImpl(
        EmployeeRepository employeeRepository,
        CategoryRepository categoryRepository,
        EmployeeMapper employeeMapper,
        UserRepository userRepository,
        AuthorityRepository authorityRepository,
        ComplaintRepository complaintRepository
    ) {
        this.employeeRepository = employeeRepository;
        this.categoryRepository = categoryRepository;
        this.employeeMapper = employeeMapper;
        this.userRepository = userRepository;
        this.authorityRepository = authorityRepository;
        this.complaintRepository = complaintRepository;
    }

    @Override
    public EmployeeDTO save(EmployeeDTO employeeDTO) {
        LOG.debug("Request to save Employee : {}", employeeDTO);
        final Employee employee = employeeMapper.toEntity(employeeDTO);

        // Kategori ilişkilerini kaydet
        if (employeeDTO.getCategories() != null && !employeeDTO.getCategories().isEmpty()) {
            Set<Category> categories = new HashSet<>();
            employeeDTO
                .getCategories()
                .forEach(categoryDTO -> {
                    Category category = categoryRepository
                        .findById(categoryDTO.getId())
                        .orElseThrow(() -> new RuntimeException("Category not found with id: " + categoryDTO.getId()));
                    categories.add(category);
                    category.getEmployees().add(employee);
                });
            employee.setCategories(categories);
        }

        Employee savedEmployee = employeeRepository.save(employee);

        // Kullanıcıya ROLE_EMPLOYEE rolünü ekle
        assignEmployeeRole(savedEmployee);
        assignComplaintsAwaitingAssignment(savedEmployee);

        return employeeMapper.toDto(savedEmployee);
    }

    @Override
    public EmployeeDTO update(EmployeeDTO employeeDTO) {
        LOG.debug("Request to update Employee : {}", employeeDTO);

        // Önce mevcut çalışanı ve kategorilerini al
        Employee existingEmployee = employeeRepository
            .findOneWithEagerRelationships(employeeDTO.getId())
            .orElseThrow(() -> new RuntimeException("Employee not found with id: " + employeeDTO.getId()));

        // Mevcut kategorileri temizle
        if (existingEmployee.getCategories() != null) {
            existingEmployee
                .getCategories()
                .forEach(category -> {
                    category.getEmployees().remove(existingEmployee);
                });
            existingEmployee.getCategories().clear();
        }

        // Yeni gelen employee entity'sini oluştur
        final Employee employee = employeeMapper.toEntity(employeeDTO);

        // Kategori ilişkilerini ayarla
        if (employeeDTO.getCategories() != null && !employeeDTO.getCategories().isEmpty()) {
            Set<Category> categories = new HashSet<>();
            employeeDTO
                .getCategories()
                .forEach(categoryDTO -> {
                    Category category = categoryRepository
                        .findById(categoryDTO.getId())
                        .orElseThrow(() -> new RuntimeException("Category not found with id: " + categoryDTO.getId()));
                    categories.add(category);
                    category.getEmployees().add(employee);
                });
            employee.setCategories(categories);
        }

        // Diğer alanları güncelle
        employee.setId(existingEmployee.getId());
        Employee savedEmployee = employeeRepository.save(employee);

        // Kullanıcıya ROLE_EMPLOYEE rolünü ekle (güncelleme sırasında kontrol et)
        assignEmployeeRole(savedEmployee);
        assignComplaintsAwaitingAssignment(savedEmployee);

        return employeeMapper.toDto(savedEmployee);
    }

    /**
     * Çalışana bağlı kullanıcıya ROLE_EMPLOYEE rolünü ekler.
     */
    private void assignEmployeeRole(Employee employee) {
        if (employee != null && employee.getUser() != null) {
            User userRef = employee.getUser();
            Long userId = userRef.getId();
            String userLogin = userRef.getLogin();

            try {
                // Kullanıcıyı yetkileriyle birlikte getir
                Optional<User> userWithAuthorities = Optional.empty();
                if (userId != null) {
                    userWithAuthorities = userRepository.findOneWithAuthoritiesById(userId);
                }
                if (userWithAuthorities.isEmpty() && userLogin != null) {
                    userWithAuthorities = userRepository.findOneWithAuthoritiesByLogin(userLogin);
                }

                if (userWithAuthorities.isPresent()) {
                    User updatedUser = userWithAuthorities.get();

                    // ROLE_EMPLOYEE rolünü bul
                    Optional<Authority> employeeAuthorityOpt = authorityRepository.findById(AuthoritiesConstants.EMPLOYEE);

                    if (employeeAuthorityOpt.isPresent()) {
                        Authority employeeAuthority = employeeAuthorityOpt.get();

                        // Kullanıcıda bu rol yoksa ekle
                        if (updatedUser.getAuthorities() == null) {
                            updatedUser.setAuthorities(new HashSet<>());
                        }

                        boolean hasEmployeeRole = updatedUser
                            .getAuthorities()
                            .stream()
                            .anyMatch(auth -> auth.getName().equals(AuthoritiesConstants.EMPLOYEE));

                        if (!hasEmployeeRole) {
                            LOG.debug("Adding ROLE_EMPLOYEE to user: {}", updatedUser.getLogin());
                            updatedUser.getAuthorities().add(employeeAuthority);
                            userRepository.save(updatedUser);
                        }
                    } else {
                        LOG.warn("ROLE_EMPLOYEE bulunamadı, kullanıcıya rol eklenemiyor: {}", userLogin);
                    }
                }
            } catch (Exception e) {
                LOG.error("Kullanıcıya ROLE_EMPLOYEE rolü eklenirken hata oluştu: {}", e.getMessage());
            }
        }
    }

    /**
     * Seçilen kategorilerde bekleyen şikayetleri otomatik olarak ilgili çalışana atar.
     */
    private void assignComplaintsAwaitingAssignment(Employee employee) {
        if (employee == null || employee.getCategories() == null || employee.getCategories().isEmpty()) {
            return;
        }

        employee
            .getCategories()
            .forEach(category -> {
                try {
                    List<Complaint> complaintsToAssign = complaintRepository.findAllUnassignedByCategoryId(category.getId());
                    if (!complaintsToAssign.isEmpty()) {
                        complaintsToAssign.forEach(complaint -> complaint.setAssignedEmployee(employee));
                        complaintRepository.saveAll(complaintsToAssign);
                        LOG.debug(
                            "Kategori {} için {} adet bekleyen şikayet çalışan {} üzerine atandı",
                            category.getId(),
                            complaintsToAssign.size(),
                            employee.getId()
                        );
                    }
                } catch (Exception e) {
                    LOG.error("Kategori {} için bekleyen şikayetler atanırken hata oluştu: {}", category.getId(), e.getMessage());
                }
            });
    }

    /**
     * Tüm çalışanlara ROLE_EMPLOYEE rolünü ekler.
     * Bu metot sistem başlatılırken veya manuel olarak çağrılabilir.
     */
    @Transactional
    public void assignEmployeeRoleToAllEmployees() {
        LOG.debug("Assigning ROLE_EMPLOYEE to all employees");
        try {
            List<Employee> employees = employeeRepository.findAllWithEagerRelationships();
            for (Employee employee : employees) {
                assignEmployeeRole(employee);
            }
        } catch (Exception e) {
            LOG.error("Çalışanlara rol atama sırasında hata oluştu: {}", e.getMessage());
        }
    }

    @Override
    public void assignPendingComplaintsForEmployee(Long employeeId) {
        employeeRepository.findOneWithEagerRelationships(employeeId).ifPresent(this::assignComplaintsAwaitingAssignment);
    }

    @Override
    public Optional<EmployeeDTO> partialUpdate(EmployeeDTO employeeDTO) {
        LOG.debug("Request to partially update Employee : {}", employeeDTO);

        return employeeRepository
            .findById(employeeDTO.getId())
            .map(existingEmployee -> {
                employeeMapper.partialUpdate(existingEmployee, employeeDTO);

                return existingEmployee;
            })
            .map(employeeRepository::save)
            .map(savedEmployee -> {
                // Kullanıcıya ROLE_EMPLOYEE rolünü ekle (kısmi güncelleme sırasında kontrol et)
                assignEmployeeRole(savedEmployee);
                assignComplaintsAwaitingAssignment(savedEmployee);
                return savedEmployee;
            })
            .map(employeeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> findAll() {
        LOG.debug("Request to get all Employees");
        return employeeRepository
            .findAllWithEagerRelationships()
            .stream()
            .map(employeeMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    public Page<EmployeeDTO> findAllWithEagerRelationships(Pageable pageable) {
        return employeeRepository.findAllWithEagerRelationships(pageable).map(employeeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EmployeeDTO> findOne(Long id) {
        LOG.debug("Request to get Employee : {}", id);
        return employeeRepository.findOneWithEagerRelationships(id).map(employeeMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Employee : {}", id);

        // İlişkili kategorileri temizle
        Employee employee = employeeRepository
            .findOneWithEagerRelationships(id)
            .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));

        // Önce çalışana bağlı şikayetleri boşa çıkar
        List<Complaint> linkedComplaints = complaintRepository.findAllByAssignedEmployeeId(id);
        if (!linkedComplaints.isEmpty()) {
            LOG.debug("Employee {} is assigned to {} complaints, removing assignment", id, linkedComplaints.size());
            linkedComplaints.forEach(complaint -> complaint.setAssignedEmployee(null));
            complaintRepository.saveAll(linkedComplaints);
        }

        if (employee.getCategories() != null) {
            employee
                .getCategories()
                .forEach(category -> {
                    category.getEmployees().remove(employee);
                });
            employee.getCategories().clear();
        }

        employeeRepository.deleteById(id);
    }
}
