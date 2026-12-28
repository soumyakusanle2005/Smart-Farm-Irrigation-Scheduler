-- ============================================================================
-- SMART FARM IRRIGATION SCHEDULER - MySQL 8.0 Database Schema
-- Execute this script in MySQL Workbench or MySQL CLI.
-- Note: Does not drop existing databases or tables.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS smart_farm_irrigation
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smart_farm_irrigation;

-- ----------------------------------------------------------------------------
-- Table 1: users
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id INT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    mobile_number VARCHAR(20) NOT NULL,
    username VARCHAR(60) NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_users PRIMARY KEY (user_id),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT uq_users_username UNIQUE (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table 2: zones
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS zones (
    zone_id INT NOT NULL AUTO_INCREMENT,
    zone_name VARCHAR(100) NOT NULL,
    soil_type VARCHAR(80) NOT NULL,
    crop_name VARCHAR(100) NOT NULL,
    CONSTRAINT pk_zones PRIMARY KEY (zone_id),
    INDEX idx_zones_name (zone_name),
    INDEX idx_zones_soil_type (soil_type),
    INDEX idx_zones_crop_name (crop_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table 3: valves
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS valves (
    valve_id INT NOT NULL AUTO_INCREMENT,
    zone_id INT NOT NULL,
    valve_name VARCHAR(100) NOT NULL,
    valve_status VARCHAR(10) NOT NULL DEFAULT 'OFF',
    CONSTRAINT pk_valves PRIMARY KEY (valve_id),
    CONSTRAINT chk_valves_status CHECK (valve_status IN ('ON', 'OFF')),
    CONSTRAINT fk_valves_zone FOREIGN KEY (zone_id)
        REFERENCES zones (zone_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    INDEX idx_valves_zone_id (zone_id),
    INDEX idx_valves_status (valve_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table 4: irrigation_schedules
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS irrigation_schedules (
    schedule_id INT NOT NULL AUTO_INCREMENT,
    zone_id INT NOT NULL,
    valve_id INT NOT NULL,
    start_time TIME NOT NULL,
    duration INT NOT NULL,
    schedule_date DATE NOT NULL,
    CONSTRAINT pk_irrigation_schedules PRIMARY KEY (schedule_id),
    CONSTRAINT chk_schedules_duration CHECK (duration > 0),
    CONSTRAINT fk_schedules_zone FOREIGN KEY (zone_id)
        REFERENCES zones (zone_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_schedules_valve FOREIGN KEY (valve_id)
        REFERENCES valves (valve_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    INDEX idx_schedules_date (schedule_date),
    INDEX idx_schedules_zone_id (zone_id),
    INDEX idx_schedules_valve_id (valve_id),
    INDEX idx_schedules_date_time (schedule_date, start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Table 5: user_farm_locations
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS user_farm_locations (
    location_id INT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL,
    location_name VARCHAR(200) NOT NULL,
    latitude DECIMAL(10, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_user_farm_locations PRIMARY KEY (location_id),
    CONSTRAINT fk_locations_user FOREIGN KEY (user_id)
        REFERENCES users (user_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    INDEX idx_locations_user_id (user_id),
    INDEX idx_locations_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
