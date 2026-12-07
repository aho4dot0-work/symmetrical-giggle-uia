package com.ec.chat_backend.identity.auth.infrastructure.firebase;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import java.io.FileInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

/**
 * Initializes the Firebase Admin SDK from a service-account credential file.
 *
 * <p>The {@code FIREBASE_SERVICE_ACCOUNT_JSON} environment variable takes precedence over the
 * supported local fallback paths. Initialization failures are logged and do not prevent Spring
 * from constructing this configuration class; Firebase-backed authentication will remain
 * unavailable until valid credentials are supplied.
 */
@Configuration
public class FirebaseConfig {

    /** Logger for Firebase Admin SDK initialization and configuration diagnostics. */
    private static final Logger log = LoggerFactory.getLogger(FirebaseConfig.class);

    /**
     * Initializes the default Firebase application when credentials are available.
     *
     * <p>If the default Firebase application already exists, this constructor leaves it unchanged.
     * If no credential file can be located or initialization fails, the failure is logged rather
     * than propagated to the Spring application context.
     */
    public FirebaseConfig() {
        String saPath = System.getenv("FIREBASE_SERVICE_ACCOUNT_JSON");

        // Search supported local paths only when no explicit credential path is configured.
        if (saPath == null || saPath.isBlank()) {
            java.util.List<String> fallbacks = java.util.List.of(
                "firebase-service-account.json",
                "firebase-adminsdk.json",
                "backend/firebase-service-account.json",
                "backend/src/main/resources/firebase-service-account.json"
            );
            for (String path : fallbacks) {
                if (new java.io.File(path).exists()) {
                    saPath = path;
                    log.info("Found Firebase service account file at fallback path: {}", path);
                    break;
                }
            }
        }

        if (saPath != null && !saPath.isBlank()) {
            try (FileInputStream serviceAccount = new FileInputStream(saPath)) {
                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .build();
                if (FirebaseApp.getApps().isEmpty()) {
                    FirebaseApp.initializeApp(options);
                    log.info("Successfully initialized FirebaseApp using service account from {}", saPath);
                } else {
                    log.info("FirebaseApp already initialized.");
                }
            } catch (Exception e) {
                log.error("CRITICAL: Failed to initialize FirebaseApp from {}: {}", saPath, e.getMessage(), e);
            }
        } else {
            log.error("CRITICAL: FIREBASE_SERVICE_ACCOUNT_JSON environment variable not set and no fallback file found. Google Sign-In verification will FAIL.");
        }
    }
}
