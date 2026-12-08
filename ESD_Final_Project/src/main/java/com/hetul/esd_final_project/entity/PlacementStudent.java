package com.hetul.esd_final_project.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

/** Association class: a student's application to a placement and its outcome. */
@Entity
@Table(name = "placement_student")
public class PlacementStudent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "placement_id", nullable = false)
    private Placement placement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "cv_application")
    private String cvApplication;

    @Column(name = "about")
    private String about;

    /** Accepted / Rejected / Pending */
    @Column(name = "acceptance", nullable = false, length = 20)
    private String acceptance;

    @Column(name = "comments")
    private String comments;

    @Column(name = "date")
    private LocalDate date;

    public PlacementStudent() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Placement getPlacement() {
        return placement;
    }

    public void setPlacement(Placement placement) {
        this.placement = placement;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public String getCvApplication() {
        return cvApplication;
    }

    public void setCvApplication(String cvApplication) {
        this.cvApplication = cvApplication;
    }

    public String getAbout() {
        return about;
    }

    public void setAbout(String about) {
        this.about = about;
    }

    public String getAcceptance() {
        return acceptance;
    }

    public void setAcceptance(String acceptance) {
        this.acceptance = acceptance;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
