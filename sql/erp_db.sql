-- This script creates the main ERP database (DB 2)
-- It stores ALL application data except passwords.

-- Create the database
CREATE DATABASE IF NOT EXISTS university_erp_db;
USE university_erp_db;

-- Table for student profiles
CREATE TABLE IF NOT EXISTS students (
student_id INT NOT NULL AUTO_INCREMENT,
user_id INT NOT NULL,
roll_no VARCHAR(20) NOT NULL,
program VARCHAR(100) NOT NULL,
year INT NOT NULL,
PRIMARY KEY (student_id),
UNIQUE KEY roll_no_UNIQUE (roll_no),
UNIQUE KEY user_id_UNIQUE (user_id)
) ENGINE=InnoDB;

-- Table for instructor profiles
CREATE TABLE IF NOT EXISTS instructors (
instructor_id INT NOT NULL AUTO_INCREMENT,
user_id INT NOT NULL,
department VARCHAR(100) NOT NULL,
title VARCHAR(50),
PRIMARY KEY (instructor_id),
UNIQUE KEY user_id_UNIQUE (user_id)
) ENGINE=InnoDB;

-- Table for courses (the "catalog")
CREATE TABLE IF NOT EXISTS courses (
course_id INT NOT NULL AUTO_INCREMENT,
course_code VARCHAR(20) NOT NULL,
title VARCHAR(150) NOT NULL,
credits INT NOT NULL,
PRIMARY KEY (course_id),
UNIQUE KEY course_code_UNIQUE (course_code)
) ENGINE=InnoDB;

-- Table for specific sections of a course
CREATE TABLE IF NOT EXISTS sections (
section_id INT NOT NULL AUTO_INCREMENT,
course_id INT NOT NULL,
instructor_id INT NULL,
day_time VARCHAR(50) NOT NULL,
room VARCHAR(20) NOT NULL,
capacity INT NOT NULL,
semester VARCHAR(20) NOT NULL,
year INT NOT NULL,
PRIMARY KEY (section_id),
KEY fk_sections_course_idx (course_id),
KEY fk_sections_instructor_idx (instructor_id),
CONSTRAINT fk_sections_course FOREIGN KEY (course_id) REFERENCES courses (course_id),
CONSTRAINT fk_sections_instructor FOREIGN KEY (instructor_id) REFERENCES instructors (instructor_id)
) ENGINE=InnoDB;

-- Table for linking students to sections
CREATE TABLE IF NOT EXISTS enrollments (
enrollment_id INT NOT NULL AUTO_INCREMENT,
student_id INT NOT NULL,
section_id INT NOT NULL,
status VARCHAR(20) DEFAULT 'ENROLLED',
PRIMARY KEY (enrollment_id),
UNIQUE KEY student_section_UNIQUE (student_id, section_id),
KEY fk_enrollments_student_idx (student_id),
KEY fk_enrollments_section_idx (section_id),
CONSTRAINT fk_enrollments_student FOREIGN KEY (student_id) REFERENCES students (student_id),
CONSTRAINT fk_enrollments_section FOREIGN KEY (section_id) REFERENCES sections (section_id)
) ENGINE=InnoDB;

-- Table for grades
CREATE TABLE IF NOT EXISTS grades (
grade_id INT NOT NULL AUTO_INCREMENT,
enrollment_id INT NOT NULL,
component VARCHAR(50) NOT NULL,
score DECIMAL(5,2) NULL,
final_grade VARCHAR(5) NULL,
PRIMARY KEY (grade_id),
KEY fk_grades_enrollment_idx (enrollment_id),
CONSTRAINT fk_grades_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollments (enrollment_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `course_components` (
  `component_id` INT NOT NULL AUTO_INCREMENT,
  `section_id` INT NOT NULL,
  `name` VARCHAR(50) NOT NULL,
  `weight` INT NOT NULL, -- Percentage (e.g., 20 for 20%)
  PRIMARY KEY (`component_id`),
  CONSTRAINT `fk_components_section` FOREIGN KEY (`section_id`) 
  REFERENCES `sections` (`section_id`) ON DELETE CASCADE
) ENGINE=InnoDB;
-- Table for application settings
-- *** THIS IS THE (TRULY) CORRECTED TABLE ***
-- key is now correctly wrapped in backticks
CREATE TABLE IF NOT EXISTS settings (
    setting_id INT NOT NULL AUTO_INCREMENT,
    `key` VARCHAR(50) NOT NULL,
    value VARCHAR(100) NOT NULL,
    PRIMARY KEY (setting_id),
    UNIQUE KEY key_UNIQUE (`key`)
) ENGINE=InnoDB;