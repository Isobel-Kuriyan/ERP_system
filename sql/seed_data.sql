-- This script inserts the sample data for testing.
-- Disable safe update mode for this session
SET SQL_SAFE_UPDATES = 0;

-- *** IMPORTANT ***
-- You MUST run PasswordHasher.java FIRST and paste the generated hashes
-- into the placeholders below.
-- NOTE: Hashes must NOT have square brackets [] around them.

-- 1. Populate the Auth DB
USE university_auth_db;

-- Clear existing data first
DELETE FROM users_auth;

-- Insert user authentication data
-- BRACKETS REMOVED below:
INSERT INTO users_auth (user_id, username, password_hash, role) VALUES
(1, 'admin1', '$2a$12$4E8cv0mOSNlBbkXWGHbYLuG7gpba239JSIe4EHLR6Oh//5UqQnxzi', 'Admin'),
(2, 'inst1', '$2a$12$eyaeC.osW03L/9gdYqHnL.le6uB4pUGd4BaxpynbTIYHc31poFjxO', 'Instructor'),
(3, 'stu1', '$2a$12$uyngJXTEv5FmhZykO05RRuT8sDQ2JHeIB/UeisP2hH8sJsqPk1jli', 'Student'),
(4, 'stu2', '$2a$12$tAtNZ.G9/GiLU8tpUVVf1.oiOplo1o6cv4uNjCc/kGunN8U7k5nJG', 'Student');

-- 2. Populate the ERP DB
USE university_erp_db;

-- Clear existing data first (in reverse order due to foreign keys)
DELETE FROM grades;
DELETE FROM enrollments;
DELETE FROM sections;
DELETE FROM courses;
DELETE FROM students;
DELETE FROM instructors;
DELETE FROM settings;

-- Create corresponding profiles for the users
-- Note: The user_id must match the IDs from the auth_db
INSERT INTO instructors (instructor_id, user_id, department, title) VALUES
(1, 2, 'Computer Science', 'Professor'); -- This is inst1

INSERT INTO students (student_id, user_id, roll_no, program, year) VALUES
(1, 3, '2025001', 'B.Tech Computer Science', 2), -- This is stu1
(2, 4, '2025002', 'B.Tech Electronics', 2); -- This is stu2

-- Create sample courses
INSERT INTO courses (course_id, course_code, title, credits) VALUES
(1, 'CS101', 'Introduction to Programming', 4),
(2, 'CS201', 'Data Structures', 4),
(3, 'EC200', 'Basic Electronics', 3);

-- Create sample sections
INSERT INTO sections (section_id, course_id, instructor_id, day_time, room, capacity, semester, year) VALUES
(1, 1, 1, 'Mon/Wed 10:00-11:30', 'A-101', 50, 'Fall 2025', 2025), -- CS101 taught by inst1
(2, 2, 1, 'Tue/Thu 14:00-15:30', 'A-102', 40, 'Fall 2025', 2025), -- CS201 taught by inst1
(3, 3, NULL, 'Mon/Wed 10:00-11:30', 'B-205', 50, 'Fall 2025', 2025); -- EC200, unassigned

-- Enroll stu1 in a section
INSERT INTO enrollments (enrollment_id, student_id, section_id) VALUES
(1, 1, 1);

-- Set the initial maintenance mode
INSERT INTO settings (`key`, value) VALUES
('maintenance_on', 'false');

-- Re-enable safe update mode (optional)
SET SQL_SAFE_UPDATES = 1;
```