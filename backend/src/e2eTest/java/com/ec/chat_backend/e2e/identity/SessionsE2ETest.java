package com.ec.chat_backend.e2e.identity;

import com.ec.chat_backend.e2e.ApiTestBase;
import com.ec.chat_backend.e2e.TestUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class SessionsE2ETest extends ApiTestBase {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Test
    public void listAndRevokeSession() throws IOException, InterruptedException {
        String email = TestUtils.randomEmail("sessions");
        String password = "P@ssw0rd!23";

        TestUtils.registerUser(email, password, "Sessions User");
        Map<String,Object> login = TestUtils.loginUser(email, password);
        String token = (String) login.get("accessToken");

        Map<String, Object> resp = listSessions(token);
        Assertions.assertTrue(((java.util.List<?>) resp.get("items")).size() >= 1);
        Map<String, Object> first = (Map<String, Object>) ((java.util.List<?>) resp.get("items")).get(0);
        String sessionId = (String) first.get("id");

        revokeSession(token, sessionId);

        Map<String, Object> resp2 = listSessions(token);
        Assertions.assertTrue(resp2.containsKey("items"));
    }

    private Map<String, Object> listSessions(String token) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/v1/auth/sessions"))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        Assertions.assertEquals(200, response.statusCode(), "Unexpected sessions list status");
        return OBJECT_MAPPER.readValue(response.body(), Map.class);
    }

    private void revokeSession(String token, String sessionId) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/v1/auth/sessions/" + sessionId))
                .header("Authorization", "Bearer " + token)
                .DELETE()
                .build();

        HttpResponse<Void> response = CLIENT.send(request, HttpResponse.BodyHandlers.discarding());
        Assertions.assertEquals(204, response.statusCode(), "Unexpected session revoke status");
    }
}
