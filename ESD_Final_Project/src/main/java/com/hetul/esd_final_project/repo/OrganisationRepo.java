package com.hetul.esd_final_project.repo;

import com.hetul.esd_final_project.entity.Organisation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrganisationRepo extends JpaRepository<Organisation, Long> {

    List<Organisation> findAllByOrderByNameAsc();
}
