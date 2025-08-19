package com.example.batchprocessing.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@ConfigurationProperties(prefix = "app.email")
public class AppEmailProperties {
    private boolean adminNotificationEnabled;
    private String from;
    private String defaultRecipients;
    private Map<String, Map<String, String>> jobSpecific;

    public boolean isAdminNotificationEnabled() {
        return adminNotificationEnabled;
    }
    public void setAdminNotificationEnabled(boolean adminNotificationEnabled) {
        this.adminNotificationEnabled = adminNotificationEnabled;
    }
    public String getFrom() {
        return from;
    }
    public void setFrom(String from) {
        this.from = from;
    }
    public String getDefaultRecipients() {
        return defaultRecipients;
    }
    public void setDefaultRecipients(String defaultRecipients) {
        this.defaultRecipients = defaultRecipients;
    }
    public Map<String, Map<String, String>> getJobSpecific() {
        return jobSpecific;
    }
    public void setJobSpecific(Map<String, Map<String, String>> jobSpecific) {
        this.jobSpecific = jobSpecific;
    }
}
