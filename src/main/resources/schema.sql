-- ============================================================
-- Employee Attendance Management System - Database Schema
-- MySQL 8.0
-- ============================================================

CREATE DATABASE IF NOT EXISTS attendance_db;
USE attendance_db;

-- Departments
CREATE TABLE IF NOT EXISTS departments (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    manager_name VARCHAR(100),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Shifts
CREATE TABLE IF NOT EXISTS shifts (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    name          VARCHAR(50) NOT NULL UNIQUE,
    start_time    TIME NOT NULL,
    end_time      TIME NOT NULL,
    grace_period  INT DEFAULT 15,
    working_hours DOUBLE,
    is_active     BOOLEAN DEFAULT TRUE,
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- Users
CREATE TABLE IF NOT EXISTS users (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    employee_id         VARCHAR(20) UNIQUE,
    username            VARCHAR(50) NOT NULL UNIQUE,
    password            VARCHAR(255) NOT NULL,
    email               VARCHAR(100) NOT NULL UNIQUE,
    role                ENUM('EMPLOYEE','ADMIN','HR','PAYROLL_OFFICER') NOT NULL DEFAULT 'EMPLOYEE',
    status              ENUM('ACTIVE','INACTIVE','SUSPENDED') DEFAULT 'ACTIVE',
    email_verified      BOOLEAN DEFAULT FALSE,
    verification_token  VARCHAR(255),
    reset_token         VARCHAR(255),
    reset_token_expiry  DATETIME,
    created_at          DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Employees
CREATE TABLE IF NOT EXISTS employees (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id       BIGINT NOT NULL UNIQUE,
    department_id BIGINT,
    shift_id      BIGINT,
    first_name    VARCHAR(50) NOT NULL,
    last_name     VARCHAR(50) NOT NULL,
    designation   VARCHAR(100) NOT NULL,
    join_date     DATE NOT NULL,
    phone         VARCHAR(20),
    address       TEXT,
    profile_picture VARCHAR(255),
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (shift_id) REFERENCES shifts(id)
);

-- Leave Types
CREATE TABLE IF NOT EXISTS leave_types (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(50) NOT NULL UNIQUE,
    max_days        INT NOT NULL,
    carryover_days  INT DEFAULT 0,
    is_paid         BOOLEAN DEFAULT TRUE,
    description     VARCHAR(255)
);

-- Attendance
CREATE TABLE IF NOT EXISTS attendance (
    id                BIGINT PRIMARY KEY AUTO_INCREMENT,
    employee_id       BIGINT NOT NULL,
    date              DATE NOT NULL,
    check_in          TIME,
    check_out         TIME,
    status            ENUM('PRESENT','ABSENT','LATE','HALF_DAY','ON_LEAVE','HOLIDAY','WEEKEND','WORK_FROM_HOME') DEFAULT 'ABSENT',
    working_hours     DOUBLE,
    overtime_hours    DOUBLE DEFAULT 0,
    is_late           BOOLEAN DEFAULT FALSE,
    late_minutes      INT DEFAULT 0,
    is_early_departure BOOLEAN DEFAULT FALSE,
    remarks           VARCHAR(255),
    corrected_by      BIGINT,
    corrected_at      DATETIME,
    qr_checked_in     BOOLEAN DEFAULT FALSE,
    created_at        DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uq_emp_date (employee_id, date),
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);

-- Leaves
CREATE TABLE IF NOT EXISTS leaves (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    employee_id     BIGINT NOT NULL,
    leave_type_id   BIGINT NOT NULL,
    from_date       DATE NOT NULL,
    to_date         DATE NOT NULL,
    total_days      INT,
    reason          TEXT NOT NULL,
    status          ENUM('PENDING','APPROVED','REJECTED','CANCELLED') DEFAULT 'PENDING',
    approver_id     BIGINT,
    approver_remarks TEXT,
    approved_at     DATETIME,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(id),
    FOREIGN KEY (leave_type_id) REFERENCES leave_types(id),
    FOREIGN KEY (approver_id) REFERENCES users(id)
);

-- Overtime
CREATE TABLE IF NOT EXISTS overtime (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    employee_id     BIGINT NOT NULL,
    date            DATE NOT NULL,
    start_time      TIME,
    end_time        TIME,
    hours           DOUBLE,
    justification   TEXT NOT NULL,
    status          ENUM('PENDING','APPROVED','REJECTED') DEFAULT 'PENDING',
    approver_id     BIGINT,
    approver_remarks TEXT,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(id),
    FOREIGN KEY (approver_id) REFERENCES users(id)
);

-- Holidays
CREATE TABLE IF NOT EXISTS holidays (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    name         VARCHAR(100) NOT NULL,
    date         DATE NOT NULL UNIQUE,
    description  VARCHAR(255),
    is_recurring BOOLEAN DEFAULT FALSE
);

-- Indexes
CREATE INDEX idx_attendance_emp_date ON attendance(employee_id, date);
CREATE INDEX idx_attendance_date ON attendance(date);
CREATE INDEX idx_leaves_emp ON leaves(employee_id);
CREATE INDEX idx_leaves_status ON leaves(status);
CREATE INDEX idx_overtime_emp ON overtime(employee_id);
