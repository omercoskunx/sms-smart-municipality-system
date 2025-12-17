package com.sms.myapp.repository;

import com.sms.myapp.domain.Complaint;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Complaint entity.
 */
@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    @Query(
        "select complaint from Complaint complaint left join fetch complaint.category left join fetch complaint.region where complaint.user.login = ?#{authentication.name}"
    )
    List<Complaint> findByUserIsCurrentUser();

    @Query(
        "select complaint from Complaint complaint left join fetch complaint.category left join fetch complaint.region left join fetch complaint.assignedEmployee where complaint.assignedEmployee.user.login = ?#{authentication.name}"
    )
    List<Complaint> findByAssignedEmployeeIsCurrentUser();

    @Query(
        "select c from Complaint c left join fetch c.category left join fetch c.region where c.assignedEmployee.user.login = ?#{authentication.name}"
    )
    List<Complaint> findByAssignedEmployeeUserLogin();

    @Query(
        "select complaint from Complaint complaint left join fetch complaint.category left join fetch complaint.region where complaint.assignedEmployee.id = :employeeId"
    )
    Page<Complaint> findByAssignedEmployeeId(@Param("employeeId") Long employeeId, Pageable pageable);

    @Query(
        "select complaint from Complaint complaint left join fetch complaint.category left join fetch complaint.region where complaint.category.id = :categoryId"
    )
    Page<Complaint> findByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);

    /**
     * Finds all complaints assigned to the provided employee id.
     *
     * @param employeeId the employee identifier
     * @return complaints referencing that employee
     */
    List<Complaint> findAllByAssignedEmployeeId(Long employeeId);

    /**
     * Finds all complaints for a category that currently do not have an assigned employee.
     *
     * @param categoryId category identifier
     * @return complaints awaiting assignment
     */
    @Query("select complaint from Complaint complaint where complaint.category.id = :categoryId and complaint.assignedEmployee is null")
    List<Complaint> findAllUnassignedByCategoryId(@Param("categoryId") Long categoryId);

    default Optional<Complaint> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Complaint> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Complaint> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select distinct complaint from Complaint complaint left join fetch complaint.user left join fetch complaint.assignedEmployee left join fetch complaint.category left join fetch complaint.region",
        countQuery = "select count(distinct complaint) from Complaint complaint"
    )
    Page<Complaint> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select distinct complaint from Complaint complaint left join fetch complaint.user left join fetch complaint.assignedEmployee left join fetch complaint.category left join fetch complaint.region"
    )
    List<Complaint> findAllWithToOneRelationships();

    @Query(
        "select distinct complaint from Complaint complaint left join fetch complaint.user left join fetch complaint.assignedEmployee left join fetch complaint.category left join fetch complaint.region where complaint.id =:id"
    )
    Optional<Complaint> findOneWithToOneRelationships(@Param("id") Long id);
}
