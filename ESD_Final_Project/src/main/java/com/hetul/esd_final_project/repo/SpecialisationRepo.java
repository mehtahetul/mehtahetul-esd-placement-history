package com.hetul.esd_final_project.repo;

import com.hetul.esd_final_project.entity.Specialisation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpecialisationRepo extends JpaRepository<Specialisation, Long> {

    List<Specialisation> findAllByOrderByNameAsc();
}
