package com.hetul.esd_final_project.service;

import com.hetul.esd_final_project.dto.DepartmentResponse;
import com.hetul.esd_final_project.dto.EmployeeRequest;
import com.hetul.esd_final_project.dto.EmployeeResponse;
import com.hetul.esd_final_project.entity.Department;
import com.hetul.esd_final_project.entity.Employee;
import com.hetul.esd_final_project.entity.Role;
import com.hetul.esd_final_project.exception.BadRequestException;
import com.hetul.esd_final_project.exception.DuplicateResourceException;
import com.hetul.esd_final_project.exception.ResourceNotFoundException;
import com.hetul.esd_final_project.mapper.EmployeeMapper;
import com.hetul.esd_final_project.repo.DepartmentRepo;
import com.hetul.esd_final_project.repo.EmployeeRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Admin-only: manage which employees may log in, and with which role. */
@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepo employeeRepo;
    private final DepartmentRepo departmentRepo;
    private final EmployeeMapper employeeMapper;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(EmployeeRepo employeeRepo, DepartmentRepo departmentRepo,
                           EmployeeMapper employeeMapper, PasswordEncoder passwordEncoder) {
        this.employeeRepo = employeeRepo;
        this.departmentRepo = departmentRepo;
        this.employeeMapper = employeeMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepo.findAllWithDepartment().stream().map(employeeMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepo.findAllByOrderByNameAsc().stream().map(employeeMapper::toDepartmentResponse).toList();
    }

    public EmployeeResponse createEmployee(EmployeeRequest request) {
        String email = request.email().trim();
        if (employeeRepo.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An employee with email " + email + " already exists");
        }
        Department department = findDepartment(request.departmentId());

        Employee employee = new Employee();
        employeeMapper.copyToEntity(request, employee, department);
        if (hasText(request.password())) {
            employee.setPassword(passwordEncoder.encode(request.password()));
        }
        return employeeMapper.toResponse(employeeRepo.save(employee));
    }

    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request, String currentUserEmail) {
        Employee employee = findEmployee(id);
        String email = request.email().trim();

        if (employeeRepo.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("Another employee already uses email " + email);
        }
        if (employee.getEmail().equalsIgnoreCase(currentUserEmail) && request.role() != Role.ADMIN) {
            throw new BadRequestException("You cannot remove your own ADMIN role");
        }
        Department department = findDepartment(request.departmentId());

        employeeMapper.copyToEntity(request, employee, department);
        if (hasText(request.password())) {
            employee.setPassword(passwordEncoder.encode(request.password()));
        }
        return employeeMapper.toResponse(employeeRepo.save(employee));
    }

    public void deleteEmployee(Long id, String currentUserEmail) {
        Employee employee = findEmployee(id);
        if (employee.getEmail().equalsIgnoreCase(currentUserEmail)) {
            throw new BadRequestException("You cannot delete your own account");
        }
        employeeRepo.delete(employee);
    }

    private Employee findEmployee(Long id) {
        return employeeRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }

    private Department findDepartment(Long id) {
        return departmentRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Department", id));
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}
