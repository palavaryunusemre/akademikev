package com.eva.akademikev.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    @Value("${app.upload.dir:/var/app/images}")
    private String uploadDir;

    @Value("${app.image.url-prefix:/images}")
    private String imageUrlPrefix;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Dosya sistemindeki resimleri "/images/**" URL'i ile erişilebilir yap
        Path uploadPath = Paths.get(uploadDir);
        String resourcePath = uploadPath.toFile().getAbsolutePath();

        if (!resourcePath.endsWith("/")) {
            resourcePath = resourcePath + "/";
        }

        registry.addResourceHandler(imageUrlPrefix + "/**")
                .addResourceLocations("file:" + resourcePath);
    }
}
