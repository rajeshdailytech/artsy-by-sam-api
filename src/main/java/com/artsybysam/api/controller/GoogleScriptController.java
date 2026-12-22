package com.artsybysam.api.controller;

import com.artsybysam.api.service.GoogleAppsScriptService;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

    @Operation(
            summary = "Test Google Apps Script connection",
            description = "Calls the configured Google Apps Script Web App URL without an action parameter.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Apps Script responded successfully",
                    content = @Content(schema = @Schema(type = "string"))),
            @ApiResponse(responseCode = "500", description = "Apps Script URL is missing or the upstream request failed")
    })
    @GetMapping("/google-script/test")
    public ResponseEntity<String> testConnection() {
        return ResponseEntity.ok(googleAppsScriptService.testConnection());
    }

    @Operation(
            summary = "List gallery folders",
            description = "Retrieves the gallery folder listing returned by the configured Apps Script integration.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Folder listing returned",
                    content = @Content(schema = @Schema(type = "object", additionalProperties = true))),
            @ApiResponse(responseCode = "500", description = "Apps Script is not configured or returned an error")
    })
    @GetMapping("/folders")
    public ResponseEntity<JsonNode> getFolders() {
        return ResponseEntity.ok(googleAppsScriptService.getFolders());
    }

    @Operation(
            summary = "List media in a Drive folder",
            description = "Retrieves image/video metadata for the supplied Google Drive folder ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Media listing returned",
                    content = @Content(schema = @Schema(type = "object", additionalProperties = true))),
            @ApiResponse(responseCode = "400", description = "The folderId parameter is missing or blank"),
            @ApiResponse(responseCode = "500", description = "Apps Script is not configured or returned an error")
    })
    @GetMapping("/images")
    public ResponseEntity<JsonNode> getImages(
            @Parameter(description = "Google Drive folder ID, not the complete sharing URL", required = true,
                    example = "1AbCdEfGhIjKlMnOpQrStUvWxYz")
            @RequestParam String folderId) {
        return ResponseEntity.ok(googleAppsScriptService.getImages(folderId));
    }

    @Operation(
            summary = "Get website settings",
            description = "Retrieves website settings from the configured Apps Script integration.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Website settings returned",
                    content = @Content(schema = @Schema(type = "object", additionalProperties = true))),
            @ApiResponse(responseCode = "500", description = "Apps Script is not configured or returned an error")
    })
    @GetMapping("/settings")
    public ResponseEntity<JsonNode> getSettings() {
        return ResponseEntity.ok(googleAppsScriptService.getSettings());
    }
}
