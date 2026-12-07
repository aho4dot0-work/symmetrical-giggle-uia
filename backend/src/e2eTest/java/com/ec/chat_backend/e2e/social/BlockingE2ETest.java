package com.ec.chat_backend.e2e.social;

import com.ec.chat_backend.e2e.ApiTestBase;
import com.ec.chat_backend.e2e.TestUtils;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class BlockingE2ETest extends ApiTestBase {

    @Test
    public void blockPreventsFriendRequest() {
        String emailA = TestUtils.randomEmail("blockA");
        String emailB = TestUtils.randomEmail("blockB");
        String password = "P@ssw0rd!23";

        var regA = TestUtils.registerUser(emailA, password, "Block A");
        TestUtils.registerUser(emailB, password, "Block B");

        Map loginA = TestUtils.loginUser(emailA, password);
        Map loginB = TestUtils.loginUser(emailB, password);
        String tokenA = (String) loginA.get("accessToken");
        String tokenB = (String) loginB.get("accessToken");

        // B blocks A
        var searchB = given().auth().oauth2(tokenB).queryParam("q","Block A").when().get("/api/v1/social/users/search").then().statusCode(200).extract().as(Map.class);
        String aId = (String)((Map)((java.util.List)searchB.get("items")).get(0)).get("id");

        given().auth().oauth2(tokenB).contentType(ContentType.JSON).body(Map.of("blockedId", aId, "reason", "Nope")).when().post("/api/v1/social/blocks").then().statusCode(200);

        // A attempts to send friend request to B -> should be rejected (403/409/400)
        var searchA = given().auth().oauth2(tokenA).queryParam("q","Block B").when().get("/api/v1/social/users/search").then().statusCode(200).extract().as(Map.class);
        String bId = (String)((Map)((java.util.List)searchA.get("items")).get(0)).get("id");

        given().auth().oauth2(tokenA).contentType(ContentType.JSON).body(Map.of("receiverId", bId, "message", "Please"))
                .when().post("/api/v1/social/friend-requests")
                .then().statusCode(org.hamcrest.Matchers.anyOf(org.hamcrest.Matchers.equalTo(403), org.hamcrest.Matchers.equalTo(409), org.hamcrest.Matchers.equalTo(400)));
    }
}
