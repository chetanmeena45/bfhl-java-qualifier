package com.bfhl.bfhl_java_qualifier.service;

import com.bfhl.bfhl_java_qualifier.model.WebhookResponse;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class QualifierRunner implements CommandLineRunner {

    private final RestTemplate restTemplate;

    public QualifierRunner(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }

    @Override
    public void run(String... args) {
        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "John Doe");
        requestBody.put("regNo", "REG12347");
        requestBody.put("email", "john@example.com");

        HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);
        ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(generateUrl, request, WebhookResponse.class);

        WebhookResponse resp = response.getBody();
        if (resp == null || resp.getWebhook() == null || resp.getAccessToken() == null) {
            System.out.println("Webhook generation failed");
            return;
        }

        String webhookUrl = resp.getWebhook();
        String accessToken = resp.getAccessToken();

        String finalQuery = "SELECT * FROM employees WHERE salary > 50000;"; // Replace with actual SQL

        HttpHeaders answerHeaders = new HttpHeaders();
        answerHeaders.setContentType(MediaType.APPLICATION_JSON);
        answerHeaders.setBearerAuth(accessToken);

        Map<String, String> answerBody = new HashMap<>();
        answerBody.put("finalQuery", finalQuery);

        HttpEntity<Map<String, String>> answerRequest = new HttpEntity<>(answerBody, answerHeaders);

        try {
            ResponseEntity<String> answerResponse = restTemplate.postForEntity(webhookUrl, answerRequest, String.class);
            System.out.println("Submission status: " + answerResponse.getStatusCode());
            System.out.println("Response: " + answerResponse.getBody());
        } catch (Exception e) {
            System.out.println("Submission failed: " + e.getMessage());
        }
    }
}