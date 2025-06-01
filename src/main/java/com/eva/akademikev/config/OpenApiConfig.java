package com.eva.akademikev.config;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Akademikev API")
                        .version("1.0")
                        .description("Akademikev API Documentation"))
                .servers(Arrays.asList(
                        new Server().url("https://api.schkoll.com.tr/"),
                        new Server().url("http://localhost:8082/")));
    }
}
