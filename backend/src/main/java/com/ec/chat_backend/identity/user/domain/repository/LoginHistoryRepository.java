package com.ec.chat_backend.identity.user.domain.repository;

import com.ec.chat_backend.identity.user.domain.model.LoginHistory;

/**
 * Persistence port for recording authentication activity history.
 */
public interface LoginHistoryRepository {
    /**
     * Persists an authentication event.
     * @param loginHistory event record to save
     * @return saved event record
     */
    LoginHistory save(LoginHistory loginHistory);
    /**
     * Deletes authentication history belonging to an account.
     * @param userAccountId account identifier
     */
    void deleteByUserAccountId(String userAccountId);
}
