package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.domain.model.LoginHistory;
import com.ec.chat_backend.identity.user.domain.repository.LoginHistoryRepository;
import com.ec.chat_backend.identity.user.infrastructure.persistence.LoginHistoryEntity;
import org.springframework.stereotype.Component;

/**
 * Adapts the authentication-history domain port to Spring Data JPA.
 */
@Component
public class LoginHistoryRepositoryAdapter implements LoginHistoryRepository {

    /** Spring Data repository for authentication-history rows. */
    private final LoginHistoryJpaRepository jpaRepository;

    /**
     * Creates the adapter with its login-history repository dependency.
     * @param jpaRepository Spring Data repository for login-history rows
     */
    public LoginHistoryRepositoryAdapter(LoginHistoryJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    /**
     * Persists an authentication event and copies the saved identifier to the domain object.
     * @param loginHistory authentication event to save
     * @return supplied event with its persisted identifier
     */
    @Override
    public LoginHistory save(LoginHistory loginHistory) {
        LoginHistoryEntity entity = new LoginHistoryEntity();
        entity.setId(loginHistory.getId());
        entity.setUserAccountId(loginHistory.getUserAccountId());
        entity.setEventType(loginHistory.getEventType());
        entity.setSessionId(loginHistory.getSessionId());
        entity.setIp(loginHistory.getIp());
        entity.setDeviceInfo(loginHistory.getDeviceInfo());
        entity.setCreatedAt(loginHistory.getCreatedAt());
        LoginHistoryEntity saved = jpaRepository.save(entity);
        loginHistory.setId(saved.getId());
        return loginHistory;
    }

    /**
     * Deletes authentication history belonging to an account.
     * @param userAccountId account identifier
     */
    @Override
    public void deleteByUserAccountId(String userAccountId) {
        jpaRepository.deleteByUserAccountId(userAccountId);
    }
}
