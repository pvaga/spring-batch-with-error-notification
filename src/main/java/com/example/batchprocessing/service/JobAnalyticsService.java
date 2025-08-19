package com.example.batchprocessing.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.batchprocessing.entity.JobExecutionTracking;
import com.example.batchprocessing.mapper.JobExecutionMapper;
import com.example.batchprocessing.repository.JobExecutionTrackingRepository;

/**
 * Service that demonstrates using both JPA and MyBatis in the same application
 */
@Service
public class JobAnalyticsService {

    private final JobExecutionTrackingRepository jobExecutionTrackingRepository;
    private final JobExecutionMapper jobExecutionMapper;

    @Autowired
    public JobAnalyticsService(
            JobExecutionTrackingRepository jobExecutionTrackingRepository,
            JobExecutionMapper jobExecutionMapper) {
        this.jobExecutionTrackingRepository = jobExecutionTrackingRepository;
        this.jobExecutionMapper = jobExecutionMapper;
    }

    /**
     * Simple JPA operation - get job execution by ID
     */
    public Optional<JobExecutionTracking> getJobExecutionById(Long id) {
        return jobExecutionTrackingRepository.findById(id);
    }
    
    /**
     * Simple JPA operation - find recent job executions
     */
    public List<JobExecutionTracking> findRecentJobExecutions(String jobName, int limit) {
        return jobExecutionTrackingRepository.findByJobNameOrderByStartTimeDesc(jobName, limit);
    }
    
    /**
     * Complex query using MyBatis - get statistical job data
     */
    public List<Map<String, Object>> getJobStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        return jobExecutionMapper.getJobExecutionStatistics(startDate, endDate);
    }
    
    /**
     * Complex query using MyBatis - find potentially stuck jobs
     */
    public List<JobExecutionTracking> findPotentiallyStuckJobs(int thresholdMinutes) {
        return jobExecutionMapper.findPotentiallyStuckJobs(thresholdMinutes);
    }
    
    /**
     * Complex analysis using MyBatis - analyze failure patterns
     */
    public List<Map<String, Object>> analyzeJobFailurePatterns(String jobName, int days) {
        return jobExecutionMapper.analyzeJobFailurePatterns(jobName, days);
    }
    
    /**
     * Demonstrates combining JPA and MyBatis in a single transaction
     */
    @Transactional
    public void markStuckJobsAsFailed() {
        // Use MyBatis for complex query to find stuck jobs
        List<JobExecutionTracking> stuckJobs = jobExecutionMapper.findPotentiallyStuckJobs(60);
        
        // Use JPA for updating the entities
        for (JobExecutionTracking job : stuckJobs) {
            job.setStatus("FAILED");
            job.setEndTime(LocalDateTime.now());
            job.setExitDescription("Automatically marked as failed - job was stuck");
            jobExecutionTrackingRepository.save(job);
        }
    }
}
