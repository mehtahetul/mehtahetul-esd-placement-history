package com.hetul.esd_final_project.repo;

import com.hetul.esd_final_project.entity.PlacementStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlacementStudentRepo extends JpaRepository<PlacementStudent, Long> {

    /** Every application made to any placement of the organisation (its full placement history). */
    @Query("""
            SELECT ps FROM PlacementStudent ps
            JOIN FETCH ps.placement p
            JOIN FETCH ps.student s
            LEFT JOIN FETCH s.domain
            WHERE p.organisation.id = :organisationId
            ORDER BY ps.date DESC, s.firstName ASC
            """)
    List<PlacementStudent> findHistoryByOrganisationId(@Param("organisationId") Long organisationId);
}
