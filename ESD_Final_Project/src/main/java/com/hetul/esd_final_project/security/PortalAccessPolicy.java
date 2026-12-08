package com.hetul.esd_final_project.security;

import com.hetul.esd_final_project.entity.Employee;
import com.hetul.esd_final_project.entity.Role;
import com.hetul.esd_final_project.exception.AccessForbiddenException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Business rule from the use case: "Allow the employee of OUTREACH department to login".
 *   - ADMIN employees may always log in (they manage the portal).
 *   - USER employees may log in only if they belong to the Outreach department.
 * The department name is configurable: app.allowed-department in application.properties.
 */
@Component
public class PortalAccessPolicy {

    private final String allowedDepartment;

    public PortalAccessPolicy(@Value("${app.allowed-department}") String allowedDepartment) {
        this.allowedDepartment = allowedDepartment;
    }

    public boolean canAccess(Employee employee) {
        if (employee.getRole() == Role.ADMIN) {
            return true;
        }
        return employee.getDepartment() != null
                && allowedDepartment.equalsIgnoreCase(employee.getDepartment().getName());
    }

    /** @throws AccessForbiddenException (HTTP 403) if the employee may not use the portal */
    public void check(Employee employee) {
        if (!canAccess(employee)) {
            throw new AccessForbiddenException("Access denied: only " + allowedDepartment
                    + " department employees can view placement history");
        }
    }
}
