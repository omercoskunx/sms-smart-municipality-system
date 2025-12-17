package com.sms.myapp.repository;

import com.sms.myapp.domain.Complaint;
import com.sms.myapp.domain.Notification;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Notification entity.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    @Query("select notification from Notification notification where notification.user.login = ?#{authentication.name}")
    List<Notification> findByUserIsCurrentUser();

    default Optional<Notification> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Notification> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Notification> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select notification from Notification notification left join fetch notification.user",
        countQuery = "select count(notification) from Notification notification"
    )
    Page<Notification> findAllWithToOneRelationships(Pageable pageable);

    @Query("select notification from Notification notification left join fetch notification.user")
    List<Notification> findAllWithToOneRelationships();

    @Query("select notification from Notification notification left join fetch notification.user where notification.id =:id")
    Optional<Notification> findOneWithToOneRelationships(@Param("id") Long id);

    /**
     * Belirli bir şikayete ait tüm bildirimleri bulur.
     *
     * @param complaint şikayeti
     * @return bildirim listesi
     */
    List<Notification> findByComplaint(Complaint complaint);

    /**
     * Belirli bir şikayete ait tüm bildirimleri bulur.
     *
     * @param complaintId şikayet ID'si
     * @return bildirim listesi
     */
    @Query("select n from Notification n where n.complaint.id = :complaintId")
    List<Notification> findByComplaintId(@Param("complaintId") Long complaintId);

    /**
     * Belirli bir şikayete ait tüm bildirimleri siler.
     *
     * @param complaintId şikayet ID'si
     */
    @Modifying
    @Query("delete from Notification n where n.complaint.id = :complaintId")
    void deleteByComplaintId(@Param("complaintId") Long complaintId);
}
