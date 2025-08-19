package com.example.batchprocessing.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.batchprocessing.entity.JobExecutionTracking;

@Repository
public interface JobExecutionTrackingRepository extends JpaRepository<JobExecutionTracking, Long> {
    
    List<JobExecutionTracking> findByJobName(String jobName);
    
    JobExecutionTracking findByJobExecutionId(Long jobExecutionId);
    
    List<JobExecutionTracking> findByStatus(String status);
    
    List<JobExecutionTracking> findByStatusAndNotificationSentFalse(String status);
    
    // Added for JobAnalyticsService
    List<JobExecutionTracking> findByJobNameOrderByStartTimeDesc(String jobName, Pageable pageable);
    
    default List<JobExecutionTracking> findByJobNameOrderByStartTimeDesc(String jobName, int limit) {
        return findByJobNameOrderByStartTimeDesc(jobName, Pageable.ofSize(limit));
    }
}
