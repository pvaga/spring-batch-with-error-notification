package com.example.batchprocessing.service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${app.email.admin-notification.from}")
    private String defaultFromEmail;

    @Value("${app.email.admin-notification.default-recipients}")
    private String defaultRecipients;
    
    /**
     * Send an email using a Thymeleaf template
     * 
     * @param to Recipients email addresses
     * @param subject Email subject
     * @param templateName Name of the Thymeleaf template file (without extension)
     * @param variables Variables to be passed to the template
     * @throws MessagingException If there is an error sending the email
     */
    public void sendTemplatedEmail(String[] to, String subject, String templateName, Map<String, Object> variables) 
            throws MessagingException {
        // Process template
        Context context = new Context();
        if (variables != null) {
            variables.forEach(context::setVariable);
        }
        String htmlContent = templateEngine.process(templateName, context);
        
        // Send email
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(defaultFromEmail);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);
        
        mailSender.send(message);
        log.info("Sent templated email to {} with subject: {}", Arrays.toString(to), subject);
    }
    
    /**
     * Send notification email about job failure
     * 
     * @param jobName Name of the failed job
     * @param errorMessage Error message
     * @param stackTrace Full stack trace
     * @param recipientOverride Optional specific recipients, if null, default recipients will be used
     * @throws MessagingException If there is an error sending the email
     */
    public void sendJobFailureNotification(String jobName, String errorMessage, String stackTrace, String recipientOverride) 
            throws MessagingException {
        String[] recipients;
        if (recipientOverride != null && !recipientOverride.isBlank()) {
            recipients = recipientOverride.split(",");
        } else {
            recipients = defaultRecipients.split(",");
        }
        
        // Prepare variables for the template
        Map<String, Object> templateVariables = Map.of(
            "jobName", jobName,
            "errorMessage", errorMessage,
            "stackTrace", stackTrace,
            "timestamp", java.time.LocalDateTime.now().toString()
        );
        
        sendTemplatedEmail(
            recipients, 
            "BATCH JOB FAILURE: " + jobName, 
            "job-failure-notification", 
            templateVariables
        );
    }
    
    /**
     * Send a business email as part of a job execution
     * 
     * @param to Recipients
     * @param subject Email subject
     * @param templateName Thymeleaf template name
     * @param variables Template variables
     * @throws MessagingException If there is an error sending the email
     */
    public void sendBusinessEmail(List<String> to, String subject, String templateName, Map<String, Object> variables) 
            throws MessagingException {
        sendTemplatedEmail(
            to.toArray(new String[0]),
            subject,
            templateName,
            variables
        );
    }
}
