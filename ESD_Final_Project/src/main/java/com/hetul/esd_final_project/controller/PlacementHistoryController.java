package com.hetul.esd_final_project.controller;

import com.hetul.esd_final_project.dto.FilterOptionsResponse;
import com.hetul.esd_final_project.dto.PlacementHistoryResponse;
import com.hetul.esd_final_project.service.PlacementHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * GET /api/v1/placement-history?organisationId=&year=&domainId=&specialisationId=&status=&search=
 * GET /api/v1/placement-history/filters
 * Accessible to ADMIN and USER (see SecurityConfig).
 */
@RestController
@RequestMapping("/api/v1/placement-history")
public class PlacementHistoryController {

    private final PlacementHistoryService placementHistoryService;

    public PlacementHistoryController(PlacementHistoryService placementHistoryService) {
        this.placementHistoryService = placementHistoryService;
    }

    @GetMapping
    public ResponseEntity<List<PlacementHistoryResponse>> getPlacementHistory(
            @RequestParam(required = false) Long organisationId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Long domainId,
            @RequestParam(required = false) Long specialisationId,
            @RequestParam(required = false, defaultValue = "ALL") String status,
            @RequestParam(required = false, defaultValue = "") String search) {

        return ResponseEntity.ok(placementHistoryService.getPlacementHistory(
                organisationId, year, domainId, specialisationId, status, search));
    }

    @GetMapping("/filters")
    public ResponseEntity<FilterOptionsResponse> getFilterOptions() {
        return ResponseEntity.ok(placementHistoryService.getFilterOptions());
    }
}
