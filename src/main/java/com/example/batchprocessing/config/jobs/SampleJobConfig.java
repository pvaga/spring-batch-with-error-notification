package com.example.batchprocessing.config.jobs;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.example.batchprocessing.service.DocumentService;
import com.example.batchprocessing.service.EmailService;
import com.example.batchprocessing.service.JobTrackingService;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.mail.MessagingException;

@Configuration
public class SampleJobConfig {

    @Autowired
    private JobRepository jobRepository;
    
    @Autowired
    private PlatformTransactionManager transactionManager;
    
    @Autowired
    private JobTrackingService jobTrackingService;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private DocumentService documentService;
    
    @Bean
    public Job sampleJob1() {
        return new JobBuilder("sampleJob1", jobRepository)
                .listener(jobTrackingService)
                .start(sampleStep1())
                .build();
    }
    
    @Bean
    public Step sampleStep1() {
        return new StepBuilder("sampleStep1", jobRepository)
                .<String, String>chunk(10, transactionManager)
                .reader(sampleReader())
                .processor(sampleProcessor())
                .writer(sampleWriter())
                .build();
    }
    
    @Bean
    @StepScope
    public ItemReader<String> sampleReader() {
        return new ListItemReader<>(Arrays.asList(
                "Data 1", "Data 2", "Data 3", "Data 4", "Data 5",
                "Data 6", "Data 7", "Data 8", "Data 9", "Data 10"));
    }
    
    @Bean
    @StepScope
    public ItemProcessor<String, String> sampleProcessor() {
        return item -> {
            // Simulate processing
            return "Processed: " + item;
        };
    }
    
    @Bean
    @StepScope
    public ItemWriter<String> sampleWriter() {
        return items -> {
            for (String item : items) {
                // Write to console for demo purposes
                System.out.println("Writing: " + item);
            }
            
            // Generate a document for demo purposes
            try {
                Map<String, Object> documentData = new HashMap<>();
                documentData.put("items", items);
                documentData.put("timestamp", java.time.LocalDateTime.now().toString());
                
                byte[] document = documentService.generateDocument("sample-report", documentData);
                System.out.println("Generated document of size: " + document.length + " bytes");
                
                // Send notification email with the processed data
                Map<String, Object> emailVars = new HashMap<>();
                emailVars.put("items", items);
                emailVars.put("timestamp", java.time.LocalDateTime.now().toString());
                
                emailService.sendBusinessEmail(
                        List.of("business-user@example.com"), 
                        "Sample Job 1 - Completed", 
                        "business-notification", 
                        emailVars);
            } catch (MessagingException e) {
                throw new RuntimeException("Failed to send business email", e);
            } catch (Exception e) {
                // For demo purposes, we won't fail the job if document generation fails
                System.err.println("Document generation failed: " + e.getMessage());
            }
        };
    }
    
    @Bean
    public Job sampleJob2() {
        return new JobBuilder("sampleJob2", jobRepository)
                .listener(jobTrackingService)
                .start(sampleStep2())
                .build();
    }
    
    @Bean
    public Step sampleStep2() {
        return new StepBuilder("sampleStep2", jobRepository)
                .<Integer, Integer>chunk(5, transactionManager)
                .reader(sampleReader2())
                .processor(sampleProcessor2())
                .writer(sampleWriter2())
                .build();
    }
    
    @Bean
    @StepScope
    public ItemReader<Integer> sampleReader2() {
        return new ListItemReader<>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10));
    }
    
    @Bean
    @StepScope
    public ItemProcessor<Integer, Integer> sampleProcessor2() {
        return item -> {
            // Simulate processing - multiply by 10
            return item * 10;
        };
    }
    
    @Bean
    @StepScope
    public ItemWriter<Integer> sampleWriter2() {
        return items -> {
            for (Integer item : items) {
                System.out.println("Writing integer: " + item);
            }
        };
    }
}
