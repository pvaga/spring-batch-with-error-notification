-- Spring Boot automatically executes schema.sql on startup
-- This is the H2-specific schema for the job execution tracking table

CREATE TABLE IF NOT EXISTS job_execution_tracking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_name VARCHAR(100) NOT NULL,
    job_execution_id BIGINT NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    status VARCHAR(20),
    exit_code VARCHAR(10),
    exit_description VARCHAR(255),
    error_details CLOB,
    notification_sent BOOLEAN NOT NULL DEFAULT FALSE,
    notification_recipients VARCHAR(500),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Add unique constraint
ALTER TABLE job_execution_tracking ADD CONSTRAINT IF NOT EXISTS uk_job_execution_id UNIQUE (job_execution_id);

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_jet_job_name ON job_execution_tracking (job_name);
CREATE INDEX IF NOT EXISTS idx_jet_status ON job_execution_tracking (status);
CREATE INDEX IF NOT EXISTS idx_jet_start_time ON job_execution_tracking (start_time);
