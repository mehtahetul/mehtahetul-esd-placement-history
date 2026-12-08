package com.hetul.esd_final_project.mapper;

import com.hetul.esd_final_project.dto.OrganisationDetailsResponse;
import com.hetul.esd_final_project.dto.PlacementHistoryResponse;
import com.hetul.esd_final_project.entity.*;
import org.springframework.stereotype.Component;

/** Converts placement-related entities into the DTOs sent to the frontend. */
@Component
public class PlacementMapper {

    public PlacementHistoryResponse toHistoryResponse(Student s) {
        Placement p = s.getPlacement();
        Organisation o = p == null ? null : p.getOrganisation();
        Domain d = s.getDomain();
        Specialisation sp = s.getSpecialisation();

        return new PlacementHistoryResponse(
                s.getId(),
                s.getRollNumber(),
                s.getFullName(),
                s.getEmail(),
                s.getCgpa(),
                s.getGraduationYear(),
                d == null ? null : d.getId(),
                d == null ? null : d.getDisplayName(),
                sp == null ? null : sp.getName(),
                s.isPlaced() ? "PLACED" : "UNPLACED",
                o == null ? null : o.getId(),
                o == null ? null : o.getName(),
                p == null ? null : p.getProfile(),
                p == null ? null : p.getCtc()
        );
    }

    public OrganisationDetailsResponse.Drive toDrive(Placement p, long applicants, long selected) {
        return new OrganisationDetailsResponse.Drive(
                p.getId(), p.getProfile(), p.getDescription(), p.getIntake(),
                p.getMinimumGrade(), p.getCtc(), applicants, selected);
    }

    public OrganisationDetailsResponse.HistoryEntry toHistoryEntry(PlacementStudent ps) {
        Student s = ps.getStudent();
        Placement p = ps.getPlacement();
        return new OrganisationDetailsResponse.HistoryEntry(
                ps.getId(),
                s.getRollNumber(),
                s.getFullName(),
                s.getDomain() == null ? null : s.getDomain().getDisplayName(),
                s.getGraduationYear(),
                p.getProfile(),
                p.getCtc(),
                ps.getAcceptance(),
                ps.getDate(),
                ps.getComments());
    }

    public OrganisationDetailsResponse.CurrentAlumnus toCurrentAlumnus(AlumniOrganisation ao) {
        Alumni a = ao.getAlumni();
        Student s = a.getStudent();
        return new OrganisationDetailsResponse.CurrentAlumnus(
                a.getId(),
                s.getFullName(),
                s.getRollNumber(),
                s.getGraduationYear(),
                s.getDomain() == null ? null : s.getDomain().getDisplayName(),
                ao.getPosition(),
                ao.getJoiningDate(),
                a.getEmail(),
                a.getContactNumber());
    }
}
