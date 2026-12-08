-- =====================================================================
-- insert_placement_history.sql
-- Use case 8.7 : Placement History  -  sample data
--
-- Run AFTER create_placement_history.sql and alter_placement_history.sql
-- =====================================================================

-- ---------------------------------------------------------------------
-- Departments
-- ---------------------------------------------------------------------
INSERT INTO departments (department_id, name, capacity) VALUES
(1, 'Outreach',       10),
(2, 'Administration', 15),
(3, 'Accounts',       12),
(4, 'Academics',      40);

-- ---------------------------------------------------------------------
-- Employees
--   Password of every seeded employee = MT2026036 (stored as a BCrypt hash)
--
--   Employees 1 and 2 are the two separate Google accounts used for the demo
--   (Admin and Normal User). To use other Google accounts, change these e-mails
--   BEFORE running this script, or later with:
--     UPDATE employees SET email = '...' WHERE employee_id = 1;
--
--   employee 3 belongs to Accounts (not Outreach) -> login is refused (403).
-- ---------------------------------------------------------------------
INSERT INTO employees (employee_id, first_name, last_name, email, title, photograph_path, department, role, password) VALUES
(1, 'System', 'Administrator', 'hetulmehta20@gmail.com',    'ERP Administrator', NULL, 2, 'ADMIN', '$2a$10$ggj.ux1bua0yimLR./qBPeE0WCQlfpsKYMqeLqfiz/NrrjxWa7c7W'),
(2, 'Hetul',  'Mehta',         'hets0017@gmail.com',        'Placement Officer', NULL, 1, 'USER',  '$2a$10$ggj.ux1bua0yimLR./qBPeE0WCQlfpsKYMqeLqfiz/NrrjxWa7c7W'),
(3, 'Rakesh', 'Kumar',         'accounts.user@example.com', 'Accounts Officer',  NULL, 3, 'USER',  '$2a$10$ggj.ux1bua0yimLR./qBPeE0WCQlfpsKYMqeLqfiz/NrrjxWa7c7W');

-- ---------------------------------------------------------------------
-- Domains (program + batch)
-- ---------------------------------------------------------------------
INSERT INTO domains (domain_id, program, batch, capacity, qualification) VALUES
(1, 'M.Tech CSE',  '2019-2021', 120, 'B.Tech / B.E.'),
(2, 'iM.Tech CSE', '2017-2022', 150, '12th (PCM)'),
(3, 'M.Tech CSE',  '2021-2023', 120, 'B.Tech / B.E.'),
(4, 'M.Tech ECE',  '2021-2023',  60, 'B.Tech / B.E. (ECE)'),
(5, 'M.Tech CSE',  '2022-2024', 120, 'B.Tech / B.E.'),
(6, 'M.Tech ECE',  '2022-2024',  60, 'B.Tech / B.E. (ECE)'),
(7, 'M.Tech CSE',  '2023-2025', 120, 'B.Tech / B.E.'),
(8, 'iM.Tech CSE', '2020-2025', 150, '12th (PCM)');

-- ---------------------------------------------------------------------
-- Specialisation
-- ---------------------------------------------------------------------
INSERT INTO specialisation (specialisation_id, code, name, description, year, credits_required) VALUES
(1, 'AIML', 'Artificial Intelligence & Machine Learning', 'ML, deep learning and data-driven systems', 2, 24),
(2, 'SE',   'Software Engineering',                       'Design and construction of software systems', 2, 24),
(3, 'NC',   'Networking & Communication',                 'Computer networks and communication systems', 2, 22),
(4, 'VLSI', 'VLSI Systems',                               'Digital and analog chip design', 2, 26),
(5, 'DS',   'Data Science',                               'Statistics, big data and analytics', 2, 24),
(6, 'CSY',  'Cyber Security',                             'Security of systems and networks', 2, 22);

