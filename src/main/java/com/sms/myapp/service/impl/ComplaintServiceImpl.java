package com.sms.myapp.service.impl;

import com.sms.myapp.domain.Category;
import com.sms.myapp.domain.Complaint;
import com.sms.myapp.domain.Employee;
import com.sms.myapp.domain.Notification;
import com.sms.myapp.domain.Region;
import com.sms.myapp.domain.User;
import com.sms.myapp.domain.enumeration.NotificationType;
import com.sms.myapp.repository.CategoryRepository;
import com.sms.myapp.repository.ComplaintRepository;
import com.sms.myapp.repository.EmployeeRepository;
import com.sms.myapp.repository.NotificationRepository;
import com.sms.myapp.repository.RegionRepository;
import com.sms.myapp.repository.UserRepository;
import com.sms.myapp.security.SecurityUtils;
import com.sms.myapp.service.ComplaintService;
import com.sms.myapp.service.WebSocketService;
import com.sms.myapp.service.dto.ComplaintDTO;
import com.sms.myapp.service.dto.RegionDTO;
import com.sms.myapp.service.mapper.ComplaintMapper;
import com.sms.myapp.service.mapper.RegionMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
 * Service Implementation for managing {@link com.sms.myapp.domain.Complaint}.
 */
@Service
@Transactional
public class ComplaintServiceImpl implements ComplaintService {

    private static final Logger LOG = LoggerFactory.getLogger(ComplaintServiceImpl.class);

    private final ComplaintRepository complaintRepository;
    private final NotificationRepository notificationRepository;
    private final CategoryRepository categoryRepository;
    private final RegionRepository regionRepository;
    private final ComplaintMapper complaintMapper;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final RegionMapper regionMapper;
    private final WebSocketService webSocketService;

    private static class PendingNotification {

        private final String message;
        private final NotificationType type;
        private final User targetUser;

        private PendingNotification(String message, NotificationType type, User targetUser) {
            this.message = message;
            this.type = type;
            this.targetUser = targetUser;
        }
    }

    public ComplaintServiceImpl(
        ComplaintRepository complaintRepository,
        NotificationRepository notificationRepository,
        CategoryRepository categoryRepository,
        RegionRepository regionRepository,
        ComplaintMapper complaintMapper,
        EmployeeRepository employeeRepository,
        UserRepository userRepository,
        RegionMapper regionMapper,
        WebSocketService webSocketService
    ) {
        this.complaintRepository = complaintRepository;
        this.notificationRepository = notificationRepository;
        this.categoryRepository = categoryRepository;
        this.regionRepository = regionRepository;
        this.complaintMapper = complaintMapper;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.regionMapper = regionMapper;
        this.webSocketService = webSocketService;
    }

    @Override
    public ComplaintDTO save(ComplaintDTO complaintDTO) {
        LOG.debug("Request to save Complaint : {}", complaintDTO);
        LOG.debug("Şikayet kategori ID: {}", complaintDTO.getCategory() != null ? complaintDTO.getCategory().getId() : "ATANMAMIŞ");
        LOG.debug("Şikayet bölge ID: {}", complaintDTO.getRegion() != null ? complaintDTO.getRegion().getId() : "ATANMAMIŞ");
        LOG.debug(
            "Şikayet atanan çalışan ID: {}",
            complaintDTO.getAssignedEmployee() != null ? complaintDTO.getAssignedEmployee().getId() : "ATANMAMIŞ"
        );

        // DTO içerisindeki kategori ve bölge ilişkilerine ait nesnelerin içeriğini logla
        if (complaintDTO.getCategory() != null) {
            LOG.debug(
                "Frontend'den gelen kategori objesi: ID={}, Adı={}",
                complaintDTO.getCategory().getId(),
                complaintDTO.getCategory().getName() != null ? complaintDTO.getCategory().getName() : "isim gönderilmemiş"
            );
        }

        if (complaintDTO.getAssignedEmployee() != null) {
            LOG.debug(
                "Frontend'den gelen çalışan objesi: ID={}, Adı={}, Soyadı={}",
                complaintDTO.getAssignedEmployee().getId(),
                complaintDTO.getAssignedEmployee().getFirstName() != null
                    ? complaintDTO.getAssignedEmployee().getFirstName()
                    : "isim gönderilmemiş",
                complaintDTO.getAssignedEmployee().getLastName() != null
                    ? complaintDTO.getAssignedEmployee().getLastName()
                    : "soyad gönderilmemiş"
            );
        }

        // Bildirimleri daha sonra kaydetmek için geçici liste
        List<PendingNotification> pendingNotifications = new ArrayList<>();

        // Mevcut oturum açmış kullanıcıyı al
        String userLogin = SecurityUtils.getCurrentUserLogin().orElse(null);
        LOG.debug("Mevcut kullanıcı: {}", userLogin);

        // Kategori ve bölge ID'lerini sakla (dönüşüm sonrası kontrol etmek için)
        Long categoryId = complaintDTO.getCategory() != null ? complaintDTO.getCategory().getId() : null;
        final Long initialRegionId = complaintDTO.getRegion() != null ? complaintDTO.getRegion().getId() : null;
        Long employeeId = complaintDTO.getAssignedEmployee() != null ? complaintDTO.getAssignedEmployee().getId() : null;

        // Eğer konum bilgisi varsa ve bölge seçilmemişse, en yakın bölgeyi otomatik olarak belirle
        if (
            complaintDTO.getLatitude() != null &&
            complaintDTO.getLongitude() != null &&
            (complaintDTO.getRegion() == null || complaintDTO.getRegion().getId() == null)
        ) {
            LOG.debug(
                "Konum bilgisi mevcut (Lat: {}, Long: {}), ancak bölge seçilmemiş. En yakın bölge bulunuyor...",
                complaintDTO.getLatitude(),
                complaintDTO.getLongitude()
            );

            Optional<RegionDTO> nearestRegion = findNearestRegion(complaintDTO.getLatitude(), complaintDTO.getLongitude());

            if (nearestRegion.isPresent()) {
                LOG.debug("En yakın bölge bulundu: {}", nearestRegion.get().getName());
                complaintDTO.setRegion(nearestRegion.get());
                // regionId güncellemeye gerek yok, kullanılmıyor
            } else {
                LOG.warn("Konum için yakın bölge bulunamadı");
            }
        }

        Complaint complaint = complaintMapper.toEntity(complaintDTO);

        // ÖNEMLİ: Eğer mevcut kullanıcı varsa ve şikayet yeni oluşturuluyorsa, kullanıcıyı ata
        if (userLogin != null && (complaint.getId() == null || complaint.getUser() == null)) {
            LOG.debug("Şikayete kullanıcı atanıyor: {}", userLogin);
            userRepository
                .findOneByLogin(userLogin)
                .ifPresent(user -> {
                    complaint.setUser(user);
                    LOG.debug("Kullanıcı atandı: {}", user.getLogin());
                });
        } else {
            LOG.debug("Kullanıcı atanmadı. Mevcut kullanıcı: {}, Şikayet ID: {}", userLogin, complaint.getId());
        }

        // Entity dönüşümünden sonra tüm nesneyi logla
        LOG.debug("Map işleminden sonra oluşturulan complaint entity: {}", complaint);
        LOG.debug(
            "Entity'ye dönüştürüldükten sonra kategori bilgisi: {}",
            complaint.getCategory() != null
                ? "ID=" + complaint.getCategory().getId() + ", Name=" + complaint.getCategory().getName()
                : "null"
        );
        LOG.debug(
            "Entity'ye dönüştürüldükten sonra çalışan bilgisi: {}",
            complaint.getAssignedEmployee() != null ? "ID=" + complaint.getAssignedEmployee().getId() : "null"
        );

        // Entity'den kategori ID'sini kontrol et ve eksikse düzelt
        if (categoryId != null && (complaint.getCategory() == null || complaint.getCategory().getId() == null)) {
            LOG.warn("Entity dönüşümünden sonra şikayet bir kategoriye atanmamış! Kategori bilgisi kaybolmuş olabilir. Düzeltiliyor...");

            // Kategori Repository'den kategoriyi bulup şikayete atayalım
            Category category = categoryRepository
                .findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Kategori bulunamadı: " + categoryId));
            complaint.setCategory(category);
            LOG.debug("Kategori bilgisi düzeltildi, ID: {}, Ad: {}", category.getId(), category.getName());
        } else if (complaint.getCategory() != null && complaint.getCategory().getId() != null) {
            LOG.debug("Entity dönüşümünden sonra kategori ID: {}", complaint.getCategory().getId());
        }

        // Bölge kontrolü
        if (initialRegionId != null && (complaint.getRegion() == null || complaint.getRegion().getId() == null)) {
            LOG.warn("Entity dönüşümünden sonra şikayet bir bölgeye atanmamış! Bölge bilgisi kaybolmuş olabilir. Düzeltiliyor...");
            // Region Repository'den bölgeyi bulup şikayete atayalım
            Region region = regionRepository
                .findById(initialRegionId)
                .orElseThrow(() -> new RuntimeException("Bölge bulunamadı: " + initialRegionId));
            complaint.setRegion(region);
            LOG.debug("Bölge bilgisi düzeltildi, ID: {}, Ad: {}", region.getId(), region.getName());
        }

        // Çalışan kontrolü - Eğer DTO'da çalışan varsa ama entity'de yoksa düzelt
        if (employeeId != null && (complaint.getAssignedEmployee() == null || complaint.getAssignedEmployee().getId() == null)) {
            LOG.warn("Entity dönüşümünden sonra şikayet bir çalışana atanmamış! Çalışan bilgisi kaybolmuş olabilir. Düzeltiliyor...");

            try {
                // Çalışanı veritabanından employeeRepository ile bul
                Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);

                if (employeeOpt.isPresent()) {
                    Employee employee = employeeOpt.get();
                    complaint.setAssignedEmployee(employee);
                    LOG.debug(
                        "Çalışan bilgisi düzeltildi, ID: {}, Ad: {}, Soyad: {}",
                        employee.getId(),
                        employee.getFirstName(),
                        employee.getLastName()
                    );
                } else {
                    LOG.warn("Çalışan bulunamadı: {}", employeeId);
                }
            } catch (Exception e) {
                LOG.error("Çalışan bilgisi düzeltme hatası: {}", e.getMessage());
            }
        } else if (complaint.getAssignedEmployee() != null && complaint.getAssignedEmployee().getId() != null) {
            LOG.debug("Entity dönüşümünden sonra çalışan ID: {}", complaint.getAssignedEmployee().getId());
        }

