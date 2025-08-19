# Job Execution Tracking Database Schema

## Overview

This document describes the database schema used for job execution tracking in our Spring Batch application. The schema is designed to store comprehensive information about job executions, including status, timing, and error information.

## Table: job_execution_tracking

### Purpose
This table tracks all batch job executions with detailed status and notification information, allowing for monitoring, reporting, and troubleshooting.

### Schema Definition

| Column Name | Data Type | Constraints | Description |
|-------------|-----------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier for the tracking record |
| job_name | VARCHAR(100) | NOT NULL | Name of the batch job |
| job_execution_id | BIGINT | NOT NULL, UNIQUE | Spring Batch job execution ID |
| start_time | TIMESTAMP | NOT NULL | Time when job execution started |
| end_time | TIMESTAMP | | Time when job execution completed or failed |
| status | VARCHAR(20) | | Current status of the job (RUNNING, COMPLETED, FAILED) |
| exit_code | VARCHAR(10) | | Exit code from job execution |
| exit_description | VARCHAR(255) | | Brief description of job result or failure |
| error_details | CLOB | | Detailed error information for failed jobs |
| notification_sent | BOOLEAN | NOT NULL, DEFAULT FALSE | Flag indicating if notification was sent for this execution |
| notification_recipients | VARCHAR(500) | | List of email addresses who received notifications |
| created_at | TIMESTAMP | NOT NULL | Timestamp when record was created |
| updated_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Timestamp when record was last updated |

### Indexes

| Index Name | Columns | Type | Purpose |
|------------|---------|------|---------|
| PRIMARY KEY | id | Clustered | Unique identifier for each record |
| uk_job_execution_id | job_execution_id | Unique | Ensures one tracking record per job execution |
| idx_job_name | job_name | Non-unique | Optimizes queries filtering by job name |
| idx_status | status | Non-unique | Optimizes queries filtering by job status |
| idx_start_time | start_time | Non-unique | Optimizes time-based queries and sorting |

## Entity Relationships

The `JobExecutionTracking` entity in our application corresponds to this table and includes additional annotations for JPA and validation:

```java
@Entity
@Table(
    name = "job_execution_tracking",
    indexes = {
        @Index(name = "idx_job_name", columnList = "job_name"),
        @Index(name = "idx_job_execution_id", columnList = "job_execution_id", unique = true),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_start_time", columnList = "start_time")
    }
)
public class JobExecutionTracking {
    // Field definitions with JPA annotations
}
```

## Schema Initialization

The schema is automatically initialized during application startup using:
- `schema.sql` - Contains the DDL statements to create tables and indexes
- `data.sql` - Contains sample data for development and testing

## Query Examples

### Find All Failed Jobs That Haven't Been Notified
```sql
SELECT * FROM job_execution_tracking 
WHERE status = 'FAILED' AND notification_sent = false
ORDER BY start_time DESC;
```

### Get Job Execution Statistics By Job Name
```sql
SELECT 
    job_name,
    COUNT(*) as total_executions,
    SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) as successful_executions,
    SUM(CASE WHEN status = 'FAILED' THEN 1 ELSE 0 END) as failed_executions,
    AVG(CASE WHEN end_time IS NOT NULL THEN 
        TIMESTAMPDIFF(SECOND, start_time, end_time) 
        ELSE NULL END) as avg_duration_seconds
FROM 
    job_execution_tracking
GROUP BY 
    job_name
ORDER BY 
    job_name;
```

### Find Potentially Stuck Jobs
```sql
SELECT * FROM job_execution_tracking
WHERE status = 'RUNNING'
AND start_time < DATEADD('MINUTE', -60, CURRENT_TIMESTAMP())
ORDER BY start_time ASC;
```
