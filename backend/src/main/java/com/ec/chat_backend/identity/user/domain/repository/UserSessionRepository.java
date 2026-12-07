package com.ec.chat_backend.identity.user.domain.repository;

import com.ec.chat_backend.identity.user.domain.model.UserSession;
import java.util.Optional;

public interface UserSessionRepository {
    UserSession save(UserSession session);
    Optional<UserSession> findById(String id);
    java.util.List<UserSession> findByUserAccountId(String userAccountId);
    void deleteByUserAccountId(String userAccountId);
    // Returns paginated sessions with total count
    com.ec.chat_backend.identity.user.domain.model.UserSessionPage findByUserAccountId(String userAccountId, int page, int size);
}
