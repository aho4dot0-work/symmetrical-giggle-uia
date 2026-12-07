package com.ec.chat_backend.e2e;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class TestUtils {

    public static String randomEmail(String prefix) {
        return prefix + "+" + System.currentTimeMillis() + "@example.com";
    }

    public static Map<String, Object> registerUser(String email, String password, String displayName) {
        Response r = given()
                .contentType(ContentType.JSON)
                .body(Map.of("email", email, "password", password, "displayName", displayName))
                .when().post("/api/v1/auth/register")
                .then().statusCode(201)
                .extract().response();
        return r.as(Map.class);
    }

    public static Map<String, Object> loginUser(String email, String password) {
        Response r = given()
                .contentType(ContentType.JSON)
                .body(Map.of("email", email, "password", password))
                .when().post("/api/v1/auth/login")
                .then().statusCode(200)
                .extract().response();
        return r.as(Map.class);
    }

    public static Map<String, Object> refreshToken(String refreshToken) {
        Response r = given()
                .contentType(ContentType.JSON)
                .body(Map.of("refreshToken", refreshToken))
                .when().post("/api/v1/auth/refresh")
                .then().statusCode(200)
                .extract().response();
        return r.as(Map.class);
    }
}
