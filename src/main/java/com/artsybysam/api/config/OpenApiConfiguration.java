package com.artsybysam.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI artsyBySamOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Artsy By Sam API")
                        .description("""
                                REST APIs for the Artsy By Sam website.
                                Gallery media and website settings are currently retrieved
                                through the configured Google Apps Script integration.
                                """)
                        .version("v1")
                        .contact(new Contact()
                                .name("Artsy By Sam")));
    }
}
