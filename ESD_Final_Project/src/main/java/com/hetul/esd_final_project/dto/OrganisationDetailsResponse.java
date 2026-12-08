package com.hetul.esd_final_project.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Everything shown when an organisation is selected:
 * its placement drives, the full placement history (all applications and their outcome)
 * and the alumni presently working there.
 */
public record OrganisationDetailsResponse(
        Long id,
        String name,
        String address,
        int totalSelected,
        List<Drive> placements,
        List<HistoryEntry> placementHistory,
        List<CurrentAlumnus> currentAlumni
) {

    /** A placement drive / offer of the organisation. */
    public record Drive(
            Long placementId,
            String profile,
            String description,
            Integer intake,
            Double minimumGrade,
            Double ctc,
            long applicants,
            long selected
    ) {
    }

    /** One application of a student to one of the organisation's placements. */
    public record HistoryEntry(
            Long applicationId,
            String rollNumber,
            String studentName,
            String domain,
            Integer graduationYear,
            String profile,
            Double ctc,
            String acceptance,
            LocalDate date,
            String comments
    ) {
    }

    /** An alumnus presently working at the organisation. */
    public record CurrentAlumnus(
            Long alumniId,
            String name,
            String rollNumber,
            Integer graduationYear,
            String domain,
            String position,
            LocalDate joiningDate,
            String email,
            String contactNumber
    ) {
    }
}
