package com.sms.myapp.repository;

import com.sms.myapp.domain.Satisfaction;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Satisfaction entity.
 */
@Repository
public interface SatisfactionRepository extends JpaRepository<Satisfaction, Long> {
    /**
     * Belirli bir şikayetin memnuniyet değerlendirmelerini bulur.
     *
     * @param complaintId Şikayet ID'si
     * @return Şikayete ait memnuniyet değerlendirmeleri
     */
    List<Satisfaction> findByComplaintId(Long complaintId);

    /**
     * Memnuniyet puanlarının ortalamasını hesaplar.
     *
     * @return Ortalama memnuniyet puanı
     */
    @Query("SELECT AVG(s.rating) FROM Satisfaction s")
    Double getAverageSatisfactionRating();

    /**
     * Belirli bir zaman diliminde (gün olarak) tamamlanan şikayetlerin memnuniyet oranını hesaplar.
     *
     * @param days Gün sayısı
     * @return Son X gündeki ortalama memnuniyet puanı
     */
    @Query("SELECT AVG(s.rating) FROM Satisfaction s WHERE s.submissionDate >= :startDate")
    Double getAverageSatisfactionRatingForLastDays(@Param("startDate") Instant startDate);
}
