package com.artsybysam.api.controller;

import com.artsybysam.api.service.GoogleAppsScriptService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/google-script")
public class GoogleScriptController {
    private final GoogleAppsScriptService googleAppsScriptService;
    public GoogleScriptController(GoogleAppsScriptService googleAppsScriptService) {
        this.googleAppsScriptService = googleAppsScriptService;
    }
    @GetMapping("/test")
    public ResponseEntity<String> testConnection() {
        return ResponseEntity.ok(googleAppsScriptService.testConnection());
    }
}
