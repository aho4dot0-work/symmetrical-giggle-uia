package com.ec.chat_backend.identity.user.infrastructure.repository;

import com.ec.chat_backend.identity.user.domain.model.LoginHistory;
import com.ec.chat_backend.identity.user.domain.repository.LoginHistoryRepository;
import com.ec.chat_backend.identity.user.infrastructure.persistence.LoginHistoryEntity;
import org.springframework.stereotype.Component;

@Component
public class LoginHistoryRepositoryAdapter implements LoginHistoryRepository {

    private final LoginHistoryJpaRepository jpaRepository;

    public LoginHistoryRepositoryAdapter(LoginHistoryJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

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

    @Override
    public void deleteByUserAccountId(String userAccountId) {
        jpaRepository.deleteByUserAccountId(userAccountId);
    }
}
