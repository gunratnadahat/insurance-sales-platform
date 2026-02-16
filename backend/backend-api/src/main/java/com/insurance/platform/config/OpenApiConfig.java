package com.insurance.platform.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI configuration for API documentation
 */
@Configuration
public class OpenApiConfig {
    
    @Value("${server.port:8080}")
    private String serverPort;
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Insurance Sales Platform API")
                        .version("0.3.0")
                        .description("AI-Assisted Insurance Sales Platform REST API")
                        .contact(new Contact()
                                .name("Insurance Platform Team")
                                .email("support@insurance-platform.com"))
                        .license(new License()
                                .name("Proprietary")
                                .url("https://insurance-platform.com/license")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Local Development Server"),
                        new Server()
                                .url("https://api.insurance-platform.com")
                                .description("Production Server")
                ));
    }
}
