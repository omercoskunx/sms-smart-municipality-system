package com.sms.myapp.service;

import com.sms.myapp.domain.Satisfaction;
import com.sms.myapp.service.dto.SatisfactionDTO;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.sms.myapp.domain.Satisfaction}.
 */
public interface SatisfactionService {
    /**
     * Yeni bir memnuniyet değerlendirmesi kaydeder.
     *
     * @param satisfactionDTO memnuniyet değerlendirme bilgileri
     * @return kaydedilen memnuniyet değerlendirmesi
     */
    SatisfactionDTO save(SatisfactionDTO satisfactionDTO);

    /**
     * Mevcut tüm memnuniyet değerlendirmelerini getirir.
     *
     * @return memnuniyet değerlendirmelerinin listesi
     */
    List<SatisfactionDTO> findAll();

    /**
     * ID'ye göre bir memnuniyet değerlendirmesini getirir.
     *
     * @param id memnuniyet değerlendirme ID'si
     * @return memnuniyet değerlendirmesi
     */
    Optional<SatisfactionDTO> findOne(Long id);

    /**
     * ID'ye göre bir memnuniyet değerlendirmesini siler.
     *
     * @param id silinecek memnuniyet değerlendirmesinin ID'si
     */
    void delete(Long id);

    /**
     * Belirli bir şikayete ait memnuniyet değerlendirmelerini getirir.
     *
     * @param complaintId şikayet ID'si
     * @return şikayete ait memnuniyet değerlendirmeleri
     */
    List<SatisfactionDTO> findByComplaintId(Long complaintId);

    /**
     * Ortalama memnuniyet puanını hesaplar.
     *
     * @return ortalama memnuniyet puanı
     */
    Double getAverageSatisfactionRating();

    /**
     * Son X gündeki ortalama memnuniyet puanını hesaplar.
     *
     * @param days gün sayısı
     * @return son X gündeki ortalama memnuniyet puanı
     */
    Double getAverageSatisfactionRatingForLastDays(Integer days);
}
