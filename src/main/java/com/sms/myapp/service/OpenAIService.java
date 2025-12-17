package com.sms.myapp.service;

import com.sms.myapp.domain.Category;
import com.sms.myapp.domain.Complaint;
import com.sms.myapp.domain.Employee;
import com.sms.myapp.domain.enumeration.Priority;
import com.sms.myapp.service.dto.ComplaintDTO;
import com.sms.myapp.service.dto.OpenAIAnalysisDTO;
import com.sms.myapp.service.dto.OpenAIDashboardDTO;
import com.sms.myapp.service.dto.OpenAIEmployeeAnalysisDTO;
import com.sms.myapp.service.dto.OpenAISolutionDTO;
import java.util.List;
import java.util.Map;

/**
 * Servis sınıfı, OpenAI API ile etkileşim için.
 */
public interface OpenAIService {
    /**
     * Şikayet metnini analiz eder ve uygun kategoriyi, önceliği belirler.
     *
     * @param complaintText Şikayet metni
     * @param categories Mevcut kategorilerin listesi
     * @return Analiz sonuçları (kategori, öncelik)
     */
    OpenAIAnalysisDTO analyzeComplaint(String complaintText, List<Category> categories);

    /**
     * Şikayet için çözüm önerileri sunar.
     *
     * @param complaint Çözüm önerisi istenilen şikayet
     * @return Çözüm önerileri
     */
    OpenAISolutionDTO provideSolutions(Complaint complaint);

    /**
     * Dashboard için istatistikleri analiz eder ve öneriler sunar.
     *
     * @param complaints Tüm şikayetlerin listesi
     * @return Dashboard için analiz ve öneriler
     */
    OpenAIDashboardDTO analyzeDashboard(List<ComplaintDTO> complaints);

    /**
     * Harita görünümü için bölgesel analiz yapar ve öneriler sunar.
     *
     * @param complaints Tüm şikayetlerin listesi
     * @return Harita analizi ve bölgesel öneriler
     */
    OpenAIDashboardDTO analyzeMap(List<ComplaintDTO> complaints);

    /**
     * Çalışan performansını analiz eder ve özet, ayın çalışanı, en kötü çalışan, ortalama çözüm süresi gibi başlıklar döner.
     *
     * @param employees çalışanların listesi
     * @param complaints şikayetlerin listesi
     * @return Çalışan performans analizi ve öneriler
     */
    OpenAIEmployeeAnalysisDTO analyzeEmployeePerformance(List<Employee> employees, List<Complaint> complaints);

    /**
     * Çalışan performans tablosu özetini prompt olarak alır ve OpenAI'dan sadece analiz/yorum döndürür.
     *
     * @param prompt Performans tablosu ve özet
     * @return Yorum/analiz (sadece metin)
     */
    String analyzeEmployeePerformancePromptOnly(String prompt);
}
