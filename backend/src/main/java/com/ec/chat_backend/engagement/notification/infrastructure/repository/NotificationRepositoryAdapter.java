package com.ec.chat_backend.engagement.notification.infrastructure.repository;

import com.ec.chat_backend.engagement.notification.domain.model.Notification;
import com.ec.chat_backend.engagement.notification.domain.repository.NotificationRepository;
import com.ec.chat_backend.engagement.notification.infrastructure.persistence.NotificationEntity;
import com.ec.chat_backend.engagement.notification.infrastructure.persistence.NotificationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class NotificationRepositoryAdapter implements NotificationRepository {

    private final NotificationJpaRepository jpaRepository;

    @Override
    public Notification save(Notification notification) {
        NotificationEntity entity = toEntity(notification);
        NotificationEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Notification> findById(String id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Notification> findByRecipientId(String recipientId, int page, int size) {
        return jpaRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId, PageRequest.of(page, size))
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public long countUnreadByRecipientId(String recipientId) {
        return jpaRepository.countByRecipientIdAndIsReadFalse(recipientId);
    }

    @Override
    @Transactional
    public void markAsRead(String notificationId) {
        jpaRepository.markAsRead(notificationId);
    }

    @Override
    @Transactional
    public void markAllAsRead(String recipientId) {
        jpaRepository.markAllAsRead(recipientId);
    }

    @Override
    public void delete(String notificationId) {
        jpaRepository.deleteById(notificationId);
    }

    private NotificationEntity toEntity(Notification domain) {
        return NotificationEntity.builder()
                .id(domain.getId())
                .recipientId(domain.getRecipientId())
                .type(domain.getType())
                .title(domain.getTitle())
                .description(domain.getDescription())
                .icon(domain.getIcon())
                .createdAt(domain.getCreatedAt())
                .isRead(domain.isRead())
                .metadata(domain.getMetadata())
                .build();
    }

    private Notification toDomain(NotificationEntity entity) {
        return Notification.builder()
                .id(entity.getId())
                .recipientId(entity.getRecipientId())
                .type(entity.getType())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .icon(entity.getIcon())
                .createdAt(entity.getCreatedAt())
                .read(entity.isRead())
                .metadata(entity.getMetadata())
                .build();
    }
}
