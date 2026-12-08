package com.hetul.esd_final_project.repo;

import com.hetul.esd_final_project.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepartmentRepo extends JpaRepository<Department, Long> {

    List<Department> findAllByOrderByNameAsc();
}
