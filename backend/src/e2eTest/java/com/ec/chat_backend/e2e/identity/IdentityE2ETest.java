package com.ec.chat_backend.e2e.identity;

import com.ec.chat_backend.e2e.ApiTestBase;
import com.ec.chat_backend.e2e.TestUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Map;

public class IdentityE2ETest extends ApiTestBase {

    @Test
    public void registrationAndLoginFlow() {
        String emailA = TestUtils.randomEmail("userA");
        String emailB = TestUtils.randomEmail("userB");
        String password = "P@ssw0rd!23";

        Map<String, Object> regA = TestUtils.registerUser(emailA, password, "User A");
        Map<String, Object> regB = TestUtils.registerUser(emailB, password, "User B");

        Assertions.assertNotNull(regA.get("userAccountId"));
        Assertions.assertEquals(emailA.toLowerCase(java.util.Locale.ROOT), regA.get("primaryEmail"));

        Map<String, Object> loginA = TestUtils.loginUser(emailA, password);
        Assertions.assertTrue(loginA.containsKey("accessToken"));
        Assertions.assertTrue(loginA.containsKey("refreshToken"));
        Assertions.assertTrue(loginA.containsKey("expiresIn" ) || loginA.containsKey("expiresAt"));

        Map<String, Object> loginB = TestUtils.loginUser(emailB, password);
        Assertions.assertTrue(loginB.containsKey("accessToken"));
    }
}
