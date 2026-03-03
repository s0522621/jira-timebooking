package com.timetracker.controller;

import com.timetracker.config.JiraConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/jira")
@RequiredArgsConstructor
public class JiraProxyController {

    private final JiraConfig jiraConfig;
    private final WebClient  webClient;

    // ── GET ──────────────────────────────────────────────────────────────────
    @GetMapping("/**")
    public ResponseEntity<?> proxyGet(@RequestParam Map<String, String> params,
                                      jakarta.servlet.http.HttpServletRequest request) {
        if (!jiraConfig.isConfigured()) {
            return notConfigured();
        }

        String path = extractJiraPath(request.getRequestURI());
        String query = request.getQueryString() != null ? "?" + request.getQueryString() : "";
        String url = jiraConfig.getBaseUrl() + path + query;

        log.debug("GET {}", url);

        try {
            String body = webClient.get()
                    .uri(url)
                    .header("Authorization", jiraConfig.getAuthHeader())
                    .header("Accept", "application/json")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body);

        } catch (WebClientResponseException e) {
            log.error("Jira GET error {}: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return ResponseEntity.status(e.getStatusCode())
                    .body(Map.of("error", e.getResponseBodyAsString()));
        }
    }

    // ── POST ─────────────────────────────────────────────────────────────────
    @PostMapping("/**")
    public ResponseEntity<?> proxyPost(@RequestBody(required = false) String requestBody,
                                       jakarta.servlet.http.HttpServletRequest request) {
        if (!jiraConfig.isConfigured()) {
            return notConfigured();
        }

        String path = extractJiraPath(request.getRequestURI());
        String query = request.getQueryString() != null ? "?" + request.getQueryString() : "";
        String url = jiraConfig.getBaseUrl() + path + query;

        log.debug("POST {}", url);

        try {
            String body = webClient.method(HttpMethod.POST)
                    .uri(url)
                    .header("Authorization", jiraConfig.getAuthHeader())
                    .header("Accept", "application/json")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody != null ? requestBody : "{}")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body);

        } catch (WebClientResponseException e) {
            log.error("Jira POST error {}: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return ResponseEntity.status(e.getStatusCode())
                    .body(Map.of("error", e.getResponseBodyAsString()));
        }
    }

    // ── PUT ──────────────────────────────────────────────────────────────────
    @PutMapping("/**")
    public ResponseEntity<?> proxyPut(@RequestBody(required = false) String requestBody,
                                      jakarta.servlet.http.HttpServletRequest request) {
        if (!jiraConfig.isConfigured()) {
            return notConfigured();
        }

        String path = extractJiraPath(request.getRequestURI());
        String url = jiraConfig.getBaseUrl() + path;

        log.debug("PUT {}", url);

        try {
            String body = webClient.method(HttpMethod.PUT)
                    .uri(url)
                    .header("Authorization", jiraConfig.getAuthHeader())
                    .header("Accept", "application/json")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody != null ? requestBody : "{}")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body);

        } catch (WebClientResponseException e) {
            log.error("Jira PUT error {}: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return ResponseEntity.status(e.getStatusCode())
                    .body(Map.of("error", e.getResponseBodyAsString()));
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private String extractJiraPath(String requestUri) {
        // /api/jira/rest/api/3/... → /rest/api/3/...
        String prefix = "/api/jira";
        return requestUri.startsWith(prefix) ? requestUri.substring(prefix.length()) : requestUri;
    }

    private ResponseEntity<?> notConfigured() {
        return ResponseEntity.status(503)
                .body(Map.of("error", "Jira nicht konfiguriert. Bitte zuerst POST /api/config aufrufen."));
    }
}
