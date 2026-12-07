package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.UserAccountEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

/**
 * Spring Data repository for user-account rows and normalized identity lookups.
 */
public interface UserAccountJpaRepository extends JpaRepository<UserAccountEntity, String> {
    /**
     * Finds an account by primary email without case sensitivity.
     * @param primaryEmail canonical email address
     * @return matching account entity when present
     */
    @Query("SELECT u FROM UserAccountEntity u WHERE LOWER(u.primaryEmail) = LOWER(:primaryEmail)")
    Optional<UserAccountEntity> findByPrimaryEmailIgnoreCase(@Param("primaryEmail") String primaryEmail);

    /**
     * Finds an account by VDSpace email without case sensitivity.
     * @param vdspaceEmail VDSpace email address
     * @return matching account entity when present
     */
    @Query("SELECT u FROM UserAccountEntity u WHERE LOWER(u.vdspaceEmail) = LOWER(:vdspaceEmail)")
    Optional<UserAccountEntity> findByVdspaceEmailIgnoreCase(@Param("vdspaceEmail") String vdspaceEmail);

    /**
     * Finds an account by Google email without case sensitivity.
     * @param googleEmail Google identity email address
     * @return matching account entity when present
     */
    @Query("SELECT u FROM UserAccountEntity u WHERE LOWER(u.googleEmail) = LOWER(:googleEmail)")
    Optional<UserAccountEntity> findByGoogleEmailIgnoreCase(@Param("googleEmail") String googleEmail);

    /**
     * Finds an account by username without case sensitivity.
     * @param username public account username
     * @return matching account entity when present
     */
    @Query("SELECT u FROM UserAccountEntity u WHERE LOWER(u.username) = LOWER(:username)")
    Optional<UserAccountEntity> findByUsernameIgnoreCase(@Param("username") String username);
    
    /**
     * Retrieves accounts in a lifecycle state with a scheduled deletion before a timestamp.
     * @param status account lifecycle status
     * @param dateTime scheduled-deletion upper bound
     * @return matching account entities
     */
    java.util.List<UserAccountEntity> findByStatusAndScheduledDeletionAtBefore(com.ec.chat_backend.identity.user.domain.model.UserStatus status, java.time.Instant dateTime);

    /**
     * Searches non-deleted accounts by partial display-name or username match.
     * @param query search text
     * @param pageable page and sort configuration
     * @return page of matching account entities
     */
    @Query("SELECT u FROM UserAccountEntity u WHERE (LOWER(u.displayName) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%'))) AND (u.status IS NULL OR u.status <> 'DELETED')")
    Page<UserAccountEntity> searchByDisplayNameOrUsername(@Param("query") String query, Pageable pageable);
}
