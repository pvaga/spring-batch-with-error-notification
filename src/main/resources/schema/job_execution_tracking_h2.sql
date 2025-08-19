-- H2-specific schema for job_execution_tracking table
-- This is optimized for the H2 database used in development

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
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT uk_job_execution_id UNIQUE (job_execution_id)
);

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_job_name ON job_execution_tracking (job_name);
CREATE INDEX IF NOT EXISTS idx_status ON job_execution_tracking (status);
CREATE INDEX IF NOT EXISTS idx_start_time ON job_execution_tracking (start_time);
