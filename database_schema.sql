-- ============================================================
--  Student Management System — Enhanced Database Schema v2.0
--  Run this entire script to set up or migrate the database.
--  Safe to run multiple times (uses IF NOT EXISTS / IF EXISTS).
-- ============================================================

CREATE DATABASE IF NOT EXISTS student_management_system;
USE student_management_system;

-- ------------------------------------------------------------
-- Table: admin
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS admin (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

-- ------------------------------------------------------------
-- Table: teachers  (enhanced)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS teachers (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(100) DEFAULT NULL,
    phone       VARCHAR(20)  DEFAULT NULL,
    subject     VARCHAR(100) DEFAULT NULL,
    qualification VARCHAR(150) DEFAULT NULL,
    profile_photo VARCHAR(255) DEFAULT NULL,
    assigned_class VARCHAR(50) DEFAULT NULL   -- primary / default class (kept for backward compat)
);

-- ------------------------------------------------------------
-- Table: teacher_class_mapping  (NEW — multi-class support)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS teacher_class_mapping (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    teacher_id INT NOT NULL,
    class_name VARCHAR(50) NOT NULL,
    FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE CASCADE,
    UNIQUE KEY uq_teacher_class (teacher_id, class_name)
);

-- ------------------------------------------------------------
-- Table: students  (enhanced)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS students (
    student_id      VARCHAR(20)  PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE,
    phone           VARCHAR(20)  NOT NULL,
    course          VARCHAR(100) NOT NULL,
    roll_number     VARCHAR(20)  DEFAULT NULL,
    gender          VARCHAR(10)  NOT NULL,
    dob             DATE         NOT NULL,
    address         TEXT         NOT NULL,
    parent_name     VARCHAR(100) DEFAULT NULL,
    contact_number  VARCHAR(20)  DEFAULT NULL,
    admission_date  DATE         DEFAULT NULL,
    profile_photo   VARCHAR(255) DEFAULT NULL,
    academic_status ENUM('Active','Inactive') NOT NULL DEFAULT 'Active',
    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- Table: attendance  (Leave status added)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS attendance (
    attendance_id   INT AUTO_INCREMENT PRIMARY KEY,
    student_id      VARCHAR(20)  NOT NULL,
    attendance_date DATE         NOT NULL,
    subject         VARCHAR(100) NOT NULL DEFAULT 'General',
    status          ENUM('Present','Absent','Leave') NOT NULL,
    marked_by       VARCHAR(100) DEFAULT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    UNIQUE KEY unique_attendance (student_id, attendance_date, subject)
);

-- Migrate existing ENUM if already created without Leave
ALTER TABLE attendance MODIFY COLUMN status ENUM('Present','Absent','Leave') NOT NULL;

-- ------------------------------------------------------------
-- Table: exams  (NEW)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS exams (
    exam_id     INT AUTO_INCREMENT PRIMARY KEY,
    exam_name   VARCHAR(150) NOT NULL,
    exam_type   ENUM('Unit Test','Mid-Term','Final','Assignment','Other') NOT NULL DEFAULT 'Unit Test',
    class_name  VARCHAR(50)  NOT NULL,
    exam_date   DATE         DEFAULT NULL,
    max_marks   DECIMAL(6,2) NOT NULL DEFAULT 100.00,
    created_by  VARCHAR(100) DEFAULT NULL,
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- Table: marks  (enhanced — linked to exams)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS marks (
    mark_id    INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20)  NOT NULL,
    exam_id    INT          DEFAULT NULL,
    subject    VARCHAR(100) NOT NULL,
    exam_type  ENUM('Unit Test','Mid-Term','Final','Assignment','Other') NOT NULL DEFAULT 'Unit Test',
    max_marks  DECIMAL(6,2) NOT NULL DEFAULT 100.00,
    marks      DECIMAL(6,2) NOT NULL,
    exam_date  DATE         DEFAULT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (exam_id)    REFERENCES exams(exam_id) ON DELETE SET NULL
);

-- Remove old unique constraint if exists (was unique per student+subject, now per student+subject+exam_type)
-- (Safe: will error silently if key doesn't exist, that's OK in separate run)

-- ------------------------------------------------------------
-- Table: student_fees  (enhanced)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS student_fees (
    student_id     VARCHAR(20)  PRIMARY KEY,
    total_fee      DECIMAL(10,2) NOT NULL DEFAULT 10000.00,
    due_date       DATE          DEFAULT NULL,
    academic_year  VARCHAR(20)   DEFAULT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- Table: fee_payments  (unchanged structure, add receipt_no)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS fee_payments (
    payment_id     INT AUTO_INCREMENT PRIMARY KEY,
    student_id     VARCHAR(20)   NOT NULL,
    amount_paid    DECIMAL(10,2) NOT NULL,
    payment_date   DATE          NOT NULL,
    payment_method VARCHAR(50)   NOT NULL,
    remarks        VARCHAR(255)  DEFAULT NULL,
    receipt_number VARCHAR(50)   DEFAULT NULL,
    recorded_by    VARCHAR(100)  DEFAULT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- Table: notifications  (NEW)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notifications (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    message     TEXT         NOT NULL,
    created_by  VARCHAR(100) DEFAULT NULL,
    is_active   TINYINT(1)   NOT NULL DEFAULT 1,
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- Table: audit_log  (NEW)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS audit_log (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_type   VARCHAR(20)  DEFAULT NULL,
    username    VARCHAR(100) DEFAULT NULL,
    action      VARCHAR(50)  NOT NULL,
    entity      VARCHAR(100) DEFAULT NULL,
    entity_id   VARCHAR(100) DEFAULT NULL,
    details     TEXT         DEFAULT NULL,
    log_time    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- Safe column additions for existing deployments
-- ------------------------------------------------------------
-- teachers table additions
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS email          VARCHAR(100) DEFAULT NULL;
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS phone          VARCHAR(20)  DEFAULT NULL;
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS subject        VARCHAR(100) DEFAULT NULL;
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS qualification  VARCHAR(150) DEFAULT NULL;
ALTER TABLE teachers ADD COLUMN IF NOT EXISTS profile_photo  VARCHAR(255) DEFAULT NULL;

-- students table additions
ALTER TABLE students ADD COLUMN IF NOT EXISTS roll_number     VARCHAR(20)  DEFAULT NULL;
ALTER TABLE students ADD COLUMN IF NOT EXISTS parent_name     VARCHAR(100) DEFAULT NULL;
ALTER TABLE students ADD COLUMN IF NOT EXISTS contact_number  VARCHAR(20)  DEFAULT NULL;
ALTER TABLE students ADD COLUMN IF NOT EXISTS admission_date  DATE         DEFAULT NULL;
ALTER TABLE students ADD COLUMN IF NOT EXISTS profile_photo   VARCHAR(255) DEFAULT NULL;
ALTER TABLE students ADD COLUMN IF NOT EXISTS academic_status ENUM('Active','Inactive') NOT NULL DEFAULT 'Active';

-- attendance additions
ALTER TABLE attendance ADD COLUMN IF NOT EXISTS marked_by VARCHAR(100) DEFAULT NULL;

-- marks additions
ALTER TABLE marks ADD COLUMN IF NOT EXISTS exam_id   INT          DEFAULT NULL;
ALTER TABLE marks ADD COLUMN IF NOT EXISTS exam_type ENUM('Unit Test','Mid-Term','Final','Assignment','Other') NOT NULL DEFAULT 'Unit Test';
ALTER TABLE marks ADD COLUMN IF NOT EXISTS max_marks DECIMAL(6,2) NOT NULL DEFAULT 100.00;
ALTER TABLE marks ADD COLUMN IF NOT EXISTS exam_date DATE         DEFAULT NULL;

-- student_fees additions
ALTER TABLE student_fees ADD COLUMN IF NOT EXISTS due_date      DATE        DEFAULT NULL;
ALTER TABLE student_fees ADD COLUMN IF NOT EXISTS academic_year VARCHAR(20) DEFAULT NULL;

-- fee_payments additions
ALTER TABLE fee_payments ADD COLUMN IF NOT EXISTS receipt_number VARCHAR(50)  DEFAULT NULL;
ALTER TABLE fee_payments ADD COLUMN IF NOT EXISTS recorded_by    VARCHAR(100) DEFAULT NULL;

-- ------------------------------------------------------------
-- Default admin user (password = 'admin123', SHA-256 hashed)
-- ------------------------------------------------------------
INSERT INTO admin (username, password)
VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9')
ON DUPLICATE KEY UPDATE username = username;
