package com.artsybysam.api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GoogleAppsScriptService {
    private final RestClient restClient;
    private final String scriptUrl;
    public GoogleAppsScriptService(RestClient.Builder builder,
            @Value("${google.script.url:}") String scriptUrl) {
        this.restClient = builder.build();
        this.scriptUrl = scriptUrl;
    }
    public String testConnection() {
        if (scriptUrl == null || scriptUrl.isBlank()) {
            throw new IllegalStateException("Google Apps Script URL is not configured. Set GOOGLE_SCRIPT_URL.");
        }
        return restClient.get().uri(scriptUrl).retrieve().body(String.class);
    }
}
