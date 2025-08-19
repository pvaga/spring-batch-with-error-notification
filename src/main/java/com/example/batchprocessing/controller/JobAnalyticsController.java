package com.example.batchprocessing.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.batchprocessing.entity.JobExecutionTracking;
import com.example.batchprocessing.service.JobAnalyticsService;

/**
 * REST controller that demonstrates the use of both JPA and MyBatis
 */
@RestController
@RequestMapping("/api/job-analytics")
public class JobAnalyticsController {

    private final JobAnalyticsService jobAnalyticsService;

    @Autowired
    public JobAnalyticsController(JobAnalyticsService jobAnalyticsService) {
        this.jobAnalyticsService = jobAnalyticsService;
    }

    /**
     * Get job execution by ID (uses JPA repository)
     */
    @GetMapping("/executions/{id}")
    public ResponseEntity<?> getJobExecution(@PathVariable Long id) {
        return jobAnalyticsService.getJobExecutionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get recent job executions by job name (uses JPA repository)
     */
    @GetMapping("/executions/recent")
    public List<JobExecutionTracking> getRecentJobExecutions(
            @RequestParam String jobName,
            @RequestParam(defaultValue = "5") int limit) {
        return jobAnalyticsService.findRecentJobExecutions(jobName, limit);
    }

    /**
     * Get job statistics (uses MyBatis for complex queries)
     */
    @GetMapping("/statistics")
    public List<Map<String, Object>> getJobStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return jobAnalyticsService.getJobStatistics(startDate, endDate);
    }

    /**
     * Get potentially stuck jobs (uses MyBatis for complex queries)
     */
    @GetMapping("/stuck-jobs")
    public List<JobExecutionTracking> getPotentiallyStuckJobs(
            @RequestParam(defaultValue = "60") int thresholdMinutes) {
        return jobAnalyticsService.findPotentiallyStuckJobs(thresholdMinutes);
    }

    /**
     * Analyze job failure patterns (uses MyBatis for complex queries)
     */
    @GetMapping("/failure-patterns")
    public List<Map<String, Object>> getJobFailurePatterns(
            @RequestParam(required = false) String jobName,
            @RequestParam(defaultValue = "7") int days) {
        return jobAnalyticsService.analyzeJobFailurePatterns(jobName, days);
    }

    /**
     * Maintenance endpoint to mark stuck jobs as failed
     * (demonstrates combining MyBatis queries with JPA operations in a transaction)
     */
    @GetMapping("/maintenance/mark-stuck-jobs-failed")
    public ResponseEntity<String> markStuckJobsAsFailed() {
        jobAnalyticsService.markStuckJobsAsFailed();
        return ResponseEntity.ok("Successfully processed stuck jobs");
    }
}
