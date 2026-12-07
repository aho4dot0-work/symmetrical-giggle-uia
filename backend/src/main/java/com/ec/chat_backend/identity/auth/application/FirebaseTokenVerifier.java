package com.ec.chat_backend.identity.auth.application;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Verifies Firebase ID tokens presented by clients during authentication.
 *
 * <p>Token contents are never written to application logs. Successful verification returns the
 * decoded Firebase identity, while invalid tokens and unexpected verification failures are
 * surfaced to the caller as runtime exceptions.
 */
@Service
public class FirebaseTokenVerifier {

    /** Logger for token-verification outcomes without exposing credential material. */
    private static final Logger log = LoggerFactory.getLogger(FirebaseTokenVerifier.class);

    /**
     * Verifies an ID token using the configured Firebase Admin application.
     *
     * @param idToken Firebase ID token received from the client
     * @return decoded token containing the verified Firebase identity and claims
     * @throws IllegalArgumentException if Firebase rejects the supplied ID token
     * @throws RuntimeException if an unexpected error prevents token verification
     */
    public FirebaseToken verify(String idToken) {
        try {
            log.debug("Starting Firebase ID token verification.");
            FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(idToken);
            log.debug("Firebase ID token verified successfully for UID: {}", decodedToken.getUid());
            return decodedToken;
        } catch (FirebaseAuthException e) {
            log.error("Failed to verify Firebase ID token. Error code: {}, Message: {}",
                    e.getAuthErrorCode(), e.getMessage(), e);
            throw new IllegalArgumentException("Invalid Firebase ID token: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error during Firebase ID token verification", e);
            throw new RuntimeException("Error verifying token", e);
        }
    }
}
