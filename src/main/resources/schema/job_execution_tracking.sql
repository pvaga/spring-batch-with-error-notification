-- Schema for job_execution_tracking table
-- This schema includes proper indexes and constraints for optimal performance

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
    updated_at TIMESTAMP,
    
    -- Constraints
    CONSTRAINT uk_job_execution_id UNIQUE (job_execution_id)
);

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_job_name ON job_execution_tracking (job_name);
CREATE INDEX IF NOT EXISTS idx_status ON job_execution_tracking (status);
CREATE INDEX IF NOT EXISTS idx_start_time ON job_execution_tracking (start_time);

-- Comments
COMMENT ON TABLE job_execution_tracking IS 'Tracks all batch job executions with status and notification information';
COMMENT ON COLUMN job_execution_tracking.job_name IS 'Name of the batch job';
COMMENT ON COLUMN job_execution_tracking.job_execution_id IS 'Spring Batch job execution ID';
COMMENT ON COLUMN job_execution_tracking.start_time IS 'Time when job execution started';
COMMENT ON COLUMN job_execution_tracking.end_time IS 'Time when job execution completed or failed';
COMMENT ON COLUMN job_execution_tracking.status IS 'Current status of the job (RUNNING, COMPLETED, FAILED)';
COMMENT ON COLUMN job_execution_tracking.exit_code IS 'Exit code from job execution';
COMMENT ON COLUMN job_execution_tracking.exit_description IS 'Brief description of job result or failure';
COMMENT ON COLUMN job_execution_tracking.error_details IS 'Detailed error information for failed jobs';
COMMENT ON COLUMN job_execution_tracking.notification_sent IS 'Flag indicating if notification was sent for this execution';
COMMENT ON COLUMN job_execution_tracking.notification_recipients IS 'List of email addresses who received notifications';
COMMENT ON COLUMN job_execution_tracking.created_at IS 'Timestamp when record was created';
COMMENT ON COLUMN job_execution_tracking.updated_at IS 'Timestamp when record was last updated';
