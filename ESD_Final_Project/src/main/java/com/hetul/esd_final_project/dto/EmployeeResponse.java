package com.hetul.esd_final_project.dto;

public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String title,
        Long departmentId,
        String department,
        String role,
        boolean passwordSet
) {
}
