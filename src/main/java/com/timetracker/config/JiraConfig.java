package com.timetracker.config;

import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.Base64;

@Data
@Component
public class JiraConfig {

    private String url;
    private String email;
    private String token;

    public boolean isConfigured() {
        return url != null && !url.isBlank()
            && email != null && !email.isBlank()
            && token != null && !token.isBlank();
    }

    public String getAuthHeader() {
        String creds = email + ":" + token;
        return "Basic " + Base64.getEncoder().encodeToString(creds.getBytes());
    }

    public String getBaseUrl() {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
