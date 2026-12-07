package com.ec.chat_backend.e2e.communication;

import com.ec.chat_backend.e2e.ApiTestBase;
import com.ec.chat_backend.e2e.TestUtils;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class IdempotencyE2ETest extends ApiTestBase {

    @Test
    public void clientMessageIdempotency() throws InterruptedException {
        String emailA = TestUtils.randomEmail("idemA");
        String emailB = TestUtils.randomEmail("idemB");
        String password = "P@ssw0rd!23";

        TestUtils.registerUser(emailA, password, "Idem A");
        TestUtils.registerUser(emailB, password, "Idem B");

        Map<String,Object> loginA = TestUtils.loginUser(emailA, password);
        Map<String,Object> loginB = TestUtils.loginUser(emailB, password);
        String tokenA = (String) loginA.get("accessToken");
        String tokenB = (String) loginB.get("accessToken");

        var search = given().auth().oauth2(tokenA).queryParam("q","Idem B").when().get("/api/v1/social/users/search").then().statusCode(200).extract().as(Map.class);
        String userBId = (String)((Map)((List)search.get("items")).get(0)).get("id");

        var conv = given().auth().oauth2(tokenA).when().post("/api/v1/communication/conversations/direct?with="+userBId).then().statusCode(200).extract().as(Map.class);
        String convId = (String) conv.get("id");

        String clientMessageId = "cm-id-" + System.currentTimeMillis();

        // Send first time
        given().auth().oauth2(tokenA).contentType(ContentType.JSON).body(Map.of("content","Hi","clientMessageId",clientMessageId)).when().post("/api/v1/communication/conversations/"+convId+"/messages").then().statusCode(200);

        // Send duplicate
        given().auth().oauth2(tokenA).contentType(ContentType.JSON).body(Map.of("content","Hi duplicate","clientMessageId",clientMessageId)).when().post("/api/v1/communication/conversations/"+convId+"/messages").then().statusCode(200);

        // Retrieve messages and ensure only one message with that clientMessageId exists
        Thread.sleep(500);
        var messages = given().auth().oauth2(tokenA).when().get("/api/v1/communication/conversations/"+convId+"/messages").then().statusCode(200).extract().as(Map.class);
        List items = (List) messages.get("items");
        long count = items.stream().filter(i -> clientMessageId.equals(((Map)i).get("clientMessageId"))).count();
        Assertions.assertEquals(1, count);
    }
}
