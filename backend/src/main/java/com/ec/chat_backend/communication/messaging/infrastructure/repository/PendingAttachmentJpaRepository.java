package com.ec.chat_backend.communication.messaging.infrastructure.repository;

import com.ec.chat_backend.communication.messaging.infrastructure.persistence.PendingAttachmentEntity;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data repository for temporary attachment uploads awaiting message submission.
 */
public interface PendingAttachmentJpaRepository
        extends JpaRepository<PendingAttachmentEntity, String> {

    /**
     * Locks unexpired pending uploads owned by the supplied account.
     *
     * @param ids attachment identifiers submitted with a message
     * @param ownerId authenticated uploader account identifier
     * @param now current time used to exclude expired uploads
     * @return matching pending uploads, locked for the current transaction
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT attachment
            FROM PendingAttachmentEntity attachment
            WHERE attachment.id IN :ids
              AND attachment.ownerId = :ownerId
              AND attachment.expiresAt > :now
            """)
    List<PendingAttachmentEntity> findOwnedUnexpiredForUpdate(
            @Param("ids") Collection<String> ids,
            @Param("ownerId") String ownerId,
            @Param("now") Instant now);

    /**
     * Retrieves URLs for pending uploads that have not expired.
     *
     * @param now current time used to filter expired uploads
     * @return active pending attachment URLs
     */
    @Query("""
            SELECT attachment.url
            FROM PendingAttachmentEntity attachment
            WHERE attachment.expiresAt > :now
            """)
    List<String> findUnexpiredUrls(@Param("now") Instant now);

    /**
     * Deletes pending upload records whose retention period has elapsed.
     *
     * @param expirationTime expiration cutoff
     * @return number of deleted records
     */
    long deleteByExpiresAtBefore(Instant expirationTime);
}
