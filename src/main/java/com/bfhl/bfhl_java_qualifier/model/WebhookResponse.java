package com.bfhl.bfhl_java_qualifier.model;

import lombok.Data;

@Data
public class WebhookResponse {
    private String webhook;
    private String accessToken;
}