-- ---------------------------------------------------------------------
-- Organisations
--   11 Atlassian -> has alumni but never recruited on campus
--   12 Cisco     -> recruited on campus but selected nobody, no alumni
-- ---------------------------------------------------------------------
INSERT INTO organisations (id, name, address) VALUES
(1,  'Google',            'Bagmane Tech Park, Bengaluru'),
(2,  'Microsoft',         'Gachibowli, Hyderabad'),
(3,  'Amazon',            'Bellandur, Bengaluru'),
(4,  'Intel',             'Sarjapur Road, Bengaluru'),
(5,  'Qualcomm',          'HITEC City, Hyderabad'),
(6,  'Goldman Sachs',     'Embassy Golf Links, Bengaluru'),
(7,  'Flipkart',          'Embassy Tech Village, Bengaluru'),
(8,  'Infosys',           'Electronics City, Bengaluru'),
(9,  'NVIDIA',            'Baner, Pune'),
(10, 'Texas Instruments', 'Bagmane Tech Park, Bengaluru'),
(11, 'Atlassian',         'Koramangala, Bengaluru'),
(12, 'Cisco',             'Cessna Business Park, Bengaluru');

-- ---------------------------------------------------------------------
-- Placement (offers / drives).  ctc in LPA
-- ---------------------------------------------------------------------
INSERT INTO placement (id, organisation, profile, description, intake, minimum_grade, ctc) VALUES
(1,  3,  'SDE-1',                  'Campus drive 2020-21', 3, 7.50, 22.00),
(2,  8,  'Systems Engineer',       'Campus drive 2020-21', 5, 6.00,  8.00),
(3,  2,  'Software Engineer',      'Campus drive 2021-22', 3, 7.50, 26.00),
(4,  7,  'SDE-1',                  'Campus drive 2021-22', 3, 7.00, 24.00),
(5,  1,  'Software Engineer',      'Campus drive 2022-23', 3, 8.00, 32.00),
(6,  2,  'Software Engineer',      'Campus drive 2022-23', 3, 7.50, 28.50),
(7,  4,  'Design Engineer',        'Campus drive 2022-23', 2, 7.00, 18.00),
(8,  8,  'Systems Engineer',       'Campus drive 2022-23', 5, 6.00,  9.50),
(9,  1,  'Software Engineer',      'Campus drive 2023-24', 2, 8.00, 34.00),
(10, 3,  'SDE-1',                  'Campus drive 2023-24', 4, 7.50, 26.00),
(11, 5,  'Hardware Engineer',      'Campus drive 2023-24', 2, 7.00, 22.00),
(12, 6,  'Analyst',                'Campus drive 2023-24', 2, 8.00, 24.00),
(13, 2,  'Software Engineer',      'Campus drive 2024-25', 3, 7.50, 30.00),
(14, 9,  'ASIC Engineer',          'Campus drive 2024-25', 2, 7.50, 27.00),
(15, 7,  'SDE-1',                  'Campus drive 2024-25', 3, 7.00, 25.00),
(16, 10, 'Analog Design Engineer', 'Campus drive 2024-25', 2, 7.00, 20.00),
(17, 12, 'Network Engineer',       'Campus drive 2024-25', 2, 8.50, 21.00),
(18, 3,  'SDE-1',                  'Campus drive 2024-25', 3, 7.50, 28.00);

