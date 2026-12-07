package com.ec.chat_backend.engagement.notification.presentation;

import com.ec.chat_backend.engagement.notification.application.service.NotificationApplicationService;
import com.ec.chat_backend.engagement.notification.domain.model.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
        String userId = jwt.getSubject();
        List<Notification> notifications = notificationApplicationService.getNotifications(userId, page, size);
        List<NotificationDto> dtos = notifications.stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        return ResponseEntity.ok(notificationApplicationService.getUnreadCount(userId));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable String id) {
        notificationApplicationService.markAsRead(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        notificationApplicationService.markAllAsRead(userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable String id) {
        notificationApplicationService.deleteNotification(id);
        return ResponseEntity.noContent().build();
    }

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
