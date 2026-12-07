package com.ec.chat_backend.social.friend.application.service;

import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import com.ec.chat_backend.identity.user.domain.model.UserSearchPage;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserSearchService {

    private final UserAccountRepository userAccountRepository;

    public UserSearchService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional(readOnly = true)
    public UserSearchPage searchUsers(String query, int page, int size) {
        if (query == null || query.trim().isEmpty()) {
            return new UserSearchPage(java.util.Collections.emptyList(), 0, page, size);
        }
        return userAccountRepository.searchByDisplayNameOrUsername(query.trim(), page, size);
    }
}
