package com.ec.chat_backend.communication.messaging.infrastructure.repository;

import com.ec.chat_backend.communication.messaging.infrastructure.persistence.RealtimeOutboxEventEntity;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Persistence operations for durable real-time event delivery.
 */
public interface RealtimeOutboxJpaRepository
        extends JpaRepository<RealtimeOutboxEventEntity, String> {

    /**
     * Claims eligible events without blocking other Backend instances.
     *
     * <p>PostgreSQL's {@code SKIP LOCKED} allows multiple dispatchers to process
     * disjoint batches while retaining row locks until the publishing transaction
     * commits. A broker publish followed by a process crash can still be repeated;
     * consumers must therefore deduplicate using the stable event identifier.
     *
     * @param now current UTC instant
     * @param batchSize maximum number of events to claim
     * @return eligible locked events in creation order
     */
    @Query(value = """
            SELECT *
              FROM realtime_outbox_events
             WHERE published_at IS NULL
               AND available_at <= :now
             ORDER BY created_at, event_id
             LIMIT :batchSize
             FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<RealtimeOutboxEventEntity> claimPending(
            @Param("now") Instant now,
            @Param("batchSize") int batchSize);
    /**
     * Deletes successfully published events older than the configured retention period.
     *
     * @param cutoff exclusive upper bound for publication timestamps
     * @return number of removed outbox records
     */
    long deleteByPublishedAtBefore(Instant cutoff);
}
