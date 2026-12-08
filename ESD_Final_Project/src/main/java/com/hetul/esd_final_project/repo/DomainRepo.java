package com.hetul.esd_final_project.repo;

import com.hetul.esd_final_project.entity.Domain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DomainRepo extends JpaRepository<Domain, Long> {

    List<Domain> findAllByOrderByProgramAscBatchAsc();
}
