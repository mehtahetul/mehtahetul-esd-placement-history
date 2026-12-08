package com.hetul.esd_final_project.dto;

/** The logged-in employee (GET /api/v1/auth/me). */
public record CurrentUserResponse(
        Long id,
        String name,
        String email,
        String title,
        String department,
        String role
) {
}
