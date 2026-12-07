package com.ec.chat_backend.identity.user.domain.repository;

import com.ec.chat_backend.identity.user.domain.model.AuthenticationProvider;
import com.ec.chat_backend.identity.user.domain.model.ProviderType;
import com.ec.chat_backend.identity.user.domain.model.UserAccount;
import java.util.Optional;

public interface UserAccountRepository {
    Optional<UserAccount> findByPrimaryEmail(String primaryEmail);
    Optional<UserAccount> findByVdspaceEmail(String vdspaceEmail);
    Optional<UserAccount> findByGoogleEmail(String googleEmail);
    Optional<UserAccount> findByUsername(String username);
    Optional<UserAccount> findByProvider(ProviderType providerType, String providerKey);
    Optional<UserAccount> findById(String id);
    UserAccount save(UserAccount userAccount);
    void deleteById(String id);
    java.util.List<UserAccount> findByStatusAndScheduledDeletionAtBefore(com.ec.chat_backend.identity.user.domain.model.UserStatus status, java.time.Instant dateTime);
    com.ec.chat_backend.identity.user.domain.model.UserSearchPage searchByDisplayNameOrUsername(String query, int page, int size);

    /**
     * Finds a user account by primary email or any linked provider key that matches the email.
     * This is the canonical way to resolve an account from an email address across all providers.
     */
    default Optional<UserAccount> findByAnyEmail(String email) {
        if (email == null) return Optional.empty();
        String normalizedEmail = email.toLowerCase();
        return findByPrimaryEmail(normalizedEmail)
                .or(() -> findByVdspaceEmail(normalizedEmail))
                .or(() -> findByGoogleEmail(normalizedEmail));
    }
}
