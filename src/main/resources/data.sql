-- Sample data for job_execution_tracking table
-- This is useful for testing and development

-- Insert some sample completed jobs
INSERT INTO job_execution_tracking (
    job_name, job_execution_id, start_time, end_time, status, 
    exit_code, exit_description, notification_sent, created_at, updated_at
) VALUES (
    'sampleJob1', 10001, '2025-08-18 10:00:00', '2025-08-18 10:05:23', 'COMPLETED',
    'COMPLETED', 'Job completed successfully', false, '2025-08-18 10:00:00', '2025-08-18 10:05:23'
);

INSERT INTO job_execution_tracking (
    job_name, job_execution_id, start_time, end_time, status, 
    exit_code, exit_description, notification_sent, created_at, updated_at
) VALUES (
    'sampleJob1', 10002, '2025-08-18 12:00:00', '2025-08-18 12:06:11', 'COMPLETED',
    'COMPLETED', 'Job completed successfully', false, '2025-08-18 12:00:00', '2025-08-18 12:06:11'
);

-- Insert a failed job
INSERT INTO job_execution_tracking (
    job_name, job_execution_id, start_time, end_time, status, 
    exit_code, exit_description, error_details, notification_sent, notification_recipients, created_at, updated_at
) VALUES (
    'sampleJob2', 10003, '2025-08-18 14:00:00', '2025-08-18 14:02:45', 'FAILED',
    'FAILED', 'Job failed due to database connection issue', 
    'java.sql.SQLException: Connection refused: connect at line 123 in DataProcessor.java', 
    true, 'admin@example.com,support@example.com', '2025-08-18 14:00:00', '2025-08-18 14:02:45'
);

-- Insert a running job
INSERT INTO job_execution_tracking (
    job_name, job_execution_id, start_time, status, notification_sent, created_at, updated_at
) VALUES (
    'sampleJob3', 10004, '2025-08-19 09:30:00', 'RUNNING',
    false, '2025-08-19 09:30:00', '2025-08-19 09:30:00'
);
