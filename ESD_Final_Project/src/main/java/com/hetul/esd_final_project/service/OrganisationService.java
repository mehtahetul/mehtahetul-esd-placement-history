package com.hetul.esd_final_project.service;

import com.hetul.esd_final_project.dto.OrganisationDetailsResponse;
import com.hetul.esd_final_project.entity.Organisation;
import com.hetul.esd_final_project.entity.Placement;
import com.hetul.esd_final_project.entity.PlacementStudent;
import com.hetul.esd_final_project.entity.Student;
import com.hetul.esd_final_project.exception.ResourceNotFoundException;
import com.hetul.esd_final_project.mapper.PlacementMapper;
import com.hetul.esd_final_project.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class OrganisationService {

    private final OrganisationRepo organisationRepo;
    private final PlacementRepo placementRepo;
    private final PlacementStudentRepo placementStudentRepo;
    private final StudentRepo studentRepo;
    private final AlumniOrganisationRepo alumniOrganisationRepo;
    private final PlacementMapper placementMapper;

    public OrganisationService(OrganisationRepo organisationRepo, PlacementRepo placementRepo,
                               PlacementStudentRepo placementStudentRepo, StudentRepo studentRepo,
                               AlumniOrganisationRepo alumniOrganisationRepo, PlacementMapper placementMapper) {
        this.organisationRepo = organisationRepo;
        this.placementRepo = placementRepo;
        this.placementStudentRepo = placementStudentRepo;
        this.studentRepo = studentRepo;
        this.alumniOrganisationRepo = alumniOrganisationRepo;
        this.placementMapper = placementMapper;
    }

    /**
     * "On selection of a certain organisation show all placement history along with Alumni presently working there."
     */
    public OrganisationDetailsResponse getOrganisationDetails(Long organisationId) {
        Organisation organisation = organisationRepo.findById(organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation", organisationId));

        List<Placement> drives = placementRepo.findByOrganisationId(organisationId);
        List<PlacementStudent> applications = placementStudentRepo.findHistoryByOrganisationId(organisationId);
        List<Student> selectedStudents = studentRepo.findPlacedInOrganisation(organisationId);

        // applicants and selections per placement drive
        Map<Long, Long> applicantsPerDrive = applications.stream()
                .collect(Collectors.groupingBy(ps -> ps.getPlacement().getId(), Collectors.counting()));
        Map<Long, Long> selectedPerDrive = selectedStudents.stream()
                .collect(Collectors.groupingBy(s -> s.getPlacement().getId(), Collectors.counting()));

        List<OrganisationDetailsResponse.Drive> driveResponses = drives.stream()
                .map(p -> placementMapper.toDrive(p,
                        applicantsPerDrive.getOrDefault(p.getId(), 0L),
                        selectedPerDrive.getOrDefault(p.getId(), 0L)))
                .toList();

        List<OrganisationDetailsResponse.HistoryEntry> history = applications.stream()
                .map(placementMapper::toHistoryEntry)
                .toList();

        List<OrganisationDetailsResponse.CurrentAlumnus> currentAlumni = alumniOrganisationRepo
                .findCurrentByOrganisationId(organisationId, LocalDate.now()).stream()
                .map(placementMapper::toCurrentAlumnus)
                .toList();

        return new OrganisationDetailsResponse(
                organisation.getId(),
                organisation.getName(),
                organisation.getAddress(),
                selectedStudents.size(),
                driveResponses,
                history,
                currentAlumni);
    }
}
