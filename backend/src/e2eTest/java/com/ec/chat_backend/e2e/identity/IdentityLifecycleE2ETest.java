package com.ec.chat_backend.e2e.identity;

import com.ec.chat_backend.e2e.ApiTestBase;
import com.ec.chat_backend.e2e.TestUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Map;

public class IdentityLifecycleE2ETest extends ApiTestBase {

    @Test
    public void refreshTokenRotationAndInvalidation() {
        String email = TestUtils.randomEmail("lifecycle");
        String password = "P@ssw0rd!23";

        TestUtils.registerUser(email, password, "Lifecycle User");
        Map<String,Object> login = TestUtils.loginUser(email, password);

        String refresh1 = (String) login.get("refreshToken");
        Assertions.assertNotNull(refresh1);

        Map<String,Object> refreshed = TestUtils.refreshToken(refresh1);
        String refresh2 = (String) refreshed.get("refreshToken");
        Assertions.assertNotNull(refresh2);
        Assertions.assertNotEquals(refresh1, refresh2, "Refresh token should rotate on refresh");

        // Old refresh token should now be invalid
        io.restassured.RestAssured.given()
                .contentType(io.restassured.http.ContentType.JSON)
                .body(Map.of("refreshToken", refresh1))
                .when().post("/api/v1/auth/refresh")
                .then().statusCode(401);
    }
}
