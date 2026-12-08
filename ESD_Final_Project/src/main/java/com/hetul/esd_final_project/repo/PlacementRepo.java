package com.hetul.esd_final_project.repo;

import com.hetul.esd_final_project.entity.Placement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlacementRepo extends JpaRepository<Placement, Long> {

    /** All placement drives of one organisation, newest first. */
    @Query("SELECT p FROM Placement p WHERE p.organisation.id = :organisationId ORDER BY p.id DESC")
    List<Placement> findByOrganisationId(@Param("organisationId") Long organisationId);
}
