package com.ec.chat_backend.e2e.social;

import com.ec.chat_backend.e2e.ApiTestBase;
import com.ec.chat_backend.e2e.TestUtils;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;


/** Verifies block, mute, and relationship-status behavior through the public HTTP API. */
public class BlockingE2ETest extends ApiTestBase {

    @Test
    public void blockAndMuteStateIsReportedFromEachAccountDirection() {
        String emailA = TestUtils.randomEmail("blockA");
        String emailB = TestUtils.randomEmail("blockB");
        String password = "P@ssw0rd!23";

        var regA = TestUtils.registerUser(emailA, password, "Block A");
        var regB = TestUtils.registerUser(emailB, password, "Block B");

        Map loginA = TestUtils.loginUser(emailA, password);
        Map loginB = TestUtils.loginUser(emailB, password);
        String tokenA = (String) loginA.get("accessToken");
        String tokenB = (String) loginB.get("accessToken");
        String aId = (String) regA.get("userAccountId");
        String bId = (String) regB.get("userAccountId");

        given().auth().oauth2(tokenB).contentType(ContentType.JSON)
                .body(Map.of("blockedId", aId, "reason", "Nope"))
                .when().post("/api/v1/social/blocks")
                .then().statusCode(200);

        Map statusForA = relationshipStatus(tokenA, bId);
        Assertions.assertEquals(Boolean.FALSE, statusForA.get("blockedByCurrentUser"));
        Assertions.assertEquals(Boolean.TRUE, statusForA.get("blockedByOtherUser"));

        Map statusForB = relationshipStatus(tokenB, aId);
        Assertions.assertEquals(Boolean.TRUE, statusForB.get("blockedByCurrentUser"));
        Assertions.assertEquals(Boolean.FALSE, statusForB.get("blockedByOtherUser"));

        given().auth().oauth2(tokenA).contentType(ContentType.JSON)
                .body(Map.of("mutedId", bId, "reason", "Quiet period"))
                .when().post("/api/v1/social/mutes")
                .then().statusCode(200);

        statusForA = relationshipStatus(tokenA, bId);
        Assertions.assertEquals(Boolean.TRUE, statusForA.get("mutedByCurrentUser"));
        Assertions.assertNull(statusForA.get("mutedUntil"));

        given().auth().oauth2(tokenA).contentType(ContentType.JSON)
                .body(Map.of("receiverId", bId, "message", "Please"))
                .when().post("/api/v1/social/friend-requests")
                .then().statusCode(409);

        TestUtils.delete("/api/v1/social/mutes/" + bId, tokenA, 204);
        Assertions.assertEquals(Boolean.FALSE,
                relationshipStatus(tokenA, bId).get("mutedByCurrentUser"));

        TestUtils.delete("/api/v1/social/blocks/" + aId, tokenB, 204);
        statusForA = relationshipStatus(tokenA, bId);
        Assertions.assertEquals(Boolean.FALSE, statusForA.get("blockedByOtherUser"));
    }

    private Map relationshipStatus(String accessToken, String otherUserId) {
        return TestUtils.getJson(
                "/api/v1/social/friend-requests/status/" + otherUserId,
                accessToken);
    }
}
