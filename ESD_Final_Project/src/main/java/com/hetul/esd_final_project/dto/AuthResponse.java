package com.hetul.esd_final_project.dto;

/** Returned after a successful login: the JWT and who is logged in. */
public record AuthResponse(
        String token,
        CurrentUserResponse user
) {
}
