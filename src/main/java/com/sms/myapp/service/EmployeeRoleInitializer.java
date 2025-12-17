package com.sms.myapp.service;

import com.sms.myapp.domain.Authority;
import com.sms.myapp.repository.AuthorityRepository;
import com.sms.myapp.security.AuthoritiesConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Uygulama başlangıcında çalışarak tüm çalışanlara ROLE_EMPLOYEE rolü atar.
 */
@Component
public class EmployeeRoleInitializer {

    private static final Logger LOG = LoggerFactory.getLogger(EmployeeRoleInitializer.class);
    private final EmployeeService employeeService;
    private final AuthorityRepository authorityRepository;

    public EmployeeRoleInitializer(EmployeeService employeeService, AuthorityRepository authorityRepository) {
        this.employeeService = employeeService;
        this.authorityRepository = authorityRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void assignEmployeeRolesToAllEmployees() {
        LOG.info("Uygulama başladı, ROLE_EMPLOYEE rolü kontrol ediliyor...");

        try {
            // Önce ROLE_EMPLOYEE rolünün varlığını kontrol et ve yoksa oluştur
            if (!authorityRepository.existsById(AuthoritiesConstants.EMPLOYEE)) {
                LOG.info("ROLE_EMPLOYEE rolü bulunamadı, oluşturuluyor...");
                Authority employeeAuthority = new Authority();
                employeeAuthority.setName(AuthoritiesConstants.EMPLOYEE);
                authorityRepository.save(employeeAuthority);
                LOG.info("ROLE_EMPLOYEE rolü oluşturuldu");
            }

            // Şimdi çalışanlara rol atayabiliriz
            LOG.info("Tüm çalışanlara ROLE_EMPLOYEE rolü atanıyor...");
            employeeService.assignEmployeeRoleToAllEmployees();
            LOG.info("Rol atama işlemi tamamlandı");
        } catch (Exception e) {
            LOG.error("Rol atama işlemi sırasında hata oluştu: {}", e.getMessage());
        }
    }
}
