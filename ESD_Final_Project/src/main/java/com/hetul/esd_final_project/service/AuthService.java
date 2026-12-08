package com.hetul.esd_final_project.service;

import com.hetul.esd_final_project.dto.AuthResponse;
import com.hetul.esd_final_project.dto.CurrentUserResponse;
import com.hetul.esd_final_project.dto.LoginRequest;
import com.hetul.esd_final_project.entity.Employee;
import com.hetul.esd_final_project.exception.AccessForbiddenException;
import com.hetul.esd_final_project.exception.InvalidCredentialsException;
import com.hetul.esd_final_project.exception.ResourceNotFoundException;
import com.hetul.esd_final_project.mapper.EmployeeMapper;
import com.hetul.esd_final_project.repo.EmployeeRepo;
import com.hetul.esd_final_project.security.JwtHelper;
import com.hetul.esd_final_project.security.PortalAccessPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final EmployeeRepo employeeRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtHelper jwtHelper;
    private final PortalAccessPolicy accessPolicy;
    private final EmployeeMapper employeeMapper;

    public AuthService(EmployeeRepo employeeRepo, PasswordEncoder passwordEncoder, JwtHelper jwtHelper,
                       PortalAccessPolicy accessPolicy, EmployeeMapper employeeMapper) {
        this.employeeRepo = employeeRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtHelper = jwtHelper;
        this.accessPolicy = accessPolicy;
        this.employeeMapper = employeeMapper;
    }

    /** Email + password login. 401 if credentials are wrong, 403 if not allowed to use the portal. */
    public AuthResponse login(LoginRequest request) {
        Employee employee = employeeRepo.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(InvalidCredentialsException::new);

        if (employee.getPassword() == null || !passwordEncoder.matches(request.password(), employee.getPassword())) {
            throw new InvalidCredentialsException();
        }
        accessPolicy.check(employee);
        return buildAuthResponse(employee);
    }

    /** Called after Google has verified the user. 403 if the Google account is not a permitted employee. */
    public AuthResponse loginWithGoogle(String email) {
        if (email == null || email.isBlank()) {
            throw new AccessForbiddenException("Google did not share an email address for this account.");
        }
        Employee employee = employeeRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new AccessForbiddenException("The Google account " + email
                        + " is not registered as an employee. Please contact the administrator."));
        accessPolicy.check(employee);
        return buildAuthResponse(employee);
    }

    public CurrentUserResponse getCurrentUser(String email) {
        Employee employee = employeeRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Employee with email " + email + " not found"));
        return employeeMapper.toCurrentUser(employee);
    }

    private AuthResponse buildAuthResponse(Employee employee) {
        return new AuthResponse(jwtHelper.generateToken(employee), employeeMapper.toCurrentUser(employee));
    }
}