        // Yeni şikayet oluşturulduğunda otomatik olarak atama yapma
        // Sadece herhangi bir çalışan manuel atanmamışsa ve kategori varsa otomatik atama yap
        if (
            complaint.getId() == null &&
            complaint.getAssignedEmployee() == null &&
            complaint.getCategory() != null &&
            complaint.getCategory().getId() != null
        ) {
            LOG.debug("Yeni şikayet oluşturuluyor, kategori ID: {}", complaint.getCategory().getId());

            try {
                // İlgili kategoriyi çalışanlarıyla birlikte getir
                Optional<Category> categoryWithEmployees = categoryRepository.findOneWithEagerRelationships(
                    complaint.getCategory().getId()
                );

                if (categoryWithEmployees.isPresent()) {
                    Category category = categoryWithEmployees.get();
                    LOG.debug(
                        "Kategori bulundu: {}, çalışan sayısı: {}",
                        category.getName(),
                        category.getEmployees() != null ? category.getEmployees().size() : 0
                    );

                    // Debug: Kategori detaylarını incele
                    if (category.getEmployees() != null) {
                        for (Employee emp : category.getEmployees()) {
                            LOG.debug(
                                "Kategori çalışanı: ID={}, Ad={}, Soyad={}, Email={}, User={}",
                                emp.getId(),
                                emp.getFirstName(),
                                emp.getLastName(),
                                emp.getEmail(),
                                emp.getUser() != null ? emp.getUser().getLogin() : "null"
                            );
                        }
                    }

                    if (category.getEmployees() != null && !category.getEmployees().isEmpty()) {
                        Set<Employee> employees = category.getEmployees();
                        LOG.debug("Kategoride {} çalışan bulundu", employees.size());

                        // Debug: Tüm çalışanları listele
                        employees.forEach(emp -> {
                            LOG.debug(
                                "Kategori çalışanı: ID={}, Ad={}, Soyad={}, Email={}, User={}",
                                emp.getId(),
                                emp.getFirstName(),
                                emp.getLastName(),
                                emp.getEmail(),
                                emp.getUser() != null ? emp.getUser().getLogin() : "null"
                            );
                        });

                        // Eğer çalışan atanmamışsa, kategorideki çalışanlardan birini ata
                        if (complaint.getAssignedEmployee() == null) {
                            // Basit bir atama - ilk çalışanı seç
                            Employee selectedEmployee = employees.iterator().next();
                            complaint.setAssignedEmployee(selectedEmployee);
                            LOG.debug(
                                "Şikayete çalışan atandı: ID={}, Ad={}, Soyad={}, Email={}, User={}",
                                selectedEmployee.getId(),
                                selectedEmployee.getFirstName(),
                                selectedEmployee.getLastName(),
                                selectedEmployee.getEmail(),
                                selectedEmployee.getUser() != null ? selectedEmployee.getUser().getLogin() : "null"
                            );

                            // Atanan çalışana bildirim gönder
                            if (selectedEmployee.getUser() != null) {
                                LOG.debug("Atanan çalışanın kullanıcısı bulundu, bildirim gönderiliyor...");
                                pendingNotifications.add(
                                    new PendingNotification(
                                        "Size yeni bir şikayet atandı: " + complaint.getTitle(),
                                        NotificationType.ASSIGNMENT,
                                        selectedEmployee.getUser()
                                    )
                                );
                                LOG.debug("Bildirim kuyruğa alındı (atanan çalışan için).");
                            } else {
                                LOG.warn(
                                    "Atanan çalışanın (ID: {}) kullanıcı kaydı bulunamadı! Bildirim gönderilemedi.",
                                    selectedEmployee.getId()
                                );
                            }

                            // Kategorideki tüm diğer çalışanlara da bildirim gönder
                            String categoryName = category.getName();
                            for (Employee employee : employees) {
                                // Atanan çalışana zaten bildirim gönderildiği için onu atla
                                if (employee.getId().equals(selectedEmployee.getId())) {
                                    continue;
                                }

                                if (employee.getUser() != null) {
                                    String message = String.format(
                                        "%s kategorisine ait yeni bir şikayet eklendi ve %s %s'a atandı: %s",
                                        categoryName,
                                        selectedEmployee.getFirstName(),
                                        selectedEmployee.getLastName(),
                                        complaint.getTitle()
                                    );

                                    pendingNotifications.add(
                                        new PendingNotification(message, NotificationType.NEW_COMPLAINT, employee.getUser())
                                    );
                                    LOG.debug(
                                        "Kategori çalışanı için bildirim kuyruğa alındı: Çalışan={}, Kullanıcı={}, Mesaj={}",
                                        employee.getId(),
                                        employee.getUser().getLogin(),
                                        message
                                    );
                                }
                            }
                        } else {
                            LOG.debug("Şikayete zaten bir çalışan atanmış: ID={}", complaint.getAssignedEmployee().getId());
                        }
                    } else {
                        LOG.warn("Kategoride (ID: {}) çalışan bulunamadı! Otomatik atama yapılamadı.", category.getId());
                    }
                } else {
                    LOG.warn("Kategori bulunamadı! ID: {}", complaint.getCategory().getId());
                }
            } catch (Exception e) {
                LOG.error("Kategori çalışanları atama sırasında hata: {}", e.getMessage());
                // İşleme devam et, çalışan ataması olmadan şikayeti kaydedeceğiz
            }
        } else if (complaint.getId() == null) {
            // Yeni şikayet ama kategori bilgisi yok
            LOG.warn("Yeni şikayet oluşturuluyor, ancak kategori bilgisi bulunamadı! Çalışan ataması yapılamayacak.");
        }