-- ---------------------------------------------------------------------
-- Students   (placement_id NULL => unplaced)
-- ---------------------------------------------------------------------
INSERT INTO students (student_id, roll_number, first_name, last_name, email, photograph_path, cgpa, total_credits, graduation_year, domain, specialisation, placement_id) VALUES
-- Graduated 2021  (M.Tech CSE 2019-2021)
(1,  'MT2019001',  'Arjun',     'Rao',       'arjun.rao@iiitb.example.org',       NULL, 8.45,  72, 2021, 1, 2, 1),
(2,  'MT2019014',  'Kavya',     'Menon',     'kavya.menon@iiitb.example.org',     NULL, 8.90,  72, 2021, 1, 1, 1),
(3,  'MT2019027',  'Rohit',     'Kulkarni',  'rohit.kulkarni@iiitb.example.org',  NULL, 7.20,  72, 2021, 1, 3, 2),
(4,  'MT2019033',  'Sneha',     'Iyer',      'sneha.iyer@iiitb.example.org',      NULL, 6.80,  70, 2021, 1, 2, NULL),
-- Graduated 2022  (iM.Tech CSE 2017-2022)
(5,  'IMT2017008', 'Aditya',    'Joshi',     'aditya.joshi@iiitb.example.org',    NULL, 8.70, 160, 2022, 2, 1, 3),
(6,  'IMT2017021', 'Meera',     'Pillai',    'meera.pillai@iiitb.example.org',    NULL, 8.10, 160, 2022, 2, 5, 4),
(7,  'IMT2017035', 'Varun',     'Shetty',    'varun.shetty@iiitb.example.org',    NULL, 7.60, 158, 2022, 2, 2, 4),
(8,  'IMT2017042', 'Ananya',    'Das',       'ananya.das@iiitb.example.org',      NULL, 6.50, 156, 2022, 2, 6, NULL),
-- Graduated 2023  (M.Tech CSE / ECE 2021-2023)
(9,  'MT2021005',  'Rahul',     'Verma',     'rahul.verma@iiitb.example.org',     NULL, 8.60,  72, 2023, 3, 1, 5),
(10, 'MT2021018',  'Pooja',     'Hegde',     'pooja.hegde@iiitb.example.org',     NULL, 8.20,  72, 2023, 3, 2, 6),
(11, 'MT2021026',  'Karthik',   'Reddy',     'karthik.reddy@iiitb.example.org',   NULL, 7.90,  72, 2023, 3, 5, 6),
(12, 'MT2021040',  'Divya',     'Sharma',    'divya.sharma@iiitb.example.org',    NULL, 6.40,  70, 2023, 3, 6, 8),
(13, 'MT2021052',  'Nikhil',    'Gupta',     'nikhil.gupta@iiitb.example.org',    NULL, 6.10,  68, 2023, 3, 2, NULL),
(14, 'MT2021063',  'Shreya',    'Patil',     'shreya.patil@iiitb.example.org',    NULL, 7.80,  72, 2023, 4, 4, 7),
(15, 'MT2021071',  'Manoj',     'Kumar',     'manoj.kumar@iiitb.example.org',     NULL, 6.90,  72, 2023, 4, 3, NULL),
-- Graduated 2024  (M.Tech CSE / ECE 2022-2024)
(16, 'MT2022003',  'Aishwarya', 'Bhat',      'aishwarya.bhat@iiitb.example.org',  NULL, 9.10,  72, 2024, 5, 1, 9),
(17, 'MT2022011',  'Siddharth', 'Jain',      'siddharth.jain@iiitb.example.org',  NULL, 8.30,  72, 2024, 5, 2, 10),
(18, 'MT2022024',  'Neha',      'Agarwal',   'neha.agarwal@iiitb.example.org',    NULL, 8.00,  72, 2024, 5, 5, 10),
(19, 'MT2022036',  'Vikram',    'Singh',     'vikram.singh@iiitb.example.org',    NULL, 8.40,  72, 2024, 5, 1, 12),
(20, 'MT2022048',  'Ritu',      'Saxena',    'ritu.saxena@iiitb.example.org',     NULL, 6.70,  70, 2024, 5, 6, NULL),
(21, 'MT2022055',  'Harish',    'Gowda',     'harish.gowda@iiitb.example.org',    NULL, 7.70,  72, 2024, 6, 4, 11),
(22, 'MT2022067',  'Lakshmi',   'Narayan',   'lakshmi.narayan@iiitb.example.org', NULL, 6.30,  68, 2024, 6, 3, NULL),
-- Graduated 2025  (M.Tech CSE 2023-2025 / iM.Tech CSE 2020-2025)
(23, 'MT2023002',  'Amit',      'Patel',     'amit.patel@iiitb.example.org',      NULL, 8.80,  72, 2025, 7, 1, 13),
(24, 'MT2023015',  'Sara',      'Thomas',    'sara.thomas@iiitb.example.org',     NULL, 8.50,  72, 2025, 7, 2, 15),
(25, 'MT2023029',  'Rohan',     'Das',       'rohan.das@iiitb.example.org',       NULL, 7.40,  72, 2025, 7, 5, 18),
(26, 'MT2023038',  'Tanvi',     'Kulkarni',  'tanvi.kulkarni@iiitb.example.org',  NULL, 8.10,  72, 2025, 7, 1, 14),
(27, 'MT2023044',  'Gaurav',    'Mishra',    'gaurav.mishra@iiitb.example.org',   NULL, 6.20,  66, 2025, 7, 3, NULL),
(28, 'IMT2020012', 'Ishaan',    'Malhotra',  'ishaan.malhotra@iiitb.example.org', NULL, 8.95, 160, 2025, 8, 1, 13),
(29, 'IMT2020027', 'Pallavi',   'Rao',       'pallavi.rao@iiitb.example.org',     NULL, 7.60, 160, 2025, 8, 4, 16),
(30, 'IMT2020039', 'Yash',      'Bansal',    'yash.bansal@iiitb.example.org',     NULL, 7.10, 158, 2025, 8, 2, NULL);

