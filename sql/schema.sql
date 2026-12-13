-- MySQL 8 schema. JPA creates these tables automatically on first deploy;
-- this script is for reference or for creating them by hand.
CREATE DATABASE IF NOT EXISTS unitreg CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'unitreg'@'localhost' IDENTIFIED BY 'change-me';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON unitreg.* TO 'unitreg'@'localhost';
USE unitreg;

CREATE TABLE IF NOT EXISTS students (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    reg_no        VARCHAR(20)  NOT NULL UNIQUE,
    full_name     VARCHAR(100) NOT NULL,
    password_hash VARCHAR(200) NOT NULL
);

CREATE TABLE IF NOT EXISTS units (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    code         VARCHAR(10)  NOT NULL,
    title        VARCHAR(120) NOT NULL,
    credit_hours INT          NOT NULL,
    semester     VARCHAR(15)  NOT NULL,
    UNIQUE (code, semester)
);

CREATE TABLE IF NOT EXISTS registrations (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id   BIGINT      NOT NULL,
    semester     VARCHAR(15) NOT NULL,
    confirmed_at DATETIME    NOT NULL,
    UNIQUE (student_id, semester),
    FOREIGN KEY (student_id) REFERENCES students (id)
);

CREATE TABLE IF NOT EXISTS registration_units (
    registration_id BIGINT NOT NULL,
    unit_id         BIGINT NOT NULL,
    PRIMARY KEY (registration_id, unit_id),
    FOREIGN KEY (registration_id) REFERENCES registrations (id),
    FOREIGN KEY (unit_id) REFERENCES units (id)
);

-- Evidence query for the report: a student's confirmed units.
-- SELECT s.reg_no, r.semester, u.code, u.title
-- FROM registrations r
-- JOIN students s ON s.id = r.student_id
-- JOIN registration_units ru ON ru.registration_id = r.id
-- JOIN units u ON u.id = ru.unit_id
-- ORDER BY s.reg_no, u.code;
