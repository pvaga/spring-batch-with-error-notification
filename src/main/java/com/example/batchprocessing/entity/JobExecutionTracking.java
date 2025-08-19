package com.example.batchprocessing.entity;
    
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "job_execution_tracking")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobExecutionTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    
    @Column(name = "job_name", nullable = false, length = 100)
    private String jobName;
    
    @Column(name = "job_execution_id", nullable = false, unique = true)
    private Long jobExecutionId;
    
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @Column(name = "status", length = 20)
    private String status;
    
    @Column(name = "exit_code", length = 10)
    private String exitCode;
    
    @Column(name = "exit_description", length = 255)
    private String exitDescription;
    
    @Lob
    @Column(name = "error_details", length = 10000)
    private String errorDetails;
    
    @Column(name = "notification_sent", nullable = false, columnDefinition = "boolean default false")
    private boolean notificationSent;
    
    @Column(name = "notification_recipients", length = 500)
    private String notificationRecipients;

}
