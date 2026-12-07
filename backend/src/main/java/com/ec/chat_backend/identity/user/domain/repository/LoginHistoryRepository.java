package com.ec.chat_backend.identity.user.domain.repository;

import com.ec.chat_backend.identity.user.domain.model.LoginHistory;

public interface LoginHistoryRepository {
    LoginHistory save(LoginHistory loginHistory);
    void deleteByUserAccountId(String userAccountId);
}
