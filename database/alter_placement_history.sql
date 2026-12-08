-- =====================================================================
-- alter_placement_history.sql
-- Use case 8.7 : Placement History
--
-- Run AFTER create_placement_history.sql and BEFORE insert_placement_history.sql
--
--   Part A : Project-specific columns (not in the class diagram)
--   Part B : Foreign keys (relationships of the class diagram)
--   Part C : Check constraints
--   Part D : Indexes for the filter / search queries
-- =====================================================================

-- ---------------------------------------------------------------------
-- Part A : extra columns needed by this use case
-- ---------------------------------------------------------------------

-- RBAC: every employee is either an ADMIN or a normal USER
ALTER TABLE employees ADD COLUMN role VARCHAR(10) DEFAULT 'USER' NOT NULL;

-- Optional BCrypt password hash (for email + password login).
-- Google OAuth users do not need a password.
ALTER TABLE employees ADD COLUMN password VARCHAR(100);

-- Package offered by a placement, in LPA (lakhs per annum)
ALTER TABLE placement ADD COLUMN ctc DECIMAL(6,2);

-- ---------------------------------------------------------------------
-- Part B : foreign keys
-- ---------------------------------------------------------------------

-- Employees  * ---- 0..1  Departments
ALTER TABLE employees
    ADD CONSTRAINT fk_employees_department
    FOREIGN KEY (department) REFERENCES departments (department_id)
    ON DELETE SET NULL;

-- Placement  * ---- 1  Organisations
ALTER TABLE placement
    ADD CONSTRAINT fk_placement_organisation
    FOREIGN KEY (organisation) REFERENCES organisations (id);

-- Students  * ---- 1  Domains
ALTER TABLE students
    ADD CONSTRAINT fk_students_domain
    FOREIGN KEY (domain) REFERENCES domains (domain_id);

-- Students  * ---- 0..1  Specialisation
ALTER TABLE students
    ADD CONSTRAINT fk_students_specialisation
    FOREIGN KEY (specialisation) REFERENCES specialisation (specialisation_id);

-- Students  * ---- 0..1  Placement   (accepted placement)
ALTER TABLE students
    ADD CONSTRAINT fk_students_placement
    FOREIGN KEY (placement_id) REFERENCES placement (id)
    ON DELETE SET NULL;

-- Placement_Student  * ---- 1  Placement
ALTER TABLE placement_student
    ADD CONSTRAINT fk_placement_student_placement
    FOREIGN KEY (placement_id) REFERENCES placement (id)
    ON DELETE CASCADE;

-- Placement_Student  * ---- 1  Students
ALTER TABLE placement_student
    ADD CONSTRAINT fk_placement_student_student
    FOREIGN KEY (student_id) REFERENCES students (student_id)
    ON DELETE CASCADE;

-- Placement_Filter  * ---- 1  Placement
ALTER TABLE placement_filter
    ADD CONSTRAINT fk_placement_filter_placement
    FOREIGN KEY (placement_id) REFERENCES placement (id)
    ON DELETE CASCADE;

-- Placement_Filter  * ---- 0..1  Specialisation
ALTER TABLE placement_filter
    ADD CONSTRAINT fk_placement_filter_specialisation
    FOREIGN KEY (specialisation) REFERENCES specialisation (specialisation_id);

-- Placement_Filter  * ---- 0..1  Domains
ALTER TABLE placement_filter
    ADD CONSTRAINT fk_placement_filter_domain
    FOREIGN KEY (domain) REFERENCES domains (domain_id);

-- Alumni  0..1 ---- 1  Students
ALTER TABLE alumni
    ADD CONSTRAINT fk_alumni_student
    FOREIGN KEY (student_id) REFERENCES students (student_id)
    ON DELETE CASCADE;

-- Alumni_Organisation  * ---- 1  Organisations
ALTER TABLE alumni_organisation
    ADD CONSTRAINT fk_alumni_organisation_organisation
    FOREIGN KEY (organisation) REFERENCES organisations (id);

-- Alumni_Organisation  * ---- 1  Alumni
ALTER TABLE alumni_organisation
    ADD CONSTRAINT fk_alumni_organisation_alumni
    FOREIGN KEY (alumni_id) REFERENCES alumni (id)
    ON DELETE CASCADE;

-- ---------------------------------------------------------------------
-- Part C : check constraints  (enforced by MySQL 8.0.16+)
-- ---------------------------------------------------------------------
ALTER TABLE employees
    ADD CONSTRAINT chk_employees_role CHECK (role IN ('ADMIN', 'USER'));

ALTER TABLE students
    ADD CONSTRAINT chk_students_cgpa CHECK (cgpa BETWEEN 0 AND 10);

ALTER TABLE placement
    ADD CONSTRAINT chk_placement_minimum_grade CHECK (minimum_grade BETWEEN 0 AND 10);

ALTER TABLE placement
    ADD CONSTRAINT chk_placement_ctc CHECK (ctc >= 0);

ALTER TABLE placement_student
    ADD CONSTRAINT chk_placement_student_acceptance
    CHECK (acceptance IN ('Accepted', 'Rejected', 'Pending'));

ALTER TABLE alumni_organisation
    ADD CONSTRAINT chk_alumni_organisation_dates
    CHECK (leaving_date IS NULL OR leaving_date >= joining_date);

-- ---------------------------------------------------------------------
-- Part D : indexes used by the Placement History filters
-- ---------------------------------------------------------------------
CREATE INDEX idx_students_graduation_year ON students (graduation_year);
CREATE INDEX idx_students_name ON students (first_name, last_name);
CREATE INDEX idx_alumni_organisation_leaving ON alumni_organisation (organisation, leaving_date);
