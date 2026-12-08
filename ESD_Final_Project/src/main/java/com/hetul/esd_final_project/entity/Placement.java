package com.hetul.esd_final_project.entity;

import jakarta.persistence.*;

/** A placement offer / drive by an organisation. Table: placement. */
@Entity
@Table(name = "placement")
public class Placement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organisation", nullable = false)
    private Organisation organisation;

    @Column(name = "profile", nullable = false, length = 100)
    private String profile;

    @Column(name = "description")
    private String description;

    @Column(name = "intake")
    private Integer intake;

    @Column(name = "minimum_grade")
    private Double minimumGrade;

    /** Added by alter_placement_history.sql - package in LPA. */
    @Column(name = "ctc")
    private Double ctc;

    public Placement() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Organisation getOrganisation() {
        return organisation;
    }

    public void setOrganisation(Organisation organisation) {
        this.organisation = organisation;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getIntake() {
        return intake;
    }

    public void setIntake(Integer intake) {
        this.intake = intake;
    }

    public Double getMinimumGrade() {
        return minimumGrade;
    }

    public void setMinimumGrade(Double minimumGrade) {
        this.minimumGrade = minimumGrade;
    }

    public Double getCtc() {
        return ctc;
    }

    public void setCtc(Double ctc) {
        this.ctc = ctc;
    }
}
