package com.hetul.esd_final_project.entity;

/**
 * RBAC roles. Stored as text in employees.role.
 * ADMIN - can view placement history AND manage employees (who may log in, and with which role).
 * USER  - (Outreach department employee) can view placement history only.
 */
public enum Role {
    ADMIN,
    USER
}
