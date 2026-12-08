package com.hetul.esd_final_project.security;

import com.hetul.esd_final_project.entity.Employee;
import com.hetul.esd_final_project.repo.EmployeeRepo;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Runs once per request. If a valid "Bearer" JWT is present, it loads the employee from the
 * database and marks the request as authenticated with ROLE_ADMIN or ROLE_USER.
 *
 * The role is read from the DATABASE (not trusted from the token), so when an Admin changes
 * someone's role or deletes them, it takes effect on their very next request.
 *
 * Not a @Component on purpose: it is created in SecurityConfig so that Spring Boot does not
 * also register it as a plain servlet filter.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** Request attribute read by RestAuthenticationEntryPoint to explain WHY a 401 happened. */
    public static final String AUTH_ERROR_ATTRIBUTE = "auth_error_message";

    private final JwtHelper jwtHelper;
    private final EmployeeRepo employeeRepo;
    private final PortalAccessPolicy accessPolicy;

    public JwtAuthenticationFilter(JwtHelper jwtHelper, EmployeeRepo employeeRepo, PortalAccessPolicy accessPolicy) {
        this.jwtHelper = jwtHelper;
        this.employeeRepo = employeeRepo;
        this.accessPolicy = accessPolicy;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (header != null && header.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = header.substring(7).trim();
            try {
                String email = jwtHelper.extractEmail(token);
                Optional<Employee> employee = employeeRepo.findByEmailIgnoreCase(email);

                if (employee.isEmpty()) {
                    request.setAttribute(AUTH_ERROR_ATTRIBUTE,
                            "Your account no longer exists. Please contact the administrator.");
                } else if (!accessPolicy.canAccess(employee.get())) {
                    request.setAttribute(AUTH_ERROR_ATTRIBUTE,
                            "Your account is no longer allowed to access the placement portal.");
                } else {
                    Employee e = employee.get();
                    var authority = new SimpleGrantedAuthority("ROLE_" + e.getRole().name());
                    var authentication = new UsernamePasswordAuthenticationToken(e.getEmail(), null, List.of(authority));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (ExpiredJwtException ex) {
                request.setAttribute(AUTH_ERROR_ATTRIBUTE, "Your session has expired. Please log in again.");
            } catch (JwtException | IllegalArgumentException ex) {
                request.setAttribute(AUTH_ERROR_ATTRIBUTE, "Invalid authentication token. Please log in again.");
            }
        }

        chain.doFilter(request, response);
    }
}
