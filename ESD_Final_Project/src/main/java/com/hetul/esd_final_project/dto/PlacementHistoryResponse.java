package com.hetul.esd_final_project.dto;

/**
 * One row of the Placement History table (one student).
 * Organisation / profile / ctc are null when the student is unplaced.
 */
public record PlacementHistoryResponse(
        Long studentId,
        String rollNumber,
        String studentName,
        String email,
        Double cgpa,
        Integer graduationYear,
        Long domainId,
        String domain,
        String specialisation,
        String status,
        Long organisationId,
        String organisation,
        String profile,
        Double ctc
) {
}
