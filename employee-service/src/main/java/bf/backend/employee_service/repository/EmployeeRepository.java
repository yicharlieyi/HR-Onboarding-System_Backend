package bf.backend.employee_service.repository;

import bf.backend.employee_service.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByUserId(Long userId);

    Optional<Employee> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("SELECT e FROM Employee e WHERE " +
           "LOWER(e.firstName)     LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(e.lastName)      LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(e.preferredName) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Employee> searchByName(@Param("query") String query, Pageable pageable);

    long count();
}
