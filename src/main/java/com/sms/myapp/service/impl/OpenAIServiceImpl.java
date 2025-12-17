package com.sms.myapp.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sms.myapp.config.OpenAIConfig.OpenAIProperties;
import com.sms.myapp.domain.Category;
import com.sms.myapp.domain.Complaint;
import com.sms.myapp.domain.Employee;
import com.sms.myapp.domain.enumeration.Priority;
import com.sms.myapp.service.OpenAIService;
import com.sms.myapp.service.dto.ComplaintDTO;
import com.sms.myapp.service.dto.OpenAIAnalysisDTO;
import com.sms.myapp.service.dto.OpenAIDashboardDTO;
import com.sms.myapp.service.dto.OpenAIEmployeeAnalysisDTO;
import com.sms.myapp.service.dto.OpenAISolutionDTO;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * OpenAI API ile etkileşim için servis implementasyonu.
 */
@Service
public class OpenAIServiceImpl implements OpenAIService {

    private final Logger log = LoggerFactory.getLogger(OpenAIServiceImpl.class);

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final HttpHeaders headers;
    private final OpenAIProperties openAIProperties;

    public OpenAIServiceImpl(RestTemplate restTemplate, ObjectMapper objectMapper, HttpHeaders headers, OpenAIProperties openAIProperties) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.headers = headers;
        this.openAIProperties = openAIProperties;
    }

    @Override
    public OpenAIAnalysisDTO analyzeComplaint(String complaintText, List<Category> categories) {
        log.debug("Şikayet analizi isteniyor: {}", complaintText);

        // Kategori isimlerini bir string olarak hazırla
        String categoryGuidance =
            "Electricity (ID:" +
            getCategoryIdByName(categories, "Electricity") +
            "): power outage, exposed cable, transformer failure, street light issue, electrical hazard.\n" +
            "Water (ID:" +
            getCategoryIdByName(categories, "Water") +
            "): water outage, leakage, burst pipe, sewer overflow, manhole problem.\n" +
            "Infrastructure (ID:" +
            getCategoryIdByName(categories, "Infrastructure") +
            "): road collapse, asphalt damage, broken sidewalk, pothole, post-storm infrastructure damage.\n" +
            "Environment (ID:" +
            getCategoryIdByName(categories, "Environment") +
            "): cleanliness, waste management, pollution, environmental hazards.\n" +
            "Public Relations (ID:" +
            getCategoryIdByName(categories, "Public Relations") +
            "): information request, suggestion, follow-up on complaints, citizen feedback.";

        // Sistem talimatı
        String systemPrompt =
            "You are an assistant for the Smart Municipality System. Analyze the incoming complaint text, pick the best fitting category " +
            "from the provided list and determine its priority (HIGH, MEDIUM, LOW) using the rules below. " +
            "Categories and their sample issues:\n" +
            categoryGuidance +
            "\nPriority rules:\n" +
            "- HIGH: safety risks (electric shock, open cable), major water bursts, sewer overflow, road collapse, emergencies needing immediate action.\n" +
            "- MEDIUM: issues seriously affecting daily life but not immediate danger (long outages, potholes, lighting failures, infrastructure/park problems).\n" +
            "- LOW: information/feedback/requests, cosmetic improvements, non-urgent maintenance.\n" +
            "Respond strictly in English using this format:\n" +
            "Category: [category_name]\nPriority: [HIGH/MEDIUM/LOW]\nAnalysis: [short analysis]";

        // Kullanıcı mesajı
        String userPrompt = "Complaint: " + complaintText + "\n\nRemember to use only the categories listed above.";

        try {
            // OpenAI API isteği için JSON oluştur
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", openAIProperties.getModel());
            requestBody.put("temperature", openAIProperties.getTemperature());
            requestBody.put("max_tokens", openAIProperties.getMaxTokens());

            ArrayNode messagesArray = requestBody.putArray("messages");

            ObjectNode systemMessage = objectMapper.createObjectNode();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            messagesArray.add(systemMessage);

            ObjectNode userMessage = objectMapper.createObjectNode();
            userMessage.put("role", "user");
            userMessage.put("content", userPrompt);
            messagesArray.add(userMessage);

            // API isteği gönder
            HttpEntity<String> request = new HttpEntity<>(requestBody.toString(), headers);
            ResponseEntity<String> response = restTemplate.postForEntity(openAIProperties.getApiUrl(), request, String.class);

            // Yanıtı işle
            JsonNode responseBody = objectMapper.readTree(response.getBody());
            String aiResponse = responseBody.path("choices").get(0).path("message").path("content").asText();

            log.debug("OpenAI yanıtı: {}", aiResponse);

            // Yanıtı analiz et
            final String rawCategoryName = extractValueFlexible(aiResponse, "Category:", "Kategori:");
            String priorityStr = extractValueFlexible(aiResponse, "Priority:", "Öncelik:");
            String analysis = extractValueFlexible(aiResponse, "Analysis:", "Analiz:");

            // Türkçe/alias isimleri gerçek kategori isimlerine dönüştür
            final String categoryName = normalizeCategoryAlias(rawCategoryName);
            log.debug("Ayrıştırılan değerler - Kategori: {}, Öncelik: {}", categoryName, priorityStr);

            // Kategori ID'sini bul
            Long categoryId = null;
            if (categoryName != null && !categoryName.isBlank()) {
                final String normalizedCategory = categoryName.trim().toLowerCase();
                categoryId = categories
                    .stream()
                    .filter(c -> c.getName() != null && c.getName().trim().toLowerCase().equals(normalizedCategory))
                    .map(Category::getId)
                    .findFirst()
                    .orElseGet(() ->
                        categories
                            .stream()
                            .filter(c -> {
                                if (c.getName() == null) {
                                    return false;
                                }
                                String candidate = c.getName().trim().toLowerCase();
                                return normalizedCategory.contains(candidate) || candidate.contains(normalizedCategory);
                            })
                            .map(Category::getId)
                            .findFirst()
                            .orElse(null)
                    );
            }

            // Önceliği parse et
            Priority priority;
            try {
                priorityStr = priorityStr != null ? priorityStr.trim().toUpperCase() : "";

                // HIGH, MEDIUM, LOW değerlerini kontrol et (harici bir değer varsa düzelt)
                if (priorityStr.contains("HIGH") || priorityStr.contains("URGENT")) {
                    priority = Priority.HIGH;
                } else if (priorityStr.contains("LOW")) {
                    priority = Priority.LOW;
                } else {
                    priority = Priority.MEDIUM;
                }

                log.debug("Öncelik çözümlendi: {} -> {}", priorityStr, priority);
            } catch (Exception e) {
                log.warn("Geçersiz öncelik değeri: {}, varsayılan MEDIUM kullanılıyor. Hata: {}", priorityStr, e.getMessage());
                priority = Priority.MEDIUM;
            }

            // DTO'yu doldur ve döndür
            OpenAIAnalysisDTO dto = new OpenAIAnalysisDTO();
            dto.setCategoryId(categoryId);
            dto.setCategoryName(categoryName);
            dto.setPriority(priority);
            dto.setAnalysis(analysis);
            dto.setConfidenceScore(0.8); // Sabit değer, gerçek projede model güven skoru kullanılabilir

            log.debug("Oluşturulan OpenAI analiz DTO'su: {}", dto);
            return dto;
        } catch (Exception e) {
            log.error("OpenAI API ile iletişim sırasında hata oluştu: {}", e.getMessage());
            throw new RuntimeException("Yapay zeka servisi şu anda kullanılamıyor: " + e.getMessage());
        }
    }

    @Override
    public OpenAISolutionDTO provideSolutions(Complaint complaint) {
        log.debug("Şikayet için çözüm önerileri isteniyor, ID: {}", complaint.getId());

        // Sistem talimatı
        String systemPrompt =
            "You help Smart Municipality System agents craft resolutions. " +
            "Provide a concise summary, recommended actions, additional resources, estimated resolution time, and a suggested citizen response. " +
            "Use this exact format:\n" +
            "Summary: [text]\n" +
            "Recommended Actions: [list]\n" +
            "Additional Resources: [list]\n" +
            "Estimated Resolution Time: [time]\n" +
            "Citizen Response Suggestion: [text]";

        // Şikayet bilgileri
        String userPrompt = String.format(
            "Complaint Title: %s\nComplaint Description: %s\nCategory: %s\nPriority: %s\nNeighborhood: %s",
            complaint.getTitle(),
            complaint.getDescription(),
            complaint.getCategory() != null ? complaint.getCategory().getName() : "Belirtilmemiş",
            complaint.getPriority(),
            complaint.getNeighborhood()
        );

        try {
            // OpenAI API isteği için JSON oluştur
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", openAIProperties.getModel());
            requestBody.put("temperature", openAIProperties.getTemperature());
            requestBody.put("max_tokens", openAIProperties.getMaxTokens());

            ArrayNode messagesArray = requestBody.putArray("messages");

            ObjectNode systemMessage = objectMapper.createObjectNode();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            messagesArray.add(systemMessage);

            ObjectNode userMessage = objectMapper.createObjectNode();
            userMessage.put("role", "user");
            userMessage.put("content", userPrompt);
            messagesArray.add(userMessage);

            // API isteği gönder
            HttpEntity<String> request = new HttpEntity<>(requestBody.toString(), headers);
            ResponseEntity<String> response = restTemplate.postForEntity(openAIProperties.getApiUrl(), request, String.class);

            // Yanıtı işle
            JsonNode responseBody = objectMapper.readTree(response.getBody());
            String aiResponse = responseBody.path("choices").get(0).path("message").path("content").asText();

            log.debug("OpenAI yanıtı: {}", aiResponse);

            // Yanıtı analiz et
            String summary = extractValue(aiResponse, "Summary:");
            String actions = extractValue(aiResponse, "Recommended Actions:");
            String resources = extractValue(aiResponse, "Additional Resources:");
            String timeToResolve = extractValue(aiResponse, "Estimated Resolution Time:");
            String customerResponse = extractValue(aiResponse, "Citizen Response Suggestion:");

            // DTO'yu doldur
            OpenAISolutionDTO dto = new OpenAISolutionDTO();
            dto.setSummary(summary);
            dto.setEstimatedTimeToResolve(timeToResolve);
            dto.setCustomerResponseSuggestion(customerResponse);

            // Listeleri parse et
            if (actions != null && !actions.isEmpty()) {
                dto.setSuggestedActions(parseListItems(actions));
            }

            if (resources != null && !resources.isEmpty()) {
                dto.setAdditionalResources(parseListItems(resources));
            }

            return dto;
        } catch (Exception e) {
            log.error("OpenAI API ile iletişim sırasında hata oluştu: {}", e.getMessage());
            throw new RuntimeException("Yapay zeka servisi şu anda kullanılamıyor: " + e.getMessage());
        }
    }

    @Override
    public OpenAIDashboardDTO analyzeDashboard(List<ComplaintDTO> complaints) {
        log.debug("Dashboard analizi isteniyor, şikayet sayısı: {}", complaints.size());

        // Kategori ve öncelik dağılımını hesapla
        Map<String, Integer> categoryDistribution = new HashMap<>();
        Map<String, Integer> priorityDistribution = new HashMap<>();

        for (ComplaintDTO complaint : complaints) {
            // Kategori dağılımı
            String categoryName = complaint.getCategory() != null ? complaint.getCategory().getName() : "Belirtilmemiş";
            categoryDistribution.put(categoryName, categoryDistribution.getOrDefault(categoryName, 0) + 1);

            // Öncelik dağılımı
            String priority = complaint.getPriority().toString();
            priorityDistribution.put(priority, priorityDistribution.getOrDefault(priority, 0) + 1);
        }

        // Sistem talimatı
        String systemPrompt =
            "You analyze Smart Municipality System dashboards. Using the provided metrics, respond ONLY in this structure:\n\n" +
            "Overall Summary: [one short paragraph]\n\n" +
            "Top Issues:\n- [specific issue 1]\n- [specific issue 2]\n- [specific issue 3]";

        // Dashboard verisi
        StringBuilder userPrompt = new StringBuilder("Complaint statistics summary:\n");
        userPrompt.append("Total complaints: ").append(complaints.size()).append("\n\n");

        // Kategori dağılımı
        userPrompt.append("Categories:\n");
        for (Map.Entry<String, Integer> entry : categoryDistribution.entrySet()) {
            userPrompt.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        userPrompt.append("\n");

        // Öncelik dağılımı
        userPrompt.append("Priorities:\n");
        for (Map.Entry<String, Integer> entry : priorityDistribution.entrySet()) {
            userPrompt.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        userPrompt.append("\n");

        // Şikayetlerin özetini ekle (en fazla 10 şikayet)
        userPrompt.append("Sample complaints:\n");
        for (int i = 0; i < Math.min(10, complaints.size()); i++) {
            ComplaintDTO complaint = complaints.get(i);
            userPrompt
                .append(i + 1)
                .append(". Kategori: ")
                .append(complaint.getCategory() != null ? complaint.getCategory().getName() : "Belirtilmemiş")
                .append(", Öncelik: ")
                .append(complaint.getPriority())
                .append(", Başlık: ")
                .append(complaint.getTitle())
                .append("\n");
        }

        try {
            // OpenAI API isteği için JSON oluştur
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", openAIProperties.getModel());
            requestBody.put("temperature", openAIProperties.getTemperature());
            requestBody.put("max_tokens", openAIProperties.getMaxTokens());

            ArrayNode messagesArray = requestBody.putArray("messages");

            ObjectNode systemMessage = objectMapper.createObjectNode();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            messagesArray.add(systemMessage);

            ObjectNode userMessage = objectMapper.createObjectNode();
            userMessage.put("role", "user");
            userMessage.put("content", userPrompt.toString());
            messagesArray.add(userMessage);

            // API isteği gönder
            HttpEntity<String> request = new HttpEntity<>(requestBody.toString(), headers);
            ResponseEntity<String> response = restTemplate.postForEntity(openAIProperties.getApiUrl(), request, String.class);

            // Yanıtı işle
            JsonNode responseBody = objectMapper.readTree(response.getBody());
            String aiResponse = responseBody.path("choices").get(0).path("message").path("content").asText();

            log.debug("OpenAI yanıtı: {}", aiResponse);

            // Yanıtı analiz et
            String summary = extractValue(aiResponse, "Overall Summary:");
            String topIssues = extractValue(aiResponse, "Top Issues:");

            // DTO'yu doldur
            OpenAIDashboardDTO dto = new OpenAIDashboardDTO();
            dto.setOverallSummary(summary);
            dto.setCategoryDistribution(categoryDistribution);
            dto.setPriorityDistribution(priorityDistribution);
            if (topIssues != null && !topIssues.isEmpty()) {
                dto.setTopIssues(parseListItems(topIssues));
            }

            // Basit performans metrikleri ekle (örnek)
            Map<String, Double> performanceMetrics = new HashMap<>();
            performanceMetrics.put(
                "High Priority Complaint Ratio",
                (double) priorityDistribution.getOrDefault("HIGH", 0) / complaints.size()
            );
            performanceMetrics.put(
                "Average Complaints Per Category",
                (double) complaints.size() / (categoryDistribution.size() > 0 ? categoryDistribution.size() : 1)
            );
            dto.setPerformanceMetrics(performanceMetrics);

            return dto;
        } catch (Exception e) {
            log.error("OpenAI API ile iletişim sırasında hata oluştu: {}", e.getMessage());
            throw new RuntimeException("Yapay zeka servisi şu anda kullanılamıyor: " + e.getMessage());
        }
    }

    @Override
    public OpenAIDashboardDTO analyzeMap(List<ComplaintDTO> complaints) {
        log.debug("Harita analizi yapılıyor, şikayet sayısı: {}", complaints.size());

        // Kategori, mahalle ve öncelik dağılımını hesapla
        Map<String, Integer> categoryDistribution = new HashMap<>();
        Map<String, Integer> priorityDistribution = new HashMap<>();
        Map<String, Integer> neighborhoodDistribution = new HashMap<>();

        // Mahalle-kategori eşleştirmesi için daha detaylı veri yapısı
        Map<String, Map<String, Integer>> neighborhoodCategoryDistribution = new HashMap<>();

        for (ComplaintDTO complaint : complaints) {
            // Kategori dağılımı
            String categoryName = complaint.getCategory() != null ? complaint.getCategory().getName() : "Belirtilmemiş";
            categoryDistribution.put(categoryName, categoryDistribution.getOrDefault(categoryName, 0) + 1);

            // Mahalle dağılımı
            String neighborhood = complaint.getNeighborhood() != null ? complaint.getNeighborhood() : "Belirtilmemiş";
            neighborhoodDistribution.put(neighborhood, neighborhoodDistribution.getOrDefault(neighborhood, 0) + 1);

            // Mahalle-kategori dağılımı
            if (!neighborhoodCategoryDistribution.containsKey(neighborhood)) {
                neighborhoodCategoryDistribution.put(neighborhood, new HashMap<>());
            }
            neighborhoodCategoryDistribution
                .get(neighborhood)
                .put(categoryName, neighborhoodCategoryDistribution.get(neighborhood).getOrDefault(categoryName, 0) + 1);

            // Öncelik dağılımı
            String priority = complaint.getPriority().toString();
            priorityDistribution.put(priority, priorityDistribution.getOrDefault(priority, 0) + 1);
        }

        // Sistem talimatı
        String systemPrompt =
            "You analyze spatial complaint data for the Smart Municipality System. Using the statistics you receive, answer ONLY with this structure:\n\n" +
            "Overall Summary: [one concise paragraph]\n\n" +
            "Critical Areas:\n- [neighborhood 1 finding]\n- [neighborhood 2 finding]\n- [neighborhood 3 finding]\n\n" +
            "Staff Deployment Suggestions:\n- [actionable suggestion 1]\n- [actionable suggestion 2]\n- [actionable suggestion 3]\n\n" +
            "Infrastructure Priorities:\n- [priority recommendation 1]\n- [priority recommendation 2]\n- [priority recommendation 3]\n\n" +
            "All bullet points must contain concrete, actionable insights—avoid vague language.";

        // Analiz için veri hazırla
        StringBuilder userPrompt = new StringBuilder("Complaint map data:\n");
        userPrompt.append("Total complaints: ").append(complaints.size()).append("\n\n");

        // En çok şikayet alan ilk 5 mahalleyi bul
        List<Map.Entry<String, Integer>> topNeighborhoods = neighborhoodDistribution
            .entrySet()
            .stream()
            .filter(e -> !"Belirtilmemiş".equals(e.getKey()))
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(5)
            .collect(Collectors.toList());

        // Mahalle dağılımı
        userPrompt.append("Top neighborhoods:\n");
        for (Map.Entry<String, Integer> entry : topNeighborhoods) {
            userPrompt.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append(" şikayet\n");

            // Bu mahalle için kategori dağılımını da ekle
            Map<String, Integer> categoryStats = neighborhoodCategoryDistribution.get(entry.getKey());
            userPrompt.append("  Categories:\n");
            categoryStats
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(catEntry ->
                    userPrompt.append("  * ").append(catEntry.getKey()).append(": ").append(catEntry.getValue()).append("\n")
                );
        }
        userPrompt.append("\n");

        // Kategori dağılımı
        userPrompt.append("City-wide categories:\n");
        categoryDistribution
            .entrySet()
            .stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .forEach(entry -> userPrompt.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n"));
        userPrompt.append("\n");

        // Öncelik dağılımı
        userPrompt.append("Priorities:\n");
        for (Map.Entry<String, Integer> entry : priorityDistribution.entrySet()) {
            userPrompt.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }

        try {
            // OpenAI API isteği için JSON oluştur
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", openAIProperties.getModel());
            requestBody.put("temperature", openAIProperties.getTemperature());
            requestBody.put("max_tokens", openAIProperties.getMaxTokens());

            ArrayNode messagesArray = requestBody.putArray("messages");

            ObjectNode systemMessage = objectMapper.createObjectNode();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            messagesArray.add(systemMessage);

            ObjectNode userMessage = objectMapper.createObjectNode();
            userMessage.put("role", "user");
            userMessage.put("content", userPrompt.toString());
            messagesArray.add(userMessage);

            // API isteği gönder
            HttpEntity<String> request = new HttpEntity<>(requestBody.toString(), headers);
            ResponseEntity<String> response = restTemplate.postForEntity(openAIProperties.getApiUrl(), request, String.class);

            // Yanıtı işle
            JsonNode responseBody = objectMapper.readTree(response.getBody());
            String aiResponse = responseBody.path("choices").get(0).path("message").path("content").asText();

            log.debug("OpenAI harita analiz yanıtı: {}", aiResponse);

            // Yanıtı analiz et
            String summary = extractValue(aiResponse, "Overall Summary:");
            String criticalAreas = extractValue(aiResponse, "Critical Areas:");
            String personnelRecommendations = extractValue(aiResponse, "Staff Deployment Suggestions:");
            String infrastructurePriorities = extractValue(aiResponse, "Infrastructure Priorities:");

            // DTO'yu doldur
            OpenAIDashboardDTO dto = new OpenAIDashboardDTO();
            dto.setOverallSummary(summary);
            dto.setCategoryDistribution(categoryDistribution);
            dto.setPriorityDistribution(priorityDistribution);

            // Bölge analizlerini top-issues'a ekleyelim
            if (criticalAreas != null && !criticalAreas.isEmpty()) {
                dto.setTopIssues(parseListItems(criticalAreas));
            }

            // Ek metrikler
            Map<String, Double> performanceMetrics = new HashMap<>();
            performanceMetrics.put(
                "High Priority Complaint Ratio",
                (double) priorityDistribution.getOrDefault("HIGH", 0) / Math.max(complaints.size(), 1)
            );

            // Mahalle başına ortalama şikayet sayısı
            if (!neighborhoodDistribution.isEmpty()) {
                int neighborhoodCount = (int) neighborhoodDistribution.keySet().stream().filter(n -> !"Belirtilmemiş".equals(n)).count();
                if (neighborhoodCount > 0) {
                    performanceMetrics.put("Average Complaints Per Neighborhood", (double) complaints.size() / neighborhoodCount);
                }
            }

            dto.setPerformanceMetrics(performanceMetrics);

            return dto;
        } catch (Exception e) {
            log.error("OpenAI API ile iletişim sırasında hata oluştu: {}", e.getMessage());
            throw new RuntimeException("Yapay zeka servisi şu anda kullanılamıyor: " + e.getMessage());
        }
    }

    @Override
    public OpenAIEmployeeAnalysisDTO analyzeEmployeePerformance(List<Employee> employees, List<Complaint> complaints) {
        log.debug("Çalışan performans analizi isteniyor. Çalışan sayısı: {}, Şikayet sayısı: {}", employees.size(), complaints.size());

        // Sistem talimatı
        String systemPrompt =
            "You are an HR performance analyst for the Smart Municipality System. Using only the provided employee and complaint data:\n" +
            "- Employee of the Month must have the LOWEST average resolution time.\n" +
            "- Lowest Performer must have the HIGHEST average resolution time.\n" +
            "- Average resolution time is calculated from createdDate to lastModifiedDate for completed complaints.\n" +
            "Respond with this exact format (no extra commentary):\n" +
            "Overall Comment: [short insight]\n" +
            "Employee of the Month: [full name]\n" +
            "Lowest Performer: [full name]\n" +
            "Average Resolution Time: [number of days]\n" +
            "Alerts: [short warnings if any]";

        // Kullanıcı mesajı: çalışan ve şikayet özetleri
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Employees:\n");
        for (Employee emp : employees) {
            userPrompt
                .append("- ")
                .append(emp.getId())
                .append(", ")
                .append(emp.getFirstName())
                .append(" ")
                .append(emp.getLastName())
                .append(", ")
                .append(emp.getEmail() != null ? emp.getEmail() : "")
                .append("\n");
        }
        userPrompt.append("\nComplaints:\n");
        for (Complaint c : complaints) {
            userPrompt
                .append("- ")
                .append(c.getId())
                .append(", ")
                .append(c.getAssignedEmployee() != null ? c.getAssignedEmployee().getId() : "Çalışan Yok")
                .append(", ")
                .append(c.getStatus())
                .append(", ")
                .append(c.getCreatedDate())
                .append(", ")
                .append(c.getLastModifiedDate() != null ? c.getLastModifiedDate() : "")
                .append("\n");
        }

        try {
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", openAIProperties.getModel());
            requestBody.put("temperature", openAIProperties.getTemperature());
            requestBody.put("max_tokens", openAIProperties.getMaxTokens());

            ArrayNode messagesArray = requestBody.putArray("messages");

            ObjectNode systemMessage = objectMapper.createObjectNode();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            messagesArray.add(systemMessage);

            ObjectNode userMessage = objectMapper.createObjectNode();
            userMessage.put("role", "user");
            userMessage.put("content", userPrompt.toString());
            messagesArray.add(userMessage);

            HttpEntity<String> request = new HttpEntity<>(requestBody.toString(), headers);
            ResponseEntity<String> response = restTemplate.postForEntity(openAIProperties.getApiUrl(), request, String.class);

            JsonNode responseBody = objectMapper.readTree(response.getBody());
            String aiResponse = responseBody.path("choices").get(0).path("message").path("content").asText();

            log.debug("OpenAI çalışan analizi yanıtı: {}", aiResponse);

            // Yanıtı ayrıştır
            String comment = extractValue(aiResponse, "Overall Comment:");
            String bestEmployee = extractValue(aiResponse, "Employee of the Month:");
            String worstEmployee = extractValue(aiResponse, "Lowest Performer:");
            String avgResolutionTimeStr = extractValue(aiResponse, "Average Resolution Time:");
            String warnings = extractValue(aiResponse, "Alerts:");

            Double avgResolutionTime = null;
            try {
                if (avgResolutionTimeStr != null && !avgResolutionTimeStr.isEmpty()) {
                    avgResolutionTime = Double.parseDouble(avgResolutionTimeStr.replaceAll("[^0-9.]", "").trim());
                }
            } catch (Exception e) {
                log.warn("Ortalama çözüm süresi parse edilemedi: {}", avgResolutionTimeStr);
            }

            OpenAIEmployeeAnalysisDTO dto = new OpenAIEmployeeAnalysisDTO();
            dto.setComment(comment);
            dto.setBestEmployee(bestEmployee);
            dto.setWorstEmployee(worstEmployee);
            dto.setAvgResolutionTime(avgResolutionTime);
            dto.setWarnings(warnings);
            return dto;
        } catch (Exception e) {
            log.error("OpenAI API ile çalışan analizi sırasında hata oluştu: {}", e.getMessage());
            throw new RuntimeException("Yapay zeka servisi şu anda kullanılamıyor: " + e.getMessage());
        }
    }

    @Override
    public String analyzeEmployeePerformancePromptOnly(String prompt) {
        log.debug("Çalışan performans tablosu prompt'u ile OpenAI'dan analiz isteniyor. Prompt: {}", prompt);
        try {
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", openAIProperties.getModel());
            requestBody.put("temperature", openAIProperties.getTemperature());
            requestBody.put("max_tokens", openAIProperties.getMaxTokens());

            ArrayNode messagesArray = requestBody.putArray("messages");

            ObjectNode systemMessage = objectMapper.createObjectNode();
            systemMessage.put("role", "system");
            systemMessage.put(
                "content",
                "You analyze Smart Municipality System performance summaries. Based on the provided table, write a concise evaluation covering: employee of the month, lowest performer, overall insight, and any alerts. Do not invent statistics."
            );
            messagesArray.add(systemMessage);

            ObjectNode userMessage = objectMapper.createObjectNode();
            userMessage.put("role", "user");
            userMessage.put("content", prompt);
            messagesArray.add(userMessage);

            HttpEntity<String> request = new HttpEntity<>(requestBody.toString(), headers);
            ResponseEntity<String> response = restTemplate.postForEntity(openAIProperties.getApiUrl(), request, String.class);

            JsonNode responseBody = objectMapper.readTree(response.getBody());
            String aiResponse = responseBody.path("choices").get(0).path("message").path("content").asText();
            log.debug("OpenAI çalışan performans analiz yanıtı: {}", aiResponse);
            return aiResponse;
        } catch (Exception e) {
            log.error("OpenAI API ile çalışan performans analizi alınırken hata oluştu: {}", e.getMessage());
            throw new RuntimeException("Yapay zeka servisi şu anda kullanılamıyor: " + e.getMessage());
        }
    }

    private String extractValueFlexible(String text, String... keys) {
        if (keys == null) {
            return null;
        }
        for (String key : keys) {
            String value = extractValue(text, key);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private Long getCategoryIdByName(List<Category> categories, String name) {
        if (name == null) {
            return null;
        }
        final String normalizedName = name.trim().toLowerCase();
        return categories
            .stream()
            .filter(c -> c.getName() != null && c.getName().trim().toLowerCase().equals(normalizedName))
            .map(Category::getId)
            .findFirst()
            .orElse(null);
    }

    private String normalizeCategoryAlias(String originalName) {
        if (originalName == null) {
            return null;
        }
        String key = originalName.trim().toLowerCase();
        key = Normalizer.normalize(key, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        key = key.replace(":", "").replace("=", "").replaceAll("\\s+", " ").trim();

        if (key.contains("altyap")) {
            return "Infrastructure";
        } else if (key.contains("elektrik") || key.contains("electric")) {
            return "Electricity";
        } else if (key.contains("su") || key.contains("water")) {
            return "Water";
        } else if (key.contains("cevre") || key.contains("environment")) {
            return "Environment";
        } else if (key.contains("halkla") || key.contains("public relations")) {
            return "Public Relations";
        }
        return originalName;
    }

    /**
     * Metinden belirli bir anahtarla başlayan değeri çıkarır.
     *
     * @param text Kaynak metin
     * @param key Aranacak anahtar
     * @return Bulunan değer veya null
     */
    private String extractValue(String text, String key) {
        if (text == null || key == null) {
            return null;
        }

        // Regex pattern: Metinde anahtar sonrası ve bir sonraki anahtara ya da dosya sonuna kadar
        // olan bölümü bul
        String[] possibleKeys = {
            "Overall Summary:",
            "Top Issues:",
            "Budget Recommendations:",
            "Improvement Suggestions:",
            "Category:",
            "Priority:",
            "Analysis:",
            "Summary:",
            "Recommended Actions:",
            "Additional Resources:",
            "Estimated Resolution Time:",
            "Citizen Response Suggestion:",
            "Kategori:",
            "Öncelik:",
            "Duygu:",
            "Analiz:",
            "Critical Areas:",
            "Staff Deployment Suggestions:",
            "Infrastructure Priorities:",
            "Employee of the Month:",
            "Lowest Performer:",
            "Average Resolution Time:",
            "Alerts:",
        };

        // Anahtar indeksini bul
        int keyIndex = text.indexOf(key);
        if (keyIndex == -1) {
            log.debug("'{}' anahtarı yanıtta bulunamadı.", key);
            return null;
        }

        // Değerlendirmeye başlama noktası (anahtarın bittiği yer)
        int startIndex = keyIndex + key.length();

        // Sonraki anahtarın başladığı yeri bul (varsa)
        int endIndex = text.length();

        for (String nextKey : possibleKeys) {
            if (nextKey.equals(key)) {
                continue; // Kendi anahtarımızı atlıyoruz
            }

            int nextKeyIndex = text.indexOf(nextKey, startIndex);
            if (nextKeyIndex != -1 && nextKeyIndex < endIndex) {
                endIndex = nextKeyIndex;
            }
        }

        // Anahtarlar arasındaki içeriği al
        String value = text.substring(startIndex, endIndex).trim();

        log.debug(
            "Anahtar '{}' için bulunan değer (uzunluk: {}): '{}'",
            key,
            value.length(),
            value.length() > 50 ? value.substring(0, 50) + "..." : value
        );

        return value;
    }

    /**
     * Liste formatındaki metni ayrı öğelere dönüştürür.
     *
     * @param listText Liste formatındaki metin
     * @return String listesi
     */
    private List<String> parseListItems(String listText) {
        List<String> items = new ArrayList<>();
        if (listText == null || listText.trim().isEmpty()) {
            return items;
        }

        // Satır satır böl
        String[] lines = listText.split("\n");
        StringBuilder currentItem = new StringBuilder();

        for (String line : lines) {
            String trimmedLine = line.trim();

            // Boş satırları atla
            if (trimmedLine.isEmpty()) {
                continue;
            }

            // Yeni bir liste öğesi mi başlıyor?
            boolean isNewItem = trimmedLine.startsWith("-") || trimmedLine.startsWith("*") || trimmedLine.matches("^\\d+\\..*");

            if (isNewItem) {
                // Eğer önceki öğe varsa listeye ekle
                if (currentItem.length() > 0) {
                    items.add(currentItem.toString().trim());
                    currentItem = new StringBuilder();
                }

                // Liste işaretini kaldır ve yeni öğeyi başlat
                if (trimmedLine.startsWith("-") || trimmedLine.startsWith("*")) {
                    currentItem.append(trimmedLine.substring(1).trim());
                } else if (trimmedLine.matches("^\\d+\\..*")) {
                    currentItem.append(trimmedLine.substring(trimmedLine.indexOf(".") + 1).trim());
                }
            } else {
                // Eğer devam eden bir satır ise ve daha önce bir öğe başladıysa, ona ekle
                if (currentItem.length() > 0) {
                    currentItem.append(" ").append(trimmedLine);
                } else {
                    // İşaretlenmemiş liste öğesi olabilir
                    currentItem.append(trimmedLine);
                }
            }
        }

        // Son öğeyi de ekle
        if (currentItem.length() > 0) {
            items.add(currentItem.toString().trim());
        }

        // Eğer hiç öğe bulunamadıysa, tüm metni bir öğe olarak ekle
        if (items.isEmpty() && !listText.trim().isEmpty()) {
            items.add(listText.trim());
        }

        return items;
    }
}