-- ---------------------------------------------------------------------
-- Placement_Student  (applications and their outcome)
-- ---------------------------------------------------------------------
INSERT INTO placement_student (id, placement_id, student_id, cv_application, about, acceptance, comments, date) VALUES
-- Accepted offers (match students.placement_id)
(1,  1,  1,  'cv/MT2019001.pdf',  'Backend developer',         'Accepted', 'Strong DSA round',         '2021-01-15'),
(2,  1,  2,  'cv/MT2019014.pdf',  'ML enthusiast',             'Accepted', 'Excellent ML depth',       '2021-01-15'),
(3,  2,  3,  'cv/MT2019027.pdf',  'Networking projects',       'Accepted', NULL,                       '2021-02-10'),
(4,  3,  5,  'cv/IMT2017008.pdf', 'Full stack developer',      'Accepted', 'Cleared all 4 rounds',     '2022-01-20'),
(5,  4,  6,  'cv/IMT2017021.pdf', 'Data analytics',            'Accepted', NULL,                       '2022-02-05'),
(6,  4,  7,  'cv/IMT2017035.pdf', 'Android + backend',         'Accepted', NULL,                       '2022-02-05'),
(7,  5,  9,  'cv/MT2021005.pdf',  'Distributed systems',       'Accepted', 'Top performer',            '2022-12-05'),
(8,  6,  10, 'cv/MT2021018.pdf',  'Cloud native apps',         'Accepted', NULL,                       '2022-12-10'),
(9,  6,  11, 'cv/MT2021026.pdf',  'Big data pipelines',        'Accepted', NULL,                       '2022-12-10'),
(10, 8,  12, 'cv/MT2021040.pdf',  'Security research',         'Accepted', NULL,                       '2023-01-18'),
(11, 7,  14, 'cv/MT2021063.pdf',  'RTL design',                'Accepted', 'Good Verilog skills',      '2023-01-05'),
(12, 9,  16, 'cv/MT2022003.pdf',  'NLP research',              'Accepted', 'Best interview of season', '2023-12-04'),
(13, 10, 17, 'cv/MT2022011.pdf',  'Microservices',             'Accepted', NULL,                       '2023-12-12'),
(14, 10, 18, 'cv/MT2022024.pdf',  'Analytics dashboards',      'Accepted', NULL,                       '2023-12-12'),
(15, 12, 19, 'cv/MT2022036.pdf',  'Quant + ML',                'Accepted', NULL,                       '2024-01-08'),
(16, 11, 21, 'cv/MT2022055.pdf',  'SoC verification',          'Accepted', NULL,                       '2024-01-15'),
(17, 13, 23, 'cv/MT2023002.pdf',  'Computer vision',           'Accepted', NULL,                       '2024-12-03'),
(18, 15, 24, 'cv/MT2023015.pdf',  'E-commerce backend',        'Accepted', NULL,                       '2024-12-10'),
(19, 18, 25, 'cv/MT2023029.pdf',  'Data engineering',          'Accepted', NULL,                       '2025-01-09'),
(20, 14, 26, 'cv/MT2023038.pdf',  'GPU computing',             'Accepted', NULL,                       '2024-12-16'),
(21, 13, 28, 'cv/IMT2020012.pdf', 'Reinforcement learning',    'Accepted', 'Pre-placement offer',      '2024-12-03'),
(22, 16, 29, 'cv/IMT2020027.pdf', 'Analog circuits',           'Accepted', NULL,                       '2025-01-20'),
-- Rejected applications
(23, 2,  4,  'cv/MT2019033.pdf',  'Web development',           'Rejected', 'Cleared aptitude only',    '2021-02-10'),
(24, 3,  8,  'cv/IMT2017042.pdf', 'Security tools',            'Rejected', NULL,                       '2022-01-20'),
(25, 5,  10, 'cv/MT2021018.pdf',  'Cloud native apps',         'Rejected', 'Reached final round',      '2022-12-05'),
(26, 5,  13, 'cv/MT2021052.pdf',  'Web apps',                  'Rejected', NULL,                       '2022-12-05'),
(27, 7,  15, 'cv/MT2021071.pdf',  'Embedded systems',          'Rejected', NULL,                       '2023-01-05'),
(28, 9,  19, 'cv/MT2022036.pdf',  'Quant + ML',                'Rejected', NULL,                       '2023-12-04'),
(29, 12, 20, 'cv/MT2022048.pdf',  'Security analytics',        'Rejected', NULL,                       '2024-01-08'),
(30, 11, 22, 'cv/MT2022067.pdf',  'Wireless communication',    'Rejected', NULL,                       '2024-01-15'),
(31, 13, 30, 'cv/IMT2020039.pdf', 'Backend systems',           'Rejected', NULL,                       '2024-12-03'),
(32, 14, 29, 'cv/IMT2020027.pdf', 'Analog circuits',           'Rejected', NULL,                       '2024-12-16'),
(33, 17, 27, 'cv/MT2023044.pdf',  'Network automation',        'Rejected', 'CGPA below cut-off',       '2024-12-20'),
(34, 17, 30, 'cv/IMT2020039.pdf', 'Backend systems',           'Rejected', NULL,                       '2024-12-20'),
(35, 17, 24, 'cv/MT2023015.pdf',  'E-commerce backend',        'Rejected', NULL,                       '2024-12-20');

