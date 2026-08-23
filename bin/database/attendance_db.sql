CREATE DATABASE IF NOT EXISTS attendance_db;

USE attendance_db;

-- =========================
-- STUDENTS TABLE
-- =========================

CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    roll_no VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(100) NOT NULL
);

-- =========================
-- ATTENDANCE TABLE
-- =========================

CREATE TABLE IF NOT EXISTS attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,

    FOREIGN KEY (student_id)
        REFERENCES students(id)
        ON DELETE CASCADE,

    UNIQUE (student_id, attendance_date)
);

-- =========================
-- CHECK TABLES
-- =========================

SHOW TABLES;