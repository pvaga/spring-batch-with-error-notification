package com.example.batchprocessing.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.batchprocessing.config.AppEmailProperties;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.batchprocessing.entity.JobExecutionTracking;
import com.example.batchprocessing.repository.JobExecutionTrackingRepository;

import jakarta.annotation.PostConstruct;
import jakarta.mail.MessagingException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class JobTrackingService implements JobExecutionListener, ApplicationListener<ContextClosedEvent> {

    @Autowired
    private JobExecutionTrackingRepository trackingRepository;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private JobExplorer jobExplorer;
    
    @Autowired
    private AppEmailProperties appEmailProperties;
    
    // Track running jobs for shutdown hook
    private final Set<Long> runningJobExecutionIds = ConcurrentHashMap.newKeySet();
    
    @PostConstruct
    public void init() {
        log.info("Initializing JobTrackingService and registering shutdown hook");
        
        // Check for orphaned jobs at startup
        checkForOrphanedJobs();
        
        // Register our own shutdown hook to handle edge cases
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("JVM shutdown hook triggered for batch jobs");
            // Additional cleanup if needed beyond what Spring's ContextClosedEvent provides
        }, "batch-shutdown-hook"));
    }
    
    @Override
    public void beforeJob(JobExecution jobExecution) {
        String jobName = jobExecution.getJobInstance().getJobName();
        log.info("Starting job: {}", jobName);
        
        // Add to running jobs set
        runningJobExecutionIds.add(jobExecution.getId());
        
        JobExecutionTracking tracking = JobExecutionTracking.builder()
            .jobName(jobName)
            .jobExecutionId(jobExecution.getId())
            .startTime(LocalDateTime.now())
            .status("STARTED")
            .createdAt(LocalDateTime.now())
            .build();
        
        trackingRepository.save(tracking);
    }
    
    @Override
    public void afterJob(JobExecution jobExecution) {
        String jobName = jobExecution.getJobInstance().getJobName();
        String status = jobExecution.getStatus().name();
        log.info("Job {} completed with status: {}", jobName, status);
        
        // Remove from running jobs set
        runningJobExecutionIds.remove(jobExecution.getId());
        
        JobExecutionTracking tracking = trackingRepository.findByJobExecutionId(jobExecution.getId());
        if (tracking != null) {
            tracking.setEndTime(LocalDateTime.now());
            tracking.setStatus(status);
            tracking.setExitCode(jobExecution.getExitStatus().getExitCode());
            tracking.setExitDescription(jobExecution.getExitStatus().getExitDescription());
            tracking.setUpdatedAt(LocalDateTime.now());
            
            if (jobExecution.getFailureExceptions() != null && !jobExecution.getFailureExceptions().isEmpty()) {
                StringBuilder errorDetails = new StringBuilder();
                for (Throwable t : jobExecution.getFailureExceptions()) {
                    errorDetails.append(t.getMessage()).append("\n");
                    for (StackTraceElement element : t.getStackTrace()) {
                        errorDetails.append("    ").append(element.toString()).append("\n");
                    }
                }
                tracking.setErrorDetails(errorDetails.toString());
                
                // Send notification email for failed jobs
                if (appEmailProperties.isAdminNotificationEnabled()) {
                    sendFailureNotification(tracking);
                }
            }
            
            trackingRepository.save(tracking);
        } else {
            log.error("Could not find tracking record for job execution ID: {}", jobExecution.getId());
        }
    }
    
    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        log.info("Application shutdown detected, handling running jobs...");
        
        // Check if there are any running jobs
        if (!runningJobExecutionIds.isEmpty()) {
            log.warn("Found {} jobs still running during shutdown", runningJobExecutionIds.size());
            
            // Process each running job
            for (Long executionId : runningJobExecutionIds) {
                try {
                    // Get the current job execution
                    JobExecution jobExecution = jobExplorer.getJobExecution(executionId);
                    if (jobExecution == null) {
                        log.error("Could not find job execution with ID: {}", executionId);
                        continue;
                    }
                    
                    String jobName = jobExecution.getJobInstance().getJobName();
                    log.info("Handling shutdown for job: {} (ID: {})", jobName, executionId);
                    
                    // Update tracking record
                    JobExecutionTracking tracking = trackingRepository.findByJobExecutionId(executionId);
                    if (tracking != null) {
                        tracking.setEndTime(LocalDateTime.now());
                        tracking.setStatus("STOPPED");
                        tracking.setExitCode("STOPPED");
                        tracking.setExitDescription("Application shutdown while job was running");
                        tracking.setUpdatedAt(LocalDateTime.now());
                        
                        // Send notification
                        if (appEmailProperties.isAdminNotificationEnabled()) {
                            sendFailureNotification(tracking);
                        }
                        
                        trackingRepository.save(tracking);
                        log.info("Updated tracking record for job {} during shutdown", jobName);
                    }
                } catch (Exception e) {
                    log.error("Error handling job during shutdown for execution ID: {}", executionId, e);
                }
            }
        } else {
            log.info("No running jobs found during shutdown");
        }
    }
    
    /**
     * Send failure notification email for a failed job
     * This method is asynchronous to avoid blocking the job completion process
     * 
     * @param tracking The job execution tracking record
     */
    @Async
    @Transactional
    public void sendFailureNotification(JobExecutionTracking tracking) {
        if (tracking == null) {
            log.error("Cannot send notification for null tracking record");
            return;
        }
        
        if (tracking.isNotificationSent()) {
            log.debug("Notification already sent for job: {} (ID: {})", 
                tracking.getJobName(), tracking.getJobExecutionId());
            return;
        }
        
        log.info("Preparing to send failure notification for job: {} (ID: {})", 
            tracking.getJobName(), tracking.getJobExecutionId());
        
        try {
            // Get job-specific recipients if configured
            String recipients = null;
            if (appEmailProperties.getJobSpecific() != null && appEmailProperties.getJobSpecific().containsKey(tracking.getJobName())) {
                recipients = appEmailProperties.getJobSpecific().get(tracking.getJobName()).get("notification-recipients");
                log.debug("Using job-specific recipients for {}: {}", tracking.getJobName(), recipients);
            } else {
                recipients = appEmailProperties.getDefaultRecipients();
                log.debug("Using default recipients for {}: {}", tracking.getJobName(), recipients);
            }
            
            // Send email notification
            emailService.sendJobFailureNotification(
                tracking.getJobName(),
                tracking.getExitDescription(),
                tracking.getErrorDetails(),
                recipients
            );
            
            // Update notification status
            tracking.setNotificationSent(true);
            tracking.setNotificationRecipients(recipients);
            tracking.setUpdatedAt(LocalDateTime.now());
            trackingRepository.save(tracking);
            
            log.info("Successfully sent failure notification for job: {}", tracking.getJobName());
        } catch (MessagingException e) {
            log.error("Failed to send job failure notification for job: " + tracking.getJobName(), e);
        }
    }
    
    /**
     * Get all failed jobs that haven't had notifications sent
     * 
     * @return List of job execution tracking records
     */
    @Transactional(readOnly = true)
    public List<JobExecutionTracking> getFailedJobsWithoutNotification() {
        return trackingRepository.findByStatusAndNotificationSentFalse("FAILED");
    }
    
    /**
     * Resend failure notifications for all failed jobs that haven't been notified yet
     * Useful for recovering from email service outages
     * 
     * @return The number of notifications sent
     */
    @Transactional
    public int resendFailedNotifications() {
        List<JobExecutionTracking> failedJobs = getFailedJobsWithoutNotification();
        log.info("Attempting to resend {} failure notifications", failedJobs.size());
        
        int sentCount = 0;
        for (JobExecutionTracking tracking : failedJobs) {
            try {
                sendFailureNotification(tracking);
                sentCount++;
            } catch (Exception e) {
                log.error("Error resending notification for job: {}", tracking.getJobName(), e);
            }
        }
        
        log.info("Successfully resent {} failure notifications", sentCount);
        return sentCount;
    }
    
    /**
     * Check running jobs and update any that might have been orphaned by 
     * abnormal application shutdown or system crashes
     */
    @Transactional
    public void checkForOrphanedJobs() {
        log.info("Checking for orphaned jobs from previous runs");
        List<JobExecutionTracking> startedJobs = trackingRepository.findByStatus("STARTED");
        
        if (!startedJobs.isEmpty()) {
            log.warn("Found {} potentially orphaned jobs", startedJobs.size());
            
            for (JobExecutionTracking tracking : startedJobs) {
                // Check if the job execution is still running in the job repository
                JobExecution jobExecution = jobExplorer.getJobExecution(tracking.getJobExecutionId());
                
                if (jobExecution == null || !jobExecution.isRunning()) {
                    log.warn("Job {} (ID: {}) appears to be orphaned, marking as failed",
                            tracking.getJobName(), tracking.getJobExecutionId());
                    
                    // Update tracking record
                    tracking.setStatus("FAILED");
                    tracking.setExitCode("UNKNOWN");
                    tracking.setExitDescription("Job appears to have been orphaned by abnormal system shutdown");
                    tracking.setEndTime(LocalDateTime.now());
                    tracking.setUpdatedAt(LocalDateTime.now());
                    trackingRepository.save(tracking);
                    
                    // Send notification
                    if (appEmailProperties.isAdminNotificationEnabled()) {
                        sendFailureNotification(tracking);
                    }
                }
            }
        } else {
            log.info("No orphaned jobs found");
        }
    }
}
