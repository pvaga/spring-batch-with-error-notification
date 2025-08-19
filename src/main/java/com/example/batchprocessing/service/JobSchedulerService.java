package com.example.batchprocessing.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameter;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.configuration.JobRegistry;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.NoSuchJobException;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class JobSchedulerService {

    @Autowired
    private JobLauncher jobLauncher;
    
    @Autowired
    private JobRegistry jobRegistry;
    
    private Map<String, String> jobSchedules = new HashMap<>();
    
    /**
     * Runs scheduled jobs based on cron expressions
     */
    @Scheduled(cron = "0 */5 * * * *") // Check every 5 minutes
    public void runScheduledJobs() {
        Date now = new Date();
        jobSchedules.forEach((jobName, cronExpression) -> {
            // In a real app, you would check if the job should run based on the cron expression
            // For now we'll just log that we would check
            log.debug("Checking if job '{}' should run according to schedule: {}", jobName, cronExpression);
        });
    }
    
    /**
     * Manually trigger a job execution with parameters
     * 
     * @param jobName The name of the job to run
     * @param parameters Job parameters
     * @return The job execution
     * @throws JobExecutionException If the job execution fails
     */
    public JobExecution runJob(String jobName, Map<String, JobParameter<?>> parameters) throws Exception {
        try {
            Job job = jobRegistry.getJob(jobName);
            
            // Add a timestamp parameter to make the job parameters unique
            JobParametersBuilder builder = new JobParametersBuilder();
            if (parameters != null) {
                parameters.forEach(builder::addJobParameter);
            }
            builder.addLong("timestamp", System.currentTimeMillis());
            
            JobParameters jobParameters = builder.toJobParameters();
            log.info("Starting job '{}' with parameters: {}", jobName, parameters);
            
            return jobLauncher.run(job, jobParameters);
        } catch (NoSuchJobException e) {
            log.error("Job '{}' not found in registry", jobName);
            throw new RuntimeException("Job not found: " + jobName, e);
        } catch (JobExecutionAlreadyRunningException | JobRestartException 
                | JobInstanceAlreadyCompleteException | JobParametersInvalidException e) {
            log.error("Error executing job '{}'", jobName, e);
            throw e;
        }
    }
    
    /**
     * Schedule a job to run according to a cron expression
     * 
     * @param jobName The name of the job
     * @param cronExpression The cron expression
     */
    public void scheduleJob(String jobName, String cronExpression) {
        jobSchedules.put(jobName, cronExpression);
        log.info("Scheduled job '{}' with cron expression: {}", jobName, cronExpression);
    }
    
    /**
     * Unschedule a job
     * 
     * @param jobName The name of the job to unschedule
     */
    public void unscheduleJob(String jobName) {
        jobSchedules.remove(jobName);
        log.info("Unscheduled job '{}'", jobName);
    }
    
    /**
     * Check if a job is scheduled
     * 
     * @param jobName The name of the job
     * @return True if the job is scheduled, false otherwise
     */
    public boolean isJobScheduled(String jobName) {
        return jobSchedules.containsKey(jobName);
    }
    
    /**
     * Get the cron expression for a scheduled job
     * 
     * @param jobName The name of the job
     * @return The cron expression, or null if the job is not scheduled
     */
    public String getJobSchedule(String jobName) {
        return jobSchedules.get(jobName);
    }
}
