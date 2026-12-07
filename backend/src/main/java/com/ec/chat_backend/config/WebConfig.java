package com.ec.chat_backend.config;

import jakarta.servlet.MultipartConfigElement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures servlet-level web infrastructure that is not supplied by the defaults.
 */
@Configuration
public class WebConfig {

    /**
     * Creates the multipart upload limits used by the servlet container.
     *
     * <p>Both the maximum individual file size and maximum request size are 10 MiB.
     * @return multipart configuration with a 10 MiB file and request limit
     */
    @Bean
    public MultipartConfigElement multipartConfigElement() {
        // location, maxFileSize, maxRequestSize, fileSizeThreshold
        // 10MB = 10 * 1024 * 1024 = 10485760 bytes
        return new MultipartConfigElement("", 10485760L, 10485760L, 0);
    }
}