-- ---------------------------------------------------------------------
-- Placement_Filter  (eligibility; NULL = any)
-- ---------------------------------------------------------------------
INSERT INTO placement_filter (id, placement_id, specialisation, domain) VALUES
(1,  5,  1,    3),
(2,  5,  2,    3),
(3,  7,  4,    4),
(4,  9,  1,    5),
(5,  11, 4,    6),
(6,  14, 1,    7),
(7,  14, 4,    8),
(8,  16, 4,    8),
(9,  17, 3,    NULL),
(10, 12, NULL, 5);

-- ---------------------------------------------------------------------
-- Alumni  (graduated students)
-- ---------------------------------------------------------------------
INSERT INTO alumni (id, email, contact_number, student_id) VALUES
(1,  'arjun.rao@alumni.example.org',      '+91-9845000101', 1),
(2,  'kavya.menon@alumni.example.org',    '+91-9845000102', 2),
(3,  'rohit.kulkarni@alumni.example.org', '+91-9845000103', 3),
(4,  'aditya.joshi@alumni.example.org',   '+91-9845000104', 5),
(5,  'meera.pillai@alumni.example.org',   '+91-9845000105', 6),
(6,  'varun.shetty@alumni.example.org',   '+91-9845000106', 7),
(7,  'rahul.verma@alumni.example.org',    '+91-9845000107', 9),
(8,  'pooja.hegde@alumni.example.org',    '+91-9845000108', 10),
(9,  'shreya.patil@alumni.example.org',   '+91-9845000109', 14),
(10, 'sneha.iyer@alumni.example.org',     '+91-9845000110', 4);

-- ---------------------------------------------------------------------
-- Alumni_Organisation  (leaving_date NULL => presently working there)
-- ---------------------------------------------------------------------
INSERT INTO alumni_organisation (id, organisation, alumni_id, position, joining_date, leaving_date) VALUES
(1,  3,  1,  'SDE-1',                 '2021-07-01', '2023-06-30'),
(2,  1,  1,  'Software Engineer II',  '2023-07-15', NULL),
(3,  3,  2,  'Applied Scientist',     '2021-07-01', NULL),
(4,  8,  3,  'Systems Engineer',      '2021-08-01', '2022-12-31'),
(5,  11, 3,  'Senior Engineer',       '2023-01-15', NULL),
(6,  2,  4,  'Software Engineer II',  '2022-07-01', NULL),
(7,  7,  5,  'Data Scientist',        '2022-07-01', '2024-03-31'),
(8,  1,  5,  'Senior Data Scientist', '2024-04-15', NULL),
(9,  7,  6,  'SDE-2',                 '2022-07-01', NULL),
(10, 1,  7,  'Software Engineer',     '2023-07-01', NULL),
(11, 2,  8,  'Software Engineer',     '2023-07-01', NULL),
(12, 4,  9,  'Design Engineer',       '2023-07-01', '2025-01-31'),
(13, 9,  9,  'ASIC Engineer',         '2025-02-15', NULL),
(14, 11, 10, 'Software Engineer',     '2021-09-01', NULL);
