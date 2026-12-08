package com.hetul.esd_final_project.service;

import com.hetul.esd_final_project.dto.FilterOptionsResponse;
import com.hetul.esd_final_project.dto.FilterOptionsResponse.Option;
import com.hetul.esd_final_project.dto.PlacementHistoryResponse;
import com.hetul.esd_final_project.exception.BadRequestException;
import com.hetul.esd_final_project.exception.ResourceNotFoundException;
import com.hetul.esd_final_project.mapper.PlacementMapper;
import com.hetul.esd_final_project.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class PlacementHistoryService {

    public static final List<String> STATUSES = List.of("ALL", "PLACED", "UNPLACED");
    private static final Set<String> VALID_STATUSES = Set.copyOf(STATUSES);
    private static final int MIN_YEAR = 1990;
    private static final int MAX_YEAR = 2100;
    private static final int MAX_SEARCH_LENGTH = 100;

    private final StudentRepo studentRepo;
    private final OrganisationRepo organisationRepo;
    private final DomainRepo domainRepo;
    private final SpecialisationRepo specialisationRepo;
    private final PlacementMapper placementMapper;

    public PlacementHistoryService(StudentRepo studentRepo, OrganisationRepo organisationRepo, DomainRepo domainRepo,
                                   SpecialisationRepo specialisationRepo, PlacementMapper placementMapper) {
        this.studentRepo = studentRepo;
        this.organisationRepo = organisationRepo;
        this.domainRepo = domainRepo;
        this.specialisationRepo = specialisationRepo;
        this.placementMapper = placementMapper;
    }

    /**
     * Placement history of all students, filtered by any combination of
     * organisation, graduation year, domain, specialisation, placement status and a name/roll search.
     * An empty result is NOT an error (returns []).
     */
    public List<PlacementHistoryResponse> getPlacementHistory(Long organisationId, Integer year, Long domainId,
                                                              Long specialisationId, String status, String search) {
        String normalizedStatus = normalizeStatus(status);
        String normalizedSearch = normalizeSearch(search);

        if (year != null && (year < MIN_YEAR || year > MAX_YEAR)) {
            throw new BadRequestException("Year must be between " + MIN_YEAR + " and " + MAX_YEAR);
        }
        if (organisationId != null && !organisationRepo.existsById(organisationId)) {
            throw new ResourceNotFoundException("Organisation", organisationId);
        }
        if (domainId != null && !domainRepo.existsById(domainId)) {
            throw new ResourceNotFoundException("Domain", domainId);
        }
        if (specialisationId != null && !specialisationRepo.existsById(specialisationId)) {
            throw new ResourceNotFoundException("Specialisation", specialisationId);
        }

        return studentRepo.searchPlacementHistory(organisationId, year, domainId, specialisationId,
                        normalizedStatus, normalizedSearch)
                .stream()
                .map(placementMapper::toHistoryResponse)
                .toList();
    }

    /** Values for the filter drop-downs. */
    public FilterOptionsResponse getFilterOptions() {
        List<Option> organisations = organisationRepo.findAllByOrderByNameAsc().stream()
                .map(o -> new Option(o.getId(), o.getName()))
                .toList();
        List<Option> domains = domainRepo.findAllByOrderByProgramAscBatchAsc().stream()
                .map(d -> new Option(d.getId(), d.getDisplayName()))
                .toList();
        List<Option> specialisations = specialisationRepo.findAllByOrderByNameAsc().stream()
                .map(s -> new Option(s.getId(), s.getName()))
                .toList();
        List<Integer> years = studentRepo.findDistinctGraduationYears();

        return new FilterOptionsResponse(organisations, years, domains, specialisations, STATUSES);
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return "ALL";
        }
        String upper = status.trim().toUpperCase(Locale.ROOT);
        if (!VALID_STATUSES.contains(upper)) {
            throw new BadRequestException("Invalid status '" + status + "'. Allowed values: " + String.join(", ", STATUSES));
        }
        return upper;
    }

    private String normalizeSearch(String search) {
        if (search == null) {
            return "";
        }
        String trimmed = search.trim().toLowerCase(Locale.ROOT);
        if (trimmed.length() > MAX_SEARCH_LENGTH) {
            throw new BadRequestException("Search text must be at most " + MAX_SEARCH_LENGTH + " characters");
        }
        return trimmed;
    }
}
