package com.hetul.esd_final_project.mapper;

import com.hetul.esd_final_project.dto.CurrentUserResponse;
import com.hetul.esd_final_project.dto.DepartmentResponse;
import com.hetul.esd_final_project.dto.EmployeeRequest;
import com.hetul.esd_final_project.dto.EmployeeResponse;
import com.hetul.esd_final_project.entity.Department;
import com.hetul.esd_final_project.entity.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public EmployeeResponse toResponse(Employee e) {
        Department d = e.getDepartment();
        return new EmployeeResponse(
                e.getId(), e.getFirstName(), e.getLastName(), e.getEmail(), e.getTitle(),
                d == null ? null : d.getId(),
                d == null ? null : d.getName(),
                e.getRole().name(),
                e.getPassword() != null && !e.getPassword().isBlank());
    }

    public CurrentUserResponse toCurrentUser(Employee e) {
        return new CurrentUserResponse(
                e.getId(), e.getFullName(), e.getEmail(), e.getTitle(),
                e.getDepartment() == null ? null : e.getDepartment().getName(),
                e.getRole().name());
    }

    public DepartmentResponse toDepartmentResponse(Department d) {
        return new DepartmentResponse(d.getId(), d.getName());
    }

    /** Copies the request fields onto the entity (password is handled by the service). */
    public void copyToEntity(EmployeeRequest req, Employee e, Department department) {
        e.setFirstName(req.firstName().trim());
        e.setLastName(blankToNull(req.lastName()));
        e.setEmail(req.email().trim().toLowerCase());
        e.setTitle(blankToNull(req.title()));
        e.setDepartment(department);
        e.setRole(req.role());
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
