package com.ec.chat_backend.e2e.communication;

import com.ec.chat_backend.e2e.ApiTestBase;
import com.ec.chat_backend.e2e.TestUtils;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class CommunicationE2ETest extends ApiTestBase {

    @Test
    public void directConversationAndMessageFlow() throws InterruptedException {
        String emailA = TestUtils.randomEmail("commA");
        String emailB = TestUtils.randomEmail("commB");
        String password = "P@ssw0rd!23";

        TestUtils.registerUser(emailA, password, "Comm A");
        TestUtils.registerUser(emailB, password, "Comm B");

        Map<String, Object> loginA = TestUtils.loginUser(emailA, password);
        Map<String, Object> loginB = TestUtils.loginUser(emailB, password);

        String tokenA = (String) loginA.get("accessToken");
        String tokenB = (String) loginB.get("accessToken");

        // Create direct conversation
        var conv = given()
                .auth().oauth2(tokenA)
                .when().post("/api/v1/communication/conversations/direct?with=" + TestUtils.randomEmail("no-such-user"))
                .then().statusCode(400).extract().as(Map.class);

        // Instead create direct conv with known user id via search
        var searchResp = given().auth().oauth2(tokenA).queryParam("q","Comm B").when().get("/api/v1/social/users/search").then().statusCode(200).extract().as(Map.class);
        List items = (List) searchResp.get("items");
        Map userB = (Map) items.get(0);
        String userBId = (String) userB.get("id");

        var createConv = given()
                .auth().oauth2(tokenA)
                .when().post("/api/v1/communication/conversations/direct?with=" + userBId)
                .then().statusCode(200)
                .extract().as(Map.class);

        String convId = (String) createConv.get("id");
        Assertions.assertNotNull(convId);

        // Send message from A
        var msg = given()
                .auth().oauth2(tokenA)
                .contentType(ContentType.JSON)
                .body(Map.of("content","Hello","clientMessageId","cm-1"))
                .when().post("/api/v1/communication/conversations/"+convId+"/messages")
                .then().statusCode(200)
                .extract().as(Map.class);

        String msgId = (String) msg.get("id");
        Assertions.assertNotNull(msgId);

        // Wait briefly and retrieve messages as B
        Thread.sleep(500);
        var messages = given().auth().oauth2(tokenB).when().get("/api/v1/communication/conversations/"+convId+"/messages").then().statusCode(200).extract().as(Map.class);
        List msgs = (List) messages.get("items");
        Assertions.assertFalse(msgs.isEmpty());
    }
}
