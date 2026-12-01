package com.oudhtrade.config;

import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public Map<String, String> apiDocumentationMetadata() {
        return Map.of(
                "title", "OudhTrade Admin Console API",
                "version", "1.0.0",
                "description", "REST API for Document Checklists, Approvals, Versioning, and Audit Logs");
    }
}
