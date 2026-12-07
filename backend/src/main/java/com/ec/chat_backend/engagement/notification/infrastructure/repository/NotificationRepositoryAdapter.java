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

/**
 * Adapts the notification domain repository to the Spring Data JPA implementation.
 *
 * <p>The adapter owns the mapping between domain notifications and persistence entities.
 */
@Component
@RequiredArgsConstructor
public class NotificationRepositoryAdapter implements NotificationRepository {

    /** Spring Data repository used for notification database operations. */
    private final NotificationJpaRepository jpaRepository;

    @Override
    /**
     * Converts and persists a domain notification.
     * @param notification domain notification to save
     * @return saved notification mapped back to the domain model
     */
    public Notification save(Notification notification) {
        NotificationEntity entity = toEntity(notification);
        NotificationEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    /**
     * Retrieves a notification by its identifier.
     * @param id notification identifier
     * @return mapped domain notification when found
     */
    public Optional<Notification> findById(String id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    /**
     * Retrieves a recipient's notifications in descending creation-time order.
     * @param recipientId recipient account identifier
     * @param page zero-based page index
     * @param size maximum number of results
     * @return mapped domain notifications for the requested page
     */
    public List<Notification> findByRecipientId(String recipientId, int page, int size) {
        return jpaRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId, PageRequest.of(page, size))
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    /**
     * Counts unread notifications for the recipient.
     * @param recipientId recipient account identifier
     * @return unread notification count
     */
    public long countUnreadByRecipientId(String recipientId) {
        return jpaRepository.countByRecipientIdAndIsReadFalse(recipientId);
    }

    @Override
    @Transactional
    /**
     * Marks one notification as read within a transaction.
     * @param notificationId notification identifier
     */
    public void markAsRead(String notificationId) {
        jpaRepository.markAsRead(notificationId);
    }

    @Override
    @Transactional
    /**
     * Marks all notifications for a recipient as read within a transaction.
     * @param recipientId recipient account identifier
     */
    public void markAllAsRead(String recipientId) {
        jpaRepository.markAllAsRead(recipientId);
    }

    @Override
    /**
     * Deletes the notification identified by the supplied id.
     * @param notificationId notification identifier
     */
    public void delete(String notificationId) {
        jpaRepository.deleteById(notificationId);
    }

    /**
     * Maps a domain notification to its JPA persistence representation.
     * @param domain domain notification to map
     * @return persistence entity containing the domain values
     */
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

    /**
     * Maps a JPA notification entity to the domain representation.
     * @param entity persistence entity to map
     * @return domain notification containing the persisted values
     */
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
