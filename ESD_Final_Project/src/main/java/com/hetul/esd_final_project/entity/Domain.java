package com.hetul.esd_final_project.entity;

import jakarta.persistence.*;

/** A program + batch, e.g. "M.Tech CSE (2023-2025)". Table: domains. */
@Entity
@Table(name = "domains")
public class Domain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "domain_id")
    private Long id;

    @Column(name = "program", nullable = false, length = 100)
    private String program;

    @Column(name = "batch", nullable = false, length = 20)
    private String batch;

    @Column(name = "capacity")
    private Integer capacity;

    @Column(name = "qualification", length = 100)
    private String qualification;

    public Domain() {
    }

    /** Label shown in the UI, e.g. "M.Tech CSE (2023-2025)". */
    public String getDisplayName() {
        return program + " (" + batch + ")";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public String getBatch() {
        return batch;
    }

    public void setBatch(String batch) {
        this.batch = batch;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }
}
