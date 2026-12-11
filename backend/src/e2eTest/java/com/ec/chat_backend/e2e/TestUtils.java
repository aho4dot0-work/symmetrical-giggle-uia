package com.ec.chat_backend.e2e;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.Locale;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;

public class TestUtils {

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String MAILPIT_API_URL = System.getenv()
            .getOrDefault("MAILPIT_API_URL", "http://localhost:8025")
            .replaceAll("/+$", "");
    private static final Pattern VERIFICATION_TOKEN_PATTERN = Pattern.compile(
            "verify-email\\?token=([^&\\s\\\"'<>]+)");

    public static String randomEmail(String prefix) {
        return prefix + "+" + System.currentTimeMillis() + "@example.com";
    }

    public static Map<String, Object> registerUser(String email, String password, String displayName) {
        Response response = given()
                .contentType(ContentType.JSON)
                .body(Map.of("email", email, "password", password, "displayName", displayName))
                .when().post("/api/v1/auth/register")
                .then().statusCode(201)
                .extract().response();
        Map<String, Object> account = response.as(Map.class);
        if (account.get("userAccountId") == null) {
            throw new AssertionError("Registration response did not include userAccountId for " + email);
        }
        try {
            verifyRegisteredEmail(email);
        } catch (Exception exception) {
            throw new AssertionError("Could not verify the registration email for " + email, exception);
        }
        return account;
    }

    private static void verifyRegisteredEmail(String email) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(45).toNanos();
        while (System.nanoTime() < deadline) {
            HttpRequest messagesRequest = HttpRequest.newBuilder()
                    .uri(URI.create(MAILPIT_API_URL + "/api/v1/search?query=" + URLEncoder.encode("to:" + email.toLowerCase(Locale.ROOT), StandardCharsets.UTF_8)))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();
            HttpResponse<String> messagesResponse = HTTP_CLIENT.send(
                    messagesRequest, HttpResponse.BodyHandlers.ofString());
            if (messagesResponse.statusCode() == 200) {
                JsonNode messages = OBJECT_MAPPER.readTree(messagesResponse.body()).path("messages");
                for (JsonNode message : messages) {
                    String messageId = message.path("ID").asText(message.path("Id").asText(""));
                    if (messageId.isBlank()) {
                        continue;
                    }
                    String token = readVerificationToken(messageId);
                    if (token != null) {
                        given()
                                .contentType(ContentType.JSON)
                                .body(Map.of("verificationToken", token))
                                .when().post(ApiTestBase.baseUrl + "/api/v1/auth/verify-email")
                                .then().statusCode(204);
                        return;
                    }
                }
            }
            Thread.sleep(250);
        }
        throw new AssertionError("No verification email arrived in Mailpit for " + email);
    }

    private static String readVerificationToken(String messageId) throws Exception {
        HttpRequest detailRequest = HttpRequest.newBuilder()
                .uri(URI.create(MAILPIT_API_URL + "/api/v1/message/" + messageId))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        HttpResponse<String> detailResponse = HTTP_CLIENT.send(
                detailRequest, HttpResponse.BodyHandlers.ofString());
        if (detailResponse.statusCode() != 200) {
            return null;
        }
        JsonNode detail = OBJECT_MAPPER.readTree(detailResponse.body());
        String body = detail.path("Text").asText("") + "\\n" + detail.path("HTML").asText("");
        Matcher matcher = VERIFICATION_TOKEN_PATTERN.matcher(body);
        if (!matcher.find()) {
            return null;
        }
        return URLDecoder.decode(matcher.group(1), StandardCharsets.UTF_8);
    }

    public static Map<String, Object> getJson(String path, String accessToken) {
        String url = path.startsWith("http://") || path.startsWith("https://")
                ? path
                : ApiTestBase.baseUrl + path;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();
        try {
            HttpResponse<String> response = HTTP_CLIENT.send(
                    request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new AssertionError("GET " + path + " returned HTTP "
                        + response.statusCode() + ": " + response.body());
            }
            return OBJECT_MAPPER.readValue(response.body(), Map.class);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new AssertionError("GET " + path + " was interrupted", exception);
        } catch (Exception exception) {
            throw new AssertionError("GET " + path + " failed", exception);
        }
    }

    public static Map<String, Object> searchUsers(String accessToken, String query) {
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
        return getJson("/api/v1/social/users/search?q=" + encodedQuery, accessToken);
    }

    public static Map<String, Object> loginUser(String email, String password) {
        Response response = given()
                .contentType(ContentType.JSON)
                .body(Map.of("email", email, "password", password))
                .when().post("/api/v1/auth/login")
                .then().statusCode(200)
                .extract().response();
        Map<String, Object> authentication = response.as(Map.class);
        if (authentication.get("accessToken") == null || authentication.get("refreshToken") == null) {
            throw new AssertionError("Login response did not include authentication tokens for " + email);
        }
        return authentication;
    }

    public static void delete(String path, String accessToken, int expectedStatus) {
        String url = path.startsWith("http://") || path.startsWith("https://")
                ? path
                : ApiTestBase.baseUrl + path;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", "Bearer " + accessToken)
                .DELETE()
                .build();
        try {
            HttpResponse<String> response = HTTP_CLIENT.send(
                    request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != expectedStatus) {
                throw new AssertionError("DELETE " + path + " returned HTTP "
                        + response.statusCode() + ": " + response.body());
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new AssertionError("DELETE " + path + " was interrupted", exception);
        } catch (Exception exception) {
            throw new AssertionError("DELETE " + path + " failed", exception);
        }
    }

    public static Map<String, Object> refreshToken(String refreshToken) {
        Response response = given()
                .contentType(ContentType.JSON)
                .body(Map.of("refreshToken", refreshToken))
                .when().post("/api/v1/auth/refresh")
                .then().statusCode(200)
                .extract().response();
        return response.as(Map.class);
    }
}
