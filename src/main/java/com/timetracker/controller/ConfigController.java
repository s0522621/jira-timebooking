package com.timetracker.controller;

import com.timetracker.config.JiraConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class ConfigController {

    private final JiraConfig jiraConfig;

    @PostMapping
    public ResponseEntity<?> saveConfig(@RequestBody Map<String, String> body) {
        String url   = body.get("url");
        String email = body.get("email");
        String token = body.get("token");

        if (url == null || email == null || token == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "url, email und token sind erforderlich"));
        }

        jiraConfig.setUrl(url);
        jiraConfig.setEmail(email);
        jiraConfig.setToken(token);

        return ResponseEntity.ok(Map.of("message", "Konfiguration gespeichert"));
    }

    @GetMapping
    public ResponseEntity<?> getConfig() {
        return ResponseEntity.ok(Map.of(
            "configured", jiraConfig.isConfigured(),
            "url",   jiraConfig.getUrl()   != null ? jiraConfig.getUrl()   : "",
            "email", jiraConfig.getEmail() != null ? jiraConfig.getEmail() : ""
            // token wird nicht zurückgegeben
        ));
    }
}
