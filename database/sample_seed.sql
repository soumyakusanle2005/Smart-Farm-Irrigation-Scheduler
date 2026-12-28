-- ============================================================================
-- OPTIONAL SAMPLE SEED DATA FOR DEMONSTRATION
-- Run AFTER smart_farm_irrigation.sql if you want initial farm zones, valves,
-- and irrigation schedules for testing. Register a user account via the UI.
-- ============================================================================

USE smart_farm_irrigation;

INSERT INTO zones (zone_name, soil_type, crop_name)
SELECT 'North Orchard', 'Loamy', 'Mango'
WHERE NOT EXISTS (SELECT 1 FROM zones WHERE zone_name = 'North Orchard');

INSERT INTO zones (zone_name, soil_type, crop_name)
SELECT 'East Paddy Field', 'Clay', 'Rice'
WHERE NOT EXISTS (SELECT 1 FROM zones WHERE zone_name = 'East Paddy Field');

INSERT INTO zones (zone_name, soil_type, crop_name)
SELECT 'South Vegetable Plot', 'Sandy Loam', 'Tomato'
WHERE NOT EXISTS (SELECT 1 FROM zones WHERE zone_name = 'South Vegetable Plot');

INSERT INTO zones (zone_name, soil_type, crop_name)
SELECT 'West Greenhouse', 'Silt Loam', 'Capsicum'
WHERE NOT EXISTS (SELECT 1 FROM zones WHERE zone_name = 'West Greenhouse');

INSERT INTO valves (zone_id, valve_name, valve_status)
SELECT z.zone_id, 'North Drip Main Valve', 'ON'
FROM zones z
WHERE z.zone_name = 'North Orchard'
  AND NOT EXISTS (SELECT 1 FROM valves WHERE valve_name = 'North Drip Main Valve');

INSERT INTO valves (zone_id, valve_name, valve_status)
SELECT z.zone_id, 'East Flood Intake Valve', 'OFF'
FROM zones z
WHERE z.zone_name = 'East Paddy Field'
  AND NOT EXISTS (SELECT 1 FROM valves WHERE valve_name = 'East Flood Intake Valve');

INSERT INTO valves (zone_id, valve_name, valve_status)
SELECT z.zone_id, 'South Sprinkler Valve A', 'ON'
FROM zones z
WHERE z.zone_name = 'South Vegetable Plot'
  AND NOT EXISTS (SELECT 1 FROM valves WHERE valve_name = 'South Sprinkler Valve A');

INSERT INTO valves (zone_id, valve_name, valve_status)
SELECT z.zone_id, 'West Micro-Mist Valve', 'OFF'
FROM zones z
WHERE z.zone_name = 'West Greenhouse'
  AND NOT EXISTS (SELECT 1 FROM valves WHERE valve_name = 'West Micro-Mist Valve');

INSERT INTO irrigation_schedules (zone_id, valve_id, start_time, duration, schedule_date)
SELECT v.zone_id, v.valve_id, '06:30:00', 45, CURDATE()
FROM valves v
WHERE v.valve_name = 'North Drip Main Valve'
  AND NOT EXISTS (
      SELECT 1 FROM irrigation_schedules s
      WHERE s.valve_id = v.valve_id AND s.schedule_date = CURDATE() AND s.start_time = '06:30:00'
  );

INSERT INTO irrigation_schedules (zone_id, valve_id, start_time, duration, schedule_date)
SELECT v.zone_id, v.valve_id, '17:30:00', 30, CURDATE()
FROM valves v
WHERE v.valve_name = 'South Sprinkler Valve A'
  AND NOT EXISTS (
      SELECT 1 FROM irrigation_schedules s
      WHERE s.valve_id = v.valve_id AND s.schedule_date = CURDATE() AND s.start_time = '17:30:00'
  );

INSERT INTO irrigation_schedules (zone_id, valve_id, start_time, duration, schedule_date)
SELECT v.zone_id, v.valve_id, '07:00:00', 60, DATE_ADD(CURDATE(), INTERVAL 1 DAY)
FROM valves v
WHERE v.valve_name = 'East Flood Intake Valve'
  AND NOT EXISTS (
      SELECT 1 FROM irrigation_schedules s
      WHERE s.valve_id = v.valve_id AND s.schedule_date = DATE_ADD(CURDATE(), INTERVAL 1 DAY) AND s.start_time = '07:00:00'
  );
