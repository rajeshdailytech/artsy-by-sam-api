package com.artsybysam.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @Operation(
            summary = "Check API health",
            description = "Returns a lightweight application health response.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Application is running",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = HealthResponse.class),
                            examples = @ExampleObject(value = """
                                    {"status":"UP","application":"artsy-by-sam-api"}
                                    """)))
    })
    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "application", "artsy-by-sam-api");
    }

    @Schema(name = "HealthResponse", description = "Application health response")
    private static class HealthResponse {
        @Schema(example = "UP")
        public String status;

        @Schema(example = "artsy-by-sam-api")
        public String application;
    }
}
