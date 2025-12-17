package com.sms.myapp.repository;

import com.sms.myapp.domain.Employee;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Employee entity.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    default Optional<Employee> findOneWithEagerRelationships(Long id) {
        return this.findOneWithAllRelationships(id);
    }

    default List<Employee> findAllWithEagerRelationships() {
        return this.findAllWithAllRelationships();
    }

    default Page<Employee> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithAllRelationships(pageable);
    }

    @Query(
        value = "select distinct employee from Employee employee left join fetch employee.user left join fetch employee.categories",
        countQuery = "select count(distinct employee) from Employee employee"
    )
    Page<Employee> findAllWithAllRelationships(Pageable pageable);

    @Query("select distinct employee from Employee employee left join fetch employee.user left join fetch employee.categories")
    List<Employee> findAllWithAllRelationships();

    @Query(
        "select distinct employee from Employee employee left join fetch employee.user left join fetch employee.categories where employee.id =:id"
    )
    Optional<Employee> findOneWithAllRelationships(@Param("id") Long id);

    // Aşağıdaki metotları geriye dönük uyumluluk için tutuyoruz
    @Query(
        value = "select employee from Employee employee left join fetch employee.user",
        countQuery = "select count(employee) from Employee employee"
    )
    Page<Employee> findAllWithToOneRelationships(Pageable pageable);

    @Query("select employee from Employee employee left join fetch employee.user")
    List<Employee> findAllWithToOneRelationships();

    @Query("select employee from Employee employee left join fetch employee.user where employee.id =:id")
    Optional<Employee> findOneWithToOneRelationships(@Param("id") Long id);
}
