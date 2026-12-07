package com.ec.chat_backend.identity.auth.application;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class FirebaseTokenVerifier {

    private static final Logger log = LoggerFactory.getLogger(FirebaseTokenVerifier.class);

    public FirebaseToken verify(String idToken) {
        try {
            log.debug("Starting verification of ID token: {}...", idToken.substring(0, Math.min(10, idToken.length())));
            FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(idToken);
            log.debug("ID token verified successfully for UID: {}", decodedToken.getUid());
            return decodedToken;
        } catch (FirebaseAuthException e) {
            log.error("Failed to verify Firebase ID token. Error code: {}, Message: {}", e.getAuthErrorCode(), e.getMessage(), e);
            throw new IllegalArgumentException("Invalid Firebase ID token: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error during Firebase ID token verification", e);
            throw new RuntimeException("Error verifying token", e);
        }
    }
}
