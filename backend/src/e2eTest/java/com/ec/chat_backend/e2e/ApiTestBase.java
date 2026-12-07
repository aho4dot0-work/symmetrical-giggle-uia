package com.ec.chat_backend.e2e;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;

import java.net.URI;

public class ApiTestBase {

    protected static String baseUrl;

    @BeforeAll
    public static void setup() throws Exception {
        baseUrl = System.getProperty("baseUrl", System.getenv().getOrDefault("BASE_URL", "http://localhost:8081"));
        URI uri = new URI(baseUrl);
        RestAssured.baseURI = uri.getScheme() + "://" + uri.getHost();
        if (uri.getPort() != -1) RestAssured.port = uri.getPort();
        else RestAssured.port = uri.getScheme().equals("https") ? 443 : 80;
    }
}
