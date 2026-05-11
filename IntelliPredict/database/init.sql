-- IntelliPredict Database Initialization Script
-- PostgreSQL 14+

-- Create database (run this separately if needed)
-- CREATE DATABASE intellipredict;

-- Connect to database
\c intellipredict;

-- Drop existing tables if they exist
DROP TABLE IF EXISTS prediction_records CASCADE;
DROP TABLE IF EXISTS machines CASCADE;

-- Create machines table
CREATE TABLE machines (
                          id BIGSERIAL PRIMARY KEY,
                          machine_id VARCHAR(50) UNIQUE NOT NULL,
                          machine_name VARCHAR(100) NOT NULL,
                          machine_type VARCHAR(50) NOT NULL,
                          location VARCHAR(100),
                          manufacturer VARCHAR(100),
                          installation_date TIMESTAMP,
                          last_maintenance_date TIMESTAMP,
                          status VARCHAR(20) NOT NULL DEFAULT 'OPERATIONAL',
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT machines_status_check CHECK (status IN ('OPERATIONAL', 'WARNING', 'CRITICAL', 'MAINTENANCE', 'OFFLINE'))
);

-- Create prediction_records table (UPDATED with new sensor fields)
CREATE TABLE prediction_records (
                                    id BIGSERIAL PRIMARY KEY,
                                    machine_id BIGINT NOT NULL,

    -- Sensor readings (UPDATED)
                                    sensor_temp DOUBLE PRECISION NOT NULL,
                                    sensor_vibration DOUBLE PRECISION NOT NULL,
                                    sensor_pressure DOUBLE PRECISION NOT NULL,
                                    sensor_humidity DOUBLE PRECISION NOT NULL,
                                    sensor_current DOUBLE PRECISION NOT NULL,
                                    sensor_rotational_speed DOUBLE PRECISION NOT NULL,
                                    sensor_torque DOUBLE PRECISION NOT NULL,
                                    sensor_wear_level DOUBLE PRECISION NOT NULL,

    -- Vertex AI predictions
                                    will_fail_in_7_days BOOLEAN,
                                    failure_probability DOUBLE PRECISION,

    -- RUL predictions
                                    remaining_useful_life_days DOUBLE PRECISION,
                                    rul_confidence VARCHAR(20),

    -- Anomaly detection
                                    is_anomaly BOOLEAN,
                                    anomaly_score DOUBLE PRECISION,
                                    anomaly_severity VARCHAR(20),

    -- Metadata
                                    predicted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    actual_failure_occurred BOOLEAN,
                                    actual_failure_date TIMESTAMP,

                                    CONSTRAINT fk_machine FOREIGN KEY (machine_id) REFERENCES machines(id) ON DELETE CASCADE
);

-- Create indexes for performance
CREATE INDEX idx_machines_machine_id ON machines(machine_id);
CREATE INDEX idx_machines_status ON machines(status);
CREATE INDEX idx_prediction_records_machine_id ON prediction_records(machine_id);
CREATE INDEX idx_prediction_records_predicted_at ON prediction_records(predicted_at DESC);
CREATE INDEX idx_prediction_records_anomaly ON prediction_records(is_anomaly);

-- Create updated_at trigger function
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$ language 'plpgsql';

-- Apply trigger to machines table
CREATE TRIGGER update_machines_updated_at
    BEFORE UPDATE ON machines
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Insert sample machines
INSERT INTO machines (machine_id, machine_name, machine_type, location, manufacturer, installation_date, last_maintenance_date, status)
VALUES
    ('MACHINE-001', 'CNC Mill #1', 'CNC_MILL', 'Factory Floor A', 'Siemens', '2020-01-15', '2024-10-01', 'OPERATIONAL'),
    ('MACHINE-002', 'Industrial Lathe #2', 'LATHE', 'Factory Floor A', 'Fanuc', '2019-06-20', '2024-09-15', 'OPERATIONAL'),
    ('MACHINE-003', 'Hydraulic Press #3', 'PRESS', 'Factory Floor B', 'Bosch', '2021-03-10', '2024-10-10', 'WARNING'),
    ('MACHINE-004', 'Robotic Welder #4', 'WELDER', 'Factory Floor B', 'KUKA', '2022-07-25', '2024-08-20', 'OPERATIONAL'),
    ('MACHINE-005', 'Assembly Robot #5', 'ROBOT', 'Factory Floor C', 'ABB', '2023-02-14', '2024-09-30', 'MAINTENANCE');

-- Insert sample prediction records for MACHINE-001 (UPDATED with new sensor fields)
INSERT INTO prediction_records (
    machine_id, sensor_temp, sensor_vibration, sensor_pressure,
    sensor_humidity, sensor_current, sensor_rotational_speed,
    sensor_torque, sensor_wear_level,
    will_fail_in_7_days, failure_probability,
    remaining_useful_life_days, rul_confidence,
    is_anomaly, anomaly_score, anomaly_severity
)
SELECT
    (SELECT id FROM machines WHERE machine_id = 'MACHINE-001'),
    148.97, 12.68, 7.36, 55.28, 17.43, 1977.80, 118.88, 1.007,
    false, 0.15, 15.5, 'Low', false, 0.85, 'Normal'
FROM generate_series(1, 5);

-- Grant permissions (adjust username as needed)
-- GRANT ALL PRIVILEGES ON DATABASE intellipredict TO your_username;
-- GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO your_username;
-- GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO your_username;

-- Display summary
SELECT 'Database initialized successfully!' AS status;
SELECT COUNT(*) AS total_machines FROM machines;
SELECT COUNT(*) AS total_predictions FROM prediction_records;

