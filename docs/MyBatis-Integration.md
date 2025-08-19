# Using MyBatis Alongside JPA in Spring Batch Application

This document explains how to use MyBatis alongside JPA in this Spring Boot Batch application for handling complex SQL queries or performance-critical operations.

## Overview

While JPA is excellent for standard CRUD operations and simple queries, MyBatis offers more control over SQL for complex queries, reporting, and batch operations. This application demonstrates how to use both in the same codebase.

## Key Components

### 1. MyBatis Configuration

The application includes `MyBatisConfig.java` which sets up MyBatis to work alongside JPA:

```java
@Configuration
@MapperScan(basePackages = "com.example.batchprocessing.mapper")
public class MyBatisConfig {
    // Configures the SqlSessionFactory using the same DataSource as JPA
    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        // Configuration details
    }
    
    // Creates SqlSessionTemplate for thread-safe operations
    @Bean
    public SqlSessionTemplate sqlSessionTemplate(SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }
}
```

### 2. Mapper Interfaces

Create mapper interfaces with the `@Mapper` annotation in the `com.example.batchprocessing.mapper` package:

```java
@Mapper
public interface JobExecutionMapper {
    // Method declarations that map to SQL operations in XML files
    List<Map<String, Object>> getJobExecutionStatistics(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
```

### 3. XML Mapper Files

SQL queries are defined in XML files in the `src/main/resources/mappers` directory:

```xml
<mapper namespace="com.example.batchprocessing.mapper.JobExecutionMapper">
    <select id="getJobExecutionStatistics" resultType="java.util.HashMap">
        SELECT 
            job_name, 
            COUNT(*) as total_executions,
            /* other statistics */
        FROM 
            job_execution_tracking
        WHERE 
            start_time BETWEEN #{startDate} AND #{endDate}
        GROUP BY 
            job_name
    </select>
</mapper>
```

### 4. Service Layer Integration

The `JobAnalyticsService` demonstrates how to combine JPA and MyBatis operations:

```java
@Service
public class JobAnalyticsService {
    // Use JPA for simple CRUD operations
    public Optional<JobExecutionTracking> getJobExecutionById(Long id) {
        return jobExecutionTrackingRepository.findById(id);
    }
    
    // Use MyBatis for complex queries
    public List<Map<String, Object>> getJobStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        return jobExecutionMapper.getJobExecutionStatistics(startDate, endDate);
    }
    
    // Combine MyBatis and JPA in transactions
    @Transactional
    public void markStuckJobsAsFailed() {
        // Use MyBatis for complex query
        List<JobExecutionTracking> stuckJobs = jobExecutionMapper.findPotentiallyStuckJobs(60);
        
        // Use JPA for entity updates
        for (JobExecutionTracking job : stuckJobs) {
            job.setStatus("FAILED");
            jobExecutionTrackingRepository.save(job);
        }
    }
}
```

## When to Use Each Technology

| Operation Type | Recommended Technology | Reason |
|---------------|------------------------|---------|
| Simple CRUD operations | JPA | Simpler API, automatic entity management |
| Entity relationships | JPA | Handles associations elegantly |
| Complex reporting queries | MyBatis | Direct control over SQL for optimization |
| Batch operations | MyBatis | Better performance for bulk operations |
| Dynamic queries | MyBatis | More flexible SQL generation |
| Database-specific features | MyBatis | Can leverage database-specific SQL extensions |

## Best Practices

1. **Consistent Transaction Management**: Both JPA and MyBatis should use the same transaction manager
2. **Clear Separation of Concerns**: Decide which technology handles which operations
3. **Repository Organization**: Keep JPA repositories and MyBatis mappers in separate packages
4. **Avoid Redundancy**: Don't implement the same operation in both JPA and MyBatis
5. **Consider Performance**: For read-heavy, complex queries, prefer MyBatis

## Example REST Endpoints

The application provides REST endpoints in `JobAnalyticsController` that demonstrate both technologies:

- `GET /api/job-analytics/executions/{id}` - Uses JPA to fetch a job execution by ID
- `GET /api/job-analytics/statistics` - Uses MyBatis for complex statistical queries
- `GET /api/job-analytics/failure-patterns` - Uses MyBatis for analyzing job failure patterns
