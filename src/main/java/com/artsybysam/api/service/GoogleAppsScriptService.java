package com.artsybysam.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Service
public class GoogleAppsScriptService {
    private final RestClient restClient;
    private final String scriptUrl;

    public GoogleAppsScriptService(
            RestClient.Builder builder,
            @Value("${google.script.url:}") String scriptUrl) {
        this.restClient = builder.build();
        this.scriptUrl = scriptUrl;
    }

    public String testConnection() {
        if (scriptUrl == null || scriptUrl.isBlank()) {
            throw new IllegalStateException(
                    "Google Apps Script URL is not configured. Set GOOGLE_SCRIPT_URL.");
        }
        return restClient.get().uri(scriptUrl).retrieve().body(String.class);
    }

    @Cacheable(cacheNames = "galleryFolders", sync = true)
    public JsonNode getFolders() {
        return get("folders", null);
    }

    @Cacheable(cacheNames = "galleryImages", key = "#folderId", sync = true)
    public JsonNode getImages(String folderId) {
        if (folderId == null || folderId.isBlank()) {
            throw new IllegalArgumentException("Query parameter 'folderId' is required.");
        }
        return get("images", folderId);
    }

    @Cacheable(cacheNames = "gallerySettings", sync = true)
    public JsonNode getSettings() {
        return get("settings", null);
    }

    private JsonNode get(String action, String folderId) {
        if (scriptUrl == null || scriptUrl.isBlank()) {
            throw new IllegalStateException(
                    "Google Apps Script URL is not configured. Set GOOGLE_SCRIPT_URL.");
        }

        UriComponentsBuilder uriBuilder = UriComponentsBuilder
                .fromUriString(scriptUrl)
                .queryParam("action", action);

        if (folderId != null) {
            uriBuilder.queryParam("folderId", folderId);
        }

        URI uri = uriBuilder.build().encode().toUri();
        JsonNode response = restClient.get()
                .uri(uri)
                .retrieve()
                .body(JsonNode.class);

        if (response != null && response.has("error")) {
            throw new IllegalStateException(
                    "Google Apps Script error: " + response.path("error").asText());
        }
        return response;
    }
}
