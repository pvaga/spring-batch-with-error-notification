# Spring Boot Batch Processing Application

A comprehensive Spring Boot Batch Processing Application that supports multiple jobs and integrates with various business services. 

## Features

- **Multiple Batch Jobs Support**: Supports up to 50 distinct batch jobs that can run on different schedules or be triggered on demand
- **Job Execution Tracking**: Tracks job execution details in a database for monitoring, reporting, and auditing
- **Failure Notification System**: Sends email notifications upon job failure to configurable recipients
- **Business Email Integration**: Supports sending emails as part of job execution flow
- **Email Template Support**: Uses Thymeleaf templates for email generation
- **Spring Services Integration**: Utilizes Spring-managed business services
- **Document Generation**: Generates documents by invoking RESTful APIs

## Project Structure

```
src/main/java/com/example/batchprocessing/
├── BatchProcessingApplication.java  # Main application class
├── config/
│   ├── BatchConfig.java             # Spring Batch configuration
│   └── jobs/
│       └── SampleJobConfig.java     # Sample batch job configurations
├── controller/
│   └── JobController.java           # REST endpoints for job management
├── entity/
│   └── JobExecutionTracking.java    # Entity for tracking job executions
├── repository/
│   └── JobExecutionTrackingRepository.java # Repository for job tracking
└── service/
    ├── DocumentService.java         # Service for document generation
    ├── EmailService.java            # Service for email notifications
    ├── JobSchedulerService.java     # Service for job scheduling
    └── JobTrackingService.java      # Service for tracking job executions

src/main/resources/
├── application.yml                  # Application configuration
└── templates/                       # Email templates
    ├── job-failure-notification.html # Template for job failure notifications
    └── business-notification.html   # Template for business notifications
```

## Configuration

The application is configured via `application.yml`. Key configuration sections include:

- **Database Configuration**: Configures the database for storing batch metadata and tracking information
- **Email Configuration**: Configures the email server for notifications
- **Job-Specific Configuration**: Configures job-specific settings such as notification recipients
- **Document API Configuration**: Configures the document generation API

## API Endpoints

The application exposes RESTful endpoints for job management:

- `GET /api/jobs`: List all jobs
- `POST /api/jobs/{jobName}/execute`: Execute a job with parameters
- `GET /api/jobs/{jobName}/executions/{executionId}`: Get job execution status
- `GET /api/jobs/{jobName}/executions`: Get all executions of a job
- `POST /api/jobs/{jobName}/schedule`: Schedule a job with a cron expression
- `DELETE /api/jobs/{jobName}/schedule`: Unschedule a job
- `GET /api/jobs/{jobName}/schedule`: Get job schedule

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Building the Application

```bash
mvn clean package
```

### Running the Application

```bash
java -jar target/spring-batch-with-error-notification-0.0.1-SNAPSHOT.jar
```

## Adding New Jobs

To add a new job:

1. Create a new configuration class in `config/jobs/`
2. Define the job, steps, reader, processor, and writer
3. Configure job-specific settings in `application.yml`

## Monitoring and Management

The application includes Spring Actuator endpoints for monitoring and management:

- `/actuator/health`: Health information
- `/actuator/info`: Application information
- `/actuator/metrics`: Application metrics
- `/actuator/prometheus`: Prometheus metrics

## License

This project is licensed under the MIT License - see the LICENSE file for details.