        // Hiçbir atama yapılmadıysa normal kaydetme işlemine devam et
        Complaint savedComplaint = complaintRepository.save(complaint);

        // Şikayet kaydedildikten sonra bekleyen bildirimleri persist et ve gönder
        if (!pendingNotifications.isEmpty()) {
            LOG.debug("Kuyruğa alınmış {} bildirim işleniyor...", pendingNotifications.size());
            for (PendingNotification pendingNotification : pendingNotifications) {
                Notification notification = new Notification();
                notification.setMessage(pendingNotification.message);
                notification.setCreatedDate(Instant.now());
                notification.setType(pendingNotification.type);
                notification.setIsRead(false);
                notification.setComplaint(savedComplaint);
                notification.setUser(pendingNotification.targetUser);
                Notification savedNotification = notificationRepository.save(notification);
                webSocketService.sendNotificationToUser(savedNotification);
            }
        }

        // Kaydedildikten sonra son durumu kontrol et
        LOG.debug(
            "Şikayet kaydedildi, ID: {}, Kategori: {}, Bölge: {}, Atanan çalışan: {}",
            savedComplaint.getId(),
            savedComplaint.getCategory() != null ? savedComplaint.getCategory().getId() : "atanmadı",
            savedComplaint.getRegion() != null ? savedComplaint.getRegion().getId() : "atanmadı",
            savedComplaint.getAssignedEmployee() != null ? savedComplaint.getAssignedEmployee().getId() : "atanmadı"
        );

        // Veritabanından tam ilişkilerle tekrar oku
        Complaint verifiedComplaint = complaintRepository.findOneWithEagerRelationships(savedComplaint.getId()).orElse(null);
        if (verifiedComplaint != null) {
            LOG.debug(
                "Veritabanından doğrulama - Şikayet ID: {}, Kategori: {}, Bölge: {}, Atanan çalışan: {}",
                verifiedComplaint.getId(),
                verifiedComplaint.getCategory() != null
                    ? verifiedComplaint.getCategory().getId() + " - " + verifiedComplaint.getCategory().getName()
                    : "atanmadı",
                verifiedComplaint.getRegion() != null
                    ? verifiedComplaint.getRegion().getId() + " - " + verifiedComplaint.getRegion().getName()
                    : "atanmadı",
                verifiedComplaint.getAssignedEmployee() != null
                    ? verifiedComplaint.getAssignedEmployee().getId() +
                    " - " +
                    verifiedComplaint.getAssignedEmployee().getFirstName() +
                    " " +
                    verifiedComplaint.getAssignedEmployee().getLastName()
                    : "atanmadı"
            );

            // Kategori ve çalışanları doğru maplayarak DTO'ya dönüştür
            ComplaintDTO resultDTO = complaintMapper.toDto(verifiedComplaint);

            LOG.debug(
                "Son oluşturulan DTO: Kategori={}, Bölge={}, Çalışan={}",
                resultDTO.getCategory() != null ? resultDTO.getCategory().getName() : "null",
                resultDTO.getRegion() != null ? resultDTO.getRegion().getName() : "null",
                resultDTO.getAssignedEmployee() != null
                    ? resultDTO.getAssignedEmployee().getFirstName() + " " + resultDTO.getAssignedEmployee().getLastName()
                    : "null"
            );

            return resultDTO;
        }

