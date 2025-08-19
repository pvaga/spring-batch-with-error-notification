package com.example.batchprocessing.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameter;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.NoSuchJobException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.batchprocessing.entity.JobExecutionTracking;
import com.example.batchprocessing.repository.JobExecutionTrackingRepository;
import com.example.batchprocessing.service.JobSchedulerService;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/jobs")
@Slf4j
public class JobController {

    @Autowired
    private JobSchedulerService jobSchedulerService;
    
    @Autowired
    private JobExplorer jobExplorer;
    
    @Autowired
    private JobExecutionTrackingRepository trackingRepository;
    
    /**
     * Execute a job with parameters
     */
    @PostMapping("/{jobName}/execute")
    public ResponseEntity<?> executeJob(@PathVariable String jobName, 
                                        @RequestBody(required = false) Map<String, Object> requestParams) {
        try {
            // Convert request parameters to job parameters
            Map<String, JobParameter<?>> jobParameters = new HashMap<>();
            if (requestParams != null) {
                requestParams.forEach((key, value) -> {
                    if (value instanceof String) {
                        jobParameters.put(key, new JobParameter<>((String)value, String.class));
                    } else if (value instanceof Long) {
                        jobParameters.put(key, new JobParameter<>((Long)value, Long.class));
                    } else if (value instanceof Double) {
                        jobParameters.put(key, new JobParameter<>((Double)value, Double.class));
                    } else if (value instanceof Boolean) {
                        jobParameters.put(key, new JobParameter<>((Boolean)value, Boolean.class)); 
                    } else {
                        jobParameters.put(key, new JobParameter<>(String.valueOf(value), String.class));
                    }
                });
            }
            
            // Execute the job
            JobExecution execution = jobSchedulerService.runJob(jobName, jobParameters);
            
            Map<String, Object> response = new HashMap<>();
            response.put("jobExecutionId", execution.getId());
            response.put("jobName", execution.getJobInstance().getJobName());
            response.put("status", execution.getStatus().name());
            response.put("startTime", execution.getStartTime());
            
            return ResponseEntity.ok(response);
        } catch (NoSuchJobException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Job not found: " + jobName));
        } catch (Exception e) {
            log.error("Error executing job: {}", jobName, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to execute job: " + e.getMessage()));
        }
    }
    
    /**
     * Get job execution status
     */
    @GetMapping("/{jobName}/executions/{executionId}")
    public ResponseEntity<?> getJobExecution(@PathVariable String jobName, @PathVariable Long executionId) {
        JobExecutionTracking tracking = trackingRepository.findByJobExecutionId(executionId);
        if (tracking == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Job execution not found"));
        }
        
        return ResponseEntity.ok(tracking);
    }
    
    /**
     * Get all executions of a job
     */
    @GetMapping("/{jobName}/executions")
    public ResponseEntity<List<JobExecutionTracking>> getJobExecutions(@PathVariable String jobName) {
        List<JobExecutionTracking> executions = trackingRepository.findByJobName(jobName);
        return ResponseEntity.ok(executions);
    }
    
    /**
     * Schedule a job
     */
    @PostMapping("/{jobName}/schedule")
    public ResponseEntity<?> scheduleJob(@PathVariable String jobName, @RequestBody ScheduleRequest request) {
        jobSchedulerService.scheduleJob(jobName, request.getCronExpression());
        return ResponseEntity.ok(Map.of(
                "message", "Job scheduled successfully",
                "jobName", jobName,
                "cronExpression", request.getCronExpression()
        ));
    }
    
    /**
     * Unschedule a job
     */
    @DeleteMapping("/{jobName}/schedule")
    public ResponseEntity<?> unscheduleJob(@PathVariable String jobName) {
        if (!jobSchedulerService.isJobScheduled(jobName)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Job not scheduled: " + jobName));
        }
        
        jobSchedulerService.unscheduleJob(jobName);
        return ResponseEntity.ok(Map.of(
                "message", "Job unscheduled successfully",
                "jobName", jobName
        ));
    }
    
    /**
     * Get job schedule
     */
    @GetMapping("/{jobName}/schedule")
    public ResponseEntity<?> getJobSchedule(@PathVariable String jobName) {
        String cronExpression = jobSchedulerService.getJobSchedule(jobName);
        if (cronExpression == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Job not scheduled: " + jobName));
        }
        
        return ResponseEntity.ok(Map.of(
                "jobName", jobName,
                "cronExpression", cronExpression
        ));
    }
    
    /**
     * Get all jobs
     */
    @GetMapping
    public ResponseEntity<List<String>> getAllJobs() {
        try {
            List<String> jobNames = jobExplorer.getJobNames();
            return ResponseEntity.ok(jobNames);
        } catch (Exception e) {
            log.error("Error retrieving jobs", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

@Data
class ScheduleRequest {
    private String cronExpression;
}
