package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.UserAccountEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UserAccountJpaRepository extends JpaRepository<UserAccountEntity, String> {
    @Query("SELECT u FROM UserAccountEntity u WHERE LOWER(u.primaryEmail) = LOWER(:primaryEmail)")
    Optional<UserAccountEntity> findByPrimaryEmailIgnoreCase(@Param("primaryEmail") String primaryEmail);

    @Query("SELECT u FROM UserAccountEntity u WHERE LOWER(u.vdspaceEmail) = LOWER(:vdspaceEmail)")
    Optional<UserAccountEntity> findByVdspaceEmailIgnoreCase(@Param("vdspaceEmail") String vdspaceEmail);

    @Query("SELECT u FROM UserAccountEntity u WHERE LOWER(u.googleEmail) = LOWER(:googleEmail)")
    Optional<UserAccountEntity> findByGoogleEmailIgnoreCase(@Param("googleEmail") String googleEmail);

    @Query("SELECT u FROM UserAccountEntity u WHERE LOWER(u.username) = LOWER(:username)")
    Optional<UserAccountEntity> findByUsernameIgnoreCase(@Param("username") String username);
    
    java.util.List<UserAccountEntity> findByStatusAndScheduledDeletionAtBefore(com.ec.chat_backend.identity.user.domain.model.UserStatus status, java.time.Instant dateTime);

    @Query("SELECT u FROM UserAccountEntity u WHERE (LOWER(u.displayName) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%'))) AND (u.status IS NULL OR u.status <> 'DELETED')")
    Page<UserAccountEntity> searchByDisplayNameOrUsername(@Param("query") String query, Pageable pageable);
}
