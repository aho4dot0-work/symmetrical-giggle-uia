package com.ec.chat_backend.e2e.social;

import com.ec.chat_backend.e2e.ApiTestBase;
import com.ec.chat_backend.e2e.TestUtils;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class SocialNegativeE2ETest extends ApiTestBase {

    @Test
    public void friendRequestToSelfAndDuplicate() {
        String email = TestUtils.randomEmail("neg");
        String password = "P@ssw0rd!23";
        var reg = TestUtils.registerUser(email, password, "Neg User");
        Map login = TestUtils.loginUser(email, password);
        String token = (String) login.get("accessToken");
        String userId = (String) reg.get("userAccountId");

        // Friend request to self should be rejected (400 or 422 depending implementation)
        given().auth().oauth2(token)
                .contentType(ContentType.JSON)
                .body(Map.of("receiverId", userId, "message", "Hi me"))
                .when().post("/api/v1/social/friend-requests")
                .then().statusCode(org.hamcrest.Matchers.anyOf(org.hamcrest.Matchers.equalTo(400), org.hamcrest.Matchers.equalTo(422), org.hamcrest.Matchers.equalTo(409)));

        // Create second user
        String emailB = TestUtils.randomEmail("negB");
        TestUtils.registerUser(emailB, password, "Neg B");
        Map loginB = TestUtils.loginUser(emailB, password);
        String tokenB = (String) loginB.get("accessToken");
        // Find userB id via search
        var search = given().auth().oauth2(tokenB).queryParam("q","Neg B").when().get("/api/v1/social/users/search").then().statusCode(200).extract().as(Map.class);
        String userBId = (String)((Map)((java.util.List)search.get("items")).get(0)).get("id");

        // Send friend request from B to A
        var send1 = given().auth().oauth2(tokenB).contentType(ContentType.JSON).body(Map.of("receiverId", userId, "message", "Hi")).when().post("/api/v1/social/friend-requests");
        send1.then().statusCode(201);
        // Duplicate friend request should be rejected (409)
        send1.then().statusCode(201);
        var send2 = given().auth().oauth2(tokenB).contentType(ContentType.JSON).body(Map.of("receiverId", userId, "message", "Hi again")).when().post("/api/v1/social/friend-requests");
        send2.then().statusCode(org.hamcrest.Matchers.anyOf(org.hamcrest.Matchers.equalTo(409), org.hamcrest.Matchers.equalTo(400)));
    }
}
