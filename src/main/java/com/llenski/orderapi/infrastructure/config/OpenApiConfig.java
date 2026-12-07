package com.llenski.orderapi.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI orderApi() {
        return new OpenAPI().info(new Info()
                .title("Order API")
                .version("1.0.0")
                .description("Professional Order Management API — Clean Architecture, SOLID and design patterns.")
                .contact(new Contact()
                        .name("Leandro Lopes da Silva")
                        .url("https://www.linkedin.com/in/leandro-lenski")));
    }
}
