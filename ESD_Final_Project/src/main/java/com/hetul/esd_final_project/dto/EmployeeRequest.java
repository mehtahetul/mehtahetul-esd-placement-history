package com.hetul.esd_final_project.dto;

import com.hetul.esd_final_project.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Body of POST / PUT /api/v1/admin/employees (Admin only). */
public record EmployeeRequest(
        @NotBlank(message = "First name is required")
        @Size(max = 50, message = "First name must be at most 50 characters")
        @Pattern(regexp = "^[A-Za-z .'-]+$", message = "First name may contain only letters, spaces, . ' and -")
        String firstName,

        @Size(max = 50, message = "Last name must be at most 50 characters")
        @Pattern(regexp = "^[A-Za-z .'-]*$", message = "Last name may contain only letters, spaces, . ' and -")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must be at most 100 characters")
        String email,

        @Size(max = 100, message = "Title must be at most 100 characters")
        String title,

        @NotNull(message = "Department is required")
        Long departmentId,

        @NotNull(message = "Role is required (ADMIN or USER)")
        Role role,

        /* Optional. Only needed for email + password login; Google login needs no password.
           On update, leave empty to keep the current password. */
        @Size(min = 6, max = 64, message = "Password must be 6 to 64 characters")
        String password
) {
}
