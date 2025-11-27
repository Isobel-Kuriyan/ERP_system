-- 1. Select the correct database
USE university_erp_db;

-- 2. Disable foreign key checks to allow a complete wipe
SET FOREIGN_KEY_CHECKS = 0;

-- 3. Delete data in order of dependency (Dependent -> Core)

-- --- User-Specific Metadata ---
-- These tables must be cleared so the system doesn't find student/instructor details
TRUNCATE TABLE grades;
TRUNCATE TABLE enrollments;

TRUNCATE TABLE students;
TRUNCATE TABLE instructors;

-- --- Core System Data ---
TRUNCATE TABLE course_components;
TRUNCATE TABLE sections;
TRUNCATE TABLE courses;

-- --- User Accounts (Keeping only 'admin' accounts) ---
-- If you want to delete ALL non-admin accounts:
DELETE FROM user WHERE role != 'admin';

-- If you want to delete ALL accounts, including admins (USE WITH CAUTION):
-- TRUNCATE TABLE user; 

-- 4. Re-enable foreign key checks (Mandatory)
SET FOREIGN_KEY_CHECKS = 1;

-- Run this script, and then attempt to log in as a student or instructor.
-- The login should fail because their account is now deleted from the 'user' table,
-- and their profiles are gone from 'students'/'instructors' tables.