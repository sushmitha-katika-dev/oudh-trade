package com.oudhtrade.admin.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI oudhTradeOpenApi() {
        return new OpenAPI().info(new Info().title("OudhTrade Admin API").version("1.0"));
    }
}
