package com.ec.chat_backend.e2e.social;

import com.ec.chat_backend.e2e.ApiTestBase;
import com.ec.chat_backend.e2e.TestUtils;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class SocialE2ETest extends ApiTestBase {

    @Test
    public void friendRequestLifecycle() {
        String emailA = TestUtils.randomEmail("socialA");
        String emailB = TestUtils.randomEmail("socialB");
        String password = "P@ssw0rd!23";

        TestUtils.registerUser(emailA, password, "Social A");
        TestUtils.registerUser(emailB, password, "Social B");

        Map<String, Object> loginA = TestUtils.loginUser(emailA, password);
        Map<String, Object> loginB = TestUtils.loginUser(emailB, password);

        String tokenA = (String) loginA.get("accessToken");
        String tokenB = (String) loginB.get("accessToken");

        // User A searches for User B
        var searchResp = given()
                .auth().oauth2(tokenA)
                .queryParam("q", "Social B")
                .when().get("/api/v1/social/users/search")
                .then().statusCode(200)
                .extract().as(Map.class);

        List items = (List) searchResp.get("items");
        Assertions.assertFalse(items.isEmpty());
        Map userB = (Map) items.get(0);
        String userBId = (String) userB.get("id");

        // Send friend request
        var sendResp = given()
                .auth().oauth2(tokenA)
                .contentType(ContentType.JSON)
                .body(Map.of("receiverId", userBId, "message", "Hi"))
                .when().post("/api/v1/social/friend-requests")
                .then().statusCode(201)
                .extract().as(Map.class);

        String reqId = (String) sendResp.get("id");
        Assertions.assertNotNull(reqId);

        // List incoming for B
        var incoming = given()
                .auth().oauth2(tokenB)
                .when().get("/api/v1/social/friend-requests?direction=incoming")
                .then().statusCode(200)
                .extract().as(Map.class);

        Assertions.assertTrue(((List)incoming.get("items")).stream().anyMatch(i -> ((Map)i).get("id").equals(reqId)));

        // Accept request as B
        var accept = given()
                .auth().oauth2(tokenB)
                .when().post("/api/v1/social/friend-requests/" + reqId + "/accept")
                .then().statusCode(200)
                .extract().as(Map.class);

        Assertions.assertEquals("ACCEPTED", accept.get("status"));

        // Verify friendship appears for both
        var friendsA = given().auth().oauth2(tokenA).when().get("/api/v1/social/friends").then().statusCode(200).extract().as(Map.class);
        var friendsB = given().auth().oauth2(tokenB).when().get("/api/v1/social/friends").then().statusCode(200).extract().as(Map.class);

        Assertions.assertFalse(((List)friendsA.get("items")).isEmpty());
        Assertions.assertFalse(((List)friendsB.get("items")).isEmpty());
    }
}
