package com.ec.chat_backend.identity.auth.infrastructure.firebase;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import java.io.FileInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FirebaseConfig {

    private static final Logger log = LoggerFactory.getLogger(FirebaseConfig.class);

    public FirebaseConfig() {
        String saPath = System.getenv("FIREBASE_SERVICE_ACCOUNT_JSON");
        
        // Fallback search paths for service account JSON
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
