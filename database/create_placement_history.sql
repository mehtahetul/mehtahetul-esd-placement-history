-- =====================================================================
-- create_placement_history.sql
-- Use case 8.7 : Placement History
--
-- Creates ONLY the tables needed for this use case, taken from the
-- Academic-ERP class diagram. Column names follow the class diagram.
--
-- Best practice followed:
--   * create_  script -> tables, primary keys, NOT NULL / UNIQUE only
--   * alter_   script -> foreign keys, check constraints, indexes and
--                        project-specific extra columns
--   * insert_  script -> sample data
--
-- Run order:  create_  ->  alter_  ->  insert_
-- Target DB:  MySQL 8.x  (database: placement_history)
-- =====================================================================

-- Drop in reverse dependency order so the script can be re-run safely
DROP TABLE IF EXISTS alumni_organisation;
DROP TABLE IF EXISTS alumni;
DROP TABLE IF EXISTS placement_filter;
DROP TABLE IF EXISTS placement_student;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS placement;
DROP TABLE IF EXISTS organisations;
DROP TABLE IF EXISTS specialisation;
DROP TABLE IF EXISTS domains;
DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;

-- ---------------------------------------------------------------------
-- Departments
-- ---------------------------------------------------------------------
CREATE TABLE departments (
    department_id   BIGINT          NOT NULL AUTO_INCREMENT,
    name            VARCHAR(100)    NOT NULL,
    capacity        INT,
    CONSTRAINT pk_departments PRIMARY KEY (department_id),
    CONSTRAINT uq_departments_name UNIQUE (name)
);

-- ---------------------------------------------------------------------
-- Employees  (users of the system)
-- ---------------------------------------------------------------------
CREATE TABLE employees (
    employee_id     BIGINT          NOT NULL AUTO_INCREMENT,
    first_name      VARCHAR(50)     NOT NULL,
    last_name       VARCHAR(50),
    email           VARCHAR(100)    NOT NULL,
    title           VARCHAR(100),
    photograph_path VARCHAR(255),
    department      BIGINT,
    CONSTRAINT pk_employees PRIMARY KEY (employee_id),
    CONSTRAINT uq_employees_email UNIQUE (email)
);

-- ---------------------------------------------------------------------
-- Domains  (program + batch, e.g. "M.Tech CSE 2023-2025")
-- ---------------------------------------------------------------------
CREATE TABLE domains (
    domain_id       BIGINT          NOT NULL AUTO_INCREMENT,
    program         VARCHAR(100)    NOT NULL,
    batch           VARCHAR(20)     NOT NULL,
    capacity        INT,
    qualification   VARCHAR(100),
    CONSTRAINT pk_domains PRIMARY KEY (domain_id)
);

-- ---------------------------------------------------------------------
-- Specialisation
-- ---------------------------------------------------------------------
CREATE TABLE specialisation (
    specialisation_id BIGINT        NOT NULL AUTO_INCREMENT,
    code              VARCHAR(20)   NOT NULL,
    name              VARCHAR(100)  NOT NULL,
    description       VARCHAR(255),
    year              INT,
    credits_required  INT,
    CONSTRAINT pk_specialisation PRIMARY KEY (specialisation_id),
    CONSTRAINT uq_specialisation_code UNIQUE (code)
);

-- ---------------------------------------------------------------------
-- Organisations  (companies)
-- ---------------------------------------------------------------------
CREATE TABLE organisations (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    name            VARCHAR(100)    NOT NULL,
    address         VARCHAR(255),
    CONSTRAINT pk_organisations PRIMARY KEY (id),
    CONSTRAINT uq_organisations_name UNIQUE (name)
);

-- ---------------------------------------------------------------------
-- Placement  (a placement offer / drive by an organisation)
-- ---------------------------------------------------------------------
CREATE TABLE placement (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    organisation    BIGINT          NOT NULL,
    profile         VARCHAR(100)    NOT NULL,
    description     VARCHAR(255),
    intake          INT,
    minimum_grade   DECIMAL(4,2),
    CONSTRAINT pk_placement PRIMARY KEY (id)
);

-- ---------------------------------------------------------------------
-- Students
--   placement_id = the placement the student finally accepted
--                  (NULL  => student is unplaced)
-- ---------------------------------------------------------------------
CREATE TABLE students (
    student_id      BIGINT          NOT NULL AUTO_INCREMENT,
    roll_number     VARCHAR(20)     NOT NULL,
    first_name      VARCHAR(50)     NOT NULL,
    last_name       VARCHAR(50),
    email           VARCHAR(100)    NOT NULL,
    photograph_path VARCHAR(255),
    cgpa            DECIMAL(4,2),
    total_credits   INT,
    graduation_year INT,
    domain          BIGINT,
    specialisation  BIGINT,
    placement_id    BIGINT,
    CONSTRAINT pk_students PRIMARY KEY (student_id),
    CONSTRAINT uq_students_roll_number UNIQUE (roll_number),
    CONSTRAINT uq_students_email UNIQUE (email)
);

-- ---------------------------------------------------------------------
-- Placement_Student  (association class: a student's application
--                     to a placement and its outcome)
-- ---------------------------------------------------------------------
CREATE TABLE placement_student (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    placement_id    BIGINT          NOT NULL,
    student_id      BIGINT          NOT NULL,
    cv_application  VARCHAR(255),
    about           VARCHAR(255),
    acceptance      VARCHAR(20)     NOT NULL,
    comments        VARCHAR(255),
    date            DATE,
    CONSTRAINT pk_placement_student PRIMARY KEY (id),
    CONSTRAINT uq_placement_student UNIQUE (placement_id, student_id)
);

-- ---------------------------------------------------------------------
-- Placement_Filter  (eligibility of a placement by
--                    specialisation and/or domain)
-- ---------------------------------------------------------------------
CREATE TABLE placement_filter (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    placement_id    BIGINT          NOT NULL,
    specialisation  BIGINT,
    domain          BIGINT,
    CONSTRAINT pk_placement_filter PRIMARY KEY (id)
);

-- ---------------------------------------------------------------------
-- Alumni  (a student who has graduated)
-- ---------------------------------------------------------------------
CREATE TABLE alumni (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    email           VARCHAR(100)    NOT NULL,
    contact_number  VARCHAR(20),
    student_id      BIGINT          NOT NULL,
    CONSTRAINT pk_alumni PRIMARY KEY (id),
    CONSTRAINT uq_alumni_student UNIQUE (student_id)
);

-- ---------------------------------------------------------------------
-- Alumni_Organisation  (employment history of an alumnus)
--   leaving_date = NULL  => alumnus is presently working there
-- ---------------------------------------------------------------------
CREATE TABLE alumni_organisation (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    organisation    BIGINT          NOT NULL,
    alumni_id       BIGINT          NOT NULL,
    position        VARCHAR(100),
    joining_date    DATE            NOT NULL,
    leaving_date    DATE,
    CONSTRAINT pk_alumni_organisation PRIMARY KEY (id)
);
