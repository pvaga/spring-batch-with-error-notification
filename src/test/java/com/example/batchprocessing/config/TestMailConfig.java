package com.example.batchprocessing.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

/**
 * Test configuration for mail-related beans.
 * This configuration provides a real JavaMailSender for sending actual test emails.
 * The settings here override any conflicting settings in application-test.yml.
 */
//@TestConfiguration
public class TestMailConfig {

    /**
     * Creates a real JavaMailSender bean for tests that will send actual emails.
     * This allows integration tests to verify the full email delivery pipeline.
     * 
     * Note: Credentials should be set via environment variables in a secure manner.
     * For local testing, you can use application-test.yml values.
     */
    //@Bean
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        
        // Gmail SMTP settings - adjust based on your email provider
        mailSender.setHost("smtp.gmail.com");
        mailSender.setPort(587);
        
        // Use environment variables for credentials - fall back to test values
        String username = System.getenv("MAIL_USERNAME");
        String password = System.getenv("MAIL_PASSWORD");
        
        if (username == null || username.isEmpty()) {
            // Fall back to the values in application-test.yml
            username = "batch-notification@example.com"; // This will be overridden by Spring Boot
        }
        
        if (password == null || password.isEmpty()) {
            // Fall back to the values in application-test.yml
            password = "password"; // This will be overridden by Spring Boot
        }
        
        mailSender.setUsername(username);
        mailSender.setPassword(password);
        
        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.debug", "true");
        
        return mailSender;
    }
}
