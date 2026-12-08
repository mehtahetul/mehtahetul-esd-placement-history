package com.hetul.esd_final_project.repo;

import com.hetul.esd_final_project.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepo extends JpaRepository<Student, Long> {

    /**
     * Placement history of all placed / unplaced students.
     * Every filter is optional: a NULL id / year (or status 'ALL', search '') means "do not filter".
     *
     * status: ALL | PLACED | UNPLACED     (placed  <=> students.placement_id IS NOT NULL)
     * search: lower-case text matched against full name and roll number
     */
    @Query("""
            SELECT s FROM Student s
            LEFT JOIN FETCH s.domain d
            LEFT JOIN FETCH s.specialisation sp
            LEFT JOIN FETCH s.placement p
            LEFT JOIN FETCH p.organisation o
            WHERE (:organisationId IS NULL OR o.id = :organisationId)
              AND (:year IS NULL OR s.graduationYear = :year)
              AND (:domainId IS NULL OR d.id = :domainId)
              AND (:specialisationId IS NULL OR sp.id = :specialisationId)
              AND (:status = 'ALL'
                   OR (:status = 'PLACED' AND s.placement IS NOT NULL)
                   OR (:status = 'UNPLACED' AND s.placement IS NULL))
              AND (:search = ''
                   OR LOWER(CONCAT(s.firstName, ' ', COALESCE(s.lastName, ''))) LIKE CONCAT('%', :search, '%')
                   OR LOWER(s.rollNumber) LIKE CONCAT('%', :search, '%'))
            ORDER BY s.graduationYear DESC, s.firstName ASC, s.lastName ASC
            """)
    List<Student> searchPlacementHistory(@Param("organisationId") Long organisationId,
                                         @Param("year") Integer year,
                                         @Param("domainId") Long domainId,
                                         @Param("specialisationId") Long specialisationId,
                                         @Param("status") String status,
                                         @Param("search") String search);

    /** Distinct graduation years, newest first (for the Year filter drop-down). */
    @Query("SELECT DISTINCT s.graduationYear FROM Student s WHERE s.graduationYear IS NOT NULL ORDER BY s.graduationYear DESC")
    List<Integer> findDistinctGraduationYears();

    /** Students who accepted a placement of the given organisation (used to count selections per drive). */
    @Query("SELECT s FROM Student s JOIN FETCH s.placement p WHERE p.organisation.id = :organisationId")
    List<Student> findPlacedInOrganisation(@Param("organisationId") Long organisationId);
}
