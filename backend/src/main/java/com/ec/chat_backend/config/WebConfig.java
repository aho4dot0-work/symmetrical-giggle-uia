package com.ec.chat_backend.config;

import jakarta.servlet.MultipartConfigElement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WebConfig {

    @Bean
    public MultipartConfigElement multipartConfigElement() {
        // location, maxFileSize, maxRequestSize, fileSizeThreshold
        // 10MB = 10 * 1024 * 1024 = 10485760 bytes
        return new MultipartConfigElement("", 10485760L, 10485760L, 0);
    }
}
