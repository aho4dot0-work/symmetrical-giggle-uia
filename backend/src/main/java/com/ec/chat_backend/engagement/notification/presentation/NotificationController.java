package com.ec.chat_backend.engagement.notification.presentation;

import com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService;
import com.ec.chat_backend.engagement.notification.domain.model.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Authenticated API for listing, counting, reading, and deleting notifications. */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationApplicationService notificationApplicationService;

    @GetMapping
    public ResponseEntity<List<NotificationDto>> getNotifications(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<NotificationDto> dtos = notificationApplicationService
                .getNotifications(jwt.getSubject(), page, size)
                .stream().map(this::toDto).toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(notificationApplicationService.getUnreadCount(jwt.getSubject()));
    }

    /** Updates only a notification owned by the authenticated recipient. */
    @PostMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        notificationApplicationService.markAsRead(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(@AuthenticationPrincipal Jwt jwt) {
        notificationApplicationService.markAllAsRead(jwt.getSubject());
        return ResponseEntity.noContent().build();
    }

    /** Deletes only a notification owned by the authenticated recipient. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        notificationApplicationService.deleteNotification(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }

    private NotificationDto toDto(Notification domain) {
        return NotificationDto.builder()
                .id(domain.getId()).type(domain.getType().name()).title(domain.getTitle())
                .description(domain.getDescription()).icon(domain.getIcon())
                .createdAt(domain.getCreatedAt().toString()).read(domain.isRead())
                .metadata(domain.getMetadata()).build();
    }
}
