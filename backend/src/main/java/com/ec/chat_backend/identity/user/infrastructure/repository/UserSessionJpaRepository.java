package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.UserSessionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSessionJpaRepository extends JpaRepository<UserSessionEntity, String> {
    java.util.List<UserSessionEntity> findByUserAccountId(String userAccountId);
    Page<UserSessionEntity> findByUserAccountId(String userAccountId, Pageable pageable);
    void deleteByUserAccountId(String userAccountId);
}
