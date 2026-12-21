package com.artsybysam.api.controller;

import com.artsybysam.api.service.GoogleAppsScriptService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class GoogleScriptController {
    private final GoogleAppsScriptService googleAppsScriptService;

    public GoogleScriptController(GoogleAppsScriptService googleAppsScriptService) {
        this.googleAppsScriptService = googleAppsScriptService;
    }

    @GetMapping("/google-script/test")
    public ResponseEntity<String> testConnection() {
        return ResponseEntity.ok(googleAppsScriptService.testConnection());
    }

    @GetMapping("/folders")
    public ResponseEntity<JsonNode> getFolders() {
        return ResponseEntity.ok(googleAppsScriptService.getFolders());
    }

    @GetMapping("/images")
    public ResponseEntity<JsonNode> getImages(@RequestParam String folderId) {
        return ResponseEntity.ok(googleAppsScriptService.getImages(folderId));
    }

    @GetMapping("/settings")
    public ResponseEntity<JsonNode> getSettings() {
        return ResponseEntity.ok(googleAppsScriptService.getSettings());
    }
}
