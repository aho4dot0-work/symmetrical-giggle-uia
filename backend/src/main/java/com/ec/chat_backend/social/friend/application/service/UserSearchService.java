package com.ec.chat_backend.social.friend.application.service;

import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import com.ec.chat_backend.identity.user.domain.model.UserSearchPage;
import com.ec.chat_backend.identity.user.domain.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Provides account search for social discovery using the identity account repository.
 * Blank queries return an empty page without issuing a repository search.
 */
@Service
public class UserSearchService {

    /** Account search port used to find accounts by display name or username. */
    private final UserAccountRepository userAccountRepository;

    /**
     * Creates the search service with its account repository dependency.
     * @param userAccountRepository account lookup and search port
     */
    public UserSearchService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    /**
     * Searches accounts by display name or username.
     * @param query user-supplied search text; null or blank values produce an empty page
     * @param page zero-based page index forwarded to the repository
     * @param size requested page size forwarded to the repository
     * @return matching account page, or an empty page for a blank query
     */
    @Transactional(readOnly = true)
    public UserSearchPage searchUsers(String query, int page, int size) {
        if (query == null || query.trim().isEmpty()) {
            return new UserSearchPage(java.util.Collections.emptyList(), 0, page, size);
        }
        return userAccountRepository.searchByDisplayNameOrUsername(query.trim(), page, size);
    }
}
