package com.sms.myapp.web.rest;

import com.sms.myapp.domain.Category;
import com.sms.myapp.domain.Complaint;
import com.sms.myapp.domain.Employee;
import com.sms.myapp.repository.CategoryRepository;
import com.sms.myapp.repository.ComplaintRepository;
import com.sms.myapp.repository.EmployeeRepository;
import com.sms.myapp.service.ComplaintService;
import com.sms.myapp.service.OpenAIService;
import com.sms.myapp.service.dto.ComplaintDTO;
import com.sms.myapp.service.dto.OpenAIAnalysisDTO;
import com.sms.myapp.service.dto.OpenAIDashboardDTO;
import com.sms.myapp.service.dto.OpenAIEmployeeAnalysisDTO;
import com.sms.myapp.service.dto.OpenAISolutionDTO;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for OpenAI integration.
 */
@RestController
@RequestMapping("/api/openai")
public class OpenAIResource {

    private final Logger log = LoggerFactory.getLogger(OpenAIResource.class);

    private final OpenAIService openAIService;
    private final CategoryRepository categoryRepository;
    private final ComplaintRepository complaintRepository;
    private final ComplaintService complaintService;
    private final EmployeeRepository employeeRepository;

    public OpenAIResource(
        OpenAIService openAIService,
        CategoryRepository categoryRepository,
        ComplaintRepository complaintRepository,
        ComplaintService complaintService,
        EmployeeRepository employeeRepository
    ) {
        this.openAIService = openAIService;
        this.categoryRepository = categoryRepository;
        this.complaintRepository = complaintRepository;
        this.complaintService = complaintService;
        this.employeeRepository = employeeRepository;
    }

    /**
     * {@code POST  /analyze-complaint} : Analyze complaint text and determine category and priority.
     *
     * @param complaintRequest the complaint text to analyze in a JSON object
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the analysis result
     */
    @PostMapping("/analyze-complaint")
    public ResponseEntity<OpenAIAnalysisDTO> analyzeComplaint(@RequestBody ComplaintTextRequest complaintRequest) {
        log.debug("REST request to analyze complaint text: {}", complaintRequest.getText());
        List<Category> categories = categoryRepository.findAll();
        OpenAIAnalysisDTO result = openAIService.analyzeComplaint(complaintRequest.getText(), categories);
        return ResponseEntity.ok(result);
    }

    /**
     * Simple DTO for complaint text.
     */
    public static class ComplaintTextRequest {

        private String text;

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }
    }

    /**
     * {@code GET  /provide-solutions/:id} : Get solution suggestions for a complaint.
     *
     * @param id the id of the complaint
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the solution suggestions
     */
    @GetMapping("/provide-solutions/{id}")
    public ResponseEntity<OpenAISolutionDTO> provideSolutions(@PathVariable Long id) {
        log.debug("REST request to get solution suggestions for Complaint : {}", id);
        Optional<Complaint> complaintOpt = complaintRepository.findOneWithEagerRelationships(id);

        if (complaintOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        OpenAISolutionDTO result = openAIService.provideSolutions(complaintOpt.get());
        return ResponseEntity.ok(result);
    }

    /**
     * {@code GET  /analyze-dashboard} : Analyze dashboard data and provide recommendations.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the dashboard analysis
     */
    @GetMapping("/analyze-dashboard")
    public ResponseEntity<OpenAIDashboardDTO> analyzeDashboard() {
        log.debug("REST request to analyze dashboard data");
        Pageable pageable = PageRequest.of(0, 50);
        List<ComplaintDTO> complaints = complaintService.findAll(pageable).getContent();
        OpenAIDashboardDTO result = openAIService.analyzeDashboard(complaints);
        return ResponseEntity.ok(result);
    }

    /**
     * {@code GET  /analyze-map} : Analyze map data and provide location-based recommendations.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the map analysis
     */
    @GetMapping("/analyze-map")
    public ResponseEntity<OpenAIDashboardDTO> analyzeMap() {
        log.debug("REST request to analyze map data");
        Pageable pageable = PageRequest.of(0, 50);
        List<ComplaintDTO> complaints = complaintService.findAll(pageable).getContent();
        OpenAIDashboardDTO result = openAIService.analyzeMap(complaints);
        return ResponseEntity.ok(result);
    }

    /**
     * {@code POST  /analyze-employee-performance} : Çalışan performans tablosu özetine göre yapay zekadan analiz/yorum döndür.
     *
     * @param body { prompt: string }
     * @return OpenAIEmployeeAnalysisDTO (sadece comment alanı dolu veya OpenAI cevabı)
     */
    @PostMapping("/analyze-employee-performance")
    public ResponseEntity<OpenAIEmployeeAnalysisDTO> analyzeEmployeePerformance(@RequestBody Map<String, String> body) {
        String prompt = body.get("prompt");
        OpenAIEmployeeAnalysisDTO dto = new OpenAIEmployeeAnalysisDTO();
        dto.setComment(openAIService.analyzeEmployeePerformancePromptOnly(prompt));
        return ResponseEntity.ok(dto);
    }
}
