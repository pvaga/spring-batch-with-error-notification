package com.example.batchprocessing.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.example.batchprocessing.config.TestMailConfig;

import jakarta.mail.MessagingException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

/**
 * Integration test for EmailService that uses Spring test context
 * with actual configuration and real email sending.
 * 
 * Testing Strategy:
 * - Uses real Spring Boot test context with actual bean wiring
 * - Uses real Thymeleaf template engine to test template processing
 * - Uses real JavaMailSender to send actual emails
 * - Uses actual templates from the test resources folder
 * - Uses test application.yml configuration with test-specific values
 * 
 * This approach tests the full integration of the EmailService with the
 * Spring context, Thymeleaf template engine, and actual email delivery.
 * 
 * NOTE: This test will send actual emails, so ensure the SMTP configuration
 * in application-test.yml is properly set up with valid credentials.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test") // Use test profile with real email configuration
//@Import(TestMailConfig.class) // Import test mail configuration
@Slf4j
public class EmailServiceIntegrationTest {
    
    @Autowired
    private EmailService emailService;
    
    // We're testing with the real TemplateEngine that's autowired into EmailService
    
    @Test
    void testSendJobFailureNotification() throws MessagingException {
        // Act & Assert - Verify the service can send a notification without throwing exceptions
        assertDoesNotThrow(() -> {
            emailService.sendJobFailureNotification(
                "testJob", 
                "Test error message", 
                "Test stack trace", 
                null); // Using default recipients from test profile
        });
        
        // Simply log success since we can't easily verify actual email delivery
        log.info("Successfully tested sending job failure notification to configured recipients");
    }
    
    @Test
    void testSendBusinessEmail() throws MessagingException {
        // Act & Assert - Send an actual business email
        assertDoesNotThrow(() -> {
            emailService.sendBusinessEmail(
                List.of("pra.vaga@gmail.com"),
                "Business Test Subject - " + java.time.LocalDateTime.now(),
                "business-notification",
                Map.of(
                    "testData", "Test Value from Integration Test",
                    "items", List.of("Integration Test Item 1", "Integration Test Item 2")
                )
            );
        });
        
        // Simply log success since we can't easily verify actual email delivery
        log.info("Successfully tested sending business email to configured recipient");
    }
    
    @Test
    void testSendTemplatedEmail() throws MessagingException {
        // Act & Assert - Send an actual templated email
        assertDoesNotThrow(() -> {
            emailService.sendTemplatedEmail(
                new String[]{"pra.vaga@gmail.com"},
                "Test Subject - " + java.time.LocalDateTime.now(),
                "job-failure-notification", // Using existing template
                Map.of("jobName", "testJob", 
                       "errorMessage", "Test error from integration test", 
                       "stackTrace", "Test stack trace from integration test\nLine 2\nLine 3",
                       "timestamp", java.time.LocalDateTime.now().toString())
            );
        });
        
        // Simply log success since we can't easily verify actual email delivery
        log.info("Successfully tested sending templated email to configured recipient");
    }
}
