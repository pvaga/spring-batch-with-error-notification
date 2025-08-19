package com.example.batchprocessing.mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.batchprocessing.entity.JobExecutionTracking;

/**
 * MyBatis mapper for complex job execution queries that might be inefficient with JPA
 */
@Mapper
public interface JobExecutionMapper {

    /**
     * Get job execution statistics with complex filtering and grouping
     * 
     * @param startDate The start date for filtering job executions
     * @param endDate The end date for filtering job executions
     * @return List of statistics by job name
     */
    List<Map<String, Object>> getJobExecutionStatistics(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    /**
     * Find long-running jobs that might be stuck
     * 
     * @param thresholdMinutes The threshold in minutes to consider a job as "long-running"
     * @return List of potentially stuck job executions
     */
    List<JobExecutionTracking> findPotentiallyStuckJobs(@Param("thresholdMinutes") int thresholdMinutes);
    
    /**
     * Find recurring patterns of job failures
     * This complex query would be difficult to express in JPA
     * 
     * @param jobName Optional job name filter
     * @param days Number of days to analyze
     * @return Failure pattern statistics
     */
    List<Map<String, Object>> analyzeJobFailurePatterns(
            @Param("jobName") String jobName, 
            @Param("days") int days);
}
