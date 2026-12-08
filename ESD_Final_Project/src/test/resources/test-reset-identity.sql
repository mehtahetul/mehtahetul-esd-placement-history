-- H2 does not move AUTO_INCREMENT past explicitly inserted ids (MySQL does), so do it here for tests only.
ALTER TABLE employees ALTER COLUMN employee_id RESTART WITH 100;
