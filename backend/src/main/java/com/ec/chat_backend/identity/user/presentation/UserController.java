package com.ec.chat_backend.identity.user.presentation;

import com.ec.chat_backend.identity.user.application.service.UserAccountApplicationService;
import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Exposes current-user profile retrieval and updates, public profile lookup, and avatar upload.
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    /** Application service used to retrieve and update account profiles. */
    private final UserAccountApplicationService userAccountService;

    /**
     * Creates the user controller with its account application service.
     * @param userAccountService service used for account profile operations
     */
    public UserController(UserAccountApplicationService userAccountService) {
        this.userAccountService = userAccountService;
    }

    /**
     * Retrieves the authenticated user's full profile representation.
     * @param jwt authenticated principal whose subject identifies the account
     * @return current user's profile DTO
     */
    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> getCurrentUserProfile(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        UserAccount userAccount = userAccountService.getUserAccountById(userId);
        return ResponseEntity.ok(mapToDto(userAccount, true));
    }

    /**
     * Retrieves the public profile representation for the requested account.
     * @param userId account identifier
     * @return public profile DTO
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserProfileDto> getUserProfile(@PathVariable String userId) {
        UserAccount userAccount = userAccountService.getUserAccountById(userId);
        return ResponseEntity.ok(mapToDto(userAccount, false));
    }

    /**
     * Applies profile changes to the authenticated account.
     * @param jwt authenticated principal whose subject identifies the account
     * @param request requested profile changes
     * @return updated profile DTO
     */
    @PutMapping("/me")
    public ResponseEntity<UserProfileDto> updateUserProfile(@AuthenticationPrincipal Jwt jwt,
                                                            @RequestBody UpdateUserProfileRequest request) {
        String userId = jwt.getSubject();
        UserAccount updated = userAccountService.updateProfile(userId, request);
        return ResponseEntity.ok(mapToDto(updated, true));
    }

    /**
     * Stores an avatar image and updates the authenticated user's avatar URL.
     * @param jwt authenticated principal whose subject identifies the account
     * @param file uploaded image file
     * @return updated profile DTO
     * @throws IOException if the upload directory or file cannot be written
     */
    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserProfileDto> uploadAvatar(@AuthenticationPrincipal Jwt jwt,
                                                       @RequestParam("file") MultipartFile file) throws IOException {
        String userId = jwt.getSubject();
        
        // Simple file storage logic
        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path uploadPath = Paths.get("uploads/avatars");
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        try (var inputStream = file.getInputStream()) {
            Files.copy(inputStream, uploadPath.resolve(fileName));
        }

        // Generate URL (for local dev, it might be something like /api/v1/users/avatars/{fileName})
        String avatarUrl = "/api/v1/users/avatars/" + fileName;
        
        UserAccount updated = userAccountService.updateAvatar(userId, avatarUrl);
        return ResponseEntity.ok(mapToDto(updated, true));
    }

    /**
     * Reads an avatar file by its generated storage name.
     * @param fileName generated avatar file name
     * @return avatar bytes with the detected media type
     * @throws IOException if the file cannot be read or its media type cannot be inspected
     */
    @GetMapping("/avatars/{fileName}")
    public ResponseEntity<byte[]> getAvatar(@PathVariable String fileName) throws IOException {
        Path path = Paths.get("uploads/avatars").resolve(fileName);
        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }
        byte[] image = Files.readAllBytes(path);
        String contentType = Files.probeContentType(path);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType != null ? contentType : "image/jpeg"))
                .body(image);
    }

    /**
     * Maps an account aggregate to a profile response, applying current-user visibility rules.
     * @param user account aggregate to map
     * @param isMe whether the requester is viewing their own profile
     * @return profile DTO with fields appropriate to the viewing context
     */
    private UserProfileDto mapToDto(UserAccount user, boolean isMe) {
        return UserProfileDto.builder()
                .userId(user.getId())
                .email(user.getPrimaryEmail())
                .vdspaceEmail(user.getVdspaceEmail())
                .googleEmail(user.getGoogleEmail())
                .username(user.getUsername() != null ? user.getUsername() : user.getPrimaryEmail())
                .displayName(user.getDisplayName())
                .professionalStatus(user.getProfessionalStatus())
                .bio(user.getBio())
                .phoneNumber(user.getPhoneNumber()) // Include phone number as well
                .location(user.getLocation())
                .avatarUrl(user.getAvatarUrl())
                .emailVerified(user.isEmailVerified())
                .publicProfile(user.isPublicProfile())
                .projectsCount(user.getProjectsCount())
                .connectionsCount(user.getConnectionsCount())
                .status(user.getStatus() != null ? user.getStatus().name() : null)
                .scheduledDeletionAt(user.getScheduledDeletionAt())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
