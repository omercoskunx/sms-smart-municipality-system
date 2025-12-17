package com.sms.myapp.service.impl;

import com.sms.myapp.domain.Category;
import com.sms.myapp.domain.Employee;
import com.sms.myapp.repository.CategoryRepository;
import com.sms.myapp.repository.EmployeeRepository;
import com.sms.myapp.service.CategoryService;
import com.sms.myapp.service.EmployeeService;
import com.sms.myapp.service.dto.CategoryDTO;
import com.sms.myapp.service.mapper.CategoryMapper;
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
 * Service Implementation for managing {@link com.sms.myapp.domain.Category}.
 */
@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private static final Logger LOG = LoggerFactory.getLogger(CategoryServiceImpl.class);

    private final CategoryRepository categoryRepository;
    private final EmployeeRepository employeeRepository;
    private final CategoryMapper categoryMapper;
    private final EmployeeService employeeService;

    public CategoryServiceImpl(
        CategoryRepository categoryRepository,
        EmployeeRepository employeeRepository,
        CategoryMapper categoryMapper,
        EmployeeService employeeService
    ) {
        this.categoryRepository = categoryRepository;
        this.employeeRepository = employeeRepository;
        this.categoryMapper = categoryMapper;
        this.employeeService = employeeService;
    }

    @Override
    public CategoryDTO save(CategoryDTO categoryDTO) {
        LOG.debug("Request to save Category : {}", categoryDTO);
        final Category category = categoryMapper.toEntity(categoryDTO);

        // Çalışan ilişkilerini düzgün şekilde ayarla
        if (categoryDTO.getEmployees() != null && !categoryDTO.getEmployees().isEmpty()) {
            LOG.debug("Kategoriye {} çalışan atanacak", categoryDTO.getEmployees().size());
            Set<Employee> employees = new HashSet<>();

            // Mevcut çalışanları getir ve ilişkileri kur
            categoryDTO
                .getEmployees()
                .forEach(employeeDTO -> {
                    Employee employee = employeeRepository
                        .findById(employeeDTO.getId())
                        .orElseThrow(() -> new RuntimeException("Employee not found with id: " + employeeDTO.getId()));

                    LOG.debug(
                        "Çalışan bulundu: ID={}, Ad={}, Soyad={}, Email={}",
                        employee.getId(),
                        employee.getFirstName(),
                        employee.getLastName(),
                        employee.getEmail()
                    );

                    employees.add(employee);
                });

            category.setEmployees(employees);
            LOG.debug("Kategori-çalışan ilişkisi kuruldu, {} çalışan", employees.size());
        }

        Category savedCategory = categoryRepository.save(category);
        LOG.debug(
            "Kategori kaydedildi, ID: {}, Çalışan sayısı: {}",
            savedCategory.getId(),
            savedCategory.getEmployees() != null ? savedCategory.getEmployees().size() : 0
        );

        // Çift yönlü ilişkiyi açıkça güncelle
        if (savedCategory.getEmployees() != null) {
            savedCategory
                .getEmployees()
                .forEach(employee -> {
                    if (employee.getCategories() == null) {
                        employee.setCategories(new HashSet<>());
                    }

                    if (!employee.getCategories().contains(savedCategory)) {
                        employee.getCategories().add(savedCategory);
                        employeeRepository.save(employee);
                        LOG.debug("Çalışan ({}) için kategori ({}) ilişkisi kuruldu", employee.getId(), savedCategory.getId());
                    }
                });
        }

        assignComplaintsToEmployees(savedCategory.getEmployees());
        return categoryMapper.toDto(savedCategory);
    }

    @Override
    public CategoryDTO update(CategoryDTO categoryDTO) {
        LOG.debug("Request to update Category : {}", categoryDTO);

        // Önce mevcut kategoriyi ve çalışanlarını al
        Category existingCategory = categoryRepository
            .findOneWithEagerRelationships(categoryDTO.getId())
            .orElseThrow(() -> new RuntimeException("Category not found with id: " + categoryDTO.getId()));

        LOG.debug(
            "Güncellenen kategori: ID={}, Ad={}, Mevcut çalışan sayısı={}",
            existingCategory.getId(),
            existingCategory.getName(),
            existingCategory.getEmployees() != null ? existingCategory.getEmployees().size() : 0
        );

        boolean employeesProvided = categoryDTO.getEmployees() != null;

        if (employeesProvided && existingCategory.getEmployees() != null) {
            LOG.debug("Mevcut çalışanlardan kategori ilişkisini temizleme");

            existingCategory
                .getEmployees()
                .forEach(employee -> {
                    LOG.debug("Çalışan ID={} için kategori ilişkisi kaldırılıyor", employee.getId());

                    if (employee.getCategories() != null) {
                        employee.getCategories().removeIf(cat -> cat.getId().equals(existingCategory.getId()));
                        employeeRepository.save(employee);
                        LOG.debug("Çalışandan kategori ilişkisi kaldırıldı");
                    }
                });

            existingCategory.getEmployees().clear();
            categoryRepository.save(existingCategory);
            LOG.debug("Kategoriden çalışan ilişkileri temizlendi");
        }

        if (employeesProvided) {
            if (categoryDTO.getEmployees() != null && !categoryDTO.getEmployees().isEmpty()) {
                LOG.debug("Kategoriye {} yeni çalışan atanacak", categoryDTO.getEmployees().size());

                Set<Employee> employees = new HashSet<>();
                categoryDTO
                    .getEmployees()
                    .forEach(employeeDTO -> {
                        Employee employee = employeeRepository
                            .findById(employeeDTO.getId())
                            .orElseThrow(() -> new RuntimeException("Employee not found with id: " + employeeDTO.getId()));

                        LOG.debug(
                            "Çalışan bulundu: ID={}, Ad={}, Soyad={}",
                            employee.getId(),
                            employee.getFirstName(),
                            employee.getLastName()
                        );

                        employees.add(employee);

                        if (employee.getCategories() == null) {
                            employee.setCategories(new HashSet<>());
                        }
                        employee.getCategories().add(existingCategory);
                        employeeRepository.save(employee);
                        LOG.debug("Çalışana kategori eklendi");
                    });

                existingCategory.setEmployees(employees);
            } else {
                LOG.debug("Kategori çalışan listesi boş gönderildi, mevcut atamalar temizlenmiş olacak");
                existingCategory.setEmployees(new HashSet<>());
            }
        }

        // Diğer alanları güncelle
        existingCategory.setName(categoryDTO.getName());
        existingCategory.setDescription(categoryDTO.getDescription());

        Category savedCategory = categoryRepository.save(existingCategory);
        LOG.debug(
            "Kategori güncellendi, ID: {}, Çalışan sayısı: {}",
            savedCategory.getId(),
            savedCategory.getEmployees() != null ? savedCategory.getEmployees().size() : 0
        );

        assignComplaintsToEmployees(savedCategory.getEmployees());
        return categoryMapper.toDto(savedCategory);
    }

    private void assignComplaintsToEmployees(Set<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            return;
        }
        employees.forEach(employee -> {
            try {
                employeeService.assignPendingComplaintsForEmployee(employee.getId());
            } catch (Exception e) {
                LOG.error("Çalışan {} için bekleyen şikayetler atanırken hata oluştu: {}", employee.getId(), e.getMessage());
            }
        });
    }

    @Override
    public Optional<CategoryDTO> partialUpdate(CategoryDTO categoryDTO) {
        LOG.debug("Request to partially update Category : {}", categoryDTO);

        return categoryRepository
            .findById(categoryDTO.getId())
            .map(existingCategory -> {
                categoryMapper.partialUpdate(existingCategory, categoryDTO);

                return existingCategory;
            })
            .map(categoryRepository::save)
            .map(categoryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> findAll() {
        LOG.debug("Request to get all Categories");
        return categoryRepository.findAll().stream().map(categoryMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    public Page<CategoryDTO> findAllWithEagerRelationships(Pageable pageable) {
        return categoryRepository.findAllWithEagerRelationships(pageable).map(categoryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoryDTO> findOne(Long id) {
        LOG.debug("Request to get Category : {}", id);
        return categoryRepository.findOneWithEagerRelationships(id).map(categoryMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Category : {}", id);

        // İlişkili çalışanlardan bu kategoriyi kaldır
        Category category = categoryRepository
            .findOneWithEagerRelationships(id)
            .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));

        if (category.getEmployees() != null) {
            category
                .getEmployees()
                .forEach(employee -> {
                    if (employee.getCategories() != null) {
                        employee.getCategories().remove(category);
                    }
                });
            category.getEmployees().clear();
        }

        categoryRepository.deleteById(id);
    }
}
