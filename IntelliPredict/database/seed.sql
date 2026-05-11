-- Connect to database (DELETE THIS LINE in pgAdmin)
-- \c intellipredict;

-- Insert more prediction records with varied scenarios

-- NOTE:
-- Your old seed file was missing data for vibration, pressure, humidity, and current.
-- I have set these to 0.0 as placeholders.
-- I mapped 'air_temperature' to 'sensor_temp', 'rotational_speed' to 'sensor_rotational_speed',
-- 'torque' to 'sensor_torque', and 'tool_wear' to 'sensor_wear_level'.
-- The old 'process_temperature' column has been removed as it no longer exists.

-- Normal operation records for MACHINE-002
INSERT INTO prediction_records (
    machine_id,
    sensor_temp, sensor_vibration, sensor_pressure, sensor_humidity,
    sensor_current, sensor_rotational_speed, sensor_torque, sensor_wear_level,
    will_fail_in_7_days, failure_probability,
    remaining_useful_life_days, rul_confidence,
    is_anomaly, anomaly_score, anomaly_severity,
    predicted_at
)
VALUES
    ((SELECT id FROM machines WHERE machine_id = 'MACHINE-002'),
     297.5, 0.0, 0.0, 0.0, 0.0, 1600, 41.5, 10,
     false, 0.12, 18.2, 'Low', false, 0.90, 'Normal', NOW() - INTERVAL '5 days'),
    ((SELECT id FROM machines WHERE machine_id = 'MACHINE-002'),
     298.0, 0.0, 0.0, 0.0, 0.0, 1580, 42.0, 20,
     false, 0.14, 16.8, 'Low', false, 0.88, 'Normal', NOW() - INTERVAL '4 days'),
    ((SELECT id FROM machines WHERE machine_id = 'MACHINE-002'),
     298.5, 0.0, 0.0, 0.0, 0.0, 1590, 43.2, 30,
     false, 0.16, 15.3, 'Low', false, 0.87, 'Normal', NOW() - INTERVAL '3 days');

-- Warning scenario for MACHINE-003
INSERT INTO prediction_records (
    machine_id,
    sensor_temp, sensor_vibration, sensor_pressure, sensor_humidity,
    sensor_current, sensor_rotational_speed, sensor_torque, sensor_wear_level,
    will_fail_in_7_days, failure_probability,
    remaining_useful_life_days, rul_confidence,
    is_anomaly, anomaly_score, anomaly_severity,
    predicted_at
)
VALUES
    ((SELECT id FROM machines WHERE machine_id = 'MACHINE-003'),
     305.0, 0.0, 0.0, 0.0, 0.0, 2200, 58.5, 150,
     false, 0.45, 5.8, 'Medium', true, 0.35, 'Warning', NOW() - INTERVAL '2 days'),
    ((SELECT id FROM machines WHERE machine_id = 'MACHINE-003'),
     306.2, 0.0, 0.0, 0.0, 0.0, 2250, 60.2, 160,
     false, 0.52, 4.5, 'Medium', true, 0.28, 'Warning', NOW() - INTERVAL '1 day'),
    ((SELECT id FROM machines WHERE machine_id = 'MACHINE-003'),
     307.5, 0.0, 0.0, 0.0, 0.0, 2300, 62.0, 170,
     true, 0.68, 3.2, 'High', true, 0.15, 'Warning', NOW());

-- Critical scenario for testing (MACHINE-004)
INSERT INTO prediction_records (
    machine_id,
    sensor_temp, sensor_vibration, sensor_pressure, sensor_humidity,
    sensor_current, sensor_rotational_speed, sensor_torque, sensor_wear_level,
    will_fail_in_7_days, failure_probability,
    remaining_useful_life_days, rul_confidence,
    is_anomaly, anomaly_score, anomaly_severity,
    predicted_at
)
VALUES
    ((SELECT id FROM machines WHERE machine_id = 'MACHINE-004'),
     315.0, 0.0, 0.0, 0.0, 0.0, 2700, 75.0, 240,
     true, 0.85, 1.5, 'High', true, -0.45, 'Critical', NOW() - INTERVAL '1 hour');

-- Display summary
SELECT 'Sample data seeded successfully!' AS status;
SELECT m.machine_id, m.machine_name, m.status, COUNT(pr.id) AS prediction_count
FROM machines m
         LEFT JOIN prediction_records pr ON m.id = pr.machine_id
GROUP BY m.id, m.machine_id, m.machine_name, m.status
ORDER BY m.machine_id;