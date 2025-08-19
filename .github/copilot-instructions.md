<!-- Use this file to provide workspace-specific custom instructions to Copilot. For more details, visit https://code.visualstudio.com/docs/copilot/copilot-customization#_use-a-githubcopilotinstructionsmd-file -->

# Spring Boot Batch Application with Error Notification

This project is a Spring Boot Batch application with error notification capabilities. It's designed to support multiple batch jobs, track job executions, send notifications on failures, integrate with business email systems, and generate documents via REST APIs.

## Project Structure

- **Main application** (`BatchProcessingApplication.java`): Entry point of the application
- **Batch configuration** (`config/BatchConfig.java`): Configures Spring Batch components
- **Job configurations** (`config/jobs/`): Contains individual job configurations
- **Services**:
  - `EmailService`: Handles email notifications using templates
  - `DocumentService`: Generates documents via REST API
  - `JobTrackingService`: Tracks job executions
  - `JobSchedulerService`: Manages job scheduling
- **Controllers**: REST endpoints for job management
- **Entities**: Database entities for job tracking
- **Repositories**: Data access for job tracking

## Key Technologies

- Spring Boot 3.x
- Spring Batch 5.x
- Spring Mail with Thymeleaf templates
- Spring Data JPA
- Spring Web for REST
- H2 Database (for development)

## Coding Guidelines

When modifying or adding to this project, follow these guidelines:

1. All batch jobs should be properly registered with the JobRegistry
2. All job executions should be tracked using JobTrackingService
3. Email templates should be used for all notifications
4. Error handling should include proper notification and logging
5. REST APIs should follow standard REST practices
6. New jobs should be added in the config/jobs directory
7. Configuration properties should be added to application.yml

## Configuration

The application's configuration is in `src/main/resources/application.yml` and includes:

- Database configuration (H2 for development)
- Email server settings
- Job-specific notification settings
- Document API configuration
- Monitoring endpoints
