package com.hetul.esd_final_project.controller;

import com.hetul.esd_final_project.dto.OrganisationDetailsResponse;
import com.hetul.esd_final_project.service.OrganisationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/v1/organisations/{id}
 * Placement drives + full placement history + alumni presently working at the organisation.
 */
@RestController
@RequestMapping("/api/v1/organisations")
public class OrganisationController {

    private final OrganisationService organisationService;

    public OrganisationController(OrganisationService organisationService) {
        this.organisationService = organisationService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrganisationDetailsResponse> getOrganisationDetails(@PathVariable Long id) {
        return ResponseEntity.ok(organisationService.getOrganisationDetails(id));
    }
}
