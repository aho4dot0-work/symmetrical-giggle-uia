package com.ec.chat_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Bootstraps the Chat Backend Spring Boot application.
 *
 * <p>Scheduling is enabled for application-managed recurring jobs such as
 * account lifecycle maintenance.
 */
@SpringBootApplication
@EnableScheduling
public class ChatBackendApplication {

    /**
     * Starts the Spring application context and embedded web server.
     *
     * @param args command-line arguments forwarded to Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(ChatBackendApplication.class, args);
    }
}
