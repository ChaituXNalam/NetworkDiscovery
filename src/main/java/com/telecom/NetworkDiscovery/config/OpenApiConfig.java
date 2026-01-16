package com.telecom.NetworkDiscovery.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI networkDiscoveryOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Telecom Network Discovery API")
                        .description("API for Inventory, Planner, Technician, and Support modules")
                        .version("1.0.0"));
    }
}