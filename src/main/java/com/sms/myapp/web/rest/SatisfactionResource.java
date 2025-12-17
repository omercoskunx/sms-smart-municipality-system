package com.sms.myapp.web.rest;

import com.sms.myapp.service.SatisfactionService;
import com.sms.myapp.service.dto.SatisfactionDTO;
import com.sms.myapp.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.sms.myapp.domain.Satisfaction}.
 */
@RestController
@RequestMapping("/api")
public class SatisfactionResource {

    private final Logger log = LoggerFactory.getLogger(SatisfactionResource.class);

    private static final String ENTITY_NAME = "satisfaction";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final SatisfactionService satisfactionService;

    public SatisfactionResource(SatisfactionService satisfactionService) {
        this.satisfactionService = satisfactionService;
    }

    /**
     * {@code POST  /satisfactions} : Yeni bir memnuniyet değerlendirmesi oluştur.
     *
     * @param satisfactionDTO oluşturulacak memnuniyet değerlendirmesi
     * @return oluşturulan memnuniyet değerlendirmesi {@code 201 (Created)} ve yeni bir response ile.
     * @throws URISyntaxException eğer URI sözdizimi hatalıysa.
     */
    @PostMapping("/satisfactions")
    public ResponseEntity<SatisfactionDTO> createSatisfaction(@Valid @RequestBody SatisfactionDTO satisfactionDTO)
        throws URISyntaxException {
        log.debug("REST request to save Satisfaction : {}", satisfactionDTO);
        if (satisfactionDTO.getId() != null) {
            throw new BadRequestAlertException("A new satisfaction cannot already have an ID", ENTITY_NAME, "idexists");
        }

        // Gönderim tarihi yoksa şu anki zamanı ayarla
        if (satisfactionDTO.getSubmissionDate() == null) {
            satisfactionDTO.setSubmissionDate(Instant.now());
        }

        SatisfactionDTO result = satisfactionService.save(satisfactionDTO);
        return ResponseEntity.created(new URI("/api/satisfactions/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code GET  /satisfactions} : Tüm memnuniyet değerlendirmelerini getir.
     *
     * @return memnuniyet değerlendirmelerinin listesi
     */
    @GetMapping("/satisfactions")
    public List<SatisfactionDTO> getAllSatisfactions() {
        log.debug("REST request to get all Satisfactions");
        return satisfactionService.findAll();
    }

    /**
     * {@code GET  /satisfactions/:id} : id ile bir memnuniyet değerlendirmesi getir.
     *
     * @param id getirilecek memnuniyet değerlendirmesinin id'si
     * @return memnuniyet değerlendirmesine göre HTTP yanıtı
     */
    @GetMapping("/satisfactions/{id}")
    public ResponseEntity<SatisfactionDTO> getSatisfaction(@PathVariable Long id) {
        log.debug("REST request to get Satisfaction : {}", id);
        Optional<SatisfactionDTO> satisfactionDTO = satisfactionService.findOne(id);
        return ResponseUtil.wrapOrNotFound(satisfactionDTO);
    }

    /**
     * {@code GET  /satisfactions/complaint/:id} : Belirli bir şikayete ait memnuniyet değerlendirmelerini getir.
     *
     * @param id şikayet id'si
     * @return şikayete ait memnuniyet değerlendirmelerinin listesi
     */
    @GetMapping("/satisfactions/complaint/{id}")
    public List<SatisfactionDTO> getSatisfactionsByComplaint(@PathVariable Long id) {
        log.debug("REST request to get Satisfactions for Complaint : {}", id);
        return satisfactionService.findByComplaintId(id);
    }

    /**
     * {@code DELETE  /satisfactions/:id} : id ile bir memnuniyet değerlendirmesini sil.
     *
     * @param id silinecek memnuniyet değerlendirmesinin id'si
     * @return HTTP yanıtı, içerik yok
     */
    @DeleteMapping("/satisfactions/{id}")
    public ResponseEntity<Void> deleteSatisfaction(@PathVariable Long id) {
        log.debug("REST request to delete Satisfaction : {}", id);
        satisfactionService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code GET  /satisfactions/average} : Ortalama memnuniyet puanını getir.
     *
     * @return ortalama memnuniyet puanı
     */
    @GetMapping("/satisfactions/average")
    public ResponseEntity<Double> getAverageSatisfactionRating() {
        log.debug("REST request to get average satisfaction rating");
        Double avg = satisfactionService.getAverageSatisfactionRating();
        return ResponseEntity.ok(avg != null ? avg : 0.0);
    }

    /**
     * {@code GET  /satisfactions/average/last-days/{days}} : Son X gündeki ortalama memnuniyet puanını getir.
     *
     * @param days gün sayısı
     * @return son X gündeki ortalama memnuniyet puanı
     */
    @GetMapping("/satisfactions/average/last-days/{days}")
    public ResponseEntity<Double> getAverageSatisfactionRatingForLastDays(@PathVariable Integer days) {
        log.debug("REST request to get average satisfaction rating for last {} days", days);
        Double avg = satisfactionService.getAverageSatisfactionRatingForLastDays(days);
        return ResponseEntity.ok(avg != null ? avg : 0.0);
    }
}
