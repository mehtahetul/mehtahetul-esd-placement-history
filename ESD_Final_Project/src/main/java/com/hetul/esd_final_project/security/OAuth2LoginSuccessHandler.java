package com.hetul.esd_final_project.security;

import com.hetul.esd_final_project.dto.AuthResponse;
import com.hetul.esd_final_project.exception.AccessForbiddenException;
import com.hetul.esd_final_project.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Google login succeeded. Now apply OUR rules:
 *   - the Google email must belong to a registered employee  (else: back to login with an error)
 *   - the employee must be ADMIN or from the Outreach department (else: error)
 * On success the browser is redirected to the React app with our own JWT:
 *   http://localhost:3000/oauth2/callback?token=...
 */
@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final AuthService authService;
    private final String frontendUrl;

    public OAuth2LoginSuccessHandler(AuthService authService, @Value("${app.frontend-url}") String frontendUrl) {
        this.authService = authService;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User googleUser = (OAuth2User) authentication.getPrincipal();
        String email = googleUser.getAttribute("email");

        String redirectUrl;
        try {
            AuthResponse auth = authService.loginWithGoogle(email);
            redirectUrl = frontendUrl + "/oauth2/callback?token=" + encode(auth.token());
        } catch (AccessForbiddenException ex) {
            redirectUrl = frontendUrl + "/login?error=" + encode(ex.getMessage());
        }

        // The app is stateless (JWT) - drop the temporary session used during the Google hand-shake.
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(redirectUrl);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
