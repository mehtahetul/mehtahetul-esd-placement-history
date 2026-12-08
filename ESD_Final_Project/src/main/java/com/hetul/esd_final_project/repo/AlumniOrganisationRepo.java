package com.hetul.esd_final_project.repo;

import com.hetul.esd_final_project.entity.AlumniOrganisation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AlumniOrganisationRepo extends JpaRepository<AlumniOrganisation, Long> {

    /** Alumni PRESENTLY working at the organisation (no leaving date, or leaving date in the future). */
    @Query("""
            SELECT ao FROM AlumniOrganisation ao
            JOIN FETCH ao.alumni a
            JOIN FETCH a.student s
            LEFT JOIN FETCH s.domain
            WHERE ao.organisation.id = :organisationId
              AND (ao.leavingDate IS NULL OR ao.leavingDate > :today)
            ORDER BY ao.joiningDate ASC
            """)
    List<AlumniOrganisation> findCurrentByOrganisationId(@Param("organisationId") Long organisationId,
                                                         @Param("today") LocalDate today);
}
