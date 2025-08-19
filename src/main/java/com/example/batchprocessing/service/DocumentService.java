package com.example.batchprocessing.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.Map;

@Service
@Slf4j
public class DocumentService {

    private final RestTemplate restTemplate;
    
    @Value("${app.document.api.base-url}")
    private String baseUrl;
    
    @Value("${app.document.api.auth-token}")
    private String authToken;
    
    @Autowired
    public DocumentService(RestTemplateBuilder restTemplateBuilder, 
                          @Value("${app.document.api.connect-timeout}") int connectTimeout,
                          @Value("${app.document.api.read-timeout}") int readTimeout) {
        this.restTemplate = restTemplateBuilder
            .setConnectTimeout(Duration.ofMillis(connectTimeout))
            .setReadTimeout(Duration.ofMillis(readTimeout))
            .build();
    }
    
    /**
     * Generate a document using the document generation API
     * 
     * @param documentType The type of document to generate
     * @param documentData The data to use for document generation
     * @return The generated document content as byte array
     */
    public byte[] generateDocument(String documentType, Map<String, Object> documentData) {
        log.info("Generating document of type: {}", documentType);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + authToken);
        
        // Create request payload
        Map<String, Object> requestPayload = Map.of(
            "documentType", documentType,
            "data", documentData
        );
        
        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestPayload, headers);
        
        // Make API call
        String url = baseUrl + "/generate";
        ResponseEntity<byte[]> response = restTemplate.exchange(
            url,
            HttpMethod.POST,
            requestEntity,
            byte[].class
        );
        
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            log.info("Document generated successfully, size: {} bytes", response.getBody().length);
            return response.getBody();
        } else {
            log.error("Failed to generate document. Status: {}", response.getStatusCode());
            throw new RuntimeException("Document generation failed with status: " + response.getStatusCode());
        }
    }
}
