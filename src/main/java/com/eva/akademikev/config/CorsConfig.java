package com.eva.akademikev.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(
                        "http://localhost:8000",
                        "http://localhost:8083",
                        "http://localhost:3000",
                        "android-app://com.sorudunyasi.app",
                        "ios-app://com.sorudunyasi.app",
                        "https://api.schkoll.com.tr",
                        "https://akademikev.com/",
                        "https://www.akademikev.com/"
                        )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
