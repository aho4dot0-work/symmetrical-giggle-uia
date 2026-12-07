package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.infrastructure.persistence.LoginHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoginHistoryJpaRepository extends JpaRepository<LoginHistoryEntity, String> {
    void deleteByUserAccountId(String userAccountId);
}
