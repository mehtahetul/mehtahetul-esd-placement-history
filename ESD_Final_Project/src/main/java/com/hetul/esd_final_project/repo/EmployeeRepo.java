package com.hetul.esd_final_project.repo;

import com.hetul.esd_final_project.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepo extends JpaRepository<Employee, Long> {

    /** Used on every request (JWT filter) and at login - department is fetched for the access check. */
    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.department WHERE LOWER(e.email) = LOWER(:email)")
    Optional<Employee> findByEmailIgnoreCase(@Param("email") String email);

    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.department ORDER BY e.firstName, e.lastName")
    List<Employee> findAllWithDepartment();

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
