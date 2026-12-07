package com.ec.chat_backend.engagement.notification.presentation;

import com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService;
import com.ec.chat_backend.engagement.notification.domain.model.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Exposes authenticated endpoints for listing, counting, reading, and deleting notifications.
 *
 * <p>The authenticated JWT subject determines the recipient for user-scoped operations.
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    /** Application service that owns notification lifecycle operations. */
    private final NotificationApplicationService notificationApplicationService;

    /**
     * Returns a page of notifications for the authenticated user.
     * @param jwt authenticated principal whose subject identifies the recipient
     * @param page zero-based page index, defaulting to zero
     * @param size maximum number of results, defaulting to twenty
     * @return notification DTOs for the requested page
     */
    @GetMapping
    public ResponseEntity<List<NotificationDto>> getNotifications(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        String userId = jwt.getSubject();
        List<Notification> notifications = notificationApplicationService.getNotifications(userId, page, size);
        List<NotificationDto> dtos = notifications.stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    /**
     * Returns the number of unread notifications for the authenticated user.
     * @param jwt authenticated principal whose subject identifies the recipient
     * @return unread notification count
     */
    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        return ResponseEntity.ok(notificationApplicationService.getUnreadCount(userId));
    }

    /**
     * Marks the identified notification as read.
     * @param id identifier of the notification to mark as read
     * @return HTTP 204 when the update request has been processed
     */
    @PostMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable String id) {
        notificationApplicationService.markAsRead(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Marks every notification belonging to the authenticated user as read.
     * @param jwt authenticated principal whose subject identifies the recipient
     * @return HTTP 204 when the update request has been processed
     */
    @PostMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        notificationApplicationService.markAllAsRead(userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deletes the notification with the supplied identifier.
     * @param id identifier of the notification to delete
     * @return HTTP 204 when the delete request has been processed
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable String id) {
        notificationApplicationService.deleteNotification(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Maps a domain notification to the API representation.
     * @param domain notification domain object
     * @return notification DTO returned by the controller
     */
    private NotificationDto toDto(Notification domain) {
        return NotificationDto.builder()
                .id(domain.getId())
                .type(domain.getType().name())
                .title(domain.getTitle())
                .description(domain.getDescription())
                .icon(domain.getIcon())
                .createdAt(domain.getCreatedAt().toString())
                .read(domain.isRead())
                .metadata(domain.getMetadata())
                .build();
    }
}