        return complaintMapper.toDto(savedComplaint);
    }

    @Override
    public ComplaintDTO update(ComplaintDTO complaintDTO) {
        LOG.debug("Request to update Complaint : {}", complaintDTO);
        LOG.debug("Kategori bilgisi: {}", complaintDTO.getCategory());
        LOG.debug("Atanan çalışan bilgisi: {}", complaintDTO.getAssignedEmployee());
        LOG.debug("Bölge bilgisi: {}", complaintDTO.getRegion());

        // Gelen istek JSON verisini detaylı logla
        try {
            // Jackson ObjectMapper ile JSON'a dönüştürme
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            String json = mapper.writeValueAsString(complaintDTO);
            LOG.debug("Gelen istek JSON: {}", json);
        } catch (Exception e) {
            LOG.warn("JSON dönüşüm hatası: {}", e.getMessage());
        }

        // Önce mevcut şikayeti getir
        Complaint existingComplaint = complaintRepository
            .findOneWithEagerRelationships(complaintDTO.getId())
            .orElseThrow(() -> new RuntimeException("Complaint not found with id: " + complaintDTO.getId()));

        LOG.debug(
            "Var olan şikayet bilgileri: ID={}, Kategori={}, Bölge={}, Çalışan={}",
            existingComplaint.getId(),
            existingComplaint.getCategory() != null ? existingComplaint.getCategory().getId() : "yok",
            existingComplaint.getRegion() != null ? existingComplaint.getRegion().getId() : "yok",
            existingComplaint.getAssignedEmployee() != null ? existingComplaint.getAssignedEmployee().getId() : "yok"
        );

        // Kategori, çalışan ve bölge ID'lerini sakla
        Long categoryId = complaintDTO.getCategory() != null ? complaintDTO.getCategory().getId() : null;
        Long regionId = complaintDTO.getRegion() != null ? complaintDTO.getRegion().getId() : null;
        Long employeeId = complaintDTO.getAssignedEmployee() != null ? complaintDTO.getAssignedEmployee().getId() : null;

        LOG.debug("Gelen DTO'daki ID'ler - Kategori: {}, Bölge: {}, Çalışan: {}", categoryId, regionId, employeeId);

        // Yeni şikayeti oluştur
        Complaint newComplaint = complaintMapper.toEntity(complaintDTO);

        LOG.debug(
            "Entity'e dönüştürülmüş yeni şikayet bilgileri: Kategori={}, Bölge={}, Çalışan={}",
            newComplaint.getCategory() != null ? newComplaint.getCategory().getId() : "yok",
            newComplaint.getRegion() != null ? newComplaint.getRegion().getId() : "yok",
            newComplaint.getAssignedEmployee() != null ? newComplaint.getAssignedEmployee().getId() : "yok"
        );

        // Kategori, bölge ve çalışan ilişkilerini kontrol et ve gerekirse düzelt
        if (categoryId != null && (newComplaint.getCategory() == null || newComplaint.getCategory().getId() == null)) {
            LOG.debug("Kategori bilgisi düzeltiliyor. ID: {}", categoryId);
            Category category = categoryRepository
                .findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Kategori bulunamadı: " + categoryId));
            newComplaint.setCategory(category);
        }

        if (regionId != null && (newComplaint.getRegion() == null || newComplaint.getRegion().getId() == null)) {
            LOG.debug("Bölge bilgisi düzeltiliyor. ID: {}", regionId);
            Region region = regionRepository.findById(regionId).orElseThrow(() -> new RuntimeException("Bölge bulunamadı: " + regionId));
            newComplaint.setRegion(region);
        }

        // Çalışan ataması iyileştirildi
        if (employeeId != null && employeeId > 0) {
            // Entity mapper çalışan bilgisini doğru aktarmadıysa
            if (newComplaint.getAssignedEmployee() == null || newComplaint.getAssignedEmployee().getId() == null) {
                LOG.debug(
                    "Çalışan bilgisi mapperdan doğru gelmedi. Çalışanı direkt EmployeeRepository'den sorguluyorum. ID: {}",
                    employeeId
                );
                Employee employee = employeeRepository
                    .findById(employeeId)
                    .orElseThrow(() -> new RuntimeException("Çalışan bulunamadı: " + employeeId));

                LOG.debug(
                    "Bulunan çalışan: ID={}, Ad={}, Soyad={}, Email={}",
                    employee.getId(),
                    employee.getFirstName(),
                    employee.getLastName(),
                    employee.getEmail()
                );

                newComplaint.setAssignedEmployee(employee);
                LOG.debug("Şikayete çalışan atandı: {}", employee.getId());
            } else {
                LOG.debug("Mapper'ın oluşturduğu çalışan nesnesi zaten mevcut, detayları: {}", newComplaint.getAssignedEmployee());

                // Mevcut çalışan varsa, EmployeeRepository'den tam detaylarını yükle
                Long assignedEmployeeId = Objects.requireNonNull(newComplaint.getAssignedEmployee(), "Assigned employee missing").getId();
                Employee employee = employeeRepository
                    .findById(Objects.requireNonNull(assignedEmployeeId, "Assigned employee id is required"))
                    .orElseThrow(() -> new RuntimeException("Çalışan bulunamadı: " + assignedEmployeeId));

                // Çalışan nesnesini tam verilerle değiştir
                newComplaint.setAssignedEmployee(employee);
                LOG.debug("Çalışan nesnesi tam verilerle güncellendi: {}", employee.getId());
            }
        } else if (employeeId != null && employeeId == 0) {
            // Frontend tarafından gönderilen hatayı logla
            LOG.error("Frontend'den ID=0 olan çalışan gönderildi, bu muhtemelen bir hata durumu!");
            // Bu durumda çalışan atamasını kaldırmayalım, mevcut değeri koruyalım
            if (existingComplaint.getAssignedEmployee() != null) {
                LOG.debug("Mevcut çalışan korunuyor: {}", existingComplaint.getAssignedEmployee().getId());
                newComplaint.setAssignedEmployee(existingComplaint.getAssignedEmployee());
            } else {
                LOG.debug("Var olan bir çalışan atanmamış, null olarak bırakılıyor");
            }
        } else if (employeeId == null) {
            LOG.debug("Çalışan ID null geldi. Bu kasıtlı bir kaldırma mı kontrol edilecek...");
            // DTO'da çalışan yoksa bu kasıtlı bir kaldırma olabilir, ancak frontend hatası da olabilir
            if (complaintDTO.getAssignedEmployee() == null) {
                LOG.debug("DTO'da çalışan tamamen yok, çalışan ataması değiştirilmiyor");
                // Mevcut çalışanı koru
                if (existingComplaint.getAssignedEmployee() != null) {
                    LOG.debug("Mevcut çalışan korunuyor: {}", existingComplaint.getAssignedEmployee().getId());
                    newComplaint.setAssignedEmployee(existingComplaint.getAssignedEmployee());
                }
            } else {
                LOG.debug("DTO'da çalışan objesi var ama ID null: {}", complaintDTO.getAssignedEmployee());
                // Aşağıdaki durumlar kontrol edilebilir:
                // 1. Çalışan objesi var ama ID null - muhtemelen hata durumu
                // 2. ID dışında firstName/lastName gibi alanlar varsa - bazı bilgiler var

                // Güvenli tarafta kal ve mevcut çalışanı koru
                if (existingComplaint.getAssignedEmployee() != null) {
                    LOG.debug("Mevcut çalışan korunuyor: {}", existingComplaint.getAssignedEmployee().getId());
                    newComplaint.setAssignedEmployee(existingComplaint.getAssignedEmployee());
                }
            }
        }

        // Durum değişikliği bildirimi
        if (!existingComplaint.getStatus().equals(newComplaint.getStatus())) {
            LOG.debug("Complaint status changed from {} to {}", existingComplaint.getStatus(), newComplaint.getStatus());

            // Şikayet sahibine bildirim gönder
            if (existingComplaint.getUser() != null) {
                Notification notification = new Notification();
                notification.setMessage("Şikayetinizin durumu güncellendi: " + newComplaint.getStatus());
                notification.setCreatedDate(Instant.now());
                notification.setType(NotificationType.STATUS_UPDATE);
                notification.setIsRead(false);
                notification.setComplaint(existingComplaint);
                notification.setUser(existingComplaint.getUser());
                Notification savedNotification = notificationRepository.save(notification);

                // WebSocket ile gerçek zamanlı bildirim gönder
                webSocketService.sendNotificationToUser(savedNotification);

                LOG.debug(
                    "Şikayet sahibine durum değişikliği bildirimi gönderildi: Kullanıcı={}, Yeni Durum={}",
                    existingComplaint.getUser().getLogin(),
                    newComplaint.getStatus()
                );
            }
        }

        // Atama değişikliği bildirimi
        if (
            (existingComplaint.getAssignedEmployee() == null && newComplaint.getAssignedEmployee() != null) ||
            (existingComplaint.getAssignedEmployee() != null &&
                newComplaint.getAssignedEmployee() != null &&
                !existingComplaint.getAssignedEmployee().getId().equals(newComplaint.getAssignedEmployee().getId()))
        ) {
            LOG.debug(
                "Complaint assigned to a new employee: {}",
                newComplaint.getAssignedEmployee() != null
                    ? newComplaint.getAssignedEmployee().getFirstName() + " " + newComplaint.getAssignedEmployee().getLastName()
                    : "None"
            );

            // Yeni atanan çalışana bildirim gönder
            if (newComplaint.getAssignedEmployee() != null && newComplaint.getAssignedEmployee().getUser() != null) {
                Notification notification = new Notification();
                notification.setMessage("Size yeni bir şikayet atandı: " + newComplaint.getTitle());
                notification.setCreatedDate(Instant.now());
                notification.setType(NotificationType.ASSIGNMENT);
                notification.setIsRead(false);
                notification.setComplaint(existingComplaint);
                notification.setUser(newComplaint.getAssignedEmployee().getUser());
                Notification savedNotification = notificationRepository.save(notification);

                // WebSocket ile gerçek zamanlı bildirim gönder
                webSocketService.sendNotificationToUser(savedNotification);

                // Eğer yeni atanan çalışan bir kategoriye bağlıysa, o kategorideki diğer çalışanlara da bildirim gönder
                if (newComplaint.getCategory() != null && newComplaint.getCategory().getId() != null) {
                    Optional<Category> categoryWithEmployees = categoryRepository.findOneWithEagerRelationships(
                        newComplaint.getCategory().getId()
                    );

                    if (
                        categoryWithEmployees.isPresent() &&
                        categoryWithEmployees.get().getEmployees() != null &&
                        !categoryWithEmployees.get().getEmployees().isEmpty()
                    ) {
                        Set<Employee> employees = categoryWithEmployees.get().getEmployees();
                        String categoryName = categoryWithEmployees.get().getName();
                        Employee newlyAssignedEmployee = newComplaint.getAssignedEmployee();

                        for (Employee employee : employees) {
                            // Yeni atanan çalışana zaten bildirim gönderildiği için onu atla
                            if (employee.getId().equals(newlyAssignedEmployee.getId())) {
                                continue;
                            }

                            if (employee.getUser() != null) {
                                Notification categoryNotification = new Notification();
                                String message = String.format(
                                    "%s kategorisindeki bir şikayet %s %s'a atandı: %s",
                                    categoryName,
                                    newlyAssignedEmployee.getFirstName(),
                                    newlyAssignedEmployee.getLastName(),
                                    newComplaint.getTitle()
                                );

                                categoryNotification.setMessage(message);
                                categoryNotification.setCreatedDate(Instant.now());
                                categoryNotification.setType(NotificationType.ASSIGNMENT);
                                categoryNotification.setIsRead(false);
                                categoryNotification.setComplaint(existingComplaint);
                                categoryNotification.setUser(employee.getUser());
                                Notification savedCategoryNotification = notificationRepository.save(categoryNotification);

                                // WebSocket ile gerçek zamanlı bildirim gönder
                                webSocketService.sendNotificationToUser(savedCategoryNotification);

                                LOG.debug(
                                    "Kategori çalışanına bildirim gönderildi: Çalışan={}, Kullanıcı={}, Mesaj={}",
                                    employee.getId(),
                                    employee.getUser().getLogin(),
                                    message
                                );
                            }
                        }
                    }
                }

                LOG.debug(
                    "Atanan çalışana bildirim gönderildi: Çalışan={}, Kullanıcı={}, Mesaj={}",
                    newComplaint.getAssignedEmployee().getId(),
                    newComplaint.getAssignedEmployee().getUser().getLogin(),
                    "Size yeni bir şikayet atandı: " + newComplaint.getTitle()
                );
            }
        }

        // Kategori değişikliği bildirimi
        if (
            (existingComplaint.getCategory() == null && newComplaint.getCategory() != null) ||
            (existingComplaint.getCategory() != null &&
                newComplaint.getCategory() != null &&
                !existingComplaint.getCategory().getId().equals(newComplaint.getCategory().getId()))
        ) {
            LOG.debug(
                "Complaint category changed to: {}",
                newComplaint.getCategory() != null ? newComplaint.getCategory().getName() : "None"
            );

            // Yeni kategorideki çalışanlara bildirim gönder
            if (newComplaint.getCategory() != null && newComplaint.getCategory().getId() != null) {
                Optional<Category> categoryWithEmployees = categoryRepository.findOneWithEagerRelationships(
                    newComplaint.getCategory().getId()
                );

                if (
                    categoryWithEmployees.isPresent() &&
                    categoryWithEmployees.get().getEmployees() != null &&
                    !categoryWithEmployees.get().getEmployees().isEmpty()
                ) {
                    Set<Employee> employees = categoryWithEmployees.get().getEmployees();
                    String categoryName = categoryWithEmployees.get().getName();

                    LOG.debug("Kategoride {} çalışan bulundu, hepsine bildirim gönderiliyor", employees.size());

                    for (Employee employee : employees) {
                        if (employee.getUser() != null) {
                            Notification notification = new Notification();

                            // Daha açıklayıcı bir mesaj oluştur
                            String message = String.format(
                                "%s kategorisine ait yeni bir şikayet ataması yapıldı: %s",
                                categoryName,
                                newComplaint.getTitle()
                            );

                            notification.setMessage(message);
                            notification.setCreatedDate(Instant.now());
                            notification.setType(NotificationType.ASSIGNMENT); // Atama bildirimi olarak değiştir
                            notification.setIsRead(false);
                            notification.setComplaint(existingComplaint);
                            notification.setUser(employee.getUser());
                            Notification savedNotification = notificationRepository.save(notification);

                            // WebSocket ile gerçek zamanlı bildirim gönder
                            webSocketService.sendNotificationToUser(savedNotification);

                            LOG.debug(
                                "Kategori çalışanına bildirim gönderildi: Çalışan={}, Kullanıcı={}, Mesaj={}",
                                employee.getId(),
                                employee.getUser().getLogin(),
                                message
                            );
                        } else {
                            LOG.warn("Çalışanın (ID: {}) kullanıcı hesabı bulunamadı, bildirim gönderilemedi", employee.getId());
                        }
                    }
                } else {
                    LOG.warn("Kategori (ID: {}) için çalışan bulunamadı, bildirim gönderilemedi", newComplaint.getCategory().getId());
                }
            }
        }

        // Şikayeti veritabanına kaydet
        Complaint savedComplaint = complaintRepository.save(newComplaint);

        // Kaydedildikten sonra veritabanından tekrar kontrol et
        Complaint verifiedComplaint = complaintRepository.findOneWithEagerRelationships(savedComplaint.getId()).orElse(null);
        if (verifiedComplaint != null) {
            LOG.debug(
                "Veritabanında kaydedilmiş son durum: ID={}, Kategori: {}, Bölge: {}, Çalışan: {}",
                verifiedComplaint.getId(),
                verifiedComplaint.getCategory() != null
                    ? verifiedComplaint.getCategory().getId() + " - " + verifiedComplaint.getCategory().getName()
                    : "yok",
                verifiedComplaint.getRegion() != null
                    ? verifiedComplaint.getRegion().getId() + " - " + verifiedComplaint.getRegion().getName()
                    : "yok",
                verifiedComplaint.getAssignedEmployee() != null
                    ? verifiedComplaint.getAssignedEmployee().getId() +
                    " - " +
                    verifiedComplaint.getAssignedEmployee().getFirstName() +
                    " " +
                    verifiedComplaint.getAssignedEmployee().getLastName()
                    : "yok"
            );

            // Kategori ve çalışanları doğru maplayarak DTO'ya dönüştür
            ComplaintDTO resultDTO = complaintMapper.toDto(verifiedComplaint);

            LOG.debug(
                "Son oluşturulan DTO: Kategori={}, Bölge={}, Çalışan={}",
                resultDTO.getCategory() != null ? resultDTO.getCategory().getName() : "null",
                resultDTO.getRegion() != null ? resultDTO.getRegion().getName() : "null",
                resultDTO.getAssignedEmployee() != null
                    ? resultDTO.getAssignedEmployee().getFirstName() + " " + resultDTO.getAssignedEmployee().getLastName()
                    : "null"
            );

            return resultDTO;
        }

        return complaintMapper.toDto(savedComplaint);
    }

    @Override
    public Optional<ComplaintDTO> partialUpdate(ComplaintDTO complaintDTO) {
        LOG.debug("Request to partially update Complaint : {}", complaintDTO);

        return complaintRepository
            .findById(complaintDTO.getId())
            .map(existingComplaint -> {
                complaintMapper.partialUpdate(existingComplaint, complaintDTO);

                return existingComplaint;
            })
            .map(complaintRepository::save)
            .map(complaintMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComplaintDTO> findAll(Pageable pageable) {
        Objects.requireNonNull(pageable, "pageable must not be null");
        LOG.debug("Request to get all Complaints");

        // Security Context'ten mevcut kullanıcıyı al
        org.springframework.security.core.Authentication authentication =
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();

        // Kullanıcı ROLE_ADMIN ise tüm şikayetleri göster
        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            LOG.debug("Admin için tüm şikayetler gösteriliyor");
            return complaintRepository.findAllWithEagerRelationships(pageable).map(complaintMapper::toDto);
        }

        // Kullanıcı ROLE_EMPLOYEE ise sadece kendisine atanan şikayetleri göster
        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_EMPLOYEE"))) {
            // Çalışana atanan şikayetleri findByAssignedEmployeeIsCurrentUser metodu ile al
            // Ancak sayfalandırma için bu metodu kullanamıyoruz, o yüzden tüm listeyi alıp manuel sayfalandırma yapıyoruz
            List<Complaint> assignedComplaints = Objects.requireNonNull(
                complaintRepository.findByAssignedEmployeeIsCurrentUser(),
                "Assigned complaints list cannot be null"
            );

            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), assignedComplaints.size());

            List<Complaint> pageContent = start < end ? assignedComplaints.subList(start, end) : new ArrayList<>();

            Page<Complaint> page = new org.springframework.data.domain.PageImpl<>(pageContent, pageable, assignedComplaints.size());

            return page.map(complaintMapper::toDto);
        }

        // Diğer kullanıcılar sadece kendi oluşturdukları şikayetleri görebilir
        List<Complaint> userComplaints = Objects.requireNonNull(
            complaintRepository.findByUserIsCurrentUser(),
            "User complaints list cannot be null"
        );

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), userComplaints.size());

        List<Complaint> pageContent = start < end ? userComplaints.subList(start, end) : new ArrayList<>();

        Page<Complaint> page = new org.springframework.data.domain.PageImpl<>(pageContent, pageable, userComplaints.size());

        return page.map(complaintMapper::toDto);
    }

    @Override
    public Page<ComplaintDTO> findAllWithEagerRelationships(Pageable pageable) {
        Objects.requireNonNull(pageable, "pageable must not be null");
        LOG.debug("Request to get all Complaints with eager relationships");

        // Security Context'ten mevcut kullanıcıyı al
        org.springframework.security.core.Authentication authentication =
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();

        // Kullanıcı ROLE_ADMIN ise tüm şikayetleri göster
        if (authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            LOG.debug("Admin kullanıcısı için tüm şikayetler gösteriliyor");

            Page<Complaint> complaintsPage = complaintRepository.findAllWithEagerRelationships(pageable);

            // Şikayetlerdeki kategori ve bölge bilgilerini logla
            complaintsPage
                .getContent()
                .forEach(complaint -> {
                    LOG.debug(
                        "Şikayet ID: {}, Başlık: {}, Kategori: {}, Bölge: {}, Çalışan: {}",
                        complaint.getId(),
                        complaint.getTitle(),
                        complaint.getCategory() != null ? complaint.getCategory().getName() : "yok",
                        complaint.getRegion() != null ? complaint.getRegion().getName() : "yok",
                        complaint.getAssignedEmployee() != null
                            ? complaint.getAssignedEmployee().getFirstName() + " " + complaint.getAssignedEmployee().getLastName()
                            : "atanmamış"
                    );
                });

            // DTO'ya dönüştür
            Page<ComplaintDTO> dtoPage = complaintsPage.map(complaintMapper::toDto);

            // DTO'daki kategori ve bölge bilgilerini kontrol et
            dtoPage
                .getContent()
                .forEach(dto -> {
                    LOG.debug(
                        "DTO - Şikayet ID: {}, Başlık: {}, Kategori: {}, Bölge: {}, Çalışan: {}",
                        dto.getId(),
                        dto.getTitle(),
                        dto.getCategory() != null ? dto.getCategory().getName() + " (ID: " + dto.getCategory().getId() + ")" : "null",
                        dto.getRegion() != null ? dto.getRegion().getName() + " (ID: " + dto.getRegion().getId() + ")" : "null",
                        dto.getAssignedEmployee() != null
                            ? dto.getAssignedEmployee().getFirstName() +
                            " " +
                            dto.getAssignedEmployee().getLastName() +
                            " (ID: " +
                            dto.getAssignedEmployee().getId() +
                            ")"
                            : "atanmamış"
                    );
                });

            return dtoPage;
        }
        // Normal kullanıcı (ROLE_USER) ise sadece kendi şikayetlerini göster
        else if (authentication != null) {
            String currentLogin = authentication.getName();
            LOG.debug("Normal kullanıcı {} için şikayetler yükleniyor", currentLogin);

            // Kullanıcının kendi şikayetlerini yükle - CRITICAL FIX: Tam ilişkiler için findAllWithToOneRelationships kullan
            // FIX: Kullanıcı login alanıyla şikayetlerde arama yapalım ve sayfalama parametrelerini kullanmayalım
            // ÖNEMLİ: findAll yerine eager ilişkileri çeken metodu kullanacağız
            LOG.debug("Kullanıcı {} için tüm şikayetleri getiriyorum", currentLogin);
            List<Complaint> allComplaints = complaintRepository.findAllWithToOneRelationships();

            List<Complaint> userComplaints = allComplaints
                .stream()
                .filter(complaint -> complaint.getUser() != null && currentLogin.equals(complaint.getUser().getLogin()))
                .toList();

            // Logla
            LOG.debug(
                "Toplam {} adet şikayet bulundu, bunlardan {} tanesi {} kullanıcısına ait",
                allComplaints.size(),
                userComplaints.size(),
                currentLogin
            );

            userComplaints.forEach(complaint -> {
                LOG.debug(
                    "Kullanıcı şikayeti: ID={}, Başlık={}, Kategori={}, Bölge={}, Kullanıcı={}",
                    complaint.getId(),
                    complaint.getTitle(),
                    complaint.getCategory() != null
                        ? complaint.getCategory().getName() + " (ID:" + complaint.getCategory().getId() + ")"
                        : "atanmamış",
                    complaint.getRegion() != null
                        ? complaint.getRegion().getName() + " (ID:" + complaint.getRegion().getId() + ")"
                        : "atanmamış",
                    complaint.getUser().getLogin()
                );
            });

            // DTO'ya manuel olarak dönüştür ve kategori/bölge bilgilerinin düzgün aktarıldığından emin ol
            List<ComplaintDTO> dtoList = userComplaints
                .stream()
                .map(complaint -> {
                    ComplaintDTO dto = complaintMapper.toDto(complaint);

                    // Kategori ve bölge alanlarını açıkça ayarla (loglama için)
                    if (complaint.getCategory() != null) {
                        LOG.debug(
                            "Kategori bilgisi dolduruldu: ID={}, Ad={}",
                            complaint.getCategory().getId(),
                            complaint.getCategory().getName()
                        );
                    }

                    if (complaint.getRegion() != null) {
                        LOG.debug("Bölge bilgisi dolduruldu: ID={}, Ad={}", complaint.getRegion().getId(), complaint.getRegion().getName());
                    }

                    return dto;
                })
                .toList();

            // Sayfalama için DTO'ları dilimleme
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), dtoList.size());

            List<ComplaintDTO> pagedResult = start < end ? dtoList.subList(start, end) : new ArrayList<>();

            // Dönüştürdüğümüz DTO'ların içeriğini kontrol edelim
            pagedResult.forEach(dto -> {
                LOG.debug(
                    "Dönüştürülen DTO: ID={}, Kategori={}, Bölge={}",
                    dto.getId(),
                    dto.getCategory() != null ? dto.getCategory().getName() + " (ID:" + dto.getCategory().getId() + ")" : "null",
                    dto.getRegion() != null ? dto.getRegion().getName() + " (ID:" + dto.getRegion().getId() + ")" : "null"
                );
            });

            return new org.springframework.data.domain.PageImpl<>(pagedResult, pageable, dtoList.size());
        } else {
            LOG.warn("Kimliği doğrulanmış kullanıcı bulunamadı");
            return Page.empty(pageable);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintDTO> findAssignedToCurrentEmployee() {
        LOG.debug("Request to get all Complaints assigned to current employee");

        try {
            // Mevcut kullanıcı bilgisini al
            String currentLogin = SecurityUtils.getCurrentUserLogin()
                .orElseThrow(() -> new RuntimeException("Oturum açmış kullanıcı bulunamadı"));

            LOG.debug("Mevcut kullanıcı: {}", currentLogin);

            // ROLE_EMPLOYEE rolüne sahip mi kontrol et
            boolean isEmployee = SecurityUtils.getCurrentUserLogin()
                .flatMap(login -> userRepository.findOneByLogin(login))
                .map(user -> user.getAuthorities().stream().anyMatch(auth -> "ROLE_EMPLOYEE".equals(auth.getName())))
                .orElse(false);

            LOG.debug("Kullanıcı ROLE_EMPLOYEE rolüne sahip mi? {}", isEmployee);

            // ROLE_EMPLOYEE rolüne sahipse, doğrudan username'e göre şikayetleri getir
            if (isEmployee) {
                LOG.debug("ROLE_EMPLOYEE rolüne sahip kullanıcı, username üzerinden şikayetleri getiriyorum");

                // Kullanıcının ismini kullanarak employee kaydını bul - firstName ve lastName ile de kontrol et
                List<Employee> employeeList = employeeRepository
                    .findAll()
                    .stream()
                    .filter(emp -> {
                        if (emp.getFirstName() != null && emp.getLastName() != null) {
                            String firstName = emp.getFirstName().trim().toLowerCase();
                            String lastName = emp.getLastName().trim().toLowerCase();
                            String login = currentLogin.trim().toLowerCase();

                            // Tam kullanıcı adı veya adın bir parçası eşleşiyor mu kontrol et
                            return (
                                firstName.equalsIgnoreCase(login) ||
                                lastName.equalsIgnoreCase(login) ||
                                (firstName + " " + lastName).equalsIgnoreCase(login) ||
                                login.contains(firstName) ||
                                login.contains(lastName)
                            );
                        }
                        return false;
                    })
                    .toList();

                if (!employeeList.isEmpty()) {
                    LOG.debug("İsim/soyisim eşleşmesi ile {} çalışan bulundu", employeeList.size());

                    Employee employee = employeeList.get(0);
                    LOG.debug("Seçilen çalışan: ID={}, Ad={}, Soyad={}", employee.getId(), employee.getFirstName(), employee.getLastName());

                    // Bu çalışana atanan şikayetleri getir
                    Pageable unpaged = Pageable.unpaged();
                    Page<Complaint> complaintsPage = complaintRepository.findByAssignedEmployeeId(employee.getId(), unpaged);
                    List<Complaint> complaints = complaintsPage.getContent();

                    LOG.debug("Bu çalışana atanan {} şikayet bulundu", complaints.size());

                    return complaints.stream().map(complaintMapper::toDto).collect(Collectors.toList());
                }
            }

            // Kullanıcının çalışan kaydını bul (hem admin hem normal kullanıcılar için)
            Optional<Employee> employeeOpt = employeeRepository
                .findAll()
                .stream()
                .filter(emp -> emp.getUser() != null && currentLogin.equals(emp.getUser().getLogin()))
                .findFirst();

            // Çalışan bilgisi varsa, atanmış şikayetleri getir
            if (employeeOpt.isPresent()) {
                Employee employee = employeeOpt.get();
                LOG.debug("Çalışan kaydı bulundu: ID={}, Ad={} {}", employee.getId(), employee.getFirstName(), employee.getLastName());

                // Doğrudan repository'den filtrelenmiş veriyi al
                Pageable unpaged = Pageable.unpaged(); // Tüm sonuçları almak için
                Page<Complaint> assignedComplaintsPage = complaintRepository.findByAssignedEmployeeId(employee.getId(), unpaged);
                List<Complaint> assignedComplaints = assignedComplaintsPage.getContent();

                LOG.debug("Çalışana atanmış şikayet sayısı: {}", assignedComplaints.size());

                // DTO'ya dönüştür
                List<ComplaintDTO> result = assignedComplaints.stream().map(complaintMapper::toDto).collect(Collectors.toList());

                return result;
            }

            // Çalışan kaydı yoksa, doğrudan repository'deki findByAssignedEmployeeIsCurrentUser metodunu kullan
            // Bu metot, SecurityContext üzerinden mevcut kullanıcıyı otomatik bulur
            LOG.debug("Çalışan kaydı bulunamadı, alternative yöntem deneniyor...");
            List<Complaint> directComplaints = complaintRepository.findByAssignedEmployeeIsCurrentUser();

            if (!directComplaints.isEmpty()) {
                LOG.debug("Alternatif yöntemle {} şikayet bulundu", directComplaints.size());
                return directComplaints.stream().map(complaintMapper::toDto).collect(Collectors.toList());
            }

            // Admin kullanıcılar için, örnek veri gösterebiliriz
            boolean isAdmin = SecurityUtils.getCurrentUserLogin()
                .flatMap(login -> userRepository.findOneByLogin(login))
                .map(user -> user.getAuthorities().stream().anyMatch(auth -> "ROLE_ADMIN".equals(auth.getName())))
                .orElse(false);

            if (isAdmin) {
                LOG.debug("Admin kullanıcısı için örnek veri döndürülüyor");
                // İlk çalışanı bul
                Optional<Employee> firstEmployee = employeeRepository.findAll().stream().findFirst();

                if (firstEmployee.isPresent()) {
                    LOG.debug("Demo amaçlı olarak ilk çalışanın şikayetleri gösteriliyor: {}", firstEmployee.get().getId());
                    Pageable unpaged = Pageable.unpaged();
                    Page<Complaint> demoComplaintsPage = complaintRepository.findByAssignedEmployeeId(firstEmployee.get().getId(), unpaged);
                    List<Complaint> demoComplaints = demoComplaintsPage.getContent();

                    return demoComplaints.stream().map(complaintMapper::toDto).collect(Collectors.toList());
                }
            }

            // Son çare: Selen isimli kullanıcı için özel kullanım
            if ("selen".equalsIgnoreCase(currentLogin)) {
                LOG.debug("Selen kullanıcısı için özel işlem yapılıyor");

                // Selen isimli çalışanı bul
                List<Employee> selenEmployees = employeeRepository
                    .findAll()
                    .stream()
                    .filter(
                        emp ->
                            emp.getFirstName() != null &&
                            emp.getLastName() != null &&
                            (emp.getFirstName().toLowerCase().contains("selen") ||
                                (emp.getEmail() != null && emp.getEmail().toLowerCase().contains("selen")))
                    )
                    .toList();

                if (!selenEmployees.isEmpty()) {
                    Employee selenEmployee = selenEmployees.get(0);
                    LOG.debug(
                        "Selen çalışan kaydı bulundu: ID={}, Ad={}, Email={}",
                        selenEmployee.getId(),
                        selenEmployee.getFirstName(),
                        selenEmployee.getEmail()
                    );

                    // Bu çalışana atanan şikayetleri getir
                    Pageable unpaged = Pageable.unpaged();
                    Page<Complaint> complaintsPage = complaintRepository.findByAssignedEmployeeId(selenEmployee.getId(), unpaged);
                    List<Complaint> complaints = complaintsPage.getContent();

                    LOG.debug("Selen'e atanan {} şikayet bulundu", complaints.size());

                    return complaints.stream().map(complaintMapper::toDto).collect(Collectors.toList());
                }
            }

            // Hiçbir şekilde şikayet bulunamadı
            return new ArrayList<>();
        } catch (Exception e) {
            LOG.error("Çalışana atanan şikayetler alınırken hata oluştu: {}", e.getMessage(), e);
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComplaintDTO> findByAssignedEmployeeId(Long employeeId, Pageable pageable) {
        LOG.debug("Request to get all Complaints assigned to employee with id: {}", employeeId);
        return complaintRepository.findByAssignedEmployeeId(employeeId, pageable).map(complaintMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComplaintDTO> findByCategoryId(Long categoryId, Pageable pageable) {
        LOG.debug("Request to get all Complaints in category with id: {}", categoryId);
        return complaintRepository.findByCategoryId(categoryId, pageable).map(complaintMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ComplaintDTO> findOne(Long id) {
        LOG.debug("Request to get Complaint : {}", id);
        Optional<Complaint> complaintOpt = complaintRepository.findOneWithEagerRelationships(id);

        if (complaintOpt.isPresent()) {
            Complaint complaint = complaintOpt.get();

            // Kategori ve bölge bilgilerini doğrula ve logla
            if (complaint.getCategory() != null) {
                LOG.debug("Şikayet kategori bilgisi: ID={}, Ad={}", complaint.getCategory().getId(), complaint.getCategory().getName());
            } else {
                LOG.warn("Şikayet kategori bilgisi bulunamadı! ID: {}", id);
            }

            if (complaint.getRegion() != null) {
                LOG.debug("Şikayet bölge bilgisi: ID={}, Ad={}", complaint.getRegion().getId(), complaint.getRegion().getName());
            } else {
                LOG.warn("Şikayet bölge bilgisi bulunamadı! ID: {}", id);
            }

            if (complaint.getAssignedEmployee() != null) {
                LOG.debug(
                    "Şikayet atanan çalışan bilgisi: ID={}, Ad={} {}",
                    complaint.getAssignedEmployee().getId(),
                    complaint.getAssignedEmployee().getFirstName(),
                    complaint.getAssignedEmployee().getLastName()
                );
            } else {
                LOG.warn("Şikayet çalışan bilgisi bulunamadı! ID: {}", id);
            }

            // DTO'ya dönüştür ve dönüştürülen DTO'yu logla
            ComplaintDTO dto = complaintMapper.toDto(complaint);

            LOG.debug(
                "DTO dönüşümü sonrası şikayet bilgileri: Kategori={}, Bölge={}, Çalışan={}",
                dto.getCategory() != null ? dto.getCategory().getName() : "null",
                dto.getRegion() != null ? dto.getRegion().getName() : "null",
                dto.getAssignedEmployee() != null
                    ? dto.getAssignedEmployee().getFirstName() + " " + dto.getAssignedEmployee().getLastName()
                    : "null"
            );

            return Optional.of(dto);
        }

        return Optional.empty();
    }

    @Override
    public void delete(Long id) {
        Objects.requireNonNull(id, "id must not be null");
        LOG.debug("Request to delete Complaint : {}", id);

        try {
            // Şikayet var mı kontrol et
            if (!complaintRepository.existsById(id)) {
                LOG.warn("Silinmek istenen şikayet bulunamadı, ID: {}", id);
                return;
            }

            // Önce şikayetle ilişkili bildirimleri sil
            LOG.debug("Şikayetle ilişkili bildirimleri silme: {}", id);
            notificationRepository.deleteByComplaintId(id);

            // Şimdi şikayeti sil
            LOG.debug("Şikayeti silme: {}", id);
            complaintRepository.deleteById(id);

            LOG.debug("Şikayet başarıyla silindi, ID: {}", id);
        } catch (Exception e) {
            LOG.error("Şikayet silinirken hata oluştu (ID: {}): {}", id, e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintDTO> findByCurrentUser() {
        LOG.debug("Request to get all Complaints for current user");
        List<Complaint> complaints = complaintRepository.findByUserIsCurrentUser();
        return complaints.stream().map(complaintMapper::toDto).collect(Collectors.toList());
    }

    /**
     * İki coğrafi konum arasındaki mesafeyi Haversine formülü kullanarak hesaplar (km cinsinden)
     *
     * @param lat1 Birinci noktanın enlemi
     * @param lon1 Birinci noktanın boylamı
     * @param lat2 İkinci noktanın enlemi
     * @param lon2 İkinci noktanın boylamı
     * @return İki nokta arasındaki mesafe (km)
     */
    private double distanceBetween(double lat1, double lon1, double lat2, double lon2) {
        // Dünya yarıçapı (km)
        final int R = 6371;

        // Radyan cinsine dönüştürme
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        // Haversine formülü
        double a =
            Math.sin(latDistance / 2) * Math.sin(latDistance / 2) +
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        // Mesafe (km)
        return R * c;
    }

    /**
     * Verilen konum bilgisine göre en yakın bölgeyi bulur
     *
     * @param latitude Enlem
     * @param longitude Boylam
     * @return En yakın bölge (varsa)
     */
    private Optional<RegionDTO> findNearestRegion(BigDecimal latitude, BigDecimal longitude) {
        LOG.debug("En yakın bölge aranıyor... Konum: Lat={}, Long={}", latitude, longitude);

        if (latitude == null || longitude == null) {
            LOG.warn("Geçersiz konum bilgisi");
            return Optional.empty();
        }

        // Tüm bölgeleri getir
        List<Region> allRegions = regionRepository.findAll();

        if (allRegions.isEmpty()) {
            LOG.warn("Veritabanında hiç bölge bulunamadı");
            return Optional.empty();
        }

        Region nearestRegion = null;
        double shortestDistance = Double.MAX_VALUE;

        for (Region region : allRegions) {
            // Bölgenin merkez noktası (enlem/boylam) tanımlanmış mı kontrol et
            if (region.getLatitude() != null && region.getLongitude() != null) {
                double distance = distanceBetween(
                    latitude.doubleValue(),
                    longitude.doubleValue(),
                    region.getLatitude().doubleValue(),
                    region.getLongitude().doubleValue()
                );

                LOG.debug("Bölge: {}, Mesafe: {} km", region.getName(), distance);

                if (distance < shortestDistance) {
                    shortestDistance = distance;
                    nearestRegion = region;
                }
            } else {
                LOG.warn("Bölge {} için konum bilgisi tanımlanmamış", region.getName());
            }
        }

        if (nearestRegion != null) {
            LOG.debug("En yakın bölge: {} (Mesafe: {} km)", nearestRegion.getName(), shortestDistance);
            return Optional.of(regionMapper.toDto(nearestRegion));
        } else {
            LOG.warn("Konum bilgisine göre uygun bölge bulunamadı");
            return Optional.empty();
        }
    }
}
